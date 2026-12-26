package com.example.todowithspirits.feature.bestiary.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.domain.model.SpiritCollectionItem
import com.example.todowithspirits.R
import com.example.todowithspirits.theme.SpiritElementColor
import com.example.todowithspirits.theme.SpiritElementColors
import java.time.LocalDate

// assetKeyPrefixes: 서버 정령 종류 에셋 키(예: spirit_species_fire_main, spirit_species_fire_sad)에서
// spirit_species_ 뒤에 오는 속성 이름
// isImageFacingRight: 서버 정령 이미지(*_main)가 기본으로 오른쪽을 보고 있는지. 홈에서 움직이는 방향으로 돌려 세울 때 쓴다
enum class SpiritElement(
    val color: SpiritElementColor,
    @DrawableRes val traitIconRes: Int,
    @DrawableRes val sadImageRes: Int,
    val isImageFacingRight: Boolean,
    private val assetKeyPrefixes: List<String>
) {
    // TODO: 나무 정령 슬픈 표정이 어떤 리소스인지, 이미지가 어느 쪽을 보는지 확인 전이라 flower / 왼쪽으로 둔다.
    NATURE(SpiritElementColors.nature, R.drawable.widgetly_wind_spirit, R.drawable.widgetly_flower_sad, false, listOf("tree", "nature")),
    WIND(SpiritElementColors.wind, R.drawable.widgetly_wind_spirit, R.drawable.widgetly_wind_sad, false, listOf("wind")),
    WATER(SpiritElementColors.water, R.drawable.widgetly_wind_spirit, R.drawable.widgetly_water_sad, true, listOf("drop", "water")),
    FIRE(SpiritElementColors.fire, R.drawable.widgetly_wind_spirit, R.drawable.widgetly_fire_sad, true, listOf("fire"));

    companion object {
        private const val SPECIES_ASSET_KEY_PREFIX = "spirit_species_"

        fun fromAssetKey(key: String?): SpiritElement? {
            val speciesKey = key?.lowercase()?.removePrefix(SPECIES_ASSET_KEY_PREFIX) ?: return null
            return entries.find { element -> element.assetKeyPrefixes.any(speciesKey::startsWith) }
        }
    }
}

// 도감에서 정령을 눌렀을 때 띄우는 모달 내용. 보유한 정령은 상세 카드, 미발견 정령은 힌트를 보여준다.
@Immutable
sealed interface BestiarySpiritDetail {
    data class Owned(
        val spiritId: Long,
        val isRepresentative: Boolean,
        val name: String,
        val imageUrl: String?,
        val acquiredDate: LocalDate,
        val affectionLevel: Int,
        val element: SpiritElement,
        val traitLevel: Int, // 특성 경험치 단계 (0~3), 3칸 중 채울 칸 수
        val hobby: String,
        val personality: String,
        val benefit: String,
        val description: String
    ) : BestiarySpiritDetail

    data class Undiscovered(val hint: String) : BestiarySpiritDetail
}

const val TraitSlotCount = 3

// 속성은 종류 에셋 키로 판별한다.
// TODO: 서버 도감 응답에 획득일 / 특성 경험치 / 취미·성격 / 혜택 / 설명 / 힌트가 추가되면 그 값으로 바꾸고,
//  이 더미 매핑은 지운다. 지금은 문구로 속성별 예시를 쓴다.
fun SpiritCollectionItem.toDummyDetail(): BestiarySpiritDetail {
    val ownedSpiritId = spiritId
    if (!isOwned || ownedSpiritId == null) return BestiarySpiritDetail.Undiscovered(hint = "작심삼일을 무사히 넘기던 날의 손님")

    // TODO: 앱에 없는 속성(예: 별)의 키가 오면 우선 NATURE 색으로 보여준다. 속성이 추가되면 SpiritElement에 넣는다.
    val element = SpiritElement.fromAssetKey(imageKey) ?: SpiritElement.NATURE
    val dummy = DummyElementTexts.getValue(element)
    return BestiarySpiritDetail.Owned(
        spiritId = ownedSpiritId,
        isRepresentative = isRepresentative,
        name = speciesName,
        imageUrl = imageUrl,
        acquiredDate = LocalDate.of(2026, 11, 29),
        affectionLevel = affectionLevel,
        element = element,
        traitLevel = dummy.traitLevel,
        hobby = dummy.hobby,
        personality = dummy.personality,
        benefit = dummy.benefit,
        description = dummy.description
    )
}

private data class DummyElementText(
    val traitLevel: Int,
    val hobby: String,
    val personality: String,
    val benefit: String,
    val description: String
)

private val DummyElementTexts = mapOf(
    SpiritElement.NATURE to DummyElementText(
        traitLevel = 1,
        hobby = "운세보기",
        personality = "끈기",
        benefit = "[ 매일 새로운 점괘에 따른 혜택 적용 ]",
        description = "작은 꽃잎을 층층이 피워내며 자라나는 풀꽃의 정령.\n" +
            "매일 아침 잎사귀를 뒤집으며 하루의 행운을 점쳐 본다.\n" +
            "잎사귀에는 날마다 다른 행운이 깃들어 있다."
    ),
    SpiritElement.WIND to DummyElementText(
        traitLevel = 0,
        hobby = "나들이",
        personality = "엉뚱발랄",
        benefit = "[ 활동 중 새로운 정령 발견 확률 증가 ]",
        description = "봄날의 햇살과 산들바람이 만나 탄생한 엉뚱발랄 바람의 정령.\n" +
            "꽃향기와 달콤한 냄새를 따라 동실동실 나들이를 떠난다.\n" +
            "엉뚱하게 접어든 길 끝에서 종종 새로운 친구를 만난다."
    ),
    SpiritElement.WATER to DummyElementText(
        traitLevel = 2,
        hobby = "추억 수집",
        personality = "호기심",
        benefit = "[ 활동 시 스페셜 재화 획득 확률 누적 증가 ]",
        description = "세상의 모든 것이 신기하기만 한 작은 물의 정령.\n" +
            "평범한 하루도 새로운 모험처럼 여기며 추억을 물방울에 담는다.\n" +
            "차곡차곡 모인 추억은 어느새 특별한 보물이 된다."
    ),
    SpiritElement.FIRE to DummyElementText(
        traitLevel = 3,
        hobby = "마시멜로 굽기",
        personality = "열정",
        benefit = "[ 함께 활동한 정령의 재화 획득량 증가 ]",
        description = "누구보다 뜨거운 열정을 품은 불꽃 정령.\n" +
            "달콤한 마시멜로에 응원의 마음을 담아 나누어 준다.\n" +
            "함께 나눈 열정은 친구들에게 더 큰 결실을 안겨준다."
    )
)
