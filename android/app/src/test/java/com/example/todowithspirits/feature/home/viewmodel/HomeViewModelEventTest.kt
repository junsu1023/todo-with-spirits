package com.example.todowithspirits.feature.home.viewmodel

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.TaskCalendar
import com.example.domain.model.TaskSummary
import com.example.domain.usecase.CancelTaskCompletionUseCase
import com.example.domain.usecase.CompleteTaskUseCase
import com.example.domain.usecase.DeleteTasksUseCase
import com.example.domain.model.NotificationCategory
import com.example.domain.model.NotificationItem
import com.example.domain.model.NotificationPage
import com.example.domain.model.Spirit
import com.example.domain.usecase.GetCurrentSpiritUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.GetNotificationsUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.todowithspirits.feature.home.state.HomeEffect
import com.example.todowithspirits.feature.home.state.HomeEvent
import com.example.todowithspirits.testutil.FakeDeviceCalendarRepository
import com.example.todowithspirits.testutil.FakeNotificationRepository
import com.example.todowithspirits.testutil.FakeSpiritRepository
import com.example.todowithspirits.testutil.FakeTaskRepository
import com.example.todowithspirits.util.HomePreload
import com.example.todowithspirits.util.HomePreloadCache
import com.example.todowithspirits.util.TaskRefreshBus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import java.time.LocalTime

