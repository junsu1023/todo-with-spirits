package com.oow.todowithspirit.domain.task;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 할 일 리마인드 알림 발송 기록. 같은 할 일·알림 시각으로 알림이 두 번 생기지 않게 막는 용도.
 * 할 일을 수정하거나 미뤄 알림 시각이 바뀌면 새 시각에 다시 알림이 나간다.
 */
@Entity
@Table(
        name = "task_notification_logs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"task_id", "notify_at"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaskNotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "notify_at", nullable = false)
    private LocalDateTime notifyAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}