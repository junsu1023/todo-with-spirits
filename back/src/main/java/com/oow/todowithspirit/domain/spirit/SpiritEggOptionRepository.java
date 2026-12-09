package com.oow.todowithspirit.domain.spirit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpiritEggOptionRepository extends JpaRepository<SpiritEggOption, Long> {

    List<SpiritEggOption> findAllByIsActiveTrue();

    // 정령 만나기 후보로 보여줄 알 모양 (튜토리얼 알 제외)
    List<SpiritEggOption> findAllByIsActiveTrueAndIsTutorialFalse();

    Optional<SpiritEggOption> findFirstByIsTutorialTrueAndIsActiveTrue();
}