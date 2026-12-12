package app.lyvora.music

import android.os.Bundle
import android.media.MediaPlayer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Ink = Color(0xFF05050A)
private val InkSoft = Color(0xFF0B0B14)
private val Pearl = Color(0xFFF6F3FF)
private val Mist = Color(0xFFA7A2B9)
private val Lyvora = Color(0xFF8B6CFF)
private val Pulse = Color(0xFFC471FF)
private val Ice = Color(0xFF70A7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LyvoraTheme { LyvoraApp() } }
    }
}

data class Mix(val title: String, val subtitle: String, val colors: List<Color>, val artwork: String? = null, val id: String = "", val streamUrl: String = "")

private val mixes = listOf(
    Mix("Midnight Orbit", "Your late-night frequency", listOf(Color(0xFF7B4DFF), Color(0xFF15145A))),
    Mix("Soft Focus", "Quiet electronic & ambient", listOf(Color(0xFF4F8EFF), Color(0xFF10324D))),
    Mix("Afterglow", "Future R&B selected for you", listOf(Color(0xFFE967A0), Color(0xFF47142F))),
    Mix("Violet Hours", "Dream pop without limits", listOf(Color(0xFF9467E8), Color(0xFF24143D)))
)

private val featuredMix = Mix(
    "Event Horizon",
    "Nova Vale",
    listOf(Color(0xFFA86BFF), Color(0xFF4A68FF))
)

@Composable
fun LyvoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Lyvora,
            background = Ink,
            surface = InkSoft,
            onPrimary = Color.White,
            onBackground = Pearl,
            onSurface = Pearl
        ),
        content = content
    )
}

@Composable
private fun AuthScreen(onAuthenticated: (UserSession) -> Unit, onGuest: () -> Unit) {
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Box(Modifier.fillMaxSize().background(Ink)) {
        ReactiveBackground(true, listOf(Lyvora, Ice))
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("LYVORA", color = Pearl, letterSpacing = 8.sp, fontSize = 19.sp, fontWeight = FontWeight.Medium)
            Text(if (register) "Create your universe" else "Welcome back", color = Pearl, fontSize = 34.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp))
            Text(if (register) "One account. Every frequency." else "Your sound is waiting.", color = Mist, fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp, bottom = 28.dp))
            if (register) AuthField("Name", name) { name = it }
            AuthField("Email", email) { email = it }
            AuthField("Password", password, secret = true) { password = it }
            error?.let { Text(it, color = Color(0xFFFF7B8C), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
            Surface(
                color = Pearl,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().height(58.dp).padding(top = 10.dp).clickable(enabled = !loading) {
                    loading = true; error = null
                    scope.launch {
                        runCatching { ApiRepository.authenticate(register, name, email, password) }
                            .onSuccess(onAuthenticated)
                            .onFailure { error = it.message ?: "Connection failed" }
                        loading = false
                    }
                }
            ) { Box(contentAlignment = Alignment.Center) { Text(if (loading) "Please wait…" else if (register) "Create account" else "Sign in", color = Ink, fontWeight = FontWeight.SemiBold) } }
            Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.Center) {
                Text(if (register) "Already a member? " else "New to LYVORA? ", color = Mist, fontSize = 13.sp)
                Text(if (register) "Sign in" else "Create account", color = Lyvora, fontSize = 13.sp, modifier = Modifier.clickable { register = !register; error = null })
            }
            Text("Continue as guest", color = Pearl.copy(.72f), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 24.dp).clickable { onGuest() }.padding(8.dp))
        }
    }
}

@Composable
private fun AuthField(label: String, value: String, secret: Boolean = false, onValue: (String) -> Unit) {
    Column(Modifier.padding(bottom = 13.dp)) {
        Text(label, color = Mist, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, bottom = 7.dp))
        BasicTextField(
            value = value,
            onValueChange = onValue,
            singleLine = true,
            visualTransformation = if (secret) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            textStyle = androidx.compose.ui.text.TextStyle(color = Pearl, fontSize = 15.sp),
            modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(.075f)).padding(horizontal = 16.dp, vertical = 17.dp)
        )
    }
}

