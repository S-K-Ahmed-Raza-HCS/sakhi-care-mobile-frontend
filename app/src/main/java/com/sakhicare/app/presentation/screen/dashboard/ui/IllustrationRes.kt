package com.sakhicare.app.presentation.screen.dashboard.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sakhicare.app.R

@DrawableRes private val IllustrationRes = R.drawable.donation
@DrawableRes private val DonationIconRes = R.drawable.ic_heart_hand
@DrawableRes private val HeartRes = R.drawable.ic_popup_heart
@DrawableRes private val CloseRes = R.drawable.ic_cross

private val Pink = Color(0xFFD6537A)
private val PinkSoft = Color(0xFFFFD6E0)
private val Green = Color(0xFF103D33)
private val Body = Color(0xFF3D4756)

@Composable
@Preview
fun StreakCompletedDialog(days: Int = 30 , onDismiss: () -> Unit = {}) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White) {
            Box {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(IllustrationRes),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1.9f),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Logging Streak Completed!",
                        color = Green, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("You’ve been consistent for", color = Body, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "🔥 $days Days!",
                        color = Pink, fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(PinkSoft, CircleShape)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    DonationCard()
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Keep logging. Keep making a difference!",
                        color = Pink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp),
                    ) {
                        HorizontalDivider(Modifier.weight(1f), color = PinkSoft)
                        Image(
                            painterResource(HeartRes), null,
                            Modifier.padding(horizontal = 8.dp).size(16.dp),
                        )
                        HorizontalDivider(Modifier.weight(1f), color = PinkSoft)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Pink, contentColor = Color.White),
                    ) {
                        Text("Great!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(painterResource(CloseRes), "Close", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun DonationCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PinkSoft, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(painterResource(DonationIconRes), null, Modifier.size(44.dp))
        Column {
            Text("Pad Donation Successful!", color = Green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                buildAnnotatedString {
                    append("Your logging streak has helped donate ")
                    withStyle(SpanStyle(color = Pink, fontWeight = FontWeight.Bold)) {
                        append("1 Pack of Pads")
                    }
                    append(" to those in need.")
                },
                color = Body, fontSize = 13.sp,
            )
        }
    }
}