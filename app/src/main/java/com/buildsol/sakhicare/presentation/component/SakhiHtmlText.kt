package com.buildsol.sakhicare.presentation.component

import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

@Composable
fun SakhiHtmlText(
    html: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onBackground,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                movementMethod = LinkMovementMethod.getInstance()
            }
        },
        update = { textView ->

            val cleanHtml = html
                .replace(Regex("<p>\\s*"), "")
                .replace(Regex("\\s*</p>"), "\n")
                .trim()


            textView.text = HtmlCompat.fromHtml(
                cleanHtml,
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )

            textView.setTextColor(color.toArgb())

            textView.maxLines = maxLines

            textView.ellipsize = when (overflow) {
                TextOverflow.Ellipsis ->
                    android.text.TextUtils.TruncateAt.END

                else -> null
            }

            textView.gravity = when (textAlign) {
                TextAlign.Center ->
                    android.view.Gravity.CENTER_HORIZONTAL

                TextAlign.End ->
                    android.view.Gravity.END

                TextAlign.Start ->
                    android.view.Gravity.START

                else ->
                    android.view.Gravity.START
            }

            if (style.fontSize.isSp) {
                textView.textSize = style.fontSize.value
            }
        }
    )
}

@Composable
fun SakhiHtmlHeading(
    html: String,
    modifier: Modifier = Modifier,
) {
    SakhiHtmlText(
        html = html,
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight(600)
        ),
    )
}

@Composable
fun SakhiHtmlSubheading(
    html: String,
    modifier: Modifier = Modifier,
) {
    SakhiHtmlText(
        html = html,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
fun SakhiHtmlBody(
    html: String,
    modifier: Modifier = Modifier,
) {
    SakhiHtmlText(
        html = html,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}