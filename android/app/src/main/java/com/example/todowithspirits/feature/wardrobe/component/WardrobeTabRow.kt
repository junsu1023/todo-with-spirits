package com.example.todowithspirits.feature.wardrobe.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.wardrobe.model.WardrobeTab
import com.example.todowithspirits.theme.SpiritTodoTheme

private val TabShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
private val TabBorderWidth = 1.dp

// 폴더 탭 모양. 선택된 탭은 아래 흰 영역과 이어지도록 아래 테두리를 지운다.
@Composable
fun WardrobeTabRow(
    tabs: List<WardrobeTab>,
    selectedTab: WardrobeTab,
    onTabSelected: (WardrobeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val whiteColor = SpiritTodoTheme.color.white

    Row(modifier = modifier.fillMaxWidth()) {
        tabs.forEach { tab ->
            val isSelected = tab == selectedTab
            // 선택이 바뀌면 배경/아이콘 색과 하단 테두리가 함께 서서히 바뀐다.
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) SpiritTodoTheme.color.white else SpiritTodoTheme.color.back02,
                label = "WardrobeTabContainerColor"
            )
            val iconColor by animateColorAsState(
                targetValue = if (isSelected) SpiritTodoTheme.color.font02 else SpiritTodoTheme.color.fontGrey,
                label = "WardrobeTabIconColor"
            )
            val bottomCoverAlpha by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0f,
                label = "WardrobeTabBottomCoverAlpha"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(color = containerColor, shape = TabShape)
                    // border는 자식 위에 그려지므로, 하단 테두리를 덮는 흰 줄은 border보다 바깥에서 그린다.
                    .drawWithContent {
                        drawContent()
                        if (bottomCoverAlpha > 0f) {
                            val strokePx = TabBorderWidth.toPx()
                            drawRect(
                                color = whiteColor,
                                topLeft = Offset(strokePx, size.height - strokePx),
                                size = Size(size.width - strokePx * 2, strokePx),
                                alpha = bottomCoverAlpha
                            )
                        }
                    }
                    .border(TabBorderWidth, SpiritTodoTheme.color.stroke01, TabShape)
                    .noRippleClickable { onTabSelected(tab) },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(tab.iconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(iconColor),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
