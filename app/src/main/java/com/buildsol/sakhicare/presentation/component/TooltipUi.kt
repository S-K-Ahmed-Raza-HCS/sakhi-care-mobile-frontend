package com.buildsol.sakhicare.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/*
 * MVI usage
 * ---------
 * State : data class XState(val tooltip: TooltipUi? = null, ...)       // null = hidden
 * Intent: object TooltipDismissed                                      // reducer sets tooltip = null
 *
 * TooltipAnchor(tooltip = state.tooltip, onDismiss = { onIntent(TooltipDismissed) }) {
 *     IconButton(onClick = { onIntent(InfoClicked) }) { Icon(...) }
 * }
 *
 * Nothing here knows about domain models, ViewModels or navigation: it only takes
 * display strings, so it can live in the shared presentation/component layer.
 */

/** What the tooltip says. Put this in screen state; `null` means "not shown". */
@Immutable
data class TooltipUi(
    val message: String,
    val title: String? = null,
)

/** Which edge of the bubble the caret sits on. [Bottom] means the caret points down. */
enum class TooltipSide { Top, Bottom }

enum class TooltipCaretAlign { Start, Center, End }

@Immutable
data class TooltipCaret(
    val side: TooltipSide = TooltipSide.Bottom,
    val align: TooltipCaretAlign = TooltipCaretAlign.End,
    /** Distance from the aligned edge to the caret's centre. Ignored for [TooltipCaretAlign.Center]. */
    val inset: Dp = 32.dp,
    val width: Dp = 16.dp,
    val height: Dp = 10.dp,
)

object TooltipDefaults {
    val CornerRadius = 16.dp
    val MaxWidth = 320.dp

    /** Space between the caret tip and the anchor. */
    val AnchorGap = 4.dp
}

/**
 * Stateless bubble. Use directly for static placement, or through [TooltipAnchor] to
 * show it over another composable.
 *
 * Pass `caret = null` for a plain rounded card.
 */
