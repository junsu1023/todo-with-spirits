package com.example.todowithspirits.feature.setting.data.viewmodel

import com.example.domain.exception.InvalidBackupFileException
import com.example.domain.usecase.ExportTasksCsvUseCase
import com.example.domain.usecase.GetBackupTasksUseCase
import com.example.domain.usecase.GetDeviceCalendarSyncEnabledUseCase
import com.example.domain.usecase.ReadTaskBackupFileUseCase
import com.example.domain.usecase.RestoreBackupTasksUseCase
import com.example.domain.usecase.SetDeviceCalendarSyncEnabledUseCase
import com.example.domain.usecase.WriteTaskBackupFileUseCase
import com.example.todowithspirits.feature.setting.data.state.DataSettingEffect
import com.example.todowithspirits.feature.setting.data.state.DataSettingEvent
import com.example.todowithspirits.testutil.FakeAuthRepository
import com.example.todowithspirits.testutil.FakeDeviceCalendarRepository
import com.example.todowithspirits.testutil.FakeTaskFileRepository
import com.example.todowithspirits.testutil.FakeTaskRepository
import com.example.todowithspirits.testutil.testBackupTask
import com.example.todowithspirits.testutil.testCreatedTask
import com.example.todowithspirits.testutil.testTaskCalendar
import com.example.todowithspirits.testutil.testTaskSummary
import com.example.todowithspirits.testutil.testUserProfile
import com.example.todowithspirits.util.TaskRefreshBus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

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

    private val taskRepository = FakeTaskRepository()
    private val taskFileRepository = FakeTaskFileRepository()
    private val taskRefreshBus = TaskRefreshBus()
    private val authRepository = FakeAuthRepository().apply {
        userProfileResponse.complete(Result.success(testUserProfile()))
    }

    private fun createViewModel(repository: FakeDeviceCalendarRepository = FakeDeviceCalendarRepository()) =
        DataSettingViewModel(
            GetDeviceCalendarSyncEnabledUseCase(repository),
            SetDeviceCalendarSyncEnabledUseCase(repository),
            GetBackupTasksUseCase(taskRepository, authRepository),
            WriteTaskBackupFileUseCase(taskFileRepository),
            ReadTaskBackupFileUseCase(taskFileRepository),
            RestoreBackupTasksUseCase(taskRepository),
            ExportTasksCsvUseCase(taskFileRepository),
            taskRefreshBus
        )

    private fun givenOneTask() {
        taskRepository.taskCalendarResult = Result.success(
            testTaskCalendar(listOf(testTaskSummary(1, "물 2L 마시기", LocalDate.of(2026, 12, 26))))
        )
    }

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

    @Test fun backupCollectsTasksThenAsksWhereToSave() = runTest(testDispatcher) {
        givenOneTask()
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.BackupClicked)

        val effect = viewModel.effect.first()
        assertTrue(effect is DataSettingEffect.CreateBackupFile)
        assertTrue((effect as DataSettingEffect.CreateBackupFile).fileName.endsWith(".json"))
    }

    @Test fun backupFileCreatedWritesCollectedTasks() = runTest(testDispatcher) {
        givenOneTask()
        val viewModel = createViewModel()
        viewModel.onEvent(DataSettingEvent.BackupClicked)
        viewModel.effect.first()

        viewModel.onEvent(DataSettingEvent.BackupFileCreated("content://backup"))

        assertEquals(DataSettingEffect.ShowBackupCompleted(1), viewModel.effect.first())
        assertEquals("물 2L 마시기", taskFileRepository.backups.getValue("content://backup").single().title)
    }

    @Test fun backupWithoutTasksShowsMessageInsteadOfFilePicker() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.BackupClicked)

        assertEquals("저장된 일정이 없어요", viewModel.errorMsg.first())
    }

    @Test fun backupFileCanceledWritesNothing() = runTest(testDispatcher) {
        givenOneTask()
        val viewModel = createViewModel()
        viewModel.onEvent(DataSettingEvent.BackupClicked)
        viewModel.effect.first()

        viewModel.onEvent(DataSettingEvent.BackupFileCreated(null))
        advanceUntilIdle()

        assertTrue(taskFileRepository.backups.isEmpty())
    }

    @Test fun exportWritesCsvToChosenFile() = runTest(testDispatcher) {
        givenOneTask()
        val viewModel = createViewModel()
        viewModel.onEvent(DataSettingEvent.ExportDataClicked)
        val effect = viewModel.effect.first()
        assertTrue((effect as DataSettingEffect.CreateCsvFile).fileName.endsWith(".csv"))

        viewModel.onEvent(DataSettingEvent.CsvFileCreated("content://export"))

        assertEquals(DataSettingEffect.ShowExportCompleted(1), viewModel.effect.first())
        assertEquals(1, taskFileRepository.csvFiles.getValue("content://export").size)
    }

    @Test fun syncClickedOpensFilePicker() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.SyncClicked)

        assertEquals(DataSettingEffect.PickBackupFile, viewModel.effect.first())
    }

    @Test fun pickedBackupFileAsksToConfirmTaskCount() = runTest(testDispatcher) {
        taskFileRepository.backups["content://backup"] = listOf(testBackupTask("하나"), testBackupTask("둘"))
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.BackupFilePicked("content://backup"))
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.syncTaskCount)
        assertTrue(taskRepository.createdTodos.isEmpty())
    }

    @Test fun syncConfirmedCreatesTasksAndRefreshes() = runTest(testDispatcher) {
        taskRepository.createTodoResult = Result.success(testCreatedTask("x"))
        taskFileRepository.backups["content://backup"] = listOf(testBackupTask("하나"), testBackupTask("둘"))
        val viewModel = createViewModel()
        val refreshed = mutableListOf<Unit>()
        backgroundScope.launch(testDispatcher) { taskRefreshBus.events.collect { refreshed += it } }
        viewModel.onEvent(DataSettingEvent.BackupFilePicked("content://backup"))
        advanceUntilIdle()

        viewModel.onEvent(DataSettingEvent.SyncDialogConfirmed)

        assertEquals(DataSettingEffect.ShowSyncCompleted(restoredCount = 2, failedCount = 0), viewModel.effect.first())
        assertNull(viewModel.uiState.value.syncTaskCount)
        assertEquals(listOf("하나", "둘"), taskRepository.createdTodos.map { it.title })
        advanceUntilIdle()
        assertEquals(1, refreshed.size)
    }

    @Test fun syncCanceledCreatesNothing() = runTest(testDispatcher) {
        taskFileRepository.backups["content://backup"] = listOf(testBackupTask("하나"))
        val viewModel = createViewModel()
        viewModel.onEvent(DataSettingEvent.BackupFilePicked("content://backup"))
        advanceUntilIdle()

        viewModel.onEvent(DataSettingEvent.SyncDialogCanceled)
        viewModel.onEvent(DataSettingEvent.SyncDialogConfirmed)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.syncTaskCount)
        assertTrue(taskRepository.createdTodos.isEmpty())
    }

    @Test fun invalidBackupFileShowsItsReason() = runTest(testDispatcher) {
        taskFileRepository.readResult = Result.failure(InvalidBackupFileException("백업 파일이 아니에요"))
        val viewModel = createViewModel()

        viewModel.onEvent(DataSettingEvent.BackupFilePicked("content://other"))

        assertEquals("백업 파일이 아니에요", viewModel.errorMsg.first())
        assertNull(viewModel.uiState.value.syncTaskCount)
    }
}
