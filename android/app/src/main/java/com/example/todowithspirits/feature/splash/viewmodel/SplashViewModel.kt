package com.example.todowithspirits.feature.splash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.auth.TokenHolder
import com.example.domain.usecase.NeedsStarterSpiritUseCase
import com.example.domain.usecase.RestoreSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SplashDestination { LOGIN, STARTER_SPIRIT, HOME }

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val restoreSessionUseCase: RestoreSessionUseCase,
    private val needsStarterSpiritUseCase: NeedsStarterSpiritUseCase
) : ViewModel() {
    // null: 아직 판단 중
    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> get() = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            // 기기에 저장된 세션(이메일 로그인/차후 소셜 로그인 공통)이 있으면 자동 로그인 처리
            val restored = restoreSessionUseCase()
            TokenHolder.markBootstrapCompleted()

            // 첫 정령을 고르기 전에 앱을 종료한 계정은 정령 고르기로 돌려보낸다.
            val destination = when {
                !restored -> SplashDestination.LOGIN
                needsStarterSpiritUseCase() -> SplashDestination.STARTER_SPIRIT
                else -> SplashDestination.HOME
            }
            _destination.update { destination }
        }
    }
}
