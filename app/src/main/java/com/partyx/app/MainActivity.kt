package com.partyx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import org.json.JSONObject
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private val Gold = Color(0xFFFFC928)
private val Gold2 = Color(0xFFB87516)
private val Deep = Color(0xFF1B140D)
private val Panel = Color(0xFF302216)
private val Cream = Color(0xFFFFF5E3)
private val Muted = Color(0xFFC5B49B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var lightTheme by remember { mutableStateOf(PartyXApi.isLightTheme(context)) }
            var musicEnabled by remember { mutableStateOf(PartyXApi.isMusicEnabled(context)) }
            var musicVolume by remember { mutableFloatStateOf(PartyXApi.musicVolume(context)) }
            val music = remember { PartyXMusic() }
            LaunchedEffect(musicEnabled) {
                if (musicEnabled) music.start() else music.stop()
            }
            LaunchedEffect(musicVolume) { music.setVolume(musicVolume) }
            DisposableEffect(Unit) { onDispose { music.release() } }
            MaterialTheme(
                colorScheme = if (lightTheme) lightColorScheme(primary = Color(0xFF9A610F), background = Color(0xFFF5EBDD), surface = Color(0xFFFFFAF1))
                    else darkColorScheme(primary = Gold, background = Deep, surface = Panel)
            ) {
                PartyXApp(
                    lightTheme = lightTheme,
                    musicEnabled = musicEnabled,
                    musicVolume = musicVolume,
                    onThemeChanged = { lightTheme = it; PartyXApi.saveLightTheme(context, it) },
                    onMusicChanged = { musicEnabled = it; PartyXApi.saveMusicEnabled(context, it) },
                    onMusicVolumeChanged = { musicVolume = it; PartyXApi.saveMusicVolume(context, it) }
                )
            }
        }
    }
}

private data class Game(val name: String, val icon: String, val players: String, val color: Color)
private val games = listOf(
    Game("مافیا", "mafia", "۲ تا ۱۰", Color(0xFF9B4438)),
    Game("دوز", "tic", "۲ نفر", Color(0xFF5474B8)),
    Game("منچ", "ludo", "۲ تا ۴", Color(0xFF4D9A70)),
    Game("دار کلمات", "words", "۱ تا ۸", Color(0xFFB1843B)),
    Game("چهار در یک خط", "connect", "۲ نفر", Color(0xFF4C94B8)),
    Game("اونو", "uno", "۲ تا ۱۰", Color(0xFF8764B8)),
    Game("اسم و فامیل", "name", "۲ تا ۸", Color(0xFFB18A49)),
    Game("نقاشی و حدس", "draw", "۲ تا ۸", Color(0xFF8A9B58))
)

