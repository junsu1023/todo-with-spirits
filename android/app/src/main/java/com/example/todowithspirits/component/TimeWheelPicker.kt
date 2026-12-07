package com.example.todowithspirits.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.theme.SpiritTodoTheme
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ITEM_HEIGHT = 45.dp
private const val VISIBLE_ITEMS_COUNT = 3
private const val REPEAT_COUNT = 300

@Composable
fun TimeWheelPicker(
    initialHour: Int = 0,
    initialMinute: Int = 0,
    onTimeSelected: (Int, Int) -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(initialHour) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ITEM_HEIGHT * VISIBLE_ITEMS_COUNT),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp)
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(81.dp))
                .background(SpiritTodoTheme.color.back02)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            WheelColumn(
                items = (0..23).toList(),
                initialIndex = initialHour,
                onItemSelected = {
                    selectedHour = it
                    onTimeSelected(selectedHour, selectedMinute)
                }
            )

            WheelSeparator(modifier = Modifier.padding(horizontal = 16.dp))

            WheelColumn(
                items = (0..59).toList(),
                initialIndex = initialMinute,
                onItemSelected = {
                    selectedMinute = it
                    onTimeSelected(selectedHour, selectedMinute)
                }
            )
        }
    }
}

// isLooping이 false면 처음과 끝이 이어지지 않는다(연도처럼 끝이 있는 값).
@Composable
internal fun WheelColumn(
    items: List<Int>,
    initialIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier.width(35.dp),
    isLooping: Boolean = true,
    fontSize: TextUnit = 28.sp,
    label: (Int) -> String = { it.toString().padStart(2, '0') }
) {
    val itemCount = items.size
    val totalItems = if (isLooping) itemCount * REPEAT_COUNT else itemCount
    val middleOffset = if (isLooping) (REPEAT_COUNT / 2) * itemCount else 0
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = middleOffset + initialIndex)
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()
    val selectedIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    val currentOnItemSelected by rememberUpdatedState(onItemSelected)

    // 칸을 지날 때마다 알리면 스크롤 중에 화면 전체가 계속 다시 그려져 끊긴다. 스크롤이 멈춘 뒤 한 번만 알린다.
    LaunchedEffect(listState) {
        var reportedIndex = listState.firstVisibleItemIndex
        snapshotFlow { listState.isScrollInProgress }
            .filter { inProgress -> !inProgress }
            .collect {
                val index = listState.firstVisibleItemIndex
                if (index != reportedIndex) {
                    reportedIndex = index
                    currentOnItemSelected(items[index % itemCount])
                }
            }
    }

    Box(
        modifier = modifier.height(ITEM_HEIGHT * VISIBLE_ITEMS_COUNT),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = snapFlingBehavior,
            // 가운데 칸 위아래로 반씩 비워 첫 번째 보이는 항목이 곧 가운데(선택된) 항목이 되게 한다.
            contentPadding = PaddingValues(vertical = ITEM_HEIGHT * (VISIBLE_ITEMS_COUNT / 2)),
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(
                count = totalItems,
                key = { it }
            ) { index ->
                val actualIndex = index % itemCount

                Box(
                    modifier = Modifier
                        .height(ITEM_HEIGHT)
                        .fillMaxWidth()
                        // 그리기 단계에서만 스크롤 위치를 읽어, 스크롤 중에는 다시 구성하지 않고 변형만 다시 그린다.
                        .graphicsLayer {
                            val layoutInfo = listState.layoutInfo
                            val visibleItem = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                            if (visibleItem != null) {
                                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                                applyWheelTransform((visibleItem.offset + visibleItem.size / 2f) - viewportCenter)
                            }
                        }
                        .noRippleClickable {
                            scope.launch { listState.animateScrollToItem(index) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label(items[actualIndex]),
                        fontSize = fontSize,
                        fontWeight = FontWeight.Medium,
                        color = if(selectedIndex == index) SpiritTodoTheme.color.font01
                                else SpiritTodoTheme.color.font02
                    )
                }
            }
        }
    }
}

@Composable
private fun WheelSeparator(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        repeat(VISIBLE_ITEMS_COUNT) { row ->
            val rowFromCenter = row - VISIBLE_ITEMS_COUNT / 2

            Box(
                modifier = Modifier
                    .height(ITEM_HEIGHT)
                    .graphicsLayer { applyWheelTransform(rowFromCenter * ITEM_HEIGHT.toPx()) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ":",
                    fontSize = 28.sp,
                    color = if (rowFromCenter == 0) SpiritTodoTheme.color.font01 else SpiritTodoTheme.color.font02
                )
            }
        }
    }
}

// 보이는 칸 수만큼이 원통의 앞쪽 반 바퀴에 감기도록 반지름을 정하고, 가운데에서 떨어진 거리만큼 원통을 돌린 것처럼 그린다.
// 항목을 원통 위 위치(R·sinθ)로 당기고 θ만큼 눕혀, 칸 수가 바뀌어도 가장자리 항목이 원통 끝에 자연스럽게 붙는다.
private fun GraphicsLayerScope.applyWheelTransform(distanceFromCenter: Float) {
    val radius = ITEM_HEIGHT.toPx() * VISIBLE_ITEMS_COUNT / PI.toFloat()
    val angle = (distanceFromCenter / radius).coerceIn(-PI.toFloat() / 2, PI.toFloat() / 2)

    rotationX = Math.toDegrees(angle.toDouble()).toFloat()
    translationY = radius * sin(angle) - distanceFromCenter
    alpha = cos(angle).coerceIn(0f, 1f).let { 0.3f + 0.7f * it }
    cameraDistance = 16f * density
}
