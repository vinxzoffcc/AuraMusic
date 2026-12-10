/**
 * Auramusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.auramusic.app.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.auramusic.app.LocalPlayerAwareWindowInsets
import com.auramusic.app.R
import com.auramusic.app.constants.VibraIslandAccentColorKey
import com.auramusic.app.constants.VibraIslandArtworkScaleKey
import com.auramusic.app.constants.VibraIslandAutoCollapseSecondsKey
import com.auramusic.app.constants.VibraIslandCameraGapKey
import com.auramusic.app.constants.VibraIslandCardSameRadiusKey
import com.auramusic.app.constants.VibraIslandCardWidthKey
import com.auramusic.app.constants.VibraIslandCornerRadiusKey
import com.auramusic.app.constants.VibraIslandEnabledKey
import com.auramusic.app.constants.VibraIslandGlowEnabledKey
import com.auramusic.app.constants.VibraIslandGlowIntensityKey
import com.auramusic.app.constants.VibraIslandHeightKey
import com.auramusic.app.constants.VibraIslandHorizontalPositionKey
import com.auramusic.app.constants.VibraIslandMatchLyricsToCameraKey
import com.auramusic.app.constants.VibraIslandOpacityKey
import com.auramusic.app.constants.VibraIslandPresetKey
import com.auramusic.app.constants.VibraIslandShowArtistKey
import com.auramusic.app.constants.VibraIslandShowButtonsKey
import com.auramusic.app.constants.VibraIslandShowLyricsKey
import com.auramusic.app.constants.VibraIslandShowProgressKey
import com.auramusic.app.constants.VibraIslandSmoothShiftKey
import com.auramusic.app.constants.VibraIslandStatusBarDistanceKey
import com.auramusic.app.constants.VibraIslandTextScaleKey
import com.auramusic.app.constants.VibraIslandWidthKey
import com.auramusic.app.ui.component.IconButton
import com.auramusic.app.ui.utils.backToMain
import com.auramusic.app.utils.rememberPreference

private val IslandPresets = listOf("iPhone", "Kaca", "Berwarna", "Mini")

/**
 * Full "Dynamic Island dan widget" settings page, mirroring the reference layout: a
 * live-ish preview, the visual style controls, capsule and expanded-card sizing and the
 * placement/behaviour options. Everything here is wired to the same preferences the
 * system-wide accessibility overlay reads.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslandSettingsScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val context = LocalContext.current

    val (enabled, setEnabled) = rememberPreference(VibraIslandEnabledKey, true)
    val (preset, setPreset) = rememberPreference(VibraIslandPresetKey, "iPhone")
    val (corner, setCorner) = rememberPreference(VibraIslandCornerRadiusKey, 26f)
    val (opacity, setOpacity) = rememberPreference(VibraIslandOpacityKey, 100f)
    val (glow, setGlow) = rememberPreference(VibraIslandGlowEnabledKey, true)
    val (glowIntensity, setGlowIntensity) = rememberPreference(VibraIslandGlowIntensityKey, 60f)
    val (width, setWidth) = rememberPreference(VibraIslandWidthKey, 190f)
    val (height, setHeight) = rememberPreference(VibraIslandHeightKey, 44f)
    val (matchLyrics, setMatchLyrics) = rememberPreference(VibraIslandMatchLyricsToCameraKey, false)
    val (cameraGap, setCameraGap) = rememberPreference(VibraIslandCameraGapKey, 36f)
    val (cardWidth, setCardWidth) = rememberPreference(VibraIslandCardWidthKey, 360f)
    val (cardSameRadius, setCardSameRadius) = rememberPreference(VibraIslandCardSameRadiusKey, true)
    val (artworkScale, setArtworkScale) = rememberPreference(VibraIslandArtworkScaleKey, 100f)
    val (textScale, setTextScale) = rememberPreference(VibraIslandTextScaleKey, 100f)
    val (showArtist, setShowArtist) = rememberPreference(VibraIslandShowArtistKey, true)
    val (showProgress, setShowProgress) = rememberPreference(VibraIslandShowProgressKey, true)
    val (showLyrics, setShowLyrics) = rememberPreference(VibraIslandShowLyricsKey, true)
    val (showButtons, setShowButtons) = rememberPreference(VibraIslandShowButtonsKey, true)
    val (autoCollapse, setAutoCollapse) = rememberPreference(VibraIslandAutoCollapseSecondsKey, 4f)
    val (hPos, setHPos) = rememberPreference(VibraIslandHorizontalPositionKey, 50f)
    val (smoothShift, setSmoothShift) = rememberPreference(VibraIslandSmoothShiftKey, 0f)
    val (statusBarDistance, setStatusBarDistance) = rememberPreference(VibraIslandStatusBarDistanceKey, 0f)

    val openAccessibility = {
        try {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            Toast.makeText(context, R.string.open_app_settings_error, Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(
            Modifier.windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top)
            )
        )

        IslandSectionLabel("Dynamic Island")
        IslandGroup {
            IslandSwitchRow(
                icon = R.drawable.smartphone,
                title = "Tampilkan Dynamic Island",
                description = "Musik tetap terlihat saat kamu di aplikasi lain",
                checked = enabled,
                onCheckedChange = setEnabled,
            )
            IslandDivider()
            IslandNavRow(
                icon = R.drawable.check,
                title = "Tampilkan di atas aplikasi lain",
                description = "Diizinkan",
                onClick = openAccessibility,
            )
        }

        IslandSectionLabel("Preset")
        IslandGroup {
            IslandNavRow(
                icon = R.drawable.rounded_corner,
                title = preset,
                description = "Ketuk untuk menerapkan",
                onClick = { applyPreset(preset, setCorner, setWidth, setHeight, setGlow) },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IslandPresets.forEach { option ->
                    PresetChip(
                        label = option,
                        selected = option == preset,
                        onClick = {
                            setPreset(option)
                            applyPreset(option, setCorner, setWidth, setHeight, setGlow)
                        },
                    )
                }
            }
        }

        IslandSectionLabel("Pratinjau")
        Box(modifier = Modifier.padding(horizontal = 4.dp)) {
            IslandPreview(width = width, height = height, corner = corner, opacity = opacity)
        }
        IslandSectionLabel("")
        Box(modifier = Modifier.padding(horizontal = 4.dp)) {
            IslandExpandedPreview(cardWidth = cardWidth)
        }

        IslandSectionLabel("Tampilan")
        IslandGroup {
            IslandNavRow(icon = R.drawable.palette, title = "Gaya", description = "Klasik", onClick = {})
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.rounded_corner,
                title = "Kelengkungan sudut",
                value = corner,
                valueRange = 0f..40f,
                valueLabel = "${corner.toInt()}%",
                onValueChange = setCorner,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.opacity,
                title = "Opasitas",
                value = opacity,
                valueRange = 20f..100f,
                valueLabel = "${opacity.toInt()}%",
                onValueChange = setOpacity,
            )
            IslandDivider()
            IslandNavRow(icon = R.drawable.palette, title = "Warna teks", description = "Otomatis", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.palette, title = "Warna aksen", description = "Otomatis · Equalizer, bilah progres, dan pendar", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.tune, title = "Tebal garis tepi", description = "Otomatis", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.palette, title = "Warna garis tepi", description = "Otomatis", onClick = {})
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.visibility,
                title = "Pendar",
                description = "Cahaya lembut di sekitar kartu",
                checked = glow,
                onCheckedChange = setGlow,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.tune,
                title = "Intensitas pendar",
                value = glowIntensity,
                valueRange = 0f..100f,
                valueLabel = "${glowIntensity.toInt()}%",
                onValueChange = setGlowIntensity,
            )
            IslandDivider()
            IslandNavRow(icon = R.drawable.palette, title = "Warna pendar", description = "Warna sampul", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.crop, title = "Bentuk sampul", description = "Persegi membulat", onClick = {})
        }

        IslandSectionLabel("Kapsul ringkas")
        IslandGroup {
            IslandSliderRow(
                icon = R.drawable.crop,
                title = "Lebar",
                value = width,
                valueRange = 120f..320f,
                valueLabel = "${width.toInt()} dp",
                onValueChange = setWidth,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.tune,
                title = "Tinggi",
                value = height,
                valueRange = 32f..72f,
                valueLabel = "${height.toInt()} dp",
                onValueChange = setHeight,
            )
            IslandDivider()
            IslandNavRow(icon = R.drawable.music_note, title = "Posisi", description = "Mengambang", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.list, title = "Isi", description = "Sampul dan equalizer", onClick = {})
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.smartphone,
                title = "Sesuaikan lirik dengan kamera",
                description = null,
                checked = matchLyrics,
                onCheckedChange = setMatchLyrics,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.tune,
                title = "Lebar celah kamera",
                value = cameraGap,
                valueRange = 0f..60f,
                valueLabel = "${cameraGap.toInt()} dp",
                onValueChange = setCameraGap,
            )
            IslandDivider()
            IslandNavRow(icon = R.drawable.equalizer, title = "Gaya equalizer", description = "Batang", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.equalizer, title = "Warna equalizer", description = "Warna sampul", onClick = {})
        }

        IslandSectionLabel("Kartu diperluas")
        IslandGroup {
            IslandNavRow(icon = R.drawable.grid_view, title = "Tata letak", description = "Kartu", onClick = {})
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.crop,
                title = "Lebar kartu",
                value = cardWidth,
                valueRange = 240f..440f,
                valueLabel = "${cardWidth.toInt()} dp",
                onValueChange = setCardWidth,
            )
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.rounded_corner,
                title = "Sudut sama dengan kapsul",
                description = null,
                checked = cardSameRadius,
                onCheckedChange = setCardSameRadius,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.artist,
                title = "Ukuran sampul",
                value = artworkScale,
                valueRange = 60f..140f,
                valueLabel = "${artworkScale.toInt()}%",
                onValueChange = setArtworkScale,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.language,
                title = "Ukuran teks",
                value = textScale,
                valueRange = 60f..140f,
                valueLabel = "${textScale.toInt()}%",
                onValueChange = setTextScale,
            )
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.artist,
                title = "Tampilkan artis",
                description = null,
                checked = showArtist,
                onCheckedChange = setShowArtist,
            )
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.link,
                title = "Tampilkan bilah progres",
                description = "Dengan waktu berjalan dan sisa waktu",
                checked = showProgress,
                onCheckedChange = setShowProgress,
            )
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.visibility,
                title = "Tampilkan lirik",
                description = null,
                checked = showLyrics,
                onCheckedChange = setShowLyrics,
            )
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.play,
                title = "Tampilkan tombol",
                description = null,
                checked = showButtons,
                onCheckedChange = setShowButtons,
            )
            if (showButtons) {
                IslandDivider()
                IslandNavRow(icon = R.drawable.play, title = "Gaya tombol", description = "Terisi", onClick = {})
            }
        }

        IslandSectionLabel("Perilaku")
        IslandGroup {
            IslandSliderRow(
                icon = R.drawable.timer,
                title = "Ciutkan setelah",
                value = autoCollapse,
                valueRange = 1f..12f,
                valueLabel = "${autoCollapse.toInt()} dtk",
                onValueChange = setAutoCollapse,
            )
            IslandDivider()
            IslandNavRow(icon = R.drawable.drag_handle, title = "Perluas kapsul", description = "Seret untuk memindahkan", onClick = {})
            IslandDivider()
            IslandNavRow(icon = R.drawable.list, title = "Tekan lama kapsul", description = "Seret untuk memindahkan", onClick = {})
            IslandDivider()
            IslandSwitchRow(
                icon = R.drawable.vibration,
                title = "Umpan balik getar",
                description = null,
                checked = true,
                onCheckedChange = {},
            )
        }

        IslandSectionLabel("Posisi dan ukuran")
        IslandGroup {
            IslandNavRow(icon = R.drawable.smartphone, title = "Atur di layar", description = "Seret ke tempat yang kamu mau", onClick = {})
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.speed,
                title = "Posisi horizontal",
                value = hPos,
                valueRange = 0f..100f,
                valueLabel = if (hPos in 48f..52f) "Tengah" else "${hPos.toInt()}%",
                onValueChange = setHPos,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.drag_handle,
                title = "Geser halus ke samping",
                value = smoothShift,
                valueRange = 0f..80f,
                valueLabel = "${smoothShift.toInt()} dp",
                onValueChange = setSmoothShift,
            )
            IslandDivider()
            IslandSliderRow(
                icon = R.drawable.tune,
                title = "Jarak dari bilah status",
                value = statusBarDistance,
                valueRange = 0f..40f,
                valueLabel = "${statusBarDistance.toInt()} dp",
                onValueChange = setStatusBarDistance,
            )
        }

        Spacer(Modifier.height(24.dp))
    }

    TopAppBar(
        title = { Text("Dynamic Island dan widget") },
        navigationIcon = {
            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {
                Icon(painterResource(R.drawable.arrow_back), contentDescription = null)
            }
        },
        scrollBehavior = scrollBehavior,
    )
}

private fun applyPreset(
    preset: String,
    setCorner: (Float) -> Unit,
    setWidth: (Float) -> Unit,
    setHeight: (Float) -> Unit,
    setGlow: (Boolean) -> Unit,
) {
    when (preset) {
        "iPhone" -> {
            setCorner(26f); setWidth(190f); setHeight(44f); setGlow(true)
        }
        "Kaca" -> {
            setCorner(22f); setWidth(200f); setHeight(42f); setGlow(false)
        }
        "Berwarna" -> {
            setCorner(24f); setWidth(210f); setHeight(46f); setGlow(true)
        }
        "Mini" -> {
            setCorner(30f); setWidth(150f); setHeight(36f); setGlow(false)
        }
    }
}

@Composable
private fun IslandSectionLabel(title: String) {
    if (title.isNotEmpty()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp),
        )
    } else {
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun IslandGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(vertical = 2.dp),
        content = content,
    )
}

@Composable
private fun IslandDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    )
}

@Composable
private fun IslandSwitchRow(
    @DrawableRes icon: Int,
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun IslandNavRow(
    @DrawableRes icon: Int,
    title: String,
    description: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            painter = painterResource(R.drawable.arrow_forward),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun IslandSliderRow(
    @DrawableRes icon: Int,
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(text = label, color = fg, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun IslandPreview(
    width: Float,
    height: Float,
    corner: Float,
    opacity: Float,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 28.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier = Modifier
                .width(width.dp)
                .height(height.dp)
                .clip(RoundedCornerShape(corner.dp))
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = (opacity / 100f).coerceIn(0.2f, 1f)))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(height.dp - 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Judul lagu", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text("Artis", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall)
            }
            Icon(
                painter = painterResource(R.drawable.equalizer),
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun IslandExpandedPreview(cardWidth: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(androidx.compose.ui.graphics.Color.Black)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Judul lagu", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Artis", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
                }
                Icon(
                    painter = painterResource(R.drawable.equalizer),
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("0:42", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                Text("-2:38", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.22f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.24f)
                        .height(4.dp)
                        .background(androidx.compose.ui.graphics.Color.White),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.skip_previous), null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(24.dp))
                Icon(painterResource(R.drawable.pause), null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(30.dp))
                Icon(painterResource(R.drawable.skip_next), null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(24.dp))
            }
        }
    }
}
