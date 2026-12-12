package com.example.todowithspirits.feature.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.component.AlarmIconSection
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.home.component.HomeBottomButtons
import com.example.todowithspirits.feature.home.component.HomeStatusChipRow
import com.example.todowithspirits.feature.home.component.HomeTodaySummaryCard
import com.example.todowithspirits.feature.home.component.SpiritStage
import com.example.todowithspirits.feature.home.component.TodoDetailPopup
import com.example.todowithspirits.feature.home.state.HomeEffect
import com.example.todowithspirits.feature.home.state.HomeEvent
import com.example.todowithspirits.feature.home.state.HomeUiState
import com.example.todowithspirits.feature.home.viewmodel.HomeViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.KoreanMonthDayWithDayFormatter
import com.example.todowithspirits.util.ObserveAsEffect
import java.time.LocalDate

@Composable
fun HomeRoute(
    navigateToAlarm: () -> Unit,
    navigateToMyPage: () -> Unit,
    navigateToBestiary: () -> Unit,
    navigateToForest: () -> Unit,
    navigateToCalendar: () -> Unit,
    navigateToAdd: () -> Unit,
    navigateToWardrobe: () -> Unit,
    navigateToEditTask: (Long) -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by homeViewModel.isLoading.collectAsStateWithLifecycle()

    RequestNotificationPermission()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        homeViewModel.onEvent(HomeEvent.ScreenResumed)
    }

    ObserveAsEffect(homeViewModel.effect) { effect ->
        when (effect) {
            HomeEffect.NavigateToMyPage -> navigateToMyPage()
            HomeEffect.NavigateToAlarm -> navigateToAlarm()
            HomeEffect.NavigateToBestiary -> navigateToBestiary()
            HomeEffect.NavigateToForest -> navigateToForest()
            HomeEffect.NavigateToCalendar -> navigateToCalendar()
            HomeEffect.NavigateToAdd -> navigateToAdd()
            HomeEffect.NavigateToWardrobe -> navigateToWardrobe()
            is HomeEffect.NavigateToEditTask -> navigateToEditTask(effect.taskId)
        }
    }

    HomeScreen(
        uiState = uiState,
        isLoading = isLoading,
        onEvent = homeViewModel::onEvent
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    isLoading: Boolean,
    onEvent: (HomeEvent) -> Unit
) {
    var todayCardCollapsedHeight by remember { mutableStateOf(98.dp) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpiritTodoTheme.color.back01)
    ) {
        Image(
            painter = painterResource(R.drawable.widgetly_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HomeHeader(
                selectedDate = uiState.selectedDate,
                unreadNotificationCount = uiState.unreadNotificationCount,
                onSettingClicked = { onEvent(HomeEvent.SettingClicked) },
                onAlarmClicked = { onEvent(HomeEvent.AlarmClicked) }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 중요 일정 / 완료 뱃지 Y축 띄우기
                    Spacer(Modifier.height(24.dp + todayCardCollapsedHeight))

                    HomeStatusChipRow(
                        importantCount = uiState.todayImportantCount,
                        completedCount = uiState.todayCompletedCount,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )

                    SpiritStage(
                        spiritName = uiState.spiritInfo.name,
                        spiritImageUrl = uiState.spiritInfo.imageUrl,
                        isSpiritImageFacingRight = uiState.spiritInfo.isImageFacingRight,
                        message = "얼마 안남았어요!",
                        isMenuVisible = uiState.isSpiritMenuVisible,
                        onSpiritClick = { onEvent(HomeEvent.SpiritClicked) },
                        onMenuAddClick = { onEvent(HomeEvent.SpiritMenuAddClicked) },
                        onClothClick = { onEvent(HomeEvent.SpiritClothClicked) },
                        onSettingClick = { onEvent(HomeEvent.SettingClicked) },
                        modifier = Modifier.weight(1f)
                    )
                }

                HomeTodaySummaryCard(
                    completedCount = uiState.todayCompletedCount,
                    totalCount = uiState.todayTotalCount,
                    tasks = uiState.todayTasks,
                    isExpanded = uiState.isTodayTasksExpanded,
                    onToggleExpanded = { onEvent(HomeEvent.TodayTasksToggled) },
                    onTaskCompletionChange = { id, isCompleted ->
                        onEvent(HomeEvent.TodayTaskCompletionChanged(id, isCompleted))
                    },
                    onTaskClick = { id -> onEvent(HomeEvent.TodayTaskClicked(id)) },
                    onCollapsedHeightChanged = { todayCardCollapsedHeight = it },
                    modifier = Modifier
                        .padding(horizontal = 18.dp)
                        .padding(top = 10.dp)
                )
            }
        }

        HomeBottomButtons(
            onBestiaryClick = { onEvent(HomeEvent.BestiaryButtonClicked) },
            onForestClick = { onEvent(HomeEvent.ForestButtonClicked) },
            onCalendarClick = { onEvent(HomeEvent.CalendarButtonClicked) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        uiState.selectedTask?.let { task ->
            TodoDetailPopup(
                task = task,
                onDismiss = { onEvent(HomeEvent.TodayTaskDetailDismissed) },
                onDelete = { onEvent(HomeEvent.TodayTaskDeleteClicked(task.id)) },
                onEdit = { onEvent(HomeEvent.TodayTaskEditClicked(task.id)) }
            )
        }

        LoadingOverlay(isLoading = isLoading)
    }
}

@Composable
private fun HomeHeader(
    selectedDate: LocalDate,
    unreadNotificationCount: Int,
    onSettingClicked: () -> Unit,
    onAlarmClicked: () -> Unit
) {
    TopNaviBar(
        leftComposable = {
            Text(
                text = selectedDate.format(KoreanMonthDayWithDayFormatter),
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = SpiritTodoTheme.color.font01
            )
        },
        rightComposable = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.widgetly_setting_26),
                    contentDescription = null,
                    modifier = Modifier.noRippleClickable { onSettingClicked() }
                )

                AlarmIconSection(
                    alarmIconRes = R.drawable.widgetly_alarm_26,
                    onAlarmClick = { onAlarmClicked() },
                    msgCnt = unreadNotificationCount,
                    iconSize = 26.dp,
                    badgeColor = SpiritTodoTheme.color.key02
                )
            }
        }
    )
}

// 로그인 후 홈에 처음 들어오면 일정 알림을 띄울 수 있도록 알림 권한(Android 13+)을 요청한다.
// 다른 화면에서 돌아올 때 다시 묻지 않도록 요청 여부를 저장해 둔다. (거부가 반복되면 시스템이 더 묻지 않는다)
@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    var isRequested by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(Unit) {
        if (isRequested) return@LaunchedEffect
        isRequested = true

        val isGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!isGranted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
