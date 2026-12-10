package com.example.todowithspirits.feature.search.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.TaskSearchHistory
import com.example.todowithspirits.R
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.theme.Pretendard
import com.example.todowithspirits.theme.SpiritTodoTheme

// 캘린더 검색 패널 (피그마 Calendar3): 검색창 + 최근 검색어. 열리면 검색창에 바로 포커스한다.
@Composable
fun SearchPanel(
    input: String,
    recentSearches: List<TaskSearchHistory>,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRecentClick: (String) -> Unit,
    onRecentRemove: (Long) -> Unit,
    onRecentClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier
        .background(SpiritTodoTheme.color.back01)
        .padding(start = 18.dp, top = 10.dp, end = 18.dp, bottom = 24.dp)
    ) {
        SearchField(
            value = input,
            onValueChange = onInputChange,
            onSubmit = onSubmit,
            autoFocus = true
        )

        if (recentSearches.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.recent_search),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpiritTodoTheme.color.font02,
                    modifier = Modifier.weight(1f)
                )

                // 피그마 호출 한도로 색을 확인하지 못해 스크린샷 기준으로 맞췄다.
                Text(
                    text = stringResource(R.string.clear_all),
                    fontSize = 14.sp,
                    color = SpiritTodoTheme.color.font01,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.noRippleClickable(onClick = onRecentClear)
                )
            }

            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recentSearches.forEach { history ->
                    RecentSearchChip(
                        text = history.keyword,
                        onClick = { onRecentClick(history.keyword) },
                        onRemove = { onRecentRemove(history.historyId) }
                    )
                }
            }
        }
    }
}

// 캘린더 검색 패널과 일정 검색 화면이 함께 쓰는 검색창. 검색 아이콘 / 키보드 검색으로 onSubmit.
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    if (autoFocus) {
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .background(SpiritTodoTheme.color.white, RoundedCornerShape(6.dp))
            .border(
                width = 1.dp,
                color = if (isFocused) SpiritTodoTheme.color.font01 else SpiritTodoTheme.color.stroke01,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(fontFamily = Pretendard, fontSize = 14.sp, color = SpiritTodoTheme.color.font01),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            fontSize = 14.sp,
                            color = SpiritTodoTheme.color.fontGrey
                        )
                    }

                    innerTextField()
                }
            }
        )

        // 입력 중에는 PlainTextField처럼 지우기 아이콘을 보여 준다.
        if (isFocused && value.isNotEmpty()) {
            Image(
                painter = painterResource(R.drawable.widgetly_cross_20),
                contentDescription = null,
                modifier = Modifier.noRippleClickable { onValueChange("") }
            )
        } else {
            Image(
                painter = painterResource(R.drawable.widgetly_search_20),
                contentDescription = null,
                modifier = Modifier.noRippleClickable(onClick = onSubmit)
            )
        }
    }
}

@Composable
private fun RecentSearchChip(
    text: String,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .background(SpiritTodoTheme.color.transparent, RoundedCornerShape(17.dp))
            .border(1.dp,SpiritTodoTheme.color.fontGrey, RoundedCornerShape(17.dp))
            .noRippleClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 3.5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            color = SpiritTodoTheme.color.font01
        )

        Image(
            painter = painterResource(R.drawable.widgetly_cross_24),
            contentDescription = null,
            colorFilter = ColorFilter.tint(SpiritTodoTheme.color.fontGrey),
            modifier = Modifier
                .size(12.dp)
                .noRippleClickable(onClick = onRemove)
        )
    }
}
