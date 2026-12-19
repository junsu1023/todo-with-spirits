package com.example.todowithspirits.feature.wardrobe

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.todowithspirits.R
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.wardrobe.component.WardrobeItemCell
import com.example.todowithspirits.feature.wardrobe.component.WardrobeNoneCell
import com.example.todowithspirits.feature.wardrobe.component.WardrobeTabRow
import com.example.todowithspirits.feature.wardrobe.state.WardrobeEffect
import com.example.todowithspirits.feature.wardrobe.state.WardrobeEvent
import com.example.todowithspirits.feature.wardrobe.state.WardrobeUiState
import com.example.todowithspirits.feature.wardrobe.viewmodel.WardrobeViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import com.example.todowithspirits.util.ToastUtil

private const val GridColumnCount = 4
private val TabRowHeight = 38.dp
// 예전 세로 배치(위 34 + 정령 180 + 버튼 위 53 + 버튼 44 + 아래 16)와 같은 높이
private val PreviewHeight = 327.dp
private val SpiritTopPadding = 120.dp

@Composable
fun WardrobeRoute(
    navigateBack: () -> Unit,
    viewModel: WardrobeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.errorMsg.collect { message -> ToastUtil.show(context, message) }
    }

    ObserveAsEffect(viewModel.effect) { effect ->
        when (effect) {
            WardrobeEffect.NavigateBack -> navigateBack()
        }
    }

    WardrobeScreen(uiState = uiState, isLoading = isLoading, onEvent = viewModel::onEvent)
}

// 정령 미리보기와 버튼은 스크롤되면 위로 사라지고, 탭은 상단에 고정된 채 아이템 그리드만 이어서 스크롤된다.
@Composable
fun WardrobeScreen(
    uiState: WardrobeUiState,
    isLoading: Boolean,
    onEvent: (WardrobeEvent) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        WardrobeContent(uiState = uiState, onEvent = onEvent)
        LoadingOverlay(isLoading = isLoading)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WardrobeContent(
    uiState: WardrobeUiState,
    onEvent: (WardrobeEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpiritTodoTheme.color.back01)
    ) {
        TopNaviBar(
            leftIconRes = R.drawable.widgetly_back_24,
            title = stringResource(R.string.wardrobe_title),
            onLeftIconClick = { onEvent(WardrobeEvent.BackClicked) }
        )

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            // 아이템이 적어도 탭 아래 흰 영역이 화면 끝까지 이어지도록 최소 높이를 준다.
            val gridMinHeight = maxHeight - TabRowHeight

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    WardrobePreview(
                        spiritName = uiState.spiritName,
                        spiritImageUrl = uiState.spiritImageUrl,
                        isConfirmEnabled = uiState.isConfirmEnabled,
                        onEvent = onEvent
                    )
                }

                stickyHeader {
                    WardrobeTabRow(
                        tabs = uiState.tabs,
                        selectedTab = uiState.selectedTab,
                        onTabSelected = { onEvent(WardrobeEvent.TabSelected(it)) },
                        modifier = Modifier.background(SpiritTodoTheme.color.back01)
                    )
                }

                item {
                    WardrobeItemGrid(
                        uiState = uiState,
                        onEvent = onEvent,
                        modifier = Modifier.heightIn(min = gridMinHeight)
                    )
                }
            }
        }
    }
}

// 정령과 버튼을 겹쳐 놓아, 영역 크기를 바꾸지 않고 정령을 옷걸이 아래(아래 선반 위)에 세운다.
@Composable
private fun WardrobePreview(
    spiritName: String,
    spiritImageUrl: String?,
    isConfirmEnabled: Boolean,
    onEvent: (WardrobeEvent) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(PreviewHeight)
    ) {
        // 옷장 배경은 미리보기 영역(약 11:10)과 같은 비율로 만든 이미지라 거의 잘리지 않는다.
        Image(
            painter = painterResource(R.drawable.widgetly_wardrobe_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        // TODO: 착용 아이템을 입힌 정령 이미지로 바꾼다. 지금은 홈과 같은 대표 정령 이미지다.
        // 대표 정령을 받기 전에는 다른 정령이 잠깐 보이지 않도록 비워 둔다.
        AsyncImage(
            model = spiritImageUrl,
            contentDescription = spiritName,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = SpiritTopPadding)
                .size(180.dp)
                .padding(horizontal = 19.dp, vertical = 10.dp)
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WardrobeActionButton(
                iconRes = R.drawable.widgetly_store_28,
                containerColor = SpiritTodoTheme.color.key02,
                onClick = { onEvent(WardrobeEvent.StoreClicked) }
            )

            WardrobeActionButton(
                iconRes = R.drawable.widgetly_reset_28,
                containerColor = SpiritTodoTheme.color.font02,
                onClick = { onEvent(WardrobeEvent.ResetClicked) }
            )

            Spacer(modifier = Modifier.weight(1f))

            WardrobeActionButton(
                iconRes = R.drawable.widgetly_check_24,
                containerColor = if (isConfirmEnabled) SpiritTodoTheme.color.key01 else SpiritTodoTheme.color.fontGrey,
                onClick = { onEvent(WardrobeEvent.ConfirmClicked) },
                enabled = isConfirmEnabled
            )
        }
    }
}

@Composable
private fun WardrobeActionButton(
    @DrawableRes iconRes: Int,
    containerColor: Color,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(containerColor, RoundedCornerShape(6.dp))
            .noRippleClickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null
        )
    }
}

@Composable
private fun WardrobeItemGrid(
    uiState: WardrobeUiState,
    onEvent: (WardrobeEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIds = uiState.selectedItemIds.values
    // 맨 앞 '없음' 칸을 null로 두고 아이템과 함께 4개씩 끊어 행을 만든다.
    val rows = (listOf(null) + uiState.visibleItems).chunked(GridColumnCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SpiritTodoTheme.color.white)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    val cellModifier = Modifier.weight(1f)
                    if (item == null) {
                        WardrobeNoneCell(
                            isSelected = uiState.isNoneSelected,
                            onClick = { onEvent(WardrobeEvent.NoneClicked) },
                            modifier = cellModifier
                        )
                    } else {
                        WardrobeItemCell(
                            item = item,
                            isSelected = item.id in selectedIds,
                            onClick = { onEvent(WardrobeEvent.ItemClicked(item.id)) },
                            onFavoriteClick = { onEvent(WardrobeEvent.FavoriteToggled(item.id)) },
                            modifier = cellModifier
                        )
                    }
                }
                // 마지막 행이 덜 찼을 때 칸 크기가 늘어나지 않도록 빈 자리를 채운다.
                repeat(GridColumnCount - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}