package com.example.todowithspirits.feature.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.search.component.SearchField
import com.example.todowithspirits.feature.calendar.model.PlanItemData
import com.example.todowithspirits.feature.search.state.SearchEffect
import com.example.todowithspirits.feature.search.state.SearchEvent
import com.example.todowithspirits.feature.search.state.SearchUiState
import com.example.todowithspirits.feature.search.state.SearchDateGroup
import com.example.todowithspirits.feature.search.viewmodel.SearchViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import java.time.LocalDate

private val SearchHorizontalMargin = 14.dp
private val DateColumnWidth = 31.dp

@Composable
fun SearchRoute(
    navigateBack: () -> Unit,
    navigateToEditTask: (Long) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    ObserveAsEffect(viewModel.effect) { effect ->
        when (effect) {
            SearchEffect.NavigateBack -> navigateBack()
            is SearchEffect.NavigateToEditTask -> navigateToEditTask(effect.taskId)
        }
    }

    SearchScreen(
        uiState = uiState,
        isLoading = isLoading,
        onEvent = viewModel::onEvent
    )
}

// 일정 검색 결과 화면. 날짜별로 묶고, 달이 바뀌면 구분선, 올해가 아닌 연도는 연도 제목을 붙인다.
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    isLoading: Boolean,
    onEvent: (SearchEvent) -> Unit
) {
    val currentYear = LocalDate.now().year
    val groups = uiState.dateGroups
    val listState = rememberLazyListState()

    // 마지막 날짜 묶음이 보이면 다음 페이지를 요청한다. (마지막 항목은 하단 여백)
    // 결과가 적어 붙인 뒤에도 끝이 보이면 다시 요청하도록, 항목 수가 바뀔 때마다 새로 판단한다.
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            if (info.totalItemsCount > 1 && lastVisible >= info.totalItemsCount - 2) info.totalItemsCount else null
        }.collect { reachedEndAt -> if (reachedEndAt != null) onEvent(SearchEvent.LoadMore) }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(SpiritTodoTheme.color.back01)
        .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            TopNaviBar(
                title = stringResource(R.string.search_title),
                leftIconRes = R.drawable.widgetly_back_26,
                onLeftIconClick = { onEvent(SearchEvent.BackClicked) },
                rightIconRes = R.drawable.widgetly_cross_26,
                onRightIconClick = { onEvent(SearchEvent.CloseClicked) }
            )

            SearchField(
                value = uiState.input,
                onValueChange = { onEvent(SearchEvent.InputChanged(it)) },
                onSubmit = { onEvent(SearchEvent.Submitted) },
                modifier = Modifier.padding(start = SearchHorizontalMargin, top = 2.dp, end = SearchHorizontalMargin, bottom = 18.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (uiState.hasSearched && groups.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.widgetly_empty),
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.search_no_result),
                            fontSize = 14.sp,
                            color = SpiritTodoTheme.color.fontGrey
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = SearchHorizontalMargin)
                    ) {
                        itemsIndexed(groups, key = { _, group -> group.date.toString() }) { index, group ->
                            val previous = groups.getOrNull(index - 1)?.date
                            val isNewMonth = previous != null &&
                                (previous.year != group.date.year || previous.month != group.date.month)
                            val showYear = group.date.year != currentYear &&
                                (previous == null || previous.year != group.date.year)

                            Column {
                                when {
                                    previous == null -> Spacer(Modifier.height(0.dp))
                                    isNewMonth -> {
                                        Spacer(Modifier.height(16.dp))
                                        HorizontalDivider(thickness = 1.dp, color = SpiritTodoTheme.color.stroke01)
                                        Spacer(Modifier.height(16.dp))
                                    }
                                    else -> Spacer(Modifier.height(16.dp))
                                }

                                if (showYear) {
                                    Text(
                                        text = stringResource(R.string.year_format, group.date.year),
                                        fontSize = 16.sp,
                                        color = SpiritTodoTheme.color.font01
                                    )

                                    Spacer(Modifier.height(16.dp))
                                }

                                SearchDateGroupRow(
                                    group = group,
                                    onItemClick = { onEvent(SearchEvent.ItemClicked(it)) }
                                )
                            }
                        }

                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }

        LoadingOverlay(isLoading = isLoading)
    }
}

@Composable
private fun SearchDateGroupRow(
    group: SearchDateGroup,
    onItemClick: (Long) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.width(DateColumnWidth)
        ) {
            Text(
                text = stringResource(R.string.month, group.date.monthValue),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01
            )

            Text(
                text = "%02d".format(group.date.dayOfMonth),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            group.items.forEach { item ->
                // 공휴일(id -1)은 할 일이 아니라 수정 화면으로 보내지 않는다.
                SearchResultCard(
                    item = item,
                    onClick = if (item.id >= 0) ({ onItemClick(item.id.toLong()) }) else null
                )
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: PlanItemData,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .then(if (onClick != null) Modifier.noRippleClickable(onClick = onClick) else Modifier)
            .background(SpiritTodoTheme.color.white, RoundedCornerShape(6.dp))
            .border(1.dp, SpiritTodoTheme.color.stroke01, RoundedCornerShape(6.dp))
            .padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 완료 상태 디자인이 없어 캘린더 일정 카드와 같은 표시(회색 + 취소선)를 쓴다.
        Text(
            text = item.title,
            fontSize = 14.sp,
            color =SpiritTodoTheme.color.font01,
            textDecoration = if (item.isDone) TextDecoration.LineThrough else null,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )

        if (item.isImportant) {
            Image(
                painter = painterResource(R.drawable.widgetly_star_14),
                contentDescription = null,
                colorFilter = ColorFilter.tint(SpiritTodoTheme.color.key02)
            )
        }
    }
}
