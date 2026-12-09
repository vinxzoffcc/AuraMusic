/**
 * AuraMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * "Liquid glass" surface: a translucent gradient fill topped with a thin
 * light border. Deliberately avoids Modifier.blur so it stays safe on older
 * APIs and cheap to render.
 */
@Composable
fun Modifier.liquidGlass(shape: Shape = RoundedCornerShape(28.dp)): Modifier {
    val surface = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val borderTop = Color.White.copy(alpha = 0.25f)
    val borderBottom = Color.White.copy(alpha = 0.06f)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(listOf(surface, surfaceVariant)),
            shape = shape,
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(borderTop, borderBottom)),
            shape = shape,
        )
}
