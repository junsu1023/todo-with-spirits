package com.example.todowithspirits.feature.bestiary.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import com.example.todowithspirits.feature.bestiary.model.TraitIconShape

// 특성 경험치 아이콘 한 칸. 빈 색으로 채운 도형 위에 찬 색을 오른쪽부터 progress(0~1)만큼 덮는다.
@Composable
fun TraitProgressIcon(
    shape: TraitIconShape,
    progress: Float,
    filledColor: Color,
    emptyColor: Color,
    modifier: Modifier = Modifier
) {
    val path = remember(shape) { PathParser().parsePathString(shape.pathData).toPath() }
    val bounds = remember(path) { path.getBounds() }

    Canvas(modifier = modifier) {
        scale(size.width / TraitIconShape.ViewportSize, pivot = Offset.Zero) {
            val fraction = progress.coerceIn(0f, 1f)
            // 바깥쪽 선은 두 배 굵기로 먼저 그려, 위에 채우는 도형이 안쪽 절반을 가리게 한다.
            if (shape.isOutsideStroke) drawPath(path, filledColor, style = outlineStroke(TraitIconShape.StrokeWidth * 2))

            drawPath(path, emptyColor)
            if (fraction > 0f) {
                clipRect(left = bounds.right - bounds.width * fraction, top = 0f, right = size.width, bottom = size.height) {
                    drawPath(path, filledColor)
                }
            }

            if (!shape.isOutsideStroke) drawPath(path, filledColor, style = outlineStroke(TraitIconShape.StrokeWidth))
        }
    }
}

private fun outlineStroke(width: Float) = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