@Composable
fun AppTooltip(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    caret: TooltipCaret? = TooltipCaret(),
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    cornerRadius: Dp = TooltipDefaults.CornerRadius,
    // Default 0: inside a Popup the window clips the shadow anyway.
    elevation: Dp = 0.dp,
) {
    val shape = remember(cornerRadius, caret) { TooltipShape(cornerRadius, caret) }
    // The caret is part of the shape's bounds, so content has to stay out of it.
    val extraTop = if (caret != null && caret.side == TooltipSide.Top) caret.height else 0.dp
    val extraBottom = if (caret != null && caret.side == TooltipSide.Bottom) caret.height else 0.dp

    Surface(
        modifier = modifier
            .widthIn(max = TooltipDefaults.MaxWidth)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = elevation,
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp + extraTop,
                bottom = 12.dp + extraBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (title != null) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/**
 * Wraps [anchor] and shows [tooltip] in a popup with the caret pointing at the anchor.
 * Visibility is driven entirely by [tooltip] (null = hidden), so it fits state-driven MVI.
 *
 * Dismissal: outside tap and back press call [onDismiss]. Optionally also after
 * [autoDismissMillis]. The caller must clear its state in [onDismiss].
 */
@Composable
fun TooltipAnchor(
    tooltip: TooltipUi?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    caret: TooltipCaret = TooltipCaret(),
    autoDismissMillis: Long? = null,
    anchor: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    Box(modifier) {
        anchor()

        if (tooltip != null) {
            val positionProvider = remember(caret, density) {
                TooltipPositionProvider(
                    caret = caret,
                    cornerRadius = TooltipDefaults.CornerRadius,
                    gap = TooltipDefaults.AnchorGap,
                    density = density,
                )
            }

            LaunchedEffect(tooltip, autoDismissMillis) {
                if (autoDismissMillis != null) {
                    delay(autoDismissMillis.milliseconds)
                    currentOnDismiss()
                }
            }

            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = onDismiss,
                // Focusable so an outside tap or back press reaches onDismissRequest.
                properties = PopupProperties(focusable = true),
            ) {
                AppTooltip(
                    message = tooltip.message,
                    title = tooltip.title,
                    caret = caret,
                )
            }
        }
    }
}

/** Horizontal centre of the caret inside a bubble of [widthPx], kept off the rounded corners. */
private fun TooltipCaret.centerX(
    widthPx: Float,
    cornerPx: Float,
    isRtl: Boolean,
    density: Density,
): Float = with(density) {
    val half = width.toPx() / 2f
    val insetPx = inset.toPx()
    val raw = when (align) {
        TooltipCaretAlign.Center -> widthPx / 2f
        TooltipCaretAlign.Start -> if (isRtl) widthPx - insetPx else insetPx
        TooltipCaretAlign.End -> if (isRtl) insetPx else widthPx - insetPx
    }
    val min = cornerPx + half
    val max = (widthPx - cornerPx - half).coerceAtLeast(min)
    raw.coerceIn(min, max)
}

/** One path: rounded rect + caret, so the fill is seamless. */
private data class TooltipShape(
    val cornerRadius: Dp,
    val caret: TooltipCaret?,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val cornerPx = with(density) { cornerRadius.toPx() }
        val caretHeightPx = caret?.let { with(density) { it.height.toPx() } } ?: 0f

        val top = if (caret?.side == TooltipSide.Top) caretHeightPx else 0f
        val bottom = size.height - if (caret?.side == TooltipSide.Bottom) caretHeightPx else 0f
        val body = Rect(0f, top, size.width, bottom)
        val radius = cornerPx.coerceAtMost(minOf(body.width, body.height) / 2f)

        val bodyPath = Path().apply {
            addRoundRect(RoundRect(body, CornerRadius(radius)))
        }
        if (caret == null) return Outline.Generic(bodyPath)

        val cx = caret.centerX(size.width, radius, layoutDirection == LayoutDirection.Rtl, density)
        val halfWidth = with(density) { caret.width.toPx() } / 2f
        // Base overlaps the body by 1px so no hairline shows between the two shapes.
        val caretPath = Path().apply {
            if (caret.side == TooltipSide.Bottom) {
                moveTo(cx - halfWidth, bottom - 1f)
                lineTo(cx, size.height)
                lineTo(cx + halfWidth, bottom - 1f)
            } else {
                moveTo(cx - halfWidth, top + 1f)
                lineTo(cx, 0f)
                lineTo(cx + halfWidth, top + 1f)
            }
            close()
        }

        return Outline.Generic(Path.combine(PathOperation.Union, bodyPath, caretPath))
    }
}

/** Places the bubble above/below the anchor so the caret tip sits over the anchor's centre. */
private class TooltipPositionProvider(
    private val caret: TooltipCaret,
    private val cornerRadius: Dp,
    private val gap: Dp,
    private val density: Density,
) : PopupPositionProvider {

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val cornerPx = with(density) { cornerRadius.toPx() }
        val gapPx = with(density) { gap.roundToPx() }

        val caretX = caret.centerX(
            widthPx = popupContentSize.width.toFloat(),
            cornerPx = cornerPx,
            isRtl = layoutDirection == LayoutDirection.Rtl,
            density = density,
        )
        // Clamped to the window; at the screen edge the caret ends up off-centre.
        val x = (anchorBounds.center.x - caretX.roundToInt())
            .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))

        val y = when (caret.side) {
            TooltipSide.Bottom -> anchorBounds.top - popupContentSize.height - gapPx
            TooltipSide.Top -> anchorBounds.bottom + gapPx
        }
        return IntOffset(x, y)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1C1B1F, widthDp = 380)
@Composable
private fun AppTooltipPreview() {
    SakhiCareTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppTooltip(
                title = "Title",
                message = "Supporting line text lorem ipsum dolor sit amet, consectetur",
            )
            AppTooltip(
                message = "No title, caret on top, centred",
                caret = TooltipCaret(side = TooltipSide.Top, align = TooltipCaretAlign.Center),
            )
            AppTooltip(
                title = "No caret",
                message = "Plain rounded card",
                caret = null,
            )
        }
    }
}