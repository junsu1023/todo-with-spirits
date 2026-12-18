package com.oow.todowithspirit.domain.decoration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DecorationRepository extends JpaRepository<Decoration, Long> {

    List<Decoration> findAllByOrderByIdAsc();

    // 상점 목록: 분류 순서 → sort_order → id
    List<Decoration> findAllByOrderByCategoryAscSortOrderAscIdAsc();

    List<Decoration> findAllByCategoryOrderBySortOrderAscIdAsc(DecorationCategory category);
}
