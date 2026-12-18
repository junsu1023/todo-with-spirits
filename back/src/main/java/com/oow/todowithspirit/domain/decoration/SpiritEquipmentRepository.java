package com.oow.todowithspirit.domain.decoration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpiritEquipmentRepository extends JpaRepository<SpiritEquipment, Long> {

    List<SpiritEquipment> findAllBySpiritId(Long spiritId);

    // 저장 시 기존 착용을 지우고 새로 넣는다. 바로 실행되도록 벌크 삭제 (insert보다 먼저 반영돼야 unique 충돌이 없음)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM SpiritEquipment e WHERE e.spiritId = :spiritId")
    void deleteAllBySpiritId(@Param("spiritId") Long spiritId);
}
