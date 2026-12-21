package com.fleaudie.focusai.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Light = lightColorScheme(
    primary = Color(0xFF4648C7), onPrimary = Color.White, surfaceTint = Color(0xFF4648C7),
    primaryContainer = Color(0xFFE7E8FF), onPrimaryContainer = Color(0xFF29297E),
    secondary = Color(0xFF7046B2), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E9FF), onSecondaryContainer = Color(0xFF4D2789),
    tertiary = Color(0xFF117257), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD9F3E7), onTertiaryContainer = Color(0xFF07513B),
    background = Color(0xFFF7F8FC), onBackground = Color(0xFF171B2B),
    surface = Color.White, onSurface = Color(0xFF171B2B),
    surfaceVariant = Color(0xFFEDF0F6), onSurfaceVariant = Color(0xFF50596E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F6FA),
    surfaceContainer = Color(0xFFEEF0F6),
    surfaceContainerHigh = Color(0xFFE8EBF4),
    surfaceContainerHighest = Color(0xFFE1E5F0),
    outline = Color(0xFF747D92), outlineVariant = Color(0xFFDDE2EC),
    error = Color(0xFFB42332), onError = Color.White,
    errorContainer = Color(0xFFFFE4E7), onErrorContainer = Color(0xFF8D1625),
    inverseSurface = Color(0xFF292C3C), inverseOnSurface = Color(0xFFF2F3FC),
    inversePrimary = Color(0xFFBFC0FF),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFB9BBFF), onPrimary = Color(0xFF242575), surfaceTint = Color(0xFFB9BBFF),
    primaryContainer = Color(0xFF2F316D), onPrimaryContainer = Color(0xFFE7E8FF),
    secondary = Color(0xFFD3B9FF), onSecondary = Color(0xFF432177),
    secondaryContainer = Color(0xFF392859), onSecondaryContainer = Color(0xFFF0E4FF),
    tertiary = Color(0xFF73DDB3), onTertiary = Color(0xFF073C29),
    tertiaryContainer = Color(0xFF194A3A), onTertiaryContainer = Color(0xFFB9F6DD),
    background = Color(0xFF0E1017), onBackground = Color(0xFFF0F1F8),
    surface = Color(0xFF191D29), onSurface = Color(0xFFF0F1F8),
    surfaceVariant = Color(0xFF242939), onSurfaceVariant = Color(0xFFBAC3D5),
    surfaceContainerLowest = Color(0xFF10121B),
    surfaceContainerLow = Color(0xFF161925),
    surfaceContainer = Color(0xFF1C202E),
    surfaceContainerHigh = Color(0xFF252A39),
    surfaceContainerHighest = Color(0xFF303547),
    outline = Color(0xFF9BA5BB), outlineVariant = Color(0xFF343A4C),
    error = Color(0xFFFFB3BA), onError = Color(0xFF640B1B),
    errorContainer = Color(0xFF561B28), onErrorContainer = Color(0xFFFFDADB),
    inverseSurface = Color(0xFFE9EAF5), inverseOnSurface = Color(0xFF292C3C),
    inversePrimary = Color(0xFF4648C7),
)
private val FocusShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FocusAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (darkTheme) Dark else Light, typography = Typography, shapes = FocusShapes, content = content)
}
