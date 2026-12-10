package com.jessedev.munoxtv

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

// Adapted from Muno X Android's shared ExoPlayer and texture-backed player view.
@androidx.annotation.OptIn(UnstableApi::class)
internal class LivePlayback(context: Context) : Player.Listener {
    private val http = DefaultHttpDataSource.Factory().setUserAgent("MunoX-Player/1.0")
    private val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(2_500, 30_000, 150, 500)
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()
    private val audio = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .build()

    val engine = ExoPlayer.Builder(context)
        .setAudioAttributes(audio, true)
        .setHandleAudioBecomingNoisy(true)
        .setLoadControl(loadControl)
        .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(context, http)))
        .build().apply { repeatMode = Player.REPEAT_MODE_OFF }

    var buffering by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set
    var readyToPlay by mutableStateOf(false)
        private set
    private var resumePlayback = false

    init { engine.addListener(this) }

    fun open(channel: Channel, autoplay: Boolean) {
        error = false
        buffering = true
        val uri = Uri.parse(channel.url)
        val media = MediaItem.Builder().setUri(uri)
        when {
            uri.path.orEmpty().contains(".m3u8", ignoreCase = true) -> media.setMimeType(MimeTypes.APPLICATION_M3U8)
            uri.path.orEmpty().endsWith(".mpd", ignoreCase = true) -> media.setMimeType(MimeTypes.APPLICATION_MPD)
        }
        engine.setMediaItem(media.build())
        engine.prepare()
        engine.playWhenReady = autoplay
    }

    override fun onPlaybackStateChanged(state: Int) {
        buffering = state == Player.STATE_BUFFERING
    }

    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
        readyToPlay = playWhenReady
    }

    override fun onPlayerError(exception: PlaybackException) {
        error = true
        buffering = false
    }

    fun suspend() {
        resumePlayback = engine.playWhenReady
        engine.pause()
    }

    fun resume() {
        if (resumePlayback) engine.play()
        resumePlayback = false
    }

    fun release() = engine.release()
}

@Composable
@androidx.annotation.OptIn(UnstableApi::class)
internal fun LiveScreen(
    channel: Channel,
    categoryChannels: List<Channel>,
    favorite: Boolean,
    fullscreen: Boolean,
    autoplay: Boolean,
    keepOn: Boolean,
    onPlayback: (LivePlayback?) -> Unit,
    onFullscreen: (Boolean) -> Unit,
    onFavorite: () -> Unit,
    onOpen: (Channel) -> Unit,
    onBack: () -> Unit
) {
    val activity = LocalContext.current as Activity
    val playback = remember(activity) { LivePlayback(activity) }
    var mutedAudio by remember { mutableStateOf(false) }
    var zoom by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var controlsRevision by remember { mutableIntStateOf(0) }
    var channelMenu by remember { mutableStateOf(false) }
    DisposableEffect(playback, keepOn) {
        onPlayback(playback)
        if (keepOn) activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            onPlayback(null)
            playback.release()
        }
    }
    LaunchedEffect(channel.id) {
        showControls = true
        controlsRevision++
        playback.open(channel, autoplay)
    }
    LaunchedEffect(fullscreen, showControls, controlsRevision, playback.readyToPlay, channelMenu) {
        if (fullscreen && showControls && playback.readyToPlay && !channelMenu) {
            delay(3_500)
            showControls = false
        }
    }
    DisposableEffect(fullscreen) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        if (fullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (fullscreen) {
                controller.show(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    Column(Modifier.fillMaxSize().background(ink).then(if (fullscreen) Modifier else Modifier.safeDrawingPadding())) {
        if (!fullscreen) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                Text(channel.name, style = MaterialTheme.typography.titleLarge)
            }
        }
        Box(if (fullscreen) Modifier.fillMaxSize().background(Color.Black) else Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)) {
            AndroidView(
                factory = { context ->
                    (LayoutInflater.from(context).inflate(R.layout.live_player, null) as PlayerView).apply { player = playback.engine }
                },
                update = { it.resizeMode = if (zoom) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT },
                onRelease = { it.player = null },
                modifier = Modifier.matchParentSize()
            )
            Box(Modifier.matchParentSize().clickable { showControls = !showControls })
            if (playback.buffering) CircularProgressIndicator(Modifier.align(Alignment.Center), color = yellow)
            if (playback.error) {
                Column(
                    Modifier.align(Alignment.Center).background(Color.Black).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Stream unavailable", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { playback.open(channel, true) }) { Text("Retry") }
                    TextButton(onClick = { channelMenu = true }) { Text("Choose another channel") }
                }
            } else if (showControls || !fullscreen || !playback.readyToPlay) {
                Row(
                    Modifier.align(Alignment.TopStart).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (fullscreen) {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Exit fullscreen") }
                        Text(channel.name, Modifier.weight(1f))
                    } else Spacer(Modifier.weight(1f))
                    Text(if (playback.buffering) "CONNECTING" else "● LIVE", color = yellow, style = MaterialTheme.typography.labelLarge)
                }
                if (!playback.buffering) {
                    FilledTonalIconButton(onClick = {
                        controlsRevision++
                        if (playback.readyToPlay) playback.engine.pause() else playback.engine.play()
                    }, modifier = Modifier.align(Alignment.Center).size(54.dp)) {
                        Icon(if (playback.readyToPlay) Icons.Default.Pause else Icons.Default.PlayArrow, if (playback.readyToPlay) "Pause" else "Play")
                    }
                }
                Row(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        mutedAudio = !mutedAudio
                        playback.engine.volume = if (mutedAudio) 0f else 1f
                        controlsRevision++
                    }) { Icon(if (mutedAudio) Icons.Default.VolumeOff else Icons.Default.VolumeUp, if (mutedAudio) "Unmute" else "Mute") }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { channelMenu = true }) { Text("Channels") }
                    if (fullscreen) IconButton(onClick = { zoom = !zoom; controlsRevision++ }) { Icon(Icons.Default.AspectRatio, if (zoom) "Fit picture" else "Fill screen") }
                    IconButton(onClick = { showControls = true; onFullscreen(!fullscreen) }) {
                        Icon(if (fullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen, if (fullscreen) "Exit fullscreen" else "Fullscreen")
                    }
                }
            }
        }
        if (!fullscreen) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChannelLogo(channel, Modifier.size(68.dp, 50.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(channel.name, style = MaterialTheme.typography.titleLarge)
                            Text(channel.subtitle, color = muted)
                        }
                        IconButton(onClick = onFavorite) { Icon(if (favorite) Icons.Filled.Star else Icons.Outlined.StarBorder, if (favorite) "Remove favorite" else "Add favorite", tint = yellow) }
                    }
                }
                item { Text("More channels", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
                items(categoryChannels.filterNot { it.id == channel.id }, key = Channel::id) { ChannelRow(it, onOpen) }
            }
        }
    }
    if (channelMenu) {
        AlertDialog(
            onDismissRequest = { channelMenu = false }, title = { Text("Channels") },
            text = {
                LazyColumn(Modifier.heightIn(max = if (fullscreen) 160.dp else 400.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categoryChannels, key = Channel::id) { item ->
                        ChannelRow(item, { channelMenu = false; if (item.id == channel.id) playback.open(channel, true) else onOpen(item) })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { channelMenu = false }) { Text("Close") } }
        )
    }
}
