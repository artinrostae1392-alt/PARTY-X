package com.partyx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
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
import java.io.File

private val Gold = Color(0xFFFFC857)
private val Gold2 = Color(0xFFFFA928)
private val Deep = Color(0xFF080D1C)
private val Panel = Color(0xFF282116)
private val Cream = Color(0xFFFFF2D4)
private val Muted = Color(0xFFC6AD78)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val crashFile = File(filesDir, "partyx_last_crash.txt")
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                crashFile.writeText(
                    "PARTY X crash report\nThread: ${thread.name}\nAndroid: ${android.os.Build.VERSION.RELEASE}\n\n${throwable.stackTraceToString()}"
                )
            }
            if (previousHandler != null) previousHandler.uncaughtException(thread, throwable)
            else {
                android.os.Process.killProcess(android.os.Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
            var crashReport by remember {
                mutableStateOf(runCatching { if (crashFile.exists()) crashFile.readText() else "" }.getOrDefault(""))
            }
            var lightTheme by remember { mutableStateOf(PartyXApi.isLightTheme(context)) }
            var musicEnabled by remember { mutableStateOf(PartyXApi.isMusicEnabled(context)) }
            var musicVolume by remember { mutableFloatStateOf(PartyXApi.musicVolume(context)) }
            var soundEffectsEnabled by remember { mutableStateOf(PartyXApi.areSoundEffectsEnabled(context)) }
            var soundEffectsVolume by remember { mutableFloatStateOf(PartyXApi.soundEffectsVolume(context)) }
            var visualEffectsEnabled by remember { mutableStateOf(PartyXApi.areVisualEffectsEnabled(context)) }
            val music = remember { PartyXMusic() }
            val soundEffects = remember { PartyXSoundEffects() }
            LaunchedEffect(musicEnabled) {
                if (musicEnabled) music.start() else music.stop()
            }
            LaunchedEffect(musicVolume) { music.setVolume(musicVolume) }
            LaunchedEffect(soundEffectsVolume) { soundEffects.setVolume(soundEffectsVolume) }
            DisposableEffect(Unit) { onDispose { music.release(); soundEffects.release() } }
            MaterialTheme(
                colorScheme = if (lightTheme) lightColorScheme(primary = Gold, secondary = Color(0xFFFFA928), background = Color(0xFFFFF8E8), surface = Color(0xFFFFFEFA)) else androidx.compose.material3.darkColorScheme(primary = Gold, secondary = Color(0xFFFFA928), background = Color(0xFF17130D), surface = Color(0xFF282116), onPrimary = Color(0xFF2B1D08), onBackground = Color(0xFFFFF2D4), onSurface = Color(0xFFFFF2D4))
            ) {
                Box(Modifier.fillMaxSize()) {
                PartyXApp(
                    lightTheme = lightTheme,
                    musicEnabled = musicEnabled,
                    musicVolume = musicVolume,
                    soundEffectsEnabled = soundEffectsEnabled,
                    soundEffectsVolume = soundEffectsVolume,
                    visualEffectsEnabled = visualEffectsEnabled,
                    onThemeChanged = { lightTheme = it; PartyXApi.saveLightTheme(context, it) },
                    onMusicChanged = { musicEnabled = it; PartyXApi.saveMusicEnabled(context, it) },
                    onMusicVolumeChanged = { musicVolume = it; PartyXApi.saveMusicVolume(context, it) },
                    onSoundEffectsChanged = { soundEffectsEnabled = it; PartyXApi.saveSoundEffectsEnabled(context, it) },
                    onSoundEffectsVolumeChanged = { soundEffectsVolume = it; PartyXApi.saveSoundEffectsVolume(context, it) },
                    onVisualEffectsChanged = { visualEffectsEnabled = it; PartyXApi.saveVisualEffectsEnabled(context, it) },
                    onPlayUiSound = { if (soundEffectsEnabled) soundEffects.click() },
                    onPlayGameStart = { if (soundEffectsEnabled) soundEffects.gameStart() },
                    onPlayGameEvent = { if (soundEffectsEnabled) soundEffects.card() },
                    onPlayGameResult = { won -> if (soundEffectsEnabled) { if (won) soundEffects.win() else soundEffects.lose() } }
                )
                if (crashReport.isNotBlank()) {
                    AlertDialog(
                        onDismissRequest = {},
                        title = { Text("گزارش کرش قبلی PARTY X") },
                        text = {
                            Column(Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                                Text("برای پیدا کردن علت واقعی کرش، این گزارش را کپی و همین‌جا ارسال کن.")
                                Text(crashReport.take(12000), modifier = Modifier.padding(top = 8.dp), fontSize = 10.sp)
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(crashReport))
                                crashFile.delete()
                                crashReport = ""
                            }) { Text("کپی گزارش و بستن") }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                crashFile.delete()
                                crashReport = ""
                            }) { Text("فعلاً بستن") }
                        }
                    )
                }
                }
            }
        }
    }
}