@Composable
fun PartyXApp(lightTheme: Boolean, musicEnabled: Boolean, musicVolume: Float, onThemeChanged: (Boolean) -> Unit, onMusicChanged: (Boolean) -> Unit, onMusicVolumeChanged: (Float) -> Unit) {
    val context = LocalContext.current
    var authenticated by remember { mutableStateOf(PartyXApi.token(context).isNotBlank()) }
    var activeGame by remember { mutableStateOf("مافیا") }
    var matchedGameName by remember { mutableStateOf("مافیا") }
    var matchedGameId by remember { mutableStateOf("") }
    var resumeMatchId by remember { mutableStateOf(context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE).getString("matchId", "") ?: "") }
    var resumeMatchGame by remember { mutableStateOf(context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE).getString("game", "") ?: "") }
    var resumeMatchUntil by remember { mutableLongStateOf(context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE).getLong("until", 0L)) }
    var page by remember { mutableStateOf("خانه") }
    var selectedGame by remember { mutableStateOf<String?>(null) }
    var playerProfile by remember { mutableStateOf<JSONObject?>(null) }
    var mandatoryUpdate by remember { mutableStateOf(false) }
    var mandatoryManifest by remember { mutableStateOf<JSONObject?>(null) }
    var optionalUpdateManifest by remember { mutableStateOf<JSONObject?>(null) }
    var maintenanceMode by remember { mutableStateOf(false) }
    var serverUnavailable by remember { mutableStateOf("") }
    var serverCheckComplete by remember { mutableStateOf(false) }
    var retryServerCheck by remember { mutableIntStateOf(0) }
    LaunchedEffect(retryServerCheck) {
        // Keep the currently selected endpoint when it is healthy; only fail over when it stops responding.
        PartyXApi.selectFirstWorkingEndpoint(context)
        val manifest = withContext(Dispatchers.IO) {
            try {
                val base = PartyXApi.server(context).trim().removeSuffix("/")
                if(base.length < 9) null else {
                    val connection = (URL(base + "/update/latest.json").openConnection() as HttpURLConnection).apply { connectTimeout=2500; readTimeout=2500 }
                    val result = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                    connection.disconnect()
                    result
                }
            } catch (_: Exception) { null }
        }
        if(manifest != null && manifest.optInt("versionCode", 0) > BuildConfig.VERSION_CODE) {
            if (manifest.optBoolean("forceUpdate", false)) {
                mandatoryManifest = manifest
                mandatoryUpdate = true
            } else {
                optionalUpdateManifest = manifest
            }
        }
        val serverConfig = withContext(Dispatchers.IO) {
            try {
                val base = PartyXApi.server(context).trim().removeSuffix("/")
                val connection = (URL(base + "/api/config").openConnection() as HttpURLConnection).apply { connectTimeout=2500; readTimeout=2500 }
                val result = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                connection.disconnect()
                result
            } catch (_: Exception) { null }
        }
        maintenanceMode = serverConfig?.optBoolean("maintenanceMode",false) == true
        serverUnavailable = if(serverConfig == null) PartyXApi.connectionHint(context) else ""
        serverCheckComplete = true
    }
    LaunchedEffect(authenticated) {
        if (authenticated) {
            try { playerProfile = PartyXApi.request(context, "/api/profile") }
            catch (_: Exception) { playerProfile = null }
            while (authenticated) {
                try {
                    PartyXApi.request(context, "/api/presence/heartbeat", JSONObject())
                    playerProfile = PartyXApi.request(context, "/api/profile")
                } catch (_: Exception) { }
                delay(15_000)
            }
        }
    }
    if(!serverCheckComplete) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.fillMaxSize().background(Deep).padding(24.dp),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color=Gold)
                    Text("در حال بررسی اتصال به سرور...",color=Cream,fontSize=15.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=18.dp))
                }
            }
        }
        return
    }
    if(mandatoryUpdate) {
        UpdatePage(onBack = {}, mandatory = true, initialInfo = mandatoryManifest)
        return
    }
    if(optionalUpdateManifest != null) {
        UpdatePage(onBack = { optionalUpdateManifest = null }, mandatory = false, initialInfo = optionalUpdateManifest)
        return
    }
    if(maintenanceMode) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.fillMaxSize().background(Deep).padding(28.dp),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Build,null,tint=Gold,modifier=Modifier.size(58.dp))
                    Text("سرور در حال تعمیر است",color=Gold,fontSize=23.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=18.dp))
                    Text("مدیریت سرور موقتاً بازی را متوقف کرده است. پس از پایان تعمیرات دوباره وارد شو.",color=Cream,fontSize=14.sp,textAlign=TextAlign.Center,modifier=Modifier.padding(top=10.dp))
                }
            }
        }
        return
    }
    if(serverUnavailable.isNotBlank() && authenticated) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF171B22), Deep, Color(0xFF0D1015)))).padding(26.dp),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CloudOff,null,tint=Gold,modifier=Modifier.size(62.dp))
                    Text("اتصال برقرار نشد",color=Gold,fontSize=24.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=16.dp))
                    Text(serverUnavailable,color=Cream,fontSize=14.sp,textAlign=TextAlign.Center,modifier=Modifier.padding(top=10.dp))
                    Button(onClick={serverCheckComplete=false;serverUnavailable="";retryServerCheck++},modifier=Modifier.fillMaxWidth().padding(top=20.dp),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Color.Black)) {
                        Icon(Icons.Default.Refresh,null); Spacer(Modifier.width(7.dp)); Text("تلاش دوباره")
                    }
                    TextButton(onClick={PartyXApi.clearSession(context);authenticated=false;serverUnavailable=""}) { Text("ورود با حساب دیگر",color=Muted) }
                }
            }
        }
        return
    }
    if (!authenticated) {
        PartyXAuthPage(onAuthenticated = { serverUnavailable=""; serverCheckComplete=true; authenticated = true }, connectionMessage = serverUnavailable)
        return
    }
    if (page == "اتاق بازی") {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            PartyXGameSessionPage(
                game = matchedGameName,
                matchId = matchedGameId,
                onBack = {
                    val saved = context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE)
                    resumeMatchId = saved.getString("matchId", "") ?: ""
                    resumeMatchGame = saved.getString("game", matchedGameName) ?: matchedGameName
                    resumeMatchUntil = saved.getLong("until", 0L)
                    page = "خانه"
                },
                musicEnabled = musicEnabled,
                musicVolume = musicVolume,
                onMusicChanged = onMusicChanged,
                onMusicVolumeChanged = onMusicVolumeChanged,
                onProfileUpdated = { playerProfile = it }
            )
        }
        return
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val pageBg = if (lightTheme) Color(0xFFF4EBDD) else Color(0xFF17110B)
        val cardBg = if (lightTheme) Color(0xFFFFF8EC) else Color(0xFF2A1D12)
        val primaryText = if (lightTheme) Color(0xFF2B2116) else Color(0xFFF5F2EA)
        val secondaryText = if (lightTheme) Color(0xFF8A755C) else Color(0xFFC5B49B)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
            if (lightTheme) Color(0xFF3A2919) else Color(0xFF342416),
            pageBg, if (lightTheme) Color(0xFF100B07) else Color(0xFF100B07)
        )))) {
            Column(Modifier.fillMaxSize().then(if (page == "اتاق بازی") Modifier else Modifier.padding(horizontal = 15.dp))) {
                if (page != "خانه" && page != "اتاق بازی") {
                Surface(
                    color = cardBg.copy(alpha = .96f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, if (lightTheme) Color(0xFFE7DFD0) else Color(0xFF76532D)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(14.dp), color = Gold.copy(alpha = .15f)) {
                                Icon(Icons.Default.Person, null, tint = Gold, modifier = Modifier.padding(10.dp).size(21.dp))
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(PartyXApi.username(context), color = primaryText, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
                                Text(playerProfile?.let { "لول ${it.optInt("level", 1)}  •  ${it.optInt("xp")} XP" } ?: "در حال دریافت حساب...", color = secondaryText, fontSize = 10.sp)
                            }
                            IconButton(onClick = { page = "چت" }) {
                                Icon(Icons.Default.NotificationsNone, null, tint = secondaryText)
                            }
                            IconButton(onClick = { page = "تنظیمات" }) {
                                Icon(Icons.Default.Settings, null, tint = secondaryText)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Surface(Modifier.weight(1f), color = Gold.copy(alpha = .13f), shape = RoundedCornerShape(11.dp), border = BorderStroke(1.dp, Gold.copy(alpha = .18f))) {
                                Row(Modifier.padding(horizontal = 9.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Default.MonetizationOn, null, tint = Gold, modifier = Modifier.size(16.dp))
                                    Text(" سکه  ${playerProfile?.optInt("coins")?.toString() ?: "—"}", color = primaryText, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                            Surface(Modifier.weight(1f), color = Color(0xFF79551F).copy(alpha = .17f), shape = RoundedCornerShape(11.dp), border = BorderStroke(1.dp, Color(0xFFC18B31).copy(alpha = .22f))) {
                                Row(Modifier.padding(horizontal = 9.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Default.Diamond, null, tint = Color(0xFFFFD98A), modifier = Modifier.size(15.dp))
                                    Text(" جم  ${playerProfile?.optInt("gems")?.toString() ?: "—"}", color = primaryText, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                            Surface(Modifier.weight(1f), color = Color(0xFF66502A).copy(alpha = .18f), shape = RoundedCornerShape(11.dp), border = BorderStroke(1.dp, Color(0xFFE0B85D).copy(alpha = .2f))) {
                                Row(Modifier.padding(horizontal = 9.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFFFD36C), modifier = Modifier.size(15.dp))
                                    Text(" جام  ${playerProfile?.optInt("trophies")?.toString() ?: "—"}", color = primaryText, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                }
                if (page == "خانه") {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        PartyXReferenceHome(
                            username = PartyXApi.username(context),
                            profile = playerProfile,
                            onSelectGame = { selected -> activeGame = selected; page = "بازی عمومی" },
                            onOpenPage = { target -> page = target },
                            activeEndpoint = PartyXApi.server(context)
                        )
                        if (resumeMatchId.isNotBlank() && System.currentTimeMillis() <= resumeMatchUntil) {
                            Surface(
                                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 12.dp, vertical = 9.dp).fillMaxWidth(),
                                color = Color(0xFF24221C),
                                shape = RoundedCornerShape(17.dp),
                                border = BorderStroke(1.dp, Gold.copy(alpha = .65f)),
                                shadowElevation = 10.dp
                            ) {
                                Row(Modifier.clickable {
                                    matchedGameId = resumeMatchId
                                    matchedGameName = resumeMatchGame
                                    activeGame = resumeMatchGame
                                    page = "اتاق بازی"
                                }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Replay, null, tint = Gold)
                                    Text("  بازگشت به مسابقه • ${resumeMatchGame}", color = Cream, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 12.sp)
                                    Text("۲ دقیقه", color = Gold, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                } else if (page == "اتاق بازی") {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        PartyXGameSessionPage(
                            game = matchedGameName,
                            matchId = matchedGameId,
                            musicEnabled = musicEnabled,
                            musicVolume = musicVolume,
                            onMusicChanged = onMusicChanged,
                            onMusicVolumeChanged = onMusicVolumeChanged,
                            onProfileUpdated = { playerProfile = it },
                            onBack = { page = "خانه" }
                        )
                    }
                } else if (page == "آپدیت") {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        UpdatePage(onBack = { page = "تنظیمات" })
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 12.dp)) {
                        PartyXOnlinePage(page, context, activeGame, onLogout = { authenticated = false }, onProfileUpdated = { playerProfile = it }, lightTheme = lightTheme, onThemeChanged = onThemeChanged, musicEnabled = musicEnabled, onMusicChanged = onMusicChanged, musicVolume = musicVolume, onMusicVolumeChanged = onMusicVolumeChanged, onOpenUpdates = { page = "آپدیت" }, onGameMatched = { matchedGame, matchId -> if (matchedGame.isBlank()) { page = "خانه" } else { matchedGameName = matchedGame; matchedGameId = matchId; activeGame = matchedGame; page = "اتاق بازی" } }, onOpenGuide = { guideGame -> if (guideGame.isBlank()) page = "خانه" else { activeGame = guideGame; page = "راهنمای بازی" } })
                    }
                }
                if (page != "اتاق بازی") Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 7.dp),
                    color = Color(0xFF21170F),
                    shape = RoundedCornerShape(23.dp),
                    border = BorderStroke(1.dp, Color(0xFFB78335).copy(alpha = .78f)),
                    shadowElevation = 16.dp
                ) {
                    Row(Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 5.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("خانه", "پیام‌ها", "فروشگاه", "رتبه‌بندی", "حساب کاربری").forEach { item ->
                            val targetPage = when (item) {
                                "حساب کاربری" -> "پروفایل"
                                "پیام‌ها" -> "چت"
                                else -> item
                            }
                            val selected = page == targetPage || (page == "اتاق بازی" && targetPage == "خانه")
                            val navIcon = when (targetPage) {
                                "خانه" -> Icons.Default.Home
                                "چت" -> Icons.Default.ChatBubbleOutline
                                "فروشگاه" -> Icons.Default.Storefront
                                "رتبه‌بندی" -> Icons.Default.EmojiEvents
                                else -> Icons.Default.Person
                            }
                            GoldenNavItem(item, navIcon, selected, Modifier.weight(1f)) { page = targetPage }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicTacToeTestPage(onBack: () -> Unit) {
    val board = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var turn by remember { mutableStateOf("X") }
    var result by remember { mutableStateOf("") }
    val wins = listOf(listOf(0,1,2),listOf(3,4,5),listOf(6,7,8),listOf(0,3,6),listOf(1,4,7),listOf(2,5,8),listOf(0,4,8),listOf(2,4,6))
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(Modifier.fillMaxSize().background(Deep).padding(18.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                TextButton(onClick=onBack) { Text("بازگشت", color=Gold) }
                Spacer(Modifier.weight(1f))
                Text("بازی دوز", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Black)
            }
            Text("محیط آزمایشی محلی؛ حرکت‌ها هنوز بین گوشی‌ها همگام نمی‌شوند.", color=Muted, fontSize=11.sp, textAlign=TextAlign.Center, modifier=Modifier.padding(vertical=12.dp))
            Text(if(result.isNotBlank()) result else "نوبت: $turn", color=Cream, fontSize=18.sp, fontWeight=FontWeight.Bold)
            Column(Modifier.fillMaxWidth().padding(top=20.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                for(row in 0..2) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        for(col in 0..2) {
                            val index=row*3+col
                            Surface(
                                modifier=Modifier.weight(1f).aspectRatio(1f).clickable(enabled=board[index].isEmpty() && result.isBlank()) {
                                    board[index]=turn
                                    val won=wins.any { line -> line.all { board[it]==turn } }
                                    if(won) result=if(turn=="X") "بازیکن X برنده شد!" else "بازیکن O برنده شد!"
                                    else if(board.none { it.isEmpty() }) result="بازی مساوی شد."
                                    else turn=if(turn=="X") "O" else "X"
                                },
                                color=Color(0xFF21140B), shape=RoundedCornerShape(16.dp),
                                border=BorderStroke(1.dp,Gold.copy(alpha=.45f)), shadowElevation=5.dp
                            ) {
                                Box(contentAlignment=Alignment.Center) {
                                    Text(board[index], color=if(board[index]=="X") Gold else Color(0xFF7AB8FF), fontSize=42.sp, fontWeight=FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
            Button(onClick={ for(i in board.indices) board[i]=""; turn="X"; result="" }, modifier=Modifier.fillMaxWidth().padding(top=18.dp)) {
                Text("شروع دوباره")
            }
        }
    }
}

@Composable private fun GameSymbol(name: String, tint: Color) {
    Canvas(Modifier.size(54.dp)) {
        val w = size.width
        val h = size.height
        val stroke = (w * .075f).coerceAtLeast(2.dp.toPx())
        val soft = tint.copy(alpha = .22f)
        when (name) {
            "mafia" -> {
                drawCircle(soft, radius=w*.43f)
                drawCircle(tint, radius=w*.29f, center=Offset(w*.5f,h*.43f), style=Stroke(stroke))
                drawCircle(tint, radius=w*.075f, center=Offset(w*.5f,h*.35f))
                drawArc(tint, 205f, 130f, false, Offset(w*.25f,h*.49f), Size(w*.5f,h*.34f), style=Stroke(stroke, cap=StrokeCap.Round))
                drawLine(tint, Offset(w*.19f,h*.17f), Offset(w*.81f,h*.17f), stroke, cap=StrokeCap.Round)
            }
            "tic" -> {
                drawRoundRect(soft, Offset(w*.08f,h*.08f), Size(w*.84f,h*.84f), androidx.compose.ui.geometry.CornerRadius(w*.15f))
                for (i in 1..2) {
                    val p=w*(.08f+i*.28f)
                    drawLine(tint, Offset(p,h*.12f), Offset(p,h*.88f), stroke, cap=StrokeCap.Round)
                    drawLine(tint, Offset(w*.12f,p), Offset(w*.88f,p), stroke, cap=StrokeCap.Round)
                }
                drawLine(Color.White, Offset(w*.2f,h*.2f), Offset(w*.42f,h*.42f), stroke*1.5f, cap=StrokeCap.Round)
                drawLine(Color.White, Offset(w*.42f,h*.2f), Offset(w*.2f,h*.42f), stroke*1.5f, cap=StrokeCap.Round)
                drawCircle(tint, w*.105f, Offset(w*.7f,h*.7f), style=Stroke(stroke*1.3f))
            }
            "ludo" -> {
                drawCircle(soft,w*.43f)
                val dots=listOf(Offset(w*.28f,h*.28f),Offset(w*.72f,h*.28f),Offset(w*.28f,h*.72f),Offset(w*.72f,h*.72f))
                dots.forEachIndexed { i,p -> drawCircle(if(i%2==0) tint else Color.White,w*.13f,p) }
                drawCircle(Color(0xFFFFE6A0),w*.105f,Offset(w*.5f,h*.5f))
            }
            "words" -> {
                drawRoundRect(soft,Offset(w*.12f,h*.13f),Size(w*.76f,h*.68f),androidx.compose.ui.geometry.CornerRadius(w*.14f))
                drawRoundRect(tint,Offset(w*.12f,h*.13f),Size(w*.76f,h*.68f),androidx.compose.ui.geometry.CornerRadius(w*.14f),style=Stroke(stroke))
                listOf(.32f,.5f,.68f).forEach { x -> drawCircle(Color.White,w*.045f,Offset(w*x,h*.39f)) }
                drawLine(tint,Offset(w*.35f,h*.83f),Offset(w*.5f,h*.7f),stroke,cap=StrokeCap.Round)
                drawLine(tint,Offset(w*.5f,h*.7f),Offset(w*.65f,h*.83f),stroke,cap=StrokeCap.Round)
            }
            "connect" -> {
                for (r in 0..2) for (c in 0..2) drawCircle(if((r+c)%2==0) tint else Color.White,w*.105f,Offset(w*(.25f+c*.25f),h*(.22f+r*.25f)))
                drawRoundRect(soft,Offset(w*.08f,h*.08f),Size(w*.84f,h*.84f),androidx.compose.ui.geometry.CornerRadius(w*.16f),style=Stroke(stroke))
            }
            "uno" -> {
                drawCircle(soft,w*.43f)
                rotate( -18f, pivot=Offset(w*.5f,h*.5f)) {
                    drawRoundRect(Color(0xFFE8483F),Offset(w*.16f,h*.24f),Size(w*.68f,h*.52f),androidx.compose.ui.geometry.CornerRadius(w*.2f))
                    drawRoundRect(Color.White,Offset(w*.23f,h*.29f),Size(w*.54f,h*.42f),androidx.compose.ui.geometry.CornerRadius(w*.17f),style=Stroke(stroke))
                    drawCircle(Color(0xFFFFD34D),w*.095f,Offset(w*.5f,h*.5f))
                }
            }
            "name" -> {
                drawRoundRect(soft,Offset(w*.12f,h*.1f),Size(w*.76f,h*.8f),androidx.compose.ui.geometry.CornerRadius(w*.13f))
                drawLine(tint,Offset(w*.27f,h*.29f),Offset(w*.73f,h*.29f),stroke*1.3f,cap=StrokeCap.Round)
                drawLine(Color.White,Offset(w*.27f,h*.48f),Offset(w*.73f,h*.48f),stroke,cap=StrokeCap.Round)
                drawLine(Color.White,Offset(w*.27f,h*.66f),Offset(w*.58f,h*.66f),stroke,cap=StrokeCap.Round)
                drawCircle(tint,w*.055f,Offset(w*.2f,h*.29f))
            }
            else -> {
                drawCircle(soft,w*.43f)
                drawCircle(tint,w*.28f,style=Stroke(stroke))
                drawCircle(Color.White,w*.12f)
                drawLine(tint,Offset(w*.5f,h*.04f),Offset(w*.5f,h*.22f),stroke,cap=StrokeCap.Round)
                drawLine(tint,Offset(w*.5f,h*.78f),Offset(w*.5f,h*.96f),stroke,cap=StrokeCap.Round)
                drawLine(tint,Offset(w*.04f,h*.5f),Offset(w*.22f,h*.5f),stroke,cap=StrokeCap.Round)
                drawLine(tint,Offset(w*.78f,h*.5f),Offset(w*.96f,h*.5f),stroke,cap=StrokeCap.Round)
            }
        }
    }
}
@Composable private fun NavSymbol(name: String, tint: Color) {
    val image = when(name) {
        "خانه" -> Icons.Default.Home
        "چت" -> Icons.Default.ChatBubbleOutline
        "رتبه‌بندی" -> Icons.Default.EmojiEvents
        "فروشگاه" -> Icons.Default.Storefront
        else -> Icons.Default.Settings
    }
    Icon(image, null, tint=tint, modifier=Modifier.size(21.dp))
}
@Composable private fun ActionTile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color = color.copy(alpha=.88f), shape = RoundedCornerShape(17.dp), modifier = modifier.height(68.dp).clickable(onClick=onClick), border = BorderStroke(1.dp, Gold.copy(alpha=.45f)), shadowElevation = 9.dp) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Icon(icon,null,tint=Color.White,modifier=Modifier.size(25.dp)); Spacer(Modifier.height(3.dp)); Text(title, color=Color.White, fontWeight=FontWeight.Bold, fontSize=11.sp) }
    }
}
@Composable private fun InfoPanel(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color=MaterialTheme.colorScheme.surface, shape=RoundedCornerShape(17.dp), modifier=modifier.height(82.dp).clickable(onClick=onClick), border=BorderStroke(1.dp,Gold.copy(alpha=.35f)), shadowElevation=6.dp) {
        Row(Modifier.fillMaxSize().padding(9.dp), verticalAlignment=Alignment.CenterVertically) {
            Surface(color=if(MaterialTheme.colorScheme.background.luminance() > .5f) Color(0xFFFFF0D2) else Color(0xFF3A2B20),shape=RoundedCornerShape(12.dp)) { Icon(icon,null,tint=Gold,modifier=Modifier.padding(8.dp).size(23.dp)) }
            Column(Modifier.weight(1f).padding(horizontal=7.dp)) { Text(title,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.Bold,fontSize=13.sp); Text(subtitle,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.65f),fontSize=9.sp,maxLines=2) }
            Icon(Icons.Default.ChevronLeft,null,tint=Gold,modifier=Modifier.size(19.dp))
        }
    }
}


@Composable
private fun GoldenNavItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        if (selected) Color(0xFFFFD45C) else Color(0xFFBDA98D),
        animationSpec = spring(stiffness = 520f),
        label = "navTint"
    )
    val scale by animateFloatAsState(
        if (selected) 1.055f else 1f,
        animationSpec = spring(dampingRatio = .62f, stiffness = 420f),
        label = "navScale"
    )
    Column(
        modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFF59401F), Color(0xFF382515)))
                else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
                RoundedCornerShape(16.dp)
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(if (selected) 24.dp else 21.dp))
        Text(title, color = tint, fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
            maxLines = 1, modifier = Modifier.padding(top = 4.dp))
        if (selected) {
            Spacer(Modifier.height(3.dp))
            Box(Modifier.width(18.dp).height(2.dp).background(Color(0xFFFFD45C), RoundedCornerShape(4.dp)))
        }
    }
}
