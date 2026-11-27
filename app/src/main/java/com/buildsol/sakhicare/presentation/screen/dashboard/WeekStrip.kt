package com.buildsol.sakhicare.presentation.screen.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

// 5 full cells plus half of the next one, so the half cell hints that the row scrolls.
private const val VISIBLE_DAYS = 7.2f

@Composable
fun WeekStrip(
    today: LocalDate,
    selected: LocalDate,
    loggedDays: Set<LocalDate>,
    dayTypes: Map<LocalDate, CycleDayType>,
    onSelect: (LocalDate) -> Unit,
    onMonthChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dates = remember(today) {
        val start = today.minusMonths(1).withDayOfMonth(1)
        val end = today.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth())
        List(ChronoUnit.DAYS.between(start, end).toInt() + 1) { start.plusDays(it.toLong()) }
    }

    val listState = rememberLazyListState(
        // Put today in the 5th slot so the 6th (half) cell is tomorrow.
        initialFirstVisibleItemIndex = (dates.indexOf(today) - 4).coerceAtLeast(0),
    )

    // Same stale-callback issue as the Route: the effect below starts once.
    val currentOnMonthChange by rememberUpdatedState(onMonthChange)

    LaunchedEffect(listState, dates) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { first -> YearMonth.from(dates[(first + 2).coerceIn(dates.indices)]) }
            .distinctUntilChanged()
            .collect { currentOnMonthChange(it) }
    }

    LazyRow(
        state = listState,
        modifier = modifier,
        flingBehavior = rememberSnapFlingBehavior(listState),
    ) {
        items(dates, key = { it.toEpochDay() }) { date ->
            DayCell(
                modifier = Modifier
                    .fillParentMaxWidth(1f / VISIBLE_DAYS)
                    .widthIn(min = 70.dp , max = 90.dp)
                    .padding(horizontal = 4.dp),
                day = date,
                type = dayTypes[date] ?: CycleDayType.None,
                isSelected = date == selected,
                isToday = date == today,
                isLogged = date in loggedDays,
                enabled = !date.isAfter(today),
                onClick = { onSelect(date) },
            )
        }
    }
}

enum class CycleDayType {
    None,

    /** Logged by the user: solid fill. */
    Period,

    /** Estimated: same hue, light tint, so logged vs predicted differs in intensity, not hue. */
    PredictedPeriod,
    OvulationWindow,

    /** Logged spotting: no fill, a dot under the number. */
    Spotting,
}

@Immutable
private data class OvulationColors(
    val container: Color,
    val content: Color,
)

@Composable
private fun ovulationColors(): OvulationColors {
    val scheme = MaterialTheme.colorScheme
    return if (isSystemInDarkTheme()) {
        OvulationColors(
            container = scheme.tertiary,
            content = scheme.onTertiaryContainer,
        )
    } else {
        OvulationColors(
            container = scheme.tertiary,
            content = scheme.onTertiaryContainer,
        )
    }
}

