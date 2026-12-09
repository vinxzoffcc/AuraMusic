/**
 * AuraMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import com.auramusic.app.R
import com.auramusic.app.playback.PlayerConnection
import com.auramusic.app.ui.utils.resize
import kotlinx.coroutines.delay

/**
 * iOS-style "Dynamic Island" pinned to the top of the screen. It only appears
 * while something is playing/loaded: a compact pill when collapsed, and a wider
 * control card when tapped.
 */
@Composable
fun AppDynamicIsland(
    playerConnection: PlayerConnection,
    modifier: Modifier = Modifier,
) {
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val isPlaying by playerConnection.isPlaying.collectAsState()
    val canSkipNext by playerConnection.canSkipNext.collectAsState()
    val canSkipPrevious by playerConnection.canSkipPrevious.collectAsState()
    val playbackState by playerConnection.playbackState.collectAsState()

    var expanded by remember { mutableStateOf(false) }

    // Lightweight polling for the progress bar; the island does not get the
    // shared position/duration states the MiniPlayer is handed.
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    LaunchedEffect(playerConnection) {
        while (true) {
            position = playerConnection.player.currentPosition
            duration = playerConnection.player.duration.coerceAtLeast(0L)
            delay(500)
        }
    }
    val targetProgress = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 400),
        label = "islandProgress",
    )

    val cardWidth by animateDpAsState(
        targetValue = if (expanded) 340.dp else 200.dp,
        animationSpec = tween(durationMillis = 300),
        label = "islandWidth",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 28.dp else 18.dp,
        animationSpec = tween(durationMillis = 300),
        label = "islandCorner",
    )

    AnimatedVisibility(
        visible = mediaMetadata != null,
        enter = fadeIn(tween(durationMillis = 220)) +
            scaleIn(initialScale = 0.85f, animationSpec = tween(durationMillis = 260)),
        exit = fadeOut(tween(durationMillis = 180)) +
            scaleOut(targetScale = 0.85f, animationSpec = tween(durationMillis = 180)),
        modifier = modifier,
    ) {
        mediaMetadata?.let { metadata ->
            val artSize = if (expanded) 56.dp else 22.dp
            Column(
                modifier = Modifier
                    .width(cardWidth)
                    .animateContentSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(Color.Black.copy(alpha = 0.88f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(cornerRadius))
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val thumbnailUrl = remember(metadata.thumbnailUrl, expanded) {
                        metadata.thumbnailUrl?.resize(
                            if (expanded) 128 else 64,
                            if (expanded) 128 else 64,
                        )
                    }
                    AsyncImage(
                        model = thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(artSize)
                            .clip(RoundedCornerShape(if (expanded) 12.dp else 6.dp)),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = metadata.title,
                            color = Color.White,
                            fontSize = if (expanded) 14.sp else 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.basicMarquee(
                                iterations = 1,
                                initialDelayMillis = 3000,
                                velocity = 30.dp,
                            ),
                        )
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = metadata.artists.joinToString { it.name },
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (!expanded) {
                        IconButton(
                            onClick = { togglePlayPause(playerConnection, playbackState) },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                                contentDescription = "Play or pause",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                enabled = canSkipPrevious,
                                onClick = { playerConnection.seekToPrevious() },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.skip_previous),
                                    contentDescription = "Previous",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            IconButton(onClick = { togglePlayPause(playerConnection, playbackState) }) {
                                Icon(
                                    painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                                    contentDescription = "Play or pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            IconButton(
                                enabled = canSkipNext,
                                onClick = { playerConnection.seekToNext() },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.skip_next),
                                    contentDescription = "Next",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun togglePlayPause(playerConnection: PlayerConnection, playbackState: Int) {
    if (playbackState == Player.STATE_ENDED) {
        playerConnection.player.seekTo(0, 0)
        playerConnection.player.playWhenReady = true
    } else {
        playerConnection.togglePlayPause()
    }
}
