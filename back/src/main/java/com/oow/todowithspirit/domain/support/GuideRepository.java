package com.oow.todowithspirit.domain.support;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GuideRepository extends JpaRepository<Guide, Long> {

    List<Guide> findAllByIsPublishedTrueOrderBySortOrderAscIdAsc();

    Optional<Guide> findByIdAndIsPublishedTrue(Long id);
}
