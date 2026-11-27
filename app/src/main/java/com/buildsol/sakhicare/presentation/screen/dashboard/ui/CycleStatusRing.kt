package com.buildsol.sakhicare.presentation.screen.dashboard.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.screen.dashboard.CyclePhaseUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusState
import com.buildsol.sakhicare.presentation.screen.dashboard.FertileUi
import com.buildsol.sakhicare.presentation.screen.dashboard.NextPeriodUi
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import kotlin.math.roundToInt

private val RingSize = 200.dp
private val RingStroke = 20.dp
private val BoxHeight = 56.dp

@Composable
fun CycleStatusCard(
    state: CycleStatusState,
    onIntent: (CycleStatusIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val phase = (state as? CycleStatusState.Content)?.phase

    // Whole-card tint: subtle, composited over the surface so text contrast stays intact.
//    val tint by animateColorAsState(
//        targetValue = when (phase) {
//            CyclePhaseUi.Period, CyclePhaseUi.Overdue -> scheme.primary.copy(alpha = 0.12f)
//            CyclePhaseUi.Fertile -> scheme.tertiary.copy(alpha = 0.16f)
//            else -> scheme.primary.copy(alpha = 0.1f)
//        }.compositeOver(scheme.surface),
//        animationSpec = tween(600),
//        label = "cardTint",
//    )

    val tint = Color(0xFFFBF1EE)

    Surface(
        modifier = modifier
            .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.large),
        shape = RoundedCornerShape(24.dp), color = tint,
        shadowElevation = 2.dp,
        tonalElevation = 2.dp

    ){
        Column(
            modifier = Modifier
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.cycle_status_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    onClick = { onIntent(CycleStatusIntent.EditClicked) },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_pen),
                            contentDescription = stringResource(R.string.cycle_status_edit),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            CycleRing(state = state, onIntent = onIntent)
            Spacer(Modifier.height(16.dp))
            StatusBoxes(state = state, onIntent = onIntent)
        }
    }
}

@Composable
private fun CycleRing(
    state: CycleStatusState,
    onIntent: (CycleStatusIntent) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val content = state as? CycleStatusState.Content
    val cycleLength = content?.cycleLength ?: 1
    val targetDay = content?.let { minOf(it.cycleDay, it.cycleLength) } ?: 0

//    val tint by animateColorAsState(
//        targetValue = when (phase) {
//            CyclePhaseUi.Period, CyclePhaseUi.Overdue -> scheme.primary.copy(alpha = 0.12f)
//            CyclePhaseUi.Fertile -> scheme.tertiary.copy(alpha = 0.16f)
//            else -> scheme.primary.copy(alpha = 0.1f)
//        }.compositeOver(scheme.surface),
//        animationSpec = tween(600),
//        label = "cardTint",
//    )

    val tint = Color(0xFFFBF1EE)
    val shownDay = remember { Animatable(0f) }
    LaunchedEffect(targetDay) {
        shownDay.animateTo(targetDay.toFloat(), tween(1100, easing = FastOutSlowInEasing))
    }
    val shownDayState = shownDay.asState()
    val pulse = rememberPulse(enabled = content?.phase == CyclePhaseUi.Overdue)

    val dashColor = Color(0xFFE8604A)

    val trackColor = Color(0xFFD9D9D9)
    val primary = scheme.primary
    val tertiary = scheme.tertiary
    val description = content?.let {
        stringResource(R.string.cycle_status_ring_description, it.cycleDay, it.cycleLength)
    }

    Box(
        modifier = Modifier
            .size(RingSize)
            .semantics(mergeDescendants = true) { description?.let { contentDescription = it } },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = RingStroke.toPx()
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val stroke = Stroke(width = strokePx)

            // Days are measured in "cycle-day units": day d occupies [d - 1, d].
            fun arc(
                fromDay: Float,
                toDay: Float,
                color: Color,
                alpha: Float = 1f,
                cap: StrokeCap = StrokeCap.Butt,
            ) {
                if (toDay <= fromDay) return

                // Round caps stick out by strokePx/2 past each end, so pull each end in by that much.
                val radius = arcSize.width / 2f
                val capDeg = if (cap == StrokeCap.Round) {
                    Math.toDegrees((strokePx / 2f / radius).toDouble()).toFloat()
                } else 0f

                val sweep = 360f * (toDay - fromDay) / cycleLength - 2f * capDeg

                drawArc(
                    color = color,
                    startAngle = -90f + 360f * fromDay / cycleLength + capDeg,
                    // tiny positive sweep so a very short arc still renders as a round dot
                    sweepAngle = sweep.coerceAtLeast(0.01f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    alpha = alpha,
                    style = Stroke(strokePx, cap = cap),
                )
            }

            // 1. Track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke,
            )

            if (content != null) {
                val elapsed = shownDayState.value
                val a = pulse.value
                val periodEnd = content.periodDays.toFloat()

                // 2. Faint markers showing where each phase sits in the cycle
                content.fertileDays?.let { arc((it.first - 1).toFloat(), it.last.toFloat(), tertiary, 0.28f,StrokeCap.Round  )}
                arc(0f, periodEnd, primary, 0.28f,cap = StrokeCap.Round)

                // 3. Elapsed days: soft primary tint, solid inside the period / fertile window
                arc(0f, elapsed, primary, 0.38f * a,StrokeCap.Round)
                arc(0f, minOf(elapsed, periodEnd), primary, a,cap = StrokeCap.Round)
                content.fertileDays?.let {
                    arc((it.first - 1).toFloat(), minOf(elapsed, it.last.toFloat()), tertiary, a,cap = StrokeCap.Round)
                }
            }

            // 4. Dashed inner circle, colour follows the current phase
            val dashRadius = size.minDimension / 2f - strokePx - 5.dp.toPx()
            drawCircle(
                color = dashColor,
                radius = dashRadius,
                style = Stroke(
                    cap = StrokeCap.Round,
                    width = 4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 8.dp.toPx())),
                ),
            )
            drawCircle(
                color = tint,
                radius = dashRadius + 2.dp.toPx(),
                style = Stroke(
                    cap = StrokeCap.Round,
                    width = 3.dp.toPx(),
                ),
            )

        }

        RingCenter(
            state = state,
            shownDay = shownDayState,
            onLogClick = { onIntent(CycleStatusIntent.LogClicked) },
        )
    }
}

