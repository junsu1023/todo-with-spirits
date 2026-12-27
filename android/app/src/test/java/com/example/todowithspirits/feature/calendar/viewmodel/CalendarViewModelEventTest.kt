package com.example.todowithspirits.feature.calendar.viewmodel

import com.example.domain.model.AppLanguage
import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.DisplaySetting
import com.example.domain.model.PlanSortOption
import com.example.domain.model.TaskCalendar
import com.example.domain.model.TaskSummary
import com.example.domain.usecase.CancelTaskCompletionUseCase
import com.example.domain.usecase.CompleteTaskUseCase
import com.example.domain.usecase.DeleteTasksUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.GetDisplaySettingUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.todowithspirits.feature.calendar.model.ddayLabel
import com.example.todowithspirits.testutil.FakeDeviceCalendarRepository
import com.example.todowithspirits.testutil.FakeDisplaySettingRepository
import com.example.todowithspirits.testutil.FakeTaskSearchRepository
import com.example.domain.model.TaskSearchHistory
import com.example.domain.usecase.DeleteTaskSearchHistoriesUseCase
import com.example.domain.usecase.GetTaskSearchHistoriesUseCase
import com.example.todowithspirits.feature.calendar.state.CalendarEffect
import com.example.todowithspirits.feature.calendar.state.CalendarEvent
import com.example.todowithspirits.testutil.FakeTaskRepository
import com.example.todowithspirits.util.TaskRefreshBus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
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
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

