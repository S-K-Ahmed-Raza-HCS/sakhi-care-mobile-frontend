package com.buildsol.sakhicare.presentation.component


import android.content.Intent
import android.webkit.URLUtil
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun HtmlWebView(
    modifier: Modifier = Modifier,
    content: String
) {
    var canGoBack by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Steps back through in-app page history before leaving the screen.
//    BackHandler(enabled = canGoBack) {
//        webViewRef?.goBack()
//    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val scheme = request.url.scheme
                        if (scheme == "http" || scheme == "https") {
                            return false // stay inside the WebView
                        }
                        // mailto:, tel: etc. still go to the right system app
                        runCatching {
                            view.context.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                        }
                        return true
                    }

                    override fun doUpdateVisitedHistory(
                        view: WebView,
                        url: String?,
                        isReload: Boolean
                    ) {
                        canGoBack = view.canGoBack()
                    }
                }
                webViewRef = this
            }
        },
        update = { webView ->
            // Load only when the content actually changes, not on every recomposition.
            if (webView.tag != content) {
                webView.tag = content
                val trimmed = content.trim()
                if (URLUtil.isNetworkUrl(trimmed)) {
                    webView.loadUrl(trimmed)
                } else {
                    webView.loadDataWithBaseURL(null, content, "text/html", "UTF-8", null)
                }
            }
        },
        onRelease = { webView ->
            webViewRef = null
            webView.destroy()
        }
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun HtmlWebViewPreview() {
    HtmlWebView(
        content = """
            <html>
                <body>
                    <h1>Terms & Conditions</h1>
                    <p>Welcome to our application.</p>
                    <h2>1. Acceptance of Terms</h2>
                    <p>By using this application, you agree to these terms and conditions.</p>
                    <h2>2. Privacy</h2>
                    <p>We respect your privacy and handle your information responsibly.</p>
                    <h2>3. Contact</h2>
                    <p>If you have any questions, please contact us.</p>
                </body>
            </html>
        """.trimIndent()
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun HtmlWebViewPreviewURL() {
    HtmlWebView(content = "https://rishu2345.github.io/paper_wheel_privacy_policy/")
}