package com.oow.todowithspirit.domain.task;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 할 일의 실제 수행 일정 1건.
 * originalDate: 반복 규칙상 원래 날짜 (완료 기록·재화·미루기 이력의 키)
 * date, endTime: 미루기를 반영한 실제 날짜·마감 시각 (미루지 않았으면 originalDate, task.endTime과 같음)
 */
public record TaskOccurrence(LocalDate originalDate, LocalDate date, LocalTime endTime) {
}
