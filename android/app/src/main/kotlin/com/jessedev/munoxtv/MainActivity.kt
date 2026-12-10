package com.jessedev.munoxtv

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil.compose.AsyncImage
import org.json.JSONArray
import kotlinx.coroutines.delay

internal val ink = Color(0xFF0D0D10)
internal val panel = Color(0xFF202024)
internal val yellow = Color(0xFFFFDF00)
internal val muted = Color(0xFFC2C2CA)

internal data class Channel(
    val id: String, val name: String, val category: String, val country: String,
    val quality: String, val logo: String, val url: String
) {
    val subtitle get() = listOf(country, quality).filter(String::isNotBlank).joinToString(" · ")
}

internal fun categoryName(value: String) = value.replaceFirstChar { it.titlecase() }
private enum class Tab { Home, Channels, Search, Favorites }
private val tabIcons = listOf(Icons.Outlined.Home, Icons.Outlined.LiveTv, Icons.Outlined.Search, Icons.Outlined.StarBorder)

class MainActivity : ComponentActivity() {
    private var playback: LivePlayback? = null
    private var showingSplash = true

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { showingSplash }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val source = assets.open("final-channels.json").bufferedReader().use { it.readText() }
        val json = JSONArray(source)
        val channels = List(json.length()) { index ->
            val entry = json.getJSONObject(index)
            Channel(
                entry.getString("id"), entry.getString("name"), entry.getString("cat"),
                entry.optString("country"), entry.optString("quality"), entry.optString("logo"), entry.getString("url")
            )
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = yellow, onPrimary = Color.Black, background = ink, surface = panel, onSurface = Color.White)) {
                Television(channels)
            }
        }
    }

    override fun onStop() {
        playback?.suspend()
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        playback?.resume()
    }

    @Composable
    private fun Television(channels: List<Channel>) {
        val preferences = remember { getSharedPreferences("television", MODE_PRIVATE) }
        val categories = remember(channels) { channels.map(Channel::category).distinct().sorted() }
        var tab by rememberSaveable { mutableStateOf(Tab.Home.name) }
        var category by rememberSaveable { mutableStateOf("") }
        var filter by rememberSaveable { mutableStateOf("") }
        var settings by rememberSaveable { mutableStateOf(false) }
        var selected by rememberSaveable { mutableStateOf<String?>(null) }
        var fullscreen by rememberSaveable { mutableStateOf(false) }
        var query by rememberSaveable { mutableStateOf("") }
        var recent by remember { mutableStateOf(preferences.getString("queries", "").orEmpty().lines().filter(String::isNotBlank)) }
        var favorites by remember { mutableStateOf(preferences.getStringSet("favorites", emptySet()).orEmpty().toSet()) }
        var autoplay by remember { mutableStateOf(preferences.getBoolean("autoplay", true)) }
        var keepOn by remember { mutableStateOf(preferences.getBoolean("keepOn", true)) }
        val channel = channels.firstOrNull { it.id == selected }
        LaunchedEffect(Unit) { delay(500); showingSplash = false }
        fun open(item: Channel) {
            val term = query.trim()
            if (tab == Tab.Search.name && category.isEmpty() && term.isNotEmpty() && selected == null) {
                recent = (listOf(term) + recent.filterNot { it == term }).take(6)
                preferences.edit().putString("queries", recent.joinToString("\n")).apply()
            }
            selected = item.id
        }
        fun star(item: Channel) {
            favorites = if (item.id in favorites) favorites - item.id else favorites + item.id
            preferences.edit().putStringSet("favorites", favorites).apply()
        }
        fun back() {
            when {
                fullscreen -> fullscreen = false
                selected != null -> selected = null
                settings -> settings = false
                category.isNotEmpty() -> category = ""
                else -> tab = Tab.Home.name
            }
        }
        BackHandler(fullscreen || selected != null || settings || category.isNotEmpty() || tab != Tab.Home.name) { back() }
        if (channel != null) {
            LiveScreen(
                channel, channels.filter { it.category == channel.category }, channel.id in favorites,
                fullscreen, autoplay, keepOn, { playback = it }, { fullscreen = it },
                { star(channel) }, ::open, ::back
            )
            return
        }
        Scaffold(
            containerColor = ink,
            topBar = {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().height(60.dp).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (settings || category.isNotEmpty()) {
                        IconButton(onClick = ::back) { Icon(Icons.Default.ArrowBack, "Back") }
                        Text(if (settings) "Settings" else categoryName(category), style = MaterialTheme.typography.titleLarge)
                    } else {
                        Image(painterResource(R.drawable.brand), "Muno X TV", Modifier.size(58.dp))
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { settings = true }) { Icon(Icons.Outlined.Settings, "Settings") }
                    }
                }
            },
            bottomBar = {
                if (!settings && category.isEmpty()) {
                    NavigationBar(containerColor = ink) {
                        Tab.entries.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = tab == item.name, onClick = { tab = item.name },
                                icon = { Icon(tabIcons[index], null) }, label = { Text(item.name) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = yellow, selectedTextColor = yellow, indicatorColor = panel)
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when {
                    settings -> SettingsPage(
                        autoplay, keepOn,
                        { autoplay = it; preferences.edit().putBoolean("autoplay", it).apply() },
                        { keepOn = it; preferences.edit().putBoolean("keepOn", it).apply() }
                    )
                    category.isNotEmpty() -> ChannelList(channels.filter { it.category == category }, ::open)
                    else -> Crossfade(tab, label = "Navigation") { active ->
                        when (Tab.valueOf(active)) {
                            Tab.Home -> HomePage(channels, categories, ::open) { category = it }
                            Tab.Channels -> DirectoryPage(channels, categories, filter, { filter = it }, ::open)
                            Tab.Search -> SearchPage(channels, query, { query = it }, recent, { term ->
                                recent = recent - term
                                preferences.edit().putString("queries", recent.joinToString("\n")).apply()
                            }, categories, { category = it }, ::open)
                            Tab.Favorites -> {
                                val list = channels.filter { it.id in favorites }
                                if (list.isEmpty()) {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Favorites", style = MaterialTheme.typography.headlineSmall)
                                        Text("Star a channel while watching to save it here.", color = muted)
                                        Button(onClick = { filter = ""; tab = Tab.Channels.name }) { Text("Browse channels") }
                                    }
                                } else ChannelList(list, ::open, ::star, heading = "Favorites")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ChannelLogo(channel: Channel, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFF313137)), contentAlignment = Alignment.Center) {
        val fallback = painterResource(R.drawable.brand)
        AsyncImage(channel.logo.takeIf(String::isNotBlank), null, Modifier.fillMaxSize().padding(4.dp), placeholder = fallback, error = fallback, fallback = fallback, contentScale = ContentScale.Fit)
    }
}

@Composable
internal fun ChannelRow(channel: Channel, onOpen: (Channel) -> Unit, onStar: ((Channel) -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(panel).clickable { onOpen(channel) }.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChannelLogo(channel, Modifier.size(74.dp, 48.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(channel.subtitle, style = MaterialTheme.typography.bodySmall, color = muted)
        }
        if (onStar != null) IconButton(onClick = { onStar(channel) }) { Icon(Icons.Filled.Star, "Remove favorite", tint = yellow) }
        else Icon(Icons.Filled.ChevronRight, null)
    }
}

@Composable
private fun ChannelList(channels: List<Channel>, onOpen: (Channel) -> Unit, onStar: ((Channel) -> Unit)? = null, heading: String? = null) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        heading?.let { item { Text(it, style = MaterialTheme.typography.headlineSmall) } }
        items(channels, key = Channel::id) { ChannelRow(it, onOpen, onStar) }
    }
}

@Composable
private fun Tile(channel: Channel, modifier: Modifier = Modifier, onOpen: (Channel) -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(panel).clickable { onOpen(channel) }.padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ChannelLogo(channel, Modifier.fillMaxWidth().height(64.dp))
        Text(channel.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Categories(categories: List<String>, onCategory: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.chunked(2).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                group.forEach { category ->
                    FilledTonalButton(onClick = { onCategory(category) }, modifier = Modifier.weight(1f)) { Text(categoryName(category)) }
                }
                if (group.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HomePage(channels: List<Channel>, categories: List<String>, onOpen: (Channel) -> Unit, onCategory: (String) -> Unit) {
    val feature = channels.firstOrNull { it.name == "NTV Uganda" } ?: channels.first()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(18.dp))) {
                Image(painterResource(R.drawable.featured), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(feature.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Button(onClick = { onOpen(feature) }) { Icon(Icons.Default.PlayArrow, null); Text("Watch live") }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Uganda channels", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { onCategory("uganda") }) { Icon(Icons.Default.ChevronRight, "All Uganda channels") }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(channels.filter { it.category == "uganda" }, key = Channel::id) { Tile(it, Modifier.width(132.dp), onOpen) }
            }
        }
        item { Text("Browse by category", style = MaterialTheme.typography.titleLarge) }
        item { Categories(categories, onCategory) }
    }
}

@Composable
private fun DirectoryPage(channels: List<Channel>, categories: List<String>, filter: String, onFilter: (String) -> Unit, onOpen: (Channel) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("Channels", style = MaterialTheme.typography.headlineSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("") + categories) {
                FilterChip(selected = filter == it, onClick = { onFilter(it) }, label = { Text(if (it.isEmpty()) "All" else categoryName(it)) })
            }
        }
        key(filter) {
            LazyVerticalGrid(GridCells.Adaptive(144.dp), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(channels.filter { filter.isEmpty() || it.category == filter }, key = Channel::id) { Tile(it, onOpen = onOpen) }
            }
        }
    }
}

@Composable
private fun SearchPage(channels: List<Channel>, query: String, onQuery: (String) -> Unit, recent: List<String>, onRemove: (String) -> Unit, categories: List<String>, onCategory: (String) -> Unit, onOpen: (Channel) -> Unit) {
    val results = remember(channels, query) { channels.filter { it.name.contains(query.trim(), ignoreCase = true) } }
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("Search", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            query, onQuery, Modifier.fillMaxWidth().padding(vertical = 12.dp), singleLine = true,
            placeholder = { Text("Search channels") }, leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Default.Close, "Clear search") } }
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            if (query.isBlank()) {
                if (recent.isNotEmpty()) item { Text("Recent searches", style = MaterialTheme.typography.titleMedium) }
                items(recent) { term ->
                    Row(Modifier.fillMaxWidth().clickable { onQuery(term) }, verticalAlignment = Alignment.CenterVertically) {
                        Text(term, Modifier.weight(1f).padding(8.dp))
                        IconButton(onClick = { onRemove(term) }) { Icon(Icons.Default.Close, "Remove $term") }
                    }
                }
                item { Text("Categories", style = MaterialTheme.typography.titleMedium); Categories(categories, onCategory) }
            } else {
                item { Text(if (results.isEmpty()) "No channels found" else "Results (${results.size})", color = muted) }
                items(results, key = Channel::id) { ChannelRow(it, onOpen) }
            }
        }
    }
}

@Composable
private fun SettingsPage(autoplay: Boolean, keepOn: Boolean, onAutoplay: (Boolean) -> Unit, onKeepOn: (Boolean) -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Playback", style = MaterialTheme.typography.titleLarge)
        Setting("Auto-play on open", autoplay, onAutoplay)
        Setting("Keep screen on during playback", keepOn, onKeepOn)
        HorizontalDivider()
        Text("About", style = MaterialTheme.typography.titleLarge)
        Text("Muno X TV · Version 1.1", color = muted)
    }
}

@Composable
private fun Setting(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChange)
    }
}
