package com.buildsol.sakhicare.presentation.screen.painlog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.OnboardingCard
import com.buildsol.sakhicare.presentation.component.LevelContainer
import com.buildsol.sakhicare.presentation.component.dropletPath
import com.buildsol.sakhicare.presentation.screen.painlog.PainLogUiState
import java.time.LocalDate

/**
 * Pager UI for PainLog screen – displays the four onboarding style screens
 * matching the design in the Figma assets.
 */
@Composable
fun PainLogPager(
    uiState: PainLogUiState,
    onPageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = uiState.currentPage, pageCount = { PainLogUiState.PAGE_COUNT })

    LaunchedEffect(uiState.currentPage) {
        if (pagerState.currentPage != uiState.currentPage) {
            pagerState.animateScrollToPage(uiState.currentPage)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            when (page) {

            }
        }
        // Simple dot indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(PainLogUiState.PAGE_COUNT) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == uiState.currentPage) 10.dp else 8.dp)
                        .background(
                            color = if (index == uiState.currentPage) Color(0xFFFD8CA5) else Color.LightGray,
                            shape = MaterialTheme.shapes.small
                        )
                )
            }
        }
    }
}

@Composable
private fun ImagePage(imageRes: Int) {
    // Use a full‑screen image that respects the design’s padding and background.
    // In a real implementation you would load with painterResource(imageRes).
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Placeholder – replace with actual Image composable.
        Text("Image $imageRes", modifier = Modifier.align(Alignment.Center))
    }
}

@Preview(showBackground = true)
@Composable
private fun PainLogPagerPreview() {
    PainLogPager(
        uiState = PainLogUiState(),
        onPageChanged = {}
    )
}