@Composable
fun LyvoraApp() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("lyvora_session", android.content.Context.MODE_PRIVATE) }
    var authenticated by remember { mutableStateOf(preferences.contains("token")) }
    var guest by remember { mutableStateOf(false) }
    var liveMixes by remember { mutableStateOf<List<Mix>>(emptyList()) }
    var liveCollections by remember { mutableStateOf<List<Mix>>(emptyList()) }
    var tab by remember { mutableIntStateOf(0) }
    var playerOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var detailKind by remember { mutableStateOf<String?>(null) }
    var detailMix by remember { mutableStateOf<Mix?>(null) }
    var playing by remember { mutableStateOf(true) }
    var currentMix by remember { mutableStateOf(featuredMix) }
    val mediaPlayer = remember { MediaPlayer() }
    var playerPrepared by remember { mutableStateOf(false) }
    var playbackPosition by remember { mutableIntStateOf(0) }
    var playbackDuration by remember { mutableIntStateOf(1) }

    if (!authenticated && !guest) {
        AuthScreen(
            onAuthenticated = { session ->
                preferences.edit().putString("token", session.token).putString("name", session.name).apply()
                authenticated = true
            },
            onGuest = { guest = true }
        )
        return
    }

    LaunchedEffect(authenticated, guest) {
        liveMixes = runCatching {
            ApiRepository.trending().mapIndexed { index, track ->
                Mix(track.title, track.artist, mixes[index % mixes.size].colors, track.artwork, track.id, track.streamUrl)
            }
        }.getOrDefault(emptyList())
        liveCollections = runCatching {
            ApiRepository.collections().mapIndexed { index, collection ->
                Mix(collection.title, "${collection.creator} · ${collection.trackCount} tracks", mixes[index % mixes.size].colors, collection.artwork, collection.id)
            }
        }.getOrDefault(emptyList())
        if (liveMixes.isNotEmpty()) currentMix = liveMixes.first()
    }
    val visibleMixes = liveMixes.ifEmpty { mixes }

    val openPlayer: (Mix) -> Unit = { selected ->
        currentMix = selected
        playing = true
        playerOpen = true
    }
    val catalog = visibleMixes + featuredMix
    val skipBy: (Int) -> Unit = { direction ->
        val currentIndex = catalog.indexOfFirst { it.title == currentMix.title }.coerceAtLeast(0)
        currentMix = catalog[(currentIndex + direction + catalog.size) % catalog.size]
        playing = true
    }
    LaunchedEffect(currentMix.streamUrl) {
        if (currentMix.streamUrl.isNotBlank()) {
            playerPrepared = false
            runCatching {
                mediaPlayer.reset()
                mediaPlayer.setDataSource(currentMix.streamUrl)
                mediaPlayer.setOnPreparedListener { playerPrepared = true; if (playing) it.start() }
                mediaPlayer.setOnCompletionListener { skipBy(1) }
                mediaPlayer.prepareAsync()
            }
        }
    }
    LaunchedEffect(playing, playerPrepared) {
        if (playerPrepared) runCatching { if (playing) mediaPlayer.start() else mediaPlayer.pause() }
    }
    LaunchedEffect(playerPrepared, playing, currentMix.id) {
        while (playerPrepared) {
            runCatching {
                playbackPosition = mediaPlayer.currentPosition.coerceAtLeast(0)
                playbackDuration = mediaPlayer.duration.coerceAtLeast(1)
            }
            delay(500)
        }
    }
    val seekTo: (Int) -> Unit = { target ->
        if (playerPrepared) runCatching { mediaPlayer.seekTo(target.coerceIn(0, playbackDuration)) }
        playbackPosition = target.coerceIn(0, playbackDuration)
    }
    DisposableEffect(Unit) { onDispose { runCatching { mediaPlayer.release() } } }

    BackHandler(playerOpen) { playerOpen = false }
    BackHandler(settingsOpen) { settingsOpen = false }
    BackHandler(detailKind != null) {
        detailKind = null
        detailMix = null
    }

    Box(Modifier.fillMaxSize().background(Ink)) {
        ReactiveBackground(intense = playerOpen, colors = currentMix.colors)
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (!playerOpen) {
                    Column {
                        MiniPlayer(currentMix, playing, playbackPosition, playbackDuration, { playing = !playing }, { skipBy(1) }, { playerOpen = true })
                        LyvoraNavigation(tab) { tab = it }
                    }
                }
            }
        ) { padding ->
            AnimatedContent(targetState = tab, label = "main-pages") { page ->
                when (page) {
                    0 -> HomeScreen(
                        padding,
                        catalog = visibleMixes,
                        onPlay = openPlayer,
                        onSettings = { settingsOpen = true },
                        onDetail = { mix -> detailKind = "Album"; detailMix = mix }
                    )
                    1 -> SearchScreen(padding, onPlay = openPlayer)
                    2 -> LibraryScreen(padding, liveCollections, visibleMixes) { kind, mix -> detailKind = kind; detailMix = mix }
                    else -> PremiumScreen(padding)
                }
            }
        }

        AnimatedVisibility(
            visible = playerOpen,
            enter = fadeIn(tween(380)) + scaleIn(initialScale = .94f, animationSpec = tween(520)),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = .96f, animationSpec = tween(300))
        ) {
            NowPlaying(currentMix, playing, playbackPosition, playbackDuration, seekTo, { playing = !playing }, { skipBy(-1) }, { skipBy(1) }, { playerOpen = false })
        }

        AnimatedVisibility(
            visible = settingsOpen,
            enter = fadeIn(tween(260)) + scaleIn(initialScale = .97f, animationSpec = tween(360)),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = .98f, animationSpec = tween(260))
        ) {
            SettingsScreen(onClose = { settingsOpen = false })
        }

        AnimatedVisibility(
            visible = detailKind != null && detailMix != null,
            enter = fadeIn(tween(260)) + scaleIn(initialScale = .96f, animationSpec = tween(420)),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = .98f, animationSpec = tween(260))
        ) {
            val kind = detailKind
            val mix = detailMix
            if (kind != null && mix != null) {
                CollectionDetailScreen(
                    kind = kind,
                    mix = mix,
                    onPlay = { openPlayer(it); detailKind = null; detailMix = null },
                    onClose = { detailKind = null; detailMix = null }
                )
            }
        }
    }
}

