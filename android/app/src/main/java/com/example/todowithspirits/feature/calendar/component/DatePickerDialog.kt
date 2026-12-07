package com.example.todowithspirits.feature.calendar.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.component.DateWheelPicker
import com.example.todowithspirits.component.DimPopup
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.theme.SpiritTodoTheme
import java.time.LocalDate

// 캘린더 상단 연월을 눌렀을 때 뜨는 날짜 선택 팝업. 확인을 눌러야 선택한 날짜가 반영된다.
@Composable
fun DatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    var pickedDate by remember { mutableStateOf(initialDate) }

    DimPopup(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(SpiritTodoTheme.color.white, RoundedCornerShape(8.dp))
                .padding(horizontal = 50.dp, vertical = 18.dp)
        ) {
            DateWheelPicker(
                initialDate = initialDate,
                onDateSelected = { pickedDate = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatePickerButton(
                    text = stringResource(R.string.cancel),
                    backgroundColor = SpiritTodoTheme.color.back02,
                    textColor = SpiritTodoTheme.color.font01,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )

                DatePickerButton(
                    text = stringResource(R.string.check),
                    backgroundColor = SpiritTodoTheme.color.font01,
                    textColor = SpiritTodoTheme.color.white,
                    onClick = { onConfirm(pickedDate) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DatePickerButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}
