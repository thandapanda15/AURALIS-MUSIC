package com.thandapanda.auralis.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import com.thandapanda.auralis.data.MainViewModel
import com.thandapanda.auralis.data.PlaylistEntity
import com.thandapanda.auralis.data.TrackEntity
import com.thandapanda.auralis.playback.PlaybackConnection
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import android.graphics.BitmapFactory
import android.util.LruCache
import android.net.Uri
import kotlinx.coroutines.flow.flowOf
import androidx.datastore.preferences.core.edit
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private enum class AppTab { HOME, EXPLORE, SEARCH, LIBRARY, PROFILE }
private enum class PlayerOverlay { PLAYER, QUEUE, LYRICS }

private val appDataStoreKey = androidx.datastore.preferences.core.booleanPreferencesKey("onboarding_complete")
private val android.content.Context.auralisDataStore by androidx.datastore.preferences.preferencesDataStore(name = "auralis_settings")

private data class PlayerSnapshot(
    val title: String? = null,
    val artist: String = "",
    val album: String = "",
    val duration: Long = 0L,
    val position: Long = 0L,
    val playing: Boolean = false,
    val currentIndex: Int = -1,
    val queueSize: Int = 0,
    val artworkUri: String? = null,
    val currentMediaId: Long? = null
)

@Composable
fun AuralisApp() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(application))
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val liked by viewModel.liked.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val playCount by viewModel.playCount.collectAsStateWithLifecycle()
    val scanMessage by viewModel.scanMessage.collectAsStateWithLifecycle()
    val scanning by viewModel.isScanning.collectAsStateWithLifecycle()

    val playback = remember { PlaybackConnection(context) }
    val player by playback.player.collectAsStateWithLifecycle()
    DisposableEffect(playback) { onDispose { playback.release() } }
    val snapshot = rememberPlayerSnapshot(player)

    val onboardingPreferences by context.auralisDataStore.data.collectAsState(initial = androidx.datastore.preferences.core.emptyPreferences())
    val onboardingDone = onboardingPreferences[appDataStoreKey] ?: false
    val onboardingScope = rememberCoroutineScope()
    val completeOnboarding: () -> Unit = {
        onboardingScope.launch { context.auralisDataStore.edit { it[appDataStoreKey] = true } }
    }
    var showNotificationRationale by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        completeOnboarding()
    }

    if (!onboardingDone) {
        WelcomeScreen(
            onContinue = { profileName ->
                context.getSharedPreferences("auralis_profile", android.content.Context.MODE_PRIVATE)
                    .edit().putString("username", profileName.ifBlank { "Listener" }).apply()
                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    showNotificationRationale = true
                } else completeOnboarding()
            }
        )
        if (showNotificationRationale) AlertDialog(
            onDismissRequest = { showNotificationRationale = false; completeOnboarding() },
            containerColor = PanelElevated,
            title = { Text("Playback notifications", color = TextPrimary) },
            text = { Text("Android uses a media notification for lock-screen controls and playback actions. You can continue without notifications, but some controls may be less convenient.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text("Allow", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showNotificationRationale = false; completeOnboarding() }) { Text("Not now", color = Muted) } }
        )
        return
    }

    MainShell(
        viewModel = viewModel,
        tracks = tracks,
        liked = liked,
        playlists = playlists,
        history = history,
        playCount = playCount,
        scanMessage = scanMessage,
        scanning = scanning,
        playback = playback,
        player = player,
        snapshot = snapshot
    )
}

@Composable
private fun rememberPlayerSnapshot(player: Player?): PlayerSnapshot {
    var snapshot by remember(player) { mutableStateOf(PlayerSnapshot()) }
    LaunchedEffect(player) {
        if (player == null) {
            snapshot = PlayerSnapshot()
            return@LaunchedEffect
        }
        while (true) {
            val item = player.currentMediaItem
            val duration = player.duration.takeIf { it > 0L && it != androidx.media3.common.C.TIME_UNSET } ?: 0L
            snapshot = PlayerSnapshot(
                title = item?.mediaMetadata?.title?.toString(),
                artist = item?.mediaMetadata?.artist?.toString().orEmpty(),
                album = item?.mediaMetadata?.albumTitle?.toString().orEmpty(),
                duration = duration,
                position = player.currentPosition.coerceAtLeast(0L),
                playing = player.isPlaying,
                currentIndex = player.currentMediaItemIndex,
                queueSize = player.mediaItemCount,
                artworkUri = item?.mediaMetadata?.artworkUri?.toString(),
                currentMediaId = item?.mediaId?.toLongOrNull()
            )
            delay(300)
        }
    }
    return snapshot
}

private fun audioPermission(): String = if (Build.VERSION.SDK_INT >= 33) {
    Manifest.permission.READ_MEDIA_AUDIO
} else {
    Manifest.permission.READ_EXTERNAL_STORAGE
}