@Composable
private fun ReactiveBackground(intense: Boolean, colors: List<Color>) {
    val primary by animateColorAsState(colors.firstOrNull() ?: Lyvora, tween(900), label = "ambient-primary")
    val secondary by animateColorAsState(colors.getOrElse(1) { Ice }, tween(1100), label = "ambient-secondary")
    val infinite = rememberInfiniteTransition(label = "ambient")
    val drift by infinite.animateFloat(
        initialValue = -.12f,
        targetValue = .16f,
        animationSpec = infiniteRepeatable(tween(9000), RepeatMode.Reverse),
        label = "drift"
    )
    val glow by infinite.animateFloat(
        initialValue = if (intense) .24f else .12f,
        targetValue = if (intense) .42f else .22f,
        animationSpec = infiniteRepeatable(tween(5200), RepeatMode.Reverse),
        label = "glow"
    )
    Canvas(Modifier.fillMaxSize().blur(54.dp)) {
        drawCircle(
            brush = Brush.radialGradient(listOf(primary.copy(glow), Color.Transparent)),
            radius = size.minDimension * .68f,
            center = Offset(size.width * (.8f + drift), size.height * .18f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(secondary.copy(alpha = glow * .62f), Color.Transparent)),
            radius = size.minDimension * .55f,
            center = Offset(size.width * (.08f - drift), size.height * .68f)
        )
    }
}

@Composable
private fun HomeScreen(
    padding: PaddingValues,
    catalog: List<Mix>,
    onPlay: (Mix) -> Unit,
    onSettings: () -> Unit,
    onDetail: (Mix) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 22.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("LYVORA", color = Pearl, letterSpacing = 7.sp, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Text("Your sound, in motion", color = Mist, fontSize = 12.sp)
                }
                Surface(shape = CircleShape, color = Color.White.copy(.08f), modifier = Modifier.size(42.dp).clickable { onSettings() }) {
                    Icon(Icons.Outlined.Person, null, tint = Pearl, modifier = Modifier.padding(10.dp))
                }
            }
        }
        item { HeroCard(catalog.firstOrNull() ?: featuredMix, onPlay) }
        item { SectionHeader("Made for you", "See all") }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(catalog) { mix -> MixCard(mix, onDetail) }
            }
        }
        item { SectionHeader("Your evening pulse", "Curated by LYVORA") }
        items(catalog.take(6)) { mix -> TrackRow(mix, onPlay) }
    }
}

