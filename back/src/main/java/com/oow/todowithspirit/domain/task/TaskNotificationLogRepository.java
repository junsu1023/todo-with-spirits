package com.oow.todowithspirit.domain.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface TaskNotificationLogRepository extends JpaRepository<TaskNotificationLog, Long> {

    /**
     * 발송 기록을 남긴다. 이미 있으면 아무것도 하지 않고 0을 반환한다.
     * 서버가 여러 대 떠 있어도 먼저 기록한 한 곳만 1을 받으므로 알림이 중복 생성되지 않는다.
     */
    @Modifying
    @Query(value = """
            INSERT INTO task_notification_logs (task_id, occurrence_date, created_at)
            VALUES (:taskId, :occurrenceDate, CURRENT_TIMESTAMP)
            ON CONFLICT (task_id, occurrence_date) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("taskId") Long taskId, @Param("occurrenceDate") LocalDate occurrenceDate);
}