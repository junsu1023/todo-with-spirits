package com.example.todowithspirits.feature.signup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.component.FieldHintText
import com.example.todowithspirits.component.SpiritsTodoPrimaryButton
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.component.VerificationCodeField
import com.example.todowithspirits.component.VerificationResendHint
import com.example.todowithspirits.feature.signup.component.SignUpUiState
import com.example.todowithspirits.feature.signup.state.SignUpEvent
import com.example.todowithspirits.theme.SpiritTodoTheme

@Composable
fun EmailVerificationStep(
    uiState: SignUpUiState,
    onEvent: (SignUpEvent) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp() }
    val bottomSpacerHeight = (60.dp - imeBottomDp).coerceAtLeast(1.dp)
    val emailHighlightColor = SpiritTodoTheme.color.key02
    val descriptionSuffix = stringResource(R.string.verification_code_description_suffix)
    val descriptionBody = stringResource(R.string.verification_code_description_body)
    val description = remember(uiState.email, descriptionSuffix, descriptionBody) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = emailHighlightColor)) {
                append(uiState.email)
            }
            append(descriptionSuffix)
            append("\n")
            append(descriptionBody)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        VerificationHeader(onBack = { onEvent(SignUpEvent.BackClicked) })

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 21.dp)
        ) {
            Text(
                text = stringResource(R.string.verification_code_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 14.sp,
                color = SpiritTodoTheme.color.fontGrey
            )

            Spacer(Modifier.height(26.dp))

            VerificationCodeField(
                value = uiState.verificationCode,
                onValueChange = { onEvent(SignUpEvent.VerificationCodeChanged(it)) },
                remainingSeconds = uiState.verificationRemainingSeconds,
                isError = uiState.fieldErrors["verificationCode"] != null
            )

            uiState.fieldErrors["verificationCode"]?.let { FieldHintText(text = it, isError = true) }
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VerificationResendHint(onResendClick = { onEvent(SignUpEvent.ResendClicked) })

            Spacer(Modifier.height(20.dp))

            SpiritsTodoPrimaryButton(
                text = stringResource(R.string.check),
                enabled = uiState.canVerifyCode,
                modifier = Modifier.imePadding(),
                onClick = {
                    focusManager.clearFocus()
                    onEvent(SignUpEvent.VerifyClicked)
                }
            )

            Spacer(Modifier.height(bottomSpacerHeight))
        }
    }
}

@Composable
private fun VerificationHeader(onBack: () -> Unit) {
    TopNaviBar(
        leftIconRes = R.drawable.widgetly_back_24,
        onLeftIconClick = onBack,
        title = stringResource(R.string.sign_up)
    )
}
