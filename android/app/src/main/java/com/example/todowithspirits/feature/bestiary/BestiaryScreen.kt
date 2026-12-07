package com.example.todowithspirits.feature.bestiary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.SpiritCollectionItem
import com.example.todowithspirits.R
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.SortDropdown
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.feature.bestiary.component.BestiaryCollectionBox
import com.example.todowithspirits.feature.bestiary.component.BestiarySpiritCard
import com.example.todowithspirits.feature.bestiary.component.BestiarySpiritDetailModal
import com.example.todowithspirits.feature.bestiary.component.BestiaryTabRow
import com.example.todowithspirits.feature.bestiary.model.BestiaryTab
import com.example.todowithspirits.feature.bestiary.state.BestiaryCollectionSection
import com.example.todowithspirits.feature.bestiary.state.BestiaryEffect
import com.example.todowithspirits.feature.bestiary.state.BestiaryEvent
import com.example.todowithspirits.feature.bestiary.state.BestiaryUiState
import com.example.todowithspirits.feature.bestiary.viewmodel.BestiaryViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import com.example.todowithspirits.util.ToastUtil

@Composable
fun BestiaryRoute(
    navigateBack: () -> Unit,
    viewModel: BestiaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.errorMsg.collect { message -> ToastUtil.show(context, message) }
    }

    ObserveAsEffect(viewModel.effect) { effect ->
        when (effect) {
            BestiaryEffect.NavigateBack -> navigateBack()
        }
    }

    BestiaryScreen(
        uiState = uiState,
        isLoading = isLoading,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun BestiaryScreen(
    uiState: BestiaryUiState,
    isLoading: Boolean,
    onEvent: (BestiaryEvent) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SpiritTodoTheme.color.back01)
                .navigationBarsPadding()
        ) {
            TopNaviBar(
                leftIconRes = R.drawable.widgetly_back_26,
                title = stringResource(R.string.spirit_bestiary_title),
                onLeftIconClick = { onEvent(BestiaryEvent.BackClicked) }
            )

            BestiaryTabRow(
                tabs = uiState.tabs,
                selectedTab = uiState.selectedTab,
                onTabSelected = { onEvent(BestiaryEvent.TabSelected(it)) },
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .padding(top = 6.dp)
            )

            when (uiState.selectedTab) {
                BestiaryTab.ALL -> AllSpiritsContent(
                    uiState = uiState,
                    onEvent = onEvent,
                    modifier = Modifier.weight(1f)
                )
                BestiaryTab.CATEGORY -> CollectionContent(
                    sections = uiState.collectionSections,
                    onSpiritClick = { onEvent(BestiaryEvent.SpiritClicked(it.speciesId)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        uiState.selectedSpiritDetail?.let { detail ->
            BestiarySpiritDetailModal(
                detail = detail,
                onDismiss = { onEvent(BestiaryEvent.SpiritDetailDismissed) },
                onRepresentativeClick = { spiritId -> onEvent(BestiaryEvent.RepresentativeClicked(spiritId)) }
            )
        }

        LoadingOverlay(isLoading = isLoading)
    }
}

// 전체 탭. 보유 수와 정렬을 위에 두고 전체 정령 종류를 3열 격자로 보여준다.
@Composable
private fun AllSpiritsContent(
    uiState: BestiaryUiState,
    onEvent: (BestiaryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .padding(start = 18.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.collectedCountText,
                color = SpiritTodoTheme.color.font01,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.4.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            SortDropdown(
                sortLabel = stringResource(uiState.sortOption.labelRes),
                sortLabels = uiState.sortOptions.map { stringResource(it.labelRes) },
                onSortSelected = { index ->
                    onEvent(BestiaryEvent.SortOptionSelected(uiState.sortOptions[index]))
                }
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(uiState.visibleSpirits, key = { it.speciesId }) { spirit ->
                BestiarySpiritCard(
                    spirit = spirit,
                    onClick = { onEvent(BestiaryEvent.SpiritClicked(spirit.speciesId)) }
                )
            }
        }
    }
}

// 컬렉션 별 탭. 컬렉션마다 박스 하나씩 세로로 쌓는다.
@Composable
private fun CollectionContent(
    sections: List<BestiaryCollectionSection>,
    onSpiritClick: (SpiritCollectionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 14.dp, top = 22.dp, end = 14.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(sections, key = { it.collection }) { section ->
            BestiaryCollectionBox(section = section, onSpiritClick = onSpiritClick)
        }
    }
}