@Composable
private fun SettingsScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val settings = listOf(
        Triple("Account", "Profile, plan and privacy", Icons.Filled.AccountCircle),
        Triple("Notifications", "New releases and activity", Icons.Filled.Notifications),
        Triple("Appearance", "Dark · Dynamic artwork", Icons.Filled.Palette),
        Triple("Audio quality", "High · 24-bit when available", Icons.Filled.HighQuality),
        Triple("Playback", "Crossfade · Normalization", Icons.Filled.Equalizer),
        Triple("Data & storage", "1.2 GB used", Icons.Filled.Storage),
        Triple("Help & support", "Guides and contact", Icons.Filled.HelpOutline)
    )
    Box(Modifier.fillMaxSize().background(Ink)) {
        ReactiveBackground(false, listOf(Color(0xFF755CFF), Color(0xFF283E8F)))
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Pearl) }
                    Text("Settings", color = Pearl, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 22.dp).clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(.065f)).clickable {
                            Toast.makeText(context, "Opening your LYVORA profile", Toast.LENGTH_SHORT).show()
                        }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = Lyvora.copy(.24f), modifier = Modifier.size(56.dp)) {
                        Icon(Icons.Outlined.Person, null, tint = Pearl, modifier = Modifier.padding(14.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text("Lyvora Listener", color = Pearl, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text("Free plan", color = Mist, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ArrowForwardIos, null, tint = Mist, modifier = Modifier.size(16.dp))
                }
            }
            items(settings) { item ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(19.dp))
                        .background(Color.White.copy(.05f)).clickable {
                            Toast.makeText(context, "${item.first} settings", Toast.LENGTH_SHORT).show()
                        }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(Lyvora.copy(.14f)), contentAlignment = Alignment.Center) {
                        Icon(item.third, null, tint = Lyvora, modifier = Modifier.size(21.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text(item.first, color = Pearl, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(item.second, color = Mist, fontSize = 11.sp)
                    }
                    Icon(Icons.Filled.ArrowForwardIos, null, tint = Mist, modifier = Modifier.size(15.dp))
                }
            }
            item {
                Text("LYVORA 0.1.0 · Made for every frequency", color = Mist.copy(.65f), fontSize = 11.sp, modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun HeroCard(mix: Mix, onPlay: (Mix) -> Unit) {
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(270.dp).clip(RoundedCornerShape(30.dp)).clickable { onPlay(mix) }
    ) {
        RemoteArtwork(mix.artwork, mix.colors, "${mix.title} artwork", Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Ink.copy(.88f)))))
        Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
            Text("LYVORA EXCLUSIVE", color = Color.White.copy(.7f), fontSize = 10.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(5.dp))
            Text(mix.title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(mix.subtitle, color = Color.White.copy(.7f), fontSize = 13.sp)
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp).size(48.dp),
            shape = CircleShape,
            color = Color.White
        ) { Icon(Icons.Filled.PlayArrow, null, tint = Ink, modifier = Modifier.padding(12.dp)) }
    }
}

@Composable
private fun SectionHeader(title: String, action: String) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Pearl, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (action.isNotBlank()) {
            Text(
                action,
                color = Lyvora,
                fontSize = 12.sp,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                    Toast.makeText(context, "$title · $action", Toast.LENGTH_SHORT).show()
                }.padding(horizontal = 7.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun MixCard(mix: Mix, onPlay: (Mix) -> Unit) {
    Column(Modifier.width(156.dp).clickable { onPlay(mix) }) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(22.dp))
                .drawBehind {
                    drawCircle(Color.White.copy(.12f), size.minDimension * .34f, Offset(size.width * .7f, size.height * .28f))
                    drawCircle(Color.Black.copy(.18f), size.minDimension * .45f, Offset(size.width * .2f, size.height * .8f))
                }
        ) {
            RemoteArtwork(mix.artwork, mix.colors, mix.title, Modifier.fillMaxSize())
            Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(28.dp))
        }
        Text(mix.title, color = Pearl, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 9.dp), maxLines = 1)
        Text(mix.subtitle, color = Mist, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LyvoraOverflowMenu(title: String, tint: Color = Pearl) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreHoriz, "More options for $title", tint = tint)
        }
        if (expanded) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { expanded = false },
                sheetState = sheetState,
                containerColor = Color(0xFF15131D),
                contentColor = Pearl,
                scrimColor = Color.Black.copy(.68f),
                dragHandle = {
                    Box(Modifier.padding(vertical = 12.dp).size(42.dp, 4.dp).clip(CircleShape).background(Color.White.copy(.22f)))
                }
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(R.drawable.cover_eclipse), null, contentScale = ContentScale.Crop, modifier = Modifier.size(58.dp).clip(RoundedCornerShape(16.dp)))
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(title, color = Pearl, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("LYVORA · Lossless", color = Mist, fontSize = 11.sp)
                    }
                }
                val actions = listOf(
                    Triple("Add to queue", "Play it next in this session", Icons.Filled.QueueMusic),
                    Triple("Add to playlist", "Keep it in your collection", Icons.Filled.PlaylistAdd),
                    Triple("Download", "Available with LYVORA∞", Icons.Filled.Download),
                    Triple("Share", "Send a LYVORA link", Icons.Filled.Share)
                )
                actions.forEach { action ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            expanded = false
                            Toast.makeText(context, "${action.first} · $title", Toast.LENGTH_SHORT).show()
                        }.padding(horizontal = 22.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(.07f)), contentAlignment = Alignment.Center) {
                            Icon(action.third, null, tint = Pearl, modifier = Modifier.size(21.dp))
                        }
                        Column(Modifier.padding(start = 14.dp)) {
                            Text(action.first, color = Pearl, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(action.second, color = Mist, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TrackRow(mix: Mix, onPlay: (Mix) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onPlay(mix) }.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RemoteArtwork(mix.artwork, mix.colors, mix.title, Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)))
        Column(Modifier.weight(1f).padding(horizontal = 13.dp)) {
            Text(mix.title, color = Pearl, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(mix.subtitle, color = Mist, fontSize = 12.sp)
        }
        LyvoraOverflowMenu(mix.title, tint = Mist)
    }
}