@Composable
private fun WelcomeScreen(onContinue: (String) -> Unit) {
    val welcomeContext = LocalContext.current
    var step by rememberSaveable { mutableStateOf(0) }
    var profileName by rememberSaveable { mutableStateOf("") }
    var accentChoice by rememberSaveable { mutableStateOf(0) }
    val accentColors = listOf(Color(0xFFB6F36A), Color(0xFF8BE9DE), Color(0xFFB8A4FF), Color(0xFFFFB86B), Color(0xFFFF86AA))
    val stepTitles = listOf("Your music.\nYour atmosphere.", "Make it yours.", "Set your visual tone.")
    val stepDescriptions = listOf(
        "A local-first music space with a cinematic dark interface, powerful playback and room to grow.",
        "Choose a display name for your local profile. This stays on your device and is optional.",
        "Pick an accent colour. You can change it any time from Customisation."
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Ink, Color(0xFF151B23), Ink)))
            .padding(horizontal = 28.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("A U R A L I S", color = Accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(30.dp))
            Text(stepTitles[step], color = TextPrimary, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text(stepDescriptions[step], color = Muted, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(30.dp))
            when (step) {
                0 -> Box(
                    Modifier.size(220.dp).align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(44.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF344A39), Color(0xFF242A3C), Color(0xFF12151D))))
                        .border(1.dp, Border.copy(alpha = .8f), RoundedCornerShape(44.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Accent, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
                }
                1 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = profileName,
                        onValueChange = { profileName = it.take(24) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Display name (optional)") },
                        placeholder = { Text("Listener") },
                        shape = RoundedCornerShape(16.dp)
                    )
                    Text("No account, email address or cloud profile is required for local playback.", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        accentColors.forEachIndexed { index, color ->
                            Box(
                                Modifier.size(44.dp).clip(CircleShape).background(color)
                                    .border(if (accentChoice == index) 3.dp else 1.dp, if (accentChoice == index) TextPrimary else Border, CircleShape)
                                    .clickable { accentChoice = index }
                            )
                        }
                    }
                    Text(listOf("Lime", "Mint", "Violet", "Amber", "Rose")[accentChoice], color = accentColors[accentChoice], fontWeight = FontWeight.SemiBold)
                    Box(Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(accentColors[accentChoice].copy(alpha = .28f), Panel, PanelElevated))).border(1.dp, Border, RoundedCornerShape(20.dp)).padding(15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(accentColors[accentChoice]))
                            Spacer(Modifier.width(10.dp))
                            Text("Auralis · Your soundspace", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { index -> Box(Modifier.weight(1f).height(3.dp).clip(CircleShape).background(if (index <= step) Accent else Color.White.copy(alpha = .12f))) }
            }
            Button(
                onClick = {
                    if (step < 2) {
                        step++
                    } else {
                        welcomeContext.getSharedPreferences("auralis_appearance", android.content.Context.MODE_PRIVATE)
                            .edit().putInt("accent_index", accentChoice).apply()
                        onContinue(profileName.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
            ) { Text(if (step == 2) "Enter Auralis" else "Continue", fontWeight = FontWeight.Bold) }
            if (step > 0) TextButton(onClick = { if (step == 1) step = 0 else onContinue(profileName.trim()) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (step == 1) "Back" else "Skip customisation", color = Muted)
            }
            Text(
                "Your files remain on your device. Music scanning is optional and permission is requested only when you start a scan.",
                color = Muted,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(
    viewModel: MainViewModel,
    tracks: List<TrackEntity>,
    liked: List<TrackEntity>,
    playlists: List<PlaylistEntity>,
    history: List<com.thandapanda.auralis.data.ListenHistoryEntity>,
    playCount: Int,
    scanMessage: String?,
    scanning: Boolean,
    playback: PlaybackConnection,
    player: Player?,
    snapshot: PlayerSnapshot
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var overlay by rememberSaveable { mutableStateOf<PlayerOverlay?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showCreatePlaylist by rememberSaveable { mutableStateOf(false) }
    var playlistName by rememberSaveable { mutableStateOf("") }
    var addTrackTarget by remember { mutableStateOf<TrackEntity?>(null) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var featurePage by rememberSaveable { mutableStateOf<FeaturePage?>(null) }
    var displayName by remember { mutableStateOf(context.getSharedPreferences("auralis_profile", android.content.Context.MODE_PRIVATE).getString("username", "Listener") ?: "Listener") }
    var showProfileEdit by remember { mutableStateOf(false) }
    var editProfileName by remember { mutableStateOf(displayName) }
    val shellScope = rememberCoroutineScope()
    var sleepTimerJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    var lastRecordedItemKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(snapshot.currentMediaId, snapshot.currentIndex, snapshot.playing) {
        val mediaId = snapshot.currentMediaId
        if (mediaId == null) lastRecordedItemKey = null
        if (snapshot.playing && mediaId != null) {
            val itemKey = "$mediaId:${snapshot.currentIndex}"
            if (lastRecordedItemKey != itemKey) {
                lastRecordedItemKey = itemKey
                viewModel.recordPlayed(mediaId)
            }
        }
    }
    LaunchedEffect(snapshot.currentMediaId, snapshot.playing, player) {
        val mediaId = snapshot.currentMediaId
        if (mediaId != null && snapshot.playing && player != null) {
            var previousPosition = player.currentPosition
            while (true) {
                delay(5_000L)
                if (player.isPlaying) {
                    val currentPosition = player.currentPosition
                    val delta = currentPosition - previousPosition
                    if (delta in 500L..15_000L) viewModel.addListenedTime(mediaId, delta)
                    previousPosition = currentPosition
                } else break
            }
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes <= 0) return
        sleepTimerJob = shellScope.launch {
            delay(minutes * 60_000L)
            player?.pause()
            sleepTimerJob = null
            featurePage = null
        }
    }

    var showAudioPermissionInfo by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.scanLocalMusic()
    }
    fun scan() {
        val permission = audioPermission()
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            viewModel.scanLocalMusic()
        } else {
            showAudioPermissionInfo = true
        }
    }
    fun addToPlaylist(track: TrackEntity) {
        addTrackTarget = track
        showPlaylistPicker = true
    }

    Scaffold(
        containerColor = Ink,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(Ink, Color(0xFF0D111A), Ink)))
                .padding(innerPadding)
        ) {
            if (featurePage != null) {
                FeaturePageScreen(
                    page = featurePage!!,
                    tracks = tracks,
                    history = history,
                    playCount = playCount,
                    player = player,
                    onBack = { featurePage = null },
                    onClearHistory = { viewModel.clearHistory() },
                    onSleepTimer = ::startSleepTimer
                )
            } else AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { if (ReducedMotion) androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None else androidx.compose.animation.fadeIn(tween(180)) togetherWith androidx.compose.animation.fadeOut(tween(120)) },
                label = "main-tab"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        tracks = tracks,
                        scanMessage = scanMessage,
                        scanning = scanning,
                        onScan = ::scan,
                        onPlay = { index -> playback.playTracks(tracks, index) },
                        onLike = { viewModel.toggleLike(it) },
                        onQueue = { playback.addToQueue(it) },
                        onPlayNext = { playback.addToQueue(it, playNext = true) },
                        onAddToPlaylist = ::addToPlaylist,
                        onOpenLibrary = { selectedTab = AppTab.LIBRARY }
                    )
                    AppTab.EXPLORE -> ExploreScreen(onSearch = { selectedTab = AppTab.SEARCH })
                    AppTab.SEARCH -> SearchScreen(
                        query = searchQuery,
                        onQuery = { searchQuery = it },
                        tracks = tracks.filter {
                            searchQuery.isBlank() || it.title.contains(searchQuery, true) ||
                                it.artist.contains(searchQuery, true) || it.album.contains(searchQuery, true)
                        },
                        onPlay = { selected -> playback.playTracks(tracks, tracks.indexOf(selected).coerceAtLeast(0)) },
                        onLike = { viewModel.toggleLike(it) },
                        onQueue = { playback.addToQueue(it) },
                        onPlayNext = { playback.addToQueue(it, true) },
                        onAddToPlaylist = ::addToPlaylist
                    )
                    AppTab.LIBRARY -> LibraryScreen(
                        viewModel = viewModel,
                        tracks = tracks,
                        liked = liked,
                        playlists = playlists,
                        history = history,
                        onScan = ::scan,
                        scanning = scanning,
                        onCreatePlaylist = { showCreatePlaylist = true },
                        onPlay = { selected -> playback.playTracks(tracks, tracks.indexOf(selected).coerceAtLeast(0)) },
                        onPlayPlaylistTrack = { playlistTracks, index -> playback.playTracks(playlistTracks, index) },
                        onLike = { viewModel.toggleLike(it) },
                        onQueue = { playback.addToQueue(it) },
                        onPlayNext = { playback.addToQueue(it, true) },
                        onAddToPlaylist = ::addToPlaylist,
                        onDeletePlaylist = { viewModel.deletePlaylist(it) },
                        onRenamePlaylist = { id, name -> viewModel.renamePlaylist(id, name) }
                    )
                    AppTab.PROFILE -> ProfileScreen(
                        userName = displayName,
                        trackCount = tracks.size,
                        likedCount = liked.size,
                        playlistCount = playlists.size,
                        onEditProfile = { editProfileName = displayName; showProfileEdit = true },
                        onOpenPage = { featurePage = it }
                    )
                }
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = snapshot.title != null,
                enter = androidx.compose.animation.fadeIn(tween(220)) + androidx.compose.animation.slideInVertically(tween(220)) { it / 2 },
                exit = androidx.compose.animation.fadeOut(tween(140)) + androidx.compose.animation.slideOutVertically(tween(140)) { it / 3 }
            ) {
                MiniPlayer(
                    snapshot = snapshot,
                    onOpen = { overlay = PlayerOverlay.PLAYER },
                    onToggle = { if (player?.isPlaying == true) player.pause() else player?.play() },
                    onNext = { player?.seekToNextMediaItem() }
                )
            }
            BottomNavigation(selectedTab = selectedTab, onSelect = { selectedTab = it })
        }
    }

    if (showProfileEdit) {
        AlertDialog(
            onDismissRequest = { showProfileEdit = false },
            containerColor = PanelElevated,
            title = { Text("Edit local profile", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = editProfileName,
                    onValueChange = { editProfileName = it.take(24) },
                    label = { Text("Display name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    displayName = editProfileName.trim().ifBlank { "Listener" }
                    context.getSharedPreferences("auralis_profile", android.content.Context.MODE_PRIVATE)
                        .edit().putString("username", displayName).apply()
                    showProfileEdit = false
                }) { Text("Save", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showProfileEdit = false }) { Text("Cancel", color = Muted) } }
        )
    }

    if (showAudioPermissionInfo) {
        AlertDialog(
            onDismissRequest = { showAudioPermissionInfo = false },
            containerColor = PanelElevated,
            title = { Text("Access your music library", color = TextPrimary) },
            text = { Text("Auralis reads Android's indexed audio collection to show your songs, artists, albums and playlists. Audio files are not uploaded. You can deny access and continue using the rest of the app.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    showAudioPermissionInfo = false
                    permissionLauncher.launch(audioPermission())
                }) { Text("Continue", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showAudioPermissionInfo = false }) { Text("Not now", color = Muted) } }
        )
    }

    if (overlay != null) {
        ModalBottomSheet(
            onDismissRequest = { overlay = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Panel,
            contentColor = TextPrimary
        ) {
            when (overlay) {
                PlayerOverlay.PLAYER -> PlayerPanel(
                    player = player,
                    snapshot = snapshot,
                    isLiked = tracks.firstOrNull { it.mediaId == snapshot.currentMediaId }?.isLiked == true,
                    onLike = { tracks.firstOrNull { it.mediaId == snapshot.currentMediaId }?.let(viewModel::toggleLike) },
                    onQueue = { overlay = PlayerOverlay.QUEUE },
                    onLyrics = { overlay = PlayerOverlay.LYRICS }
                )
                PlayerOverlay.QUEUE -> QueuePanel(
                    player = player,
                    snapshot = snapshot,
                    tracks = tracks,
                    onSaveQueue = { name ->
                        val queueTracks = (0 until (player?.mediaItemCount ?: 0)).mapNotNull { index ->
                            player?.getMediaItemAt(index)?.mediaId?.toLongOrNull()?.let { id -> tracks.firstOrNull { it.mediaId == id } }
                        }
                        viewModel.createPlaylistWithTracks(name, queueTracks)
                    }
                )
                PlayerOverlay.LYRICS -> LyricsPanel(snapshot = snapshot)
                null -> Unit
            }
        }
    }

    if (showCreatePlaylist) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylist = false },
            containerColor = PanelElevated,
            title = { Text("New playlist", color = TextPrimary) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Playlist name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createPlaylist(playlistName)
                    playlistName = ""
                    showCreatePlaylist = false
                }, enabled = playlistName.isNotBlank()) { Text("Create", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showCreatePlaylist = false }) { Text("Cancel", color = Muted) } }
        )
    }

    if (showPlaylistPicker && addTrackTarget != null) {
        PlaylistPickerDialog(
            playlists = playlists,
            onDismiss = { showPlaylistPicker = false; addTrackTarget = null },
            onSelect = { playlist ->
                addTrackTarget?.let { viewModel.addToPlaylist(playlist.id, it) }
                showPlaylistPicker = false
                addTrackTarget = null
            }
        )
    }
}

