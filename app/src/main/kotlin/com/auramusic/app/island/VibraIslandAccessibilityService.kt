/**
 * Auramusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.island

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import coil3.compose.AsyncImage
import com.auramusic.app.R
import com.auramusic.app.constants.VibraIslandCornerRadiusKey
import com.auramusic.app.constants.VibraIslandEnabledKey
import com.auramusic.app.constants.VibraIslandHeightKey
import com.auramusic.app.constants.VibraIslandOpacityKey
import com.auramusic.app.constants.VibraIslandShowArtistKey
import com.auramusic.app.constants.VibraIslandShowButtonsKey
import com.auramusic.app.constants.VibraIslandShowProgressKey
import com.auramusic.app.constants.VibraIslandWidthKey
import com.auramusic.app.playback.MusicService
import com.auramusic.app.utils.rememberPreference
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Snapshot of what the system-wide island should show.
 */
data class IslandMediaState(
    val title: String? = null,
    val artist: String? = null,
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val position: Long = 0L,
    val duration: Long = 0L,
) {
    val hasMedia: Boolean get() = !title.isNullOrBlank()
}

/**
 * Minimal lifecycle/owner bundle so a [ComposeView] can be hosted outside an Activity
 * (here: from an AccessibilityService drawing an overlay window).
 */
private class IslandLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry

    private val store = ViewModelStore()
    override val viewModelStore: ViewModelStore get() = store

    private val savedStateController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    fun onStart() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    }

    fun onResume() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}

/**
 * Draws the Vibramusic "Dynamic Island" as a system overlay, so it stays visible on top
 * of other apps and the launcher. Playback data comes from the app's MediaSession via a
 * [MediaController]; the overlay itself is an accessibility overlay window.
 */
class VibraIslandAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val state = MutableStateFlow(IslandMediaState())

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var overlayView: ComposeView? = null
    private var lifecycleOwner: IslandLifecycleOwner? = null
    private var progressJob: Job? = null

    private val windowManager: WindowManager
        get() = getSystemService(Context.WINDOW_SERVICE) as WindowManager

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (controller == null) buildController()
        if (overlayView == null) showOverlay()
        if (progressJob == null) startProgressLoop()

        scope.launch {
            // The island rides along with playback: it only appears while a track is
            // actually playing, and disappears the moment playback is paused or stopped.
            state.collect { updateOverlayVisibility(it.isPlaying) }
        }
    }

    private fun buildController() {
        val token = SessionToken(this, ComponentName(this, MusicService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val connected = runCatching { future.get() }.getOrNull() ?: return@addListener
            controller = connected
            connected.addListener(playerListener)
            refresh()
        }, MoreExecutors.directExecutor())
    }

    private val playerListener = object : Player.Listener {
        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            refresh()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            refresh()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            refresh()
        }
    }

    private fun refresh() {
        val current = controller ?: return
        val metadata = current.mediaMetadata
        state.value = IslandMediaState(
            title = metadata.title?.toString(),
            artist = (metadata.artist ?: metadata.albumTitle)?.toString(),
            artworkUrl = metadata.artworkUri?.toString(),
            isPlaying = current.isPlaying,
            position = current.currentPosition.coerceAtLeast(0L),
            duration = current.duration.coerceAtLeast(0L),
        )
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val current = controller
                if (current != null && current.isPlaying) {
                    state.value = state.value.copy(
                        position = current.currentPosition.coerceAtLeast(0L),
                        duration = current.duration.coerceAtLeast(0L),
                    )
                }
                delay(500)
            }
        }
    }

    private fun showOverlay() {
        val owner = IslandLifecycleOwner().also {
            it.onCreate()
            it.onStart()
            it.onResume()
        }
        lifecycleOwner = owner

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                val current by state.collectAsState()
                MaterialTheme(colorScheme = darkColorScheme()) {
                    IslandOverlayContent(
                        state = current,
                        onTogglePlay = ::togglePlay,
                        onNext = ::skipNext,
                        onPrevious = ::skipPrevious,
                    )
                }
            }
        }
        overlayView = composeView

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            // Hug the very top edge of the screen so the pill wraps the camera / status-bar
            // strip exactly like an iPhone Dynamic Island, instead of floating below it.
            y = 0
        }

        runCatching { windowManager.addView(composeView, params) }
            .onFailure { overlayView = null }
        composeView.visibility = View.GONE
    }

    private fun updateOverlayVisibility(visible: Boolean) {
        overlayView?.visibility = if (visible) View.VISIBLE else View.GONE
    }

    private fun togglePlay() {
        val current = controller ?: return
        if (current.isPlaying) current.pause() else current.play()
    }

    private fun skipNext() {
        controller?.seekToNextMediaItem()
    }

    private fun skipPrevious() {
        controller?.seekToPreviousMediaItem()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        teardown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardown()
        scope.cancel()
        super.onDestroy()
    }

    private fun teardown() {
        progressJob?.cancel()
        progressJob = null
        controller?.removeListener(playerListener)
        controller = null
        controllerFuture?.let { future -> runCatching { MediaController.releaseFuture(future) } }
        controllerFuture = null
        overlayView?.let { view -> runCatching { windowManager.removeView(view) } }
        overlayView = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }
}

