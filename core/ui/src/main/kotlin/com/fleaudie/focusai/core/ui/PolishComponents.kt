package com.fleaudie.focusai.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 42.dp,
) {
    Surface(
        modifier = modifier.size(size),
        shape = MaterialTheme.shapes.medium,
        color = color.copy(alpha = 0.11f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun PanelHeading(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconTile(icon, color = color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ProgressRing(
    value: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    track: Color = MaterialTheme.colorScheme.surfaceVariant,
    thickness: Dp = 7.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val safe = value.coerceIn(0f, 1f)
    val animated by animateFloatAsState(safe, label = "ring progress")
    Box(
        modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo(safe, 0f..1f) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val width = thickness.toPx()
            val diameter = (size.minDimension - width).coerceAtLeast(0f)
            val top = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val bounds = Size(diameter, diameter)
            val stroke = Stroke(width = width, cap = StrokeCap.Round)
            drawArc(track, -90f, 360f, false, topLeft = top, size = bounds, style = stroke)
            if (animated > 0f) drawArc(color, -90f, 360f * animated, false, topLeft = top, size = bounds, style = stroke)
        }
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WrapRow(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) { content() }
}

@Composable
fun PercentageRing(
    value: Float,
    size: Dp,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val safe = value.coerceIn(0f, 1f)
    val percent = "${(safe * 100).toInt()}%"
    if (LocalDensity.current.fontScale > 1.35f) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ProgressRing(safe, Modifier.size(size), color = color) {}
            Text(percent, style = MaterialTheme.typography.labelMedium, color = color, textAlign = TextAlign.Center)
        }
    } else {
        ProgressRing(safe, Modifier.size(size), color = color) {
            Text(percent, style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}
