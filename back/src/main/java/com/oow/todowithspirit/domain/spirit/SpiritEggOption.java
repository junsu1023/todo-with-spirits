package com.oow.todowithspirit.domain.spirit;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 알 모양 마스터. 튜토리얼 알과, 정령 만나기 후보로 보여줄 알 모양.
 */
@Entity
@Table(name = "spirit_egg_options")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpiritEggOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "egg_name", nullable = false, length = 50)
    private String eggName;

    @Column
    private String description;

    @Column(name = "asset_key", nullable = false, length = 100)
    private String assetKey;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "image_file_name", nullable = false, length = 150)
    private String imageFileName;

    @Column(name = "is_tutorial", nullable = false)
    private boolean isTutorial;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
}