@Composable
private fun RingCenter(
    state: CycleStatusState,
    shownDay: State<Float>,
    onLogClick: () -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = 130.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (state) {
            CycleStatusState.Loading -> Unit

            CycleStatusState.Empty -> {
                Text(
                    text = stringResource(R.string.cycle_status_start_now),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onLogClick,
                    modifier = Modifier.height(32.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = stringResource(R.string.cycle_status_log),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            is CycleStatusState.Content -> {
                if (state.phase == CyclePhaseUi.Overdue) {
                    val late = state.nextPeriod as? NextPeriodUi.Late
                    Text(
                        text = stringResource(
                            if (late != null) R.string.cycle_status_period_late else R.string.cycle_status_period_due,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (late != null) {
                            pluralStringResource(R.plurals.cycle_status_days, late.days, late.days)
                        } else {
                            stringResource(R.string.cycle_status_today)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                rotationY = -180f
                            },
                    )
                    Text(
                        text = stringResource(R.string.cycle_status_cycle_day),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    DayCounter(shownDay = shownDay, cycleLength = state.cycleLength)
                }
            }
        }
    }
}

@Composable
private fun DayCounter(shownDay: State<Float>, cycleLength: Int) {
    val day = shownDay.value.roundToInt().toString().padStart(2, '0')
    Row(modifier = Modifier.height(IntrinsicSize.Min),verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$day/",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Box(modifier = Modifier.fillMaxHeight(),){
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = cycleLength.toString(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Normal
                ),
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun StatusBoxes(
    state: CycleStatusState,
    onIntent: (CycleStatusIntent) -> Unit,
) {
    if (state is CycleStatusState.Loading) {
        Spacer(Modifier.height(BoxHeight))
        return
    }

    val scheme = MaterialTheme.colorScheme
    val content = state as? CycleStatusState.Content

    val (leftTitle, leftSubtitle) = when (val next = content?.nextPeriod) {
        is NextPeriodUi.InDays ->
            pluralStringResource(R.plurals.cycle_status_days, next.days, next.days) to
                stringResource(R.string.cycle_status_until_next_period)
        NextPeriodUi.DueToday ->
            stringResource(R.string.cycle_status_today) to stringResource(R.string.cycle_status_period_due)
        is NextPeriodUi.Late ->
            pluralStringResource(R.plurals.cycle_status_days, next.days, next.days) to
                stringResource(R.string.cycle_status_past_expected)
        null ->
            stringResource(R.string.cycle_status_unavailable) to
                stringResource(R.string.cycle_status_until_next_period)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left box: informational only, never clickable.
        InfoBox(
            modifier = Modifier.weight(1f),
            accent = if (content != null) scheme.primary else scheme.outline,
            container = Color.Transparent,
            icon = R.drawable.outlined_drop,
            title = leftTitle,
            subtitle = leftSubtitle,
            onClick = null,
        )

        val fertileSubtitle = stringResource(R.string.cycle_status_fertile_window)
        when (val fertile = content?.fertile) {
            is FertileUi.On -> InfoBox(
                modifier = Modifier.weight(1f),
                accent = scheme.tertiary,
                container = Color.Transparent,
                icon = R.drawable.fertile_flower,
                title = fertile.rangeLabel,
                subtitle = fertileSubtitle,
                onClick = { onIntent(CycleStatusIntent.FertileWindowDetailClicked) },
            )

            FertileUi.Off -> InfoBox(
                modifier = Modifier.weight(1f),
                accent = scheme.tertiary,
                container = Color(0xFFFFE082),
                icon = R.drawable.fertile_flower,
                title = stringResource(R.string.cycle_status_turn_on),
                iconBackground = Color.White,
                subtitle = fertileSubtitle,
                onClick = { onIntent(CycleStatusIntent.FertileWindowClicked) },
                bell = Icons.Outlined.NotificationsOff
            )

            null -> InfoBox(
                modifier = Modifier.weight(1f),
                accent = scheme.outline,
                container = Color.Transparent,
                icon = R.drawable.fertile_flower,
                title = stringResource(R.string.cycle_status_unavailable),
                subtitle = fertileSubtitle,
                onClick = null,
            )
        }
    }
}

@Composable
private fun InfoBox(
    accent: Color,
    container: Color,
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    iconBackground:Color = Color.Transparent,
    bell : ImageVector? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
    val body: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier
                .size(24.dp)
                .background(iconBackground, shape = CircleShape),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ){
                    if (bell != null) {
                        Icon(
                            imageVector = bell,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = shape, color = container, border = border, content = body)
    } else {
        Surface(modifier = modifier, shape = shape, color = container, border = border, content = body)
    }
}

/** Pulsing alpha multiplier for the late-period state; a constant 1f otherwise (no running animation). */
@Composable
private fun rememberPulse(enabled: Boolean): State<Float> {
    if (!enabled) return remember { mutableFloatStateOf(1f) }
    val transition = rememberInfiniteTransition(label = "overduePulse")
    return transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "overduePulseAlpha",
    )
}



/**
 * The ring sweep and day counter animate from 0, so a static preview can show an empty ring.
 * Use "Start Interactive Mode" (or run on a device) to see the real animation.
 */

// 28-day cycle, 5-day period, fertile window on days 10..15
private fun content(
    phase: CyclePhaseUi,
    cycleDay: Int,
    nextPeriod: NextPeriodUi,
    fertileOn: Boolean,
    cycleLength: Int = 28,
) = CycleStatusState.Content(
    phase = phase,
    cycleDay = cycleDay,
    cycleLength = cycleLength,
    periodDays = 5,
    fertileDays = if (fertileOn) 10..15 else null,
    nextPeriod = nextPeriod,
    fertile = if (fertileOn) FertileUi.On("19 Oct – 24 Oct") else FertileUi.Off,
)

@Composable
private fun PreviewCard(state: CycleStatusState) {
    SakhiCareTheme {
        Surface {
            CycleStatusCard(
                state = state,
                onIntent = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun LoadingPreview() = PreviewCard(CycleStatusState.Loading)

@Preview(name = "Empty (no period logged)", showBackground = true)
@Composable
private fun EmptyPreview() = PreviewCard(CycleStatusState.Empty)

@Preview(name = "Period, day 3, fertile off", showBackground = true)
@Composable
private fun PeriodPreview() = PreviewCard(
    content(CyclePhaseUi.Period, cycleDay = 3, nextPeriod = NextPeriodUi.InDays(26), fertileOn = false),
)

@Preview(name = "Regular, day 9, fertile off", showBackground = true)
@Composable
private fun RegularFertileOffPreview() = PreviewCard(
    content(CyclePhaseUi.Regular, cycleDay = 9, nextPeriod = NextPeriodUi.InDays(20), fertileOn = false),
)

@Preview(name = "Regular, day 9, fertile on", showBackground = true)
@Composable
private fun RegularFertileOnPreview() = PreviewCard(
    content(CyclePhaseUi.Regular, cycleDay = 9, nextPeriod = NextPeriodUi.InDays(20), fertileOn = true),
)

@Preview(name = "Fertile window, day 12", showBackground = true)
@Composable
private fun FertilePreview() = PreviewCard(
    content(CyclePhaseUi.Fertile, cycleDay = 12, nextPeriod = NextPeriodUi.InDays(17), fertileOn = true),
)

