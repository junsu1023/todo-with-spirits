package com.example.todowithspirits.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.theme.SpiritTodoTheme

@Composable
fun TopNaviBar(
    modifier: Modifier = Modifier,
    @DrawableRes leftIconRes: Int? = null,
    title: String? = null,
    @DrawableRes rightIconRes: Int? = null,
    onLeftIconClick: (() -> Unit)? = null,
    onRightIconClick: (() -> Unit)? = null,
    isAlarm: Boolean = false,
    rightComposable: (@Composable () -> Unit)? = null,
    leftComposable: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(SpiritTodoTheme.color.transparent),
        contentAlignment = Alignment.Center
    ) {
        if (leftIconRes != null) {
            Image(
                painter = painterResource(leftIconRes),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .noRippleClickable { onLeftIconClick?.invoke() }
            )
        } else if (leftComposable != null) {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                leftComposable()
            }
        }

        if (title != null) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 18.sp,
                    color = SpiritTodoTheme.color.todoTextMain,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Box(
            modifier = Modifier.align(Alignment.CenterEnd),
            contentAlignment = Alignment.Center
        ) {
            if (isAlarm) {
                AlarmIconSection(
                    alarmIconRes = rightIconRes!!,
                    onAlarmClick = onRightIconClick!!,
                    msgCnt = 100
                )
            } else if (rightComposable != null) {
                rightComposable()
            } else if (rightIconRes != null) {
                Image(
                    painter = painterResource(rightIconRes),
                    contentDescription = null,
                    modifier = Modifier.noRippleClickable { onRightIconClick?.invoke() }
                )
            }
        }
    }
}

@Composable
fun AlarmIconSection(
    alarmIconRes: Int,
    onAlarmClick: () -> Unit,
    msgCnt: Int,
    iconSize: Dp = Dp.Unspecified,
    badgeColor: Color = SpiritTodoTheme.color.mainArea
) {
    Box(
        modifier = Modifier.noRippleClickable { onAlarmClick() }
    ) {
        Image(
            painter = painterResource(alarmIconRes),
            contentDescription = null,
            modifier = if (iconSize != Dp.Unspecified) Modifier.size(iconSize) else Modifier
        )

        // 안 읽은 알림이 없으면 배지를 숨긴다
        if (msgCnt > 0) Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 10.dp, y = -5.dp)
                .widthIn(24.dp)
                .heightIn(13.dp)
                .background(badgeColor, RoundedCornerShape(14.dp))
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if(msgCnt > 99) "99+" else msgCnt.toString(),
                color = SpiritTodoTheme.color.onSurfaceColor3,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}