@Composable
private fun IslandOverlayContent(
    state: IslandMediaState,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    val enabled by rememberPreference(VibraIslandEnabledKey, defaultValue = true)
    if (!enabled || !state.isPlaying) return

    val cornerRadius by rememberPreference(VibraIslandCornerRadiusKey, defaultValue = 26f)
    val opacity by rememberPreference(VibraIslandOpacityKey, defaultValue = 100f)
    val compactWidth by rememberPreference(VibraIslandWidthKey, defaultValue = 190f)
    val pillHeight by rememberPreference(VibraIslandHeightKey, defaultValue = 44f)
    val showArtist by rememberPreference(VibraIslandShowArtistKey, defaultValue = true)
    val showProgress by rememberPreference(VibraIslandShowProgressKey, defaultValue = true)
    val showButtons by rememberPreference(VibraIslandShowButtonsKey, defaultValue = true)

    var expanded by remember { mutableStateOf(false) }
    val targetProgress = if (state.duration > 0) {
        (state.position.toFloat() / state.duration).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 400),
        label = "islandProgress",
    )

    val pane = Color.Black.copy(alpha = (opacity / 100f).coerceIn(0.05f, 1f))
    val shape = RoundedCornerShape(if (expanded) (cornerRadius + 6f).dp else cornerRadius.dp)

    Box(modifier = Modifier, contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .width(if (expanded) 340.dp else compactWidth.dp)
                .heightIn(min = pillHeight.dp)
                .clip(shape)
                .background(pane)
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.10f), shape = shape)
                .animateContentSize()
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height((pillHeight - 16f).coerceAtLeast(24f).dp),
            ) {
                IslandArtwork(url = state.artworkUrl, size = if (expanded) 34.dp else 28.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title.orEmpty(),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee(),
                    )
                    if (showArtist && !state.artist.isNullOrBlank()) {
                        Text(
                            text = state.artist.orEmpty(),
                            color = Color.White.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                IslandEqualizer()
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IslandArtwork(url = state.artworkUrl, size = 56.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.title.orEmpty(),
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (showArtist && !state.artist.isNullOrBlank()) {
                            Text(
                                text = state.artist,
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (showProgress) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .background(Color.White),
                        )
                    }
                }
                if (showButtons) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                    IconButton(onClick = onPrevious, modifier = Modifier.size(40.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.skip_previous),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    IconButton(onClick = onTogglePlay, modifier = Modifier.size(48.dp)) {
                        Icon(
                            painter = painterResource(
                                if (state.isPlaying) R.drawable.pause else R.drawable.play
                            ),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                        IconButton(onClick = onNext, modifier = Modifier.size(40.dp)) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslandEqualizer() {
    val heights = listOf(9.dp, 15.dp, 7.dp, 12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White),
            )
        }
    }
}

@Composable
private fun IslandArtwork(url: String?, size: Dp) {
    val shape = RoundedCornerShape(percent = 30)
    if (!url.isNullOrBlank()) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(shape),
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_vibra_logo),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.6f),
            )
        }
    }
}
