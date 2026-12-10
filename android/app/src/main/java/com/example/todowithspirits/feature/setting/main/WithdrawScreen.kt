package com.example.todowithspirits.feature.setting.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.component.DimPopup
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.setting.main.viewmodel.WithdrawViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ToastUtil

// TODO: 대표 정령 정보(정령 종류)를 받을 수 있게 되면 대표 정령에 맞는 widgetly_*_sad 이미지로 바꾼다.
//  (fire / flower / star / water / wind 가 있다) 지금은 대표 정령이 화면에 연동되어 있지 않아 바람 정령으로 고정.
private val SadSpiritRes = R.drawable.widgetly_wind_sad

@Composable
fun WithdrawScreen(
    withdrawViewModel: WithdrawViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onWithdrawSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by withdrawViewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by withdrawViewModel.isLoading.collectAsStateWithLifecycle()
    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(withdrawViewModel) {
        withdrawViewModel.errorMsg.collect { message -> ToastUtil.show(context, message) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .background(SpiritTodoTheme.color.white)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 디자인에 뒤로가기 아이콘이 없다. 돌아가기는 '더 머무르기'와 시스템 뒤로가기로 한다.
            TopNaviBar(title = stringResource(R.string.withdraw))

            Spacer(Modifier.height(64.dp))

            // 배경 원과 그림자까지 포함된 일러스트다.
            Image(
                painter = painterResource(SadSpiritRes),
                contentDescription = null,
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.withdraw_stay_title, uiState.nickname),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.withdraw_stay_subtitle),
                fontSize = 14.sp,
                color = SpiritTodoTheme.color.fontGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WithdrawActionButton(
                    text = stringResource(R.string.withdraw_stay_button),
                    backgroundColor = SpiritTodoTheme.color.back02,
                    textColor = SpiritTodoTheme.color.font01,
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                )

                WithdrawActionButton(
                    text = stringResource(R.string.withdraw_leave_button),
                    backgroundColor = SpiritTodoTheme.color.font01,
                    textColor = SpiritTodoTheme.color.white,
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(72.dp))
        }

        if (showConfirmDialog) {
            WithdrawConfirmDialog(
                onCancel = { showConfirmDialog = false },
                onConfirm = {
                    showConfirmDialog = false
                    withdrawViewModel.withdraw(
                        onSuccess = {
                            ToastUtil.show(context, context.getString(R.string.withdraw_success))
                            onWithdrawSuccess()
                        }
                    )
                }
            )
        }

        LoadingOverlay(isLoading = isLoading)
    }
}

@Composable
private fun WithdrawActionButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun WithdrawConfirmDialog(
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    DimPopup(onDismiss = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(SpiritTodoTheme.color.white, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.withdraw_dialog_title),
                fontSize = 16.sp,
                color = SpiritTodoTheme.color.font01,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.withdraw_dialog_message),
                fontSize = 14.sp,
                color = SpiritTodoTheme.color.font01,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WithdrawActionButton(
                    text = stringResource(R.string.cancel),
                    backgroundColor = SpiritTodoTheme.color.back02,
                    textColor = SpiritTodoTheme.color.font01,
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                )

                WithdrawActionButton(
                    text = stringResource(R.string.withdraw_dialog_confirm),
                    backgroundColor = SpiritTodoTheme.color.font01,
                    textColor = SpiritTodoTheme.color.white,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
