package com.example.todowithspirits.feature.home.component

import androidx.annotation.DrawableRes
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.todowithspirits.R
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.home.state.HomeTodayTask
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.KoreanHourMinuteFormatter
import com.example.todowithspirits.util.KoreanMonthDayWithDayFormatter
import java.time.LocalDate
import java.time.LocalTime

private val PopupShape = RoundedCornerShape(8.dp)

// 피그마: 바깥쪽 그림자 y 3, blur 14, 검정 10%
private val PopupShadowSpace = 20.dp
private const val PopupShadowAlpha = 0.1f

@Composable
fun TodoDetailPopup(
    task: HomeTodayTask,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // 뒤 화면을 어둡게 덮지 않는다.
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { dialogWindow?.setDimAmount(0f) }

        // Dialog는 별도 window라 테마의 360dp 기준 스케일이 빠지므로 다시 적용한다.
        SpiritTodoTheme {
            Box(
                modifier = Modifier
                    // Dialog window는 내용 크기만큼만 그려서, 그림자가 잘리지 않도록 퍼지는 만큼 여백을 둔다.
                    .padding(PopupShadowSpace)
                    .width(308.dp)
                    .dropShadow(
                        shape = PopupShape,
                        shadow = Shadow(
                            radius = 14.dp,
                            color = SpiritTodoTheme.color.dimColor.copy(alpha = PopupShadowAlpha),
                            offset = DpOffset(x = 0.dp, y = 3.dp)
                        )
                    )
                    .background(SpiritTodoTheme.color.white, PopupShape)
                    .border(1.dp, SpiritTodoTheme.color.stroke01, PopupShape)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Title(
                        title = task.title,
                        isImportant = task.isImportant,
                        modifier = Modifier.padding(horizontal = 28.dp)
                    )

                    Spacer(Modifier.height(4.dp))

                    Detail(task.date, task.time)

                    Spacer(Modifier.height(18.dp))

                    ActionButtonArea(onDelete, onEdit)
                }

                CloseButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}
@Composable
private fun CloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(R.drawable.widgetly_cross_24),
        contentDescription = null,
        colorFilter = ColorFilter.tint(SpiritTodoTheme.color.stroke01),
        modifier = modifier
            .padding(top = 2.dp, end = 4.dp)
            .noRippleClickable(onClick = onClick)
            .padding(8.dp)
    )
}

@Composable
private fun Title(
    title: String,
    isImportant: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = SpiritTodoTheme.color.font01,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false)
        )

        if (isImportant) {
            Image(
                painter = painterResource(R.drawable.widgetly_start_14),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                colorFilter = ColorFilter.tint(SpiritTodoTheme.color.key02)
            )
        }
    }
}

@Composable
private fun Detail(date: LocalDate, time: LocalTime?) {
    Text(
        text = buildString {
            append(date.format(KoreanMonthDayWithDayFormatter))
            time?.let { append(" ${it.format(KoreanHourMinuteFormatter)}") }
        },
        fontSize = 14.sp,
        color = SpiritTodoTheme.color.fontGrey,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun ActionButtonArea(
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TodoDetailActionButton(
            iconRes = R.drawable.widgetly_trash_20,
            label = stringResource(R.string.delete),
            color = SpiritTodoTheme.color.colorSub02,
            onClick = onDelete,
            modifier = Modifier.weight(1f)
        )

        TodoDetailActionButton(
            iconRes = R.drawable.widgetly_pencil_20,
            label = stringResource(R.string.modify),
            color = SpiritTodoTheme.color.font01,
            onClick = onEdit,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TodoDetailActionButton(
    @DrawableRes iconRes: Int,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(56.dp)
            .background(SpiritTodoTheme.color.white, RoundedCornerShape(6.dp))
            .border(0.5.dp, color, RoundedCornerShape(6.dp))
            .noRippleClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null
        )

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}
