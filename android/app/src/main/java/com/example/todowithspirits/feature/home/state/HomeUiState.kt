package com.example.todowithspirits.feature.home.state

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.LocalTime

@Immutable
data class HomeUiState(
    val spiritInfo: SpiritInfo = SpiritInfo(),
    val selectedDate: LocalDate = LocalDate.now(),
    val todayTasks: List<HomeTodayTask> = emptyList(),
    val isTodayTasksExpanded: Boolean = false,
    val selectedTaskId: Long? = null,
    val isSpiritMenuVisible: Boolean = false,
    val unreadNotificationCount: Int = 0 // 알림 아이콘 배지. 100 이상은 끝까지 세지 않는다
) {
    // 상세 팝업에 띄울 일정. null이면 팝업을 닫는다.
    val selectedTask: HomeTodayTask? get() = selectedTaskId?.let { id -> todayTasks.find { it.id == id } }

    val todayTotalCount: Int get() = todayTasks.size
    val todayCompletedCount: Int get() = todayTasks.count { it.isCompleted }
    val todayImportantCount: Int get() = todayTasks.count { it.isImportant && !it.isCompleted }
}

@Immutable
data class SpiritInfo(
    val name: String = "",
    val imageUrl: String? = null, // 대표 정령 종류 이미지. 받기 전이거나 없으면 비워 둔다
    val isImageFacingRight: Boolean = false // 이미지가 기본으로 오른쪽을 보는지 (정령마다 다르다)
)

// 홈 '오늘 일정' 카드에 펼쳐지는 항목
@Immutable
data class HomeTodayTask(
    val id: Long,
    val title: String,
    val isCompleted: Boolean,
    val isImportant: Boolean,
    val date: LocalDate,
    val time: LocalTime? = null
)
