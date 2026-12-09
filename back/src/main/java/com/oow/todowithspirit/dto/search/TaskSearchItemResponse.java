package com.oow.todowithspirit.dto.search;

import com.oow.todowithspirit.domain.task.Holiday;
import com.oow.todowithspirit.domain.task.Task;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 일정 검색 결과 1건. 할 일(TASK) 또는 공휴일(HOLIDAY).
 * 클라이언트는 date로 연·월·일 묶음을 만들고, isHoliday면 빨간색으로 표시한다.
 * 시간 없는(하루 종일) 할 일과 공휴일의 endTime은 23:59:59.
 */
@Getter
@AllArgsConstructor
public class TaskSearchItemResponse {

    public enum ItemType { TASK, HOLIDAY }

    private final ItemType type;
    private final LocalDate date;
    private final Long taskId;
    private final String title;
    private final LocalTime endTime;
    private final Boolean isAllDay;
    private final Boolean isImportant;
    private final Boolean isRepeating;
    private final Boolean isCompleted;
    private final Boolean isHoliday;

    public static TaskSearchItemResponse ofTask(Task task, LocalDate date, LocalTime endTime, boolean isCompleted) {
        // 하루 종일 할 일을 특정 시각으로 미루면 하루 종일이 아님 (일정 조회 API와 같은 기준)
        boolean isAllDay = task.isAllDay() && Task.ALL_DAY_END_TIME.equals(endTime);
        return new TaskSearchItemResponse(ItemType.TASK, date, task.getId(), task.getTitle(), endTime,
                isAllDay, task.isImportant(), task.isRepeating(), isCompleted, false);
    }

    public static TaskSearchItemResponse ofHoliday(Holiday holiday) {
        return new TaskSearchItemResponse(ItemType.HOLIDAY, holiday.getHolidayDate(), null, holiday.getName(),
                Task.ALL_DAY_END_TIME, true, false, false, false, true);
    }
}