@Composable
private fun SearchScreen(padding: PaddingValues, onPlay: (Mix) -> Unit) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Mix>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    LaunchedEffect(query) {
        if (query.trim().length < 2) { results = emptyList(); return@LaunchedEffect }
        delay(350); searching = true
        results = runCatching { ApiRepository.search(query).mapIndexed { index, track -> Mix(track.title, track.artist, mixes[index % mixes.size].colors, track.artwork, track.id, track.streamUrl) } }.getOrDefault(emptyList())
        searching = false
    }
    LazyColumn(Modifier.fillMaxSize().padding(padding).statusBarsPadding(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)) {
        item { Text("Explore", color = Pearl, fontSize = 32.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 18.dp)) }
        item {
            Row(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(.07f)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, null, tint = Mist)
                BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Pearl, fontSize = 14.sp), modifier = Modifier.weight(1f).padding(start = 10.dp), decorationBox = { inner -> if (query.isBlank()) Text("Artists, songs, albums…", color = Mist, fontSize = 14.sp); inner() })
            }
        }
        if (query.length < 2) {
            item { SectionHeader("Discover a frequency", "") }
            items(listOf("Alternative", "Electronic", "R&B", "Ambient", "Indie", "Pop").chunked(2)) { row ->
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEachIndexed { index, genre -> val mix = mixes[index % mixes.size]; Box(Modifier.weight(1f).height(105.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(mix.colors)).padding(16.dp)) { Text(genre, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.BottomStart)) } }
                }
            }
        } else {
            item { Text(if (searching) "Searching Audius…" else "${results.size} results", color = Mist, fontSize = 12.sp, modifier = Modifier.padding(vertical = 18.dp)) }
            items(results) { result -> TrackRow(result, onPlay) }
        }
    }
}

@Composable
private fun LibraryScreen(padding: PaddingValues, collections: List<Mix>, catalog: List<Mix>, onOpenDetail: (String, Mix) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding).statusBarsPadding(), contentPadding = PaddingValues(horizontal = 20.dp)) {
        item { Text("Library", color = Pearl, fontSize = 32.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)) }
        item { Text("Everything you keep close", color = Mist, fontSize = 14.sp, modifier = Modifier.padding(bottom = 22.dp)) }
        items(listOf("Liked songs" to "128 tracks", "Albums" to "42 saved", "Artists" to "31 followed", "Downloads" to "Available offline")) { entry ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(.055f))
                    .clickable {
                        when (entry.first) {
                            "Liked songs" -> onOpenDetail("Playlist", catalog.firstOrNull() ?: mixes[0])
                            "Albums" -> onOpenDetail("Album", collections.firstOrNull() ?: mixes[1])
                            "Artists" -> onOpenDetail("Artist", catalog.getOrNull(1) ?: mixes[2])
                            else -> onOpenDetail("Playlist", collections.getOrNull(1) ?: mixes[3])
                        }
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(14.dp), color = Lyvora.copy(.18f), modifier = Modifier.size(48.dp)) {
                    Icon(if (entry.first == "Albums") Icons.Filled.Album else Icons.Filled.LibraryMusic, null, tint = Lyvora, modifier = Modifier.padding(12.dp))
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(entry.first, color = Pearl, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(entry.second, color = Mist, fontSize = 12.sp)
                }
                Icon(Icons.Filled.ArrowForwardIos, null, tint = Mist, modifier = Modifier.size(16.dp))
            }
        }
        item { SectionHeader("Albums & playlists", "See all") }
        if (collections.isEmpty()) item { Text("Loading collections…", color = Mist, modifier = Modifier.padding(vertical = 14.dp)) }
        items(collections) { collection -> TrackRow(collection) { onOpenDetail("Album", collection) } }
        item { SectionHeader("Recently played", "See all") }
        items(catalog.take(6)) { TrackRow(it) { track -> onOpenDetail("Playlist", track) } }
    }
}

