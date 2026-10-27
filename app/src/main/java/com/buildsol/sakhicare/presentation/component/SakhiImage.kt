package com.buildsol.sakhicare.presentation.component

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun SakhiImage(
    model: Any?,                          // url, Uri, File, @DrawableRes Int, etc.
    contentDescription: String?,          // pass null for decorative images
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    contentScale: ContentScale = ContentScale.Crop,
    onLoading: ((AsyncImagePainter.State.Loading) -> Unit)? = null,
    onSuccess: ((AsyncImagePainter.State.Success) -> Unit)? = null,
    onError: ((AsyncImagePainter.State.Error) -> Unit)? = null,
    placeholder: Painter? = null,
    error: Painter? = placeholder,
    colorFilter: ColorFilter? = null,
    crossfade: Boolean = true,
) {
    val context = LocalPlatformContext.current
    val request = remember(model, crossfade) {
        ImageRequest.Builder(context)
            .data(model)
            .crossfade(crossfade)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        onLoading = onLoading,
        onSuccess = onSuccess,
        onError = onError,
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),   // shows while loading
        contentScale = contentScale,
        placeholder = placeholder,
        error = error,
        fallback = error,                 // used when model is null
        colorFilter = colorFilter,
    )
}