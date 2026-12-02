package com.oow.todowithspirit.domain.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // 기간 조회: 단발성은 날짜 포함, 반복은 활성 기간 겹침
    @Query("""
            SELECT t FROM Task t
            WHERE t.user.id = :userId
              AND (
                (t.repeatType = com.oow.todowithspirit.domain.task.RepeatType.NONE
                    AND t.startDate BETWEEN :from AND :to)
                OR (t.repeatType <> com.oow.todowithspirit.domain.task.RepeatType.NONE
                    AND t.startDate <= :to
                    AND (t.repeatEndDate IS NULL OR t.repeatEndDate >= :from))
              )
            ORDER BY t.startDate ASC
            """)
    List<Task> findAllInDateRange(
            @Param("userId") Long userId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("SELECT t FROM Task t WHERE t.id = :id AND t.user.id = :userId")
    Optional<Task> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    // 알림 발송 대상: 알림 시각이 [from, to]인 미완료 단발성 할 일
    @Query("""
            SELECT t FROM Task t
            WHERE t.repeatType = com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND t.isCompleted = false
              AND t.notificationAt BETWEEN :from AND :to
            """)
    List<Task> findOneOffTasksToNotify(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    // 알림 발송 후보: 알림이 켜져 있고 [from, to] 기간에 활성인 반복 할 일 (날짜별 알림 시각은 서비스에서 계산)
    @Query("""
            SELECT t FROM Task t
            WHERE t.repeatType <> com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND t.notificationMinutes IS NOT NULL
              AND t.startDate <= :to
              AND (t.repeatEndDate IS NULL OR t.repeatEndDate >= :from)
            """)
    List<Task> findRepeatingTasksWithNotification(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