@Composable
private fun CollectionDetailScreen(
    kind: String,
    mix: Mix,
    onPlay: (Mix) -> Unit,
    onClose: () -> Unit
) {
    var collectionTracks by remember(mix.id) { mutableStateOf<List<Mix>>(emptyList()) }
    var loadingTracks by remember(mix.id) { mutableStateOf(mix.id.isNotBlank()) }
    LaunchedEffect(mix.id) {
        if (mix.id.isNotBlank()) {
            collectionTracks = runCatching {
                ApiRepository.collectionTracks(mix.id).mapIndexed { index, track -> Mix(track.title, track.artist, mixes[index % mixes.size].colors, track.artwork, track.id, track.streamUrl) }
            }.getOrDefault(emptyList())
            loadingTracks = false
        }
    }
    Box(Modifier.fillMaxSize().background(Ink)) {
        ReactiveBackground(true, mix.colors)
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 34.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Pearl) }
                    Text(kind.uppercase(), color = Pearl.copy(.58f), fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                    LyvoraOverflowMenu(mix.title)
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (kind == "Artist") {
                        Image(
                            painterResource(R.drawable.cover_eclipse),
                            "Artist artwork",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(230.dp).clip(CircleShape)
                        )
                    } else {
                        RemoteArtwork(mix.artwork, mix.colors, "$kind artwork", Modifier.fillMaxWidth(.72f).aspectRatio(1f).clip(RoundedCornerShape(30.dp)))
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        if (kind == "Artist") "Nova Vale" else mix.title,
                        color = Pearl,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        when (kind) {
                            "Artist" -> "2.8M monthly listeners"
                            "Playlist" -> "Made for you · 24 songs"
                            else -> "${mix.subtitle} · 2026"
                        },
                        color = Mist,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                    Row(Modifier.fillMaxWidth().padding(top = 22.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = mix.colors.first(),
                            modifier = Modifier.weight(1f).height(54.dp).clickable { onPlay(mix) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White)
                                    Text("Play", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 5.dp))
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(.075f),
                            modifier = Modifier.weight(1f).height(54.dp).clickable { onPlay(mix) }
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(if (kind == "Artist") "Follow" else "Shuffle", color = Pearl) }
                        }
                    }
                }
            }
            item { SectionHeader(if (kind == "Artist") "Popular" else "Tracks", "") }
            if (loadingTracks) item { Text("Loading tracks from Audius…", color = Mist, modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)) }
            items(collectionTracks.ifEmpty { mixes + featuredMix }) { track -> TrackRow(track, onPlay) }
        }
    }
}

@Composable
private fun PremiumScreen(padding: PaddingValues) {
    val context = LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize().padding(padding).statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    ) {
        item {
            Text("LYVORA∞", color = Pearl, letterSpacing = 5.sp, fontSize = 13.sp)
            Text("Hear everything.", color = Pearl, fontSize = 34.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
            Text("Without limits.", color = Lyvora, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Lossless sound, offline listening and an uninterrupted universe shaped around you.",
                color = Mist,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 12.dp, bottom = 28.dp)
            )
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(235.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF17102B), Color(0xFF5A38C9), Color(0xFF17102B))))
            ) {
                Canvas(Modifier.fillMaxSize().blur(8.dp)) {
                    repeat(5) { index ->
                        val radius = size.minDimension * (.16f + index * .095f)
                        drawCircle(Color.White.copy(.07f), radius, center)
                    }
                    drawCircle(Pulse.copy(.28f), size.minDimension * .23f, center)
                }
                Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("∞", color = Pearl, fontSize = 58.sp, fontWeight = FontWeight.Light)
                    Text("ONE MONTH ON US", color = Pearl, fontSize = 11.sp, letterSpacing = 2.sp)
                    Text("Then $5.99 / month", color = Pearl.copy(.62f), fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                }
            }
        }
        item {
            Column(Modifier.padding(vertical = 25.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                PremiumFeature("Lossless audio", "Hear every detail up to studio quality")
                PremiumFeature("Offline universe", "Take albums and playlists anywhere")
                PremiumFeature("No interruptions", "Music without ads or limits")
                PremiumFeature("Infinite skips", "Stay in control of every session")
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().height(58.dp).clickable {
                    Toast.makeText(context, "Premium checkout will open securely", Toast.LENGTH_SHORT).show()
                },
                color = Pearl,
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Start free month", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PremiumFeature(title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = Lyvora.copy(.16f), modifier = Modifier.size(42.dp)) {
            Icon(Icons.Filled.Star, null, tint = Lyvora, modifier = Modifier.padding(11.dp))
        }
        Column(Modifier.padding(start = 13.dp)) {
            Text(title, color = Pearl, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Mist, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MiniPlayer(mix: Mix, playing: Boolean, positionMs: Int, durationMs: Int, onToggle: () -> Unit, onNext: () -> Unit, onOpen: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 10.dp, vertical = 4.dp).clickable { onOpen() },
        shape = RoundedCornerShape(20.dp),
        color = mix.colors.first().copy(alpha = .2f).compositeOver(Color(0xF2171422)),
        tonalElevation = 0.dp
    ) {
        Box {
         Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RemoteArtwork(mix.artwork, mix.colors, mix.title, Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(mix.title, color = Pearl, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(mix.subtitle, color = Mist, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggle) { Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Pearl) }
            IconButton(onClick = onNext) { Icon(Icons.Filled.SkipNext, "Next track", tint = Pearl) }
         }
         Canvas(Modifier.fillMaxWidth().height(3.dp).align(Alignment.BottomCenter)) {
             drawRect(Color.White.copy(.12f))
             drawRect(Brush.horizontalGradient(mix.colors), size = Size(size.width * (positionMs.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f), size.height))
         }
        }
    }
}

@Composable
private fun LyvoraNavigation(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        "Home" to Icons.Filled.Home,
        "Explore" to Icons.Filled.Search,
        "Library" to Icons.Filled.LibraryMusic,
        "Premium" to Icons.Filled.Star
    )
    NavigationBar(containerColor = Ink.copy(.97f), modifier = Modifier.navigationBarsPadding()) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selected == index,
                onClick = { onSelect(index) },
                icon = { Icon(item.second, item.first) },
                label = { Text(item.first, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Pearl,
                    selectedTextColor = Pearl,
                    indicatorColor = Lyvora.copy(.2f),
                    unselectedIconColor = Mist,
                    unselectedTextColor = Mist
                )
            )
        }
    }
}

