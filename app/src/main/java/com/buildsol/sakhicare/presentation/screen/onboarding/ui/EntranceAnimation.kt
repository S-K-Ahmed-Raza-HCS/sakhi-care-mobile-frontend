package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Wraps content so it fades and slides up into place when the screen becomes visible.
 * Each block is given a [delayIndex] so successive blocks on the same screen enter in a
 * staggered cascade. The visible state is driven internally by [key]: the first time a
 * given key is seen the blocks start hidden, then a LaunchedEffect flips them visible
 * on the next frame — so navigating back into a screen re-triggers the entrance.
 */
@Composable
fun StaggeredEntrance(
    key: Any,
    delayIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var revealed by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key) { revealed = true }

    AnimatedVisibility(
        visible = revealed,
        enter = slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(420, delayMillis = delayIndex * 55, easing = EaseOutCubic),
        ) + fadeIn(tween(320, delayMillis = delayIndex * 55)),
        exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut(tween(220)),
        modifier = modifier,
    ) {
        content()
    }
}
