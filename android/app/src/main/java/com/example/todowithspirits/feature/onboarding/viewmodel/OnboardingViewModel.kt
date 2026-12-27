package com.example.todowithspirits.feature.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.CompleteOnboardingUseCase
import com.example.todowithspirits.feature.onboarding.state.OnboardingEffect
import com.example.todowithspirits.feature.onboarding.state.OnboardingEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase
) : ViewModel() {
    private val _effect = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effect: Flow<OnboardingEffect> = _effect.receiveAsFlow()

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            OnboardingEvent.StartClicked -> completeOnboarding()
        }
    }

    private fun completeOnboarding() {
        completeOnboardingUseCase()
        sendEffect(OnboardingEffect.NavigateToLogin)
    }

    private fun sendEffect(effect: OnboardingEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
