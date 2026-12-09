package com.oow.todowithspirit.domain.support;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findAllByIsPublishedTrueOrderBySortOrderAscIdAsc();

    List<Faq> findAllByCategoryAndIsPublishedTrueOrderBySortOrderAscIdAsc(String category);
}