@Composable
private fun BottomNavigation(selectedTab: AppTab, onSelect: (AppTab) -> Unit) {
    val items = listOf(
        Triple(AppTab.HOME, "Home", Icons.Outlined.Home),
        Triple(AppTab.EXPLORE, "Explore", Icons.Outlined.Explore),
        Triple(AppTab.SEARCH, "Search", Icons.Outlined.Search),
        Triple(AppTab.LIBRARY, "Library", Icons.Outlined.LibraryMusic),
        Triple(AppTab.PROFILE, "Profile", Icons.Outlined.PersonOutline)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xE8171B24))
            .border(1.dp, Border, RoundedCornerShape(24.dp))
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (tab, label, icon) ->
            val active = selectedTab == tab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelect(tab) }
                    .background(if (active) Accent.copy(alpha = .13f) else Color.Transparent)
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(icon, contentDescription = label, tint = if (active) Accent else Muted, modifier = Modifier.size(21.dp))
                Text(label, color = if (active) Accent else Muted, style = MaterialTheme.typography.labelSmall, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun PlaylistPickerDialog(
    playlists: List<PlaylistEntity>,
    onDismiss: () -> Unit,
    onSelect: (PlaylistEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelElevated,
        title = { Text("Add to playlist", color = TextPrimary) },
        text = {
            if (playlists.isEmpty()) {
                Text("Create a playlist in Library first.", color = Muted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    playlists.forEach { playlist ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onSelect(playlist) }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.LibraryMusic, null, tint = Accent)
                            Spacer(Modifier.width(10.dp))
                            Text(playlist.name, color = TextPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = Accent) } }
    )
}

private fun formatTime(ms: Long): String {
    val safe = ms.coerceAtLeast(0L) / 1000L
    return "%d:%02d".format(safe / 60L, safe % 60L)
}

@Composable
private fun HomeScreen(
    tracks: List<TrackEntity>,
    scanMessage: String?,
    scanning: Boolean,
    onScan: () -> Unit,
    onPlay: (Int) -> Unit,
    onLike: (TrackEntity) -> Unit,
    onQueue: (TrackEntity) -> Unit,
    onPlayNext: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    onOpenLibrary: () -> Unit
) {
    val recentlyAdded = remember(tracks) { tracks.sortedByDescending { it.dateAdded } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("A U R A L I S   /   YOUR SOUNDSPACE", color = Accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Find your\nfrequency.", color = TextPrimary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, lineHeight = 39.sp)
                    Text("A quieter place for everything you play.", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF354A3B), Color(0xFF27213C)))).border(1.dp, Border, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("A", color = Accent, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium) }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF263A33), Color(0xFF1D2433), Color(0xFF171925))))
                    .border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(28.dp))
                    .padding(19.dp)
            ) {
                Box(Modifier.size(190.dp).align(Alignment.TopEnd).clip(CircleShape).background(Brush.radialGradient(listOf(Accent.copy(alpha = .17f), Color.Transparent))))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Accent))
                        Spacer(Modifier.width(7.dp))
                        Text("LOCAL MUSIC · READY WHEN YOU ARE", color = Accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(if (tracks.isEmpty()) "Make this\nspace yours." else "Your collection.\nYour atmosphere.", color = TextPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                    Spacer(Modifier.height(7.dp))
                    Text(if (tracks.isEmpty()) "Scan your device and bring your own sound into Auralis." else "${tracks.size} tracks in your personal soundspace.", color = Color.White.copy(alpha = .68f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(18.dp))
                    SoundSignature()
                    Spacer(Modifier.height(17.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = onScan,
                            enabled = !scanning,
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
                        ) {
                            if (scanning) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Ink)
                            else Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(if (scanning) "Scanning" else if (tracks.isEmpty()) "Scan my music" else "Refresh library", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("No account needed", color = Color.White.copy(alpha = .62f), style = MaterialTheme.typography.labelSmall)
                    }
                    if (scanMessage != null) {
                        Spacer(Modifier.height(11.dp))
                        Text(scanMessage, color = if (scanMessage.startsWith("Could not")) Color(0xFFFF9A9A) else Accent, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeMetric("YOUR TRACKS", tracks.size.toString(), Icons.Outlined.MusicNote, Modifier.weight(1f))
                HomeMetric("ENGINE", "Media3", Icons.Outlined.Tune, Modifier.weight(1f))
                HomeMetric("MODE", "Offline", Icons.Outlined.Headphones, Modifier.weight(1f))
            }
        }
        if (tracks.isNotEmpty()) {
            item { SectionHeading("Recently added", action = "View library", onAction = onOpenLibrary) }
            items(recentlyAdded.take(12), key = { it.mediaId }) { track ->
                val index = tracks.indexOf(track)
                TrackRow(
                    track = track,
                    onClick = { onPlay(index) },
                    onLike = { onLike(track) },
                    onQueue = { onQueue(track) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) }
                )
            }
        } else {
            item {
                GlassCard {
                    Text("A quiet start", color = TextPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Auralis does not ship with demo tracks. Your home screen fills with your own music after a device scan.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            SectionHeading("Made for your space")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("Local first", "Your files stay yours", Icons.Outlined.LibraryMusic, Modifier.weight(1f))
                FeatureTile("Deep focus", "A calmer player", Icons.Outlined.Headphones, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SoundSignature() {
    val heights = listOf(20, 35, 54, 29, 66, 44, 76, 52, 32, 62, 42, 78, 48, 27, 58, 36, 70, 45, 24, 55, 38, 67, 30, 51, 73, 41, 22, 59, 34, 64, 43, 28, 56, 37)
    Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        heights.forEachIndexed { index, height ->
            Box(
                Modifier.weight(1f).height(height.dp.coerceAtMost(72.dp)).clip(RoundedCornerShape(8.dp))
                    .background(if (index % 5 == 0) Color.White.copy(alpha = .75f) else Accent.copy(alpha = .28f + (index % 4) * .12f))
            )
        }
    }
}

@Composable
private fun HomeMetric(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(17.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
        Spacer(Modifier.height(7.dp))
        Text(value, color = TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ExploreScreen(onSearch: () -> Unit) {
    val genres = listOf("Ambient", "Electronic", "Indie", "Hip-hop", "Jazz", "Classical", "Rock", "Lo-fi", "R&B", "Pop")
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("EXPLORE", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text("Find a new\nkind of quiet.", color = TextPrimary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Browse moods and genres. Connect a supported provider later to bring in online discovery.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
        item {
            GlassCard {
                Text("Search your collection", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text("Find tracks already stored on this device.", color = Muted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onSearch, border = BorderStroke(1.dp, Border), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Outlined.Search, null, tint = Accent)
                    Spacer(Modifier.width(8.dp))
                    Text("Open search", color = TextPrimary)
                }
            }
        }
        item { Text("MOODS & GENRES", color = Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
        items(genres.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEachIndexed { index, genre ->
                    val paletteIndex = (genres.indexOf(genre) % 5)
                    val palettes = listOf(
                        listOf(Color(0xFF314B48), Color(0xFF1B242B)),
                        listOf(Color(0xFF41374E), Color(0xFF20202C)),
                        listOf(Color(0xFF4B3B34), Color(0xFF24232B)),
                        listOf(Color(0xFF34445A), Color(0xFF1A202B)),
                        listOf(Color(0xFF493D54), Color(0xFF20212C))
                    )
                    val art = palettes[paletteIndex]
                    Box(
                        Modifier.weight(1f).height(122.dp).clip(RoundedCornerShape(21.dp))
                            .background(Brush.linearGradient(art))
                            .border(1.dp, Border, RoundedCornerShape(21.dp)).padding(15.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                            val centerX = size.width * if (index == 0) .82f else .72f
                            val centerY = size.height * .20f
                            drawCircle(Color.White.copy(alpha = .075f), size.minDimension * .54f, androidx.compose.ui.geometry.Offset(centerX, centerY))
                            drawCircle(Accent.copy(alpha = .10f), size.minDimension * .33f, androidx.compose.ui.geometry.Offset(centerX - 12f, centerY + 9f))
                            repeat(9) { bar ->
                                val h = size.height * (.12f + ((bar * 7 + paletteIndex * 3) % 9) * .035f)
                                drawRoundRect(
                                    color = Color.White.copy(alpha = .16f),
                                    topLeft = androidx.compose.ui.geometry.Offset(size.width * (.42f + bar * .055f), size.height * .60f - h / 2),
                                    size = androidx.compose.ui.geometry.Size(3.5f, h),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                                )
                            }
                        }
                        Column {
                            Text(genre.uppercase(), color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, letterSpacing = 1.1.sp)
                            Spacer(Modifier.height(3.dp))
                            Text("EXPLORE SOUND", color = Color.White.copy(alpha = .62f), style = MaterialTheme.typography.labelSmall, letterSpacing = .8.sp)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            Text("Streaming charts and provider catalogues are not enabled in this build. No chart positions or recommendations are fabricated.", color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    onQuery: (String) -> Unit,
    tracks: List<TrackEntity>,
    onPlay: (TrackEntity) -> Unit,
    onLike: (TrackEntity) -> Unit,
    onQueue: (TrackEntity) -> Unit,
    onPlayNext: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit
) {
    var resultType by rememberSaveable { mutableStateOf("All") }
    val searchContext = LocalContext.current
    val searchPrefs = remember { searchContext.getSharedPreferences("auralis_search", android.content.Context.MODE_PRIVATE) }
    var recentSearches by remember {
        mutableStateOf(runCatching {
            val saved = JSONArray(searchPrefs.getString("recent", "[]") ?: "[]")
            (0 until saved.length()).mapNotNull { saved.optString(it).takeIf(String::isNotBlank) }.take(8)
        }.getOrDefault(emptyList()))
    }
    fun rememberSearch(value: String) {
        val term = value.trim()
        if (term.isBlank()) return
        recentSearches = (listOf(term) + recentSearches.filterNot { it.equals(term, true) }).take(8)
        searchPrefs.edit().putString("recent", JSONArray(recentSearches).toString()).apply()
    }
    val artistGroups = remember(tracks) { tracks.groupBy { it.artist }.toList().sortedBy { it.first.lowercase() } }
    val albumGroups = remember(tracks) { tracks.groupBy { it.album to it.artist }.toList().sortedBy { it.first.first.lowercase() } }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
        Text("SEARCH", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text("What are you\nin the mood for?", color = TextPrimary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Songs, artists, albums…", color = Muted) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Accent) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    androidx.compose.material3.IconButton(onClick = { onQuery("") }) { Icon(Icons.Outlined.Close, "Clear", tint = Muted) }
                }
            },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { rememberSearch(query) }),
            singleLine = true,
            shape = RoundedCornerShape(18.dp)
        )
        if (query.isBlank() && recentSearches.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("RECENT SEARCHES", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = { recentSearches = emptyList(); searchPrefs.edit().remove("recent").apply() }) { Text("Clear", color = Accent) }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(recentSearches) { term ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(selected = false, onClick = { onQuery(term) }, label = { Text(term, maxLines = 1) })
                        IconButton(onClick = {
                            recentSearches = recentSearches.filterNot { it.equals(term, true) }
                            searchPrefs.edit().putString("recent", JSONArray(recentSearches).toString()).apply()
                        }, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.Close, "Remove recent search", tint = Muted, modifier = Modifier.size(15.dp)) }
                    }
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            items(listOf("All", "Songs", "Artists", "Albums")) { type ->
                FilterChip(selected = resultType == type, onClick = { resultType = type }, label = { Text(type) })
            }
        }
        Text("ON THIS DEVICE · ${tracks.size} MATCHES", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (tracks.isEmpty()) {
            EmptyState("No matches yet", "Search the local audio library or scan this device from Home or Library.")
        } else when (resultType) {
            "Artists" -> LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(artistGroups, key = { it.first }) { (artist, artistTracks) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(16.dp)).clickable { onPlay(artistTracks.first()) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(artistTracks.firstOrNull()?.artworkUri, Modifier.size(48.dp), seed = artist)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(artist, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("${artistTracks.size} matching songs", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                        Icon(Icons.Outlined.PlayArrow, null, tint = Accent)
                    }
                }
            }
            "Albums" -> LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(albumGroups, key = { "${it.first.first}_${it.first.second}" }) { (albumArtist, albumTracks) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(16.dp)).clickable { onPlay(albumTracks.first()) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(albumTracks.firstOrNull()?.artworkUri, Modifier.size(48.dp), seed = albumArtist.first)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(albumArtist.first, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("${albumArtist.second} · ${albumTracks.size} songs", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                        Icon(Icons.Outlined.PlayArrow, null, tint = Accent)
                    }
                }
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(tracks, key = { it.mediaId }) { track ->
                    TrackRow(track, onClick = { onPlay(track) }, onLike = { onLike(track) }, onQueue = { onQueue(track) }, onPlayNext = { onPlayNext(track) }, onAddToPlaylist = { onAddToPlaylist(track) })
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    viewModel: MainViewModel,
    tracks: List<TrackEntity>,
    liked: List<TrackEntity>,
    playlists: List<PlaylistEntity>,
    history: List<com.thandapanda.auralis.data.ListenHistoryEntity>,
    onScan: () -> Unit,
    scanning: Boolean,
    onCreatePlaylist: () -> Unit,
    onPlay: (TrackEntity) -> Unit,
    onPlayPlaylistTrack: (List<TrackEntity>, Int) -> Unit,
    onLike: (TrackEntity) -> Unit,
    onQueue: (TrackEntity) -> Unit,
    onPlayNext: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit
) {
    var section by rememberSaveable { mutableStateOf("Songs") }
    var gridView by rememberSaveable { mutableStateOf(false) }
    var sortMode by rememberSaveable { mutableStateOf("Name") }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var activePlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
    var activeCollectionTitle by remember { mutableStateOf<String?>(null) }
    var activeCollectionType by remember { mutableStateOf("Collection") }
    var activeCollectionTracks by remember { mutableStateOf<List<TrackEntity>>(emptyList()) }
    var renameTarget by remember { mutableStateOf<PlaylistEntity?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var exportPayload by remember { mutableStateOf("") }
    var importFeedback by remember { mutableStateOf<String?>(null) }
    val libraryContext = LocalContext.current
    val libraryScope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null && exportPayload.isNotBlank()) {
            libraryScope.launch(Dispatchers.IO) {
                val written = runCatching {
                    libraryContext.contentResolver.openOutputStream(uri)?.use { it.write(exportPayload.toByteArray(Charsets.UTF_8)) } ?: error("Could not open the selected destination")
                    true
                }.getOrDefault(false)
                withContext(Dispatchers.Main) { importFeedback = if (written) "Playlist exported successfully." else "Playlist export failed. Check the selected destination." }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            libraryScope.launch(Dispatchers.IO) {
                val feedback = runCatching {
                    val raw = libraryContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Unable to read this file")
                    val root = JSONObject(raw)
                    require(root.optString("format") == "auralis-playlist") { "This is not an Auralis playlist file." }
                    val name = root.optString("name", "Imported playlist").ifBlank { "Imported playlist" }
                    val rows = root.optJSONArray("tracks") ?: JSONArray()
                    val byId = tracks.associateBy { it.mediaId }
                    val bySignature = tracks.associateBy { listOf(it.title, it.artist, it.album).joinToString("|") { value -> value.trim().lowercase() } }
                    val matched = buildList {
                        for (index in 0 until rows.length()) {
                            val row = rows.optJSONObject(index) ?: continue
                            val idMatch = row.optLong("mediaId", Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }?.let(byId::get)
                            val signature = listOf(row.optString("title"), row.optString("artist"), row.optString("album")).joinToString("|") { it.trim().lowercase() }
                            (idMatch ?: bySignature[signature])?.let(::add)
                        }
                    }.distinctBy { it.mediaId }
                    if (matched.isNotEmpty()) withContext(Dispatchers.Main) { viewModel.createPlaylistWithTracks(name, matched) }
                    if (matched.isEmpty()) "No imported tracks matched your scanned local library. Scan your device first, then retry."
                    else "Imported ‘$name’ with ${matched.size} matching local tracks."
                }.getOrElse { "Import failed: ${it.message ?: "invalid playlist file"}" }
                withContext(Dispatchers.Main) { importFeedback = feedback }
            }
        }
    }
    val playlistFlow = remember(activePlaylist?.id) {
        activePlaylist?.let { viewModel.playlistTracks(it.id) } ?: flowOf(emptyList())
    }
    val activeTracks by playlistFlow.collectAsState(initial = emptyList())
    val artistGroups = remember(tracks) { tracks.groupBy { it.artist }.toList().sortedBy { it.first.lowercase() } }
    val albumGroups = remember(tracks) { tracks.groupBy { it.album to it.artist }.toList().sortedBy { it.first.first.lowercase() } }
    val recentlyAdded = remember(tracks) { tracks.sortedByDescending { it.dateAdded } }
    val sortedTracks = remember(tracks, sortMode) {
        when (sortMode) {
            "Recently added" -> tracks.sortedByDescending { it.dateAdded }
            "Artist" -> tracks.sortedWith(compareBy<TrackEntity, String>(String.CASE_INSENSITIVE_ORDER) { it.artist }.thenBy { it.title })
            "Album" -> tracks.sortedWith(compareBy<TrackEntity, String>(String.CASE_INSENSITIVE_ORDER) { it.album }.thenBy { it.title })
            else -> tracks.sortedBy { it.title.lowercase() }
        }
    }
    val recentlyPlayed = remember(history, tracks) {
        history.distinctBy { it.mediaId }.mapNotNull { event -> tracks.firstOrNull { it.mediaId == event.mediaId } }
    }
    val mostPlayed = remember(history, tracks) {
        history.groupingBy { it.mediaId }.eachCount().entries.sortedByDescending { it.value }
            .mapNotNull { row -> tracks.firstOrNull { it.mediaId == row.key } }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("YOUR LIBRARY", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(activePlaylist?.name ?: activeCollectionTitle ?: "Collection", color = TextPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            if (activePlaylist == null && activeCollectionTitle == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (section == "Playlists") {
                        IconButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/json")) }) { Icon(Icons.Outlined.FileDownload, "Import playlist", tint = Accent) }
                    }
                    IconButton(onClick = onCreatePlaylist) { Icon(Icons.Outlined.Add, "Create playlist", tint = Accent) }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activePlaylist != null) {
                        TextButton(onClick = {
                            val payload = JSONObject().apply {
                                put("format", "auralis-playlist")
                                put("version", 1)
                                put("name", activePlaylist?.name ?: "Playlist")
                                put("exportedAt", System.currentTimeMillis())
                                put("tracks", JSONArray().apply {
                                    activeTracks.forEach { track ->
                                        put(JSONObject().apply {
                                            put("mediaId", track.mediaId)
                                            put("title", track.title)
                                            put("artist", track.artist)
                                            put("album", track.album)
                                            put("durationMs", track.durationMs)
                                        })
                                    }
                                })
                            }
                            exportPayload = payload.toString(2)
                            exportLauncher.launch("${activePlaylist?.name?.replace(Regex("[^A-Za-z0-9 _-]"), "")?.take(40) ?: "Auralis playlist"}.json")
                        }) { Icon(Icons.Outlined.FileUpload, null, tint = Accent); Text("Export", color = Accent) }
                    }
                    TextButton(onClick = { activePlaylist = null; activeCollectionTitle = null; activeCollectionTracks = emptyList() }) { Text("Back", color = Accent) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (activePlaylist == null) {
            if (activeCollectionTitle != null) {
                Text("$activeCollectionType · ${activeCollectionTracks.size} tracks", color = Muted, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(9.dp))
                Button(onClick = { onPlayPlaylistTrack(activeCollectionTracks, 0) }, enabled = activeCollectionTracks.isNotEmpty(), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                    Icon(Icons.Outlined.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Play collection", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(activeCollectionTracks, key = { it.mediaId }) { track ->
                        TrackRow(track, onClick = { onPlayPlaylistTrack(activeCollectionTracks, activeCollectionTracks.indexOf(track).coerceAtLeast(0)) }, onLike = { onLike(track) }, onQueue = { onQueue(track) }, onPlayNext = { onPlayNext(track) }, onAddToPlaylist = { onAddToPlaylist(track) })
                    }
                }
            } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(listOf("Songs", "Recently added", "Recently played", "Most played", "Artists", "Albums", "Liked", "Playlists")) { name ->
                    FilterChip(
                        selected = section == name || activeCollectionTitle == name,
                        onClick = {
                            when (name) {
                                "Recently added" -> { activeCollectionTitle = name; activeCollectionType = "Smart collection"; activeCollectionTracks = recentlyAdded }
                                "Recently played" -> { activeCollectionTitle = name; activeCollectionType = "Smart collection"; activeCollectionTracks = recentlyPlayed }
                                "Most played" -> { activeCollectionTitle = name; activeCollectionType = "Smart collection"; activeCollectionTracks = mostPlayed }
                                else -> section = name
                            }
                        },
                        label = { Text(name) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            when (section) {
                "Songs" -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${tracks.size} tracks", color = Muted, style = MaterialTheme.typography.labelSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                TextButton(onClick = { sortMenuExpanded = true }) { Icon(Icons.Outlined.Sort, null, tint = Accent); Spacer(Modifier.width(4.dp)); Text(sortMode, color = Accent) }
                                DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                    listOf("Name", "Recently added", "Artist", "Album").forEach { mode ->
                                        DropdownMenuItem(text = { Text(mode) }, onClick = { sortMode = mode; sortMenuExpanded = false })
                                    }
                                }
                            }
                            IconButton(onClick = { gridView = !gridView }) {
                                Icon(if (gridView) Icons.Outlined.ViewList else Icons.Outlined.GridView, if (gridView) "List view" else "Grid view", tint = Accent)
                            }
                            TextButton(onClick = onScan, enabled = !scanning) { Text(if (scanning) "Scanning…" else "Rescan", color = Accent) }
                        }
                    }
                    if (tracks.isEmpty()) EmptyState("Your library is empty", "Scan this device to import audio files for local playback.")
                    else if (gridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            gridItems(sortedTracks, key = { it.mediaId }) { track ->
                                TrackGridCard(
                                    track = track,
                                    onClick = { onPlay(track) },
                                    onLike = { onLike(track) },
                                    onQueue = { onQueue(track) },
                                    onPlayNext = { onPlayNext(track) },
                                    onAddToPlaylist = { onAddToPlaylist(track) }
                                )
                            }
                        }
                    } else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(sortedTracks, key = { it.mediaId }) { track ->
                            TrackRow(track, onClick = { onPlay(track) }, onLike = { onLike(track) }, onQueue = { onQueue(track) }, onPlayNext = { onPlayNext(track) }, onAddToPlaylist = { onAddToPlaylist(track) })
                        }
                    }
                }
                "Artists" -> {
                    Text("${artistGroups.size} artists in your collection", color = Muted, style = MaterialTheme.typography.labelSmall)
                    if (artistGroups.isEmpty()) EmptyState("No artists yet", "Scan your device to build an artist index.")
                    else LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(artistGroups, key = { it.first }) { (artist, artistTracks) ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(17.dp)).clickable { activeCollectionTitle = artist; activeCollectionType = "Artist"; activeCollectionTracks = artistTracks }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Artwork(artistTracks.firstOrNull()?.artworkUri, Modifier.size(54.dp), seed = artist)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(artist, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${artistTracks.size} tracks · Open artist", color = Muted, style = MaterialTheme.typography.labelSmall)
                                }
                                Icon(Icons.Outlined.PlayArrow, null, tint = Accent)
                            }
                        }
                    }
                }
                "Albums" -> {
                    Text("${albumGroups.size} albums in your collection", color = Muted, style = MaterialTheme.typography.labelSmall)
                    if (albumGroups.isEmpty()) EmptyState("No albums yet", "Album collections appear after scanning local music.")
                    else LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(albumGroups, key = { "${it.first.first}_${it.first.second}" }) { (albumArtist, albumTracks) ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(17.dp)).clickable { activeCollectionTitle = albumArtist.first; activeCollectionType = "Album"; activeCollectionTracks = albumTracks }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Artwork(albumTracks.firstOrNull()?.artworkUri, Modifier.size(54.dp), seed = albumArtist.first)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(albumArtist.first, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${albumArtist.second} · ${albumTracks.size} tracks · Open album", color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Outlined.PlayArrow, null, tint = Accent)
                            }
                        }
                    }
                }
                "Liked" -> {
                    Text("${liked.size} saved tracks", color = Muted, style = MaterialTheme.typography.labelSmall)
                    if (liked.isEmpty()) EmptyState("Nothing saved yet", "Tap the heart on any track to keep it close.")
                    else LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(liked, key = { it.mediaId }) { track ->
                            TrackRow(track, onClick = { onPlay(track) }, onLike = { onLike(track) }, onQueue = { onQueue(track) }, onPlayNext = { onPlayNext(track) }, onAddToPlaylist = { onAddToPlaylist(track) })
                        }
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${playlists.size} playlists", color = Muted, style = MaterialTheme.typography.labelSmall)
                        TextButton(onClick = onCreatePlaylist) { Text("New playlist", color = Accent) }
                    }
                    if (playlists.isEmpty()) EmptyState("Make your first playlist", "Create collections for every mood, moment or journey.")
                    else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(playlists, key = { it.id }) { playlist ->
                            var playlistMenu by remember { mutableStateOf(false) }
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(16.dp)).clickable { activePlaylist = playlist }.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Artwork(null, Modifier.size(54.dp), seed = playlist.name)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(playlist.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Playlist · Tap to open", color = Muted, style = MaterialTheme.typography.labelSmall)
                                }
                                Box {
                                    IconButton(onClick = { playlistMenu = true }) { Icon(Icons.Outlined.MoreVert, "Playlist options", tint = Muted) }
                                    DropdownMenu(expanded = playlistMenu, onDismissRequest = { playlistMenu = false }) {
                                        DropdownMenuItem(text = { Text("Rename") }, onClick = { playlistMenu = false; renameTarget = playlist; renameValue = playlist.name })
                                        DropdownMenuItem(text = { Text("Delete") }, onClick = { playlistMenu = false; onDeletePlaylist(playlist.id) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        } else {
            Text("${activeTracks.size} tracks · ${activeTracks.sumOf { it.durationMs } / 60_000L} min", color = Muted, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { onPlayPlaylistTrack(activeTracks, 0) },
                    enabled = activeTracks.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
                    shape = RoundedCornerShape(14.dp)
                ) { Icon(Icons.Outlined.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Play playlist", fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = { onPlayPlaylistTrack(activeTracks.shuffled(), 0) }, enabled = activeTracks.isNotEmpty(), shape = RoundedCornerShape(14.dp)) { Text("Shuffle", color = TextPrimary) }
            }
            if (activeTracks.isEmpty()) EmptyState("This playlist is empty", "Use a track's menu to add music to this playlist.")
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(activeTracks, key = { it.mediaId }) { track ->
                    val trackIndex = activeTracks.indexOf(track)
                    TrackRow(
                        track,
                        onClick = { onPlayPlaylistTrack(activeTracks, trackIndex.coerceAtLeast(0)) },
                        onLike = { onLike(track) },
                        onQueue = { onQueue(track) },
                        onPlayNext = { onPlayNext(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                        onRemoveFromPlaylist = { activePlaylist?.let { viewModel.removeFromPlaylist(it.id, track.mediaId) } },
                        onMoveUp = { activePlaylist?.let { viewModel.movePlaylistTrack(it.id, track.mediaId, -1) } },
                        onMoveDown = { activePlaylist?.let { viewModel.movePlaylistTrack(it.id, track.mediaId, 1) } }
                    )
                }
            }
        }
    }
    if (renameTarget != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = PanelElevated,
            title = { Text("Rename playlist", color = TextPrimary) },
            text = {
                OutlinedTextField(value = renameValue, onValueChange = { renameValue = it }, singleLine = true, label = { Text("Playlist name") })
            },
            confirmButton = {
                TextButton(onClick = {
                    renameTarget?.let { onRenamePlaylist(it.id, renameValue) }
                    renameTarget = null
                }, enabled = renameValue.isNotBlank()) { Text("Save", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel", color = Muted) } }
        )
    }
    if (importFeedback != null) {
        AlertDialog(
            onDismissRequest = { importFeedback = null },
            containerColor = PanelElevated,
            title = { Text("Playlist transfer", color = TextPrimary) },
            text = { Text(importFeedback.orEmpty(), color = Muted) },
            confirmButton = { TextButton(onClick = { importFeedback = null }) { Text("Done", color = Accent) } }
        )
    }
}

@Composable
private fun ProfileScreen(
    userName: String,
    trackCount: Int,
    likedCount: Int,
    playlistCount: Int,
    onEditProfile: () -> Unit,
    onOpenPage: (FeaturePage) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("YOUR SPACE", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text("Your sound.\nYour space.", color = TextPrimary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Shape your sound, tune the player and understand your listening.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF536A48), Color(0xFF242D3B)))), contentAlignment = Alignment.Center) {
                        Text("A", color = Accent, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(userName, color = TextPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                        Text("Private · Local profile", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = onEditProfile) { Text("Edit", color = Accent) }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Tracks", trackCount.toString(), Modifier.weight(1f))
                StatCard("Liked", likedCount.toString(), Modifier.weight(1f))
                StatCard("Playlists", playlistCount.toString(), Modifier.weight(1f))
            }
        }
        item { SectionHeading("Playback & sound") }
        item {
            GlassCard {
                ProfileAction("Audio Lab", "Equalizer, bass enhancement and spatial audio", Icons.Outlined.Headphones) { onOpenPage(FeaturePage.AUDIO_LAB) }
                ProfileAction("Playback settings", "Shuffle, repeat, speed and sleep timer", Icons.Outlined.Tune) { onOpenPage(FeaturePage.SETTINGS) }
                ProfileAction("Listening insights", "Your actual play history and top tracks", Icons.Outlined.History) { onOpenPage(FeaturePage.STATISTICS) }
            }
        }
        item { SectionHeading("Your ecosystem") }
        item {
            GlassCard {
                ProfileAction("Integrations", "Music services, scrobbling and cloud", Icons.Outlined.MusicNote) { onOpenPage(FeaturePage.INTEGRATIONS) }
                ProfileAction("Offline & storage", "Local library and download information", Icons.Outlined.LibraryMusic) { onOpenPage(FeaturePage.DOWNLOADS) }
                ProfileAction("Extensions", "Future provider and appearance modules", Icons.Outlined.Add) { onOpenPage(FeaturePage.MODULES) }
            }
        }
        item { SectionHeading("App") }
        item {
            GlassCard {
                ProfileAction("Customisation", "Accent palettes, glass and motion preferences", Icons.Outlined.Favorite) { onOpenPage(FeaturePage.CUSTOMISATION) }
                ProfileAction("Privacy & security", "Local data and permission information", Icons.Outlined.Close) { onOpenPage(FeaturePage.PRIVACY) }
                ProfileAction("About Auralis", "Version, technology and project status", Icons.Outlined.Info) { onOpenPage(FeaturePage.ABOUT) }
            }
        }
    }
}

@Composable
private fun ProfileAction(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Accent.copy(alpha = .11f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        Icon(Icons.Outlined.MoreVert, null, tint = Muted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun TrackGridCard(
    track: TrackEntity,
    onClick: () -> Unit,
    onLike: () -> Unit,
    onQueue: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(Panel)
            .border(1.dp, Border, RoundedCornerShape(19.dp)).clickable(onClick = onClick).padding(10.dp)
    ) {
        Artwork(track.artworkUri, Modifier.fillMaxWidth().height(142.dp), seed = track.album, large = true)
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(track.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onLike, modifier = Modifier.size(34.dp)) {
                Icon(if (track.isLiked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, "Like", tint = if (track.isLiked) Accent else Muted, modifier = Modifier.size(17.dp))
            }
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) { Icon(Icons.Outlined.MoreVert, "More options", tint = Muted, modifier = Modifier.size(18.dp)) }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text("Play next") }, onClick = { menuExpanded = false; onPlayNext() })
                    DropdownMenuItem(text = { Text("Add to queue") }, onClick = { menuExpanded = false; onQueue() })
                    DropdownMenuItem(text = { Text("Add to playlist") }, onClick = { menuExpanded = false; onAddToPlaylist() })
                }
            }
        }
        Text(formatTime(track.durationMs), color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun TrackRow(
    track: TrackEntity,
    onClick: () -> Unit,
    onLike: () -> Unit,
    onQueue: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 7.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(track.artworkUri, Modifier.size(52.dp), seed = track.album)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${track.artist} · ${formatTime(track.durationMs)}", color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onLike, modifier = Modifier.size(38.dp)) {
            Icon(if (track.isLiked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, "Like", tint = if (track.isLiked) Accent else Muted, modifier = Modifier.size(19.dp))
        }
        Box {
            IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Outlined.MoreVert, "More options", tint = Muted, modifier = Modifier.size(19.dp)) }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(text = { Text("Play next") }, onClick = { menuExpanded = false; onPlayNext() })
                DropdownMenuItem(text = { Text("Add to queue") }, onClick = { menuExpanded = false; onQueue() })
                DropdownMenuItem(text = { Text("Add to playlist") }, onClick = { menuExpanded = false; onAddToPlaylist() })
                if (onMoveUp != null) DropdownMenuItem(text = { Text("Move earlier") }, onClick = { menuExpanded = false; onMoveUp() })
                if (onMoveDown != null) DropdownMenuItem(text = { Text("Move later") }, onClick = { menuExpanded = false; onMoveDown() })
                if (onRemoveFromPlaylist != null) DropdownMenuItem(text = { Text("Remove from playlist") }, onClick = { menuExpanded = false; onRemoveFromPlaylist() })
            }
        }
    }
}

@Composable
private fun MiniPlayer(snapshot: PlayerSnapshot, onOpen: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit) {
    val artworkTint = rememberArtworkTint(snapshot.artworkUri, snapshot.album)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(Brush.linearGradient(listOf(artworkTint.copy(alpha = .34f), Color(0xF0181D27), Color(0xF0181D27))))
            .border(1.dp, Border, RoundedCornerShape(19.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Artwork(snapshot.artworkUri, Modifier.size(42.dp), seed = snapshot.album)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(snapshot.title.orEmpty(), color = TextPrimary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(snapshot.artist, color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggle, modifier = Modifier.size(38.dp)) {
                Icon(if (snapshot.playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, if (snapshot.playing) "Pause" else "Play", tint = Accent)
            }
            IconButton(onClick = onNext, modifier = Modifier.size(38.dp)) { Icon(Icons.Outlined.SkipNext, "Next", tint = TextPrimary) }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = if (snapshot.duration > 0) (snapshot.position.toFloat() / snapshot.duration).coerceIn(0f, 1f) else 0f,
            modifier = Modifier.fillMaxWidth().height(2.dp).clip(CircleShape),
            color = Accent,
            trackColor = Color.White.copy(alpha = .12f)
        )
    }
}

@Composable
private fun PlayerPanel(
    player: Player?,
    snapshot: PlayerSnapshot,
    isLiked: Boolean,
    onLike: () -> Unit,
    onQueue: () -> Unit,
    onLyrics: () -> Unit
) {
    val playerContext = LocalContext.current
    val playbackPrefs = remember { playerContext.getSharedPreferences("auralis_player_settings", android.content.Context.MODE_PRIVATE) }
    val artworkTint = rememberArtworkTint(snapshot.artworkUri, snapshot.album)
    Column(
        Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(artworkTint.copy(alpha = .34f), Panel, Ink))).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("NOW PLAYING", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Artwork(snapshot.artworkUri, Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(290.dp), seed = snapshot.album, large = true)
        Spacer(Modifier.height(25.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(snapshot.title ?: "Nothing playing", color = TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(snapshot.artist.ifBlank { "Choose a track from your library" }, color = Muted, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (snapshot.album.isNotBlank()) Text(snapshot.album, color = Muted.copy(alpha = .72f), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onLike, enabled = snapshot.currentMediaId != null) {
                Icon(if (isLiked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, if (isLiked) "Unlike track" else "Like track", tint = if (isLiked) Accent else Muted)
            }
        }
        Spacer(Modifier.height(18.dp))
        Slider(
            value = if (snapshot.duration > 0) (snapshot.position.toFloat() / snapshot.duration).coerceIn(0f, 1f) else 0f,
            onValueChange = { fraction -> if (snapshot.duration > 0) player?.seekTo((fraction * snapshot.duration).toLong()) },
            enabled = snapshot.duration > 0
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(snapshot.position), color = Muted, style = MaterialTheme.typography.labelSmall)
            Text(formatTime(snapshot.duration), color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                val next = !(player?.shuffleModeEnabled ?: false)
                player?.shuffleModeEnabled = next
                playbackPrefs.edit().putBoolean("shuffle", next).apply()
            }) {
                Icon(Icons.Outlined.Shuffle, "Toggle shuffle", tint = if (player?.shuffleModeEnabled == true) Accent else Muted)
            }
            IconButton(onClick = {
                val next = when (player?.repeatMode) {
                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                    else -> Player.REPEAT_MODE_OFF
                }
                player?.repeatMode = next
                playbackPrefs.edit().putInt("repeat", next).apply()
            }) {
                Icon(Icons.Outlined.Repeat, "Cycle repeat mode", tint = if (player?.repeatMode != Player.REPEAT_MODE_OFF) Accent else Muted)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { player?.seekToPreviousMediaItem() }, modifier = Modifier.size(58.dp)) { Icon(Icons.Outlined.SkipPrevious, "Previous", tint = TextPrimary, modifier = Modifier.size(32.dp)) }
            Spacer(Modifier.width(20.dp))
            Box(Modifier.size(68.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
                IconButton(onClick = { if (player?.isPlaying == true) player.pause() else player?.play() }, modifier = Modifier.fillMaxSize()) {
                    Icon(if (snapshot.playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, "Play or pause", tint = Ink, modifier = Modifier.size(37.dp))
                }
            }
            Spacer(Modifier.width(20.dp))
            IconButton(onClick = { player?.seekToNextMediaItem() }, modifier = Modifier.size(58.dp)) { Icon(Icons.Outlined.SkipNext, "Next", tint = TextPrimary, modifier = Modifier.size(32.dp)) }
        }
        var playerVolume by remember(player) { mutableStateOf((player?.volume ?: playbackPrefs.getFloat("volume", 1f)).coerceIn(0f, 1f)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Headphones, null, tint = Muted, modifier = Modifier.size(18.dp))
            Slider(value = playerVolume, onValueChange = {
                playerVolume = it
                player?.volume = it
                playbackPrefs.edit().putFloat("volume", it).apply()
            }, modifier = Modifier.weight(1f))
            Text("${(playerVolume * 100).toInt()}%", color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = onQueue) { Icon(Icons.Outlined.QueueMusic, null, tint = Accent); Spacer(Modifier.width(6.dp)); Text("Queue", color = TextPrimary) }
            TextButton(onClick = onLyrics) { Icon(Icons.Outlined.MusicNote, null, tint = Accent); Spacer(Modifier.width(6.dp)); Text("Lyrics", color = TextPrimary) }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun QueuePanel(
    player: Player?,
    snapshot: PlayerSnapshot,
    tracks: List<TrackEntity>,
    onSaveQueue: (String) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveName by remember { mutableStateOf("Queue mix") }
    val localQueueCount = (0 until (player?.mediaItemCount ?: 0)).count { index ->
        player?.getMediaItemAt(index)?.mediaId?.toLongOrNull()?.let { id -> tracks.any { it.mediaId == id } } == true
    }
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("UP NEXT", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text("Queue", color = TextPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showSaveDialog = true }, enabled = localQueueCount > 0) { Text("Save mix", color = Accent) }
                TextButton(onClick = { player?.clearMediaItems() }, enabled = (player?.mediaItemCount ?: 0) > 0) { Text("Clear", color = Color(0xFFFF9E9E)) }
            }
        }
        if (localQueueCount > 0) {
            Text("$localQueueCount local tracks can be saved to a new playlist.", color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(14.dp))
        if (player == null || player.mediaItemCount == 0) {
            EmptyState("The queue is empty", "Start a track from your library to see it here.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), contentPadding = PaddingValues(bottom = 22.dp)) {
                items(player.mediaItemCount) { index ->
                    val item = player.getMediaItemAt(index)
                    val current = index == player.currentMediaItemIndex
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (current) Accent.copy(alpha = .09f) else Color.Transparent).clickable { player.seekTo(index, 0L) }.padding(vertical = 8.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${index + 1}", color = if (current) Accent else Muted, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                        Column(Modifier.weight(1f)) {
                            Text(item.mediaMetadata.title?.toString() ?: "Unknown track", color = if (current) Accent else TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.mediaMetadata.artist?.toString() ?: "Unknown artist", color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        if (current) Text("PLAYING", color = Accent, style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { if (index > 0) player.moveMediaItem(index, index - 1) }, enabled = index > 0, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.KeyboardArrowUp, "Move up", tint = Muted) }
                        IconButton(onClick = { if (index < player.mediaItemCount - 1) player.moveMediaItem(index, index + 1) }, enabled = index < player.mediaItemCount - 1, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.KeyboardArrowDown, "Move down", tint = Muted) }
                        IconButton(onClick = { player.removeMediaItem(index) }, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.Close, "Remove from queue", tint = Muted) }
                    }
                }
            }
        }
    }
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = PanelElevated,
            title = { Text("Save queue as playlist", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = saveName,
                    onValueChange = { saveName = it },
                    label = { Text("Playlist name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveQueue(saveName.trim())
                    showSaveDialog = false
                }, enabled = saveName.isNotBlank() && localQueueCount > 0) { Text("Save", color = Accent) }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = Muted) } }
        )
    }
}

@Composable
private fun LyricsPanel(snapshot: PlayerSnapshot) {
    val repository = remember { com.thandapanda.auralis.lyrics.LyricsRepository() }
    var result by remember(snapshot.title, snapshot.artist) { mutableStateOf<com.thandapanda.auralis.lyrics.LyricsResult?>(null) }
    var loading by remember(snapshot.title, snapshot.artist) { mutableStateOf(false) }
    var error by remember(snapshot.title, snapshot.artist) { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    var offsetMs by remember(snapshot.title, snapshot.artist) { mutableStateOf(0f) }

    LaunchedEffect(snapshot.title, snapshot.artist) {
        val title = snapshot.title
        if (title.isNullOrBlank()) return@LaunchedEffect
        loading = true
        error = null
        try {
            result = repository.findLyrics(title, snapshot.artist)
            if (result == null) error = "No lyrics were found for this track."
        } catch (_: Exception) {
            error = "Lyrics could not be loaded. Check your connection and try again."
        } finally {
            loading = false
        }
    }

    val activeIndex = result?.synced?.indexOfLast { it.timeMs <= (snapshot.position + offsetMs.toLong()).coerceAtLeast(0L) } ?: -1
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0) listState.animateScrollToItem(activeIndex)
    }

    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text("LYRICS", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(snapshot.title ?: "No track selected", color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(snapshot.artist, color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(18.dp))
        when {
            loading -> Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Accent) }
            result?.synced?.isNotEmpty() == true -> LazyColumn(state = listState, modifier = Modifier.height(420.dp), contentPadding = PaddingValues(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                items(result!!.synced.size) { index ->
                    val line = result!!.synced[index]
                    Text(
                        line.text.ifBlank { "♪" },
                        color = if (index == activeIndex) Accent else TextPrimary.copy(alpha = .48f),
                        style = if (index == activeIndex) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                        fontWeight = if (index == activeIndex) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
            result?.plain != null -> LazyColumn(modifier = Modifier.height(420.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
                item { Text(result!!.plain!!, color = TextPrimary, style = MaterialTheme.typography.titleMedium, lineHeight = 30.sp) }
            }
            else -> EmptyState(if (loading) "Loading lyrics" else "Lyrics unavailable", error ?: "Lyrics are retrieved from LRCLIB when a match is available.")
        }
        Spacer(Modifier.height(12.dp))
        Text("Sync offset · ${offsetMs.toInt()} ms", color = Muted, style = MaterialTheme.typography.labelSmall)
        Slider(value = offsetMs, onValueChange = { offsetMs = it }, valueRange = -5_000f..5_000f)
        Text("Lyrics source: LRCLIB · Manual offset is local to this view. Translation and source switching require additional providers.", color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun rememberArtworkTint(artworkUri: String?, seed: String): Color {
    val context = LocalContext.current
    val fallback = listOf(Color(0xFF465B4A), Color(0xFF51445F), Color(0xFF4C555C), Color(0xFF5A493E))[seed.hashCode().ushr(1) % 4]
    val tint by produceState(initialValue = fallback, key1 = artworkUri, key2 = seed) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (artworkUri.isNullOrBlank()) return@runCatching fallback
                val bitmap = cachedArtwork(context, Uri.parse(artworkUri), 48) ?: return@runCatching fallback
                var red = 0L; var green = 0L; var blue = 0L; var count = 0L
                for (x in 0 until bitmap.width) {
                    for (y in 0 until bitmap.height) {
                        val pixel = bitmap.getPixel(x, y)
                        val r = android.graphics.Color.red(pixel)
                        val g = android.graphics.Color.green(pixel)
                        val b = android.graphics.Color.blue(pixel)
                        val luminance = (r * .2126 + g * .7152 + b * .0722).toInt()
                        if (luminance > 22 && luminance < 238) {
                            red += r; green += g; blue += b; count++
                        }
                    }
                }
                if (count == 0L) fallback else Color(red.toFloat() / count / 255f, green.toFloat() / count / 255f, blue.toFloat() / count / 255f)
            }.getOrDefault(fallback)
        }
    }
    return tint
}

private fun decodeArtwork(context: android.content.Context, uri: Uri, targetSize: Int): android.graphics.Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val boundsStream = context.contentResolver.openInputStream(uri) ?: return null
    boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > targetSize * 2 || bounds.outHeight / sample > targetSize * 2) sample *= 2
    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
    }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

private object ArtworkMemoryCache {
    private val cache = object : LruCache<String, android.graphics.Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: android.graphics.Bitmap): Int =
            (value.allocationByteCount / 1024).coerceAtLeast(1)
    }

    fun get(key: String): android.graphics.Bitmap? = cache.get(key)
    fun put(key: String, bitmap: android.graphics.Bitmap) { cache.put(key, bitmap) }
}

private fun cachedArtwork(context: android.content.Context, uri: Uri, targetSize: Int): android.graphics.Bitmap? {
    val key = "$uri#$targetSize"
    ArtworkMemoryCache.get(key)?.let { return it }
    val bitmap = decodeArtwork(context, uri, targetSize) ?: return null
    ArtworkMemoryCache.put(key, bitmap)
    return bitmap
}

@Composable
private fun Artwork(artworkUri: String?, modifier: Modifier = Modifier, seed: String = "Auralis", large: Boolean = false) {
    val context = LocalContext.current
    val image by produceState<ImageBitmap?>(initialValue = null, key1 = artworkUri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (artworkUri.isNullOrBlank()) null
                else cachedArtwork(context, Uri.parse(artworkUri), 720)?.asImageBitmap()
            }.getOrNull()
        }
    }
    val palettes = listOf(
        listOf(Color(0xFF465B4A), Color(0xFF202936)),
        listOf(Color(0xFF51445F), Color(0xFF252638)),
        listOf(Color(0xFF4C555C), Color(0xFF1C2428)),
        listOf(Color(0xFF5A493E), Color(0xFF262531))
    )
    val palette = palettes[(seed.hashCode().ushr(1) % palettes.size)]
    Box(
        modifier.clip(RoundedCornerShape(if (large) 28.dp else 14.dp))
            .background(Brush.linearGradient(palette))
            .border(1.dp, Border.copy(alpha = .7f), RoundedCornerShape(if (large) 28.dp else 14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (image != null) {
            androidx.compose.foundation.Image(image!!, contentDescription = "Album artwork", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val smallest = size.minDimension
                drawCircle(Color.White.copy(alpha = .10f), smallest * .62f, androidx.compose.ui.geometry.Offset(size.width * .78f, size.height * .18f))
                drawCircle(Accent.copy(alpha = .12f), smallest * .43f, androidx.compose.ui.geometry.Offset(size.width * .18f, size.height * .82f))
                repeat(7) { index ->
                    val radius = smallest * (.12f + index * .065f)
                    drawCircle(Color.White.copy(alpha = .045f), radius, androidx.compose.ui.geometry.Offset(size.width * .50f, size.height * .50f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (large) 1.6f else .8f))
                }
            }
            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.White.copy(alpha = .11f), Color.Transparent))), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.MusicNote, null, tint = Color.White.copy(alpha = .72f), modifier = Modifier.size(if (large) 76.dp else 24.dp))
            }
        }
    }
}

@Composable
internal fun GlassCard(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF20252F).copy(alpha = .45f + GlassAlpha * .45f), Color(0xFF13171F).copy(alpha = .50f + GlassAlpha * .44f))))
            .border(1.dp, Border, RoundedCornerShape(23.dp))
            .padding(17.dp)
    ) { content() }
}

@Composable
private fun SectionHeading(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action, color = Accent, style = MaterialTheme.typography.labelMedium) }
    }
}

@Composable
private fun FeatureTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(19.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(19.dp)).padding(14.dp)) {
        Icon(icon, null, tint = Accent)
        Spacer(Modifier.height(12.dp))
        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
internal fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(17.dp)).padding(13.dp)) {
        Text(value, color = Accent, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EmptyState(title: String, description: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(PanelElevated), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.MusicNote, null, tint = Accent, modifier = Modifier.size(25.dp))
        }
        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Text(description, color = Muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