private data class Game(val name: String, val icon: String, val players: String, val color: Color)
private val games = listOf(
    Game("مافیا", "mafia", "۲ تا ۱۰", Gold),
    Game("دوز", "tic", "۲ نفر", Gold),
    Game("منچ", "ludo", "۲ تا ۴", Gold),
    Game("دار کلمات", "words", "۱ تا ۸", Color(0xFFE0A52E)),
    Game("چهار در یک خط", "connect", "۲ نفر", Gold),
    Game("اونو", "uno", "۲ تا ۱۰", Gold),
    Game("اسم و فامیل", "name", "۲ تا ۸", Color(0xFFFFC857)),
    Game("نقاشی و حدس", "draw", "۲ تا ۸", Gold)
)

@Composable
fun PartyXApp(
    lightTheme: Boolean,
    musicEnabled: Boolean,
    musicVolume: Float,
    soundEffectsEnabled: Boolean,
    soundEffectsVolume: Float,
    visualEffectsEnabled: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onMusicChanged: (Boolean) -> Unit,
    onMusicVolumeChanged: (Float) -> Unit,
    onSoundEffectsChanged: (Boolean) -> Unit,
    onSoundEffectsVolumeChanged: (Float) -> Unit,
    onVisualEffectsChanged: (Boolean) -> Unit,
    onPlayUiSound: () -> Unit,
    onPlayGameStart: () -> Unit,
    onPlayGameEvent: () -> Unit,
    onPlayGameResult: (Boolean) -> Unit
) {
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
    var globalOnlinePlayers by remember { mutableIntStateOf(0) }
    var mandatoryUpdate by remember { mutableStateOf(false) }
    var mandatoryManifest by remember { mutableStateOf<JSONObject?>(null) }
    var optionalUpdateManifest by remember { mutableStateOf<JSONObject?>(null) }
    var maintenanceMode by remember { mutableStateOf(false) }
    var serverUnavailable by remember { mutableStateOf("") }
    var serverCheckComplete by remember { mutableStateOf(false) }
    var connectionSettingsOpen by remember { mutableStateOf(false) }
    var retryServerCheck by remember { mutableIntStateOf(0) }
    var pendingMatchName by remember { mutableStateOf("") }
    var pendingMatchId by remember { mutableStateOf("") }
    var entryAnnouncement by remember { mutableStateOf<JSONObject?>(null) }
    var liveServerNotice by remember { mutableStateOf<JSONObject?>(null) }
    var noticeSeconds by remember { mutableIntStateOf(0) }
    var lastSoundPage by remember { mutableStateOf(page) }
    LaunchedEffect(page) {
        if (lastSoundPage != page) {
            if (soundEffectsEnabled) { if (page == "اتاق بازی") onPlayGameStart() else onPlayUiSound() }
            lastSoundPage = page
        }
    }
    LaunchedEffect(retryServerCheck, connectionSettingsOpen) {
        if (connectionSettingsOpen) {
            serverCheckComplete = false
            return@LaunchedEffect
        }
        // Scan every known endpoint and only continue startup after a real PARTY X API responds.
        val activeEndpoint = PartyXApi.selectFirstWorkingEndpoint(context)
        if (activeEndpoint == null) {
            serverUnavailable = PartyXApi.connectionHint(context)
            serverCheckComplete = true
            return@LaunchedEffect
        }
        val manifest = withContext(Dispatchers.IO) {
            try {
                val base = activeEndpoint.trim().removeSuffix("/")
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
                val base = activeEndpoint.trim().removeSuffix("/")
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
    LaunchedEffect(authenticated, serverCheckComplete) {
        while (authenticated && serverCheckComplete) {
            try {
                val status = PartyXApi.request(context, "/api/announcements")
                liveServerNotice = status
                val remaining = status.optLong("remainingMs", 0L)
                noticeSeconds = if (remaining > 0L) ((remaining + 999L) / 1000L).toInt() else 0
                if (status.optBoolean("countdownFinished", false)) maintenanceMode = true
            } catch (_: Exception) { }
            if (authenticated && serverCheckComplete) delay(1000)
        }
    }
    LaunchedEffect(pendingMatchId, serverCheckComplete) {
        if (pendingMatchId.isNotBlank() && serverCheckComplete) {
            val gameName = pendingMatchName
            val matchId = pendingMatchId
            val notice = try { PartyXApi.request(context, "/api/announcements") } catch (_: Exception) { JSONObject() }
            val target = notice.optString("game", "همه بازی‌ها")
            val applies = notice.optBoolean("enabled", false) &&
                notice.optBoolean("showOnGameEntry", true) &&
                (target == "همه بازی‌ها" || target == gameName)
            if (applies && notice.optString("message").isNotBlank()) {
                entryAnnouncement = JSONObject(notice.toString())
            } else {
                matchedGameName = gameName
                matchedGameId = matchId
                activeGame = gameName
                page = "اتاق بازی"
                pendingMatchId = ""
            }
        }
    }
    LaunchedEffect(authenticated, serverCheckComplete) {
        if (authenticated && serverCheckComplete) {
            try {
                val initialProfile = PartyXApi.request(context, "/api/profile")
                if (initialProfile.optString("error") == "unauthorized") {
                    PartyXApi.clearSession(context)
                    authenticated = false
                    return@LaunchedEffect
                }
                playerProfile = initialProfile
            } catch (_: Exception) { playerProfile = null }
            while (authenticated) {
                try {
                    val heartbeat = PartyXApi.request(context, "/api/presence/heartbeat", JSONObject())
                    if (heartbeat.has("onlineUsers")) globalOnlinePlayers = heartbeat.optInt("onlineUsers").coerceAtLeast(0)
                    if (heartbeat.optString("error") == "unauthorized") {
                        PartyXApi.clearSession(context)
                        authenticated = false
                        break
                    }
                    val latestProfile = PartyXApi.request(context, "/api/profile")
                    if (latestProfile.optString("error") == "unauthorized") {
                        PartyXApi.clearSession(context)
                        authenticated = false
                        break
                    }
                    playerProfile = latestProfile
                } catch (_: Exception) { }
                if (authenticated) delay(15_000)
            }
        }
    }
    if(!serverCheckComplete) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            PartyXLoadingPage(
                currentEndpoint = PartyXApi.server(context),
                lightTheme = lightTheme,
                onConnectionSettingsVisibilityChanged = { opening ->
                    connectionSettingsOpen = opening
                    if (!opening) {
                        serverUnavailable = ""
                        serverCheckComplete = false
                        retryServerCheck++
                    }
                },
                onApplyEndpoint = { endpoint ->
                    PartyXApi.saveServer(context, endpoint)
                    serverUnavailable = ""
                }
            )
        }
        return
    }
    if(mandatoryUpdate) {
        UpdatePage(onBack = {}, mandatory = true, initialInfo = mandatoryManifest, lightTheme = lightTheme)
        return
    }
    if(optionalUpdateManifest != null) {
        UpdatePage(onBack = { optionalUpdateManifest = null }, mandatory = false, initialInfo = optionalUpdateManifest, lightTheme = lightTheme)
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
        PartyXAuthPage(onAuthenticated = { serverUnavailable=""; serverCheckComplete=true; authenticated = true }, connectionMessage = serverUnavailable, lightTheme = lightTheme)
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
                soundEffectsEnabled = soundEffectsEnabled,
                soundEffectsVolume = soundEffectsVolume,
                onSoundEffectsChanged = onSoundEffectsChanged,
                onSoundEffectsVolumeChanged = onSoundEffectsVolumeChanged,
                onProfileUpdated = { playerProfile = it },
                onPlayUiSound = onPlayUiSound,
                onPlayGameEvent = onPlayGameEvent,
                onPlayGameResult = onPlayGameResult,
                lightTheme = lightTheme
            )
        }
        return
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val pageBg = if (lightTheme) Color(0xFFFFF8E9) else Color(0xFF10100E)
        val cardBg = if (lightTheme) Color(0xFFFFFFFF) else Color(0xFF211F1A)
        val primaryText = if (lightTheme) Color(0xFF241B0D) else Color(0xFFFFF9ED)
        val secondaryText = if (lightTheme) Color(0xFF6D604A) else Color(0xFFC9BEA5)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFF1D1), pageBg, Color(0xFFFFF8E8)) else listOf(Color(0xFF211A0F), pageBg, Color(0xFF100D08))))) {
            Column(Modifier.fillMaxSize().then(if (page == "اتاق بازی") Modifier else Modifier.padding(horizontal = 15.dp))) {
                if (page != "خانه" && page != "اتاق بازی") {
                    Surface(
                        color=if(lightTheme) Color.White else Color(0xFF282116),
                        shape=RoundedCornerShape(17.dp),
                        border=BorderStroke(1.dp,if(lightTheme) Color(0xFFEED9A6) else Color(0xFF8B6B2B).copy(alpha=.42f)),
                        modifier=Modifier.fillMaxWidth().padding(top=10.dp,bottom=9.dp)
                    ) {
                        Row(
                            Modifier.background(if(lightTheme) Brush.horizontalGradient(listOf(Color.White,Color(0xFFFFF4D6))) else Brush.horizontalGradient(listOf(Color(0xFF342A18),Color(0xFF241D12),Color(0xFF302516))))
                                .padding(horizontal=13.dp,vertical=12.dp),
                            verticalAlignment=Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier=Modifier.size(42.dp).clickable { page="خانه" },
                                color=if(lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18),shape=RoundedCornerShape(14.dp),
                                border=BorderStroke(1.dp,Color(0xFFFFC857).copy(alpha=.35f))
                            ) { Box(contentAlignment=Alignment.Center) { Icon(Icons.Default.ArrowForward,null,tint=Gold,modifier=Modifier.size(20.dp)) } }
                            Column(Modifier.weight(1f).padding(horizontal=12.dp)) {
                                Text(page,color=primaryText,fontWeight=FontWeight.Black,fontSize=17.sp,maxLines=1)
                                Text("فضای اختصاصی تو در PARTY X",color=secondaryText,fontSize=9.sp,maxLines=1)
                            }
                            Surface(color=Color(0xFFE0A52E).copy(alpha=.12f),shape=RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.AutoAwesome,null,tint=Color(0xFFFFE2A0),modifier=Modifier.padding(10.dp).size(19.dp))
                            }
                        }
                    }
                }
                if (page == "خانه") {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        PartyXReferenceHome(
                            username = PartyXApi.username(context),
                            profile = playerProfile,
                            onlinePlayers = globalOnlinePlayers,
                            onSelectGame = { selected -> activeGame = selected; page = "بازی عمومی" },
                            onOpenPage = { target -> page = target },
                            lightTheme = lightTheme
                        )
                        if (resumeMatchId.isNotBlank() && System.currentTimeMillis() <= resumeMatchUntil) {
                            Surface(
                                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 12.dp, vertical = 9.dp).fillMaxWidth(),
                                color = if (lightTheme) Color(0xFFFFF0C9) else Color(0xFF302516),
                                shape = RoundedCornerShape(17.dp),
                                border = BorderStroke(1.dp, Gold.copy(alpha = .65f)),
                                shadowElevation = 0.dp
                            ) {
                                Row(Modifier.clickable {
                                    matchedGameId = resumeMatchId
                                    matchedGameName = resumeMatchGame
                                    activeGame = resumeMatchGame
                                    page = "اتاق بازی"
                                }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Replay, null, tint = Gold)
                                    Text("  بازگشت به مسابقه • ${resumeMatchGame}", color = if (lightTheme) Color(0xFF493716) else Color(0xFFFFF2D4), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 12.sp)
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
                            globalOnlineCount = globalOnlinePlayers,
                            musicEnabled = musicEnabled,
                            musicVolume = musicVolume,
                            onMusicChanged = onMusicChanged,
                            onMusicVolumeChanged = onMusicVolumeChanged,
                            onProfileUpdated = { playerProfile = it },
                            onPlayUiSound = onPlayUiSound,
                            onPlayGameEvent = onPlayGameEvent,
                            onPlayGameResult = onPlayGameResult,
                            soundEffectsEnabled = soundEffectsEnabled,
                            soundEffectsVolume = soundEffectsVolume,
                            onSoundEffectsChanged = onSoundEffectsChanged,
                            onSoundEffectsVolumeChanged = onSoundEffectsVolumeChanged,
                            lightTheme = lightTheme,
                            onBack = { page = "خانه" }
                        )
                    }
                } else if (page == "آپدیت") {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        UpdatePage(onBack = { page = "تنظیمات" }, lightTheme = lightTheme)
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp)) {
                        key(page) {
                            PartyXOnlinePage(
                                page = page,
                                context = context,
                                selectedGame = activeGame,
                                callbacks = PartyXOnlinePageCallbacks(
                                    onLogout = { authenticated = false },
                                    onProfileUpdated = { playerProfile = it },
                                    lightTheme = lightTheme,
                                    onThemeChanged = onThemeChanged,
                                    musicEnabled = musicEnabled,
                                    onMusicChanged = onMusicChanged,
                                    musicVolume = musicVolume,
                                    onMusicVolumeChanged = onMusicVolumeChanged,
                                    soundEffectsEnabled = soundEffectsEnabled,
                                    onSoundEffectsChanged = onSoundEffectsChanged,
                                    soundEffectsVolume = soundEffectsVolume,
                                    onSoundEffectsVolumeChanged = onSoundEffectsVolumeChanged,
                                    visualEffectsEnabled = visualEffectsEnabled,
                                    onVisualEffectsChanged = onVisualEffectsChanged,
                                    onPlayUiSound = onPlayUiSound,
                                    onOpenUpdates = { page = "آپدیت" },
                                    onGameMatched = { matchedGame, matchId ->
                                        if (matchedGame.isBlank()) page = "خانه"
                                        else { pendingMatchName = matchedGame; pendingMatchId = matchId }
                                    },
                                    onOpenGuide = { guideGame ->
                                        if (guideGame.isBlank()) page = "خانه"
                                        else { activeGame = guideGame; page = "راهنمای بازی" }
                                    },
                                    onStartEventGame = { activeGame = "نبرد موجودات"; page = "بازی عمومی" }
                                )
                            )
                        }
                    }
                }
                if (entryAnnouncement != null) {
                    val notice = entryAnnouncement!!
                    AlertDialog(
                        onDismissRequest = {},
                        icon = { Icon(Icons.Default.Campaign, null, tint = Gold, modifier = Modifier.size(30.dp)) },
                        title = { Text(notice.optString("title", "اطلاعیه PARTY X"), fontWeight = FontWeight.Black) },
                        text = { Column {
                            Text(notice.optString("message"), textAlign = TextAlign.Start)
                            if (noticeSeconds > 0) Text("زمان باقی‌مانده تا خاموشی: $noticeSeconds ثانیه", color = Color(0xFFE09A18), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        } },
                        confirmButton = {
                            TextButton(onClick = {
                                matchedGameName = pendingMatchName
                                matchedGameId = pendingMatchId
                                activeGame = pendingMatchName
                                page = "اتاق بازی"
                                pendingMatchId = ""
                                entryAnnouncement = null
                            }) { Text(notice.optString("buttonLabel", "متوجه شدم")) }
                        },
                        containerColor = if (lightTheme) Color.White else Color(0xFF282116),
                        titleContentColor = if (lightTheme) Color(0xFF302719) else Color(0xFFFFF2D4),
                        textContentColor = if (lightTheme) Color(0xFF806F54) else Color(0xFFC6AD78)
                    )
                }
                if (liveServerNotice?.optBoolean("countdownActive") == true && noticeSeconds > 0) {
                    Surface(
                        color = if (lightTheme) Color(0xFFFFE7B0) else Color(0xFF3A2A12),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Gold.copy(alpha=.65f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, null, tint = Gold)
                            val countdownText = liveServerNotice?.optString("countdownMessage")?.takeIf { it.isNotBlank() } ?: "خاموشی سرور"
                            Text("  $countdownText  •  $noticeSeconds ثانیه", color = if(lightTheme) Color(0xFF553A0C) else Color(0xFFFFE5A8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (page != "اتاق بازی") {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 9.dp),
                        color = if (lightTheme) Color(0xFFFFFEFA) else Color(0xFF201C15),
                        shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp, bottomStart = 19.dp, bottomEnd = 19.dp),
                        border = BorderStroke(1.dp, if (lightTheme) Color(0xFFE8D9B9) else Color(0xFF51442D)),
                        shadowElevation = 11.dp
                    ) {
                        Row(
                            Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 7.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple("خانه", "خانه", Icons.Default.Home),
                                Triple("فروشگاه", "فروشگاه", Icons.Default.Storefront),
                                Triple("حساب", "پروفایل", Icons.Default.Person),
                                Triple("گفت‌وگو", "چت", Icons.Default.ChatBubbleOutline),
                                Triple("تنظیمات", "تنظیمات", Icons.Default.Settings)
                            ).forEachIndexed { index, item ->
                                val selected = page == item.second
                                val activeBg = if (lightTheme) Color(0xFFFFE9A8) else Color(0xFF493719)
                                val activeFg = if (lightTheme) Color(0xFF76500A) else Color(0xFFFFD978)
                                Surface(
                                    modifier = Modifier.weight(if (selected) 1.18f else 1f).fillMaxHeight().partyXPressFeedback().clickable { page = item.second },
                                    color = if (selected) activeBg else Color.Transparent,
                                    shape = RoundedCornerShape(if (selected) 18.dp else 15.dp),
                                    border = if (selected) BorderStroke(1.dp, Gold.copy(alpha = .55f)) else null
                                ) {
                                    Column(
                                        Modifier.fillMaxSize().padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (selected) {
                                                Box(Modifier.size(31.dp).background(Color.White.copy(alpha = if (lightTheme) .58f else .08f), CircleShape))
                                            }
                                            Icon(item.third, null, tint = if (selected) activeFg else secondaryText, modifier = Modifier.size(if (selected) 21.dp else 19.dp))
                                        }
                                        Text(
                                            item.first,
                                            color = if (selected) activeFg else secondaryText,
                                            fontSize = if (selected) 9.sp else 8.sp,
                                            fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                                            modifier = Modifier.padding(top = 3.dp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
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
                drawCircle(Color(0xFFE0A52E),w*.105f,Offset(w*.5f,h*.5f))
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
                    drawCircle(Color(0xFFE0A52E),w*.095f,Offset(w*.5f,h*.5f))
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
    Surface(color = color.copy(alpha=.88f), shape = RoundedCornerShape(17.dp), modifier = modifier.height(68.dp).clickable(onClick=onClick), border = BorderStroke(1.dp, Gold.copy(alpha=.45f)), shadowElevation = 0.dp) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Icon(icon,null,tint=Color.White,modifier=Modifier.size(25.dp)); Spacer(Modifier.height(3.dp)); Text(title, color=Color.White, fontWeight=FontWeight.Bold, fontSize=11.sp) }
    }
}
@Composable private fun InfoPanel(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color=MaterialTheme.colorScheme.surface, shape=RoundedCornerShape(17.dp), modifier=modifier.height(82.dp).clickable(onClick=onClick), border=BorderStroke(1.dp,Gold.copy(alpha=.35f)), shadowElevation=0.dp) {
        Row(Modifier.fillMaxSize().padding(9.dp), verticalAlignment=Alignment.CenterVertically) {
            Surface(color=if(MaterialTheme.colorScheme.background.luminance() > .5f) Color(0xFF493719) else Color(0xFF342A18),shape=RoundedCornerShape(12.dp)) { Icon(icon,null,tint=Gold,modifier=Modifier.padding(8.dp).size(23.dp)) }
            Column(Modifier.weight(1f).padding(horizontal=7.dp)) { Text(title,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.Bold,fontSize=13.sp); Text(subtitle,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.65f),fontSize=9.sp,maxLines=2) }
            Icon(Icons.Default.ChevronLeft,null,tint=Gold,modifier=Modifier.size(19.dp))
        }
    }
}


@Composable
private fun PartyXNavItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    lightTheme: Boolean = false,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        if (selected) if(lightTheme) Color(0xFFB77912) else Color(0xFFFFC857) else if(lightTheme) Color(0xFF806F54) else Color(0xFFC6AD78),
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
                if (selected && lightTheme) Brush.verticalGradient(listOf(Color(0xFFFFE7A8), Color(0xFFFFF4D6)))
                else if (selected) Brush.verticalGradient(listOf(Color(0xFF493719), Color(0xFF302516)))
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
            Box(Modifier.width(18.dp).height(2.dp).background(if(lightTheme) Color(0xFFB77912) else Color(0xFFFFC857), RoundedCornerShape(4.dp)))
        }
    }
}
