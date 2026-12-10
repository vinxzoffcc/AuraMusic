/**
 * Auramusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.auramusic.app.constants.LiquidGlassBlurRadiusKey
import com.auramusic.app.constants.LiquidGlassCornerRadiusKey
import com.auramusic.app.constants.LiquidGlassEffectKey
import com.auramusic.app.constants.LiquidGlassOpacityKey
import com.auramusic.app.utils.rememberPreference

/**
 * iOS 27 "Liquid Glass" surface.
 *
 * Ported from the Vibra web design tokens (`.ios27-liquid-glass` /
 * `.ios27-liquid-lens`): a thin translucent pane, a hairline white border and a soft
 * inset highlight on the top edge, so the surface reads like polished glass over
 * whatever sits behind it. True backdrop blur isn't available to a Compose overlay, so
 * the look is reconstructed from translucency + border + highlight.
 *
 * @param enabled Whether the liquid glass effect is enabled
 * @param cornerRadius The corner radius for the glass effect
 * @param alpha The pane opacity (0.0 to 1.0)
 * @param blurRadius Kept for API compatibility; the iOS 27 look uses no heavy blur
 */
@Composable
fun Modifier.liquidGlass(
    enabled: Boolean,
    cornerRadius: Dp = 22.dp,
    alpha: Float = 0.24f,
    blurRadius: Dp = 20.dp
): Modifier {
    if (!enabled) return this

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val shape = RoundedCornerShape(cornerRadius)

    // Pane colour: the web uses rgba(16,18,22,0.24) on dark and a light wash on light.
    val pane = if (isDark) {
        Color(0xFF101216).copy(alpha = alpha.coerceIn(0f, 1f))
    } else {
        Color.White.copy(alpha = (alpha + 0.30f).coerceIn(0f, 1f))
    }
    val border = Color.White.copy(alpha = if (isDark) 0.30f else 0.60f)
    val highlight = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.45f)

    return this
        .clip(shape)
        .background(pane)
        .border(width = 1.dp, color = border, shape = shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(highlight, Color.Transparent),
            ),
            shape = shape,
        )
}

/**
 * Liquid Glass container - provides the frosted glass background and hosts content.
 */
@Composable
fun LiquidGlassContainer(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit
) {
    if (enabled) {
        Box(modifier = modifier.liquidGlass(enabled = true, cornerRadius = cornerRadius)) {
            content()
        }
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}

/**
 * Simple frosted glass background for cards and containers.
 */
@Composable
fun FrostedGlassCard(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit
) {
    if (enabled) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(Color.White.copy(alpha = 0.06f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(cornerRadius),
                ),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}

/**
 * Convenience modifier that reads liquid glass preferences and applies the effect.
 * Use this for quick integration in any composable.
 */
@Composable
fun Modifier.liquidGlassFromPrefs(): Modifier {
    val enabled by rememberPreference(LiquidGlassEffectKey, defaultValue = true)
    val cornerRadius by rememberPreference(LiquidGlassCornerRadiusKey, defaultValue = 22f)
    val opacity by rememberPreference(LiquidGlassOpacityKey, defaultValue = 0.24f)
    val blurRadius by rememberPreference(LiquidGlassBlurRadiusKey, defaultValue = 2f)
    return this.liquidGlass(
        enabled = enabled,
        cornerRadius = cornerRadius.dp,
        alpha = opacity,
        blurRadius = blurRadius.dp,
    )
}

/**
 * Convenience container that reads liquid glass preferences and applies the effect.
 */
@Composable
fun LiquidGlassContainerFromPrefs(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val enabled by rememberPreference(LiquidGlassEffectKey, defaultValue = true)
    LiquidGlassContainer(
        enabled = enabled,
        modifier = modifier,
        cornerRadius = cornerRadius,
        content = content,
    )
}
