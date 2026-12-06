package com.example.todowithspirits.feature.add.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.AlarmOption
import com.example.domain.model.NewTodo
import com.example.domain.usecase.CreateTodoUseCase
import com.example.domain.usecase.GetTaskUseCase
import com.example.domain.usecase.UpdateTodoUseCase
import com.example.todowithspirits.feature.add.state.AddEffect
import com.example.todowithspirits.feature.add.state.AddEvent
import com.example.todowithspirits.feature.add.state.AddUiState
import com.example.todowithspirits.util.TaskRefreshBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

const val ADD_DATE_ARG = "date"

@HiltViewModel
class AddViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createTodoUseCase: CreateTodoUseCase,
    private val getTaskUseCase: GetTaskUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val taskRefreshBus: TaskRefreshBus
) : BaseViewModel() {
    // 캘린더에서 날짜를 고른 채 들어오면 그 날짜로 시작한다. (없으면 오늘)
    private val _uiState = MutableStateFlow(
        AddUiState(
            date = savedStateHandle.get<String>(ADD_DATE_ARG)
                ?.takeIf { it.isNotEmpty() }
                ?.let(LocalDate::parse)
                ?: LocalDate.now()
        )
    )
    val uiState: StateFlow<AddUiState> get() = _uiState.asStateFlow()

    private val _effect = Channel<AddEffect>(Channel.BUFFERED)
    val effect: Flow<AddEffect> = _effect.receiveAsFlow()

    fun onEvent(event: AddEvent) {
        when (event) {
            AddEvent.BackClicked -> sendEffect(AddEffect.NavigateBack)
            is AddEvent.TitleChanged -> _uiState.update { it.copy(title = event.title) }
            is AddEvent.ImportantChanged -> _uiState.update { it.copy(isImportant = event.isImportant) }
            is AddEvent.DateChanged -> _uiState.update { it.copy(date = event.date) }
            is AddEvent.TimeEnabledChanged -> _uiState.update { it.copy(isTimeEnabled = event.isEnabled) }
            is AddEvent.DueTimeChanged -> _uiState.update { it.copy(dueTime = event.time) }
            is AddEvent.RepeatOptionChanged -> _uiState.update { it.copy(repeatOption = event.option) }
            is AddEvent.WeekDayToggled -> _uiState.update {
                it.copy(selectedWeekDays = it.selectedWeekDays.toggle(event.day))
            }
            is AddEvent.MonthDayToggled -> _uiState.update {
                it.copy(selectedMonthDays = it.selectedMonthDays.toggle(event.day))
            }
            is AddEvent.AlarmOptionChanged -> _uiState.update { it.copy(alarmOption = event.option) }
            AddEvent.ConfirmClicked -> if (_uiState.value.isEditMode) updateTodo() else createTodo()
        }
    }

    fun loadTaskForEdit(taskId: Long) {
        viewModelScope.launchWithLoading {
            getTaskUseCase(taskId)
                .onSuccess { task ->
                    _uiState.update {
                        it.copy(
                            editingTaskId = taskId,
                            title = task.title,
                            isImportant = task.isImportant,
                            date = task.occurrenceDate ?: it.date,
                            isTimeEnabled = task.endTime != null,
                            dueTime = task.endTime ?: it.dueTime,
                            alarmOption = task.notificationMinutes.toAlarmOption()
                        )
                    }
                }
                .onFailure {
                    Log.e(TAG, "loadTaskForEdit failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "일정 정보를 불러오지 못했습니다")
                }
        }
    }

    private fun createTodo() {
        viewModelScope.launchWithLoading {
            createTodoUseCase(_uiState.value.toNewTodo())
                .onSuccess {
                    taskRefreshBus.notifyTaskChanged()
                    sendEffect(AddEffect.NavigateBack)
                }
                .onFailure {
                    Log.e(TAG, "createTodo failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "일정 추가에 실패했습니다")
                }
        }
    }

    private fun updateTodo() {
        val taskId = _uiState.value.editingTaskId ?: return

        viewModelScope.launchWithLoading {
            updateTodoUseCase(taskId, _uiState.value.toNewTodo())
                .onSuccess {
                    taskRefreshBus.notifyTaskChanged()
                    sendEffect(AddEffect.NavigateBack)
                }
                .onFailure {
                    Log.e(TAG, "updateTodo failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "일정 수정에 실패했습니다")
                }
        }
    }

    private fun sendEffect(effect: AddEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item

private fun AddUiState.toNewTodo(): NewTodo = NewTodo(
    title = title.trim(),
    isAllDay = !isTimeEnabled,
    endDateTime = Pair(date, dueTime).concatenating(),
    isImportant = isImportant,
    notificationType = alarmOption
)

private fun Pair<LocalDate, LocalTime>.concatenating(): String =
    "%sT%02d:%02d:%02d".format(first, second.hour, second.minute, second.second)

private fun Int?.toAlarmOption(): AlarmOption = when (this) {
    10 -> AlarmOption.TEN_MINUTES
    30 -> AlarmOption.THIRTY_MINUTES
    60 -> AlarmOption.ONE_HOUR
    else -> AlarmOption.NONE
}
