package com.jessedev.munoxtv

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import java.util.Locale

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
    var playing by mutableStateOf(false)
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

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        playing = isPlaying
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

private enum class VideoScale(val label: String, val resizeMode: Int, val icon: ImageVector) {
    Fit("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT, Icons.Rounded.FitScreen),
    Crop("Crop", AspectRatioFrameLayout.RESIZE_MODE_ZOOM, Icons.Rounded.CropFree),
    Stretch("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL, Icons.Rounded.AspectRatio);

    fun next() = entries[(ordinal + 1) % entries.size]
}

private data class Timeline(
    val position: Long = 0,
    val buffered: Long = 0,
    val duration: Long = 0,
    val livePosition: Long = 0
) {
    val seekable get() = duration > 0
    val atLiveEdge get() = !seekable || position >= livePosition - 3_000L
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
    val engine = playback.engine
    var scale by remember { mutableStateOf(VideoScale.Fit) }
    var speed by remember { mutableFloatStateOf(1f) }
    var landscape by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }
    var interaction by remember { mutableIntStateOf(0) }
    var channelMenu by remember { mutableStateOf(false) }
    var speedMenu by remember { mutableStateOf(false) }
    var holding by remember { mutableStateOf(false) }
    var scrubbing by remember { mutableStateOf(false) }
    var scaleNotice by remember { mutableStateOf<String?>(null) }
    var seekNotice by remember { mutableIntStateOf(0) }
    var seekRevision by remember { mutableIntStateOf(0) }
    var scaleRevision by remember { mutableIntStateOf(0) }
    var timeline by remember(channel.id) { mutableStateOf(Timeline()) }

    fun showOverlay() {
        showControls = true
        interaction++
    }
    fun jump(seconds: Int) {
        if (!engine.isCurrentMediaItemSeekable || !timeline.seekable) return
        engine.seekTo((engine.currentPosition + seconds * 1_000L).coerceIn(0L, timeline.duration))
        seekNotice = if (seekNotice * seconds > 0) seekNotice + seconds else seconds
        seekRevision++
        showOverlay()
    }
    fun retry() {
        showOverlay()
        playback.open(channel, true)
    }

    DisposableEffect(playback) {
        onPlayback(playback)
        onDispose {
            onPlayback(null)
            playback.release()
        }
    }
    DisposableEffect(keepOn, fullscreen) {
        if (keepOn || fullscreen) activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
    LaunchedEffect(channel.id) {
        showOverlay()
        seekNotice = 0
        speed = 1f
        engine.setPlaybackSpeed(speed)
        playback.open(channel, autoplay)
        val mediaWindow = androidx.media3.common.Timeline.Window()
        while (true) {
            val duration = engine.duration
            val window = engine.currentTimeline
            timeline = if (engine.isCurrentMediaItemSeekable && duration > 0 && !window.isEmpty) {
                val defaultPosition = window.getWindow(engine.currentMediaItemIndex, mediaWindow).defaultPositionMs
                Timeline(engine.currentPosition, engine.bufferedPosition, duration, defaultPosition.takeIf { it >= 0 } ?: duration)
            } else Timeline()
            delay(250)
        }
    }
    LaunchedEffect(showControls, playback.playing, speedMenu, channelMenu, holding, scrubbing, interaction) {
        if (showControls && playback.playing && !speedMenu && !channelMenu && !holding && !scrubbing) {
            delay(3_000)
            showControls = false
        }
    }
    LaunchedEffect(seekRevision) {
        if (seekRevision > 0) {
            delay(1_200)
            seekNotice = 0
        }
    }
    LaunchedEffect(scaleRevision) {
        if (scaleRevision > 0) {
            delay(1_200)
            scaleNotice = null
        }
    }
    LaunchedEffect(fullscreen, landscape) {
        if (fullscreen) activity.requestedOrientation = if (landscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    DisposableEffect(fullscreen) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        if (fullscreen) {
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
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                Text(channel.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box(if (fullscreen) Modifier.fillMaxSize().background(Color.Black) else Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)) {
            AndroidView(
                factory = { context ->
                    (LayoutInflater.from(context).inflate(R.layout.live_player, null) as PlayerView).apply { player = engine }
                },
                update = { it.resizeMode = scale.resizeMode },
                onRelease = { it.player = null },
                modifier = Modifier.matchParentSize()
            )
            if (playback.error) {
                Column(
                    Modifier.align(Alignment.Center).background(Color.Black).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Stream unavailable", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = ::retry) { Text("Retry") }
                    TextButton(onClick = { channelMenu = true }) { Text("Choose another channel") }
                }
            } else {
                val latestControls by rememberUpdatedState(showControls)
                val latestSpeed by rememberUpdatedState(speed)
                val latestSeekable by rememberUpdatedState(timeline.seekable)
                Box(
                    Modifier.matchParentSize().pointerInput(playback, channel.id) {
                        detectTapGestures(
                            onTap = { if (latestControls) showControls = false else showOverlay() },
                            onDoubleTap = { point ->
                                if (latestSeekable) jump(if (point.x < size.width / 2f) -10 else 10)
                                else showOverlay()
                            },
                            onLongPress = {},
                            onPress = {
                                val released = kotlinx.coroutines.withTimeoutOrNull(250) { tryAwaitRelease() }
                                if (released == null && !latestControls && latestSeekable && playback.playing) {
                                    holding = true
                                    engine.setPlaybackSpeed(2f)
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        engine.setPlaybackSpeed(latestSpeed)
                                        holding = false
                                    }
                                }
                            }
                        )
                    }
                )
                if (holding) PlayerBadge("2X Speed", Modifier.align(Alignment.TopCenter).padding(top = 20.dp))
                if (!holding && scaleNotice != null) {
                    PlayerBadge(scaleNotice.orEmpty(), Modifier.align(Alignment.TopCenter).padding(top = 62.dp))
                }
                if (!holding && seekNotice != 0) {
                    val notice = if (seekNotice > 0) "+${seekNotice}s" else "${seekNotice}s"
                    PlayerBadge(notice, Modifier.align(Alignment.Center).offset(y = if (fullscreen) (-72).dp else (-39).dp))
                }
                PlayerOverlay(showControls && !holding, Modifier.matchParentSize()) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.50f))) {
                        Row(
                            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                                .windowInsetsPadding(if (fullscreen) WindowInsets.displayCutout else WindowInsets(0, 0, 0, 0))
                                .padding(horizontal = if (fullscreen) 16.dp else 6.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (fullscreen) {
                                Control(Icons.Rounded.ArrowBack, "Exit fullscreen", onBack)
                                Text(channel.name, Modifier.weight(1f).padding(start = 4.dp), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            } else Spacer(Modifier.weight(1f))
                            Control(scale.icon, "Screen fit: ${scale.label}", {
                                scale = scale.next()
                                scaleNotice = scale.label
                                scaleRevision++
                                showOverlay()
                            }, scale != VideoScale.Fit)
                            if (fullscreen) Control(Icons.Rounded.ScreenRotation, "Rotate screen", {
                                landscape = !landscape
                                showOverlay()
                            }, landscape)
                            Control(Icons.Rounded.VolumeUp, "Device volume", {
                                activity.getSystemService(AudioManager::class.java)?.adjustStreamVolume(
                                    AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI
                                )
                                showOverlay()
                            })
                            if (timeline.seekable) {
                                Box {
                                    Control(Icons.Rounded.Speed, "Playback speed", { speedMenu = !speedMenu; showOverlay() }, speed != 1f)
                                    DropdownMenu(expanded = speedMenu, onDismissRequest = { speedMenu = false; showOverlay() }) {
                                        listOf(0.5f, 1f, 1.5f, 2f).forEach { rate ->
                                            DropdownMenuItem(
                                                text = { Text(if (rate == 1f) "1.0x (Normal)" else "${rate}x", color = if (speed == rate) yellow else Color.White) },
                                                onClick = {
                                                    speed = rate
                                                    engine.setPlaybackSpeed(rate)
                                                    speedMenu = false
                                                    showOverlay()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.spacedBy(if (fullscreen) 36.dp else 22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (timeline.seekable) Control(Icons.Rounded.Replay10, "Rewind 10 seconds", { jump(-10) }, size = if (fullscreen) 54.dp else 44.dp)
                            val toggle = if (playback.readyToPlay) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                            val label = if (playback.readyToPlay) "Pause" else "Play"
                            val togglePlayback = {
                                if (playback.readyToPlay) engine.pause() else engine.play()
                                showOverlay()
                            }
                            val buttonSize = if (fullscreen) 76.dp else 52.dp
                            if (playback.buffering) {
                                IconButton(onClick = togglePlayback, modifier = Modifier.size(buttonSize).background(yellow, CircleShape)) {
                                    CircularProgressIndicator(Modifier.size(30.dp), color = Color.Black, strokeWidth = 3.dp)
                                }
                            } else Control(toggle, label, togglePlayback, selected = true, size = buttonSize, iconSize = if (fullscreen) 46.dp else 34.dp)
                            if (timeline.seekable) Control(Icons.Rounded.Forward10, "Forward 10 seconds", { jump(10) }, size = if (fullscreen) 54.dp else 44.dp)
                        }
                        Row(
                            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
                                .padding(horizontal = if (fullscreen) 12.dp else 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (timeline.seekable) {
                                LiveProgress(timeline, Modifier.weight(1f), { scrubbing = it; showOverlay() }) { position ->
                                    if (engine.isCurrentMediaItemSeekable) engine.seekTo(position)
                                }
                            } else Spacer(Modifier.weight(1f))
                            TextButton(
                                onClick = { if (timeline.seekable) engine.seekToDefaultPosition(); showOverlay() },
                                enabled = timeline.seekable && !timeline.atLiveEdge,
                                colors = ButtonDefaults.textButtonColors(disabledContentColor = yellow)
                            ) { Text(if (timeline.atLiveEdge) "● LIVE" else "Go live", maxLines = 1) }
                            Control(Icons.Rounded.LiveTv, "Channels", { channelMenu = true; showOverlay() })
                            Control(
                                if (fullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                if (fullscreen) "Exit fullscreen" else "Fullscreen", {
                                    if (!fullscreen) landscape = true
                                    showOverlay()
                                    onFullscreen(!fullscreen)
                                }
                            )
                        }
                    }
                }
                if (!showControls && playback.buffering) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center).size(40.dp), color = yellow)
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
                        IconButton(onClick = onFavorite) {
                            Icon(if (favorite) Icons.Filled.Star else Icons.Outlined.StarBorder, if (favorite) "Remove favorite" else "Add favorite", tint = yellow)
                        }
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
                LazyColumn(Modifier.heightIn(max = if (fullscreen && landscape) 160.dp else 400.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categoryChannels, key = Channel::id) { item ->
                        ChannelRow(item, {
                            channelMenu = false
                            if (item.id == channel.id) retry() else onOpen(item)
                        })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { channelMenu = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun PlayerOverlay(visible: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    AnimatedVisibility(visible, modifier, enter = fadeIn(), exit = fadeOut()) { content() }
}

@Composable
private fun Control(
    icon: ImageVector, label: String, action: () -> Unit,
    selected: Boolean = false, size: Dp = 40.dp, iconSize: Dp = 22.dp
) {
    IconButton(onClick = action, modifier = Modifier.size(size).background(if (selected) yellow else Color.Black.copy(alpha = 0.6f), CircleShape)) {
        Icon(icon, label, Modifier.size(iconSize), tint = if (selected) Color.Black else Color.White)
    }
}

@Composable
private fun PlayerBadge(label: String, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(24.dp), color = yellow, contentColor = Color.Black) {
        Text(label, Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LiveProgress(timeline: Timeline, modifier: Modifier, onScrub: (Boolean) -> Unit, onSeek: (Long) -> Unit) {
    var progress by remember { mutableFloatStateOf(Float.NaN) }
    val played = (timeline.position.toFloat() / timeline.duration).coerceIn(0f, 1f)
    val buffered = (timeline.buffered.toFloat() / timeline.duration).coerceIn(0f, 1f)
    val visibleProgress = if (progress.isNaN()) played else progress
    Column(modifier.padding(horizontal = 4.dp)) {
        Box(contentAlignment = Alignment.CenterStart) {
            LinearProgressIndicator(progress = { buffered }, modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(4.dp), color = Color.White.copy(alpha = 0.48f), trackColor = Color.White.copy(alpha = 0.25f))
            Slider(
                value = visibleProgress,
                onValueChange = {
                    if (progress.isNaN()) onScrub(true)
                    progress = it
                },
                onValueChangeFinished = {
                    if (!progress.isNaN()) onSeek((progress * timeline.duration).toLong())
                    progress = Float.NaN
                    onScrub(false)
                },
                modifier = Modifier.fillMaxWidth().height(32.dp),
                colors = SliderDefaults.colors(inactiveTrackColor = Color.Transparent)
            )
        }
        Text(
            if (timeline.atLiveEdge && progress.isNaN()) "Live" else "−" + formatRemaining((timeline.livePosition - visibleProgress * timeline.duration).toLong().coerceAtLeast(0)),
            style = MaterialTheme.typography.labelSmall, color = Color.White
        )
    }
}

private fun formatRemaining(milliseconds: Long): String {
    val seconds = milliseconds / 1_000
    return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)
}
