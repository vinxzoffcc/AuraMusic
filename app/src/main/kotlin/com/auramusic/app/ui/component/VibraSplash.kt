/**
 * AuraMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.auramusic.app.R
import kotlinx.coroutines.delay

/**
 * Animated intro shown on top of the app when it first launches.
 * Fades + scales the logo and app name in, holds briefly, then fades the
 * whole overlay out and reports completion via [onFinished].
 */
@Composable
fun VibraSplash(onFinished: () -> Unit) {
    val appear = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        appear.animateTo(1f, animationSpec = tween(durationMillis = 500))
        delay(500)
        overlayAlpha.animateTo(0f, animationSpec = tween(durationMillis = 400))
        onFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_vibra_logo),
                contentDescription = "Vibramusic",
                modifier = Modifier
                    .size(120.dp)
                    .alpha(appear.value)
                    .scale(0.7f + 0.3f * appear.value),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Vibramusic",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .alpha(appear.value)
                    .scale(0.7f + 0.3f * appear.value),
            )
        }
    }
}
