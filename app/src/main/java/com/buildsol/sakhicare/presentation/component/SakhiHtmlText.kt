package com.buildsol.sakhicare.presentation.component


import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.URLSpan
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import androidx.core.widget.TextViewCompat
import kotlin.math.roundToInt

@Composable
fun SakhiHtmlText(
    html: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onBackground,
    enableLinks: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    onLinkClick: ((String) -> Unit)? = null,
) {
    val resolver = LocalFontFamilyResolver.current
    val density = LocalDensity.current
    val linkColor = MaterialTheme.colorScheme.primary

    val typeface = remember(style.fontFamily, style.fontWeight, style.fontStyle) {
        resolver.resolve(
            fontFamily = style.fontFamily ?: FontFamily.Default,
            fontWeight = style.fontWeight ?: FontWeight.Normal,
            fontStyle = style.fontStyle ?: FontStyle.Normal,
            fontSynthesis = style.fontSynthesis ?: FontSynthesis.All,
        )
    }.value as Typeface

    // Parsed once per html / handler change, not on every recomposition.
    val spanned = remember(html, onLinkClick) {
        val cleanHtml = html
            .replace(Regex("<p>\\s*"), "")
            .replace(Regex("\\s*</p>"), "\n")
            .trim()
        val parsed = HtmlCompat.fromHtml(cleanHtml, HtmlCompat.FROM_HTML_MODE_LEGACY)
        if (onLinkClick != null) parsed.withLinkHandler(onLinkClick) else parsed
    }

    // Links are tappable only when we have a handler, so nothing can leak to the system browser.
    val linksActive = enableLinks && onLinkClick != null

    AndroidView(
        modifier = modifier,
        factory = { context -> TextView(context) },
        update = { textView ->
            textView.movementMethod = if (linksActive) PassThroughLinkMovementMethod else null
            // Must come after movementMethod, because setMovementMethod changes these flags.
            textView.isClickable = false
            textView.isFocusable = false
            textView.isLongClickable = false

            textView.text = spanned
            textView.typeface = typeface
            textView.setTextColor(color.toArgb())
            textView.setLinkTextColor(linkColor.toArgb())
            textView.maxLines = maxLines
            textView.ellipsize =
                if (overflow == TextOverflow.Ellipsis) TextUtils.TruncateAt.END else null
            textView.gravity = when (textAlign) {
                TextAlign.Center -> Gravity.CENTER_HORIZONTAL
                TextAlign.End -> Gravity.END
                else -> Gravity.START
            }
            if (style.fontSize.isSp) textView.textSize = style.fontSize.value
            if (style.letterSpacing.isSp && style.fontSize.isSp) {
                textView.letterSpacing = style.letterSpacing.value / style.fontSize.value
            }
            if (style.lineHeight.isSp) {
                val lineHeightPx = with(density) { style.lineHeight.toPx() }
                TextViewCompat.setLineHeight(textView, lineHeightPx.roundToInt())
            }
        }
    )
}

private fun Spanned.withLinkHandler(handler: (String) -> Unit): CharSequence {
    val out = SpannableStringBuilder(this)
    out.getSpans(0, out.length, URLSpan::class.java).forEach { span ->
        val url = span.url ?: return@forEach
        val start = out.getSpanStart(span)
        val end = out.getSpanEnd(span)
        val flags = out.getSpanFlags(span)
        out.removeSpan(span)
        out.setSpan(
            object : ClickableSpan() {
                override fun onClick(widget: View) = handler(url)
            },
            start, end, flags
        )
    }
    return out
}


@Composable
fun SakhiHtmlHeading(
    html: String,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Unit)? = null,
) {
    SakhiHtmlText(
        html = html,
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight(600)
        ),
        onLinkClick = onLinkClick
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

private object PassThroughLinkMovementMethod : LinkMovementMethod() {
    override fun onTouchEvent(
        widget: TextView,
        buffer: Spannable,
        event: MotionEvent,
    ): Boolean {
        if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x.toInt() - widget.totalPaddingLeft + widget.scrollX
            val y = event.y.toInt() - widget.totalPaddingTop + widget.scrollY
            val layout = widget.layout ?: return false
            val line = layout.getLineForVertical(y)
            val off = layout.getOffsetForHorizontal(line, x.toFloat())
            val links = buffer.getSpans(off, off, ClickableSpan::class.java)
            if (links.isEmpty()) return false
        }
        return super.onTouchEvent(widget, buffer, event)
    }
}