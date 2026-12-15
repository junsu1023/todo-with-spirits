package com.example.todowithspirits.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.todowithspirits.R
import com.example.todowithspirits.theme.SpiritTodoTheme

// 기기 캘린더(삼성/구글) 일정 표시. 완료할 수 없어 일정 목록의 체크박스 자리에 둔다.
@Composable
fun DeviceCalendarIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.widgetly_calendar_20),
        contentDescription = null,
        colorFilter = ColorFilter.tint(SpiritTodoTheme.color.font02),
        modifier = modifier.size(18.dp)
    )
}
