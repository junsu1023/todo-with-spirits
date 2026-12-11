package com.example.todowithspirits.feature.findpw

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.component.FieldHintText
import com.example.todowithspirits.component.PasswordField
import com.example.todowithspirits.component.SpiritsTodoPrimaryButton
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.feature.findpw.state.FindPasswordEvent
import com.example.todowithspirits.feature.findpw.state.FindPasswordUiState
import com.example.todowithspirits.theme.SpiritTodoTheme

@Composable
fun ResetPasswordStep(
    uiState: FindPasswordUiState,
    onEvent: (FindPasswordEvent) -> Unit
) {
    val focusManager = LocalFocusManager.current

    val density = LocalDensity.current
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp() }
    val bottomSpacerHeight = (60.dp - imeBottomDp).coerceAtLeast(1.dp)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopNaviBar(
            leftIconRes = R.drawable.widgetly_back_24,
            onLeftIconClick = { onEvent(FindPasswordEvent.BackClicked) },
            title = stringResource(R.string.reset_password)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 34.dp)
        ) {
            Text(
                text = stringResource(R.string.new_password),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font02,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
            )

            Spacer(Modifier.height(6.dp))

            PasswordField(
                value = uiState.newPassword,
                onValueChange = { onEvent(FindPasswordEvent.NewPasswordChanged(it)) },
                placeholder = stringResource(R.string.password_placeholder),
                isError = uiState.fieldErrors["newPassword"] != null
            )

            FieldHintText(
                text = uiState.fieldErrors["newPassword"] ?: stringResource(R.string.password_format_hint),
                isError = uiState.fieldErrors["newPassword"] != null
            )

            Spacer(Modifier.height(10.dp))

            PasswordField(
                value = uiState.confirmPassword,
                onValueChange = { onEvent(FindPasswordEvent.ConfirmPasswordChanged(it)) },
                placeholder = stringResource(R.string.password_confirm_placeholder),
                isError = uiState.fieldErrors["confirmPassword"] != null
            )

            uiState.fieldErrors["confirmPassword"]?.let { FieldHintText(text = it, isError = true) }
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            SpiritsTodoPrimaryButton(
                text = stringResource(R.string.reset_password),
                enabled = uiState.canResetPassword,
                modifier = Modifier.imePadding(),
                onClick = {
                    focusManager.clearFocus()
                    onEvent(FindPasswordEvent.ResetPasswordClicked)
                }
            )

            Spacer(Modifier.height(bottomSpacerHeight))
        }
    }
}
