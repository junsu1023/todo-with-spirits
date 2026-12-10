package com.oow.todowithspirit.domain.search;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findAllByUserIdOrderBySearchedAtDescIdDesc(Long userId);

    // 같은 검색어가 있으면 검색 시각만 갱신 (동시 요청에도 중복 행이 생기지 않도록 DB에서 처리)
    @Modifying
    @Query(value = """
            INSERT INTO search_histories (user_id, keyword, searched_at)
            VALUES (:userId, :keyword, CURRENT_TIMESTAMP)
            ON CONFLICT (user_id, keyword) DO UPDATE SET searched_at = CURRENT_TIMESTAMP
            """, nativeQuery = true)
    void upsert(@Param("userId") Long userId, @Param("keyword") String keyword);

    // 최근 :keep개만 남기고 삭제
    @Modifying
    @Query(value = """
            DELETE FROM search_histories
            WHERE user_id = :userId
              AND id NOT IN (
                  SELECT id FROM search_histories
                  WHERE user_id = :userId
                  ORDER BY searched_at DESC, id DESC
                  LIMIT :keep
              )
            """, nativeQuery = true)
    void deleteOlderThanLatest(@Param("userId") Long userId, @Param("keep") int keep);

    // 본인 검색어만 삭제 (다른 사용자의 id나 없는 id는 무시)
    @Modifying
    @Query("DELETE FROM SearchHistory h WHERE h.userId = :userId AND h.id IN :ids")
    int deleteAllByUserIdAndIdIn(@Param("userId") Long userId, @Param("ids") Collection<Long> ids);
}
