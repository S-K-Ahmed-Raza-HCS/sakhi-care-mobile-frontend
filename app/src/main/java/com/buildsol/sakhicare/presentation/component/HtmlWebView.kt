package com.buildsol.sakhicare.presentation.component

import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun HtmlWebView(
    modifier: Modifier = Modifier,
    html:String
){
    AndroidView(
        modifier = modifier,
        factory = {context ->
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(
                null,
                html,
                "text/html",
                "UTF-8",
                null
            )
        }
    )
}
@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun HtmlWebViewPreview() {
    HtmlWebView(
        html = """
            <html>
                <body>
                    <h1>Terms & Conditions</h1>
                    <p>Welcome to our application.</p>

                    <h2>1. Acceptance of Terms</h2>
                    <p>
                        By using this application, you agree to
                        these terms and conditions.
                    </p>

                    <h2>2. Privacy</h2>
                    <p>
                        We respect your privacy and handle your
                        information responsibly.
                    </p>

                    <h2>3. Contact</h2>
                    <p>
                        If you have any questions, please contact us.
                    </p>
                </body>
            </html>
        """.trimIndent()
    )
}