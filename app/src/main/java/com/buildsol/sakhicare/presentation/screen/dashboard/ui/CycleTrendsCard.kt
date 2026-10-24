package com.buildsol.sakhicare.presentation.screen.dashboard.ui

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.component.CycleBarChart
import com.buildsol.sakhicare.presentation.component.CycleChartLegend
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleBarUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsEffect
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsState
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.CycleTrendsViewModel
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme


@Composable
fun CycleTrendsRoute(
    onNavigateToInsights: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CycleTrendsViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CycleTrendsEffect.NavigateToInsights -> onNavigateToInsights()
            }
        }
    }

    CycleTrendsCard(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}


@Composable
fun CycleTrendsCard(
    state: CycleTrendsState,
    onIntent: (CycleTrendsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CardHeader(state, onIntent)

            when (state) {
                CycleTrendsState.Loading -> LoadingBody()
                is CycleTrendsState.Locked -> LockedBody(state)
                is CycleTrendsState.Content -> ContentBody(state, onIntent)
            }

            StatTiles(state)
        }
    }
}

@Composable
private fun CardHeader(state: CycleTrendsState, onIntent: (CycleTrendsIntent) -> Unit) {
    val isContent = state is CycleTrendsState.Content
    val subtitle = when (state) {
        CycleTrendsState.Loading -> ""
        is CycleTrendsState.Locked -> "Unlocks after ${state.required} logged cycles"
        is CycleTrendsState.Content -> "Average of the last ${state.bars.size} cycles"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isContent) Modifier.clickable { onIntent(CycleTrendsIntent.InsightsClicked) } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Cycle trends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (isContent) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "View detailed insights",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ContentBody(state: CycleTrendsState.Content, onIntent: (CycleTrendsIntent) -> Unit) {
    val description = remember(state.bars, state.averageDays) {
        state.bars.joinToString(prefix = "Cycle lengths in days: ", postfix = ". Average ${state.averageDays} days.") {
            "${it.rangeLabel}, ${it.lengthDays}"
        }
    }

    Text(
        text = "Cycle length (days)",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Box(modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ){
        CycleBarChart(
            bars = state.bars,
            averageDays = state.averageDays,
            selectedIndex = state.selectedIndex,
            onBarClick = { onIntent(CycleTrendsIntent.BarClicked(it)) },
            contentDescription = description,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(180.dp),
        )
    }

    val caption = state.selectedIndex
        ?.let { "${state.bars[it].rangeLabel} · ${state.bars[it].lengthDays} days" }
        ?: "Tap a bar to see its dates"
    Text(
        text = caption,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
    )

    CycleChartLegend(averageDays = state.averageDays)
}

@Composable
private fun LockedBody(state: CycleTrendsState.Locked) {
    // Placeholder bars are decorative only: dimmed, no values, hidden from accessibility.
    val placeholder = remember { listOf(26, 28, 30).map { CycleBarUi(it, "", "") } }

    Box(contentAlignment = Alignment.Center) {
        CycleBarChart(
            bars = placeholder,
            averageDays = null,
            selectedIndex = null,
            onBarClick = {},
            contentDescription = null,
            showValues = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .alpha(0.3f),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Log ${state.required} cycles to unlock insights",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${state.logged} of ${state.required} cycles logged",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LoadingBody() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .pulse()
            .background(
                MaterialTheme.colorScheme.surfaceContainerHighest,
                RoundedCornerShape(12.dp)
            ),
    )
}

@Composable
private fun StatTiles(state: CycleTrendsState) {
    val isLoading = state is CycleTrendsState.Loading
    val avg = (state as? CycleTrendsState.Content)?.averageDays?.let { "$it days" }
    val free = (state as? CycleTrendsState.Content)?.freeDays?.let { "$it days" }

    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            value = avg,
            label = "Avg. cycle length",
            icon = Icons.Outlined.WaterDrop,
            isLoading = isLoading,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        StatTile(
            value = free,
            label = "Free days",
            icon = Icons.Outlined.EventAvailable,
            isLoading = isLoading,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun StatTile(
    value: String?,
    label: String,
    icon: ImageVector,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val container = MaterialTheme.colorScheme.primaryContainer
    val content = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = modifier
            .background(container, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (isLoading) {
                Box(
                    Modifier
                        .size(width = 56.dp, height = 20.dp)
                        .pulse()
                        .background(content.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
                )
            } else {
                Text(
                    text = value ?: "–",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (value == null) content.copy(alpha = 0.6f) else content,
                )
            }
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = content)
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun Modifier.pulse(): Modifier {
    val alpha = rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulseAlpha",
    )
    return graphicsLayer { this.alpha = alpha.value }
}




@Composable
private fun PreviewTheme(content: @Composable () -> Unit) {
    SakhiCareTheme(
        darkTheme = isSystemInDarkTheme()
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

private val sampleBars = listOf(
    CycleBarUi(lengthDays = 28, axisLabel = "Aug–Sep", rangeLabel = "Aug 20 – Sep 17"),
    CycleBarUi(lengthDays = 27, axisLabel = "Sep–Oct", rangeLabel = "Sep 17 – Oct 14"),
    CycleBarUi(lengthDays = 29, axisLabel = "Oct–Nov", rangeLabel = "Oct 14 – Nov 12"),
)

private val contentState = CycleTrendsState.Content(
    bars = sampleBars,
    averageDays = 28,
    freeDays = 12,
    selectedIndex = null,
)

@Preview(name = "Content", showBackground = true, widthDp = 380)
@Composable
private fun ContentPreview() {
    PreviewTheme {
        CycleTrendsCard(state = contentState, onIntent = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Content - bar selected", showBackground = true, widthDp = 380)
@Composable
private fun ContentSelectedPreview() {
    PreviewTheme {
        CycleTrendsCard(
            state = contentState.copy(selectedIndex = 1),
            onIntent = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "Locked", showBackground = true, widthDp = 380)
@Composable
private fun LockedPreview() {
    PreviewTheme {
        CycleTrendsCard(
            state = CycleTrendsState.Locked(logged = 1, required = 3),
            onIntent = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "Loading", showBackground = true, widthDp = 380)
@Composable
private fun LoadingPreview() {
    PreviewTheme {
        CycleTrendsCard(
            state = CycleTrendsState.Loading,
            onIntent = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(
    name = "Content - dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ContentDarkPreview() {
    PreviewTheme {
        CycleTrendsCard(state = contentState, onIntent = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(
    name = "Locked - dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun LockedDarkPreview() {
    PreviewTheme {
        CycleTrendsCard(
            state = CycleTrendsState.Locked(logged = 1, required = 3),
            onIntent = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}