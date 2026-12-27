package com.example.todowithspirits.feature.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.todowithspirits.R
import com.example.todowithspirits.component.SpiritsTodoPrimaryButton
import com.example.todowithspirits.feature.onboarding.state.OnboardingEffect
import com.example.todowithspirits.feature.onboarding.state.OnboardingEvent
import com.example.todowithspirits.feature.onboarding.viewmodel.OnboardingViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import kotlinx.coroutines.launch

// 피그마 360 x 800 프레임(상태바 포함) 기준 위치
private const val TITLE_TOP_RATIO = 118f / 800f
private const val SIGN_OFF_TITLE_TOP_RATIO = 192f / 800f
private const val BUTTON_BOTTOM_RATIO = 77f / 800f

/**
 * @property imageTop 일러스트 이미지 위쪽의 피그마 y 좌표
 */
private data class OnboardingPage(
    @StringRes val title: Int,
    @StringRes val description: Int?,
    @DrawableRes val image: Int,
    val imageTop: Float = 200f,
)

private val onboardingPages = listOf(
    OnboardingPage(R.string.onboarding_title_1, R.string.onboarding_description_1, R.drawable.widgetly_onboarding_1),
    OnboardingPage(R.string.onboarding_title_2, R.string.onboarding_description_2, R.drawable.widgetly_onboarding_2),
    OnboardingPage(R.string.onboarding_title_3, R.string.onboarding_description_3, R.drawable.widgetly_onboarding_3),
    OnboardingPage(R.string.onboarding_title_4, R.string.onboarding_description_4, R.drawable.widgetly_onboarding_4),
    OnboardingPage(R.string.onboarding_title_5, null, R.drawable.widgetly_onboarding_5, imageTop = 250f),
)

@Composable
fun OnboardingRoute(
    navigateToLogin: () -> Unit,
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    ObserveAsEffect(onboardingViewModel.effect) { effect ->
        when (effect) {
            OnboardingEffect.NavigateToLogin -> navigateToLogin()
        }
    }

    OnboardingScreen(onEvent = onboardingViewModel::onEvent)
}

@Composable
fun OnboardingScreen(onEvent: (OnboardingEvent) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SpiritTodoTheme.color.back01)
    ) {
        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val screenHeight = maxHeight + statusBarHeight

        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { index ->
                OnboardingPageContent(
                    page = onboardingPages[index],
                    screenHeight = screenHeight,
                    statusBarHeight = statusBarHeight
                )
            }

            PageIndicator(
                pageCount = onboardingPages.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(24.dp))

            SpiritsTodoPrimaryButton(
                text = stringResource(if (isLastPage) R.string.onboarding_start else R.string.next),
                onClick = {
                    if (isLastPage) {
                        onEvent(OnboardingEvent.StartClicked)
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Spacer(Modifier.height(maxOf(screenHeight * BUTTON_BOTTOM_RATIO, navigationBarHeight)))
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    screenHeight: Dp,
    statusBarHeight: Dp
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 일러스트는 피그마 프레임 폭(360)에 맞춰 잘라 둔 이미지다. 화면이 짧으면 아래가 잘린다.
        Image(
            painter = painterResource(page.image),
            contentDescription = null,
            modifier = Modifier
                .padding(top = screenHeight * (page.imageTop / 800f) - statusBarHeight)
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.TopCenter
        )

        val titleTopRatio = if (page.description == null) SIGN_OFF_TITLE_TOP_RATIO else TITLE_TOP_RATIO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = screenHeight * titleTopRatio - statusBarHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(page.title),
                fontSize = 22.sp,
                lineHeight = 1.2.em,
                fontWeight = FontWeight.SemiBold,
                color = SpiritTodoTheme.color.key02,
                textAlign = TextAlign.Center
            )

            page.description?.let { description ->
                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(description),
                    fontSize = 14.sp,
                    lineHeight = 1.25.em,
                    color = SpiritTodoTheme.color.font01,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = if (index == currentPage) SpiritTodoTheme.color.key02 else SpiritTodoTheme.color.stroke01,
                        shape = CircleShape
                    )
            )
        }
    }
}
