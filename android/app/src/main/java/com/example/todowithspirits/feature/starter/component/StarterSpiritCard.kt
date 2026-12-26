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
import androidx.compose.foundation.layout.padding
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
import coil.compose.AsyncImage
import com.example.todowithspirits.R
import com.example.todowithspirits.feature.starter.model.StarterSpirit
import com.example.todowithspirits.theme.SpiritTodoTheme

private val CardShape = RoundedCornerShape(8.dp)

// 정령 선택 카드. 고르면 정령 속성 색으로 테두리와 배경을 칠한다.
@Composable
fun StarterSpiritCard(
    spirit: StarterSpirit,
    imageUrl: String?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elementColor = spirit.element.color
    val borderColor = if (isSelected) elementColor.border else SpiritTodoTheme.color.stroke01
    val backgroundColor = if (isSelected) elementColor.border.copy(alpha = 0.08f) else SpiritTodoTheme.color.white
    val descriptionColor = SpiritTodoTheme.color.font02

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(CardShape)
            .background(SpiritTodoTheme.color.white)
            .background(backgroundColor)
            .border(1.dp, borderColor, CardShape)
            .clickable(onClick = onClick)
    ) {
        // 서버 이미지가 없거나 불러오지 못하면 카드의 기본 이미지를 보여준다.
        val defaultImage = painterResource(spirit.imageRes)
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            placeholder = defaultImage,
            error = defaultImage,
            fallback = defaultImage,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, top = 10.dp)
        )

        Column(modifier = Modifier.padding(start = 18.dp, top = 15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.widgetly_lotus_20),
                    contentDescription = null,
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    text = stringResource(spirit.nameRes),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpiritTodoTheme.color.font01
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(spirit.descriptionRes),
                fontSize = 12.sp,
                lineHeight = 14.sp,
                color = descriptionColor
            )
        }
    }
}
