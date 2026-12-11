package com.oow.todowithspirit.domain.spirit;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpiritMeetRepository extends JpaRepository<SpiritMeet, Long> {

    Optional<SpiritMeet> findByUserIdAndStatus(Long userId, SpiritMeetStatus status);

    boolean existsByUserId(Long userId);

    // 선택 처리 중 같은 만나기를 동시에 선택하지 못하도록 행 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM SpiritMeet m WHERE m.id = :id AND m.userId = :userId")
    Optional<SpiritMeet> findByIdAndUserIdForUpdate(@Param("id") Long id, @Param("userId") Long userId);
}
