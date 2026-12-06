package com.example.todowithspirits.feature.home.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todowithspirits.R
import com.example.todowithspirits.theme.SpiritTodoTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val BadgeVisibleMillis = 1500L

// 출시 예정 버튼을 누를 때마다 popCount를 올리면, 아이콘 가운데에서 위로 튀어 오른 뒤 잠시 보였다가 다시 아이콘으로 들어간다.
// popCount가 0이면(아직 누르지 않음) 보이지 않는다.
@Composable
fun ComingSoonBadge(
    popCount: Int,
    modifier: Modifier = Modifier,
    gap: Dp = 8.dp
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(popCount) {
        if (popCount == 0) return@LaunchedEffect

        progress.snapTo(0f)
        progress.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
        delay(BadgeVisibleMillis)
        progress.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
    }

    Text(
        text = stringResource(R.string.coming_soon),
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = SpiritTodoTheme.color.white,
        modifier = modifier
            .popAboveParent(gap = gap, progress = { progress.value })
            .background(SpiritTodoTheme.color.font01, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    )
}

// 부모(아이콘) 가운데에서 부모 위쪽(gap만큼 띄운 자리)까지 progress만큼 올라가며 커지고 진해진다.
// spring이 1을 넘었다 돌아오는 동안 위치와 크기도 같이 넘쳤다 돌아와 튀는 느낌이 난다.
private fun Modifier.popAboveParent(gap: Dp, progress: () -> Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(Constraints())
    layout(constraints.maxWidth, constraints.maxHeight) {
        val p = progress()
        val startY = (constraints.maxHeight - placeable.height) / 2f
        val endY = -placeable.height - gap.toPx()

        placeable.placeWithLayer(
            x = (constraints.maxWidth - placeable.width) / 2,
            y = (startY + (endY - startY) * p).roundToInt()
        ) {
            val scale = 0.4f + 0.6f * p
            scaleX = scale
            scaleY = scale
            alpha = p.coerceIn(0f, 1f)
            transformOrigin = TransformOrigin(0.5f, 1f)
        }
    }
}
