package com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buildsol.sakhicare.domain.model.HelpSupportCategory

@Composable
fun MessageInput(
    message: String,
    onMessageChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFFF9FAFC))
                .border(
                    width = 1.dp,
                    color = Color(0xFFD5DFEA),
                    shape = RoundedCornerShape(9.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = message,
                onValueChange = {
                    if (it.length <= 500) {
                        onMessageChanged(it)
                    }
                },
                modifier = Modifier.fillMaxSize(),
                textStyle = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF354258),
                    lineHeight = 17.sp
                ),
                cursorBrush = SolidColor(Color(0xFFD84F7B)),
                maxLines = Int.MAX_VALUE,
                decorationBox = { innerTextField ->
                    Box {
                        if (message.isEmpty()) {
                            Text(
                                text = "I would like to share an idea to improve our workflow or have a quick chat with someone about next steps.",
                                fontSize = 12.sp,
                                color = Color(0xFF53647C),
                                lineHeight = 17.sp
                            )
                        }

                        innerTextField()
                    }
                }
            )
        }

        Text(
            text = "${message.length}/500",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp, end = 4.dp),
            textAlign = TextAlign.End,
            fontSize = 9.sp,
            color = Color(0xFF8290A5)
        )
    }
}