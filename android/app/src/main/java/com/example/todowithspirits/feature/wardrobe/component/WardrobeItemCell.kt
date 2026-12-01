package com.example.todowithspirits.feature.wardrobe.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.todowithspirits.R
import com.example.todowithspirits.component.noRippleClickable
import com.example.todowithspirits.feature.wardrobe.model.WardrobeItem
import com.example.todowithspirits.theme.SpiritTodoTheme

private val CellShape = RoundedCornerShape(8.dp)

// 착용 해제용 칸. 그리드 맨 앞에 항상 둔다.
@Composable
fun WardrobeNoneCell(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WardrobeCellFrame(isSelected = isSelected, onClick = onClick, modifier = modifier) {
        Image(
            painter = painterResource(R.drawable.widgetly_none_48),
            contentDescription = null
        )
    }
}

@Composable
fun WardrobeItemCell(
    item: WardrobeItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WardrobeCellFrame(isSelected = isSelected, onClick = onClick, modifier = modifier) {
        if (item.imageUrl != null) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            )
        }

        Image(
            painter = if(item.isFavorite) painterResource(R.drawable.widgetly_star_14) else painterResource(R.drawable.widgetly_empty_star_14),
            contentDescription = null,
            colorFilter = ColorFilter.tint(
                if (item.isFavorite) SpiritTodoTheme.color.key01 else SpiritTodoTheme.color.stroke01
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .noRippleClickable(onClick = onFavoriteClick)
        )
    }
}

@Composable
private fun WardrobeCellFrame(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(SpiritTodoTheme.color.white, CellShape)
            .border(
                width = 1.dp,
                color = if (isSelected) SpiritTodoTheme.color.font01 else SpiritTodoTheme.color.stroke01,
                shape = CellShape
            )
            .noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}
