package com.example.todowithspirits.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.theme.SpiritTodoTheme

@Composable
fun TaskFilterBar(
    checkLabel: String,
    isChecked: Boolean,
    onCheckToggled: () -> Unit,
    sortLabel: String,
    sortLabels: List<String>,
    onSortSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.noRippleClickable(onClick = onCheckToggled),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpiritsTodoCheckbox(
                checked = isChecked,
                onCheckedChange = { onCheckToggled() },
                checkedIcon = painterResource(R.drawable.widgetly_checkbox_on_16),
                uncheckedIcon = painterResource(R.drawable.widgetly_checkbox_off_16)
            )

            Text(
                text = checkLabel,
                color = SpiritTodoTheme.color.font01,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        SortDropdown(
            sortLabel = sortLabel,
            sortLabels = sortLabels,
            onSortSelected = onSortSelected
        )
    }
}

// "호감도 순 ⌄"처럼 현재 정렬과 펼침 아이콘을 보여주고, 누르면 정렬 목록을 띄운다.
@Composable
fun SortDropdown(
    sortLabel: String,
    sortLabels: List<String>,
    onSortSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    SpiritsTodoDropdown(
        value = sortLabel,
        options = sortLabels,
        onOptionSelected = { label ->
            sortLabels.indexOf(label).takeIf { it >= 0 }?.let(onSortSelected)
        },
        modifier = modifier,
        dropdownWidth = 96.dp,
        dropdownGap = 6.dp,
        itemVerticalPadding = 10.dp,
        selectedOptionColor = SpiritTodoTheme.color.key02
    ) { expand ->
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.noRippleClickable { expand() }
        ) {
            Text(
                text = sortLabel,
                color = SpiritTodoTheme.color.font01,
                fontSize = 14.sp,
                modifier = Modifier.offset(y = (-1).dp)
            )

            Image(
                painter = painterResource(R.drawable.widgetly_down_16),
                contentDescription = null
            )
        }
    }
}
