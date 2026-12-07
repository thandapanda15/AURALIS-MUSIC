package com.thandapanda.auralis.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BluetoothAudio
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import com.thandapanda.auralis.data.ListenHistoryEntity
import com.thandapanda.auralis.data.TrackEntity
import com.thandapanda.auralis.playback.PlaybackService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal enum class FeaturePage {
    SETTINGS, AUDIO_LAB, STATISTICS, INTEGRATIONS, DOWNLOADS, CUSTOMISATION, MODULES, PRIVACY, ABOUT
}

@Composable
internal fun FeaturePageScreen(
    page: FeaturePage,
    tracks: List<TrackEntity>,
    history: List<ListenHistoryEntity>,
    playCount: Int,
    player: Player?,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onSleepTimer: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize().background(Ink)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = TextPrimary) }
            Column(Modifier.weight(1f)) {
                Text("AURALIS / STUDIO", color = Accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(page.title(), color = TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        when (page) {
            FeaturePage.SETTINGS -> SettingsFeature(player, onSleepTimer)
            FeaturePage.AUDIO_LAB -> AudioLabFeature()
            FeaturePage.STATISTICS -> StatisticsFeature(tracks, history, playCount, onClearHistory)
            FeaturePage.INTEGRATIONS -> IntegrationsFeature()
            FeaturePage.DOWNLOADS -> DownloadsFeature(tracks)
            FeaturePage.CUSTOMISATION -> CustomisationFeature()
            FeaturePage.MODULES -> ModulesFeature()
            FeaturePage.PRIVACY -> PrivacyFeature(onClearHistory)
            FeaturePage.ABOUT -> AboutFeature()
        }
    }
}

private fun FeaturePage.title() = when (this) {
    FeaturePage.SETTINGS -> "Settings"
    FeaturePage.AUDIO_LAB -> "Audio Lab"
    FeaturePage.STATISTICS -> "Listening insights"
    FeaturePage.INTEGRATIONS -> "Integrations"
    FeaturePage.DOWNLOADS -> "Offline & storage"
    FeaturePage.CUSTOMISATION -> "Customisation"
    FeaturePage.MODULES -> "Extensions"
    FeaturePage.PRIVACY -> "Privacy & security"
    FeaturePage.ABOUT -> "About Auralis"
}

@Composable
private fun SettingsFeature(player: Player?, onSleepTimer: (Int) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("auralis_player_settings", Context.MODE_PRIVATE) }
    var speed by remember(player) { mutableFloatStateOf((player?.playbackParameters?.speed ?: prefs.getFloat("speed", 1f)).coerceIn(.5f, 2f)) }
    var shuffle by remember(player) { mutableStateOf(player?.shuffleModeEnabled ?: prefs.getBoolean("shuffle", false)) }
    var repeat by remember(player) { mutableIntStateOf((player?.repeatMode ?: prefs.getInt("repeat", Player.REPEAT_MODE_OFF)).coerceIn(Player.REPEAT_MODE_OFF, Player.REPEAT_MODE_ALL)) }
    var timerChoice by remember { mutableIntStateOf(0) }
    var settingsQuery by remember { mutableStateOf("") }
    androidx.compose.runtime.LaunchedEffect(player) {
        if (player != null) {
            player.playbackParameters = PlaybackParameters(speed, 1f)
            player.shuffleModeEnabled = shuffle
            player.repeatMode = repeat
        }
    }
    val query = settingsQuery.trim().lowercase()
    FeatureList {
        item { FeatureIntro("Playback controls", "Tune the way Auralis behaves while music is playing.") }
        item {
            androidx.compose.material3.OutlinedTextField(
                value = settingsQuery,
                onValueChange = { settingsQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search settings", color = Muted) },
                leadingIcon = { Icon(Icons.Outlined.Tune, null, tint = Accent) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }
        if (query.isBlank() || listOf("playback", "shuffle", "repeat", "speed", "queue").any { it in query }) item {
            GlassCard {
                SettingSwitch("Shuffle", "Randomise the current queue", shuffle, Icons.Outlined.Waves) {
                    shuffle = it
                    prefs.edit().putBoolean("shuffle", it).apply()
                    player?.shuffleModeEnabled = it
                }
                DividerLine()
                SettingAction(
                    title = "Repeat mode",
                    subtitle = when (repeat) { Player.REPEAT_MODE_ONE -> "Repeat current track"; Player.REPEAT_MODE_ALL -> "Repeat queue"; else -> "Off" },
                    icon = Icons.Outlined.History,
                    action = "Cycle"
                ) {
                    repeat = when (repeat) { Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL; Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE; else -> Player.REPEAT_MODE_OFF }
                    prefs.edit().putInt("repeat", repeat).apply()
                    player?.repeatMode = repeat
                }
                DividerLine()
                Text("Playback speed · ${"%.2f×".format(speed)}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Slider(value = speed, onValueChange = {
                    speed = it
                    prefs.edit().putFloat("speed", it).apply()
                    player?.playbackParameters = PlaybackParameters(it, 1f)
                }, valueRange = .5f..2f)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("0.5×", color = Muted, style = MaterialTheme.typography.labelSmall)
                    Text("1.0×", color = Muted, style = MaterialTheme.typography.labelSmall)
                    Text("2.0×", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (query.isBlank() || "sleep" in query || "timer" in query) item {
            GlassCard {
                Text("Sleep timer", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text("Pause playback automatically after a set time.", color = Muted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 45, 60).forEach { minutes ->
                        FilterChip(selected = timerChoice == minutes, onClick = { timerChoice = minutes }, label = { Text("${minutes}m") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { if (timerChoice > 0) onSleepTimer(timerChoice) }, enabled = timerChoice > 0, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                        Text("Start sleep timer")
                    }
                    TextButton(onClick = { onSleepTimer(0) }) { Text("Cancel timer", color = Muted) }
                }
            }
        }
        if (query.isBlank() || listOf("engine", "audio", "notification").any { it in query }) item { NoteCard("Playback engine", "Media3 / ExoPlayer · Audio focus enabled · Headphone removal pauses playback · Queue repeat and shuffle use the native player session.") }
        if (query.isBlank() || "notification" in query) item { NoteCard("Notifications", "Playback controls are published through Android's media session. Notification permission is requested by Android when needed.") }
        if (query.isNotBlank() && listOf("playback", "shuffle", "repeat", "speed", "queue", "sleep", "timer", "engine", "audio", "notification").none { it in query }) item { NoteCard("No settings found", "Try playback, shuffle, repeat, speed, timer, audio or notification.") }
    }
}

@Composable
private fun AudioLabFeature() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences(PlaybackService.AUDIO_PREFS, Context.MODE_PRIVATE) }
    var eqOn by remember { mutableStateOf(prefs.getBoolean("eq_enabled", false)) }
    var bassOn by remember { mutableStateOf(prefs.getBoolean("bass_enabled", false)) }
    var spatialOn by remember { mutableStateOf(prefs.getBoolean("spatial_enabled", false)) }
    var bands by remember { mutableStateOf((0..4).map { prefs.getInt("eq_band_$it", 0).toFloat() }) }
    var selectedPreset by remember { mutableStateOf("Custom") }
    val eqPresets = linkedMapOf(
        "Flat" to listOf(0, 0, 0, 0, 0),
        "Bass" to listOf(6, 5, 2, 0, 0),
        "Vocal" to listOf(-2, 1, 4, 3, 1),
        "Acoustic" to listOf(3, 2, 0, 2, 4),
        "Treble" to listOf(-2, -1, 0, 3, 6)
    )
    var bass by remember { mutableFloatStateOf(prefs.getInt("bass_strength", 0) / 10f) }
    var spatial by remember { mutableFloatStateOf(prefs.getInt("spatial_strength", 0) / 10f) }
    FeatureList {
        item { FeatureIntro("Shape the sound", "These controls are applied to the active Android audio session when the device exposes the corresponding system effect.") }
        item {
            GlassCard {
                SettingSwitch("Graphic equalizer", "Five-band tone shaping", eqOn, Icons.Outlined.Equalizer) {
                    eqOn = it; prefs.edit().putBoolean("eq_enabled", it).apply()
                }
                Text("PRESETS", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(eqPresets.keys.toList()) { preset ->
                        FilterChip(selected = selectedPreset == preset, onClick = {
                            selectedPreset = preset
                            bands = eqPresets.getValue(preset).map { it.toFloat() }
                            prefs.edit().apply { bands.forEachIndexed { index, value -> putInt("eq_band_$index", value.toInt()) } }.apply()
                        }, label = { Text(preset) })
                    }
                }
                DividerLine()
                val labels = listOf("LOW", "LOW MID", "MID", "HIGH MID", "HIGH")
                bands.forEachIndexed { index, value ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(labels[index], color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("${value.toInt()} dB", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                        }
                        Slider(value = value, onValueChange = { next ->
                            bands = bands.toMutableList().also { it[index] = next }
                            selectedPreset = "Custom"
                            prefs.edit().putInt("eq_band_$index", next.toInt()).apply()
                        }, valueRange = -12f..12f, enabled = eqOn)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        bands = List(5) { 0f }
                        selectedPreset = "Flat"
                        prefs.edit().apply { (0..4).forEach { putInt("eq_band_$it", 0) } }.apply()
                    }) { Text("Reset bands", color = Accent) }
                }
            }
        }
        item {
            GlassCard {
                SettingSwitch("Bass enhancement", "Android BassBoost · strength ${bass.toInt()}%", bassOn, Icons.Outlined.GraphicEq) {
                    bassOn = it; prefs.edit().putBoolean("bass_enabled", it).apply()
                }
                Slider(value = bass, onValueChange = { bass = it; prefs.edit().putInt("bass_strength", (it * 10).toInt()).apply() }, valueRange = 0f..100f, enabled = bassOn)
                DividerLine()
                SettingSwitch("Virtual surround", "Android Virtualizer · strength ${spatial.toInt()}%", spatialOn, Icons.Outlined.Headphones) {
                    spatialOn = it; prefs.edit().putBoolean("spatial_enabled", it).apply()
                }
                Slider(value = spatial, onValueChange = { spatial = it; prefs.edit().putInt("spatial_strength", (it * 10).toInt()).apply() }, valueRange = 0f..100f, enabled = spatialOn)
            }
        }
        item { NoteCard("Device compatibility", "Equalizer, bass and virtualizer implementations are supplied by Android audio effects. Some devices, codecs or audio routes may not expose every effect; the player remains usable when an effect is unavailable.") }
        item { NoteCard("Not yet included", "Beat matching, multi-stage custom DSP chains, convolution reverb and advanced spectrum analysis need additional native processing modules and device validation.") }
    }
}

@Composable
private fun StatisticsFeature(tracks: List<TrackEntity>, history: List<ListenHistoryEntity>, playCount: Int, onClearHistory: () -> Unit) {
    var showConfirm by remember { mutableStateOf(false) }
    val topTracks = history.groupingBy { it.mediaId }.eachCount().entries.sortedByDescending { it.value }.take(5)
    val topArtists = history.groupingBy { it.artist }.eachCount().entries.sortedByDescending { it.value }.take(5)
    FeatureList {
        item { FeatureIntro("Your listening, measured", "Insights are calculated from tracks played in Auralis on this device. No demo data is inserted.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Library", tracks.size.toString(), Modifier.weight(1f))
                StatCard("Play events", playCount.toString(), Modifier.weight(1f))
                StatCard("Listening time", formatListeningTime(history.sumOf { it.listenedMs }), Modifier.weight(1f))
            }
        }
        item {
            GlassCard {
                Text("Most played tracks", color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                if (topTracks.isEmpty()) Text("Start playing your local collection to build this list.", color = Muted, style = MaterialTheme.typography.bodySmall)
                topTracks.forEachIndexed { index, entry ->
                    val track = tracks.firstOrNull { it.mediaId == entry.key }
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", color = Accent, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text(track?.title ?: history.firstOrNull { it.mediaId == entry.key }?.title.orEmpty(), color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track?.artist ?: "Removed from device", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("${entry.value} plays", color = Accent, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            GlassCard {
                Text("Favourite artists", color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (topArtists.isEmpty()) Text("No listening data yet.", color = Muted, style = MaterialTheme.typography.bodySmall)
                topArtists.forEachIndexed { index, artist ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", color = Accent, modifier = Modifier.width(26.dp), fontWeight = FontWeight.Bold)
                        Text(artist.key, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text("${artist.value}", color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            GlassCard {
                Text("Recent activity", color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                history.take(8).forEach { event ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(event.title, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(event.artist, color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(Date(event.playedAt)), color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                }
                TextButton(onClick = { showConfirm = true }) { Text("Clear listening history", color = Color(0xFFFF9E9E)) }
            }
        }
    }
    if (showConfirm) AlertDialog(
        onDismissRequest = { showConfirm = false },
        containerColor = PanelElevated,
        title = { Text("Clear listening history?", color = TextPrimary) },
        text = { Text("This removes recorded play events from this device. Your music files, likes and playlists are not affected.", color = Muted) },
        confirmButton = { TextButton(onClick = { onClearHistory(); showConfirm = false }) { Text("Clear", color = Color(0xFFFF9E9E)) } },
        dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancel", color = Accent) } }
    )
}

@Composable
private fun IntegrationsFeature() {
    val integrations = listOf(
        Triple("Spotify", "Playlist/library import needs OAuth client configuration", Icons.Outlined.MusicNote),
        Triple("Apple Music", "MusicKit developer token and user authorisation required", Icons.Outlined.MusicNote),
        Triple("Last.fm", "Scrobbling requires an API key and user session", Icons.Outlined.History),
        Triple("Libre.fm", "Scrobbling endpoint and account authorisation required", Icons.Outlined.History),
        Triple("Discord Rich Presence", "Requires a supported presence bridge; Android apps cannot assume desktop RPC access", Icons.Outlined.BluetoothAudio),
        Triple("Cloud backup", "Dropbox, OneDrive or WebDAV credentials are not configured", Icons.Outlined.CloudOff)
    )
    FeatureList {
        item { FeatureIntro("Bring your services together", "Provider connections are deliberately shown as disconnected until valid credentials and authorisation are configured.") }
        items(integrations) { item -> IntegrationCard(item.first, item.second, item.third) }
        item { NoteCard("Security", "Auralis never asks for a third-party account password. Production OAuth requires registered redirect URIs, encrypted token storage and provider-compliant scopes.") }
    }
}

@Composable
private fun DownloadsFeature(tracks: List<TrackEntity>) {
    FeatureList {
        item { FeatureIntro("Offline by design", "Your scanned device audio is already local. Provider-managed downloads are separate and are not represented as files owned by Auralis.") }
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Accent.copy(alpha = .12f)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Storage, null, tint = Accent) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Local music index", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("${tracks.size} tracks indexed from MediaStore", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("No remote cache or provider download queue is configured. Auralis will not bypass DRM or copy protected streams.", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        item { NoteCard("Storage management", "Audio files remain in their original device locations. Removing a track from Auralis's index does not delete the original file.") }
    }
}

@Composable
private fun CustomisationFeature() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("auralis_appearance", Context.MODE_PRIVATE) }
    val accents = listOf(Color(0xFFB6F36A), Color(0xFF8BE9DE), Color(0xFFB8A4FF), Color(0xFFFFB86B), Color(0xFFFF86AA))
    val names = listOf("Lime", "Mint", "Violet", "Amber", "Rose")
    var selected by remember { mutableIntStateOf(prefs.getInt("accent_index", 0).coerceIn(0, accents.lastIndex)) }
    var glass by remember { mutableFloatStateOf(prefs.getInt("glass_intensity", 72).toFloat()) }
    var reduceMotion by remember { mutableStateOf(prefs.getBoolean("reduced_motion", false)) }
    var showBorders by remember { mutableStateOf(prefs.getBoolean("glass_borders", true)) }
    FeatureList {
        item { FeatureIntro("Make it yours", "Appearance preferences are saved on this device. Changes update the shared app theme immediately and persist on this device.") }
        item {
            GlassCard {
                Text("Accent palette", color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    accents.forEachIndexed { index, color ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(42.dp).clip(CircleShape).background(color).border(if (index == selected) 3.dp else 1.dp, if (index == selected) TextPrimary else Border, CircleShape).clickable {
                                selected = index; prefs.edit().putInt("accent_index", index).apply()
                            })
                            Text(names[index], color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        item {
            GlassCard {
                Text("Glass surface intensity · ${glass.toInt()}%", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Slider(value = glass, onValueChange = { glass = it; prefs.edit().putInt("glass_intensity", it.toInt()).apply() }, valueRange = 30f..100f)
                DividerLine()
                SettingSwitch("Show glass borders", "Keep subtle outlines around surfaces", showBorders, Icons.Outlined.Tune) {
                    showBorders = it; prefs.edit().putBoolean("glass_borders", it).apply()
                }
                DividerLine()
                SettingSwitch("Reduced motion", "Prefer simpler transitions", reduceMotion, Icons.Outlined.Tune) {
                    reduceMotion = it; prefs.edit().putBoolean("reduced_motion", it).apply()
                }
            }
        }
        item {
            GlassCard {
                Text("Live surface preview", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(accents[selected].copy(alpha = .24f), PanelElevated, Panel))).border(1.dp, if (showBorders) Border else Color.Transparent, RoundedCornerShape(18.dp)).padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(accents[selected]))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Auralis · Your soundspace", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("${glass.toInt()}% glass · ${if (showBorders) "outlined" else "borderless"}", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        selected = 0; glass = 72f; showBorders = true; reduceMotion = false
                        prefs.edit().putInt("accent_index", 0).putInt("glass_intensity", 72).putBoolean("glass_borders", true).putBoolean("reduced_motion", false).apply()
                    }) { Text("Reset to defaults", color = Accent) }
                }
            }
        }
        item { NoteCard("Preview", "Accent, glass intensity, border visibility and reduced-motion changes are applied through the shared theme state immediately.") }
    }
}

@Composable
private fun ModulesFeature() {
    val modules = listOf(
        "Lyrics providers" to "Provider adapters for timed and plain lyrics",
        "Metadata enrichment" to "Artwork, credits and metadata lookups",
        "Player appearances" to "Alternative now-playing layouts",
        "Visual effects" to "Background and playback visualisers",
        "Music providers" to "Authorised catalogue and library connectors"
    )
    FeatureList {
        item { FeatureIntro("A modular foundation", "The extension catalogue is a secure capability registry, not a script runner. Modules are unavailable until signed packages and permission boundaries are implemented.") }
        items(modules) { pair ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Tune, null, tint = Accent)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pair.first, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(pair.second, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("PLANNED", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PrivacyFeature(onClearHistory: () -> Unit) {
    FeatureList {
        item { FeatureIntro("Private by default", "Auralis uses a local-first library. Basic local playback does not require an account.") }
        item { NoteCard("Local data", "Scanned track metadata, likes, playlists and play history are stored in the app's Room database. Clearing app data removes this local database.") }
        item { NoteCard("Permissions", "Audio access is requested only to scan the device media library. Network access is used for optional lyrics lookup. Notifications are used for media controls where permitted.") }
        item { NoteCard("Connected services", "No third-party service is considered connected unless an authorised connection flow completes and a token is stored securely.") }
        item {
            GlassCard {
                SettingAction("Clear listening history", "Remove locally recorded playback events", Icons.Outlined.History, "Clear", onClearHistory)
            }
        }
    }
}

@Composable
private fun AboutFeature() {
    FeatureList {
        item {
            Box(Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(94.dp).clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF354A3B), Color(0xFF1C2631), Color(0xFF27203C)))).border(1.dp, Border, RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
                        Text("A", color = Accent, fontSize = 54.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("A U R A L I S", color = Accent, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                    Text("Your music. Your atmosphere.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    Text("Version 0.5.0 · Offline-first", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        item { NoteCard("Built with", "Kotlin · Jetpack Compose · Material 3 · Media3 / ExoPlayer · Room · DataStore · Coroutines and Flow") }
        item { NoteCard("Project status", "Core local playback, library, playlist management, listening history and lyrics lookup are implemented in source. Provider integrations, cloud backup, Android Auto and TV are separate development milestones.") }
    }
}

private fun formatListeningTime(milliseconds: Long): String {
    val minutes = milliseconds.coerceAtLeast(0L) / 60_000L
    val hours = minutes / 60L
    return if (hours > 0) "${hours}h ${minutes % 60}m" else "${minutes}m"
}

@Composable
private fun FeatureList(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
private fun FeatureIntro(title: String, subtitle: String) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Text(title, color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
    }
}

@Composable
private fun NoteCard(title: String, body: String) {
    GlassCard {
        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Text(body, color = Muted, style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
    }
}

@Composable
private fun IntegrationCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Accent.copy(alpha = .12f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Accent) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(description, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Text("OFF", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingAction(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        Text(action, color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DividerLine() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Border).padding(vertical = 5.dp))
}
