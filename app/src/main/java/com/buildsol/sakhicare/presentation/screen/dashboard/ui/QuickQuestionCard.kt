package com.buildsol.sakhicare.presentation.screen.dashboard.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme

// Deeper than BlossomPink on purpose: white text on 0xFFFD8CA5 is only ~2.2:1,
// on this it is ~5.2:1. Move it into the theme if other screens need it.
private val QuickCardPink = Color(0xFFB8446A)
private val OnQuickCard = Color.White

@Composable
fun QuickQuestionCard(
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(QuickCardPink)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Start)
                .border(1.dp, OnQuickCard.copy(alpha = 0.7f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                text = "Quick Question",
                style = MaterialTheme.typography.labelMedium,
                color = OnQuickCard,
            )
        }

        Text(
            text = "Is your period happening today?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = OnQuickCard,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Your answer keeps your predictions accurate.",
            style = MaterialTheme.typography.bodySmall,
            color = OnQuickCard.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Button(
                onClick = { onAnswer(true) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = QuickCardPink,
                ),
            ) { Text("Yes", fontWeight = FontWeight.SemiBold) }

            OutlinedButton(
                onClick = { onAnswer(false) },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, OnQuickCard),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OnQuickCard),
            ) { Text("No", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun QuickQuestionCardPreview() {
    SakhiCareTheme {
        QuickQuestionCard(onAnswer = {}, modifier = Modifier.padding(16.dp))
    }
}