@Composable
private fun NowPlaying(
    mix: Mix,
    playing: Boolean,
    positionMs: Int,
    durationMs: Int,
    onSeek: (Int) -> Unit,
    onToggle: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    var showLyrics by remember { mutableStateOf(false) }
    var liked by remember(mix.title) { mutableStateOf(false) }
    val infinite = rememberInfiniteTransition(label = "player-pulse")
    val pulse by infinite.animateFloat(.98f, 1.025f, infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "cover-pulse")
    Box(Modifier.fillMaxSize().background(Ink)) {
        if (mix.artwork != null) RemoteArtwork(mix.artwork, mix.colors, null, Modifier.fillMaxSize().blur(76.dp).scale(1.35f))
        else Image(painterResource(R.drawable.cover_eclipse), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().blur(76.dp).scale(1.35f))
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(mix.colors.first().copy(.22f), Ink.copy(.84f), Ink)
                )
            )
        )
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Filled.ExpandMore, "Close player", tint = Pearl) }
                Text("NOW PLAYING", color = Pearl.copy(.64f), fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f).padding(start = 18.dp))
                LyvoraOverflowMenu(mix.title)
            }
            Spacer(Modifier.height(18.dp))
            RemoteArtwork(mix.artwork, mix.colors, "${mix.title} cover", Modifier.fillMaxWidth().aspectRatio(1f).scale(if (playing) pulse else 1f).clip(RoundedCornerShape(34.dp)))
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(mix.title, color = Pearl, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                    Text(mix.subtitle, color = Pearl.copy(.58f), fontSize = 15.sp)
                }
                IconButton(onClick = { liked = !liked }) {
                    Icon(
                        if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        if (liked) "Remove from liked songs" else "Add to liked songs",
                        tint = if (liked) mix.colors.first() else Pearl,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.height(25.dp))
            Slider(
                value = positionMs.toFloat().coerceIn(0f, durationMs.coerceAtLeast(1).toFloat()),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..durationMs.coerceAtLeast(1).toFloat(),
                colors = SliderDefaults.colors(thumbColor = Pearl, activeTrackColor = mix.colors.first(), inactiveTrackColor = Color.White.copy(.2f)),
                modifier = Modifier.fillMaxWidth().height(28.dp)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatPlaybackTime(positionMs), color = Mist, fontSize = 11.sp)
                Text(formatPlaybackTime(durationMs), color = Mist, fontSize = 11.sp)
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious) { Icon(Icons.Filled.SkipPrevious, "Previous track", tint = Pearl, modifier = Modifier.size(34.dp)) }
                Surface(shape = CircleShape, color = Pearl, modifier = Modifier.size(70.dp).clickable { onToggle() }) {
                    Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Ink, modifier = Modifier.padding(19.dp))
                }
                IconButton(onClick = onNext) { Icon(Icons.Filled.SkipNext, "Next track", tint = Pearl, modifier = Modifier.size(34.dp)) }
            }
            Spacer(Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(.08f),
                modifier = Modifier.clickable { showLyrics = true }
            ) {
                Text("Lyrics", color = Pearl, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 28.dp, vertical = 11.dp))
            }
        }
        AnimatedVisibility(visible = showLyrics, enter = fadeIn(tween(320)), exit = fadeOut(tween(220))) {
            LyricsScreen(mix = mix, playing = playing, onClose = { showLyrics = false })
        }
    }
    BackHandler(showLyrics) { showLyrics = false }
}

