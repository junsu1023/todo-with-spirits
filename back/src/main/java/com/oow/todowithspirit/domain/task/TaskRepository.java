package com.oow.todowithspirit.domain.task;

import org.springframework.data.domain.Pageable;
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

    // 검색(미래 방향): 제목에 검색어가 들어간 단발성 할 일을 (날짜 오름차순, id 오름차순)으로 커서 이후부터 조회
    @Query("""
            SELECT t FROM Task t
            WHERE t.user.id = :userId
              AND t.repeatType = com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND LOWER(t.title) LIKE :pattern ESCAPE '\\'
              AND t.startDate <= :to
              AND (t.startDate > :afterDate OR (t.startDate = :afterDate AND t.id > :afterId))
            ORDER BY t.startDate ASC, t.id ASC
            """)
    List<Task> searchOneOffForward(
            @Param("userId") Long userId,
            @Param("pattern") String pattern,
            @Param("afterDate") LocalDate afterDate,
            @Param("afterId") Long afterId,
            @Param("to") LocalDate to,
            Pageable pageable
    );

    // 검색(과거 방향): (날짜 내림차순, 같은 날짜 안에서는 id 오름차순)으로 커서 이후부터 조회
    @Query("""
            SELECT t FROM Task t
            WHERE t.user.id = :userId
              AND t.repeatType = com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND LOWER(t.title) LIKE :pattern ESCAPE '\\'
              AND t.startDate >= :from
              AND (t.startDate < :afterDate OR (t.startDate = :afterDate AND t.id > :afterId))
            ORDER BY t.startDate DESC, t.id ASC
            """)
    List<Task> searchOneOffBackward(
            @Param("userId") Long userId,
            @Param("pattern") String pattern,
            @Param("afterDate") LocalDate afterDate,
            @Param("afterId") Long afterId,
            @Param("from") LocalDate from,
            Pageable pageable
    );

    // 검색 범위 밖에서 가장 가까운 단발성 할 일 날짜 (빈 구간을 건너뛰는 데 사용)
    @Query("""
            SELECT MIN(t.startDate) FROM Task t
            WHERE t.user.id = :userId
              AND t.repeatType = com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND LOWER(t.title) LIKE :pattern ESCAPE '\\'
              AND t.startDate > :after
            """)
    Optional<LocalDate> findFirstOneOffDateAfter(@Param("userId") Long userId, @Param("pattern") String pattern,
                                                 @Param("after") LocalDate after);

    @Query("""
            SELECT MAX(t.startDate) FROM Task t
            WHERE t.user.id = :userId
              AND t.repeatType = com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND LOWER(t.title) LIKE :pattern ESCAPE '\\'
              AND t.startDate < :before
            """)
    Optional<LocalDate> findLastOneOffDateBefore(@Param("userId") Long userId, @Param("pattern") String pattern,
                                                 @Param("before") LocalDate before);

    // 검색(미래 방향): 제목에 검색어가 들어가고 from 이후에도 회차가 있을 수 있는 반복 할 일
    @Query("""
            SELECT t FROM Task t
            WHERE t.user.id = :userId
              AND t.repeatType <> com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND LOWER(t.title) LIKE :pattern ESCAPE '\\'
              AND (t.repeatEndDate IS NULL OR t.repeatEndDate >= :from)
            """)
    List<Task> searchRepeatingActiveFrom(@Param("userId") Long userId, @Param("pattern") String pattern,
                                         @Param("from") LocalDate from);

    // 검색(과거 방향): 제목에 검색어가 들어가고 to 이전에 시작한 반복 할 일
    @Query("""
            SELECT t FROM Task t
            WHERE t.user.id = :userId
              AND t.repeatType <> com.oow.todowithspirit.domain.task.RepeatType.NONE
              AND LOWER(t.title) LIKE :pattern ESCAPE '\\'
              AND t.startDate <= :to
            """)
    List<Task> searchRepeatingStartedBy(@Param("userId") Long userId, @Param("pattern") String pattern,
                                        @Param("to") LocalDate to);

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
