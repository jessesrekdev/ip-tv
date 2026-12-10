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
import androidx.compose.foundation.border
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.delay
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil.compose.AsyncImage
import org.json.JSONArray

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
private enum class Tab { Home, Channels, Search, Settings }
private val tabIcons = listOf(Icons.Outlined.Home, Icons.Outlined.LiveTv, Icons.Outlined.Search, Icons.Outlined.Settings)

class MainActivity : ComponentActivity() {
    private var playback: LivePlayback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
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
                var showSplash by rememberSaveable { mutableStateOf(true) }
                if (showSplash) MunoXTvSplashScreen(onFinish = { showSplash = false })
                else Television(channels)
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
        var settingsPage by rememberSaveable { mutableStateOf("") }
        var history by remember { mutableStateOf(preferences.getString("history", "").orEmpty().lines().filter(String::isNotBlank)) }
        var selected by rememberSaveable { mutableStateOf<String?>(null) }
        var minimized by rememberSaveable { mutableStateOf(false) }
        var fullscreen by rememberSaveable { mutableStateOf(false) }
        var query by rememberSaveable { mutableStateOf("") }
        var recent by remember { mutableStateOf(preferences.getString("queries", "").orEmpty().lines().filter(String::isNotBlank)) }
        var favorites by remember { mutableStateOf(preferences.getStringSet("favorites", emptySet()).orEmpty().toSet()) }
        var autoplay by remember { mutableStateOf(preferences.getBoolean("autoplay", true)) }
        var keepOn by remember { mutableStateOf(preferences.getBoolean("keepOn", true)) }
        val channel = channels.firstOrNull { it.id == selected }
        val sharedPlayback = remember { LivePlayback(this@MainActivity) }
        DisposableEffect(sharedPlayback) {
            playback = sharedPlayback
            onDispose { playback = null; sharedPlayback.release() }
        }
        LaunchedEffect(channel?.id) {
            if (channel != null) sharedPlayback.open(channel, autoplay)
            else { sharedPlayback.engine.stop(); sharedPlayback.engine.clearMediaItems() }
        }
        fun closeMini() { selected = null; minimized = false; fullscreen = false }
        fun open(item: Channel) {
            val term = query.trim()
            if (tab == Tab.Search.name && category.isEmpty() && term.isNotEmpty() && selected == null) {
                recent = (listOf(term) + recent.filterNot { it == term }).take(6)
                preferences.edit().putString("queries", recent.joinToString("\n")).apply()
            }
            history = (listOf(item.id) + history.filterNot { it == item.id }).take(100)
            preferences.edit().putString("history", history.joinToString("\n")).apply()
            selected = item.id
            minimized = false
        }
        fun star(item: Channel) {
            favorites = if (item.id in favorites) favorites - item.id else favorites + item.id
            preferences.edit().putStringSet("favorites", favorites).apply()
        }
        fun back() {
            when {
                fullscreen -> fullscreen = false
                selected != null && !minimized -> minimized = true
                settingsPage.isNotEmpty() -> settingsPage = ""
                category.isNotEmpty() -> category = ""
                else -> tab = Tab.Home.name
            }
        }
        BackHandler(fullscreen || (selected != null && !minimized) || settingsPage.isNotEmpty() || category.isNotEmpty() || tab != Tab.Home.name) { back() }
        if (channel != null && !minimized) {
            LiveScreen(
                channel, channels.filter { it.category == channel.category }, channel.id in favorites,
                fullscreen, sharedPlayback, keepOn, { fullscreen = it },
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
                    if (settingsPage.isNotEmpty() || category.isNotEmpty()) {
                        IconButton(onClick = ::back) { Icon(Icons.Default.ArrowBack, "Back") }
                        Text(if (settingsPage.isNotEmpty()) settingsPage else categoryName(category), style = MaterialTheme.typography.titleLarge)
                    } else {
                        IconButton(onClick = { tab = Tab.Settings.name }) { Icon(Icons.Default.Menu, "Settings menu") }
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            val logoFont = FontFamily(Font(R.font.montserrat_900, FontWeight.Black))
                            Text("MUNO", fontFamily = logoFont, fontSize = 24.sp, color = Color.White)
                            Text(" X TV", fontFamily = logoFont, fontSize = 24.sp, color = yellow)
                        }
                        if (tab == Tab.Home.name) IconButton(onClick = { tab = Tab.Search.name }) { Icon(Icons.Outlined.Search, "Search") }
                        else Spacer(Modifier.width(48.dp))
                    }
                }
            },
            bottomBar = {
                Column {
                if (channel != null && minimized) TvMiniPlayer(channel, sharedPlayback, { minimized = false }, ::closeMini)
                if (settingsPage.isEmpty() && category.isEmpty() && tab != Tab.Search.name) {
                    NavigationBar(containerColor = ink) {
                        Tab.entries.filterNot { it == Tab.Search }.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item.name, onClick = { tab = item.name },
                                icon = { Icon(tabIcons[item.ordinal], null) }, label = { Text(item.name) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = yellow, selectedTextColor = yellow, indicatorColor = panel)
                            )
                        }
                    }
                }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when {
                    settingsPage == "Favorites" -> ChannelList(channels.filter { it.id in favorites }, ::open, ::star, heading = if (favorites.isEmpty()) "No saved channels yet" else null)
                    settingsPage == "History" -> ChannelList(history.mapNotNull { id -> channels.firstOrNull { it.id == id } }, ::open, heading = if (history.isEmpty()) "No recently opened channels" else null)
                    category.isNotEmpty() -> ChannelList(channels.filter { if (category == "international") it.category != "uganda" else it.category == category }, ::open)
                    else -> Crossfade(tab, label = "Navigation") { active ->
                        when (Tab.valueOf(active)) {
                            Tab.Home -> HomePage(channels, categories, favorites, history.mapNotNull { id -> channels.firstOrNull { it.id == id } }, ::open, ::star, { category = it }, { filter = ""; tab = Tab.Channels.name }, { tab = Tab.Settings.name; settingsPage = "History" })
                            Tab.Channels -> DirectoryPage(channels, categories, filter, { filter = it }, favorites, ::star, ::open)
                            Tab.Search -> SearchPage(channels, query, { query = it }, recent, { term ->
                                recent = recent - term
                                preferences.edit().putString("queries", recent.joinToString("\n")).apply()
                            }, categories, { category = it }, ::open)
                            Tab.Settings -> SettingsPage(
                                autoplay, keepOn,
                                { autoplay = it; preferences.edit().putBoolean("autoplay", it).apply() },
                                { keepOn = it; preferences.edit().putBoolean("keepOn", it).apply() },
                                { settingsPage = "Favorites" }, { settingsPage = "History" }
                            )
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
            Text(channel.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
private fun HomePage(channels: List<Channel>, categories: List<String>, favorites: Set<String>, history: List<Channel>, onOpen: (Channel) -> Unit, onStar: (Channel) -> Unit, onCategory: (String) -> Unit, onAll: () -> Unit, onHistory: () -> Unit) {
    val uganda = channels.filter { it.category == "uganda" }
    val featured = (listOfNotNull(uganda.firstOrNull { it.name == "NTV Uganda" }, uganda.firstOrNull { it.name.startsWith("Bukedde") }, uganda.firstOrNull { it.name == "Spark TV" }) + channels).distinctBy { it.id }.take(3)
    val popular = (uganda.filterNot { it in featured } + channels.filter { it.category != "uganda" }).distinctBy { it.id }.take(12)
    val local = (featured + uganda).distinctBy { it.id }
    LazyColumn(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (featured.isNotEmpty()) item {
            val pager = rememberPagerState(pageCount = { featured.size })
            LaunchedEffect(pager) {
                while (true) {
                    delay(6000)
                    if (!pager.isScrollInProgress) pager.animateScrollToPage((pager.currentPage + 1) % featured.size)
                }
            }
            Box {
                HorizontalPager(state = pager) { index ->
                    val feature = featured[index]
                    Box(Modifier.fillMaxWidth().height(176.dp).clip(RoundedCornerShape(16.dp)).background(panel)) {
                        if (feature.name == "NTV Uganda") Image(painterResource(R.drawable.featured), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                        else AsyncImage(feature.logo, null, Modifier.align(Alignment.CenterEnd).fillMaxWidth(.52f).height(110.dp).padding(12.dp), contentScale = ContentScale.Fit)
                        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = .95f), Color.Black.copy(alpha = .65f), Color.Transparent))))
                        Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.65f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(feature.name, fontSize = 22.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(feature.subtitle, color = muted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            Button(onClick = { onOpen(feature) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                                Icon(Icons.Default.PlayArrow, null, Modifier.size(20.dp)); Spacer(Modifier.width(4.dp)); Text("Watch Live", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    featured.indices.forEach { i -> Box(Modifier.size(if (pager.currentPage == i) 14.dp else 5.dp, 5.dp).clip(RoundedCornerShape(5.dp)).background(if (pager.currentPage == i) yellow else muted)) }
                }
            }
        }
        if (local.isNotEmpty()) item {
            HomeHeading("Uganda Channels") { onCategory("uganda") }
            HomeChannelRow(local, favorites, onOpen, onStar)
        }
        item {
            HomeHeading("Browse by Category")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("all", "uganda", "international") + categories.filterNot { it == "uganda" }) { category ->
                    val icon = when (category) {
                        "uganda" -> Icons.Default.Flag
                        "international" -> Icons.Default.Public
                        "movies" -> Icons.Default.Movie
                        "sports" -> Icons.Default.SportsSoccer
                        "music" -> Icons.Default.MusicNote
                        "kids" -> Icons.Default.ChildCare
                        "news" -> Icons.Default.Article
                        else -> Icons.Default.LiveTv
                    }
                    val shape = RoundedCornerShape(12.dp)
                    Column(Modifier.width(80.dp).height(76.dp).clip(shape).background(if (category == "all") yellow.copy(alpha = .09f) else panel).border(1.dp, if (category == "all") yellow else Color.White.copy(alpha = .12f), shape).clickable { if (category == "all") onAll() else onCategory(category) }.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(icon, null, tint = if (category == "all") yellow else Color.White)
                        Spacer(Modifier.height(5.dp))
                        Text(if (category == "all") "All Channels" else categoryName(category), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (popular.isNotEmpty()) item {
            HomeHeading("Popular Channels", onAll)
            HomeChannelRow(popular, favorites, onOpen, onStar)
        }
        if (history.isNotEmpty()) item {
            HomeHeading("Continue Watching", onHistory)
            history.take(3).forEach { channel ->
                Row(Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(12.dp)).background(panel).clickable { onOpen(channel) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    ChannelLogo(channel, Modifier.size(90.dp, 54.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(channel.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Watch live again", color = muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.PlayCircle, "Watch live", tint = yellow, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHeading(title: String, onAll: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (onAll != null) Row(Modifier.clickable(onClick = onAll).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("See All", color = yellow, fontSize = 13.sp)
            Icon(Icons.Default.ChevronRight, null, tint = yellow, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HomeChannelRow(channels: List<Channel>, favorites: Set<String>, onOpen: (Channel) -> Unit, onStar: (Channel) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(channels, key = Channel::id) { channel ->
            val shape = RoundedCornerShape(12.dp)
            Box(Modifier.width(116.dp).height(94.dp).clip(shape).background(panel).border(1.dp, Color.White.copy(alpha = .15f), shape).clickable { onOpen(channel) }) {
                Column(Modifier.fillMaxSize().padding(horizontal = 7.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                    AsyncImage(channel.logo, channel.name, Modifier.fillMaxWidth().height(45.dp).padding(horizontal = 9.dp), error = painterResource(R.drawable.brand), fallback = painterResource(R.drawable.brand), contentScale = ContentScale.Fit)
                    Spacer(Modifier.height(5.dp))
                    Text(channel.name, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onStar(channel) }, modifier = Modifier.align(Alignment.TopEnd).size(30.dp)) {
                    Icon(if (channel.id in favorites) Icons.Filled.Star else Icons.Outlined.StarBorder, if (channel.id in favorites) "Remove favorite" else "Add favorite", tint = if (channel.id in favorites) yellow else Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DirectoryPage(channels: List<Channel>, categories: List<String>, filter: String, onFilter: (String) -> Unit, favorites: Set<String>, onStar: (Channel) -> Unit, onOpen: (Channel) -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    val ordered = remember(channels) { channels.sortedBy { if (it.category == "uganda") 0 else 1 } }
    val results = remember(ordered, filter, search) {
        ordered.filter { (filter.isEmpty() || it.category == filter || (filter == "international" && it.category != "uganda")) && it.name.contains(search.trim(), ignoreCase = true) }
    }
    val filters = (listOf("", "uganda", "sports", "movies", "kids", "international") + categories).distinct()
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(ink, Color(0xFF29220A)))).padding(horizontal = 12.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("All Channels", fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("Browse and watch live TV channels", color = muted, fontSize = 13.sp)
            }
            Icon(Icons.Default.LiveTv, null, tint = yellow, modifier = Modifier.size(64.dp))
        }
        LazyRow(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { item ->
                val shape = RoundedCornerShape(12.dp)
                val active = filter == item
                Row(Modifier.clip(shape).background(if (active) yellow else panel).border(1.dp, if (active) yellow else Color.White.copy(alpha = .16f), shape).clickable { onFilter(item) }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val symbol = when (item) {
                        "uganda" -> Icons.Default.Flag
                        "sports" -> Icons.Default.SportsSoccer
                        "movies" -> Icons.Default.Movie
                        "kids" -> Icons.Default.ChildCare
                        "international" -> Icons.Default.Public
                        else -> Icons.Default.LiveTv
                    }
                    if (item.isNotEmpty()) Icon(symbol, null, tint = if (active) Color.Black else Color.White, modifier = Modifier.size(18.dp))
                    Text(if (item.isEmpty()) "All" else categoryName(item), color = if (active) Color.Black else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth().padding(bottom = 12.dp), singleLine = true, shape = RoundedCornerShape(28.dp),
            placeholder = { Text("Search channels…", color = muted) },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = { if (search.isNotEmpty()) IconButton(onClick = { search = "" }) { Icon(Icons.Default.Close, "Clear search") } },
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = panel, focusedContainerColor = panel, unfocusedBorderColor = Color.White.copy(alpha = .2f)))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (results.isEmpty()) item { Text("No channels found", color = muted, modifier = Modifier.padding(16.dp)) }
            items(results, key = Channel::id) { channel ->
                val shape = RoundedCornerShape(12.dp)
                Row(Modifier.fillMaxWidth().clip(shape).background(panel).border(1.dp, Color.White.copy(alpha = .13f), shape).clickable { onOpen(channel) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChannelLogo(channel, Modifier.size(84.dp, 62.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(channel.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(categoryName(channel.category), color = muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(channel.subtitle, color = muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onOpen(channel) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.PlayCircleOutline, "Watch live", tint = yellow, modifier = Modifier.size(32.dp))
                    }
                    IconButton(onClick = { onStar(channel) }, modifier = Modifier.size(40.dp)) {
                        Icon(if (channel.id in favorites) Icons.Filled.Star else Icons.Outlined.StarBorder, if (channel.id in favorites) "Remove favorite" else "Add favorite", tint = if (channel.id in favorites) yellow else Color.White)
                    }
                }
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
private fun SettingsPage(autoplay: Boolean, keepOn: Boolean, onAutoplay: (Boolean) -> Unit, onKeepOn: (Boolean) -> Unit, onFavorites: () -> Unit, onHistory: () -> Unit) {
    var about by rememberSaveable { mutableStateOf(false) }
    var player by rememberSaveable { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(ink, Color(0xFF302408)))).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Text("Manage your app, playback and preferences", color = muted, fontSize = 13.sp)
                }
                Icon(Icons.Default.Settings, null, tint = yellow, modifier = Modifier.size(64.dp))
            }
        }
        item {
            val shape = RoundedCornerShape(16.dp)
            Row(Modifier.fillMaxWidth().clip(shape).background(Brush.horizontalGradient(listOf(Color(0xFF291039), Color(0xFF18101F), Color(0xFF351044)))).border(1.dp, Color(0xFF56316A), shape).clickable { about = true }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.brand), "Muno X TV", Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text("Muno X TV", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Luxury Streaming", color = muted, fontSize = 13.sp)
                }
                Icon(Icons.Default.ChevronRight, "About")
            }
        }
        item {
            Text("Account & Activity", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActivityCard("Favorites", "Your saved channels", Icons.Outlined.StarBorder, Modifier.weight(1f), onFavorites)
                ActivityCard("Watch History", "Recently opened", Icons.Default.History, Modifier.weight(1f), onHistory)
            }
        }
        item {
            Text("Playback", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            SettingsGroup {
                SettingsLink(Icons.Default.PlayArrow, "Video Player", "Player controls and preferences") { player = true }
                HorizontalDivider(color = Color.White.copy(alpha = .08f))
                SettingsLink(Icons.Default.Speed, "Default Quality", "Auto (adaptive to stream)") { player = true }
                HorizontalDivider(color = Color.White.copy(alpha = .08f))
                SettingsToggle(Icons.Default.PlayArrow, "Auto Play", "Start playback when opening a channel", autoplay, onAutoplay)
                HorizontalDivider(color = Color.White.copy(alpha = .08f))
                SettingsToggle(Icons.Default.LiveTv, "Keep Screen On", "Prevent sleep during playback", keepOn, onKeepOn)
            }
        }
        item {
            Text("App Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            SettingsGroup {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, null, tint = Color.White)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Appearance", fontWeight = FontWeight.SemiBold)
                        Text("Muno X TV theme", color = muted, fontSize = 12.sp)
                    }
                    Text("Dark", color = muted)
                }
            }
        }
        item {
            Text("About", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            SettingsGroup { SettingsLink(Icons.Default.Info, "About Muno X TV", "Version 1.1") { about = true } }
        }
    }
    if (about) AlertDialog(onDismissRequest = { about = false }, title = { Text("Muno X TV") }, text = { Text("Luxury Streaming\nVersion 1.1\nWatch live TV channels.") }, confirmButton = { TextButton(onClick = { about = false }) { Text("Close") } })
    if (player) AlertDialog(onDismissRequest = { player = false }, title = { Text("Video Player") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Quality: automatic, based on the available stream.")
            Text("Change screen fit, rotation and volume inside the player. Live playback uses simplified controls.", color = muted)
            SettingsToggle(Icons.Default.PlayArrow, "Auto Play", "On channel open", autoplay, onAutoplay)
            SettingsToggle(Icons.Default.LiveTv, "Keep Screen On", "During playback", keepOn, onKeepOn)
        }
    }, confirmButton = { TextButton(onClick = { player = false }) { Text("Done") } })
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(panel).border(1.dp, Color.White.copy(alpha = .13f), shape), content = content)
}

@Composable
private fun ActivityCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, action: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(modifier.height(84.dp).clip(shape).background(panel).border(1.dp, Color.White.copy(alpha = .13f), shape).clickable(onClick = action).padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF40145C)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color.White) }
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2)
            Text(subtitle, color = muted, fontSize = 11.sp, maxLines = 2)
        }
        Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsLink(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = action).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = muted, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null)
    }
}

@Composable
private fun SettingsToggle(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White)
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = muted, fontSize = 12.sp)
        }
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = yellow, checkedThumbColor = Color.White))
    }
}
