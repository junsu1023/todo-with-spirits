package com.example.todowithspirits.feature.findpw

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.feature.findpw.state.FindPasswordEffect
import com.example.todowithspirits.feature.findpw.state.FindPasswordEvent
import com.example.todowithspirits.feature.findpw.state.FindPasswordStep
import com.example.todowithspirits.feature.findpw.state.FindPasswordUiState
import com.example.todowithspirits.feature.findpw.viewmodel.FindPasswordViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import com.example.todowithspirits.util.ToastUtil

@Composable
fun FindPasswordRoute(
    navigateBack: () -> Unit,
    findPasswordViewModel: FindPasswordViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by findPasswordViewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by findPasswordViewModel.isLoading.collectAsStateWithLifecycle()
    val resendSuccessMsg = stringResource(R.string.verification_email_resend_success)
    val resetSuccessMsg = stringResource(R.string.reset_password_success)

    LaunchedEffect(findPasswordViewModel) {
        findPasswordViewModel.errorMsg.collect { message -> ToastUtil.show(context, message) }
    }

    ObserveAsEffect(findPasswordViewModel.effect) { effect ->
        when (effect) {
            FindPasswordEffect.NavigateBack -> navigateBack()
            FindPasswordEffect.ShowResendSucceeded -> ToastUtil.show(context, resendSuccessMsg)
            FindPasswordEffect.PasswordResetCompleted -> {
                ToastUtil.show(context, resetSuccessMsg)
                navigateBack()
            }
        }
    }

    FindPasswordScreen(
        uiState = uiState,
        isLoading = isLoading,
        onEvent = findPasswordViewModel::onEvent
    )
}

@Composable
fun FindPasswordScreen(
    uiState: FindPasswordUiState,
    isLoading: Boolean,
    onEvent: (FindPasswordEvent) -> Unit
) {
    BackHandler(enabled = uiState.step != FindPasswordStep.EMAIL_VERIFICATION) {
        onEvent(FindPasswordEvent.BackClicked)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .background(SpiritTodoTheme.color.white)
    ) {
        when (uiState.step) {
            FindPasswordStep.EMAIL_VERIFICATION -> FindPasswordEmailStep(uiState = uiState, onEvent = onEvent)
            FindPasswordStep.RESET_PASSWORD -> ResetPasswordStep(uiState = uiState, onEvent = onEvent)
        }

        LoadingOverlay(isLoading = isLoading)
    }
}
