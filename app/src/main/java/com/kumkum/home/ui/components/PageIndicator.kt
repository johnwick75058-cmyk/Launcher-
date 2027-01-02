package com.kumkum.home.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kumkum.home.R

private val DotsEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Classic iOS 18 page indicator dots: smooth alpha crossfade (no sliding pill).
 */
@Composable
fun SlidingPageIndicator(
    pageCount: Int,
    currentPage: Int,
    @Suppress("UNUSED_PARAMETER") currentPageOffsetFraction: Float,
    modifier: Modifier = Modifier
) {
    if (pageCount <= 0) return

    val dotSize = 7.dp
    val dotSpacing = 8.dp
    val a11yDescription = stringResource(
        R.string.cd_page_indicator,
        (currentPage + 1).coerceIn(1, pageCount),
        pageCount
    )

    Row(
        modifier = modifier
            .height(16.dp)
            .semantics { contentDescription = a11yDescription },
        horizontalArrangement = Arrangement.spacedBy(dotSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val alpha by animateFloatAsState(
                targetValue = if (selected) 1f else 0.36f,
                animationSpec = tween(durationMillis = 220, easing = DotsEaseOut),
                label = "pageDotAlpha_$index"
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer { this.alpha = alpha }
                    .background(color = Color.White, shape = CircleShape)
            )
        }
    }
}
