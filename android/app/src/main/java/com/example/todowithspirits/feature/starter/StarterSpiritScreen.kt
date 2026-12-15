package com.example.todowithspirits.feature.starter

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.SpiritsTodoPrimaryButton
import com.example.todowithspirits.feature.starter.component.StarterSpiritCard
import com.example.todowithspirits.feature.starter.model.StarterSpirit
import com.example.todowithspirits.feature.starter.model.StarterSpiritOption
import com.example.todowithspirits.feature.starter.state.StarterSpiritEffect
import com.example.todowithspirits.feature.starter.state.StarterSpiritEvent
import com.example.todowithspirits.feature.starter.state.StarterSpiritUiState
import com.example.todowithspirits.feature.starter.viewmodel.StarterSpiritViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import com.example.todowithspirits.util.ToastUtil

@Composable
fun StarterSpiritRoute(
    navigateToHome: () -> Unit,
    starterSpiritViewModel: StarterSpiritViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by starterSpiritViewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by starterSpiritViewModel.isLoading.collectAsStateWithLifecycle()

    LaunchedEffect(starterSpiritViewModel) {
        starterSpiritViewModel.errorMsg.collect { message -> ToastUtil.show(context, message) }
    }

    ObserveAsEffect(starterSpiritViewModel.effect) { effect ->
        when (effect) {
            StarterSpiritEffect.NavigateToHome -> navigateToHome()
        }
    }

    StarterSpiritScreen(
        uiState = uiState,
        isLoading = isLoading,
        onEvent = starterSpiritViewModel::onEvent
    )
}

@Composable
fun StarterSpiritScreen(
    uiState: StarterSpiritUiState,
    isLoading: Boolean,
    onEvent: (StarterSpiritEvent) -> Unit
) {
    // 첫 정령을 고르기 전에는 화면을 벗어나지 않는다.
    BackHandler {}

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpiritTodoTheme.color.white)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(72.dp))

            Text(
                text = stringResource(R.string.starter_spirit_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.starter_spirit_subtitle),
                fontSize = 14.sp,
                lineHeight = 16.sp,
                color = SpiritTodoTheme.color.fontGrey
            )

            Spacer(Modifier.height(40.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                uiState.options.forEach { option ->
                    StarterSpiritCard(
                        spirit = option.spirit,
                        imageUrl = option.imageUrl,
                        isSelected = uiState.selectedSlot == option.slot,
                        onClick = { onEvent(StarterSpiritEvent.SpiritSelected(option.slot)) }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            if (uiState.isLoadFailed) {
                SpiritsTodoPrimaryButton(
                    text = stringResource(R.string.starter_spirit_retry),
                    onClick = { onEvent(StarterSpiritEvent.RetryClicked) }
                )
            } else {
                SpiritsTodoPrimaryButton(
                    text = stringResource(R.string.check),
                    onClick = { onEvent(StarterSpiritEvent.ConfirmClicked) },
                    enabled = uiState.canConfirm,
                    disabledContainerColor = SpiritTodoTheme.color.back01,
                    disabledContentColor = SpiritTodoTheme.color.fontGrey
                )
            }

            Spacer(Modifier.height(24.dp))
        }

        LoadingOverlay(isLoading = isLoading)
    }
}

@Preview
@Composable
private fun StarterSpiritScreenPreview() {
    SpiritTodoTheme {
        StarterSpiritScreen(
            uiState = StarterSpiritUiState(
                meetId = 1,
                options = StarterSpirit.entries.mapIndexed { slot, spirit -> StarterSpiritOption(slot, spirit) },
                selectedSlot = 1
            ),
            isLoading = false,
            onEvent = {}
        )
    }
}
