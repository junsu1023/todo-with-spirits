package com.oow.todowithspirit.domain.decoration;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 정령이 착용한 옷장 아이템. 정령 1마리당 분류(CLOTHES/ACCESSORY/COLOR)마다 1개.
 */
@Entity
@Table(name = "spirit_equipments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"spirit_id", "category"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpiritEquipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spirit_id", nullable = false)
    private Long spiritId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DecorationCategory category;

    @Column(name = "decoration_id", nullable = false)
    private Long decorationId;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public SpiritEquipment(Long spiritId, DecorationCategory category, Long decorationId) {
        this.spiritId = spiritId;
        this.category = category;
        this.decorationId = decorationId;
        this.updatedAt = LocalDateTime.now();
    }
}
