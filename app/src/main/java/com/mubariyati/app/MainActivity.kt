package com.mubariyati.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

private val Night = Color(0xFF08110F)
private val Panel = Color(0xFF111E1A)
private val Green = Color(0xFF43D6A0)
private val Muted = Color(0xFF91A49B)
private data class Source(val name: String, val site: String, val url: String)
private val sources = listOf(
    Source("آرام 1", "majedsport.lat", "https://majedsport.lat/"),
    Source("آرام 2", "syrianlive.org", "https://syrianlive.org/matches-today/"),
    Source("آرام 3", "yalla7.site", "https://yalla7.site/"),
    Source("آرام 4", "yallashootmatch.com", "https://yallashootmatch.com/"),
    Source("آرام 5", "yacine.site", "https://yacine.site/"),
    Source("آرام 6", "arkooora.com", "https://arkooora.com/"),
    Source("آرام 7", "uefa-koora.net", "https://uefa-koora.net/"),
    Source("آرام 8", "livesporthd.online", "https://livesporthd.online/"),
    Source("آرام 9", "kora-tv.tv", "https://kora-tv.tv/"),
    Source("آرام 10", "kora4w.com", "https://kora4w.com/")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 17, 15)
        window.navigationBarColor = android.graphics.Color.rgb(8, 17, 15)
        setContent { MubariyatiApp() }
    }
}

@Composable
private fun MubariyatiApp() {
    var selected by remember { mutableStateOf<Source?>(null) }
    var playing by remember { mutableStateOf(false) }
    var streamUrl by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var fullscreen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val player = remember {
        ExoPlayer.Builder(context).build().apply { playWhenReady = false }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    BackHandler(selected != null || playing) {
        if (playing) {
            playing = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else selected = null
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Green, onPrimary = Night, background = Night,
        surface = Panel, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            when {
                playing -> PlayerScreen(
                    player = player, url = streamUrl, onExit = {
                        playing = false
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }, onFullscreen = { enabled ->
                        fullscreen = enabled
                        activity?.requestedOrientation = if (enabled)
                            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }, fullscreen = fullscreen
                )
                selected != null -> SourceScreen(
                    source = selected!!,
                    onBack = { selected = null },
                    onOpenSite = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(selected!!.url)))
                    },
                    onPlay = { url ->
                        val parsed = Uri.parse(url.trim())
                        if (parsed.scheme !in listOf("https", "http") || parsed.host.isNullOrBlank()) {
                            error = "أدخل رابط بث مباشر صحيحًا يبدأ بـ https://"
                        } else {
                            error = null
                            streamUrl = url.trim()
                            player.setMediaItem(MediaItem.fromUri(streamUrl))
                            player.prepare()
                            player.play()
                            playing = true
                        }
                    }, error = error
                )
                else -> HomeScreen(onSelect = { selected = it })
            }
        }
    }
}

@Composable
private fun HomeScreen(onSelect: (Source) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(Green.copy(alpha = .14f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.SportsSoccer, null, tint = Green, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("مبارياتي", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("دليلك للمشاهدة المباشرة", color = Muted, fontSize = 13.sp)
            }
            Icon(Icons.Default.Tune, "الإعدادات", tint = Muted)
        }
        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("أهلاً بك", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("اختر قسماً لعرض بيانات المباريات المرخّصة.", color = Muted, fontSize = 13.sp)
            }
            Icon(Icons.Default.LiveTv, null, tint = Green, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text("الأقسام", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text("مصادرك المفضّلة مرتبة في مكان واحد", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(sources) { source ->
                Row(
                    Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp))
                        .clickable { onSelect(source) }.padding(horizontal = 15.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).background(Green.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SportsSoccer, null, tint = Green, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(source.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(source.site, color = Muted, fontSize = 12.sp)
                    }
                    Text("فتح القسم", color = Green, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SourceScreen(source: Source, onBack: () -> Unit, onOpenSite: () -> Unit, onPlay: (String) -> Unit, error: String?) {
    var url by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "رجوع", tint = Color.White) }
            Column {
                Text(source.name, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(source.site, color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("قائمة المباريات", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("يمكنك زيارة الموقع المرتبط بهذا القسم. ستُفتح صفحته في المتصفح.", color = Muted, lineHeight = 21.sp, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onOpenSite, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)) {
                    Text("زيارة ${source.site}")
                }
                Text("جدول المباريات ومشغّل الموقع يعرضهما الموقع نفسه، وليس التطبيق.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("مشاهدة بث مرخّص", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("الصق رابط HLS أو MP4 مباشرًا لديك تصريح ببثه.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("رابط البث المباشر") }, placeholder = { Text("https://example.com/live.m3u8") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF34443D),
                        focusedLabelColor = Green, unfocusedLabelColor = Muted,
                        cursorColor = Green
                    )
                )
                if (error != null) Text(error, color = Color(0xFFFF8B8B), fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                Spacer(Modifier.height(14.dp))
                Button(onClick = { onPlay(url) }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                    Icon(Icons.Default.PlayArrow, null, tint = Night)
                    Spacer(Modifier.width(6.dp))
                    Text("تشغيل داخل التطبيق", color = Night, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("يعمل المشغّل مع الروابط المباشرة التي يسمح مزوّدها بالتشغيل داخل التطبيقات.", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
    }
}

@Composable
private fun PlayerScreen(player: ExoPlayer, url: String, onExit: () -> Unit, onFullscreen: (Boolean) -> Unit, fullscreen: Boolean) {
    var isPlaying by remember { mutableStateOf(player.isPlaying) }
    var position by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(player) {
        while (true) {
            isPlaying = player.isPlaying
            val duration = player.duration
            position = if (duration > 0) (player.currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f
            delay(500)
        }
    }
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(Modifier.fillMaxWidth().background(Night).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onExit) { Icon(Icons.Default.ArrowBack, "رجوع", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("مشغل مبارياتي", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("بث مباشر • جودة تلقائية", color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.Settings, "إعدادات البث", tint = Muted, modifier = Modifier.padding(end = 12.dp))
        }
        Box(Modifier.fillMaxWidth().weight(1f).background(Color.Black), contentAlignment = Alignment.Center) {
            AndroidView(factory = { viewContext ->
                PlayerView(viewContext).apply {
                    this.player = player
                    useController = false
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                }
            }, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
            if (player.playbackState == Player.STATE_BUFFERING) CircularProgressIndicator(color = Green)
        }
        Column(Modifier.fillMaxWidth().background(Night).padding(horizontal = 20.dp, vertical = 16.dp)) {
            if (player.duration > 0) {
                Slider(value = position, onValueChange = { fraction ->
                    val duration = player.duration
                    if (duration > 0) player.seekTo((duration * fraction).toLong())
                }, colors = SliderDefaults.colors(thumbColor = Green, activeTrackColor = Green, inactiveTrackColor = Color(0xFF36423D)))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("مباشر", color = Green, fontSize = 12.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { onFullscreen(!fullscreen) }) { Text(if (fullscreen) "ملاءمة الشاشة" else "عرض أفقي", color = Muted) }
                FilledIconButton(onClick = {
                    if (isPlaying) player.pause() else player.play()
                    isPlaying = player.isPlaying
                }, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Green)) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "إيقاف مؤقت" else "تشغيل", tint = Night)
                }
            }
            Text("الجودة: تلقائية حسب ما يتيحه البث", color = Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp))
        }
    }
}
