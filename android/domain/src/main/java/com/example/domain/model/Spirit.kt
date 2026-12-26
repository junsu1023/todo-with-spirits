package com.example.domain.model

// 대표 정령. 이미지는 정령 종류의 이미지이고, 착용 아이템은 그 위에 그린다.
data class Spirit(
    val id: Long,
    val spiritName: String,
    val exp: Int,
    val imageKey: String?, // Unity 에셋 키
    val imageUrl: String?, // 웹용 에셋이 아직 없으면 null
    val traits: List<SpiritTrait>,
    val equipped: EquippedItems = EquippedItems() // 옷장에서 저장한 착용 아이템
)

// 정령 성격
enum class SpiritTrait {
    CURIOUS, // 호기심 많음
    EASYGOING, // 느긋함
    ACTIVE, // 활동적
    SOCIABLE, // 사교적
    CAUTIOUS, // 신중함
    METICULOUS, // 꼼꼼함
    PLAYFUL, // 장난기 많음
    INDEPENDENT, // 독립적
    UNKNOWN;

    companion object {
        fun fromApiValue(value: String): SpiritTrait =
            entries.find { it.name == value } ?: UNKNOWN
    }
}

// 정령도감의 한 칸 (정령 종류 1개). 미보유 종류는 spiritId가 null이다. 이름은 종류 이름(speciesName)을 보여준다.
data class SpiritCollectionItem(
    val speciesId: Long,
    val speciesName: String,
    val imageKey: String?, // 종류 에셋 키 (예: spirit_species_fire_main). 속성을 판별할 때 쓴다
    val imageUrl: String?, // 웹용 에셋이 아직 없으면 null
    val isOwned: Boolean,
    val spiritId: Long?, // 보유한 정령 개체 id. 만난 순서대로 커진다
    val affectionLevel: Int, // 호감도 단계 (1~5), 미보유면 0
    val isRepresentative: Boolean
)

// 새 정령 후보. 재화를 소비해 받은 알(최대 3개) 중 하나를 골라 정령을 만난다.
data class SpiritMeet(
    val meetId: Long,
    val candidates: List<SpiritEgg>,
    val balance: Long // 차감 후 남은 재화
)

// 후보 알. 알 이름·모양은 안에 든 정령과 무관하다.
// 알 속 정령은 고른 뒤 공개되지만, 처음 만나기(가입 후 첫 정령 고르기)에만 species로 미리 알려준다.
data class SpiritEgg(
    val slot: Int,
    val eggName: String,
    val imageUrl: String?,
    val species: SpiritEggSpecies? = null
)

// 알 속 정령 종류. 처음 만나기에만 내려온다.
data class SpiritEggSpecies(
    val speciesId: Long,
    val speciesName: String,
    val imageKey: String?, // Unity 에셋 키
    val imageUrl: String? // 웹용 에셋이 아직 없으면 null
)

// 후보를 골라 새로 만난 정령. 새로 만난 정령은 자동으로 대표 정령이 된다.
data class MetSpirit(
    val spiritId: Long,
    val spiritName: String, // 기본값 "아기 정령"
    val speciesId: Long,
    val speciesName: String,
    val imageUrl: String?
)
