package com.oow.todowithspirit.domain.spirit;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 정령 종류 (정령도감의 한 칸).
 * 종류마다 외형은 하나(이 마스터의 이미지)이며, 사용자는 종류당 정령을 1마리만 보유한다.
 * 버릇은 외형이 아니라 Unity 동작·소품으로 표현한다.
 */
@Entity
@Table(name = "spirit_species")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpiritSpecies {

    // 예전 가입 시 자동으로 주던 기본 정령. 기존 데이터 보존을 위해 마스터에 남겨 두지만 도감·정령 만나기에는 노출하지 않는다
    public static final String BASIC_CODE = "BASIC";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "species_name", nullable = false, length = 50)
    private String speciesName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "asset_key", nullable = false, length = 100)
    private String assetKey;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "image_file_name", nullable = false, length = 150)
    private String imageFileName;

    // 슬픈 표정 (회원탈퇴 화면 등). Unity는 sadAssetKey로 번들을 찾고, 웹은 sadImageUrl로 렌더링
    @Column(name = "sad_asset_key", nullable = false, length = 100)
    private String sadAssetKey;

    @Column(name = "sad_image_url", nullable = false)
    private String sadImageUrl;

    @Column(name = "sad_image_file_name", nullable = false, length = 150)
    private String sadImageFileName;

    // 정령 만나기 화면용(잘린) 이미지. 세 값이 모두 있을 때만 사용하고, 아니면 기본 이미지를 쓴다
    @Column(name = "meet_asset_key", length = 100)
    private String meetAssetKey;

    @Column(name = "meet_image_url")
    private String meetImageUrl;

    @Column(name = "meet_image_file_name", length = 150)
    private String meetImageFileName;

    public boolean hasMeetImage() {
        return hasText(meetAssetKey) && hasText(meetImageUrl) && hasText(meetImageFileName);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public boolean isBasic() {
        return BASIC_CODE.equals(code);
    }
}
