package com.oow.todowithspirit.domain.support;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    // 정렬: 고정 공지 먼저 → 게시 시각 최신순 → id 큰 순. 게시된 것(is_published, published_at <= now)만
    @Query("""
            SELECT n FROM Notice n
            WHERE n.isPublished = true AND n.publishedAt <= :now
            ORDER BY n.isPinned DESC, n.publishedAt DESC, n.id DESC
            """)
    List<Notice> findFirstPage(@Param("now") LocalDateTime now, Pageable pageable);

    // 커서가 고정 공지일 때: 그 뒤의 고정 공지 + 일반 공지 전체
    @Query("""
            SELECT n FROM Notice n
            WHERE n.isPublished = true AND n.publishedAt <= :now
              AND (n.isPinned = false
                   OR (n.publishedAt < :publishedAt OR (n.publishedAt = :publishedAt AND n.id < :id)))
            ORDER BY n.isPinned DESC, n.publishedAt DESC, n.id DESC
            """)
    List<Notice> findAfterPinned(@Param("now") LocalDateTime now, @Param("publishedAt") LocalDateTime publishedAt,
                                 @Param("id") Long id, Pageable pageable);

    // 커서가 일반 공지일 때: 그 뒤의 일반 공지만
    @Query("""
            SELECT n FROM Notice n
            WHERE n.isPublished = true AND n.publishedAt <= :now
              AND n.isPinned = false
              AND (n.publishedAt < :publishedAt OR (n.publishedAt = :publishedAt AND n.id < :id))
            ORDER BY n.publishedAt DESC, n.id DESC
            """)
    List<Notice> findAfterUnpinned(@Param("now") LocalDateTime now, @Param("publishedAt") LocalDateTime publishedAt,
                                   @Param("id") Long id, Pageable pageable);

    @Query("SELECT n FROM Notice n WHERE n.id = :id AND n.isPublished = true AND n.publishedAt <= :now")
    Optional<Notice> findPublishedById(@Param("id") Long id, @Param("now") LocalDateTime now);
}