@Composable
fun DayCell(
    modifier: Modifier = Modifier,
    day: LocalDate,
    type: CycleDayType = CycleDayType.None,
    isSelected: Boolean,
    isToday: Boolean,
    isLogged: Boolean = false,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val ovulation = ovulationColors()
    val cellShape = RoundedCornerShape(8.dp)

    val container by animateColorAsState(
        targetValue = when (type) {
            CycleDayType.Period -> scheme.primary
            CycleDayType.PredictedPeriod -> Color(0xFFFFD6E0)
            CycleDayType.OvulationWindow -> if(LocalDate.now().isBefore(day)) Color(0xFFFFE082) else ovulation.container
            CycleDayType.Spotting,
            CycleDayType.None -> Color.Transparent
        },
        animationSpec = tween(300),
        label = "container",
    )
    val content by animateColorAsState(
        targetValue = when (type) {
            CycleDayType.Period -> scheme.onPrimary
            CycleDayType.PredictedPeriod,
            CycleDayType.Spotting -> scheme.primary
            CycleDayType.OvulationWindow -> ovulation.content
            CycleDayType.None -> if (enabled) scheme.onSurface
            else scheme.onSurface.copy(alpha = 0.38f)
        },
        animationSpec = tween(300),
        label = "content",
    )
    // Unselected days have no border: a full outline grid competes with selection.
    val border by animateColorAsState(
        targetValue = when {
            isSelected -> if(type == CycleDayType.Period) scheme.outline else scheme.primary
            isToday -> scheme.primary.copy(alpha = 0.5f)
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "border",
    )
    val cellFill by animateColorAsState(
        targetValue = if (isToday && !isSelected && type == CycleDayType.None) {
            scheme.surfaceContainerHigh
        } else {
            Color.Transparent
        },
        animationSpec = tween(200),
        label = "cellFill",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (isLogged) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dot",
    )

    Column(
        modifier = modifier
            .semantics {
                contentDescription = "${day.dayOfMonth} ${day.month.name.lowercase()}"
                stateDescription = listOfNotNull(
                    when (type) {
                        CycleDayType.Period -> "period day"
                        CycleDayType.PredictedPeriod -> "predicted period day"
                        CycleDayType.OvulationWindow -> "estimated fertile window"
                        CycleDayType.Spotting -> "spotting"
                        CycleDayType.None -> null
                    },
                    "logged".takeIf { isLogged },
                    "selected".takeIf { isSelected },
                    "today".takeIf { isToday },
                ).joinToString(", ")
            }
            .clip(cellShape)
            .border(1.dp, border, cellShape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .background(cellFill)
            .background(container)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.labelMedium,
            color = content,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .clip(cellShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "%02d".format(day.dayOfMonth),
                style = MaterialTheme.typography.bodyLarge,
                color = content,
                maxLines = 1,
                softWrap = false,
            )
            if (type == CycleDayType.Spotting) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .size(4.dp)
                        .background(content, CircleShape)
                )
            }
        }
//        Spacer(Modifier.height(4.dp))
//        Box(
//            Modifier
//                .size(5.dp)
//                .graphicsLayer { scaleX = dotScale; scaleY = dotScale }
//                .background(scheme.primary, CircleShape)
//        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun WeekStripPreview() {
    SakhiCareTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            val today = LocalDate.of(2026, 10, 20)
            WeekStrip(
                today = today,
                selected = today,
                loggedDays = setOf(today.minusDays(1), today.minusDays(3)),
                dayTypes = mapOf(
                    today.minusDays(3) to CycleDayType.Period,
                    today.minusDays(2) to CycleDayType.Period,
                    today.minusDays(1) to CycleDayType.Spotting,
                    today.plusDays(2) to CycleDayType.PredictedPeriod,
                    today.plusDays(3) to CycleDayType.OvulationWindow,
                ),
                onSelect = {},
                onMonthChange = {},
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DayCellPreview() {
    SakhiCareTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                DayCell(
                    day = LocalDate.of(2026, 10, 16),
                    isSelected = false,
                    isToday = true,
                    isLogged = true,
                    enabled = true,
                    onClick = {},
                )
                DayCell(
                    day = LocalDate.of(2026, 10, 17),
                    type = CycleDayType.Period,
                    isSelected = true,
                    isToday = false,
                    isLogged = true,
                    enabled = false,
                    onClick = {},
                )
                DayCell(
                    day = LocalDate.of(2026, 10, 18),
                    type = CycleDayType.PredictedPeriod,
                    isSelected = false,
                    isToday = false,
                    enabled = true,
                    onClick = {},
                )
                DayCell(
                    day = LocalDate.of(2026, 10, 19),
                    type = CycleDayType.OvulationWindow,
                    isSelected = false,
                    isToday = false,
                    enabled = true,
                    onClick = {},
                )
                DayCell(
                    day = LocalDate.of(2026, 10, 20),
                    type = CycleDayType.Spotting,
                    isSelected = false,
                    isToday = false,
                    isLogged = true,
                    enabled = true,
                    onClick = {},
                )
            }
        }
    }
}