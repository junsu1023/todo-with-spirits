package com.example.todowithspirits.feature.bestiary.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.SpiritCollectionItem
import com.example.todowithspirits.R
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.bestiary.model.BestiaryCollection
import com.example.todowithspirits.feature.bestiary.state.BestiaryCollectionSection
import com.example.todowithspirits.theme.SpiritTodoTheme

private const val SpiritsPerRow = 3
private val SectionShape = RoundedCornerShape(6.dp)
private val SpiritImageSize = 66.dp

// 컬렉션 하나를 색 있는 헤더(이름, 보유 수)와 3열 정령 목록이 담긴 박스로 보여준다.
@Composable
fun BestiaryCollectionBox(
    section: BestiaryCollectionSection,
    onSpiritClick: (SpiritCollectionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val (headerColor, headerTextColor) = section.collection.headerColors()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, SectionShape)
            .background(SpiritTodoTheme.color.white, SectionShape)
            .border(1.dp, SpiritTodoTheme.color.stroke01, SectionShape)
            .clip(SectionShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(headerColor)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(section.collection.labelRes),
                color = headerTextColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = section.collectedCountText,
                color = headerTextColor,
                fontSize = 14.sp,
                letterSpacing = 1.4.sp
            )
        }

        HorizontalDivider(thickness = 1.dp, color = SpiritTodoTheme.color.stroke01)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            section.spirits.chunked(SpiritsPerRow).forEach { rowSpirits ->
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    repeat(SpiritsPerRow) { index ->
                        val spirit = rowSpirits.getOrNull(index)
                        if (spirit != null) {
                            CollectionSpiritItem(spirit = spirit, onClick = { onSpiritClick(spirit) })
                        } else {
                            // 마지막 줄이 덜 차도 왼쪽부터 같은 칸에 놓이도록 빈 칸을 둔다.
                            Spacer(modifier = Modifier.width(SpiritImageSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BestiaryCollection.headerColors(): Pair<Color, Color> = when (this) {
    BestiaryCollection.NATURE -> SpiritTodoTheme.color.key01Op to SpiritTodoTheme.color.key01B
    BestiaryCollection.SPECIAL -> SpiritTodoTheme.color.key02Op to SpiritTodoTheme.color.key02B
}

// 대표 정령은 이미지 왼쪽 위에 별을 단다. 미발견 정령은 테두리만 있는 실루엣과 ??? 이름만 보여준다.
@Composable
private fun CollectionSpiritItem(
    spirit: SpiritCollectionItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(SpiritImageSize)
            .noRippleClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.size(SpiritImageSize)) {
            if (spirit.isOwned) {
                AsyncImage(
                    model = spirit.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(SpiritImageSize),
                    contentScale = ContentScale.Fit
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.widgetly_unknown_spirit_outline),
                    contentDescription = null
                )
            }

            if (spirit.isRepresentative) {
                Image(
                    painter = painterResource(R.drawable.widgetly_star_12),
                    contentDescription = null
                )
            }
        }

        Text(
            text = if (spirit.isOwned) {
                spirit.spiritName ?: spirit.speciesName
            } else {
                stringResource(R.string.undiscovered_spirit_name)
            },
            fontSize = 10.sp,
            color = if (spirit.isOwned) SpiritTodoTheme.color.font01 else SpiritTodoTheme.color.fontGrey,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (spirit.isOwned) {
            AffectionHearts(level = spirit.affectionLevel)
        }
    }
}
