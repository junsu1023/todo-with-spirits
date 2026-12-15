package com.example.todowithspirits.feature.setting.data.viewmodel

import com.example.domain.usecase.GetDeviceCalendarSyncEnabledUseCase
import com.example.domain.usecase.SetDeviceCalendarSyncEnabledUseCase
import com.example.todowithspirits.feature.setting.data.state.DataSettingEffect
import com.example.todowithspirits.feature.setting.data.state.DataSettingEvent
import com.example.todowithspirits.testutil.FakeDeviceCalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// 데이터 설정 화면의 Event → UiState / Effect 흐름을 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class DataSettingViewModelEventTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repository: FakeDeviceCalendarRepository = FakeDeviceCalendarRepository()) =
        DataSettingViewModel(
            GetDeviceCalendarSyncEnabledUseCase(repository),
            SetDeviceCalendarSyncEnabledUseCase(repository)
        )

    @Test fun backClickedNavigatesBack() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.BackClicked)

        assertEquals(DataSettingEffect.NavigateBack, viewModel.effect.first())
    }

    @Test fun confirmClickedNavigatesBack() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.ConfirmClicked)

        assertEquals(DataSettingEffect.NavigateBack, viewModel.effect.first())
    }

    @Test fun screenResumedLoadsSyncEnabled() {
        val viewModel = createViewModel(FakeDeviceCalendarRepository(savedSyncEnabled = true))

        viewModel.onEvent(DataSettingEvent.ScreenResumed)

        assertTrue(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
    }

    @Test fun screenResumedTurnsOffWhenPermissionRevoked() {
        val repository = FakeDeviceCalendarRepository(savedSyncEnabled = true)
        val viewModel = createViewModel(repository)
        viewModel.onEvent(DataSettingEvent.ScreenResumed)

        repository.hasPermission = false
        viewModel.onEvent(DataSettingEvent.ScreenResumed)

        assertFalse(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
    }

    @Test fun toggledOnShowsDialogWithoutEnabling() {
        val repository = FakeDeviceCalendarRepository()
        val viewModel = createViewModel(repository)

        viewModel.onEvent(DataSettingEvent.DeviceCalendarSyncToggled(true))

        assertTrue(viewModel.uiState.value.isDeviceCalendarDialogVisible)
        assertFalse(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
        assertFalse(repository.savedSyncEnabled)
    }

    @Test fun dialogCanceledHidesDialog() {
        val viewModel = createViewModel()
        viewModel.onEvent(DataSettingEvent.DeviceCalendarSyncToggled(true))

        viewModel.onEvent(DataSettingEvent.DeviceCalendarDialogCanceled)

        assertFalse(viewModel.uiState.value.isDeviceCalendarDialogVisible)
        assertFalse(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
    }

    @Test fun dialogConfirmedRequestsPermission() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.onEvent(DataSettingEvent.DeviceCalendarSyncToggled(true))

        viewModel.onEvent(DataSettingEvent.DeviceCalendarDialogConfirmed)

        assertFalse(viewModel.uiState.value.isDeviceCalendarDialogVisible)
        assertEquals(DataSettingEffect.RequestCalendarPermission, viewModel.effect.first())
    }

    @Test fun permissionGrantedEnablesSync() {
        val repository = FakeDeviceCalendarRepository()
        val viewModel = createViewModel(repository)

        viewModel.onEvent(DataSettingEvent.CalendarPermissionResulted(isGranted = true))

        assertTrue(repository.savedSyncEnabled)
        assertTrue(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
    }

    @Test fun permissionDeniedKeepsSyncOffAndShowsMessage() = runTest(testDispatcher) {
        val repository = FakeDeviceCalendarRepository(hasPermission = false)
        val viewModel = createViewModel(repository)

        viewModel.onEvent(DataSettingEvent.CalendarPermissionResulted(isGranted = false))

        assertFalse(repository.savedSyncEnabled)
        assertFalse(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
        assertEquals(DataSettingEffect.ShowCalendarPermissionDenied, viewModel.effect.first())
    }

    @Test fun toggledOffDisablesSyncImmediately() {
        val repository = FakeDeviceCalendarRepository(savedSyncEnabled = true)
        val viewModel = createViewModel(repository)
        viewModel.onEvent(DataSettingEvent.ScreenResumed)

        viewModel.onEvent(DataSettingEvent.DeviceCalendarSyncToggled(false))

        assertFalse(repository.savedSyncEnabled)
        assertFalse(viewModel.uiState.value.isDeviceCalendarSyncEnabled)
        assertFalse(viewModel.uiState.value.isDeviceCalendarDialogVisible)
    }
}
