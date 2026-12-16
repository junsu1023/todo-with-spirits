package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.spirit.Spirit;
import com.oow.todowithspirit.domain.task.*;
import com.oow.todowithspirit.domain.user.UserRepository;
import com.oow.todowithspirit.dto.task.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final EnumSet<RepeatType> ALLOWED_REPEAT =
            EnumSet.of(RepeatType.NONE, RepeatType.DAILY, RepeatType.WEEKLY, RepeatType.MONTHLY);
    private static final int AFFECTION_PER_COMPLETION = 1; // 할 일 완료 1회당 대표 정령 호감도 +1%
    // 미루기는 원래 날짜 이후로만 가능하고(같은 날/주/달 안) 최대 한 달 범위라, 조회 범위보다 이만큼 앞선 원래 날짜까지 펼쳐 봄
    public static final int POSTPONE_LOOKBACK_DAYS = 31;

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final HolidayRepository holidayRepository;
    private final RoutineCompletionRepository routineCompletionRepository;
    private final TaskPostponementRepository taskPostponementRepository;
    private final TaskAffectionGrantRepository taskAffectionGrantRepository;
    private final SpiritService spiritService;
    private final SpiritActivityService spiritActivityService;
    private final CurrencyService currencyService;

    // =========================================================
    // 생성
    // =========================================================

    @Transactional
    public TaskResponse createTask(Long userId, TaskRequest request) {
        RepeatType repeatType = resolveRepeatType(request);
        LocalDate date = request.getEndDateTime() != null ? request.getEndDateTime().toLocalDate() : LocalDate.now();
        LocalTime time = request.getEndDateTime() != null ? request.getEndDateTime().toLocalTime() : null;
        boolean isAllDay = request.getIsAllDay() != null ? request.getIsAllDay() : time == null;
        validateRepeat(repeatType, date, request);

        Task task = Task.create(
                userRepository.getReferenceById(userId),
                request.getTitle(),
                date,
                time,
                isAllDay,
                Boolean.TRUE.equals(request.getIsImportant()),
                resolveNotificationMinutes(request.getNotificationType()),
                repeatType,
                request.getRepeatEndDate(),
                request.getRepeatDaysOfWeek(),
                request.getRepeatDaysOfMonth(),
                Boolean.TRUE.equals(request.getExcludeHoliday())
        );
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest request) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));

        RepeatType repeatType = resolveRepeatType(request);
        // endDateTime이 없으면 기존 날짜·시각 유지
        LocalDate date = request.getEndDateTime() != null ? request.getEndDateTime().toLocalDate() : task.getStartDate();
        LocalTime time = request.getEndDateTime() != null ? request.getEndDateTime().toLocalTime()
                : (task.isAllDay() ? null : task.getEndTime());
        boolean isAllDay = request.getIsAllDay() != null ? request.getIsAllDay() : time == null;
        validateRepeat(repeatType, date, request);

        task.update(
                request.getTitle(),
                date,
                time,
                isAllDay,
                Boolean.TRUE.equals(request.getIsImportant()),
                resolveNotificationMinutes(request.getNotificationType()),
                repeatType,
                request.getRepeatEndDate(),
                request.getRepeatDaysOfWeek(),
                request.getRepeatDaysOfMonth(),
                Boolean.TRUE.equals(request.getExcludeHoliday())
        );
        return TaskResponse.from(task);
    }

    // =========================================================
    // 미루기
    // =========================================================

    @Transactional
    public TaskPostponeResponse postponeTask(Long userId, Long taskId, TaskPostponeRequest request) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Not found task."));

        LocalDate originalDate;
        LocalDate currentDate;
        LocalTime currentTime;

        if (task.isRepeating()) {
            if (request.getOriginalDate() == null) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "originalDate", "originalDate is required for repeating tasks");
            }
            // 화면에 보이는 날짜(미룬 날짜)와 원래 날짜 모두 허용
            TaskOccurrence occurrence = findOccurrence(task, request.getOriginalDate())
                    .orElseThrow(() -> new ApiException(ErrorCode.INVALID_PARAMETER, "originalDate", "Not an occurrence date for this task"));
            originalDate = occurrence.originalDate();
            currentDate = occurrence.date();
            currentTime = occurrence.endTime();
        } else {
            // 단발성: 처음 미룰 때는 지금 예정일을 원본으로 삼고, 이후로는 최초 로그의 원본을 계속 재사용
            originalDate = taskPostponementRepository.findTopByTaskIdOrderByCreatedAtAsc(taskId)
                    .map(TaskPostponement::getOriginalDate)
                    .orElse(task.getStartDate());
            currentDate = task.getStartDate();
            currentTime = task.getEndTime();
        }

        Integer maxCount = TaskPostponePolicy.maxPostponeCount(task);
        int currentCount = (int) taskPostponementRepository.countByTaskIdAndOriginalDate(taskId, originalDate);

        if (maxCount != null && currentCount >= maxCount) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "postponeCount",
                    "Postpone limit reached for this occurrence (max " + maxCount + ")");
        }

        LocalDate newDate = request.getNewDate() != null ? request.getNewDate() : currentDate;
        LocalTime newTime = request.getNewTime() != null ? request.getNewTime() : currentTime;

        if (task.isRepeating()) {
            validatePostponeRange(task, originalDate, newDate);
            validateNoCollision(task, originalDate, newDate);
        }

        taskPostponementRepository.save(TaskPostponement.create(task, originalDate, newDate, newTime));

        if (!task.isRepeating()) {
            task.rescheduleTo(newDate, request.getNewTime());
        }

        int newCount = currentCount + 1;
        Integer remaining = maxCount != null ? maxCount - newCount : null;

        return TaskPostponeResponse.builder()
                .taskId(taskId)
                .originalDate(originalDate)
                .postponedDate(newDate)
                .postponedTime(newTime)
                .postponeCount(newCount)
                .maxPostponeCount(maxCount)
                .remainingPostponeCount(remaining)
                .build();
    }

    /**
     * repeatType별 미루기 가능 날짜 범위 검증
     */
    private void validatePostponeRange(Task task, LocalDate originalDate, LocalDate newDate) {
        switch (task.getRepeatType()) {
            case DAILY -> {
                if (!newDate.equals(originalDate)) {
                    throw new ApiException(ErrorCode.INVALID_PARAMETER, "newDate",
                            "Daily tasks cannot change date, only time");
                }
            }
            case WEEKLY -> {
                LocalDate weekEnd = originalDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
                if (newDate.isBefore(originalDate) || newDate.isAfter(weekEnd)) {
                    throw new ApiException(ErrorCode.INVALID_PARAMETER, "newDate",
                            "Weekly tasks can only be postponed within the current week");
                }
            }
            case MONTHLY -> {
                LocalDate monthEnd = originalDate.with(TemporalAdjusters.lastDayOfMonth());
                if (newDate.isBefore(originalDate) || newDate.isAfter(monthEnd)) {
                    throw new ApiException(ErrorCode.INVALID_PARAMETER, "newDate",
                            "Monthly tasks can only be postponed within the current month");
                }
            }
            default ->
                    throw new ApiException(ErrorCode.INVALID_PARAMETER, "repeatType", "Unsupported repeat type for postpone");
        }
    }

    /**
     * 같은 반복 할 일의 다른 occurrence와 날짜가 겹치는지 검증
     */
    private void validateNoCollision(Task task, LocalDate originalDate, LocalDate newDate) {
        if (newDate.equals(originalDate)) return;

        if (isOccurrenceDate(task, newDate)) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "newDate",
                    "Target date already has an occurrence of this task");
        }

        Map<LocalDate, TaskPostponement> latestByOriginalDate =
                loadLatestPostponements(List.of(task.getId())).getOrDefault(task.getId(), Map.of());

        boolean collides = latestByOriginalDate.entrySet().stream()
                .anyMatch(e -> !e.getKey().equals(originalDate) && e.getValue().getPostponedDate().equals(newDate));

        if (collides) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "newDate",
                    "Target date is already occupied by another occurrence of this task");
        }
    }

    // =========================================================
    // 조회 (occurrence 기반 — from/to 필수, 최대 90일)
    // =========================================================

    @Transactional(readOnly = true)
    public CalendarTasksResponse getCalendarTasks(Long userId, LocalDate from, LocalDate to) {
        return CalendarTasksResponse.of(loadOccurrences(userId, from, to));
    }

    private List<TaskOccurrenceResponse> loadOccurrences(Long userId, LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "dateRange", "From and to dates are required.");
        }
        if (from.isAfter(to)) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "dateRange", "From must not be after to.");
        }
        if (ChronoUnit.DAYS.between(from, to) > 90) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "dateRange", "Cannot query more than 90 days of task data.");
        }

        // 범위 앞에서 미뤄 들어온 반복 일정까지 포함하려고 앞으로 넓혀 조회하고, 단발성은 원래 범위로 다시 거름
        List<Task> tasks = taskRepository.findAllInDateRange(userId, from.minusDays(POSTPONE_LOOKBACK_DAYS), to).stream()
                .filter(task -> task.isRepeating() || !task.getStartDate().isBefore(from))
                .toList();

        List<Long> repeatingIds = tasks.stream().filter(Task::isRepeating).map(Task::getId).toList();
        Map<Long, Map<LocalDate, TaskPostponement>> postponementMap = loadLatestPostponements(repeatingIds);
        // 완료 기록은 원래 날짜 기준이라, 범위 앞에서 미뤄 들어온 일정의 완료 기록까지 가져옴
        Map<Long, Map<LocalDate, RoutineCompletion>> completionMap =
                loadCompletionMap(repeatingIds, from.minusDays(POSTPONE_LOOKBACK_DAYS), to);

        return tasks.stream()
                .flatMap(task -> {
                    if (!task.isRepeating()) {
                        return Stream.of(new TaskOccurrenceResponse(
                                task, task.getStartDate(), task.isCompleted(), task.getCompletedAt()));
                    }
                    Map<LocalDate, RoutineCompletion> completions = completionMap.getOrDefault(task.getId(), Map.of());
                    Map<LocalDate, TaskPostponement> postponements = postponementMap.getOrDefault(task.getId(), Map.of());
                    return expandEffectiveOccurrences(task, from, to, postponements).stream()
                            .map(occurrence -> toOccurrence(task, occurrence, completions.get(occurrence.originalDate())));
                })
                .sorted(Comparator.comparing(TaskOccurrenceResponse::getOccurrenceDate)
                        .thenComparing(TaskOccurrenceResponse::getEndTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TaskOccurrenceResponse::getTaskId))
                .toList();
    }

    private TaskOccurrenceResponse toOccurrence(Task task, TaskOccurrence occurrence, RoutineCompletion completion) {
        return new TaskOccurrenceResponse(task, occurrence,
                completion != null, completion != null ? completion.getCompletedAt() : null);
    }

    @Transactional(readOnly = true)
    public TaskOccurrenceResponse getTaskDetail(Long userId, Long taskId, LocalDate targetDate) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Not found task."));

        if (!task.isRepeating()) {
            return new TaskOccurrenceResponse(task, task.getStartDate(), task.isCompleted(), task.getCompletedAt());
        }

        // 반복: 해당 날짜(미룬 날짜 또는 원래 날짜)에 일정이 없으면 null
        TaskOccurrence occurrence = findOccurrence(task, targetDate).orElse(null);
        if (occurrence == null) {
            return null;
        }

        RoutineCompletion completion = routineCompletionRepository
                .findByTaskIdAndCompletionDate(taskId, occurrence.originalDate())
                .orElse(null);
        return toOccurrence(task, occurrence, completion);
    }

    /**
     * 해당 날짜가 반복 할 일의 수행일인지 판단
     */
    private boolean isOccurrenceDate(Task task, LocalDate targetDate) {
        // 기간 체크
        if (targetDate.isBefore(task.getStartDate())) return false;
        if (task.getRepeatEndDate() != null && targetDate.isAfter(task.getRepeatEndDate())) return false;

        // 반복 주기 및 요일/일자 조건 검증
        boolean isBaseMatch = switch (task.getRepeatType()) {
            case DAILY -> true;
            case WEEKLY ->
                    task.getRepeatDaysOfWeek() != null && task.getRepeatDaysOfWeek().contains(targetDate.getDayOfWeek());
            case MONTHLY ->
                    task.getRepeatDaysOfMonth() != null && task.getRepeatDaysOfMonth().contains(targetDate.getDayOfMonth());
            default -> false;
        };

        if (!isBaseMatch) return false;

        // 공휴일 제외 옵션이 켜져 있을 때 단건 DB 조회
        if (task.isExcludeHoliday()) {
            return !holidayRepository.existsByHolidayDate(targetDate);
        }

        return true;
    }

    // =========================================================
    // 완료 / 완료 취소
    // =========================================================

    @Transactional
    public TaskCompleteResponse completeTask(Long userId, Long taskId, LocalDate completionDate) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Not found task."));

        // 완료 기록·재화·성장 기록은 원래 날짜 기준 (반복 할 일을 미룬 경우 요청 날짜는 미룬 날짜일 수 있음)
        LocalDate originalDate = resolveOriginalDate(task, completionDate);

        // 완료 처리 (반복은 날짜별 완료 기록, 단발성은 task 자체 상태)
        if (task.isRepeating()) {
            if (routineCompletionRepository.findByTaskIdAndCompletionDate(taskId, originalDate).isPresent()) {
                throw new ApiException(ErrorCode.ALREADY_COMPLETED, "Task already completed on " + completionDate);
            }
            routineCompletionRepository.save(RoutineCompletion.of(task, originalDate));
        } else {
            if (task.isCompleted()) {
                throw new ApiException(ErrorCode.ALREADY_COMPLETED, "Task already completed");
            }
            task.completeTask();
        }

        // 대표 정령. 가입 후 첫 정령을 아직 고르지 않았으면 없다
        Optional<Spirit> spirit = spiritService.findRepresentativeSpirit(userId);
        spirit.ifPresent(it -> spiritActivityService.recordActivity(it, completionDate));

        // 재화 지급 (taskId+completionDate 단위로 멱등. 중복 요청이면 0 반환)
        long earned = currencyService.creditForTaskComplete(userId, task.getGrowthValue(), taskId, originalDate);
        long balance = currencyService.getBalance(userId);

        // 대표 정령 경험치 및 호감도 증가. 완료 취소로 줄지 않으므로, 완료 -> 취소 -> 재완료로 반복해서 오르지 않게
        // 같은 할 일(반복은 같은 날짜)로 이미 오른 적이 있으면 올리지 않음
        // 정령이 없을 때 완료한 할 일은 기록하지 않아, 나중에 다시 완료하면 정령이 성장할 수 있게 둔다
        if (spirit.isPresent() && !hasGrowthGranted(task, originalDate)) {
            taskAffectionGrantRepository.save(TaskAffectionGrant.of(taskId, originalDate));
            spirit.get().addExp(task.getGrowthValue());
            spirit.get().increaseAffection(AFFECTION_PER_COMPLETION);
        }

        return new TaskCompleteResponse(earned, balance);
    }

    // 단발성은 완료 날짜와 상관없이 한 번만, 반복은 날짜별로 한 번만 경험치·호감도가 오름
    private boolean hasGrowthGranted(Task task, LocalDate completionDate) {
        if (task.isRepeating()) {
            return taskAffectionGrantRepository.existsByTaskIdAndCompletionDate(task.getId(), completionDate);
        }
        return taskAffectionGrantRepository.existsByTaskId(task.getId());
    }

    @Transactional
    public void undoCompleteTask(Long userId, Long taskId, LocalDate completionDate) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));

        // 완료 취소 + 지급됐던 재화 회수
        if (task.isRepeating()) {
            // 미룬 날짜로 요청해도 원래 날짜의 완료 기록을 찾음 (일정을 못 찾으면 요청 날짜 그대로)
            LocalDate originalDate = findOccurrence(task, completionDate)
                    .map(TaskOccurrence::originalDate)
                    .orElse(completionDate);
            RoutineCompletion completion = routineCompletionRepository
                    .findByTaskIdAndCompletionDate(taskId, originalDate)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task is not completed on " + completionDate));
            routineCompletionRepository.delete(completion);
            currencyService.reverseTaskComplete(userId, taskId, originalDate);
        } else {
            if (!task.isCompleted()) {
                throw new ApiException(ErrorCode.NOT_FOUND, "Task is not completed");
            }
            task.undoCompleteTask();
            // 단발성은 완료가 한 번뿐이므로 요청 date와 상관없이 회수 (미루기로 날짜가 바뀐 경우 포함)
            currencyService.reverseAllTaskComplete(userId, taskId);
        }
        // 정령의 특성 경험치·호감도는 완료를 취소해도 줄지 않음 (완료 시 같은 할 일로 한 번만 오름)
    }

    /**
     * 완료 대상 날짜를 검증하고 원래 날짜를 돌려준다.
     * 반복: 미룬 날짜·원래 날짜 모두 허용 / 단발성: 할 일 날짜와 같아야 함
     */
    private LocalDate resolveOriginalDate(Task task, LocalDate targetDate) {
        if (task.isRepeating()) {
            return findOccurrence(task, targetDate)
                    .map(TaskOccurrence::originalDate)
                    .orElseThrow(() -> new ApiException(ErrorCode.INVALID_PARAMETER,
                            String.format("Invalid date. %s is not an occurrence date for this task.", targetDate)));
        }
        if (!targetDate.equals(task.getStartDate())) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER,
                    String.format("Invalid date. Target date (%s) does not match task date (%s)", targetDate, task.getStartDate()));
        }
        return targetDate;
    }

    // =========================================================
    // 삭제
    // =========================================================

    @Transactional
    public TaskDeleteResponse deleteTasks(Long userId, TaskDeleteRequest request) {
        List<Task> tasks = taskRepository.findAllById(request.getTaskIds())
                .stream()
                .filter(t -> userId.equals(t.getUser().getId()))
                .toList();
        taskRepository.deleteAll(tasks);
        return TaskDeleteResponse.of(tasks.size());
    }

    // =========================================================
    // helpers
    // =========================================================

    public Map<Long, Map<LocalDate, RoutineCompletion>> loadCompletionMap(
            List<Long> routineIds, LocalDate from, LocalDate to) {
        if (routineIds.isEmpty()) return Map.of();
        return routineCompletionRepository
                .findAllByTaskIdInAndCompletionDateBetween(routineIds, from, to)
                .stream()
                .collect(Collectors.groupingBy(
                        rc -> rc.getTask().getId(),
                        Collectors.toMap(RoutineCompletion::getCompletionDate, Function.identity())
                ));
    }

    /**
     * 할 일별·원래 날짜별 최신 미루기 기록 (id가 클수록 최신)
     */
    public Map<Long, Map<LocalDate, TaskPostponement>> loadLatestPostponements(Collection<Long> taskIds) {
        if (taskIds.isEmpty()) return Map.of();
        return taskPostponementRepository.findAllByTaskIdIn(taskIds).stream()
                .collect(Collectors.groupingBy(
                        TaskPostponement::getTaskId,
                        Collectors.toMap(TaskPostponement::getOriginalDate, Function.identity(),
                                (a, b) -> a.getId() > b.getId() ? a : b)
                ));
    }

    /**
     * 반복 할 일의 [from, to] 사이 실제 일정 (미루기 반영: 미룬 일정은 미룬 날짜·시각으로, 범위 밖으로 미룬 일정은 제외)
     * 반복 규칙을 바꿔 원래 날짜가 더 이상 수행일이 아닌 미루기 기록은 무시된다.
     */
    public List<TaskOccurrence> expandEffectiveOccurrences(Task task, LocalDate from, LocalDate to,
                                                           Map<LocalDate, TaskPostponement> postponements) {
        LocalDate expandFrom = postponements.isEmpty() ? from : from.minusDays(POSTPONE_LOOKBACK_DAYS);
        return expandOccurrences(task, expandFrom, to).stream()
                .map(originalDate -> toEffectiveOccurrence(task, originalDate, postponements.get(originalDate)))
                .filter(occurrence -> !occurrence.date().isBefore(from) && !occurrence.date().isAfter(to))
                .toList();
    }

    /**
     * 반복 할 일에서 해당 날짜의 일정을 찾는다. 원래 날짜로도, 미룬 날짜로도 찾을 수 있다.
     * 미루기 검증(validateNoCollision)으로 한 할 일 안에서 같은 날짜에 일정이 겹치지 않으므로 결과는 하나다.
     */
    private Optional<TaskOccurrence> findOccurrence(Task task, LocalDate date) {
        if (date == null) return Optional.empty();
        Map<LocalDate, TaskPostponement> postponements =
                loadLatestPostponements(List.of(task.getId())).getOrDefault(task.getId(), Map.of());

        if (isOccurrenceDate(task, date)) {
            return Optional.of(toEffectiveOccurrence(task, date, postponements.get(date)));
        }
        return postponements.values().stream()
                .filter(p -> p.getPostponedDate().equals(date) && isOccurrenceDate(task, p.getOriginalDate()))
                .findFirst()
                .map(p -> toEffectiveOccurrence(task, p.getOriginalDate(), p));
    }

    private TaskOccurrence toEffectiveOccurrence(Task task, LocalDate originalDate, TaskPostponement postponement) {
        if (postponement == null) {
            return new TaskOccurrence(originalDate, originalDate, task.getEndTime());
        }
        LocalTime time = postponement.getPostponedTime() != null ? postponement.getPostponedTime() : task.getEndTime();
        return new TaskOccurrence(originalDate, postponement.getPostponedDate(), time);
    }

    public List<LocalDate> expandOccurrences(Task task, LocalDate from, LocalDate to) {
        LocalDate rangeStart = task.getStartDate().isAfter(from) ? task.getStartDate() : from;
        LocalDate rangeEnd = task.getRepeatEndDate() == null ? to
                : task.getRepeatEndDate().isBefore(to) ? task.getRepeatEndDate() : to;

        if (rangeStart.isAfter(rangeEnd)) return List.of();

        // 1. 기본 반복 규칙에 따라 발생 가능한 일자 생성
        List<LocalDate> baseDates = switch (task.getRepeatType()) {
            case DAILY -> rangeStart.datesUntil(rangeEnd.plusDays(1)).toList();
            case WEEKLY -> {
                Set<DayOfWeek> days = task.getRepeatDaysOfWeek();
                yield rangeStart.datesUntil(rangeEnd.plusDays(1))
                        .filter(d -> days.contains(d.getDayOfWeek()))
                        .toList();
            }
            case MONTHLY -> {
                Set<Integer> dayNums = task.getRepeatDaysOfMonth();
                yield rangeStart.datesUntil(rangeEnd.plusDays(1))
                        .filter(d -> dayNums.contains(d.getDayOfMonth()))
                        .toList();
            }
            default -> List.of();
        };

        // 2. [추가] "공휴일 제외" 옵션이 켜져 있는 경우 필터링
        if (task.isExcludeHoliday() && !baseDates.isEmpty()) {
            // 루프 돌면서 매번 쿼리를 날리지 않고, 전개된 기간(rangeStart ~ rangeEnd) 내의 공휴일을 한 번에 가져옴
            Set<LocalDate> holidaysInRange = holidayRepository.findAllByHolidayDateBetween(rangeStart, rangeEnd)
                    .stream()
                    .map(Holiday::getHolidayDate)
                    .collect(Collectors.toSet());

            return baseDates.stream()
                    .filter(date -> !holidaysInRange.contains(date)) // 고속 해시셋 매칭 (O(1))
                    .toList();
        }

        return baseDates;
    }

    private RepeatType resolveRepeatType(TaskRequest request) {
        RepeatType repeatType = request.getRepeatType() != null ? request.getRepeatType() : RepeatType.NONE;
        if (!ALLOWED_REPEAT.contains(repeatType)) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "repeatType", "Repeat type must be NONE, DAILY, WEEKLY, or MONTHLY");
        }
        return repeatType;
    }

    private void validateRepeat(RepeatType repeatType, LocalDate startDate, TaskRequest request) {
        if (repeatType == RepeatType.NONE) return;

        if (request.getRepeatEndDate() != null && request.getRepeatEndDate().isBefore(startDate)) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "repeatEndDate",
                    "Repeat end date must not be before the start date");
        }
        Set<DayOfWeek> daysOfWeek = request.getRepeatDaysOfWeek();
        if (repeatType == RepeatType.WEEKLY && (daysOfWeek == null || daysOfWeek.isEmpty())) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "repeatDaysOfWeek",
                    "Days of week are required for weekly repeat");
        }
        if (repeatType == RepeatType.MONTHLY) {
            Set<Integer> daysOfMonth = request.getRepeatDaysOfMonth();
            if (daysOfMonth == null || daysOfMonth.isEmpty()) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "repeatDaysOfMonth",
                        "Days of month are required for monthly repeat");
            }
            if (daysOfMonth.stream().anyMatch(d -> d == null || d < 1 || d > 31)) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "repeatDaysOfMonth",
                        "Day of month must be between 1 and 31");
            }
        }
    }

    private Integer resolveNotificationMinutes(NotificationType option) {
        if (option == null || option == NotificationType.NONE) return null;
        return option.getMinutes();
    }
}