// 홈 화면의 Event → UiState / Effect 흐름을 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelEventTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val today = LocalDate.now()

    private fun task(id: Long, title: String, completed: Boolean, important: Boolean, endTime: LocalTime? = null) = TaskSummary(
        completedAt = null, createdAt = today.atStartOfDay(), endTime = endTime, excludeHoliday = false,
        growthType = null, growthValue = 10, isAllDay = endTime == null, isCompleted = completed, isImportant = important,
        notificationAt = null, notificationMinutes = null, occurrenceDate = today,
        repeatDaysOfMonth = emptyList(), repeatDaysOfWeek = emptyList(), repeatEndDate = null, repeatType = null,
        taskId = id, title = title, updatedAt = today.atStartOfDay()
    )

    private val todayTasks = listOf(
        task(1, "아침 스트레칭 10분", completed = true, important = false, endTime = LocalTime.of(7, 30)),
        task(2, "팀 회의 자료 정리", completed = false, important = true, endTime = LocalTime.of(10, 0)),
        task(3, "물 2L 마시기", completed = false, important = false)
    )

    private val repository = FakeTaskRepository().apply {
        taskCalendarResult = Result.success(
            TaskCalendar(
                completedCount = 1, inCompleteCount = 2,
                totalCount = 3, items = todayTasks
            )
        )
    }

    private fun buildViewModel(
        notificationRepository: FakeNotificationRepository = FakeNotificationRepository(),
        deviceEvents: List<DeviceCalendarEvent> = emptyList()
    ) = HomeViewModel(
        getTaskCalendarUseCase = GetTaskCalendarUseCase(repository),
        completeTaskUseCase = CompleteTaskUseCase(repository),
        cancelTaskCompletionUseCase = CancelTaskCompletionUseCase(repository),
        deleteTasksUseCase = DeleteTasksUseCase(repository),
        getNotificationsUseCase = GetNotificationsUseCase(notificationRepository),
        getCurrentSpiritUseCase = GetCurrentSpiritUseCase(spiritRepository),
        getDeviceCalendarEventsUseCase = GetDeviceCalendarEventsUseCase(
            FakeDeviceCalendarRepository(savedSyncEnabled = true, events = deviceEvents)
        ),
        taskRefreshBus = TaskRefreshBus(),
        homePreloadCache = homePreloadCache
    )

    private val spiritRepository = FakeSpiritRepository()
    private val homePreloadCache = HomePreloadCache()

    private fun spirit(name: String, imageUrl: String?, imageKey: String? = null) =
        Spirit(id = 50, spiritName = name, exp = 0, imageKey = imageKey, imageUrl = imageUrl, traits = emptyList())

    @Test fun preloadedSpiritIsShownBeforeScreenResumed() = runTest(testDispatcher) {
        homePreloadCache.put(HomePreload(date = LocalDate.now(), spirit = spirit("파이", "https://img/fire.png")))

        val viewModel = buildViewModel()

        assertEquals("파이", viewModel.uiState.value.spiritInfo.name)
        assertEquals("https://img/fire.png", viewModel.uiState.value.spiritInfo.imageUrl)
        // 한 번 쓰면 비워서 다음 로그인에 이전 정령이 남지 않는다.
        assertNull(homePreloadCache.take())
    }

    @Test fun spiritImageFacingFollowsSpecies() = runTest(testDispatcher) {
        spiritRepository.currentSpiritResponse = Result.success(spirit("파이", null, "spirit_species_fire_main"))
        val viewModel = buildViewModel()

        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.spiritInfo.isImageFacingRight)

        spiritRepository.currentSpiritResponse = Result.success(spirit("시로", null, "spirit_species_wind_main"))
        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.spiritInfo.isImageFacingRight)
    }

    @Test fun screenResumedShowsRepresentativeSpirit() = runTest(testDispatcher) {
        spiritRepository.currentSpiritResponse = Result.success(spirit("파이", "https://img/fire.png"))
        val viewModel = buildViewModel()

        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        assertEquals("파이", viewModel.uiState.value.spiritInfo.name)
        assertEquals("https://img/fire.png", viewModel.uiState.value.spiritInfo.imageUrl)
    }

    @Test fun screenResumedAgainReflectsChangedRepresentativeSpirit() = runTest(testDispatcher) {
        spiritRepository.currentSpiritResponse = Result.success(spirit("파이", "https://img/fire.png"))
        val viewModel = buildViewModel()
        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        spiritRepository.currentSpiritResponse = Result.success(spirit("시로", "https://img/wind.png"))
        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        assertEquals("시로", viewModel.uiState.value.spiritInfo.name)
        assertEquals("https://img/wind.png", viewModel.uiState.value.spiritInfo.imageUrl)
    }

    @Test fun representativeSpiritFailureKeepsPreviousSpirit() = runTest(testDispatcher) {
        spiritRepository.currentSpiritResponse = Result.success(spirit("파이", "https://img/fire.png"))
        val viewModel = buildViewModel()
        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        spiritRepository.currentSpiritResponse = Result.failure(IllegalStateException("네트워크 오류"))
        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        assertEquals("파이", viewModel.uiState.value.spiritInfo.name)
    }

    @Test fun initLoadsTodayTasksFromCalendarApi() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(today to today, repository.lastCalendarRange)
        val state = viewModel.uiState.value
        assertEquals(listOf(1L, 2L, 3L), state.todayTasks.map { it.id })
        assertEquals(LocalTime.of(10, 0), state.todayTasks[1].time)
        assertEquals(null, state.todayTasks[2].time) // 종일 일정은 시간 없이 표시
        assertEquals(3, state.todayTotalCount)
        assertEquals(1, state.todayCompletedCount)
        assertEquals(1, state.todayImportantCount)
    }

    @Test fun todayTasksToggledFlipsExpandedState() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isTodayTasksExpanded)

        viewModel.onEvent(HomeEvent.TodayTasksToggled)
        assertTrue(viewModel.uiState.value.isTodayTasksExpanded)

        viewModel.onEvent(HomeEvent.TodayTasksToggled)
        assertFalse(viewModel.uiState.value.isTodayTasksExpanded)
    }

    @Test fun todayTaskCompletionChangedCallsCompleteOrCancelApi() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(HomeEvent.TodayTaskCompletionChanged(2, isCompleted = true))
        advanceUntilIdle()
        assertEquals(2L to today, repository.lastCompletedTask)

        viewModel.onEvent(HomeEvent.TodayTaskCompletionChanged(1, isCompleted = false))
        advanceUntilIdle()
        assertEquals(1L to today, repository.lastCanceledTask)
    }

    @Test fun settingClickedSendsNavigateToMyPageEffect() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(HomeEvent.SettingClicked)
        advanceUntilIdle()

        assertEquals(HomeEffect.NavigateToMyPage, viewModel.effect.first())
    }

    @Test fun alarmClickedSendsNavigateToAlarmEffect() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(HomeEvent.AlarmClicked)
        advanceUntilIdle()

        assertEquals(HomeEffect.NavigateToAlarm, viewModel.effect.first())
    }

    @Test fun bottomButtonsSendNavigateEffects() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(HomeEvent.CalendarButtonClicked)
        advanceUntilIdle()
        assertEquals(HomeEffect.NavigateToCalendar, viewModel.effect.first())
    }

    @Test fun todayTaskClickedOpensDetailAndDismissCloses() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()
        val target = viewModel.uiState.value.todayTasks.first()

        viewModel.onEvent(HomeEvent.TodayTaskClicked(target.id))
        assertEquals(target, viewModel.uiState.value.selectedTask)

        viewModel.onEvent(HomeEvent.TodayTaskDetailDismissed)
        assertEquals(null, viewModel.uiState.value.selectedTask)
    }

    @Test fun todayTaskDeleteClickedCallsDeleteApiAndClosesDetail() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()
        val target = viewModel.uiState.value.todayTasks.first()

        viewModel.onEvent(HomeEvent.TodayTaskClicked(target.id))
        viewModel.onEvent(HomeEvent.TodayTaskDeleteClicked(target.id))
        advanceUntilIdle()

        assertEquals(listOf(target.id), repository.lastDeletedTaskIds)
        assertEquals(null, viewModel.uiState.value.selectedTask)
    }

    @Test fun todayTaskEditClickedClosesDetailAndSendsNavigateToEditTask() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()
        val target = viewModel.uiState.value.todayTasks.first()

        viewModel.onEvent(HomeEvent.TodayTaskClicked(target.id))
        viewModel.onEvent(HomeEvent.TodayTaskEditClicked(target.id))
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.selectedTask)
        assertEquals(HomeEffect.NavigateToEditTask(target.id), viewModel.effect.first())
    }

    @Test fun spiritClickedCollapsesTodayTasksAndTogglesMenu() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        viewModel.onEvent(HomeEvent.TodayTasksToggled)
        assertTrue(viewModel.uiState.value.isTodayTasksExpanded)

        viewModel.onEvent(HomeEvent.SpiritClicked)
        assertFalse(viewModel.uiState.value.isTodayTasksExpanded)
        assertTrue(viewModel.uiState.value.isSpiritMenuVisible)

        viewModel.onEvent(HomeEvent.SpiritClicked)
        assertFalse(viewModel.uiState.value.isSpiritMenuVisible)
    }

    @Test fun spiritMenuAddClickedClosesMenuAndSendsNavigateToAdd() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        viewModel.onEvent(HomeEvent.SpiritClicked)

        viewModel.onEvent(HomeEvent.SpiritMenuAddClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSpiritMenuVisible)
        assertEquals(HomeEffect.NavigateToAdd, viewModel.effect.first())
    }

    private fun notifications(fromId: Long, readFlags: List<Boolean>) = readFlags.mapIndexed { index, read ->
        NotificationItem(
            id = fromId + index, category = NotificationCategory.SYSTEM, content = "알림",
            createdAt = today.atStartOfDay(), read = read
        )
    }

    @Test fun screenResumedCountsUnreadNotificationsAcrossPages() = runTest(testDispatcher) {
        val notificationRepository = FakeNotificationRepository(
            page = NotificationPage(notifications(1, listOf(false, true, false)), nextCursor = "c1", hasNext = true),
            nextPages = mapOf("c1" to NotificationPage(notifications(4, listOf(false, true)), nextCursor = null, hasNext = false))
        )
        val viewModel = buildViewModel(notificationRepository)

        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.unreadNotificationCount)
        assertEquals(listOf("c1"), notificationRepository.requestedCursors)
    }

    @Test fun screenResumedStopsCountingOverNinetyNine() = runTest(testDispatcher) {
        val notificationRepository = FakeNotificationRepository(
            page = NotificationPage(notifications(1, List(120) { false }), nextCursor = "c1", hasNext = true)
        )
        val viewModel = buildViewModel(notificationRepository)

        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        assertEquals(100, viewModel.uiState.value.unreadNotificationCount)
        assertTrue(notificationRepository.requestedCursors.isEmpty())
    }

    @Test fun screenResumedAddsTodayDeviceEventsWithoutChangingCounts() = runTest(testDispatcher) {
        val viewModel = buildViewModel(
            deviceEvents = listOf(
                DeviceCalendarEvent(1, "치과", today.atTime(15, 0), today.atTime(16, 0), isAllDay = false, calendarName = "내 캘린더"),
                DeviceCalendarEvent(2, "내일 약속", today.plusDays(1).atTime(12, 0), today.plusDays(1).atTime(13, 0), isAllDay = false, calendarName = "내 캘린더")
            )
        )
        advanceUntilIdle()

        viewModel.onEvent(HomeEvent.ScreenResumed)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val deviceTask = state.todayListTasks.single { it.isDeviceEvent }
        assertEquals("치과", deviceTask.title)
        assertEquals(LocalTime.of(15, 0), deviceTask.time)
        assertEquals(4, state.todayListTasks.size)
        assertEquals(3, state.todayTotalCount)
        assertEquals(1, state.todayCompletedCount)
    }

    @Test fun preloadedTodayTasksAreShownWithoutLoading() = runTest(testDispatcher) {
        val preloaded = listOf(task(9, "미리 받은 일정", completed = false, important = false))
        homePreloadCache.put(HomePreload(date = LocalDate.now(), todayTasks = preloaded))

        val viewModel = buildViewModel()

        assertEquals(listOf(9L), viewModel.uiState.value.todayTasks.map { it.id })
        advanceUntilIdle()
        // 미리 받았으면 첫 진입에서 다시 받지 않는다.
        assertEquals(listOf(9L), viewModel.uiState.value.todayTasks.map { it.id })
        assertNull(repository.lastCalendarRange)
    }

    @Test fun preloadFromPreviousDayIgnoresTasks() = runTest(testDispatcher) {
        val preloaded = listOf(task(9, "어제 받은 일정", completed = false, important = false))
        homePreloadCache.put(HomePreload(date = LocalDate.now().minusDays(1), todayTasks = preloaded))

        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(todayTasks.map { it.taskId }, viewModel.uiState.value.todayTasks.map { it.id })
    }
}
