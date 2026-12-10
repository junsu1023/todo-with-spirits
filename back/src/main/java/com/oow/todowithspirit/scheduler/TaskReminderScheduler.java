package com.oow.todowithspirit.scheduler;

import com.oow.todowithspirit.domain.notification.Notification;
import com.oow.todowithspirit.domain.notification.NotificationCategory;
import com.oow.todowithspirit.domain.notification.NotificationRepository;
import com.oow.todowithspirit.domain.setting.NotificationSetting;
import com.oow.todowithspirit.domain.setting.NotificationSettingRepository;
import com.oow.todowithspirit.domain.task.RoutineCompletionRepository;
import com.oow.todowithspirit.domain.task.Task;
import com.oow.todowithspirit.domain.task.TaskOccurrence;
import com.oow.todowithspirit.domain.task.TaskNotificationLogRepository;
import com.oow.todowithspirit.domain.task.TaskPostponement;
import com.oow.todowithspirit.domain.task.TaskRepository;
import com.oow.todowithspirit.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 할 일 리마인드 알림 발행 스케줄러.
 * 1분마다 알림 시각(마감 - notificationMinutes)이 된 미완료 할 일을 찾아 notifications에 저장한다.
 * - 단발성: tasks.notification_at 기준 (설정: reminder_enabled)
 * - 반복: 활성 반복 할 일의 일정별 알림 시각을 계산. 미룬 일정은 미룬 날짜·시각 기준 (설정: routine_reminder_enabled)
 * - 중복 방지: task_notification_logs (task_id, notify_at) UNIQUE. 날짜·시각을 바꾸면 새 시각에 다시 발송
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskReminderScheduler {

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    // 서버 재시작 등으로 놓친 알림을 몇 분 전 것까지 보낼지. 그보다 오래된 알림은 뒤늦게 보내지 않음
    private static final long CATCH_UP_MINUTES = 10;
    // NotificationType 최대값(ONE_HOUR). 알림 시각이 오늘이어도 마감은 다음 날일 수 있어 조회 범위에 더함
    private static final long MAX_NOTIFICATION_MINUTES = 60;

    private final TaskRepository taskRepository;
    private final TaskService taskService;
    private final RoutineCompletionRepository routineCompletionRepository;
    private final NotificationSettingRepository notificationSettingRepository;
    private final NotificationRepository notificationRepository;
    private final TaskNotificationLogRepository taskNotificationLogRepository;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Seoul")
    public void publishTaskReminders() {
        LocalDateTime now = LocalDateTime.now(ZONE).withNano(0);
        LocalDateTime from = now.minusMinutes(CATCH_UP_MINUTES);

        List<Reminder> reminders = transactionTemplate.execute(status -> findDueReminders(from, now));
        if (reminders == null || reminders.isEmpty()) return;

        int created = 0;
        for (Reminder reminder : reminders) {
            try {
                Boolean saved = transactionTemplate.execute(status -> publish(reminder));
                if (Boolean.TRUE.equals(saved)) created++;
            } catch (Exception e) {
                // 한 건 실패가 다른 알림 발행을 막지 않도록 개별 처리
                log.error("[TaskReminder] Failed. taskId={}, notifyAt={}", reminder.taskId(), reminder.notifyAt(), e);
            }
        }
        log.info("[TaskReminder] {} ~ {}: candidates={}, created={}", from, now, reminders.size(), created);
    }

    private List<Reminder> findDueReminders(LocalDateTime from, LocalDateTime to) {
        List<Reminder> reminders = new ArrayList<>();

        // 단발성: notification_at이 저장돼 있으므로 바로 조회
        for (Task task : taskRepository.findOneOffTasksToNotify(from, to)) {
            reminders.add(Reminder.of(task, task.getNotificationAt(), false));
        }

        // 반복: 알림 시각이 [from, to]인 일정만 골라냄. 마감이 다음 날 새벽일 수 있어 범위를 넓혀 전개
        LocalDate rangeFrom = from.toLocalDate();
        LocalDate rangeTo = to.plusMinutes(MAX_NOTIFICATION_MINUTES).toLocalDate();
        // 미룬 일정은 원래 날짜가 범위보다 앞설 수 있으므로 활성 기간 조회도 앞으로 넓힘
        List<Task> repeatingTasks = taskRepository.findRepeatingTasksWithNotification(
                rangeFrom.minusDays(TaskService.POSTPONE_LOOKBACK_DAYS), rangeTo);
        Map<Long, Map<LocalDate, TaskPostponement>> postponementMap =
                taskService.loadLatestPostponements(repeatingTasks.stream().map(Task::getId).toList());

        for (Task task : repeatingTasks) {
            Map<LocalDate, TaskPostponement> postponements = postponementMap.getOrDefault(task.getId(), Map.of());
            for (TaskOccurrence occurrence : taskService.expandEffectiveOccurrences(task, rangeFrom, rangeTo, postponements)) {
                LocalDateTime notifyAt = task.notificationAtOn(occurrence.date(), occurrence.endTime());
                if (notifyAt == null || notifyAt.isBefore(from) || notifyAt.isAfter(to)) continue;
                // 완료 기록은 원래 날짜 기준
                if (routineCompletionRepository.findByTaskIdAndCompletionDate(task.getId(), occurrence.originalDate()).isPresent()) {
                    continue;
                }
                reminders.add(Reminder.of(task, notifyAt, true));
            }
        }

        return filterBySettings(reminders);
    }

    // 사용자 알림 설정 반영 (설정이 없으면 기본값: 리마인드·루틴 알림 모두 켜짐)
    private List<Reminder> filterBySettings(List<Reminder> reminders) {
        if (reminders.isEmpty()) return reminders;

        Set<Long> userIds = reminders.stream().map(Reminder::userId).collect(Collectors.toSet());
        Map<Long, NotificationSetting> settings = notificationSettingRepository.findAllByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(NotificationSetting::getUserId, Function.identity()));

        return reminders.stream()
                .filter(r -> {
                    NotificationSetting setting = settings.get(r.userId());
                    if (setting == null) return true;
                    return r.repeating() ? setting.isRoutineReminderEnabled() : setting.isReminderEnabled();
                })
                .toList();
    }

    // 발송 기록을 먼저 남기고, 처음 기록한 경우에만 알림 저장 (서버가 여러 대여도 한 번만 생성)
    private boolean publish(Reminder reminder) {
        if (taskNotificationLogRepository.insertIfAbsent(reminder.taskId(), reminder.notifyAt()) == 0) {
            return false;
        }
        notificationRepository.save(Notification.create(reminder.userId(), NotificationCategory.SYSTEM, reminder.content()));
        return true;
    }

    private record Reminder(Long taskId, Long userId, LocalDateTime notifyAt, boolean repeating, String content) {

        static Reminder of(Task task, LocalDateTime notifyAt, boolean repeating) {
            return new Reminder(task.getId(), task.getUser().getId(), notifyAt, repeating, buildContent(task, notifyAt));
        }

        private static String buildContent(Task task, LocalDateTime notifyAt) {
            // 하루 종일 할 일을 특정 시각으로 미룬 경우는 시각 지정 문구 사용
            LocalDateTime deadline = notifyAt.plusMinutes(task.getNotificationMinutes());
            if (task.isAllDay() && Task.ALL_DAY_END_TIME.equals(deadline.toLocalTime())) {
                return "오늘까지인 '" + task.getTitle() + "'이(가) 아직 남아있어요.\n잊지 말고 마무리해볼까요? 💪";
            }
            return "'" + task.getTitle() + "' 마감 " + formatMinutes(task.getNotificationMinutes()) + " 전이에요.\n지금 시작해볼까요? 💪";
        }

        private static String formatMinutes(int minutes) {
            return minutes % 60 == 0 ? (minutes / 60) + "시간" : minutes + "분";
        }
    }
}