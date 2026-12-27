package com.example.todowithspirits.feature.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.feature.splash.viewmodel.SplashViewModel
import com.example.todowithspirits.feature.splash.viewmodel.SplashDestination
import com.example.todowithspirits.theme.SpiritTodoTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val BRAND_TOP_RATIO = 254f / 800f

@Composable
fun SplashScreen(
    splashViewModel: SplashViewModel = hiltViewModel(),
    onSplashFinished: (SplashDestination) -> Unit,
) {
    val destination by splashViewModel.destination.collectAsStateWithLifecycle()
    var minDurationPassed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(3000L.milliseconds)
        minDurationPassed = true
    }

    LaunchedEffect(destination, minDurationPassed) {
        if (minDurationPassed) {
            destination?.let(onSplashFinished)
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(SpiritTodoTheme.color.key02Op),
    ) {
        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val screenHeight = maxHeight + statusBarHeight
        var started by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) { started = true }
        val contentAlpha by animateFloatAsState(
            targetValue = if (started) 1f else 0f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            label = "contentAlpha",
        )

        // 로고 · 정령 · 구름은 피그마 좌표(로고 top 기준) 그대로 겹쳐 놓고, 묶음 위치만 화면 높이 비율로 정한다.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = screenHeight * BRAND_TOP_RATIO - statusBarHeight)
                .graphicsLayer { alpha = contentAlpha },
        ) {
            Image(
                painter = painterResource(R.drawable.widgetly_todolit_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // 정령 아랫부분이 구름에 가려지도록 구름보다 먼저 그린다. 피그마에서 가운데보다 6만큼 오른쪽.
            Image(
                painter = painterResource(R.drawable.widgetly_login_spirit),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 42.dp)
                    .offset(x = 6.dp),
            )

            Image(
                painter = painterResource(R.drawable.widgetly_splash_cloud),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 141.dp)
                    .fillMaxWidth(),
                contentScale = ContentScale.FillWidth,
            )
        }
    }
}