private fun formatPlaybackTime(milliseconds: Int): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0) / 1000)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun LyricsScreen(mix: Mix, playing: Boolean, onClose: () -> Unit) {
    var document by remember(mix.title) { mutableStateOf<LyricsDocument?>(null) }
    var elapsedMs by remember(mix.title) { mutableStateOf(0L) }
    val listState = rememberLazyListState()
    LaunchedEffect(mix.title, mix.subtitle) {
        document = LyricsRepository.get(mix.title, mix.subtitle)
    }
    LaunchedEffect(playing, document) {
        while (playing && document != null) {
            delay(100)
            val end = (document?.lines?.lastOrNull()?.timeMs ?: 30_000L) + 5_000L
            elapsedMs = (elapsedMs + 100L) % end
        }
    }
    val lines = document?.lines.orEmpty()
    val activeIndex = lines.indexOfLast { it.timeMs <= elapsedMs }.coerceAtLeast(0)
    LaunchedEffect(activeIndex) {
        if (lines.isNotEmpty()) listState.animateScrollToItem((activeIndex - 1).coerceAtLeast(0))
    }
    Box(Modifier.fillMaxSize().background(Ink.copy(.94f))) {
        ReactiveBackground(true, mix.colors)
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Pearl) }
                Column(Modifier.weight(1f)) {
                    Text(mix.title, color = Pearl, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(mix.subtitle, color = Mist, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(if (playing) "LIVE" else "PAUSED", color = mix.colors.first(), fontSize = 10.sp, letterSpacing = 2.sp)
                    Text(document?.source ?: "CONNECTING", color = Mist.copy(.7f), fontSize = 8.sp, letterSpacing = 1.sp)
                }
            }
            AnimatedVisibility(document == null) {
                Text("Finding synchronized lyrics…", color = Mist, fontSize = 15.sp, modifier = Modifier.padding(top = 52.dp))
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 54.dp, bottom = 160.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                itemsIndexed(lines, key = { index, line -> "${line.timeMs}-$index" }) { index, line ->
                    val distance = kotlin.math.abs(index - activeIndex)
                    val targetScale = if (index == activeIndex) 1f else .94f
                    val lineScale by animateFloatAsState(targetScale, tween(420), label = "lyric-scale")
                    val lineColor by animateColorAsState(
                        when {
                            index == activeIndex -> Pearl
                            index < activeIndex -> Pearl.copy(.34f)
                            distance == 1 -> Pearl.copy(.48f)
                            else -> Pearl.copy(.22f)
                        }, tween(420), label = "lyric-color"
                    )
                    Text(
                        line.text,
                        color = lineColor,
                        fontSize = if (index == activeIndex) 33.sp else 25.sp,
                        lineHeight = if (index == activeIndex) 41.sp else 34.sp,
                        fontWeight = if (index == activeIndex) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth().graphicsLayer {
                            scaleX = lineScale
                            scaleY = lineScale
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, .5f)
                        }.clickable { elapsedMs = line.timeMs }
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.weight(1f).height(10.dp)) {
                    drawLine(Color.White.copy(.18f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 3.dp.toPx(), StrokeCap.Round)
                    val duration = ((lines.lastOrNull()?.timeMs ?: 30_000L) + 5_000L).coerceAtLeast(1L)
                    val progress = (elapsedMs.toFloat() / duration).coerceIn(0f, 1f)
                    drawLine(mix.colors.first(), Offset(0f, size.height / 2), Offset(size.width * progress, size.height / 2), 3.dp.toPx(), StrokeCap.Round)
                }
                Text("%d:%02d".format(elapsedMs / 60_000, (elapsedMs / 1000) % 60), color = Mist, fontSize = 11.sp, modifier = Modifier.padding(start = 14.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF05050A, widthDp = 390, heightDp = 844)
@Composable
private fun AppPreview() { LyvoraTheme { LyvoraApp() } }
