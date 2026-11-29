package com.example.todowithspirits.feature.bestiary.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.bestiary.model.BestiaryTab
import com.example.todowithspirits.theme.SpiritTodoTheme

// 선택된 탭은 진한 글자와 아래 밑줄로, 나머지는 회색 글자로 보여준다.
@Composable
fun BestiaryTabRow(
    tabs: List<BestiaryTab>,
    selectedTab: BestiaryTab,
    onTabSelected: (BestiaryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEach { tab ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .noRippleClickable { onTabSelected(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    val textColor by animateColorAsState(
                        targetValue = if (tab == selectedTab) SpiritTodoTheme.color.font01 else SpiritTodoTheme.color.fontGrey,
                        label = "BestiaryTabTextColor"
                    )

                    Text(
                        text = stringResource(tab.labelRes),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val tabWidth = maxWidth / tabs.size
            // 선택이 바뀌면 밑줄이 이전 탭 자리에서 새 탭 자리로 미끄러지듯 이동한다.
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * tabs.indexOf(selectedTab),
                label = "BestiaryTabIndicatorOffset"
            )

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(SpiritTodoTheme.color.stroke01, CircleShape)
            )

            Spacer(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .height(2.dp)
                    .background(SpiritTodoTheme.color.font01, CircleShape)
            )
        }
    }
}
