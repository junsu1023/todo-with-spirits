package com.example.todowithspirits.component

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.theme.SpiritTodoTheme

// 제목, 설명과 취소 / 확인 버튼이 있는 확인 팝업.
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    DimPopup(onDismiss = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(SpiritTodoTheme.color.white, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = SpiritTodoTheme.color.font01,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = message,
                fontSize = 14.sp,
                color = SpiritTodoTheme.color.font01,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfirmActionButton(
                    text = stringResource(R.string.cancel),
                    backgroundColor = SpiritTodoTheme.color.back02,
                    textColor = SpiritTodoTheme.color.font01,
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )

                ConfirmActionButton(
                    text = confirmText,
                    backgroundColor = SpiritTodoTheme.color.font01,
                    textColor = SpiritTodoTheme.color.white,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ConfirmActionButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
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
