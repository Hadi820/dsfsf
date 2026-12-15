package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Smooth entrance animation for list sections and cards.
 * Uses staggered offset under 320ms so scrolling stays responsive.
 */
@Composable
fun AnimatedScrollReveal(
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val alphaAnim = remember { Animatable(0f) }
    val offsetAnim = remember { Animatable(22f) }

    LaunchedEffect(Unit) {
        val staggerDelay = (index.coerceIn(0, 6) * 35).toLong()
        if (staggerDelay > 0L) delay(staggerDelay)
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            )
        }
        launch {
            offsetAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    androidx.compose.foundation.layout.Box(
        modifier = modifier.graphicsLayer {
            alpha = alphaAnim.value
            translationY = offsetAnim.value
        },
    ) {
        content()
    }
}

/**
 * Animates progress ratios smoothly from 0 -> target value on enter or updates.
 */
@Composable
fun animateProgressValue(target: Float, durationMillis: Int = 650): Float {
    val clamped = target.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
        label = "progress_anim",
    )
    return animated
}

/**
 * Animates numeric currency/count values smoothly for Hero cards & KPIs.
 */
@Composable
fun animateLongValue(target: Long, durationMillis: Int = 550): Long {
    val animated by animateFloatAsState(
        targetValue = target.toFloat(),
        animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
        label = "long_counter_anim",
    )
    return animated.toLong()
}

/**
 * Tactile spring scale down when pressed without intercepting Surface click handling.
 */
@Composable
fun rememberPressScaleModifier(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "press_scale",
    )
    return Modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Returns true once the LazyColumn has scrolled past its initial header area.
 */
@Composable
fun rememberIsScrolled(
    listState: LazyListState,
    thresholdIndex: Int = 0,
    thresholdOffsetPx: Int = 24,
): State<Boolean> {
    return remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > thresholdIndex ||
                (listState.firstVisibleItemIndex == thresholdIndex &&
                    listState.firstVisibleItemScrollOffset > thresholdOffsetPx)
        }
    }
}

/**
 * Subtle scroll-driven parallax + gentle scale compression for the Hero Card at index 0.
 */
fun Modifier.heroScrollParallax(listState: LazyListState): Modifier {
    return this.graphicsLayer {
        if (listState.firstVisibleItemIndex == 0) {
            val offset = listState.firstVisibleItemScrollOffset.toFloat()
            val progress = (offset / 520f).coerceIn(0f, 1f)
            translationY = offset * 0.14f
            alpha = 1f - (progress * 0.22f)
            val s = 1f - (progress * 0.03f)
            scaleX = s
            scaleY = s
        }
    }
}

/**
 * Floating "Ke Atas" pill button that appears smoothly when scrolled down.
 */
@Composable
fun ScrollToTopPillButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.85f) + slideInVertically { it / 2 },
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f) + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)),
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                .testTag("scroll_to_top_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Kembali ke atas",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Ke Atas",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}