// 캘린더 화면의 Event → UiState / Effect 흐름을 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelEventTest {
    private val testDispatcher = StandardTestDispatcher()
    private val today = LocalDate.of(2026, 10, 13)
    private fun history(id: Long, keyword: String) = TaskSearchHistory(id, keyword, today.atStartOfDay())
    private val searchRepository = FakeTaskSearchRepository(
        histories = listOf(history(3, "미팅"), history(2, "마감"), history(1, "운동"))
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun task(id: Long, title: String, completed: Boolean = false, important: Boolean = false) = TaskSummary(
        completedAt = null, createdAt = today.atStartOfDay(), endTime = null, excludeHoliday = false,
        growthType = null, growthValue = 0, isAllDay = true, isCompleted = completed, isImportant = important,
        notificationAt = null, notificationMinutes = null, occurrenceDate = today,
        repeatDaysOfMonth = emptyList(), repeatDaysOfWeek = emptyList(), repeatEndDate = null, repeatType = null,
        taskId = id, title = title, updatedAt = today.atStartOfDay()
    )

    private fun buildViewModel(
        vararg tasks: TaskSummary,
        ddayEnabled: Boolean = false,
        deviceEvents: List<DeviceCalendarEvent> = emptyList(),
        repository: FakeTaskRepository = FakeTaskRepository()
    ): CalendarViewModel {
        repository.apply {
            taskCalendarResult = Result.success(
                TaskCalendar(
                    completedCount = 0, inCompleteCount = 0,
                    totalCount = tasks.size, items = tasks.toList()
                )
            )
        }
        return CalendarViewModel(
            getTaskCalendarUseCase = GetTaskCalendarUseCase(repository),
            deleteTasksUseCase = DeleteTasksUseCase(repository),
            completeTaskUseCase = CompleteTaskUseCase(repository),
            cancelTaskCompletionUseCase = CancelTaskCompletionUseCase(repository),
            taskRefreshBus = TaskRefreshBus(),
            getTaskSearchHistoriesUseCase = GetTaskSearchHistoriesUseCase(searchRepository),
            deleteTaskSearchHistoriesUseCase = DeleteTaskSearchHistoriesUseCase(searchRepository),
            getDisplaySettingUseCase = GetDisplaySettingUseCase(
                FakeDisplaySettingRepository(DisplaySetting(darkMode = false, ddayDisplayEnabled = ddayEnabled, language = AppLanguage.KOREAN))
            ),
            getDeviceCalendarEventsUseCase = GetDeviceCalendarEventsUseCase(
                FakeDeviceCalendarRepository(savedSyncEnabled = true, events = deviceEvents)
            )
        )
    }

    // 화면은 오늘 날짜로 열리므로 기기 캘린더 일정은 실제 오늘 기준으로 만든다.
    private fun deviceEvent(id: Long, title: String, begin: LocalDateTime, end: LocalDateTime, allDay: Boolean = false) =
        DeviceCalendarEvent(eventId = id, title = title, begin = begin, end = end, isAllDay = allDay, calendarName = "내 캘린더")

    @Test fun taskClickedExpandsOnlyOneCardAtATime() = runTest(testDispatcher) {
        val viewModel = buildViewModel(task(1, "회의"), task(2, "운동"))
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskClicked(1))
        assertEquals(1, viewModel.uiState.value.expandedTaskId)

        viewModel.onEvent(CalendarEvent.TaskClicked(2))
        assertEquals(2, viewModel.uiState.value.expandedTaskId)

        viewModel.onEvent(CalendarEvent.TaskClicked(2))
        assertNull(viewModel.uiState.value.expandedTaskId)
    }

    @Test fun hideCompletedFiltersDoneTasksAndDropsCompleteSort() = runTest(testDispatcher) {
        val viewModel = buildViewModel(task(1, "회의", completed = true), task(2, "운동"))
        advanceUntilIdle()
        viewModel.onEvent(CalendarEvent.SortOptionSelected(PlanSortOption.COMPLETE))

        viewModel.onEvent(CalendarEvent.HideCompletedToggled)

        val state = viewModel.uiState.value
        assertTrue(state.isHidden)
        assertEquals(listOf(2), state.visiblePlans.map { it.id })
        assertEquals(PlanSortOption.DEADLINE, state.sortOption)
        assertFalse(PlanSortOption.COMPLETE in state.sortOptions)
    }

    @Test fun importantSortPutsImportantTasksFirst() = runTest(testDispatcher) {
        val viewModel = buildViewModel(task(1, "가"), task(2, "나", important = true))
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.SortOptionSelected(PlanSortOption.IMPORTANT))

        assertEquals(listOf(2, 1), viewModel.uiState.value.visiblePlans.map { it.id })
    }

    @Test fun editAndAddSendNavigateEffects() = runTest(testDispatcher) {
        val viewModel = buildViewModel(task(7, "회의"))
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskEditClicked(7))
        advanceUntilIdle()
        assertEquals(CalendarEffect.NavigateToEditTask(7L), viewModel.effect.first())

        viewModel.onEvent(CalendarEvent.AddClicked)
        advanceUntilIdle()
        assertEquals(CalendarEffect.NavigateToAdd(viewModel.uiState.value.selectedDate), viewModel.effect.first())
    }

    @Test fun dateSelectedCollapsesExpandedCard() = runTest(testDispatcher) {
        val viewModel = buildViewModel(task(1, "회의"))
        advanceUntilIdle()
        viewModel.onEvent(CalendarEvent.TaskClicked(1))

        viewModel.onEvent(CalendarEvent.DateSelected(today.plusDays(1)))

        assertEquals(today.plusDays(1), viewModel.uiState.value.selectedDate)
        assertNull(viewModel.uiState.value.expandedTaskId)
    }

    @Test fun searchSubmittedClosesPanelAndNavigatesToSearch() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.SearchClicked)
        viewModel.onEvent(CalendarEvent.SearchInputChanged(" 미팅 "))
        viewModel.onEvent(CalendarEvent.SearchSubmitted)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSearchOpen)
        assertEquals(CalendarEffect.NavigateToSearch("미팅"), viewModel.effect.first())
    }

    @Test fun blankSearchIsIgnored() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.SearchClicked)
        viewModel.onEvent(CalendarEvent.SearchInputChanged("   "))
        viewModel.onEvent(CalendarEvent.SearchSubmitted)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSearchOpen)
    }

    @Test fun openingSearchLoadsServerRecentSearchesWhichCanBeRemovedAndCleared() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.recentSearches.isEmpty())

        viewModel.onEvent(CalendarEvent.SearchClicked)
        advanceUntilIdle()
        assertEquals(listOf("미팅", "마감", "운동"), viewModel.uiState.value.recentSearches.map { it.keyword })

        viewModel.onEvent(CalendarEvent.RecentSearchRemoved(2))
        advanceUntilIdle()
        assertEquals(listOf("미팅", "운동"), viewModel.uiState.value.recentSearches.map { it.keyword })

        // 전체 삭제는 남은 id를 모두 보낸다.
        viewModel.onEvent(CalendarEvent.RecentSearchesCleared)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.recentSearches.isEmpty())
        assertEquals(listOf(listOf(2L), listOf(3L, 1L)), searchRepository.deletedIds)
    }

    @Test fun recentSearchClickedNavigatesToSearch() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.SearchClicked)
        viewModel.onEvent(CalendarEvent.RecentSearchClicked("마감"))
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSearchOpen)
        assertEquals(CalendarEffect.NavigateToSearch("마감"), viewModel.effect.first())
    }

    @Test
    fun `디데이 표시 설정을 따른다`() = runTest(testDispatcher) {
        val enabled = buildViewModel(ddayEnabled = true)
        val disabled = buildViewModel(ddayEnabled = false)
        advanceUntilIdle()

        assertTrue(enabled.uiState.value.isDdayVisible)
        assertFalse(disabled.uiState.value.isDdayVisible)
    }

    @Test
    fun `디데이 문구는 남은 날짜 기준이다`() {
        assertEquals("D-55", ddayLabel(today.plusDays(55), today))
        assertEquals("D-Day", ddayLabel(today, today))
        assertEquals("D+3", ddayLabel(today.minusDays(3), today))
    }

    @Test
    fun `연월을 누르면 날짜 팝업이 열리고 확인하면 그 날짜를 선택한다`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.YearMonthClicked)
        assertTrue(viewModel.uiState.value.isDatePickerOpen)

        val picked = LocalDate.of(2027, 3, 5)
        viewModel.onEvent(CalendarEvent.DatePicked(picked))
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isDatePickerOpen)
        assertEquals(picked, viewModel.uiState.value.selectedDate)
    }

    @Test
    fun `날짜 팝업을 취소하면 선택 날짜는 그대로다`() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()
        val before = viewModel.uiState.value.selectedDate

        viewModel.onEvent(CalendarEvent.YearMonthClicked)
        viewModel.onEvent(CalendarEvent.DatePickerDismissed)

        assertFalse(viewModel.uiState.value.isDatePickerOpen)
        assertEquals(before, viewModel.uiState.value.selectedDate)
    }

    @Test fun deviceEventsOnSelectedDateAreShownWithTasks() = runTest(testDispatcher) {
        val now = LocalDate.now()
        val viewModel = buildViewModel(
            task(1, "회의"),
            deviceEvents = listOf(
                deviceEvent(1, "치과", now.atTime(15, 0), now.atTime(16, 0)),
                deviceEvent(2, "다음 주 출장", now.plusDays(7).atStartOfDay(), now.plusDays(9).atStartOfDay(), allDay = true)
            )
        )
        advanceUntilIdle()

        val devicePlan = viewModel.uiState.value.visiblePlans.single { it.isDeviceEvent }
        assertEquals("치과", devicePlan.title)
        assertEquals(LocalTime.of(15, 0), devicePlan.endTime)
        assertFalse(devicePlan.isDone)
        // 앱 일정과 기기 일정 id가 같아도 목록 key는 겹치지 않는다
        assertEquals(2, viewModel.uiState.value.visiblePlans.map { it.key }.toSet().size)
        assertEquals(
            setOf(now, now.plusDays(7), now.plusDays(8)),
            viewModel.uiState.value.deviceEventDates
        )
    }

    @Test fun multiDayDeviceEventShowsAsAllDayOnFollowingDays() = runTest(testDispatcher) {
        val now = LocalDate.now()
        val viewModel = buildViewModel(
            deviceEvents = listOf(deviceEvent(1, "워크숍", now.atTime(9, 0), now.plusDays(1).atTime(18, 0)))
        )
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.DateSelected(now.plusDays(1)))

        val devicePlan = viewModel.uiState.value.devicePlans.single()
        assertTrue(devicePlan.isAllDay)
        assertNull(devicePlan.endTime)
    }

    @Test fun onlyDeviceEventsStillCountAsPlans() = runTest(testDispatcher) {
        val now = LocalDate.now()
        val viewModel = buildViewModel(deviceEvents = listOf(deviceEvent(1, "치과", now.atTime(15, 0), now.atTime(16, 0))))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.hasPlans)
        assertEquals(0, viewModel.uiState.value.calendarMarkers[now])
    }

    private fun CalendarViewModel.isDone(taskId: Int) = uiState.value.plans.first { it.id == taskId }.isDone

    @Test fun completionToggleIsShownImmediatelyWithoutLoading() = runTest(testDispatcher) {
        val repository = FakeTaskRepository()
        val viewModel = buildViewModel(task(1, "운동"), repository = repository)
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, false, today))

        assertTrue(viewModel.isDone(1))
        assertFalse(viewModel.isLoading.value)

        // 성공하면 목록을 다시 받는다. 서버는 완료된 상태를 돌려준다.
        repository.taskCalendarResult = Result.success(
            TaskCalendar(completedCount = 1, inCompleteCount = 0, totalCount = 1, items = listOf(task(1, "운동", completed = true)))
        )
        advanceUntilIdle()
        assertFalse(viewModel.isLoading.value)
        assertTrue(viewModel.isDone(1))
        assertEquals(1L to today, repository.lastCompletedTask)
    }

    @Test fun failedCompletionRollsBackCheck() = runTest(testDispatcher) {
        val repository = FakeTaskRepository().apply { completeTaskResult = Result.failure(IllegalStateException("fail")) }
        val viewModel = buildViewModel(task(1, "운동"), repository = repository)
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, false, today))
        assertTrue(viewModel.isDone(1))

        advanceUntilIdle()
        assertFalse(viewModel.isDone(1))
    }

    @Test fun failedCancelRollsBackToChecked() = runTest(testDispatcher) {
        val repository = FakeTaskRepository().apply { cancelTaskCompletionResult = Result.failure(IllegalStateException("fail")) }
        val viewModel = buildViewModel(task(1, "운동", completed = true), repository = repository)
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, true, today))
        assertFalse(viewModel.isDone(1))

        advanceUntilIdle()
        assertTrue(viewModel.isDone(1))
    }

    @Test fun rapidTogglesAreShownImmediatelyAndSyncToLastState() = runTest(testDispatcher) {
        val repository = FakeTaskRepository()
        val viewModel = buildViewModel(task(1, "운동"), repository = repository)
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, false, today))
        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, true, today))
        assertFalse(viewModel.isDone(1))
        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, false, today))
        assertTrue(viewModel.isDone(1))

        repository.taskCalendarResult = Result.success(
            TaskCalendar(completedCount = 1, inCompleteCount = 0, totalCount = 1, items = listOf(task(1, "운동", completed = true)))
        )
        advanceUntilIdle()

        // 첫 요청 중에 두 번 눌러 원래 요청과 같은 상태가 됐으므로 요청은 한 번만 나간다.
        assertTrue(viewModel.isDone(1))
        assertEquals(1L to today, repository.lastCompletedTask)
        assertNull(repository.lastCanceledTask)
    }

    @Test fun toggledBackDuringRequestSendsFollowUpRequest() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTaskRepository().apply { completeTaskGate = gate }
        val viewModel = buildViewModel(task(1, "운동"), repository = repository)
        advanceUntilIdle()

        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, false, today))
        runCurrent()
        viewModel.onEvent(CalendarEvent.TaskCompletionToggled(1, true, today))
        assertFalse(viewModel.isDone(1))

        gate.complete(Unit)
        advanceUntilIdle()

        // 완료 요청 후 마지막 상태(미완료)에 맞춰 취소 요청을 이어서 보낸다.
        assertFalse(viewModel.isDone(1))
        assertEquals(1L to today, repository.lastCompletedTask)
        assertEquals(1L to today, repository.lastCanceledTask)
    }
}
