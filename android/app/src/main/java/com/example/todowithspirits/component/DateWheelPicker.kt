package com.example.todowithspirits.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import java.time.LocalDate
import java.time.YearMonth

private val DateWheelYears = 1900..2100
private val DateWheelFontSize = 22.sp

// 연/월/일 휠. TimeWheelPicker와 같은 원통형 휠을 쓴다.
@Composable
fun DateWheelPicker(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.monthValue) }
    var day by remember { mutableIntStateOf(initialDate.dayOfMonth) }
    val daysInMonth = YearMonth.of(year, month).lengthOfMonth()
    val currentOnDateSelected by rememberUpdatedState(onDateSelected)

    // 2월 30일처럼 달에 없는 날은 그 달의 마지막 날로 맞춘다.
    fun notify() = currentOnDateSelected(LocalDate.of(year, month, day.coerceAtMost(daysInMonth(year, month))))

    val yearFormat = stringResource(R.string.wheel_year)
    val monthFormat = stringResource(R.string.wheel_month)
    val dayFormat = stringResource(R.string.wheel_day)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelColumn(
            items = DateWheelYears.toList(),
            initialIndex = year - DateWheelYears.first,
            onItemSelected = {
                year = it
                notify()
            },
            modifier = Modifier.width(73.dp),
            isLooping = false,
            fontSize = DateWheelFontSize,
            label = { yearFormat.format(it) }
        )

        WheelColumn(
            items = (1..12).toList(),
            initialIndex = month - 1,
            onItemSelected = {
                month = it
                notify()
            },
            modifier = Modifier.width(50.dp),
            fontSize = DateWheelFontSize,
            label = { monthFormat.format(it) }
        )

        // 달마다 날 수가 달라 항목 수가 바뀌면 휠을 새로 만든다.
        key(daysInMonth) {
            WheelColumn(
                items = (1..daysInMonth).toList(),
                initialIndex = day.coerceAtMost(daysInMonth) - 1,
                onItemSelected = {
                    day = it
                    notify()
                },
                modifier = Modifier.width(50.dp),
                fontSize = DateWheelFontSize,
                label = { dayFormat.format(it) }
            )
        }
    }
}

private fun daysInMonth(year: Int, month: Int): Int = YearMonth.of(year, month).lengthOfMonth()
