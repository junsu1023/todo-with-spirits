package com.example.data.response

// 대표 정령 조회 응답.
data class SpiritResponse(
    val id: Long,
    val spiritName: String,
    val exp: Int,
    val image: AssetResponse?,
    val trait: List<String>?,
    val equipped: EquippedItemsResponse?
)

// 정령도감의 한 칸 (정령 종류 1개). 미보유 종류는 정령 개체 관련 값이 모두 null이다.
data class SpiritCollectionResponse(
    val speciesId: Long,
    val speciesName: String,
    val speciesDescription: String?,
    val image: AssetResponse?,
    val isOwned: Boolean,
    val spiritId: Long?,
    val spiritName: String?,
    val affection: Int?,
    val affectionLevel: Int?,
    val isImportant: Boolean?,
    val isRepresentative: Boolean?
)

// 새 정령 후보 받기 / 조회 응답. 후보는 알 모양만 보여주고, 처음 만나기에만 알 속 정령(species)을 담는다.
data class MeetSpiritResponse(
    val meetId: Long,
    val candidates: List<SpiritEggResponse>,
    val balance: Long
)

data class SpiritEggResponse(
    val slot: Int,
    val eggName: String,
    val image: AssetResponse?,
    val species: SpiritEggSpeciesResponse?
)

data class SpiritEggSpeciesResponse(
    val speciesId: Long,
    val speciesName: String,
    val image: AssetResponse?
)

// 후보를 골라 새로 만난 정령. 새 정령은 대표 정령이 된다.
data class SelectSpiritCandidateResponse(
    val spiritId: Long,
    val spiritName: String,
    val speciesId: Long,
    val speciesName: String,
    val image: AssetResponse?
)
