package com.example.todowithspirits.feature.starter.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.feature.starter.model.StarterSpirit
import com.example.todowithspirits.theme.SpiritTodoTheme

private val CardShape = RoundedCornerShape(4.dp)
private val BadgeShape = RoundedCornerShape(4.dp)

// 정령 선택 카드. 고르면 정령 속성 색으로 테두리와 배경을 칠한다.
@Composable
fun StarterSpiritCard(
    spirit: StarterSpirit,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elementColor = spirit.element.color
    val borderColor = if (isSelected) elementColor.border else SpiritTodoTheme.color.stroke01
    val backgroundColor = if (isSelected) elementColor.border.copy(alpha = 0.08f) else SpiritTodoTheme.color.white
    val descriptionColor = if (isSelected) elementColor.accent else SpiritTodoTheme.color.fontGrey

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(90.dp)
            .clip(CardShape)
            .background(SpiritTodoTheme.color.white)
            .background(backgroundColor)
            .border(1.dp, borderColor, CardShape)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(spirit.imageRes),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-12).dp, y = 16.dp)
                .size(96.dp)
        )

        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(SpiritTodoTheme.color.font01, BadgeShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.widgetly_lotus_28),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                Text(
                    text = stringResource(spirit.nameRes),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpiritTodoTheme.color.font01
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = stringResource(spirit.descriptionRes),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = descriptionColor
            )
        }
    }
}
