package com.example.todowithspirits.feature.findpw

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.component.FieldHintText
import com.example.todowithspirits.component.PlainTextField
import com.example.todowithspirits.component.SpiritsTodoPrimaryButton
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.component.VerificationCodeField
import com.example.todowithspirits.component.VerificationResendHint
import com.example.todowithspirits.feature.findpw.state.FindPasswordEvent
import com.example.todowithspirits.feature.findpw.state.FindPasswordUiState
import com.example.todowithspirits.theme.SpiritTodoTheme

@Composable
fun FindPasswordEmailStep(
    uiState: FindPasswordUiState,
    onEvent: (FindPasswordEvent) -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        TopNaviBar(
            leftIconRes = R.drawable.widgetly_back_24,
            onLeftIconClick = { onEvent(FindPasswordEvent.BackClicked) },
            title = stringResource(R.string.find_password)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.find_password_description),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01,
                modifier = Modifier.padding(start = 6.dp)
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.email),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font02,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
            )

            Spacer(Modifier.height(6.dp))

            PlainTextField(
                value = uiState.email,
                onValueChange = { onEvent(FindPasswordEvent.EmailChanged(it)) },
                placeholder = stringResource(R.string.email_placeholder),
                keyboardType = KeyboardType.Email,
                isError = uiState.fieldErrors["email"] != null
            )

            uiState.fieldErrors["email"]?.let { FieldHintText(text = it, isError = true) }

            Spacer(Modifier.height(12.dp))

            SpiritsTodoPrimaryButton(
                text = stringResource(R.string.send_verification_code),
                enabled = uiState.canSendCode,
                onClick = {
                    focusManager.clearFocus()
                    onEvent(FindPasswordEvent.SendCodeClicked)
                }
            )

            // 인증번호를 발송하면 입력란부터 확인 버튼까지 아래로 펼쳐지며 나타난다.
            AnimatedVisibility(
                visible = uiState.isCodeSent,
                enter = expandVertically(animationSpec = tween(700), expandFrom = Alignment.Top) +
                        fadeIn(animationSpec = tween(700)) +
                        slideInVertically(
                            animationSpec = tween(700),
                            initialOffsetY = { -it / 2 }
                        ),
                exit = shrinkVertically(animationSpec = tween(700), shrinkTowards = Alignment.Top) +
                        fadeOut(animationSpec = tween(700)) +
                        slideOutVertically(
                            animationSpec = tween(700),
                            targetOffsetY = { -it / 2 }
                        )
            ) {
                CodeVerificationSection(
                    uiState = uiState,
                    onEvent = onEvent,
                    onVerifyClick = {
                        focusManager.clearFocus()
                        onEvent(FindPasswordEvent.VerifyClicked)
                    }
                )
            }
        }
    }
}

@Composable
private fun CodeVerificationSection(
    uiState: FindPasswordUiState,
    onEvent: (FindPasswordEvent) -> Unit,
    onVerifyClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            VerificationCodeField(
                value = uiState.verificationCode,
                onValueChange = { onEvent(FindPasswordEvent.VerificationCodeChanged(it)) },
                remainingSeconds = uiState.verificationRemainingSeconds,
                isError = uiState.fieldErrors["verificationCode"] != null,
                height = 42.dp
            )

            uiState.fieldErrors["verificationCode"]?.let { FieldHintText(text = it, isError = true) }
        }

        Spacer(Modifier.height(48.dp))

        VerificationResendHint(onResendClick = { onEvent(FindPasswordEvent.ResendClicked) })

        Spacer(Modifier.height(20.dp))

        SpiritsTodoPrimaryButton(
            text = stringResource(R.string.check),
            enabled = uiState.canVerifyCode,
            onClick = onVerifyClick
        )
    }
}
