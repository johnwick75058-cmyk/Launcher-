package com.kumkum.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kumkum.home.R

/**
 * Page indicator dots with a continuous sliding white pill highlight synchronized to pager scroll.
 */
@Composable
fun SlidingPageIndicator(
    pageCount: Int,
    currentPage: Int,
    currentPageOffsetFraction: Float,
    modifier: Modifier = Modifier
) {
    if (pageCount <= 0) return

    val dotSize = 6.dp
    val dotSpacing = 10.dp
    val pillWidth = 18.dp
    val stepDp = dotSize + dotSpacing
    val horizontalOverhang = (pillWidth - dotSize) / 2f

    val density = LocalDensity.current
    val stepPx = with(density) { stepDp.toPx() }
    val clampedPosition = (currentPage + currentPageOffsetFraction)
        .coerceIn(0f, (pageCount - 1).coerceAtLeast(0).toFloat())

    val totalTrackWidth = dotSize * pageCount + dotSpacing * (pageCount - 1) + horizontalOverhang * 2
    val a11yDescription = stringResource(
        R.string.cd_page_indicator,
        (currentPage + 1).coerceIn(1, pageCount),
        pageCount
    )

    Box(
        modifier = modifier
            .width(totalTrackWidth)
            .height(14.dp)
            .semantics { contentDescription = a11yDescription },
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dotSpacing),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.Center)
        ) {
            repeat(pageCount) {
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .background(
                            color = Color.White.copy(alpha = 0.36f),
                            shape = CircleShape
                        )
                )
            }
        }

        // Active sliding pill tracks the finger continuously
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(dotSize)
                .graphicsLayer {
                    translationX = clampedPosition * stepPx
                }
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(percent = 50)
                )
        )
    }
}
