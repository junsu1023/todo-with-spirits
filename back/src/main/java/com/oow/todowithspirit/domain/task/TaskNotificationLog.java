package com.oow.todowithspirit.domain.task;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 할 일 리마인드 알림 발송 기록. 같은 할 일·날짜로 알림이 두 번 생기지 않게 막는 용도.
 * 단발성은 occurrence_date = start_date라서, 날짜를 미루거나 수정하면 새 날짜로 다시 알림이 나간다.
 */
@Entity
@Table(
        name = "task_notification_logs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"task_id", "occurrence_date"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaskNotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "occurrence_date", nullable = false)
    private LocalDate occurrenceDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}