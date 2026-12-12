package com.example.todowithspirits.feature.setting.main.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.LoginMethod
import com.example.domain.model.SocialProvider
import com.example.domain.usecase.GetLoginMethodUseCase
import com.example.domain.usecase.GetUserProfileUseCase
import com.example.domain.usecase.GetWithdrawalInfoUseCase
import com.example.domain.usecase.WithdrawUseCase
import com.example.todowithspirits.alarm.TaskAlarmScheduler
import com.example.todowithspirits.R
import com.example.todowithspirits.client.SocialAuthClient
import com.example.todowithspirits.feature.bestiary.model.SpiritElement
import com.example.todowithspirits.feature.setting.main.state.WithdrawUiState
import com.example.todowithspirits.widget.TodoWidgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WithdrawViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getLoginMethodUseCase: GetLoginMethodUseCase,
    private val getWithdrawalInfoUseCase: GetWithdrawalInfoUseCase,
    private val withdrawUseCase: WithdrawUseCase,
    private val todoWidgetRepository: TodoWidgetRepository,
    private val taskAlarmScheduler: TaskAlarmScheduler
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(WithdrawUiState())
    val uiState: StateFlow<WithdrawUiState> get() = _uiState.asStateFlow()

    init {
        loadUserProfile()
        loadRepresentativeSpirit()
    }

    fun loadUserProfile() {
        viewModelScope.launchWithLoading {
            getUserProfileUseCase()
                .onSuccess { profile ->
                    Log.d(TAG, "getUserProfile success = $profile")
                    _uiState.update { it.copy(nickname = profile.nickname) }
                }
                .onFailure {
                    Log.e(TAG, "getUserProfile failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "내 정보를 불러오지 못했습니다")
                }
        }
    }

    // 대표 정령에 맞는 슬픈 표정을 보여준다. 정령을 찾지 못하면 바람 정령으로 보여준다.
    private fun loadRepresentativeSpirit() {
        viewModelScope.launch {
            val element = getWithdrawalInfoUseCase()
                .onFailure { Log.e(TAG, "getWithdrawalInfo failed!", it) }
                .getOrNull()
                ?.let { SpiritElement.fromAssetKey(it.imageKey) }
            _uiState.update { it.copy(sadSpiritImageRes = element?.sadImageRes ?: R.drawable.widgetly_wind_sad) }
        }
    }

    fun withdraw(onSuccess: () -> Unit = {}) {
        // 탈퇴하면 저장된 로그인 방식도 지워지므로 먼저 읽어 둔다.
        val socialProvider = getLoginMethodUseCase()?.toSocialProvider()

        // 탈퇴 전 조회에 성공해야 실제 탈퇴를 요청한다.
        viewModelScope.launchWithLoading {
            getWithdrawalInfoUseCase()
                .onFailure {
                    Log.e(TAG, "getWithdrawalInfo failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "회원탈퇴에 실패했습니다")
                    return@launchWithLoading
                }

            withdrawUseCase()
                .onSuccess {
                    socialProvider?.let { unlinkSocialAccount(it) }
                    todoWidgetRepository.requestUpdate()
                    taskAlarmScheduler.requestSync()
                    onSuccess()
                }
                .onFailure {
                    Log.e(TAG, "withdraw failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "회원탈퇴에 실패했습니다")
                }
        }
    }

    // 서버 탈퇴는 이미 끝났으므로, 연결 끊기에 실패해도 탈퇴는 그대로 진행한다. (다음 로그인 때 동의 화면만 생략된다)
    private suspend fun unlinkSocialAccount(provider: SocialProvider) {
        runCatching { SocialAuthClient.unlink(provider) }
            .onFailure { Log.e(TAG, "unlink $provider failed!", it) }
    }
}

private fun LoginMethod.toSocialProvider(): SocialProvider? = when (this) {
    LoginMethod.KAKAO -> SocialProvider.KAKAO
    LoginMethod.GOOGLE -> SocialProvider.GOOGLE
    LoginMethod.EMAIL -> null
}
