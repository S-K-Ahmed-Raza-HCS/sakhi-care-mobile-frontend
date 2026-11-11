package com.buildsol.sakhicare.presentation.screen.dashboard.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.RecommendationViewModel
import com.buildsol.sakhicare.presentation.screen.dashboard.CardUi
import com.buildsol.sakhicare.presentation.screen.dashboard.RecommendationIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.RecommendationState
import com.buildsol.sakhicare.presentation.theme.IconSize
import com.buildsol.sakhicare.presentation.theme.IconSizes

private val BorderPink = Color(0xFFE06A8E)
private val InsightAmber = Color(0xFFE09B00)
private val MythBlue = Color(0xFF1E88E5)
private val NoBg = Color(0xFFFFD0D0)
private val NoFg = Color(0xFFE53935)
private val YesBg = Color(0xFFCDEFD3)
private val YesFg = Color(0xFF2E9E4F)

// Theme-aware semantic colors (used as fallbacks when theme colors are preferred)
@Composable
private fun InsightAmberColor() = MaterialTheme.colorScheme.tertiaryContainer
@Composable
private fun InsightAmberContent() = MaterialTheme.colorScheme.onTertiaryContainer
@Composable
private fun MythBlueColor() = MaterialTheme.colorScheme.secondaryContainer
@Composable
private fun MythBlueContent() = MaterialTheme.colorScheme.onSecondaryContainer
@Composable
private fun NoBgColor() = MaterialTheme.colorScheme.errorContainer
@Composable
private fun NoFgColor() = MaterialTheme.colorScheme.onErrorContainer
@Composable
private fun YesBgColor() = MaterialTheme.colorScheme.secondaryContainer
@Composable
private fun YesFgColor() = MaterialTheme.colorScheme.onSecondaryContainer

private val CardHeight = 150.dp
private val CardShape = RoundedCornerShape(16.dp)


@Composable
fun RecommendationSection(
    modifier: Modifier = Modifier,
    viewModel: RecommendationViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RecommendationSectionContent(state, viewModel::onIntent, modifier)
}


@Composable
fun RecommendationSectionContent(
    state: RecommendationState,
    onIntent: (RecommendationIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.cards.isEmpty()) return

    Column(modifier) {
        Text(
            text = "Today's Recommendation",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))

        val listState = rememberLazyListState()
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.cards, key = { it.id }) { card ->
                // 85% width so the next card peeks in and hints at scrolling
                val cardModifier = Modifier.fillParentMaxWidth(0.65f)
                when (card) {
                    is CardUi.Insight -> InsightCard(card, cardModifier)
                    is CardUi.Myth -> MythCard(
                        card = card,
                        onAnswer = { guess -> onIntent(RecommendationIntent.AnswerMyth(card.id, guess)) },
                        modifier = cardModifier
                    )
                }
            }
        }
    }
}

@Composable
private fun CardContainer(
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .height(CardHeight)
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
            .padding(10.dp),
        content = content
    )
}

@Composable
private fun CardHeader(icon: @Composable () -> Unit, title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon()
        Spacer(Modifier.width(8.dp))
        Text(title, color = color, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun InsightCard(card: CardUi.Insight, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    CardContainer(modifier) {
        CardHeader(
            icon = { Icon(Icons.Outlined.Lightbulb, null, tint = scheme.onTertiaryContainer, modifier = Modifier.size(20.dp)) },
            title = "Insights",
            color = scheme.onTertiaryContainer
        )
        Spacer(Modifier.height(10.dp))
        Text(card.body, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun MythCard(
    card: CardUi.Myth,
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    CardContainer(modifier) {
        CardHeader(
            icon = { Icon(Icons.AutoMirrored.Outlined.HelpOutline, null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(20.dp)) },
            title = "Myth buster",
            color = scheme.onSecondaryContainer
        )
        Spacer(Modifier.height(8.dp))
        Text(card.question, style = MaterialTheme.typography.bodyMedium)


        AnimatedContent(
            targetState = card.isRevealed,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds(),
            contentAlignment = Alignment.Center,
            transitionSpec = {
                (slideInHorizontally(tween(350)) { it } + fadeIn(tween(350))) togetherWith
                    (slideOutHorizontally(tween(350)) { -it } + fadeOut(tween(200)))
            },
            label = "mythReveal"
        ) { revealed ->
            if (revealed) {
                AnswerPanel(card.correctAnswer, card.explanation)
            } else {
                AnswerButtons(onAnswer)
            }
        }
    }
}

@Composable
private fun AnswerButtons(onAnswer: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        VerdictIcon(correct = false, onClick = { onAnswer(false) }, description = "No")
        VerdictIcon(correct = true, onClick = { onAnswer(true) }, description = "Yes")
    }
}

@Composable
private fun AnswerPanel(correctAnswer: Boolean, explanation: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VerdictIcon(correct = correctAnswer, onClick = null, description = null)
        Spacer(Modifier.width(12.dp))
        Text(
            text = explanation,
            style = MaterialTheme.typography.bodySmall,
            color = if (correctAnswer) scheme.onSecondaryContainer else scheme.onErrorContainer
        )
    }
}

@Composable
private fun VerdictIcon(
    correct: Boolean,
    onClick: (() -> Unit)?,
    description: String?
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (correct) scheme.secondaryContainer else scheme.errorContainer)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (correct) Icons.Default.Check else Icons.Default.Close,
            contentDescription = description,
            tint = if (correct) scheme.onSecondaryContainer else scheme.onErrorContainer,
            modifier = Modifier.size(IconSize.small)
        )
    }
}




private val sampleCards = listOf(
    CardUi.Insight(
        id = "insight_cramps",
        body = "You've tended to feel cramps around day 12–13. " +
                "Logging today sharpens next month's prediction."
    ),
    CardUi.Myth(
        id = "myth_sour_food",
        question = "Does eating sour food increase period bleeding?",
        correctAnswer = false,
        explanation = "No, sour foods do not increase menstrual bleeding; it's a myth."
    )
)

// Static: myth card not answered yet
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RecommendationSectionPreview() {
    PreviewHost {
        RecommendationSectionContent(
            state = RecommendationState(isLoading = false, cards = sampleCards),
            onIntent = {}
        )
    }
}

// Static: myth card already revealed (answer = No)
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RecommendationSectionRevealedPreview() {
    PreviewHost {
        RecommendationSectionContent(
            state = RecommendationState(
                isLoading = false,
                cards = sampleCards.map { if (it is CardUi.Myth) it.copy(guess = false) else it }
            ),
            onIntent = {}
        )
    }
}

// Interactive: use the "Interactive Mode" button in the preview pane to test taps + animation.
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RecommendationSectionInteractivePreview() {
    var state by remember { mutableStateOf(RecommendationState(isLoading = false, cards = sampleCards)) }

    PreviewHost {
        RecommendationSectionContent(
            state = state,
            onIntent = { intent ->
                if (intent is RecommendationIntent.AnswerMyth) {
                    state = state.copy(
                        cards = state.cards.map {
                            if (it is CardUi.Myth && it.id == intent.id) it.copy(guess = intent.guess) else it
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun PreviewHost(content: @Composable () -> Unit) {
    MaterialTheme {   // swap for your app theme
        Surface(Modifier.fillMaxWidth().padding(vertical = 16.dp)) { content() }
    }
}