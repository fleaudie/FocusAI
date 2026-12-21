package com.fleaudie.focusai.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Decorative mark used beside the application wordmark. */
@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Image(
        painter = painterResource(R.drawable.focusai_mark),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}
