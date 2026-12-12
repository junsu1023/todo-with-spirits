package com.example.todowithspirits.feature.bestiary.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.todowithspirits.R
import com.example.todowithspirits.component.DimPopup
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.bestiary.model.BestiarySpiritDetail
import com.example.todowithspirits.feature.bestiary.model.TraitSlotCount
import com.example.todowithspirits.theme.SpiritElementColor
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.KoreanDotDateFormatter

private val OuterShape = RoundedCornerShape(12.dp)
private val InnerShape = RoundedCornerShape(8.dp)
private val TagShape = RoundedCornerShape(4.dp)

// 도감에서 정령을 누르면 띄운다. 보유한 정령은 속성 색의 상세 카드, 미발견 정령은 힌트 카드를 보여준다.
@Composable
fun BestiarySpiritDetailModal(
    detail: BestiarySpiritDetail,
    onDismiss: () -> Unit,
    onRepresentativeClick: (spiritId: Long) -> Unit
) {
    DimPopup(onDismiss = onDismiss) {
        val cardModifier = Modifier
            .padding(horizontal = 28.dp)
            .fillMaxWidth()

        when (detail) {
            is BestiarySpiritDetail.Owned -> OwnedSpiritCard(
                detail = detail,
                onClose = onDismiss,
                onRepresentativeClick = { onRepresentativeClick(detail.spiritId) },
                modifier = cardModifier
            )
            is BestiarySpiritDetail.Undiscovered -> HintCard(detail, onDismiss, cardModifier)
        }
    }
}

@Composable
private fun OwnedSpiritCard(
    detail: BestiarySpiritDetail.Owned,
    onClose: () -> Unit,
    onRepresentativeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = detail.element.color

    Box(
        modifier = modifier
            .shadow(4.dp, OuterShape)
            .background(colors.frame, OuterShape)
            .border(1.dp, colors.border, OuterShape)
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        0.24f to SpiritTodoTheme.color.white,
                        0.69f to colors.gradientMiddle,
                        1f to colors.gradientBottom
                    ),
                    shape = InnerShape
                )
                .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OwnedSpiritHeader(detail = detail, closeTint = colors.accent, onClose = onClose)

            AsyncImage(
                model = detail.imageUrl,
                contentDescription = detail.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(160.dp)
            )

            AffectionHearts(
                level = detail.affectionLevel,
                heartWidth = 16.dp,
                modifier = Modifier.padding(top = 8.dp)
            )

            SpiritTraitRow(
                detail = detail,
                colors = colors,
                modifier = Modifier.padding(top = 16.dp)
            )

            Column(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .background(SpiritTodoTheme.color.white, InnerShape)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = detail.benefit,
                    fontSize = 11.sp,
                    color = colors.accent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = detail.description,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = SpiritTodoTheme.color.font01,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 컬렉션 배지(46dp) 바로 아래. 정령 이미지를 밀어내지 않도록 카드 위에 겹쳐 둔다.
        RepresentativeButton(
            isRepresentative = detail.isRepresentative,
            onClick = onRepresentativeClick,
            modifier = Modifier.padding(start = 12.dp, top = 66.dp)
        )
    }
}

// 초록이면 이미 대표 정령, 회색을 누르면 대표 정령으로 바뀐다.
@Composable
private fun RepresentativeButton(
    isRepresentative: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = if(isRepresentative) painterResource(R.drawable.widgetly_representative_button) else painterResource(R.drawable.widgetly_not_representative_button),
            contentDescription = null
        )
    }
}

@Composable
private fun OwnedSpiritHeader(
    detail: BestiarySpiritDetail.Owned,
    closeTint: Color,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // TODO: 컬렉션(자연 등)마다 배지 아이콘이 달라지면 데이터에 맞춰 바꾼다.
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(SpiritTodoTheme.color.font01, InnerShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.widgetly_lotus_20),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(
                    text = detail.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpiritTodoTheme.color.font01
                )
                Text(
                    text = stringResource(
                        R.string.bestiary_acquired_date_format,
                        detail.acquiredDate.format(KoreanDotDateFormatter)
                    ),
                    fontSize = 10.sp,
                    color = SpiritTodoTheme.color.fontGrey
                )
            }
        }

        CloseIcon(
            tint = closeTint,
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

// 왼쪽은 특성 경험치(단계만큼 진하게 채운 아이콘 3칸), 오른쪽은 취미(진한 태그) / 성격(연한 태그).
@Composable
private fun SpiritTraitRow(
    detail: BestiarySpiritDetail.Owned,
    colors: SpiritElementColor,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TraitColumn(
            label = stringResource(R.string.bestiary_trait_exp),
            labelColor = colors.accent,
            modifier = Modifier.weight(1f)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(TraitSlotCount) { index ->
                    Image(
                        painter = painterResource(detail.element.traitIconRes),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (index < detail.traitLevel) colors.accent else colors.accentLight
                        ),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(colors.accentLight)
        )

        TraitColumn(
            label = stringResource(R.string.bestiary_hobby_personality),
            labelColor = colors.accent,
            modifier = Modifier.weight(1f)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                SpiritTag(text = detail.hobby, containerColor = colors.accent)
                SpiritTag(text = detail.personality, containerColor = colors.accentLight)
            }
        }
    }
}

@Composable
private fun TraitColumn(
    label: String,
    labelColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = label, fontSize = 12.sp, color = labelColor)
        Box(modifier = Modifier.height(26.dp), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun SpiritTag(text: String, containerColor: Color) {
    Box(
        modifier = Modifier
            .height(22.dp)
            .background(containerColor, TagShape)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SpiritTodoTheme.color.white,
            maxLines = 1
        )
    }
}

@Composable
private fun HintCard(
    detail: BestiarySpiritDetail.Undiscovered,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(4.dp, InnerShape)
            .background(SpiritTodoTheme.color.white, InnerShape)
            .border(1.dp, SpiritTodoTheme.color.stroke01, InnerShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.bestiary_hint_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01
            )

            Image(
                painter = painterResource(R.drawable.widgetly_unknown_spirit_outline),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .size(90.dp)
            )

            Text(
                text = detail.hint,
                fontSize = 14.sp,
                color = SpiritTodoTheme.color.fontGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)
            )
        }

        CloseIcon(
            tint = SpiritTodoTheme.color.stroke01,
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun CloseIcon(
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(R.drawable.widgetly_cross_24),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.noRippleClickable(onClick = onClick)
    )
}
