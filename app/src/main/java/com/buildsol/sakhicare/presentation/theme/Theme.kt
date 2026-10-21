package com.buildsol.sakhicare.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = BlossomPink,
    onPrimary = PlumInk,
    primaryContainer = PinkContainer,
    onPrimaryContainer = OnPinkContainer,

    secondary = Lilac,
    onSecondary = LilacInk,
    secondaryContainer = LilacContainer,
    onSecondaryContainer = OnLilacContainer,

    tertiary = Peach,
    onTertiary = PeachInk,
    tertiaryContainer = PeachContainer,
    onTertiaryContainer = OnPeachContainer,

    background = LightBackground,
    onBackground = TextPrimary,
    surface = LightBackground,
    onSurface = TextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = LightContainerLowest,
    surfaceContainerLow = LightContainerLow,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightContainerHigh,
    surfaceContainerHighest = LightContainerHighest,

    outline = Outline,
    outlineVariant = OutlineVariant,

    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val DarkColors = darkColorScheme(
    primary = BlossomPink,
    onPrimary = PlumInk,
    primaryContainer = DarkPinkContainer,
    onPrimaryContainer = DarkOnPinkContainer,

    secondary = DarkLilac,
    onSecondary = DarkLilacInk,
    secondaryContainer = DarkLilacContainer,
    onSecondaryContainer = DarkOnLilacContainer,

    tertiary = DarkPeach,
    onTertiary = PeachInk,
    tertiaryContainer = DarkPeachContainer,
    onTertiaryContainer = DarkOnPeachContainer,

    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkBackground,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkContainerLowest,
    surfaceContainerLow = DarkContainerLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHigh,
    surfaceContainerHighest = DarkContainerHighest,

    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,

    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)
enum class WindowSize {
    ExtraSmall,
    Small,
    Medium,
    Large,
    ExtraLarge
}

@Composable
fun rememberWindowSize(): WindowSize {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current

    val widthDp = with(density) {
        windowInfo.containerSize.width.toDp()
    }

    return when {
        widthDp < 360.dp -> WindowSize.ExtraSmall
        widthDp < 600.dp -> WindowSize.Small
        widthDp < 840.dp -> WindowSize.Medium
        widthDp < 1200.dp -> WindowSize.Large
        else -> WindowSize.ExtraLarge
    }
}


@Immutable
data class TextSizes(
    val caption: TextUnit,
    val body: TextUnit,
    val bodyLarge: TextUnit,
    val title: TextUnit,
    val headline: TextUnit
)



@Composable
fun rememberTextSizesFor(windowSize: WindowSize): TextSizes {

    return remember(windowSize) {
        when (windowSize) {

            WindowSize.ExtraSmall -> TextSizes(
                caption = 11.sp,
                body = 13.sp,
                bodyLarge = 15.sp,
                title = 18.sp,
                headline = 24.sp
            )

            WindowSize.Small -> TextSizes(
                caption = 12.sp,
                body = 14.sp,
                bodyLarge = 16.sp,
                title = 20.sp,
                headline = 28.sp
            )

            WindowSize.Medium -> TextSizes(
                caption = 13.sp,
                body = 15.sp,
                bodyLarge = 17.sp,
                title = 22.sp,
                headline = 30.sp
            )

            WindowSize.Large -> TextSizes(
                caption = 14.sp,
                body = 16.sp,
                bodyLarge = 18.sp,
                title = 24.sp,
                headline = 34.sp
            )

            WindowSize.ExtraLarge -> TextSizes(
                caption = 15.sp,
                body = 17.sp,
                bodyLarge = 20.sp,
                title = 28.sp,
                headline = 40.sp
            )
        }
    }
}

@Immutable
data class IconSizes(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp
)

private val LocalIconSizes = staticCompositionLocalOf {
    IconSizes(
        small = 16.dp,
        medium = 24.dp,
        large = 32.dp,
        extraLarge = 48.dp
    )
}
private val LocalTextSizes = staticCompositionLocalOf {
    TextSizes(
        caption = 12.sp,
        body = 14.sp,
        bodyLarge = 16.sp,
        title = 20.sp,
        headline = 28.sp
    )
}


@Composable
fun rememberIconSizesFor(windowSize: WindowSize): IconSizes {
    return remember(windowSize) {
        when (windowSize) {

            WindowSize.ExtraSmall -> IconSizes(
                small = 14.dp,
                medium = 20.dp,
                large = 28.dp,
                extraLarge = 40.dp
            )

            WindowSize.Small -> IconSizes(
                small = 16.dp,
                medium = 24.dp,
                large = 32.dp,
                extraLarge = 48.dp
            )

            WindowSize.Medium -> IconSizes(
                small = 18.dp,
                medium = 26.dp,
                large = 36.dp,
                extraLarge = 52.dp
            )

            WindowSize.Large -> IconSizes(
                small = 20.dp,
                medium = 28.dp,
                large = 40.dp,
                extraLarge = 56.dp
            )

            WindowSize.ExtraLarge -> IconSizes(
                small = 22.dp,
                medium = 32.dp,
                large = 44.dp,
                extraLarge = 64.dp
            )
        }
    }
}


val MaterialTheme.textSizes: TextSizes
    @Composable
    get() = LocalTextSizes.current

val MaterialTheme.iconSizes: IconSizes
    @Composable
    get() = LocalIconSizes.current

@Composable
fun SakhiCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val windowSize = rememberWindowSize()

    val textSizes = rememberTextSizesFor(windowSize)
    val iconSizes = rememberIconSizesFor(windowSize)

    CompositionLocalProvider(
        LocalTextSizes provides textSizes,
        LocalIconSizes provides iconSizes
    ) {

        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }

}