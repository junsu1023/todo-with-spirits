package com.example.todowithspirits.feature.bestiary.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.SpiritCollectionItem
import com.example.todowithspirits.R
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.theme.SpiritTodoTheme

// 대표 정령은 왼쪽 위에 별을 달아 표시한다. 미발견 정령은 공통 실루엣과 ??? 이름만 보여준다.
@Composable
fun BestiarySpiritCard(
    spirit: SpiritCollectionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.noRippleClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(SpiritTodoTheme.color.white, RoundedCornerShape(8.dp))
                .border(1.dp, SpiritTodoTheme.color.stroke01, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (spirit.isOwned) {
                AsyncImage(
                    model = spirit.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.widgetly_unknown_spirit),
                    contentDescription = null
                )
            }

            if (spirit.isRepresentative) {
                Image(
                    painter = painterResource(R.drawable.widgetly_star_20),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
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

// 호감도 단계만큼 채운 하트 5개. heartWidth를 주면 비율을 유지한 채 그 폭으로 키운다.
@Composable
internal fun AffectionHearts(
    level: Int,
    modifier: Modifier = Modifier,
    heartWidth: Dp = Dp.Unspecified
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        repeat(5) { index ->
            Image(
                painter = painterResource(
                    if (index < level) R.drawable.widgetly_heart_on else R.drawable.widgetly_heart_off
                ),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = if (heartWidth.isSpecified) Modifier.width(heartWidth) else Modifier
            )
        }
    }
}
