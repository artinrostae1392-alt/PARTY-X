package com.partyx.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ExitToApp
import androidx.activity.compose.BackHandler
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.app.Activity
import android.speech.tts.TextToSpeech
import java.util.Locale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.json.JSONArray

private val SessionGold = Color(0xFFFFBE36)
private val SessionCream = Color(0xFFFFF9EC)
private val SessionMuted = Color(0xFF8B7654)

private data class GameGuide(val objective: String, val rules: List<String>, val controls: String)

private fun guideFor(game: String): GameGuide = when (game) {
    "مافیا" -> GameGuide("شهروندان باید مافیا را شناسایی کنند و مافیا باید بدون لو رفتن در بازی بماند.", listOf("در شب، نقش‌های دارای توانایی نوبت خود را انجام می‌دهند.", "در روز بازیکنان گفت‌وگو و سپس رأی‌گیری می‌کنند.", "با حذف همه اعضای گروه مقابل، تیم برنده می‌شود."), "برای رأی دادن، بازیکن موردنظر را انتخاب و رأی خود را ثبت کن.")
    "دوز" -> GameGuide("سه علامت خود را در یک ردیف، ستون یا قطر قرار بده.", listOf("بازیکنان به نوبت X و O می‌گذارند.", "خانهٔ پرشده قابل تغییر نیست.", "اگر صفحه پر شود و برنده‌ای نباشد، بازی مساوی است."), "روی یکی از ۹ خانه خالی بزن.")
    "منچ" -> GameGuide("مهره‌هایت را به خانهٔ پایانی برسان.", listOf("برای وارد کردن مهره به مسیر باید ۶ بیاوری.", "طبق عدد تاس حرکت کن.", "با رسیدن به خانهٔ مهرهٔ حریف، آن را به خانهٔ شروع برمی‌گردانی."), "تاس را بزن و مهرهٔ قابل حرکت را انتخاب کن.")
    "دار کلمات" -> GameGuide("کلمهٔ پنهان را پیش از تمام شدن فرصت حدس بزن.", listOf("هر بار یک حرف پیشنهاد بده.", "حرف درست در جای خودش نمایش داده می‌شود.", "با کامل شدن کلمه برنده می‌شوی."), "حرف‌ها را از صفحه‌کلید انتخاب کن.")
    "چهار در یک خط" -> GameGuide("چهار مهرهٔ هم‌رنگ را افقی، عمودی یا مورب کنار هم قرار بده.", listOf("بازیکنان به نوبت مهره می‌اندازند.", "مهره در پایین‌ترین خانهٔ خالی ستون می‌نشیند.", "اولین بازیکنی که چهار مهرهٔ پیوسته بسازد برنده است."), "ستون موردنظر را انتخاب کن.")
    "اونو" -> GameGuide("زودتر از بقیه کارت‌هایت را تمام کن.", listOf("دسته ۱۲۰ کارت دارد و در شروع به هر بازیکن ۷ کارت داده می‌شود.", "کارت‌های عددی چهار رنگ، پرش، برعکس، +۲، تغییر رنگ و +۴ وجود دارند.", "کارت‌های ویژه: روح، ایکس‌ری، هدف، سپر و سفید؛ هرکدام اثر جداگانه دارند.", "کارت هم‌رنگ یا هم‌شماره بازی کن؛ اگر کارت قابل بازی نداری، از دسته کارت بکش.", "وقتی یک کارت باقی ماند، دکمهٔ اعلام UNO را بزن."), "کارت‌ها را لمس کن تا بازی شوند؛ برای کارت‌های ویژه هدف یا رنگ را انتخاب کن.")
    "اسم و فامیل" -> GameGuide("با یک حرف مشخص، خانه‌های جدول را با جواب‌های درست پر کن.", listOf("برای هر موضوع فقط یک جواب بنویس که با حرف این دور شروع شود.", "همهٔ بازیکنان در زمان یکسان جواب می‌دهند؛ جواب خالی یا نامعتبر امتیاز ندارد.", "جواب درست و متفاوت ۱۰ امتیاز دارد؛ جواب درستِ تکراری ۵ امتیاز.", "ربات حرف اول و درست‌بودن موضوع را بررسی می‌کند؛ جواب‌های ناشناخته را می‌توان گزارش کرد.", "در پایان، پاسخ‌ها و امتیاز هر بازیکن نمایش داده می‌شود."), "موضوع‌ها را کامل کن و دکمهٔ «ثبت پاسخ‌ها» را بزن.")
    "نقاشی و حدس" -> GameGuide("با نقاشی سرنخ بده و کلمهٔ مخفی را حدس بزن.", listOf("نقاش نباید خود کلمه را بنویسد.", "بقیه بازیکنان حدس خود را ارسال می‌کنند.", "حدس درست امتیاز می‌گیرد و نوبت نقاش عوض می‌شود."), "برای نقاشی از ابزار قلم استفاده کن و حدس را در کادر پیام بنویس.")
    else -> GameGuide("هدف بازی را از راهنمای آن دنبال کن.", listOf("نوبت‌ها را رعایت کن.", "قوانین بازی را پیش از حرکت بخوان.", "برای پایان مسابقه شرط برد را کامل کن."), "طبق دستورهای روی صفحه عمل کن.")
}

@Composable
fun PartyXGameSessionPage(
    game: String,
    matchId: String,
    globalOnlineCount: Int = 0,
    onBack: () -> Unit,
    musicEnabled: Boolean = true,
    musicVolume: Float = 0.28f,
    onMusicChanged: (Boolean) -> Unit = {},
    onMusicVolumeChanged: (Float) -> Unit = {},
    onProfileUpdated: (JSONObject) -> Unit = {},
    onPlayUiSound: () -> Unit = {},
    onPlayGameEvent: () -> Unit = onPlayUiSound,
    onPlayGameResult: (Boolean) -> Unit = {},
    soundEffectsEnabled: Boolean = true,
    soundEffectsVolume: Float = 0.65f,
    onSoundEffectsChanged: (Boolean) -> Unit = {},
    onSoundEffectsVolumeChanged: (Float) -> Unit = {},
    lightTheme: Boolean = false
) {
    val context = LocalContext.current
    val SessionGold = Color(0xFFFFBE36)
    val SessionCream = if (lightTheme) Color(0xFF493716) else Color(0xFFFFF2D4)
    val SessionMuted = if (lightTheme) Color(0xFF6D604A) else Color(0xFFC9BEA5)
    val activity = context as? Activity
    var turnTtsReady by remember { mutableStateOf(false) }
    val turnTts = remember(context) {
        TextToSpeech(context.applicationContext) { status ->
            turnTtsReady = status == TextToSpeech.SUCCESS
        }
    }
    DisposableEffect(turnTts) {
        onDispose {
            try { turnTts.stop(); turnTts.shutdown() } catch (_: Exception) { }
        }
    }
    val scope = rememberCoroutineScope()
    var showMatchSettings by remember(matchId) { mutableStateOf(false) }
    var showArenaMenu by remember(matchId) { mutableStateOf(false) }
    var alternateNameFamilyTheme by remember(matchId) { mutableStateOf(false) }
    var showLeaveConfirm by remember(matchId) { mutableStateOf(false) }
    SideEffect {
        // Keep system bars visible and fit content below Android system insets.
        activity?.window?.let { window -> WindowCompat.setDecorFitsSystemWindows(window, true) }
    }
    BackHandler(enabled = true) { showLeaveConfirm = true }
    var showGuide by remember(matchId) { mutableStateOf(false) }
    if (showGuide) {
        val guide = guideFor(game)
        AlertDialog(
            onDismissRequest = { showGuide = false },
            title = { Text("راهنمای $game", fontWeight = FontWeight.Black) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(guide.objective, fontWeight = FontWeight.Bold)
                guide.rules.forEach { rule -> Text("• $rule", fontSize = 12.sp) }
                Text("روش کنترل: ${guide.controls}", color = SessionMuted, fontSize = 11.sp)
            } },
            confirmButton = { TextButton(onClick = { showGuide = false }) { Text("متوجه شدم") } }
        )
    }
    var onlineState by remember(matchId) { mutableStateOf<JSONObject?>(null) }
    val reportedNameFamilyFields = remember(matchId) { mutableStateListOf<String>() }
    var reportingNameFamilyField by remember(matchId) { mutableStateOf<String?>(null) }
    var introCountdown by remember(matchId) { mutableIntStateOf(0) }
    var showMatchIntro by remember(matchId) { mutableStateOf(false) }
    var introStarted by remember(matchId) { mutableStateOf(false) }
    var lastSoundEventCount by remember(matchId) { mutableIntStateOf(-1) }
    val currentEventCount = onlineState?.optJSONArray("events")?.length() ?: 0
    LaunchedEffect(matchId, currentEventCount) {
        if (lastSoundEventCount >= 0 && currentEventCount > lastSoundEventCount) onPlayGameEvent()
        lastSoundEventCount = currentEventCount
    }
    var connectionError by remember(matchId) { mutableStateOf("") }
    val debugErrors = remember(matchId) { mutableStateListOf<String>() }
    var debugExpanded by remember(matchId) { mutableStateOf(false) }
    var debugSending by remember(matchId) { mutableStateOf(false) }
    var debugSendStatus by remember(matchId) { mutableStateOf("") }
    LaunchedEffect(connectionError) {
        if (connectionError.isNotBlank() && debugErrors.lastOrNull() != connectionError) {
            debugErrors.add(connectionError.take(500))
            while (debugErrors.size > 12) debugErrors.removeAt(0)
        }
    }
    var actionBusy by remember(matchId) { mutableStateOf(false) }
    var finishHandled by remember(matchId) { mutableStateOf(false) }
    var nameFamilyReportSent by remember(matchId) { mutableStateOf(false) }
    var nameFamilyReportBusy by remember(matchId) { mutableStateOf(false) }
    var nameFamilyReportedAnswers by remember(matchId) { mutableStateOf(setOf<String>()) }
    var nameFamilyExitBusy by remember(matchId) { mutableStateOf(false) }
    var pendingWildCard by remember(matchId) { mutableStateOf("") }
    var playingUnoCard by remember(matchId) { mutableStateOf("") }
    var pendingTargetCard by remember(matchId) { mutableStateOf("") }
    var selectedCreatureLane by remember(matchId) { mutableIntStateOf(1) }
    var selectedCreatureUnit by remember(matchId) { mutableStateOf("guardian") }
    var creatureHandOffset by remember(matchId) { mutableIntStateOf(0) }

    LaunchedEffect(matchId) {
        if (matchId.isNotBlank()) {
            val savedMatchId = context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE).getString("matchId", "") ?: ""
            if (savedMatchId == matchId) {
                try {
                    val reconnect = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "rejoin_match")))
                    if (reconnect.has("error")) {
                        connectionError = when (reconnect.optString("error")) {
                            "opponent_left" -> "حریف از مسابقه خارج شده؛ امکان بازگشت وجود ندارد."
                            "reconnect_expired" -> "مهلت ۲ دقیقه‌ای بازگشت تمام شده است."
                            else -> "بازگشت به مسابقه ممکن نیست."
                        }
                        context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                        onBack()
                        return@LaunchedEffect
                    } else {
                        context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                    }
                } catch (_: Exception) { connectionError = "بازگشت به مسابقه برقرار نشد." }
            }
            while (true) {
                try {
                    val freshState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                    if (game != "نقاشی و حدس" ||
                        (freshState.optLong("updatedAt", 0L) >= (onlineState?.optLong("updatedAt", 0L) ?: 0L) &&
                         freshState.optInt("strokeRevision", freshState.optJSONArray("strokes")?.length() ?: 0) >=
                            (onlineState?.optInt("strokeRevision", onlineState?.optJSONArray("strokes")?.length() ?: 0) ?: 0))
                    ) onlineState = freshState
                    connectionError = ""
                    val finished = freshState.optString("result").isNotBlank()
                    if (finished && !finishHandled && game != "اسم و فامیل") {
                        PartyXApi.request(context, "/api/game/finish", JSONObject().put("matchId", matchId))
                        onProfileUpdated(PartyXApi.request(context, "/api/profile"))
                        finishHandled = true
                    }
                } catch (_: Exception) {
                    connectionError = "ارتباط با مسابقه قطع شد؛ در حال یافتن آدرس فعال سرور..."
                    try {
                        val recoveredEndpoint = PartyXApi.selectFirstWorkingEndpoint(context)
                        if (recoveredEndpoint != null) {
                            val recoveredState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                            if (!recoveredState.has("error")) {
                                if (game != "نقاشی و حدس" ||
                                    (recoveredState.optLong("updatedAt", 0L) >= (onlineState?.optLong("updatedAt", 0L) ?: 0L) &&
                                     recoveredState.optInt("strokeRevision", recoveredState.optJSONArray("strokes")?.length() ?: 0) >=
                                        (onlineState?.optInt("strokeRevision", onlineState?.optJSONArray("strokes")?.length() ?: 0) ?: 0))
                                ) onlineState = recoveredState
                                connectionError = ""
                            }
                        }
                    } catch (_: Exception) {
                        connectionError = "سرور هنوز در دسترس نیست؛ اتصال مجدد خودکار ادامه دارد..."
                    }
                }
                delay(if (connectionError.isNotBlank()) 900L else PartyXApi.gamePollIntervalMs(context))
            }
        }
    }

    val resultCode = onlineState?.optString("result", "") ?: ""
    val resultPlayers = onlineState?.optJSONArray("players")
    val myName = PartyXApi.username(context)
    var showTurnPrompt by remember(matchId) { mutableStateOf(false) }
    var turnPromptBusy by remember(matchId) { mutableStateOf(false) }
    val turnPromptKey = when (game) {
        "نقاشی و حدس" -> {
            val state = onlineState
            val isMyDrawingTurn = state?.optString("drawer")?.trim()?.equals(myName.trim(), ignoreCase = true) == true
            if (state != null && isMyDrawingTurn && state.optLong("turnStartedAt", 0L) == 0L && state.optString("result").isBlank())
                "drawing:${state.optInt("drawerIndex", 0)}:${state.optString("drawer")}" else ""
        }
        "منچ", "اونو" -> {
            val state = onlineState
            val players = state?.optJSONArray("players")
            val index = state?.optInt("turnIndex", 0) ?: 0
            val currentPlayer = players?.optString(index, "") ?: ""
            if (state != null && currentPlayer == myName && state.optString("result").isBlank())
                "${game}:$index" else ""
        }
        "دوز", "چهار در یک خط" -> {
            val state = onlineState
            val players = state?.optJSONArray("players")
            val turn = state?.optString("turn", "X") ?: "X"
            val currentPlayer = players?.optString(if (turn == "O") 1 else 0, "") ?: ""
            if (state != null && currentPlayer == myName && state.optString("result").isBlank())
                "${game}:$turn" else ""
        }
        else -> ""
    }
    LaunchedEffect(turnPromptKey) {
        if (turnPromptKey.isBlank()) {
            showTurnPrompt = false
            turnPromptBusy = false
        } else {
            showTurnPrompt = true
            turnPromptBusy = false
            onPlayGameEvent()
            delay(180L)
            if (turnTtsReady) {
                try {
                    val faLocale = Locale("fa", "IR")
                    if (turnTts.isLanguageAvailable(faLocale) >= TextToSpeech.LANG_AVAILABLE) {
                        turnTts.language = faLocale
                        turnTts.setSpeechRate(0.96f)
                        val spokenTurn = when (game) {
                            "نقاشی و حدس" -> "نوبت نقاشی شماست"
                            "اونو" -> "نوبت شماست، کارت خود را بازی کنید"
                            "منچ" -> "نوبت شماست، تاس بیندازید"
                            else -> "نوبت شماست"
                        }
                        turnTts.speak(spokenTurn, TextToSpeech.QUEUE_FLUSH, null, "partyx-turn")
                    }
                } catch (_: Exception) { }
            }
            delay(1820L)
            if (turnPromptKey.isNotBlank()) {
                if (game == "نقاشی و حدس") {
                    turnPromptBusy = true
                    try {
                        val response = PartyXApi.request(
                            context, "/api/game/action",
                            JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "turn_ready"))
                        )
                        if (response.optBoolean("success")) {
                            onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                        } else {
                            connectionError = "آماده‌سازی نوبت انجام نشد؛ اتصال را بررسی کن."
                        }
                    } catch (_: Exception) {
                        connectionError = "شروع خودکار نوبت به سرور نرسید؛ دوباره تلاش می‌شود."
                    } finally {
                        turnPromptBusy = false
                    }
                }
                showTurnPrompt = false
            }
        }
    }
    val rawWinner = onlineState?.optString("winner", "") ?: ""
    val resolvedWinner = when (resultCode) {
        "X" -> resultPlayers?.optString(0, "") ?: ""
        "O" -> resultPlayers?.optString(1, "") ?: ""
        else -> rawWinner
    }
    val isDraw = resultCode == "draw"
    val isCooperativeWin = game == "دار کلمات" && resultCode == "won"
    val isFinished = resultCode in setOf("X", "O", "draw", "won", "lost", "round_complete", "forfeit", "abandoned")
    val didWin = isCooperativeWin || (resolvedWinner.isNotBlank() && resolvedWinner == myName)
    var resultSoundPlayed by remember(matchId) { mutableStateOf(false) }
    LaunchedEffect(resultCode, didWin) {
        if (isFinished && !resultSoundPlayed) {
            if (resultCode != "draw" && resultCode != "round_complete") onPlayGameResult(didWin)
            resultSoundPlayed = true
        }
    }
    val introPlayerArray = onlineState?.optJSONArray("players")
    val introPlayerNames = (0 until (introPlayerArray?.length() ?: 0)).map { introPlayerArray?.optString(it).orEmpty() }
    LaunchedEffect(matchId, introPlayerNames.size) {
        if (!introStarted && introPlayerNames.size >= 2 && onlineState?.optString("result").isNullOrBlank()) {
            introStarted = true
            val introPrefs = context.getSharedPreferences("partyx_match_intro", android.content.Context.MODE_PRIVATE)
            if (!introPrefs.getBoolean(matchId, false)) {
                introPrefs.edit().putBoolean(matchId, true).commit()
                showMatchIntro = true
                for (number in 3 downTo 1) {
                    introCountdown = number
                    onPlayUiSound()
                    delay(1000L)
                }
                introCountdown = 0
                showMatchIntro = false
            }
        }
    }
    val introPulse = animateFloatAsState(
        targetValue = if (introCountdown > 0) 1.08f else 0.92f,
        animationSpec = tween(260),
        label = "matchIntroPulse"
    )
    if (showMatchIntro) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        if (lightTheme) listOf(Color(0xFF21180B), Color(0xFF49300D), Color(0xFF17120A))
                        else listOf(Color(0xFF080B12), Color(0xFF182234), Color(0xFF080B12))
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("PARTY X", color = Color(0xFFFFC857), fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                    Text("MATCH FOUND", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp, modifier = Modifier.padding(top = 8.dp))
                    Surface(
                        color = Color.White.copy(alpha = .08f),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFC857).copy(alpha = .45f)),
                        modifier = Modifier.padding(top = 9.dp)
                    ) {
                        Text(game.uppercase(), color = Color(0xFFFFD978), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp))
                    }
                    Spacer(Modifier.height(34.dp))
                    if (introPlayerNames.size == 2) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            introPlayerNames.forEachIndexed { index, playerName ->
                                Surface(
                                    modifier = Modifier.weight(1f).heightIn(min = 132.dp),
                                    color = Color.White.copy(alpha = .09f),
                                    shape = RoundedCornerShape(22.dp),
                                    border = BorderStroke(1.dp, if (playerName == myName) Color(0xFFFFD15C) else Color.White.copy(alpha = .22f)),
                                    shadowElevation = 12.dp
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        Box(
                                            Modifier.size(58.dp).background(Brush.linearGradient(if (index == 0) listOf(Color(0xFFFFD978), Color(0xFFB97818)) else listOf(Color(0xFF77C8FF), Color(0xFF315C9B))), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(playerName.take(1).uppercase(), color = Color(0xFF17130D), fontSize = 25.sp, fontWeight = FontWeight.Black)
                                        }
                                        Text(playerName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 11.dp))
                                        if (playerName == myName) Text("شما", color = Color(0xFFFFD978), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }
                        Text("VS", color = Color(0xFFFFC857), fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp, modifier = Modifier.padding(top = 14.dp))
                    } else {
                        Text("بازیکنان مسابقه", color = Color.White.copy(alpha = .75f), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
                        introPlayerNames.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { playerName ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        color = Color.White.copy(alpha = .09f),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, if (playerName == myName) Color(0xFFFFD15C) else Color.White.copy(alpha = .18f))
                                    ) {
                                        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(Modifier.size(34.dp).background(Color(0xFFFFC857), CircleShape), contentAlignment = Alignment.Center) {
                                                Text(playerName.take(1).uppercase(), color = Color(0xFF17130D), fontWeight = FontWeight.Black)
                                            }
                                            Text(playerName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.height(35.dp))
                    Text("بازی شروع می‌شود", color = Color.White.copy(alpha = .72f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(
                        introCountdown.toString(),
                        color = Color(0xFFFFC857),
                        fontSize = 92.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 4.dp).scale(introPulse.value)
                    )
                    Text("آماده‌ای؟", color = Color.White.copy(alpha = .78f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (showMatchSettings) {
        AlertDialog(onDismissRequest = { showMatchSettings = false },
            title = { Text("تنظیمات مسابقه", fontWeight = FontWeight.Black) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("موسیقی بازی")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("خاموش", color = SessionMuted, fontSize = 11.sp)
                    Switch(checked = musicEnabled, onCheckedChange = onMusicChanged)
                    Text("روشن", color = SessionMuted, fontSize = 11.sp)
                }
                Text("میزان صدا: ${(musicVolume * 100).toInt()}٪", color = SessionCream, fontSize = 12.sp)
                Slider(value = musicVolume, onValueChange = onMusicVolumeChanged, valueRange = 0f..1f)
                Divider(color = SessionMuted.copy(alpha = .25f))
                Text("افکت‌های صوتی بازی", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("خاموش", color = SessionMuted, fontSize = 11.sp)
                    Switch(checked = soundEffectsEnabled, onCheckedChange = onSoundEffectsChanged)
                    Text("روشن", color = SessionMuted, fontSize = 11.sp)
                }
                Text("بلندی افکت‌ها: ${(soundEffectsVolume * 100).toInt()}٪", color = SessionCream, fontSize = 12.sp)
                Slider(value = soundEffectsVolume, onValueChange = onSoundEffectsVolumeChanged, valueRange = 0f..1f)
                Divider(color = SessionMuted.copy(alpha = .25f))
                Row(Modifier.fillMaxWidth().clickable { debugExpanded = !debugExpanded }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("گزارش خطا و Debug", color = SessionGold, fontWeight = FontWeight.Bold)
                        Text("${debugErrors.size} خطای ثبت‌شده در این مسابقه", color = SessionMuted, fontSize = 10.sp)
                    }
                    Text(if (debugExpanded) "بستن" else "نمایش", color = SessionGold, fontSize = 11.sp)
                }
                if (debugExpanded) {
                    if (debugErrors.isEmpty()) Text("هنوز خطایی در این مسابقه ثبت نشده است.", color = SessionMuted, fontSize = 11.sp)
                    else Column(Modifier.fillMaxWidth().heightIn(max = 130.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        debugErrors.asReversed().forEachIndexed { index, error ->
                            Text("${index + 1}. $error", color = Color(0xFFFFA18D), fontSize = 10.sp)
                        }
                    }
                    Button(onClick = {
                        if (!debugSending && debugErrors.isNotEmpty()) {
                            debugSending = true
                            debugSendStatus = ""
                            scope.launch {
                                try {
                                    val report = PartyXApi.request(context, "/api/game/debug-report",
                                        JSONObject().put("game", game.take(40))
                                            .put("matchId", matchId.take(80))
                                            .put("message", debugErrors.takeLast(8).joinToString("\\n").take(3000))
                                            .put("appVersion", "1.0.75"))
                                    debugSendStatus = if (report.optBoolean("success")) "گزارش با موفقیت به سرور ارسال شد." else "ارسال گزارش ناموفق بود: ${report.optString("error", "خطای نامشخص")}"
                                } catch (_: Exception) { debugSendStatus = "اتصال به سرور برای ارسال گزارش برقرار نشد." }
                                finally { debugSending = false }
                            }
                        }
                    }, enabled = debugErrors.isNotEmpty() && !debugSending, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = Color(0xFF10202A))) {
                        Text(if (debugSending) "در حال ارسال..." else "ارسال گزارش به سرور", fontWeight = FontWeight.Bold)
                    }
                    if (debugSendStatus.isNotBlank()) Text(debugSendStatus, color = SessionMuted, fontSize = 10.sp)
                }
                if (game == "اسم و فامیل") {
                    Text("تنظیمات مسابقه", color = SessionGold, fontWeight = FontWeight.Bold)
                    Text("زمان پاسخ‌گویی این دور: " + (onlineState?.optInt("turnSeconds", 60) ?: 60) + " ثانیه", color = SessionMuted, fontSize = 11.sp)
                    Text("همهٔ بازیکنان هم‌زمان پاسخ می‌دهند؛ رنگ بازی با تم اصلی برنامه هماهنگ است.", color = SessionMuted, fontSize = 10.sp)
                }
                TextButton(onClick = { showLeaveConfirm = true; showMatchSettings = false }) { Text("خروج موقت از مسابقه", color = Color(0xFFD94A4A)) }
            } },
            confirmButton = { TextButton(onClick = { showMatchSettings = false }) { Text("بستن") } })
    }
    if (showLeaveConfirm) {
        AlertDialog(onDismissRequest = { showLeaveConfirm = false },
            title = { Text("ترک مسابقه؟") },
            text = { Text("با خروج موقت، مسابقه تا ۲ دقیقه برای بازگشت نگه داشته می‌شود؛ اگر حریف هم خارج شود، فرصت بازگشت از بین می‌رود.") },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    try {
                        val result = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "leave_match")))
                        if (result.optBoolean("success")) {
                            val resumePrefs = context.getSharedPreferences("partyx_match_resume", android.content.Context.MODE_PRIVATE)
                            if (!result.optBoolean("opponentLeft")) {
                                resumePrefs.edit().putString("matchId", matchId).putString("game", game)
                                    .putLong("until", result.optLong("reconnectUntil")).apply()
                            } else resumePrefs.edit().clear().apply()
                            showLeaveConfirm = false
                            onBack()
                        } else {
                            connectionError = "خروج موقت ثبت نشد؛ دوباره تلاش کن."
                        }
                    } catch (_: Exception) { connectionError = "ارتباط با سرور برقرار نشد؛ مسابقه را ترک نکردیم." }
                }
            }) { Text("خروج موقت", color = Color(0xFFD94A4A)) } },
            dismissButton = { TextButton(onClick = { showLeaveConfirm = false }) { Text("ادامهٔ بازی") } })
    }
    if (showTurnPrompt && turnPromptKey.isNotBlank()) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(usePlatformDefaultWidth = true)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                shape = RoundedCornerShape(24.dp),
                color = if (lightTheme) Color(0xFFFFFCF4) else Color(0xFF211B12),
                border = BorderStroke(1.dp, Color(0xFFFFC857)),
                shadowElevation = 14.dp
            ) {
                Column(
                    Modifier.background(
                        Brush.verticalGradient(
                            if (lightTheme) listOf(Color(0xFFFFF8E7), Color.White)
                            else listOf(Color(0xFF352719), Color(0xFF211B12))
                        )
                    ).padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(58.dp).background(
                            Brush.linearGradient(listOf(Color(0xFFFFD978), Color(0xFFFFA928))),
                            CircleShape
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.NotificationsActive, null, tint = Color(0xFF38230B), modifier = Modifier.size(30.dp))
                    }
                    Text(
                        "نوبت شماست!",
                        color = if (lightTheme) Color(0xFF68400A) else Color(0xFFFFD978),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        if (game == "نقاشی و حدس") "آماده شو؛ بوم نقاشی تا لحظاتی دیگر باز می‌شود."
                        else "نوبت بازی تو شروع شده است.",
                        color = if (lightTheme) Color(0xFF79684A) else Color(0xFFD8C9A8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 7.dp)
                    )
                    LinearProgressIndicator(
                        progress = { if (turnPromptBusy) 1f else .45f },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(5.dp),
                        color = Color(0xFFFFBE36),
                        trackColor = if (lightTheme) Color(0xFFEFE1C5) else Color(0xFF51412B)
                    )
                    Text(
                        if (turnPromptBusy) "در حال آماده‌سازی..." else "ورود خودکار به بازی",
                        color = if (lightTheme) Color(0xFF8A5A00) else Color(0xFFFFD978),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 7.dp)
                    )
                }
            }
        }
    }
    val activeTurnLabel = run {
        val state = onlineState
        if (state == null || state.optString("result").isNotBlank()) ""
        else if (game == "نقاشی و حدس") {
            state.optString("drawer").takeIf { it.isNotBlank() }?.let { "نقاش: $it" }.orEmpty()
        } else if (game == "اسم و فامیل" || game == "مافیا") {
            ""
        } else if (game == "دوز" || game == "چهار در یک خط") {
            val players = state.optJSONArray("players")
            val turn = state.optString("turn", "X")
            val index = if (turn == "O") 1 else 0
            players?.optString(index, "")?.takeIf { it.isNotBlank() }?.let { "نوبت: $it" }.orEmpty()
        } else {
            val players = state.optJSONArray("players")
            val index = state.optInt("turnIndex", -1)
            val player = if (players != null && index >= 0 && index < players.length()) players.optString(index) else ""
            player.takeIf { it.isNotBlank() }?.let { "نوبت: $it" }.orEmpty()
        }
    }
    val turnAnnouncementName = when {
        activeTurnLabel.startsWith("نقاش: ") -> activeTurnLabel.removePrefix("نقاش: ").trim()
        activeTurnLabel.startsWith("نوبت: ") -> activeTurnLabel.removePrefix("نوبت: ").trim()
        else -> ""
    }
    LaunchedEffect(matchId, game, turnAnnouncementName) {
        if (turnAnnouncementName.isNotBlank() && !turnAnnouncementName.equals(myName, ignoreCase = true)) {
            onPlayGameEvent()
            delay(160L)
            if (turnTtsReady) {
                try {
                    val faLocale = Locale("fa", "IR")
                    if (turnTts.isLanguageAvailable(faLocale) >= TextToSpeech.LANG_AVAILABLE) {
                        turnTts.language = faLocale
                        turnTts.setSpeechRate(0.96f)
                        val spoken = if (game == "نقاشی و حدس") "نوبت نقاشی $turnAnnouncementName است" else "نوبت $turnAnnouncementName است"
                        turnTts.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "partyx-other-turn")
                    }
                } catch (_: Exception) { }
            }
        }
    }
    val sessionAccent = SessionGold
    val sessionDeep = Color(0xFFFFF8E8)
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(if(lightTheme) listOf(Color(0xFFFFFFFF),Color(0xFFFFF8E8),Color(0xFFFFEBC2),Color(0xFFFFE2A3)) else listOf(Color(0xFF302516),Color(0xFF211A0F),Color(0xFF17130D),Color(0xFF0D0B08))))
        .padding(horizontal = 5.dp, vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF302516),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, sessionAccent.copy(alpha = .38f))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(game, color = if (lightTheme) Color(0xFF81500C) else Color(0xFFFFD978),
                        fontSize = 19.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Text(
                        if (connectionError.isBlank())
                            "${onlineState?.optJSONArray("onlinePlayers")?.length() ?: 0}/${onlineState?.optJSONArray("players")?.length() ?: 0} بازیکن حاضر  •  $globalOnlineCount آنلاین"
                        else "اتصال در حال بازیابی است",
                        color = if (connectionError.isBlank()) SessionMuted else Color(0xFFE58B76),
                        fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
                    )
                    if (activeTurnLabel.isNotBlank()) {
                        Text(
                            activeTurnLabel,
                            color = if (lightTheme) Color(0xFF9A650C) else Color(0xFFFFD978),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    color = if (connectionError.isBlank()) Color(0xFF1D2E20) else Color(0xFF482820),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (connectionError.isBlank()) Color(0xFF55D98A).copy(alpha = .55f) else Color(0xFFFF9A83).copy(alpha = .65f))
                ) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).background(if (connectionError.isBlank()) Color(0xFF55D98A) else Color(0xFFFF9A83), CircleShape))
                        Text(if (connectionError.isBlank()) "LIVE" else "LINK",
                            color = Color(0xFFD8F6DF), fontSize = 9.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(start = 5.dp))
                    }
                }
                Box {
                    Surface(
                        modifier = Modifier.size(36.dp).partyXPressFeedback().clickable { showArenaMenu = true },
                        color = if (lightTheme) Color(0xFFFFEBC2) else Color(0xFF493719),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, sessionAccent.copy(alpha = .3f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MoreVert, contentDescription = "ابزارهای مسابقه",
                                tint = if (lightTheme) Color(0xFF8A5A10) else Color(0xFFFFD978))
                        }
                    }
                    DropdownMenu(expanded = showArenaMenu, onDismissRequest = { showArenaMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("راهنمای بازی") },
                            leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                            onClick = { showArenaMenu = false; showGuide = true }
                        )
                        DropdownMenuItem(
                            text = { Text(if (musicEnabled) "خاموش‌کردن موسیقی" else "روشن‌کردن موسیقی") },
                            leadingIcon = { Icon(Icons.Default.VolumeUp, contentDescription = null) },
                            onClick = { showArenaMenu = false; onMusicChanged(!musicEnabled) }
                        )
                        DropdownMenuItem(
                            text = { Text("تنظیمات صدا") },
                            leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null) },
                            onClick = { showArenaMenu = false; showMatchSettings = true }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text("خروج موقت از مسابقه", color = Color(0xFFD94A4A)) },
                            leadingIcon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color(0xFFD94A4A)) },
                            onClick = { showArenaMenu = false; showLeaveConfirm = true }
                        )
                    }
                }
            }
        }
        if (isFinished) {
            if (game == "اسم و فامیل") {
                val categories = onlineState?.optJSONArray("activeCategories")?.let { arr ->
                    (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { it.optString("title") to it.optString("id") } }
                } ?: listOf("اسم" to "name", "فامیل" to "surname", "شهر" to "city", "کشور" to "country", "غذا" to "food", "حیوان" to "animal")
                val raw = onlineState?.optJSONObject("rawSubmissions")?.optJSONObject(myName)
                val verdicts = onlineState?.optJSONObject("validation")?.optJSONObject(myName)
                val totalScore = onlineState?.optJSONObject("scores")?.optInt(myName, 0) ?: 0
                val acceptedCount = categories.count { verdicts?.optString(it.second) == "valid" }
                val rejectedCount = categories.count { item ->
                    raw?.optString(item.second).orEmpty().isNotBlank() &&
                        verdicts?.optString(item.second).orEmpty() in setOf("wrong_letter", "unknown_meaning")
                }
                val gold = Color(0xFFFFB91F)
                val darkInk = if (lightTheme) Color(0xFF49300D) else Color(0xFFFFF5DF)
                val mutedInk = if (lightTheme) Color(0xFF826A45) else Color(0xFFD8C39A)
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    color = if (lightTheme) Color(0xFFFFF9E9) else Color(0xFF252A42),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.5.dp, gold.copy(alpha = .8f)),
                    shadowElevation = 8.dp
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏆", fontSize = 48.sp)
                        Text("مرحله تمام شد!", color = if (lightTheme) Color(0xFF8C5700) else gold, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("اسم و فامیل • حرف انتخاب‌شده: «${onlineState?.optString("letter").orEmpty()}»",
                            color = mutedInk, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            color = if (lightTheme) Color(0xFFFFE6A3) else Color(0xFF493719),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, gold)
                        ) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("امتیاز شما", color = if (lightTheme) Color(0xFF80500B) else gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(totalScore.toString(), color = if (lightTheme) Color(0xFF593500) else Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 13.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("دسته‌بندی", "جواب شما", "وضعیت").forEach { heading ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = gold,
                                    shape = RoundedCornerShape(7.dp)
                                ) {
                                    Text(heading, color = Color(0xFF392300), fontSize = 10.sp, fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp))
                                }
                            }
                        }
                        categories.forEach { item ->
                            val answer = raw?.optString(item.second).orEmpty()
                            val verdict = verdicts?.optString(item.second).orEmpty()
                            val hasAnswer = answer.isNotBlank()
                            val valid = verdict == "valid"
                            val rejected = verdict in setOf("wrong_letter", "unknown_meaning")
                            val status = when {
                                valid -> "✓ تأیید"
                                rejected -> "✕ رد شد"
                                hasAnswer -> "در انتظار"
                                else -> "بدون پاسخ"
                            }
                            val statusColor = if (valid) Color(0xFF16884F) else if (rejected) Color(0xFFD83D43) else mutedInk
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                color = if (lightTheme) Color.White else Color(0xFF34364A),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = .38f))
                            ) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.first, modifier = Modifier.weight(1f), color = darkInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    Text(answer.ifBlank { "—" }, modifier = Modifier.weight(1f), color = darkInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                                    Text(status, modifier = Modifier.weight(1f), color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                                }
                            }
                            if (rejected && hasAnswer) {
                                val reason = when (verdict) {
                                    "wrong_letter" -> "جواب با حرف انتخاب‌شده شروع نشده است."
                                    "unknown_meaning" -> "ربات این واژه را در واژه‌نامه پیدا نکرده؛ ممکن است نیاز به بررسی مدیر داشته باشد."
                                    else -> "این پاسخ توسط ربات تأیید نشده است."
                                }
                                val reportKey = item.second
                                val alreadyReported = nameFamilyReportedAnswers.contains(reportKey)
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                                    color = if (lightTheme) Color(0xFFFFEEEE) else Color(0xFF482D39),
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("دلیل رد شدن: $reason", color = if (lightTheme) Color(0xFF9A3434) else Color(0xFFFFB8B0), fontSize = 9.sp)
                                        }
                                        TextButton(
                                            enabled = !alreadyReported && !nameFamilyReportBusy,
                                            onClick = {
                                                nameFamilyReportBusy = true
                                                scope.launch {
                                                    try {
                                                        val report = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", JSONObject()
                                                            .put("type", "report_answer").put("target", myName).put("field", item.second).put("answer", answer)))
                                                        if (report.optBoolean("success")) {
                                                            nameFamilyReportedAnswers = nameFamilyReportedAnswers + reportKey
                                                            connectionError = "گزارش «${item.first}» برای بررسی مدیر ارسال شد."
                                                        } else connectionError = "گزارش ارسال نشد: " + report.optString("error", "خطای نامشخص")
                                                    } catch (_: Exception) {
                                                        connectionError = "ارسال گزارش انجام نشد؛ اتصال را بررسی کن."
                                                    } finally {
                                                        nameFamilyReportBusy = false
                                                    }
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text(if (alreadyReported) "گزارش شد" else if (nameFamilyReportBusy) "..." else "⚑ گزارش",
                                                color = if (alreadyReported) Color(0xFF16884F) else gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            color = if (lightTheme) Color(0xFFFFE9B5) else Color(0xFF493719),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Row(Modifier.padding(vertical = 12.dp, horizontal = 5.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text("✓ پاسخ تأییدشده", color = if (lightTheme) Color(0xFF176B42) else Color(0xFF8BE0A8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(acceptedCount.toString(), color = darkInk, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text("✕ پاسخ ردشده", color = Color(0xFFD83D43), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(rejectedCount.toString(), color = darkInk, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                    Text("امتیاز نهایی", color = if (lightTheme) Color(0xFF80500B) else gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(totalScore.toString(), color = darkInk, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        Text("جواب‌ها و وضعیت بررسی از اطلاعات واقعی همین مسابقه خوانده می‌شوند؛ پاسخ نمونه یا ساختگی نمایش داده نمی‌شود.",
                            color = mutedInk, fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 9.dp))
                        Button(
                            onClick = {
                                if (nameFamilyReportSent) onBack()
                                else if (!nameFamilyExitBusy) {
                                    nameFamilyExitBusy = true
                                    scope.launch {
                                        try {
                                            val settled = PartyXApi.request(context, "/api/game/finish", JSONObject().put("matchId", matchId))
                                            if (settled.optBoolean("success")) onProfileUpdated(PartyXApi.request(context, "/api/profile"))
                                            else if (settled.optString("error") == "review_pending") connectionError = "این دست برای بررسی مدیر در صف گزارش‌ها قرار دارد."
                                            else connectionError = "ثبت نتیجه انجام نشد؛ دوباره تلاش کن."
                                        } catch (_: Exception) {
                                            connectionError = "اتصال برای ثبت نتیجه برقرار نشد."
                                        } finally {
                                            nameFamilyExitBusy = false
                                            onBack()
                                        }
                                    }
                                }
                            },
                            enabled = !nameFamilyExitBusy,
                            modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF392300)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(if (nameFamilyExitBusy) "در حال ثبت نتیجه..." else "ادامه بازی  ▶", fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        if (connectionError.isNotBlank()) {
                            Text(connectionError, color = if (lightTheme) Color(0xFF8B4A13) else Color(0xFFFFD28A), fontSize = 10.sp,
                                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = if (lightTheme) { if (didWin) Color(0xFFEAF8E9) else if (isDraw) Color(0xFFFFF4D8) else Color(0xFFFFECE8) } else { if (didWin) Color(0xFF183B2A) else if (isDraw) Color(0xFF493719) else Color(0xFF3B2020) }),
                    border = BorderStroke(1.5.dp, if (didWin) Color(0xFF55D98A) else if (isDraw) Color(0xFF79B9FF) else Color(0xFFFF806D)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (didWin) "🏆" else if (isDraw) "🤝" else "✨", fontSize = 58.sp)
                        Text(
                            when {
                                isDraw -> "بازی مساوی شد"
                                didWin -> "تبریک! برنده شدی"
                                else -> "این بار باختی"
                            },
                            color = if (lightTheme) Color(0xFF35270F) else Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp)
                        )
                        Text(
                            when {
                                isCooperativeWin -> "همهٔ بازیکنان این چالش را با موفقیت تمام کردند."
                                resultCode == "lost" -> "فرصت‌های گروه تمام شد."
                                resolvedWinner.isNotBlank() -> "برندهٔ مسابقه: $resolvedWinner"
                                isDraw -> "هیچ‌کس برنده نشد؛ رقابت نزدیک بود."
                                else -> "مسابقه به پایان رسید."
                            },
                            color = if (lightTheme) Color(0xFF6D5A3A) else Color.White.copy(alpha = .82f), fontSize = 14.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp)
                        )
                        Text("$game • نتیجهٔ نهایی", color = if (lightTheme) Color(0xFF94620D) else SessionGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                        Button(
                            onClick = { onBack() },
                            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = Color(0xFF2B1D08)),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("بازگشت به صفحهٔ بازی‌ها", fontWeight = FontWeight.Black) }
                    }
                }
            }
        } else when (game) {
            "مافیا" -> {
                val players = onlineState?.optJSONArray("players")
                val onlinePlayers = onlineState?.optJSONArray("onlinePlayers")
                val phase = onlineState?.optString("phase", "waiting") ?: "waiting"
                val round = onlineState?.optInt("round", 1) ?: 1
                val phaseTitle = when (phase.lowercase()) {
                    "night" -> "شب مافیا"
                    "day" -> "گفت‌وگوی شهر"
                    "voting", "vote" -> "رأی‌گیری"
                    else -> "آماده‌سازی مسابقه"
                }
                Surface(Modifier.fillMaxWidth().padding(top = 14.dp), color = if (lightTheme) Color.White else Color(0xFF282116),
                    shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Color(0xFFE05C67).copy(alpha = .55f)), shadowElevation = 7.dp) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MAFIA • CITY", color = Color(0xFFE8757E), fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Text(phaseTitle, color = SessionCream, fontSize = 22.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 5.dp))
                        Text("دور $round", color = SessionMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        Text(when (phase.lowercase()) { "night" -> "فاز شب؛ منتظر اقدام نقش‌ها بمان." ; "day" -> "فاز روز؛ گفت‌وگو و بررسی بازیکنان." ; "voting", "vote" -> "زمان رأی‌گیری؛ انتخاب‌ها را با دقت انجام بده." ; else -> "بازیکنان در حال آماده‌شدن برای شروع هستند." }, color = if (phase.lowercase() == "night") Color(0xFF9B8CFF) else Color(0xFFE8757E), fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 7.dp))
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("بازیکنان" to (players?.length() ?: 0).toString(), "آنلاین" to (onlinePlayers?.length() ?: 0).toString()).forEach { item ->
                        Surface(Modifier.weight(1f), color = if (lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18), shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(1.dp, Color(0xFF596273).copy(alpha = .35f)), shadowElevation = 7.dp) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(item.second, color = SessionGold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                Text(item.first, color = SessionMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Text("بازیکنان مسابقه", color = SessionCream, fontWeight = FontWeight.Black, fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp))
                if (players == null || players.length() == 0) {
                    Text("در انتظار دریافت فهرست بازیکنان از سرور...", color = SessionMuted, fontSize = 11.sp)
                } else {
                    for (i in 0 until players.length()) {
                        val player = players.optString(i)
                        val isOnline = (0 until (onlinePlayers?.length() ?: 0)).any { onlinePlayers?.optString(it) == player }
                        Surface(Modifier.fillMaxWidth().padding(vertical = 4.dp), color = if (lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18),
                            shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, Color(0xFF76532D).copy(alpha = .4f)), shadowElevation = 7.dp) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color(0xFF493719), shape = RoundedCornerShape(15.dp), shadowElevation = 7.dp) {
                                    Text(player.take(1).uppercase(), color = Color(0xFFE8757E), fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp))
                                }
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text(player, color = SessionCream, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    if (player == myName) Text("حساب شما", color = SessionGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(if (isOnline) "● آنلاین" else "آفلاین",
                                    color = if (isOnline) Color(0xFF52D69B) else SessionMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Text("نقش‌ها و اقدامات بازی باید از سرور دریافت شوند؛ این صفحه هیچ بازیکن یا باتی اضافه نمی‌کند.",
                    color = SessionMuted, fontSize = 10.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp))
            }
            "منچ" -> {
                val playersArray = onlineState?.optJSONArray("players")
                val players = (0 until (playersArray?.length() ?: 0)).map { playersArray?.optString(it).orEmpty() }
                val turnIndex = onlineState?.optInt("turnIndex", 0) ?: 0
                val currentPlayer = players.getOrNull(turnIndex).orEmpty()
                val myIndex = players.indexOf(myName)
                val pieces = onlineState?.optJSONObject("pieces") ?: JSONObject()
                val myPieces = pieces.optJSONArray(myName) ?: org.json.JSONArray()
                val dice = onlineState?.optInt("dice", 0) ?: 0
                val rolled = onlineState?.optBoolean("rolled", false) ?: false
                val ludoResult = onlineState?.optString("result", "") ?: ""
                val ludoWinner = onlineState?.optString("winner", "") ?: ""
                val ludoMessage = onlineState?.optString("lastMessage", "").orEmpty()
                val myTurn = myIndex >= 0 && myIndex == turnIndex && ludoResult.isBlank()
                val colors = listOf(Color(0xFF35C978), Color(0xFFFFC247), Color(0xFFE0A52E), Color(0xFFFF596B))
                val colorNames = listOf("سبز", "زرد", "آبی", "قرمز")
                Surface(Modifier.fillMaxWidth().padding(top=8.dp),color=if (lightTheme) Color(0xFFFFFCF5) else Color(0xFF282116),shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Color(0xFFFFC857).copy(alpha=.35f)),shadowElevation=9.dp) {
                    Column(Modifier.padding(12.dp)) {
                        Text("منچ",color=SessionCream,fontSize=17.sp,fontWeight=FontWeight.Black)
                        Text("۲ تا ۴ بازیکن",color=SessionMuted,fontSize=9.sp,modifier=Modifier.padding(top=1.dp))
                        Row(Modifier.fillMaxWidth().padding(top=10.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            players.forEachIndexed { index, player ->
                                Surface(Modifier.weight(1f),color=colors[index%4].copy(alpha=if(index==turnIndex).24f else .09f),shape=RoundedCornerShape(12.dp),border=BorderStroke(if(index==turnIndex)2.dp else 1.dp,colors[index%4].copy(alpha=.65f))) {
                                    Column(Modifier.padding(7.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                        Text(colorNames[index%4],color=colors[index%4],fontSize=9.sp,fontWeight=FontWeight.Bold)
                                        Text(if(player==myName) "تو" else player.take(9),color=SessionCream,fontSize=10.sp,fontWeight=FontWeight.Bold,maxLines=1)
                                        Text(if(index==turnIndex) "نوبت" else "●",color=if(index==turnIndex) colors[index%4] else SessionMuted,fontSize=9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                LudoArenaBoard(players,pieces,Modifier.fillMaxWidth().padding(top=8.dp),lightTheme)
                Surface(Modifier.fillMaxWidth().padding(top=12.dp),color=if (lightTheme) Color(0xFFF4F7FC) else Color(0xFF342A18),shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,SessionGold.copy(alpha=.28f)),shadowElevation=8.dp) {
                    Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        Text(when {
                            ludoResult=="won" -> if(ludoWinner==myName) "تو برنده شدی!" else "برنده: $ludoWinner"
                            myTurn && rolled -> "تاس: $dice • مهره قابل حرکت را انتخاب کن"
                            myTurn -> "نوبت توست • تاس را بینداز"
                            else -> "نوبت $currentPlayer"
                        },color=if(ludoResult=="won") Color(0xFF55D99A) else SessionCream,fontWeight=FontWeight.Black,fontSize=15.sp,textAlign=TextAlign.Center)
                        if (ludoMessage.isNotBlank()) Text(ludoMessage,color=if(lightTheme) Color(0xFF80612B) else Color(0xFFFFD98B),fontSize=10.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(top=5.dp))
                        Text(if(dice in 1..6) listOf("","⚀","⚁","⚂","⚃","⚄","⚅")[dice] else "🎲",fontSize=45.sp,modifier=Modifier.padding(vertical=5.dp))
                        Button(onClick={
                            actionBusy=true
                            scope.launch {
                                try {
                                    val response=PartyXApi.request(context,"/api/game/action",JSONObject().put("matchId",matchId).put("action",JSONObject().put("type","roll_dice")))
                                    if(response.has("error")) connectionError="تاس قابل استفاده نیست: ${response.optString("error")}"
                                    onlineState=PartyXApi.request(context,"/api/game/state",JSONObject().put("matchId",matchId))
                                } catch(_:Exception) { connectionError="پرتاب تاس ثبت نشد؛ اتصال را بررسی کن." }
                                finally { actionBusy=false }
                            }
                        },enabled=myTurn && !rolled && !actionBusy && ludoResult.isBlank(),colors=ButtonDefaults.buttonColors(containerColor=SessionGold,contentColor=Color(0xFF2B1D08)),shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()) { Text("پرتاب تاس",fontWeight=FontWeight.Black) }
                        Text("مهره‌ها",color=SessionGold,fontWeight=FontWeight.Bold,fontSize=12.sp,modifier=Modifier.fillMaxWidth().padding(top=12.dp,bottom=6.dp))
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            for(pieceIndex in 0..3) {
                                val position=myPieces.optInt(pieceIndex,-1)
                                val canMove=rolled && (if(position<0) dice==6 else position+dice<=57)
                                Surface(Modifier.weight(1f).clickable(enabled=myTurn && canMove && !actionBusy) {
                                    actionBusy=true
                                    scope.launch {
                                        try {
                                            val response=PartyXApi.request(context,"/api/game/action",JSONObject().put("matchId",matchId).put("action",JSONObject().put("type","move_piece").put("piece",pieceIndex)))
                                            if(response.has("error")) connectionError="حرکت انجام نشد: ${response.optString("error")}"
                                            onlineState=PartyXApi.request(context,"/api/game/state",JSONObject().put("matchId",matchId))
                                        } catch(_:Exception) { connectionError="حرکت مهره ثبت نشد." }
                                        finally { actionBusy=false }
                                    }
                                },color=if(canMove) colors.getOrElse(myIndex){SessionGold}.copy(alpha=.22f) else Color(0xFF202D43),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,if(canMove) colors.getOrElse(myIndex){SessionGold} else SessionMuted.copy(alpha=.25f)),shadowElevation=if(canMove) 6.dp else 1.dp) {
                                    Column(Modifier.padding(vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                        Text("●",color=colors.getOrElse(myIndex){SessionGold},fontSize=19.sp)
                                        Text(if(position<0) "خانه" else if(position==57) "پایان" else "گام ${position+1}",color=SessionCream,fontSize=8.sp)
                                    }
                                }
                            }
                        }
                        if(onlineState?.optString("lastMessage").orEmpty().isNotBlank()) Text(onlineState?.optString("lastMessage").orEmpty(),color=SessionMuted,fontSize=10.sp,modifier=Modifier.padding(top=8.dp))
                        if(connectionError.isNotBlank()) Text(connectionError,color=Color(0xFFFF8A9B),fontSize=10.sp,modifier=Modifier.padding(top=7.dp))
                    }
                }
                if(ludoResult=="won") Button(onClick=onBack,modifier=Modifier.fillMaxWidth().padding(top=12.dp)) { Text("بازگشت به بازی‌ها") }
            }
            "دوز" -> {
                val board = onlineState?.optJSONArray("board")
                val currentTurn = onlineState?.optString("turn", "X") ?: "X"
                val result = onlineState?.optString("result", "") ?: ""
                val players = onlineState?.optJSONArray("players")
                val myName = PartyXApi.username(context)
                val playerX = players?.optString(0, "بازیکن اول") ?: "در انتظار بازیکن..."
                val playerO = players?.optString(1, "بازیکن دوم") ?: "در انتظار حریف واقعی..."
                val myMark = when {
                    players == null -> ""
                    players.optString(0) == myName -> "X"
                    players.optString(1) == myName -> "O"
                    else -> ""
                }
                val isMyTurn = myMark.isNotBlank() && myMark == currentTurn && result.isEmpty()
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    color = if (lightTheme) Color(0xFFFFF9EC) else Color(0xFF211A0F), shape = RoundedCornerShape(17.dp),
                    border = BorderStroke(1.dp, SessionGold.copy(alpha = .35f))
                , shadowElevation = 7.dp) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("بازیکن X", color = SessionGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(playerX, color = SessionCream, fontSize = 12.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            Text(if (currentTurn == "X" && result.isEmpty()) "نوبت او" else "●", color = if (currentTurn == "X" && result.isEmpty()) SessionGold else SessionMuted, fontSize = 10.sp)
                        }
                        Surface(color = Color(0xFF493719), shape = RoundedCornerShape(12.dp), shadowElevation = 7.dp) {
                            Text("VS", color = SessionCream, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("بازیکن O", color = Color(0xFFE0A52E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(playerO, color = SessionCream, fontSize = 12.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            Text(if (currentTurn == "O" && result.isEmpty()) "نوبت او" else "●", color = if (currentTurn == "O" && result.isEmpty()) Color(0xFFE0A52E) else SessionMuted, fontSize = 10.sp)
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    color = if (result == "draw") Color(0xFF493719) else if (result.isNotEmpty()) Color(0xFF493719) else if (lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (result.isNotEmpty()) Color(0xFF52D69B).copy(alpha = .5f) else SessionGold.copy(alpha = .25f))
                , shadowElevation = 7.dp) {
                    Column(Modifier.padding(vertical = 13.dp, horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            when {
                                result == "X" -> "بازیکن X برنده شد"
                                result == "O" -> "بازیکن O برنده شد"
                                result == "draw" -> "مسابقه مساوی شد"
                                isMyTurn -> "نوبت توست • حرکت کن"
                                else -> "نوبت بازیکن $currentTurn"
                            },
                            color = if (isMyTurn) SessionGold else SessionCream,
                            fontSize = 16.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
                        )
                        Text(
                            if (myMark.isBlank()) "در انتظار تعیین بازیکن..." else "علامت تو: $myMark",
                            color = SessionMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                if (connectionError.isNotBlank()) Text(connectionError, color = Color(0xFFFF8A9B), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 15.dp).graphicsLayer { rotationX = 6f; cameraDistance = 24f * density },
                    color = Color(0xFF2B1D11), shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SessionGold.copy(alpha = .65f)),
                    shadowElevation = 0.dp
                ) {
                    Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        for (row in 0..2) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                for (col in 0..2) {
                                    val index = row * 3 + col
                                    val mark = board?.optString(index, "") ?: ""
                                    val enabled = !actionBusy && isMyTurn && mark.isEmpty()
                                    Surface(
                                        Modifier.weight(1f).aspectRatio(1f).clickable(enabled = enabled) {
                                            actionBusy = true
                                            scope.launch {
                                                try {
                                                    val response = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "move").put("index", index)))
                                                    if (response.has("error")) connectionError = "این حرکت پذیرفته نشد؛ صفحه دوباره همگام شد."
                                                    onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                                                    if (onlineState?.optString("result").isNullOrEmpty()) connectionError = ""
                                                } catch (_: Exception) {
                                                    connectionError = "حرکت ثبت نشد؛ اتصال را بررسی کن."
                                                } finally { actionBusy = false }
                                            }
                                        },
                                        color = when {
                                            mark == "X" -> Color(0xFF3B3015)
                                            mark == "O" -> Color(0xFF172D43)
                                            enabled -> if (lightTheme) Color(0xFFF1F4F9) else Color(0xFF252C37)
                                            else -> if (lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18)
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(1.dp, when {
                                            mark == "X" -> SessionGold.copy(alpha = .75f)
                                            mark == "O" -> Color(0xFFE0A52E).copy(alpha = .75f)
                                            enabled -> SessionGold.copy(alpha = .38f)
                                            else -> if (lightTheme) Color(0xFFE4EAF2) else Color(0xFF394352)
                                        })
                                    , shadowElevation = 7.dp) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(mark, color = if (mark == "X") SessionGold else Color(0xFFE0A52E), fontSize = 48.sp, fontWeight = FontWeight.Black)
                                            if (mark.isEmpty() && enabled) Text("·", color = SessionMuted.copy(alpha = .35f), fontSize = 30.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 13.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("●", color = Color(0xFF52D69B), fontSize = 9.sp)
                    Text("  آنلاین و همگام با سرور  •  فقط دو بازیکن واقعی", color = SessionMuted, fontSize = 10.sp)
                }
                if (result.isNotEmpty()) {
                    Button(
                        onClick = onBack, modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = Color(0xFF2B1D08)),
                        shape = RoundedCornerShape(15.dp)
                    ) { Text("بازگشت به بازی‌ها", fontWeight = FontWeight.Black) }
                }
            }
            "چهار در یک خط" -> {
                val board = onlineState?.optJSONArray("board")
                val currentTurn = onlineState?.optString("turn", "X") ?: "X"
                val result = onlineState?.optString("result", "") ?: ""
                val players = onlineState?.optJSONArray("players")
                val myName = PartyXApi.username(context)
                val myMark = when {
                    players == null -> ""
                    players.optString(0) == myName -> "X"
                    players.optString(1) == myName -> "O"
                    else -> ""
                }
                val playerXName = players?.optString(0, "بازیکن اول") ?: "بازیکن اول"
                val playerOName = players?.optString(1, "بازیکن دوم") ?: "بازیکن دوم"
                Surface(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    color = if(lightTheme) Color(0xFFFFF8E8) else Color(0xFF282116),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SessionGold.copy(alpha = .4f)),
                    shadowElevation = 8.dp
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            when {
                                result == "X" -> "🏆 $playerXName برنده شد"
                                result == "O" -> "🏆 $playerOName برنده شد"
                                result == "draw" -> "🤝 بازی مساوی شد"
                                myMark == currentTurn -> "نوبت توست؛ ستون را انتخاب کن"
                                else -> "نوبت " + if (currentTurn == "X") playerXName else playerOName
                            },
                            color = SessionCream, fontSize = 15.sp, fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                        )
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("X" to playerXName, "O" to playerOName).forEach { (mark, playerName) ->
                                val active = currentTurn == mark && result.isEmpty()
                                Surface(
                                    Modifier.weight(1f),
                                    color = if(active) Color(0xFFFFE6A8) else if(lightTheme) Color.White else Color(0xFF1E1A13),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(if(active) 2.dp else 1.dp, if(mark == "X") Color(0xFFE0A52E) else Color(0xFF58A9FF))
                                ) {
                                    Row(Modifier.padding(horizontal = 9.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(mark, color = if(mark == "X") Color(0xFFB87916) else Color(0xFF2878B8), fontSize = 18.sp, fontWeight = FontWeight.Black)
                                        Column(Modifier.weight(1f).padding(start = 7.dp)) {
                                            Text(if(playerName == myName) "تو" else playerName, color = if(lightTheme) Color(0xFF493719) else SessionCream, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text(if(active) "در حال بازی" else "آماده", color = if(lightTheme) Color(0xFF806F54) else SessionMuted, fontSize = 8.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (connectionError.isNotBlank()) Text(connectionError, color = Color(0xFFFF8A9B), fontSize = 11.sp)
                Column(Modifier.fillMaxWidth().padding(top = 13.dp)
                    .graphicsLayer { rotationX = 7f; cameraDistance = 26f * density }
                    .background(Brush.linearGradient(listOf(Color(0xFF64431F), Color(0xFF281A0E))), RoundedCornerShape(17.dp))
                    .padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (row in 0..5) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (col in 0..6) {
                                val mark = board?.optString(row * 7 + col, "") ?: ""
                                Surface(
                                    Modifier.weight(1f).aspectRatio(1f).clickable(enabled = !actionBusy && myMark == currentTurn && result.isEmpty()) {
                                        actionBusy = true
                                        scope.launch {
                                            try {
                                                PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "drop").put("column", col)))
                                                onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                                                connectionError = ""
                                            } catch (_: Exception) {
                                                connectionError = "حرکت ثبت نشد؛ ستون ممکن است پر باشد یا اتصال قطع شده باشد."
                                            } finally { actionBusy = false }
                                        }
                                    },
                                    color = when (mark) { "X" -> Color(0xFFFFC857); "O" -> Color(0xFF58A9FF); else -> Color(0xFF2B1D08) }, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, Color(0xFFE0A52E).copy(alpha = .38f))
                                , shadowElevation = 7.dp) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(if (mark.isNotEmpty()) "●" else "", color = if (mark == "X") SessionGold else Color(0xFFE0A52E), fontSize = 22.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
                Text("برای انداختن مهره، یکی از خانه‌های ستون موردنظر را لمس کن.", color = SessionMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 10.dp))
            }
            "اونو" -> {
                val hand = onlineState?.optJSONArray("hand")
                val players = onlineState?.optJSONArray("players")
                val handCounts = onlineState?.optJSONObject("handCounts")
                val currentIndex = onlineState?.optInt("turnIndex", 0) ?: 0
                val direction = onlineState?.optInt("direction", 1) ?: 1
                val directionRotation by animateFloatAsState(targetValue = if (direction < 0) 180f else 0f, animationSpec = tween(520), label = "uno-direction")
                val lastActionMessage = onlineState?.optString("lastActionMessage", "") ?: ""
                val currentPlayer = players?.optString(currentIndex, "") ?: ""
                val me = PartyXApi.username(context)
                val myTurn = currentPlayer == me
                val drawnBy = onlineState?.optString("drawnBy", "") ?: ""
                val drawnCard = onlineState?.optString("drawnCard", "") ?: ""
                val haveDrawn = drawnBy == me && drawnCard.isNotBlank()
                val pendingDrawFour = onlineState?.optJSONObject("pendingDrawFour")
                val pendingDrawTwo = onlineState?.optJSONObject("pendingDrawTwo")
                val canAnswerChallenge = false
                val canAnswerDrawTwo = false
                var selectedWhiteRule by remember(matchId) { mutableStateOf("تغییر_رنگ") }
                val privatePeek = onlineState?.optJSONObject("privatePeek")?.takeIf { it.optString("for") == me }
                val topCard = onlineState?.optString("topCard", "") ?: ""
                val topParts = topCard.split("|", limit = 2)
                val topFace = topParts.getOrElse(1) { "" }
                val currentColor = onlineState?.optString("currentColor", "") ?: ""
                val result = onlineState?.optString("result", "") ?: ""
                val unoPending = onlineState?.optString("unoPending", "") ?: ""
                val canCallUno = unoPending == me
                val canCatchUno = unoPending.isNotBlank() && unoPending != me
                var wildColor by remember(matchId) { mutableStateOf("قرمز") }
                val colors = listOf("قرمز", "آبی", "سبز", "زرد")
                var unoChatMessages by remember(matchId) { mutableStateOf(JSONArray()) }
                var unoChatDraft by remember(matchId) { mutableStateOf("") }
                LaunchedEffect(matchId) {
                    while (true) {
                        try { val chat = PartyXApi.request(context, "/api/game/chat", JSONObject().put("matchId", matchId)); if (!chat.has("error")) unoChatMessages = chat.optJSONArray("messages") ?: JSONArray() } catch (_: Exception) { }
                        delay(2200)
                    }
                }
                val colorValues = mapOf("قرمز" to Color(0xFFE53935), "آبی" to Color(0xFF1E88E5), "سبز" to Color(0xFF43A047), "زرد" to Color(0xFFFDD835), "وحشی" to Color(0xFFE0A52E))
                suspend fun sendUnoAction(payload: JSONObject) {
                    val response = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", payload))
                    if (response.has("error")) {
                        connectionError = when (response.optString("error")) {
                            "card_not_playable" -> "این کارت با رنگ یا عدد کارت وسط جور نیست."
                            "wild_draw_four_not_allowed" -> "کارت +۴ را فقط وقتی کارت هم‌رنگ نداری می‌توانی بازی کنی."
                            "only_drawn_card_can_be_played" -> "بعد از کشیدن کارت، فقط همان کارت را می‌توانی بازی کنی."
                            "uno_call_not_available" -> "در حال حاضر نوبت اعلام اونو برای تو نیست."
                            "uno_catch_not_available" -> "فرصت گرفتن اونو تمام شده است."
                            "already_drew_this_turn" -> "این نوبت قبلاً کارت کشیده‌ای."
                            "shield_not_in_hand" -> "کارت سپر در دستت نیست."
                            "ghost_target_must_have_fewest" -> "کارت روح فقط بازیکنی را هدف می‌گیرد که کمترین کارت را دارد."
                            "target_invalid" -> "بازیکن هدف معتبر نیست."
                            "shield_only_defense" -> "سپر فقط برای دفاع در برابر +۲ و +۴ قابل استفاده است."
                            "not_your_turn" -> "الان نوبت تو نیست."
                            else -> "حرکت انجام نشد: ${response.optString("error")}"
                        }
                    } else {
                        onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                        connectionError = ""
                    }
                }
                Surface(Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(22.dp),
                    color = if (lightTheme) Color(0xFFFFFFFF) else Color(0xFF0C1722), border = BorderStroke(1.5.dp, Color(0xFFD8B86A).copy(alpha=.72f)), shadowElevation = 18.dp) {
                    Column(Modifier.fillMaxWidth().background(
                        Brush.verticalGradient(if(lightTheme) listOf(Color.White,Color(0xFFF2F6FB),Color(0xFFE7EEF7)) else listOf(Color(0xFF1A3440), Color(0xFF10252D), Color(0xFF0B1722))),
                        RoundedCornerShape(22.dp)
                    ).padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("UNO", color = if(lightTheme) Color(0xFF493719) else Color(0xFFFFF8E8), fontSize = 28.sp, fontWeight = FontWeight.Black)
                                Text("۱۲۰ کارت • بازی گروهی", color = if(lightTheme) Color(0xFF806F54) else Color(0xFF9FC7B8), fontSize = 10.sp)
                            }
                            Surface(shape = RoundedCornerShape(50.dp), color = if (myTurn) Color(0xFFB7F36B) else Color(0xFF203D35), shadowElevation = 7.dp) {
                                Text(if (result == "won") "پایان بازی" else if (myTurn) "نوبت تو" else "نوبت $currentPlayer",
                                    color = if (myTurn) Color(0xFF173021) else Color(0xFFD8EDE3), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                        Spacer(Modifier.height(13.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            players?.let { list ->
                                for (i in 0 until list.length()) {
                                    val playerName = list.optString(i)
                                    val active = playerName == currentPlayer && result.isEmpty()
                                    val turnCardColor by animateColorAsState(
                                        targetValue = if (lightTheme) { if (active) Color(0xFFFFE6A6) else Color(0xFFF4F0E6) } else { if (active) Color(0xFF285B46) else Color(0xFF19362F) },
                                        animationSpec = tween(360), label = "uno-turn-card-$i")
                                    val turnBorderColor by animateColorAsState(
                                        targetValue = if (lightTheme) { if (active) Color(0xFFE0A52E) else Color(0xFFD8CDB8) } else { if (active) Color(0xFFB7F36B) else Color(0xFF35564B) },
                                        animationSpec = tween(360), label = "uno-turn-border-$i")
                                    val turnScale by animateFloatAsState(
                                        targetValue = if (active) 1.035f else 1f,
                                        animationSpec = tween(360), label = "uno-turn-scale-$i")
                                    Surface(Modifier.weight(1f).scale(turnScale), shape = RoundedCornerShape(13.dp),
                                        color = turnCardColor,
                                        border = BorderStroke(1.dp, turnBorderColor), shadowElevation = 7.dp) {
                                        Column(Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(if (playerName == me) "تو" else playerName, color = if(lightTheme) Color(0xFF38270D) else if (active) Color(0xFFDBFFAD) else Color(0xFFE4F1EB),
                                                fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            val playerCardCount = handCounts?.optInt(playerName, 0) ?: 0
                                            Text("$playerCardCount کارت", color = if(lightTheme) Color(0xFF705A35) else Color(0xFFA8C6B9), fontSize = 9.sp)
                                            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                for (cardIndex in 0 until minOf(playerCardCount, 7)) {
                                                    var backVisible by remember(matchId, playerName, cardIndex) { mutableStateOf(false) }
                                                    LaunchedEffect(matchId, playerName, cardIndex) {
                                                        delay((i * 430 + cardIndex * 65).toLong())
                                                        backVisible = true
                                                    }
                                                    val dealProgress by animateFloatAsState(targetValue = if (backVisible) 1f else 0f,
                                                        animationSpec = tween(280), label = "uno-deal-player-$i-$cardIndex")
                                                    Surface(Modifier.width(7.dp).height(11.dp).graphicsLayer {
                                                        alpha = dealProgress
                                                        translationY = (1f - dealProgress) * 15f
                                                    }, shape = RoundedCornerShape(2.dp), color = Color(0xFF293A56),
                                                        border = BorderStroke(1.dp, SessionGold.copy(alpha = .8f))) {}
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        var discardVisible by remember(matchId, topCard) { mutableStateOf(false) }
                        LaunchedEffect(matchId, topCard) { discardVisible = true }
                        val discardProgress by animateFloatAsState(targetValue = if (discardVisible) 1f else .72f,
                            animationSpec = tween(300), label = "uno-discard-enter")
                        Surface(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF142A2D),
                            border = BorderStroke(1.dp, Color(0xFFD8B86A).copy(alpha = .55f)),
                            shadowElevation = 8.dp
                        ) {
                            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("میز بازی", color = if (lightTheme) Color(0xFF806F54) else Color(0xFFA8C6B9),
                                        fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("جهت بازی", color = if (lightTheme) Color(0xFF806F54) else Color(0xFFA8C6B9), fontSize = 9.sp)
                                    Text(if (direction < 0) "↶" else "↷", color = SessionGold, fontSize = 18.sp,
                                        fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp).rotate(directionRotation))
                                }
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Surface(Modifier.width(62.dp).height(90.dp), shape = RoundedCornerShape(11.dp),
                                            color = Color(0xFF202C43), border = BorderStroke(2.dp, SessionGold), shadowElevation = 7.dp) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("UNO", color = SessionGold, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                                Text("✦", color = Color.White.copy(alpha = .45f), fontSize = 22.sp,
                                                    modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp))
                                            }
                                        }
                                        Text("دسته برداشت", color = if (lightTheme) Color(0xFF806F54) else SessionMuted, fontSize = 9.sp,
                                            modifier = Modifier.padding(top = 5.dp))
                                        Text("${onlineState?.optInt("drawPileCount", 0) ?: 0} کارت",
                                            color = if (lightTheme) Color(0xFF493719) else SessionCream, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1.25f)) {
                                        Surface(Modifier.width(96.dp).height(132.dp).graphicsLayer {
                                            scaleX = discardProgress
                                            scaleY = discardProgress
                                            rotationZ = (1f - discardProgress) * -18f
                                            translationY = (1f - discardProgress) * 20f
                                        }, shape = RoundedCornerShape(16.dp),
                                            color = if (topParts.firstOrNull() == "ویژه" || topParts.firstOrNull() == "وحشی") Color(0xFF17191F) else colorValues[topParts.firstOrNull()] ?: Color(0xFFE0A52E),
                                            border = BorderStroke(3.dp, Color(0xFFFFF4D6)), shadowElevation = 15.dp) {
                                            Box(Modifier.fillMaxSize().padding(7.dp), contentAlignment = Alignment.Center) {
                                                Surface(Modifier.fillMaxSize(), shape = RoundedCornerShape(11.dp),
                                                    color = Color.White.copy(alpha = .08f), border = BorderStroke(1.dp, Color.White.copy(alpha = .42f))) {}
                                                Text(topFace, color = Color.White.copy(alpha = .92f), fontSize = 9.sp, fontWeight = FontWeight.Black,
                                                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp))
                                                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = .2f), shadowElevation = 7.dp) {
                                                    Text(when (topFace) {
                                                        "برعکس" -> "↶"
                                                        "+2" -> "+۲"
                                                        "پرش" -> "⊘"
                                                        "تغییر رنگ" -> "W"
                                                        "روح" -> "👻"
                                                        "ایکس‌ری" -> "◉"
                                                        "هدف" -> "◎"
                                                        "سپر" -> "◇"
                                                        "سفید" -> "✦"
                                                        "+4" -> "+۴"
                                                        else -> topFace.ifBlank { "—" }
                                                    }, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp).then(if (topFace == "برعکس") Modifier.rotate(directionRotation) else Modifier))
                                                }
                                                Text(topFace, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp))
                                            }
                                        }
                                        Text("کارت وسط", color = if (lightTheme) Color(0xFF806F54) else SessionMuted, fontSize = 9.sp,
                                            modifier = Modifier.padding(top = 5.dp))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Surface(Modifier.width(62.dp).height(90.dp), shape = RoundedCornerShape(11.dp),
                                            color = Color(0xFF303849), border = BorderStroke(1.dp, Color.White.copy(alpha = .55f)), shadowElevation = 6.dp) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("▤", color = Color.White, fontSize = 27.sp)
                                            }
                                        }
                                        Text("کارت‌های بازی‌شده", color = if (lightTheme) Color(0xFF806F54) else SessionMuted, fontSize = 9.sp,
                                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 5.dp))
                                        Text("${onlineState?.optInt("discardPileCount", 1) ?: 1} کارت",
                                            color = if (lightTheme) Color(0xFF493719) else SessionCream, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                                Surface(Modifier.fillMaxWidth().padding(top = 9.dp), color = if (lightTheme) Color(0xFFFFE9B8) else Color(0xFF203A35),
                                    shape = RoundedCornerShape(11.dp), border = BorderStroke(1.dp, SessionGold.copy(alpha = .24f))) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("رنگ فعال", color = if (lightTheme) Color(0xFF76501A) else Color(0xFFA8C6B9), fontSize = 9.sp,
                                            modifier = Modifier.weight(1f))
                                        Box(Modifier.size(10.dp).background(colorValues[currentColor] ?: SessionGold, CircleShape))
                                        Text(currentColor.ifBlank { "—" }, color = if (lightTheme) Color(0xFF493719) else SessionCream,
                                            fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
                                    }
                                }
                            }
                        }
                        if (lastActionMessage.isNotBlank()) {
                            Surface(Modifier.fillMaxWidth().padding(top = 10.dp), color = Color(0xFF2A251B),
                                shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, SessionGold.copy(alpha = .65f)), shadowElevation = 7.dp) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (topFace == "برعکس") "↶" else "+۲", color = SessionGold, fontSize = 20.sp,
                                        fontWeight = FontWeight.Black, modifier = Modifier.padding(end = 9.dp))
                                    Text(lastActionMessage, color = SessionCream, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (haveDrawn) Text(if (drawnCard.split("|", limit = 2).let { it.size == 2 && (it[0] == "وحشی" || it[0] == currentColor || it[1] == topFace) }) "کارت کشیده‌شده قابل بازی است؛ می‌توانی آن را بازی کنی یا نوبت را رد کنی." else "کارت کشیده‌شده قابل بازی نیست؛ نوبت را رد کن.", color = SessionGold,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        if (hand?.length() == 1) Text("UNO! فقط یک کارت باقی مانده است.", color = SessionGold,
                            fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                        Text("کارت‌های تو  •  ${hand?.length() ?: 0} کارت", color = if(lightTheme) Color(0xFF493719) else Color(0xFFE5F4EB), fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 15.dp, bottom = 8.dp))
                        if (canCallUno || canCatchUno) {
                            Row(Modifier.fillMaxWidth().padding(bottom = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (canCallUno) Button(onClick = {
                                    actionBusy = true
                                    scope.launch {
                                        try { sendUnoAction(JSONObject().put("type", "call_uno")) }
                                        catch (_: Exception) { connectionError = "اعلام اونو ثبت نشد." }
                                        finally { actionBusy = false }
                                    }
                                }, enabled = !actionBusy, modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = if (lightTheme) Color.White else Color(0xFF282116))) {
                                    Text("اعلام UNO!", fontWeight = FontWeight.Black)
                                }
                                if (canCatchUno) OutlinedButton(onClick = {
                                    actionBusy = true
                                    scope.launch {
                                        try { sendUnoAction(JSONObject().put("type", "catch_uno")) }
                                        catch (_: Exception) { connectionError = "گرفتن اونو انجام نشد." }
                                        finally { actionBusy = false }
                                    }
                                }, enabled = !actionBusy, modifier = Modifier.weight(1f)) {
                                    Text("گرفتن UNO (+۲)")
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (hand != null) for (i in 0 until hand.length()) {
                                val card = hand.optString(i)
                                val parts = card.split("|", limit = 2)
                                val cardColor = parts.firstOrNull() ?: ""
                                val face = parts.getOrElse(1) { "" }
                                val playableByDraw = !haveDrawn || card == drawnCard
                                val matchesDiscard = cardColor == "وحشی" || cardColor == "ویژه" || cardColor == currentColor || face == topFace
                                val canPlayThisCard = myTurn && result.isEmpty() && !actionBusy && playableByDraw && matchesDiscard
                                var dealVisible by remember(matchId, card) { mutableStateOf(false) }
                                LaunchedEffect(matchId, card) { delay(i * 75L); dealVisible = true }
                                val dealProgress by animateFloatAsState(targetValue = if (dealVisible) 1f else 0f,
                                    animationSpec = tween(460, delayMillis = (i * 28).coerceAtMost(240), easing = FastOutSlowInEasing), label = "uno-deal-$i")
                                val cardLift by animateFloatAsState(targetValue = if (canPlayThisCard) 1f else 0f,
                                    animationSpec = tween(220), label = "uno-card-lift-$i")
                                val playProgress by animateFloatAsState(targetValue = if (playingUnoCard == card) 1f else 0f,
                                    animationSpec = tween(230, easing = FastOutSlowInEasing), label = "uno-card-play-$i")
                                Surface(Modifier.width(82.dp).height(122.dp).graphicsLayer {
                                    alpha = dealProgress * (1f - playProgress)
                                    translationY = (1f - dealProgress) * 54f - cardLift * 8f - playProgress * 150f
                                    scaleX = (.78f + .22f * dealProgress) * (1f + cardLift * .035f) * (1f - playProgress * .28f)
                                    scaleY = (.78f + .22f * dealProgress) * (1f + cardLift * .035f) * (1f - playProgress * .28f)
                                    rotationZ = ((i - ((hand?.length() ?: 1) - 1) / 2f) * 1.15f).coerceIn(-7f, 7f)
                                    cameraDistance = 18f * density
                                }.clickable(
                                    enabled = canPlayThisCard) {
                                    if (face == "روح" || face == "ایکس‌ری" || face == "هدف") {
                                        pendingTargetCard = card
                                    } else if (cardColor == "وحشی" || cardColor == "ویژه") {
                                        pendingWildCard = card
                                    } else {
                                        actionBusy = true
                                        playingUnoCard = card
                                        scope.launch {
                                            try {
                                                delay(230L)
                                                sendUnoAction(JSONObject().put("type", "play_card").put("card", card))
                                            } catch (_: Exception) { connectionError = "ارتباط برقرار نشد؛ دوباره تلاش کن." }
                                            finally { actionBusy = false; playingUnoCard = "" }
                                        }
                                    }
                                }, color = (if (cardColor == "ویژه" || cardColor == "وحشی") Color(0xFF111318) else colorValues[cardColor] ?: Color(0xFFE0A52E)).copy(alpha = if (canPlayThisCard) 1f else .58f), shape = RoundedCornerShape(13.dp),
                                    border = BorderStroke(if (card == drawnCard && haveDrawn) 3.dp else if (cardColor == "ویژه" || cardColor == "وحشی") 2.dp else 1.5.dp,
                                        if (card == drawnCard && haveDrawn) Color(0xFFFFD66B) else if (canPlayThisCard) Color.White.copy(alpha = .95f) else Color.White.copy(alpha = .22f)), shadowElevation = if (canPlayThisCard) 18.dp else 4.dp) {
                                    Box(Modifier.fillMaxSize().padding(6.dp)) {
                                        Surface(Modifier.fillMaxSize(), shape = RoundedCornerShape(10.dp),
                                            color = Color.White.copy(alpha=.055f), border = BorderStroke(1.dp, Color.White.copy(alpha=.24f))) {}
                                        Text(if (cardColor == "وحشی") "وحشی" else if (cardColor == "ویژه") "ویژه" else cardColor, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        Surface(Modifier.align(Alignment.Center), shape = RoundedCornerShape(50), color = if (cardColor == "ویژه" || cardColor == "وحشی") Color(0xFF30343C) else Color.White.copy(alpha = .18f), shadowElevation = 7.dp) {
                                            Text(when (face) {
                                                "برعکس" -> "↶"
                                                "+2" -> "+۲"
                                                "پرش" -> "⊘"
                                                "تغییر رنگ" -> "W"
                                                "روح" -> "👻"
                                                "ایکس‌ری" -> "👁"
                                                "هدف" -> "◎"
                                                "سپر" -> "🛡"
                                                "سفید" -> "✦"
                                                "+4" -> "+۴"
                                                else -> face
                                            }, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp))
                                        }
                                        Text(face, color = Color.White, fontSize = 8.sp, modifier = Modifier.align(Alignment.BottomEnd))
                                    }
                                }
                            }
                        }
                        if (pendingWildCard.isNotBlank()) {
                            Text("رنگ جدید را انتخاب کن تا کارت وحشی بازی شود", color = SessionGold,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                            if (pendingWildCard.endsWith("|سفید")) {
                                Text("قانون کارت سفید", color = SessionMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 5.dp))
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    listOf("فقط تغییر رنگ" to "تغییر_رنگ", "همه +۱" to "همه_یک_کارت", "پرش" to "پرش", "برعکس" to "برعکس").forEach { (label, value) ->
                                        FilterChip(selected = selectedWhiteRule == value, onClick = { selectedWhiteRule = value }, label = { Text(label, fontSize = 9.sp) })
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                colors.forEach { color ->
                                    Surface(Modifier.weight(1f).height(42.dp).clickable(enabled = !actionBusy) {
                                        wildColor = color
                                        val chosenCard = pendingWildCard
                                        actionBusy = true
                                        playingUnoCard = chosenCard
                                        scope.launch {
                                            try {
                                                delay(230L)
                                                val payload = JSONObject().put("type", "play_card").put("card", chosenCard).put("wildColor", color)
                                                if (chosenCard.endsWith("|سفید")) payload.put("whiteRule", selectedWhiteRule)
                                                sendUnoAction(payload)
                                            } catch (_: Exception) { connectionError = "ارتباط برقرار نشد؛ دوباره تلاش کن." }
                                            finally { actionBusy = false; pendingWildCard = ""; playingUnoCard = "" }
                                        }
                                    }, shape = RoundedCornerShape(11.dp), color = colorValues[color]!!,
                                        border = BorderStroke(2.dp, Color.White.copy(alpha = .8f)), shadowElevation = 7.dp) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(color, color = if (color == "زرد") Color(0xFF292929) else Color.White,
                                                fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                            TextButton(onClick = { pendingWildCard = "" }) { Text("انصراف از انتخاب رنگ") }
                        }
                        if (pendingTargetCard.isNotBlank()) {
                            Text(when (pendingTargetCard.substringAfter("|")) {
                                "روح" -> "کسی را انتخاب کن که کمترین کارت را دارد."
                                "ایکس‌ری" -> "بازیکنی را انتخاب کن تا یک کارت از دستش فقط به تو نشان داده شود."
                                else -> "بازیکنی را برای دریافت ۴ کارت جریمه انتخاب کن."
                            }, color = SessionGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                            Text("رنگ ادامهٔ بازی را هم انتخاب کن:", color = SessionMuted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp, bottom = 4.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                colors.forEach { colorName ->
                                    FilterChip(selected = wildColor == colorName, onClick = { wildColor = colorName },
                                        label = { Text(colorName, fontSize = 9.sp) })
                                }
                            }
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                players?.let { list -> for (p in 0 until list.length()) {
                                    val targetName = list.optString(p)
                                    if (targetName != me) {
                                        OutlinedButton(onClick = {
                                            val selected = pendingTargetCard
                                            actionBusy = true
                                            playingUnoCard = selected
                                            scope.launch {
                                                try {
                                                    delay(230L)
                                                    sendUnoAction(JSONObject().put("type", "play_card").put("card", selected).put("target", targetName).put("wildColor", wildColor))
                                                }
                                                catch (_: Exception) { connectionError = "کارت ویژه اجرا نشد." }
                                                finally { actionBusy = false; pendingTargetCard = ""; playingUnoCard = "" }
                                            }
                                        }, enabled = !actionBusy) { Text(targetName, fontSize = 10.sp) }
                                    }
                                } }
                            }
                            TextButton(onClick = { pendingTargetCard = "" }) { Text("انصراف") }
                        }
                        if (privatePeek != null) {
                            Surface(Modifier.fillMaxWidth().padding(top = 8.dp), color = Color(0xFF25364A), shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SessionGold)) {
                                Text("کارت دیده‌شده از ${privatePeek.optString("target")}: ${privatePeek.optString("card")}",
                                    color = SessionCream, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(11.dp))
                            }
                        }
                        if (canAnswerDrawTwo) {
                            Surface(Modifier.fillMaxWidth().padding(top = 10.dp), color = Color(0xFF3B2B1D),
                                shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SessionGold), shadowElevation = 7.dp) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("کارت +۲ روی تو بازی شده", color = SessionGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Text("دو کارت جریمه به‌صورت خودکار برداشته می‌شود؛ سپر قابلیت دفاعی ندارد.", color = SessionCream, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            actionBusy = true
                                            scope.launch { try { sendUnoAction(JSONObject().put("type", "accept_draw_two")) } finally { actionBusy = false } }
                                        }, enabled = !actionBusy, modifier = Modifier.weight(1f)) { Text("برداشتن +۲") }
                                        OutlinedButton(onClick = {
                                            actionBusy = true
                                            scope.launch { try { sendUnoAction(JSONObject().put("type", "play_shield")) } finally { actionBusy = false } }
                                        }, enabled = !actionBusy, modifier = Modifier.weight(1f)) { Text("دفاع با سپر") }
                                    }
                                }
                            }
                        }
                        if (canAnswerChallenge) {
                            Surface(Modifier.fillMaxWidth().padding(top = 10.dp), color = Color(0xFF3B2B1D),
                                shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SessionGold), shadowElevation = 7.dp) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("کارت +۴ بازی شده است", color = SessionGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Text("چهار کارت جریمه به‌صورت خودکار برداشته می‌شود و نوبت تو رد می‌شود.", color = SessionCream, fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 4.dp))
                                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            actionBusy = true
                                            scope.launch {
                                                try { sendUnoAction(JSONObject().put("type", "challenge_draw_four")) }
                                                catch (_: Exception) { connectionError = "بررسی کارت انجام نشد." }
                                                finally { actionBusy = false }
                                            }
                                        }, enabled = !actionBusy, modifier = Modifier.weight(1f)) { Text("چالش +۴") }
                                        Button(onClick = {
                                            actionBusy = true
                                            scope.launch {
                                                try { sendUnoAction(JSONObject().put("type", "accept_draw_four")) }
                                                catch (_: Exception) { connectionError = "ثبت جریمه انجام نشد." }
                                                finally { actionBusy = false }
                                            }
                                        }, enabled = !actionBusy, modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = if (lightTheme) Color.White else Color(0xFF282116))) {
                                            Text("قبول +۴")
                                        }
                                        OutlinedButton(onClick = {
                                            actionBusy = true
                                            scope.launch {
                                                try { sendUnoAction(JSONObject().put("type", "play_shield")) }
                                                catch (_: Exception) { connectionError = "دفاع با سپر انجام نشد." }
                                                finally { actionBusy = false }
                                            }
                                        }, enabled = !actionBusy, modifier = Modifier.weight(1f)) { Text("دفاع با سپر") }
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                actionBusy = true
                                scope.launch {
                                    try { sendUnoAction(JSONObject().put("type", "draw_card")) }
                                    catch (_: Exception) { connectionError = "کارت کشیدن انجام نشد؛ اتصال یا نوبت را بررسی کن." }
                                    finally { actionBusy = false }
                                }
                            }, enabled = myTurn && result.isEmpty() && !actionBusy && !haveDrawn, modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = if (lightTheme) Color.White else Color(0xFF282116)),
                                shape = RoundedCornerShape(12.dp)) { Text(if (actionBusy) "..." else "کشیدن کارت", fontWeight = FontWeight.Bold) }
                            OutlinedButton(onClick = {
                                actionBusy = true
                                scope.launch {
                                    try { sendUnoAction(JSONObject().put("type", "pass_turn")) }
                                    catch (_: Exception) { connectionError = "پایان نوبت ثبت نشد." }
                                    finally { actionBusy = false }
                                }
                            }, enabled = myTurn && result.isEmpty() && !actionBusy && haveDrawn, modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)) { Text("پایان نوبت") }
                        }
                        if (result == "won") Text("برنده: ${onlineState?.optString("winner", "")}", color = SessionGold,
                            fontSize = 15.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 12.dp))
                        if (connectionError.isNotBlank()) Text(connectionError, color = Color(0xFFFF8A9B), fontSize = 11.sp,
                            modifier = Modifier.padding(top = 8.dp))

                        Text("کارت‌های ویژه با ظاهر مشکی طراحی شده‌اند و هنگام بازی رنگ ادامهٔ دست را انتخاب می‌کنی. کارت سپر یک کارت عادی است و قابلیت دفاع ندارد؛ جریمه‌های +۲ و +۴ خودکار اعمال می‌شوند.",
                            color = Color(0xFF9FC7B8), fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
                    }
                }
            }
            "اسم و فامیل" -> {
                val categories = onlineState?.optJSONArray("activeCategories")?.let { array ->
                    (0 until array.length()).mapNotNull { index -> array.optJSONObject(index)?.let { it.optString("title") to it.optString("id") } }
                } ?: listOf("اسم" to "name", "فامیل" to "surname", "شهر" to "city", "کشور" to "country", "غذا" to "food", "حیوان" to "animal")
                var answerValues by remember(matchId) { mutableStateOf(mapOf("name" to "", "surname" to "", "city" to "", "country" to "", "food" to "", "animal" to "")) }
                var botInputMessage by remember(matchId) { mutableStateOf("") }
                val answers = categories.map { answerValues[it.second] ?: "" }
                val result = onlineState?.optString("result", "") ?: ""
                val submissions = onlineState?.optJSONObject("submissions")
                val rawSubmissions = onlineState?.optJSONObject("rawSubmissions")
                val validation = onlineState?.optJSONObject("validation")
                val botMessages = onlineState?.optJSONArray("botMessages")
                val scores = onlineState?.optJSONObject("scores")
                val categoryScores = onlineState?.optJSONObject("categoryScores")
                val earlyFinishRemainingMs = onlineState?.optLong("earlyFinishRemainingMs", 0L) ?: 0L
                val myName = PartyXApi.username(context)
                val alreadySubmitted = submissions?.has(myName) == true
                val currentTurn = onlineState?.optString("currentTurn", "") ?: ""
                val myTurn = currentTurn.isBlank() || currentTurn == myName
                val turnRemaining = ((onlineState?.optLong("turnRemainingMs", 0L) ?: 0L) + 999L) / 1000L
                val roundDuration = (onlineState?.optInt("turnSeconds", 60) ?: 60).coerceAtLeast(1)
                val timerProgress = (turnRemaining.toFloat() / roundDuration.toFloat()).coerceIn(0f, 1f)
                val roundReady = onlineState?.optBoolean("turnReady", false) ?: false
                val smoothTimerProgress by animateFloatAsState(targetValue = if (roundReady) timerProgress else 1f, animationSpec = tween(950, easing = FastOutSlowInEasing), label = "name-family-timer-smooth")
                val filledAnswers = answers.count { it.isNotBlank() }
                val letter = onlineState?.optString("letter", "م") ?: "م"
                Surface(Modifier.fillMaxWidth().padding(top = 8.dp), color = if(lightTheme) Color(0xFFFFF8E8) else Color(0xFF2D2618),
                    shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, sessionAccent.copy(alpha = .55f)), shadowElevation = 3.dp) {
                    Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("همهٔ پاسخ‌ها با حرف «$letter»", color = if(lightTheme) Color(0xFF4A3516) else SessionCream, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                        Surface(color = sessionAccent, shape = RoundedCornerShape(15.dp), shadowElevation = 9.dp) {
                            Text(letter, color = Color(0xFF211A0B), fontSize = 30.sp, fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp))
                        }
                    }
                }
                if (categories.isEmpty()) {
                    Surface(
                        Modifier.fillMaxWidth().padding(top = 14.dp),
                        color = if (lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SessionGold.copy(alpha = .55f))
                    ) {
                        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("فعلاً موضوعی برای این دست فعال نیست", color = if (lightTheme) Color(0xFF81530A) else SessionGold, fontWeight = FontWeight.Black)
                            Text("مدیر سرور باید دست‌کم یک دسته‌بندی اسم‌وفامیل را فعال کند. تنظیمات سرور پس از همگام‌سازی در بازی اعمال می‌شوند.",
                                color = if (lightTheme) Color(0xFF59431F) else SessionCream, fontSize = 11.sp, textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
                Surface(color=if(lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,SessionGold.copy(alpha=.5f)),modifier=Modifier.fillMaxWidth().padding(bottom=8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if(alreadySubmitted) "پاسخ‌ها ثبت شدند" else "فرصت این دور",color=if(lightTheme) Color(0xFF8A5A00) else SessionGold,fontWeight=FontWeight.Black,fontSize=14.sp)
                                Text(if(alreadySubmitted) "منتظر تکمیل پاسخ دیگر بازیکنان بمان." else filledAnswers.toString() + " از " + categories.size + " موضوع تکمیل شده",color=if(lightTheme) Color(0xFF59431F) else SessionCream,fontSize=11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(turnRemaining.toString() + " ثانیه", color=if(earlyFinishRemainingMs > 0L || turnRemaining <= 10) Color(0xFFE45D42) else SessionGold,fontWeight=FontWeight.Black,fontSize=14.sp)
                                
                            }
                        }
                        LinearProgressIndicator(progress = { smoothTimerProgress }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp).height(7.dp), color = if(turnRemaining <= 10) Color(0xFFE45D42) else SessionGold, trackColor = if(lightTheme) Color(0xFFE7D7B7) else Color(0xFF59472B))
                        LinearProgressIndicator(progress = { if(categories.isEmpty()) 0f else filledAnswers.toFloat()/categories.size }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(5.dp), color = Color(0xFF39A879), trackColor = if(lightTheme) Color(0xFFE7D7B7) else Color(0xFF59472B))
                    }
                }
                categories.forEachIndexed { index, item ->
                    Surface(color = if(lightTheme) Color.White else Color(0xFF29251D), shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if(answers[index].isNotBlank()) Color(0xFF39A879).copy(alpha=.65f) else SessionGold.copy(alpha=.25f)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(.30f)) {
                                Text((index + 1).toString() + ". " + item.first, color = if(lightTheme) Color(0xFF8A5A00) else SessionGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(if(answers[index].isNotBlank()) "تکمیل شد ✓" else "خالی", color = if(answers[index].isNotBlank()) Color(0xFF27966A) else SessionMuted, fontSize = 9.sp)
                            }
                            OutlinedTextField(
                        value = answers[index],
                        onValueChange = { value ->
                            val required = letter.trim().firstOrNull()?.toString()
                                ?.replace("ي", "ی")?.replace("ك", "ک")?.replace("آ", "ا")?.replace("أ", "ا")?.replace("إ", "ا")
                            val first = value.firstOrNull()?.toString()
                                ?.replace("ي", "ی")?.replace("ك", "ک")?.replace("آ", "ا")?.replace("أ", "ا")?.replace("إ", "ا")
                            if (value.isNotEmpty() && (required.isNullOrBlank() || first != required)) {
                                botInputMessage = "اول باید خود حرف «$letter» را بنویسی؛ تا وقتی پاسخ با این حرف شروع نشود، ادامهٔ آن پذیرفته نمی‌شود."
                            } else {
                                botInputMessage = ""
                                answerValues = answerValues + (item.second to value.take(30))
                            }
                        },
                        label = { Text("اول «$letter» را بنویس") },
                        singleLine = true,
                        enabled = myTurn && roundReady && !alreadySubmitted && result.isEmpty() && !actionBusy,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = sessionAccent,
                            unfocusedBorderColor = if (lightTheme) Color(0xFFE5C98F) else Color(0xFF76532D),
                            focusedLabelColor = sessionAccent,
                            unfocusedLabelColor = if (lightTheme) Color(0xFF8A6A32) else SessionMuted,
                            focusedTextColor = if (lightTheme) Color(0xFF493719) else SessionCream,
                            unfocusedTextColor = if (lightTheme) Color(0xFF493719) else SessionCream,
                            cursorColor = sessionAccent
                        ),
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.weight(.70f)
                    )
                        }
                    }
                }
                if (botInputMessage.isNotBlank()) Text(botInputMessage, color = Color(0xFFFFB36B), fontSize = 11.sp)
                Text("بازیکنان آماده: " + (submissions?.length() ?: 0) + " از " + (onlineState?.optJSONArray("players")?.length() ?: 0), color = SessionMuted, fontSize = 12.sp)
                botMessages?.let { messages ->
                    if (messages.length() > 0 && result == "round_complete") {
                        Surface(Modifier.fillMaxWidth().padding(top = 8.dp), color = if(lightTheme) Color(0xFFFFF8E8) else Color(0xFF252A33), shape = RoundedCornerShape(13.dp), shadowElevation = 7.dp) {
                            Column(Modifier.padding(10.dp)) {
                                Text("نتیجهٔ بررسی پاسخ‌ها", color = SessionGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                for (i in 0 until messages.length()) Text(messages.optString(i), color = if(lightTheme) Color(0xFF493719) else SessionCream, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
                if (result == "round_complete") {
                    Text(
                        if (onlineState?.optString("winner").isNullOrBlank()) "پایان دور • نتیجه: مساوی" else "پایان دور • برنده: ${onlineState?.optString("winner")}",
                        color = SessionGold, fontWeight = FontWeight.Black
                    )
                    val player = PartyXApi.username(context)
                    val playerRaw = rawSubmissions?.optJSONObject(player)
                    val playerVerdicts = validation?.optJSONObject(player)
                    Surface(Modifier.fillMaxWidth().padding(top = 7.dp), color = if (lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18), shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, SessionGold.copy(alpha = .22f)), shadowElevation = 7.dp) {
                        Column(Modifier.padding(10.dp)) {
                            Text("پاسخ‌های تو", color = if(lightTheme) Color(0xFF8A5A00) else SessionGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            categories.forEach { item ->
                                val raw = playerRaw?.optString(item.second).orEmpty()
                                val verdictLabel = when (playerVerdicts?.optString(item.second).orEmpty()) {
                                    "valid" -> "تأیید ربات"
                                    "wrong_letter" -> "رد: حرف"
                                    "unknown_meaning" -> "رد: واژه‌نامه"
                                    else -> if (raw.isBlank()) "بدون پاسخ" else "در انتظار بررسی"
                                }
                                val earned = categoryScores?.optJSONObject(item.second)?.optInt(player, 0) ?: 0
                                Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.first, color = SessionMuted, fontSize = 9.sp)
                                        Text(raw.ifBlank { "—" }, color = if(lightTheme) Color(0xFF493719) else SessionCream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text(verdictLabel, color = if (playerVerdicts?.optString(item.second) == "valid") Color(0xFF27966A) else Color(0xFFE28B62), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text("+$earned", color = if (earned > 0) Color(0xFF27966A) else SessionMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                                    if (raw.isNotBlank()) {
                                        TextButton(
                                            onClick = {
                                                if (reportingNameFamilyField == null && item.second !in reportedNameFamilyFields) {
                                                    reportingNameFamilyField = item.second
                                                    scope.launch {
                                                        try {
                                                            val response = PartyXApi.request(
                                                                context,
                                                                "/api/game/action",
                                                                JSONObject().put("matchId", matchId).put("action", JSONObject()
                                                                    .put("type", "report_answer")
                                                                    .put("target", player)
                                                                    .put("field", item.second)
                                                                    .put("answer", raw))
                                                            )
                                                            if (response.optBoolean("success")) {
                                                                if (item.second !in reportedNameFamilyFields) reportedNameFamilyFields.add(item.second)
                                                                connectionError = if (response.optBoolean("alreadyReported")) "این پاسخ قبلاً گزارش شده است." else "گزارش پاسخ ثبت شد و برای بررسی مدیر ارسال شد."
                                                            } else {
                                                                connectionError = when (response.optString("error")) {
                                                                    "invalid_game_report" -> "گزارش پذیرفته نشد؛ اطلاعات پاسخ یا مرحله با سرور مطابقت ندارد."
                                                                    "game_not_finished" -> "ابتدا باید مرحله تمام شود."
                                                                    else -> "ثبت گزارش انجام نشد: ${response.optString("error")}"
                                                                }
                                                            }
                                                        } catch (_: Exception) {
                                                            connectionError = "ارتباط با سرور برای ثبت گزارش برقرار نشد."
                                                        } finally {
                                                            reportingNameFamilyField = null
                                                        }
                                                    }
                                                }
                                            },
                                            enabled = reportingNameFamilyField == null && item.second !in reportedNameFamilyFields,
                                            contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)
                                        ) {
                                            Text(
                                                when {
                                                    item.second in reportedNameFamilyFields -> "گزارش شد"
                                                    reportingNameFamilyField == item.second -> "در حال ارسال"
                                                    else -> "گزارش"
                                                },
                                                color = SessionGold,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            }
                            Text("${scores?.optInt(player) ?: 0} امتیاز", color = if(lightTheme) Color(0xFF8A5A00) else SessionGold, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                        }
                    }
                }
                if (connectionError.isNotBlank()) Text(connectionError, color = Color(0xFFFF8A9B), fontSize = 11.sp)
                Button(
                    onClick = {
                        val payload = JSONObject()
                        categories.forEachIndexed { index, item -> payload.put(item.second, answers[index].trim()) }
                        actionBusy = true
                        scope.launch {
                            try {
                                val submitResponse = PartyXApi.request(
                                    context, "/api/game/action",
                                    JSONObject().put("matchId", matchId)
                                        .put("action", JSONObject().put("type", "submit_round").put("answers", payload))
                                )
                                if (!submitResponse.optBoolean("success", false)) {
                                    connectionError = when (submitResponse.optString("error")) {
                                        "round_not_started" -> "هنوز همهٔ بازیکنان آماده نشده‌اند؛ چند لحظه صبر کن."
                                        "round_expired" -> "زمان این دور تمام شده؛ نتیجه در حال محاسبه است."
                                        "already_submitted" -> "پاسخ‌های تو قبلاً ثبت شده‌اند."
                                        "game_finished" -> "این دور قبلاً به پایان رسیده است."
                                        else -> "ثبت پاسخ انجام نشد: " + submitResponse.optString("error", "خطای نامشخص")
                                    }
                                } else {
                                    connectionError = "پاسخ‌ها ثبت شدند؛ منتظر ثبت پاسخ دیگر بازیکنان بمان."
                                    try {
                                        onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                                    } catch (_: Exception) {
                                        connectionError = "پاسخ ثبت شد؛ دریافت نتیجهٔ تازه ناموفق بود. صفحه به‌زودی به‌روزرسانی می‌شود."
                                    }
                                }
                            } catch (_: Exception) {
                                connectionError = "ثبت پاسخ انجام نشد؛ اتصال یا وضعیت مسابقه را بررسی کن."
                            } finally { actionBusy = false }
                        }
                    },
                    enabled = categories.isNotEmpty() && roundReady && !alreadySubmitted && result.isEmpty() && !actionBusy,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                ) { Text(if (actionBusy) "در حال ثبت..." else if (alreadySubmitted) "ثبت شد؛ منتظر دیگران..." else "پایان نوبت و ثبت پاسخ‌ها") }
            }
            "دار کلمات" -> {
                var guessLetter by remember(matchId) { mutableStateOf("") }
                val masked = onlineState?.optString("masked", "□□□□□") ?: "□□□□□"
                val attempts = onlineState?.optInt("attemptsLeft", 6) ?: 6
                val result = onlineState?.optString("result", "") ?: ""
                val used = onlineState?.optJSONArray("usedLetters")
                Surface(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    color = if(lightTheme) Color(0xFFFFF8E8) else Color(0xFF282116),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, SessionGold.copy(alpha = .48f)),
                    shadowElevation = 12.dp
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("WORD QUEST", color = if(lightTheme) Color(0xFF9A6814) else SessionGold, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                                Text("کلمه را کشف کن", color = SessionCream, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                Text("با هر حدس اشتباه، یک فرصت کم می‌شود.", color = SessionMuted, fontSize = 10.sp)
                            }
                            Surface(color = if(attempts <= 2) Color(0xFFFFE3DF) else if(lightTheme) Color(0xFFFFE9B8) else Color(0xFF493719), shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$attempts", color = if(attempts <= 2) Color(0xFFC64A3B) else if(lightTheme) Color(0xFF81530A) else SessionGold, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                    Text("فرصت", color = if(lightTheme) Color(0xFF806F54) else SessionMuted, fontSize = 9.sp)
                                }
                            }
                        }
                        HangmanFigure(wrongGuesses = (6 - attempts).coerceIn(0, 6), modifier = Modifier.fillMaxWidth().height(145.dp).padding(top = 8.dp))
                        Surface(color = if(lightTheme) Color.White else Color(0xFF1E1A13), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SessionGold.copy(alpha = .28f)), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Text(masked.toCharArray().joinToString("   "), color = if(lightTheme) Color(0xFF70470A) else SessionGold, fontSize = 27.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 17.dp))
                        }
                        LinearProgressIndicator(
                            progress = { attempts.toFloat().coerceIn(0f, 6f) / 6f },
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(7.dp),
                            color = if(attempts <= 2) Color(0xFFE56D5D) else Color(0xFF43B581),
                            trackColor = if(lightTheme) Color(0xFFE9DFC9) else Color(0xFF51432D)
                        )
                        if (result == "won") Text("آفرین! کلمه را پیدا کردید.", color = Color(0xFF27966A), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        if (result == "lost") Text("فرصت‌ها تمام شد؛ این دور باخت جمعی بود.", color = Color(0xFFE56D5D), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        if (connectionError.isNotBlank()) Text(connectionError, color = Color(0xFFE56D5D), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                        OutlinedTextField(
                            value = guessLetter,
                            onValueChange = { guessLetter = it.take(1) },
                            label = { Text("یک حرف وارد کن") },
                            singleLine = true,
                            enabled = result.isEmpty() && !actionBusy,
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                        )
                        Button(
                            onClick = {
                                val letter = guessLetter.trim()
                                if (letter.isNotEmpty()) {
                                    actionBusy = true
                                    scope.launch {
                                        try {
                                            PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "guess").put("letter", letter)))
                                            onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                                            guessLetter = ""
                                            connectionError = ""
                                        } catch (_: Exception) {
                                            connectionError = "این حرف قبلاً استفاده شده یا اتصال قطع است."
                                        } finally { actionBusy = false }
                                    }
                                }
                            },
                            enabled = guessLetter.isNotBlank() && result.isEmpty() && !actionBusy,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SessionGold, contentColor = Color(0xFF35270F)),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text(if(actionBusy) "در حال بررسی..." else "ثبت حدس", fontWeight = FontWeight.Black) }
                        val usedText = if (used == null) "" else (0 until used.length()).joinToString(" • ") { used.optString(it) }
                        if (usedText.isNotBlank()) {
                            Text("حروف استفاده‌شده", color = SessionMuted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
                            Surface(color = if(lightTheme) Color.White else Color(0xFF1E1A13), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(usedText, color = SessionCream, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp))
                            }
                        }
                        Text("همهٔ بازیکنان با هم کلمه را حدس می‌زنند.", color = SessionMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 12.dp), textAlign = TextAlign.Center)
                    }
                }
            }
            "نقاشی و حدس" -> {
                val drawing = onlineState ?: JSONObject()
                val me = PartyXApi.username(context)
                val drawer = drawing.optString("drawer")
                val isDrawer = drawer.trim().equals(me.trim(), ignoreCase = true)
                val drawingResult = drawing.optString("result")
                val strokes = drawing.optJSONArray("strokes") ?: JSONArray()
                val correctGuessers = drawing.optJSONArray("correctGuessers")?.takeIf { it.length() > 0 } ?: drawing.optJSONArray("lastTurnGuessers") ?: JSONArray()
                var guessDraft by remember(matchId) { mutableStateOf("") }
                var reportSent by remember(matchId) { mutableStateOf(false) }
                val activeStroke = remember(matchId, drawing.optLong("turnStartedAt", 0L)) { mutableStateListOf<Offset>() }
                val pendingDrawingStrokes = remember(matchId, drawing.optLong("turnStartedAt", 0L)) { mutableStateListOf<JSONObject>() }
                var strokeUploadBusy by remember(matchId, drawing.optLong("turnStartedAt", 0L)) { mutableStateOf(false) }
                var pendingStrokeBaseRevision by remember(matchId, drawing.optLong("turnStartedAt", 0L)) {
                    mutableIntStateOf(drawing.optInt("strokeRevision", strokes.length()))
                }
                LaunchedEffect(strokes.length(), drawing.optInt("strokeRevision"), pendingDrawingStrokes.size) {
                    val revision = drawing.optInt("strokeRevision", strokes.length())
                    while (pendingDrawingStrokes.isNotEmpty() &&
                        pendingDrawingStrokes.first().optInt("expectedRevision", Int.MAX_VALUE) <= revision
                    ) pendingDrawingStrokes.removeAt(0)
                    if (pendingDrawingStrokes.isEmpty()) pendingStrokeBaseRevision = revision
                }
                var selectedDrawingColor by remember(matchId) { mutableStateOf("#FFD45C") }
                var selectedBrushWidth by remember(matchId) { mutableIntStateOf(5) }
                var ownedDrawingBrushes by remember(matchId) { mutableStateOf(setOf<String>()) }
                LaunchedEffect(matchId) {
                    try {
                        val profileData = PartyXApi.request(context, "/api/profile")
                        val inventory = profileData.optJSONArray("inventory") ?: JSONArray()
                        ownedDrawingBrushes = (0 until inventory.length()).map { inventory.optString(it) }.toSet()
                    } catch (_: Exception) { }
                }
                val drawingPalette = buildList {
                    addAll(listOf("#263238", "#FFD45C", "#FF7777", "#75BCEB", "#83D7A5", "#FFB36B", "#E7A8D8"))
                    if ("drawing_brush_pink" in ownedDrawingBrushes) add("#F472B6")
                    if ("drawing_brush_cyan" in ownedDrawingBrushes) add("#00CFE8")
                    if ("drawing_brush_gold" in ownedDrawingBrushes) add("#FFC247")
                    if ("drawing_brush_violet" in ownedDrawingBrushes) add("#9B83FF")
                }
                val drawingColor = Color(android.graphics.Color.parseColor(selectedDrawingColor))
                val urgentTimer = drawing.optLong("turnRemainingMs", 60000L) <= 10000L
                val pulseTransition = rememberInfiniteTransition(label = "drawingPulse")
                val timerPulse by pulseTransition.animateFloat(1f, 1.075f, infiniteRepeatable(tween(430, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "timerPulse")
                val canvasId = drawing.optString("canvasId", "")
                val canvasBackground = when(canvasId) { "drawing_canvas_sky" -> Color(0xFFE6F4FF); "drawing_canvas_rose" -> Color(0xFFFFE4EF); "drawing_canvas_night" -> Color(0xFF17211D); "drawing_canvas_mint" -> Color(0xFFDDF7E9); "drawing_canvas_sunset" -> Color(0xFFFFD7A8); "drawing_canvas_rainbow" -> Color(0xFFFFE6C7); "drawing_canvas_forest" -> Color(0xFFDDF2D2); "drawing_canvas_lavender" -> Color(0xFFEEE6FF); "drawing_canvas_lemon" -> Color(0xFFFFF3B8); "drawing_canvas_ocean" -> Color(0xFFC9F0F2); "drawing_canvas_coral" -> Color(0xFFFFD6C9); "drawing_canvas_berry" -> Color(0xFFE9D5F5); "drawing_canvas_sand" -> Color(0xFFF0E0C2); "drawing_canvas_slate" -> Color(0xFFDCE4EA); "drawing_canvas_ink" -> Color(0xFF243247); "drawing_canvas_peach" -> Color(0xFFFFE0C2); "drawing_canvas_ice" -> Color(0xFFDDF7FF); "drawing_canvas_meadow" -> Color(0xFFD8EACB); else -> Color(0xFFFFFCF4) }
                val canvasBrush = when(canvasId) {
                    "drawing_canvas_ocean" -> Brush.linearGradient(listOf(Color(0xFFE0FBFC), Color(0xFF8EDCE6), Color(0xFFB8E9F0)))
                    "drawing_canvas_coral" -> Brush.linearGradient(listOf(Color(0xFFFFE6DC), Color(0xFFFFB8A2), Color(0xFFFFD1C2)))
                    "drawing_canvas_berry" -> Brush.linearGradient(listOf(Color(0xFFF9E5F5), Color(0xFFD9B5E8), Color(0xFFEBD7FA)))
                    "drawing_canvas_sand" -> Brush.linearGradient(listOf(Color(0xFFFFF1D6), Color(0xFFE7C99D), Color(0xFFF6E3BE)))
                    "drawing_canvas_slate" -> Brush.linearGradient(listOf(Color(0xFFEAF0F5), Color(0xFFB8C7D5), Color(0xFFD5E0E9)))
                    "drawing_canvas_ink" -> Brush.linearGradient(listOf(Color(0xFF40516D), Color(0xFF1E2B42), Color(0xFF33435E)))
                    "drawing_canvas_peach" -> Brush.linearGradient(listOf(Color(0xFFFFF0DE), Color(0xFFFFC99E), Color(0xFFFFE0C2)))
                    "drawing_canvas_ice" -> Brush.linearGradient(listOf(Color(0xFFF0FCFF), Color(0xFFA8E3F3), Color(0xFFDDF7FF)))
                    "drawing_canvas_meadow" -> Brush.linearGradient(listOf(Color(0xFFEAF5DF), Color(0xFFB6D59B), Color(0xFFD8EACB)))
                    "drawing_canvas_night" -> Brush.linearGradient(listOf(Color(0xFF263B34), Color(0xFF101A17), Color(0xFF1B3029)))
                    else -> Brush.linearGradient(listOf(canvasBackground.copy(alpha=.96f), canvasBackground.copy(alpha=.78f), canvasBackground))
                }
                suspend fun drawingAction(payload: JSONObject) {
                    val response = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId", matchId).put("action", payload))
                    val actionError = response.optString("error")
                    // Refresh even after a rejected action: the server may already have advanced
                    // the turn, and the previous client state must not keep stale controls visible.
                    try {
                        val fresh = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                        if (!fresh.has("error") &&
                            fresh.optLong("updatedAt", 0L) >= (onlineState?.optLong("updatedAt", 0L) ?: 0L) &&
                            fresh.optInt("strokeRevision", fresh.optJSONArray("strokes")?.length() ?: 0) >=
                                (onlineState?.optInt("strokeRevision", onlineState?.optJSONArray("strokes")?.length() ?: 0) ?: 0)
                        ) onlineState = fresh
                    } catch (e: Exception) {
                        if (actionError.isBlank()) throw e
                    }
                    connectionError = when (actionError) {
                        "only_drawer_can_draw" -> "فقط نقاش می‌تواند روی بوم رسم کند."
                        "already_awarded" -> "این بازیکن قبلاً جایزه گرفته است."
                        "already_reported" -> "برای این نوبت قبلاً گزارش ثبت شده است."
                        "only_drawer_can_advance" -> "فقط نقاش فعلی می‌تواند نوبت را تمام کند."
                        else -> if (actionError.isNotBlank()) "عملیات انجام نشد: $actionError" else ""
                    }
                }
                suspend fun uploadPendingDrawingStrokes() {
                    if (strokeUploadBusy) return
                    strokeUploadBusy = true
                    try {
                        while (true) {
                            val pending = pendingDrawingStrokes.firstOrNull { !it.optBoolean("uploaded", false) } ?: break
                            val payload = JSONObject()
                                .put("type", "add_stroke")
                                .put("color", pending.optString("color"))
                                .put("width", pending.optInt("width", 5))
                                .put("points", JSONArray(pending.optJSONArray("points")?.toString() ?: "[]"))
                            val response = PartyXApi.request(
                                context, "/api/game/action",
                                JSONObject().put("matchId", matchId).put("action", payload)
                            )
                            if (response.has("error")) {
                                connectionError = if (response.optString("error") == "invalid_stroke")
                                    "خط نقاشی بیش از حد طولانی بود؛ دوباره امتحان کن."
                                else "ارسال خط نقاشی ناموفق بود؛ خط روی بوم نگه داشته شده است."
                                break
                            }
                            pending.put("uploaded", true)
                            val fresh = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                            if (!fresh.has("error") &&
                                fresh.optLong("updatedAt", 0L) >= (onlineState?.optLong("updatedAt", 0L) ?: 0L) &&
                                fresh.optInt("strokeRevision", fresh.optJSONArray("strokes")?.length() ?: 0) >=
                                    (onlineState?.optInt("strokeRevision", onlineState?.optJSONArray("strokes")?.length() ?: 0) ?: 0)
                            ) onlineState = fresh
                            connectionError = ""
                        }
                    } catch (_: Exception) {
                        connectionError = "ارتباط هنگام ذخیرهٔ نقاشی قطع شد؛ خط‌های ارسال‌نشده روی بوم باقی می‌مانند."
                    } finally {
                        strokeUploadBusy = false
                    }
                }
                Surface(
                    Modifier.fillMaxWidth().then(if (game == "نقاشی و حدس") Modifier.weight(1.3f) else Modifier).padding(top = 2.dp),
                    color = if (lightTheme) Color(0xFFFFFEFA) else Color(0xFF171A16),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, if (lightTheme) Color(0xFFE7C66F) else Color(0xFF66512B)),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        Modifier.fillMaxSize().background(
                            Brush.linearGradient(
                                if (lightTheme) listOf(Color(0xFFFFFEFA), Color(0xFFFFF5D9), Color(0xFFFFE9B8))
                                else listOf(Color(0xFF20251F), Color(0xFF191E19), Color(0xFF302719))
                            ),
                            RoundedCornerShape(22.dp)
                        ).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val turnSeconds = drawing.optInt("turnSeconds", 60).coerceIn(15, 120)
                        val turnRemaining = drawing.optLong("turnRemainingMs", turnSeconds * 1000L).coerceAtLeast(0L)
                val drawingTurnReady = drawing.optBoolean("turnReady", drawing.optLong("turnStartedAt", 0L) > 0L)
                val smoothDrawingProgress by animateFloatAsState(targetValue = if (drawingTurnReady) (turnRemaining.toFloat() / (turnSeconds * 1000f)).coerceIn(0f, 1f) else 1f, animationSpec = tween(950, easing = FastOutSlowInEasing), label = "drawing-timer-smooth")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (isDrawer) "نقاش" else "حدس", color = Color(0xFFB7791F), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                Text("نقاشی و حدس", color = Color(0xFF263238), fontSize = 12.sp, fontWeight = FontWeight.Black)
                                Text(if (isDrawer) "کلمه را نقاشی کن" else "نقاش: $drawer", color = Color(0xFF6B7280), fontSize = 8.sp, fontWeight = FontWeight.Medium)
                                Surface(color = if (isDrawer) Color(0xFFFFE2A3) else Color(0xFF342A18), shape = RoundedCornerShape(30.dp), border = BorderStroke(1.dp, if (isDrawer) Color(0xFFFFC857) else Color(0xFFE2C98F))) { Text(if (isDrawer) "● نقاش فعال" else "● حالت حدس‌زدن", color = if (isDrawer) Color(0xFF805515) else Color(0xFFFFE7B0), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) }
                            }
                            Surface(Modifier.graphicsLayer { scaleX = if (urgentTimer) timerPulse else 1f; scaleY = if (urgentTimer) timerPulse else 1f }, color = if (urgentTimer) Color(0xFF4A2528) else Color(0xFF342A18), shape = RoundedCornerShape(17.dp), border = BorderStroke(1.5.dp, if (urgentTimer) Color(0xFFFB7185) else Color(0xFFE2C98F)), shadowElevation = 5.dp) {
                                Column(Modifier.padding(horizontal = 11.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (drawingTurnReady) "زمان باقی‌مانده" else "آماده‌سازی نوبت", color = Color(0xFFB8C5D8), fontSize = 8.sp)
                                    Text("%02d:%02d".format((turnRemaining / 60000L).toInt(), ((turnRemaining % 60000L) / 1000L).toInt()),
                                        color = if (urgentTimer) Color(0xFFFDA4AF) else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        LinearProgressIndicator(progress = { smoothDrawingProgress },
                            modifier = Modifier.fillMaxWidth().height(3.dp),
                            color = if (turnRemaining <= 10000L) Color(0xFFFB7185) else Color(0xFFFFC857), trackColor = Color(0xFF6D552B))
                        // Compact clue keeps more vertical space for the drawing board.
                        Surface(color = Color(0xFFFFF4D8), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(0xFFE7D8B5))) {
                            Text(
                                if (isDrawer) "کلمهٔ مخفی: ${drawing.optString("word")}" else "راهنما: ${drawing.optString("categoryHint", "اشیا")}",
                                color = Color(0xFF805515), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                                textAlign = TextAlign.Center, maxLines = 1
                            )
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().aspectRatio(1.55f),
                            color = if (lightTheme) Color.White else Color(0xFF17231C),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, if (lightTheme) Color(0xFFE2C98F) else Color(0xFF59705E)),
                            shadowElevation = 5.dp
                        ) {
                        Canvas(
                            Modifier.fillMaxSize().padding(2.dp)
                                .background(canvasBrush, RoundedCornerShape(14.dp))
                                .pointerInput(isDrawer, drawingResult, selectedDrawingColor, selectedBrushWidth) {
                                    if (isDrawer && drawingResult.isBlank()) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                            down.consume()
                                            activeStroke.clear()
                                            activeStroke.add(down.position)
                                            while (true) {
                                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                if (!change.pressed) {
                                                    change.consume()
                                                    break
                                                }
                                                activeStroke.add(change.position)
                                                change.consume()
                                            }
                                            if (activeStroke.size >= 2) {
                                                val rawPoints = activeStroke.toList()
                                                val sampledPoints = if (rawPoints.size <= 80) rawPoints else
                                                    (0 until 80).map { index -> rawPoints[index * (rawPoints.size - 1) / 79] }
                                                val points = JSONArray()
                                                sampledPoints.forEach { p ->
                                                    points.put(JSONObject().put("x", (p.x / size.width).coerceIn(0f,1f).toDouble())
                                                        .put("y", (p.y / size.height).coerceIn(0f,1f).toDouble()))
                                                }
                                                val pending = JSONObject()
                                                    .put("color", selectedDrawingColor)
                                                    .put("width", selectedBrushWidth)
                                                    .put("points", points)
                                                    .put("expectedRevision", pendingStrokeBaseRevision + pendingDrawingStrokes.size + 1)
                                                    .put("uploaded", false)
                                                pendingDrawingStrokes.add(pending)
                                                scope.launch { uploadPendingDrawingStrokes() }
                                            }
                                            activeStroke.clear()
                                        }
                                    }
                                }
                        ) {
                            fun renderLine(points: JSONArray, color: Color, width: Float) {
                                if (points.length() < 2) return
                                for (i in 1 until points.length()) {
                                    val a = points.optJSONObject(i - 1) ?: continue
                                    val b = points.optJSONObject(i) ?: continue
                                    drawLine(color, Offset((a.optDouble("x") * size.width).toFloat(), (a.optDouble("y") * size.height).toFloat()),
                                        Offset((b.optDouble("x") * size.width).toFloat(), (b.optDouble("y") * size.height).toFloat()),
                                        strokeWidth = width, cap = StrokeCap.Round)
                                }
                            }
                            // Layered, deterministic chalk/paper grain. This is part of the board surface,
                            // not a drawing stroke, so it remains when the drawer clears the board.
                            val textureLight = canvasId == "drawing_canvas_night" || canvasId == "drawing_canvas_ink"
                            val grainLight = if (textureLight) Color.White else Color(0xFF20352A)
                            val grainDark = if (textureLight) Color(0xFF08131B) else Color(0xFF10251D)
                            // Broad, very soft worn areas create the cloudy texture of a real chalkboard.
                            for (i in 0 until 24) {
                                val px = ((i * 73 + 19) % 997) / 997f * size.width
                                val py = ((i * 137 + 41) % 991) / 991f * size.height
                                val radius = (8 + (i * 17 % 31)).dp.toPx()
                                val shade = if (i % 3 == 0) grainLight else grainDark
                                drawCircle(shade.copy(alpha = if (i % 3 == 0) 0.025f else 0.018f), radius, Offset(px, py))
                            }
                            // Fine irregular grain, with no visible repeating grid.
                            for (i in 0 until 140) {
                                val px = ((i * 197 + i * i * 13 + 29) % 997) / 997f * size.width
                                val py = ((i * 313 + i * i * 7 + 53) % 991) / 991f * size.height
                                val radius = (0.25f + (i % 5) * 0.16f).dp.toPx()
                                val shade = if (i % 4 == 0) grainLight else grainDark
                                drawCircle(shade.copy(alpha = 0.045f + (i % 4) * 0.008f), radius, Offset(px, py))
                            }
                            // A few faded, short chalk rub marks add natural surface wear.
                            for (i in 0 until 16) {
                                val x = ((i * 89 + 7) % 983) / 983f * size.width
                                val y = ((i * 151 + 17) % 977) / 977f * size.height
                                val length = (5 + (i * 11 % 19)).dp.toPx()
                                drawLine(grainLight.copy(alpha = 0.025f), Offset(x, y),
                                    Offset(x + length, y + length * (((i % 5) - 2) * 0.08f)),
                                    strokeWidth = (0.35f + (i % 3) * 0.18f).dp.toPx(), cap = StrokeCap.Round)
                            }
                            for (i in 0 until strokes.length()) {
                                val stroke = strokes.optJSONObject(i) ?: continue
                                renderLine(stroke.optJSONArray("points") ?: JSONArray(), Color(android.graphics.Color.parseColor(stroke.optString("color","#F8F3E7"))),
                                    (stroke.optDouble("width",5.0) * density).toFloat())
                            }
                            for (pending in pendingDrawingStrokes) {
                                renderLine(pending.optJSONArray("points") ?: JSONArray(),
                                    Color(android.graphics.Color.parseColor(pending.optString("color", "#F8F3E7"))),
                                    (pending.optDouble("width", 5.0) * density).toFloat())
                            }
                            for (i in 1 until activeStroke.size) drawLine(drawingColor, activeStroke[i-1], activeStroke[i], strokeWidth = selectedBrushWidth.dp.toPx(), cap = StrokeCap.Round)
                        }
                        }
                        if (isDrawer) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFFFFF8E8),
                                shape = RoundedCornerShape(15.dp),
                                border = BorderStroke(1.dp, Color(0xFFE7D8B5))
                            ) {
                                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("ابزارهای طراحی", color = Color(0xFF493719), fontSize = 12.sp, fontWeight = FontWeight.Black,
                                            modifier = Modifier.weight(1f))
                                        Surface(color = Color(0xFFFFE9B8), shape = RoundedCornerShape(20.dp)) {
                                            Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Box(Modifier.size(10.dp).background(drawingColor, CircleShape).border(1.dp, Color(0xFF806B4B), CircleShape))
                                                Text("رنگ قلم", color = Color(0xFF76501A), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(start = 5.dp))
                                            }
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        drawingPalette.forEach { swatch ->
                                            val chosen = selectedDrawingColor == swatch
                                            Surface(
                                                Modifier.size(if (chosen) 30.dp else 27.dp)
                                                    .clickable(enabled = drawingResult.isBlank()) { selectedDrawingColor = swatch },
                                                color = Color(android.graphics.Color.parseColor(swatch)),
                                                shape = CircleShape,
                                                border = BorderStroke(if (chosen) 3.dp else 1.dp, if (chosen) Color(0xFF493719) else Color.White),
                                                shadowElevation = if (chosen) 4.dp else 1.dp
                                            ) {
                                                if (chosen) Box(contentAlignment = Alignment.Center) {
                                                    Text("✓", color = if (swatch.equals("#FFFFFF", true) || swatch.equals("#F8F3E7", true)) Color(0xFF493719) else Color.White,
                                                        fontSize = 12.sp, fontWeight = FontWeight.Black)
                                                }
                                            }
                                        }
                                    }
                                    Divider(color = Color(0xFFE7D8B5), thickness = 1.dp)
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("ضخامت قلم", color = Color(0xFF76501A), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f))
                                        listOf(3, 5, 8, 12).forEach { width ->
                                            val chosen = selectedBrushWidth == width
                                            Surface(
                                                Modifier.clickable(enabled = drawingResult.isBlank()) { selectedBrushWidth = width },
                                                color = if (chosen) Color(0xFFFFD978) else Color.White,
                                                shape = RoundedCornerShape(9.dp),
                                                border = BorderStroke(1.dp, if (chosen) Color(0xFFB87916) else Color(0xFFE7D8B5))
                                            ) {
                                                Row(Modifier.padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                    Box(Modifier.size((width + 2).dp).background(Color(0xFF493719), CircleShape))
                                                    Text("$width", color = Color(0xFF493719), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (isDrawer) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = {
                                    actionBusy = true
                                    scope.launch { try { drawingAction(JSONObject().put("type","clear_drawing")) } catch (_: Exception) { connectionError = "پاک‌کردن بوم ناموفق بود." } finally { actionBusy = false } }
                                }, modifier = Modifier.weight(1f), enabled = !actionBusy && !strokeUploadBusy && pendingDrawingStrokes.isEmpty() && drawingResult.isBlank()) { Text("پاک‌کردن بوم") }
                                OutlinedButton(onClick = {
                                    actionBusy = true
                                    scope.launch { try { drawingAction(JSONObject().put("type","next_drawer")) } catch (_: Exception) { connectionError = "تغییر نقاش انجام نشد." } finally { actionBusy = false } }
                                }, modifier = Modifier.weight(1f), enabled = !actionBusy && !strokeUploadBusy && drawingResult.isBlank()) { Text("پایان نوبت") }
                            }
                        } else {
                            val choices = drawing.optJSONArray("choiceWords") ?: JSONArray()
                            val alreadyGuessed = drawing.optBoolean("alreadyGuessed", false)
                            val myGuessIndex = drawing.optInt("myGuessIndex", -1)
                            val guessRows = (0 until 5).map { row ->
                                (0 until 2).map { col -> row * 2 + col }.filter { it < choices.length() }
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFFFFF8E8),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, Color(0xFFE7B84F)),
                                shadowElevation = 5.dp
                            ) {
                                Column(Modifier.padding(horizontal = 6.dp, vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("انتخاب پاسخ", color = Color(0xFF765016), fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                                        Text("${correctGuessers.length()}/${((drawing.optJSONArray("players")?.length() ?: 0) - 1).coerceAtLeast(0)} درست", color = Color(0xFF765016), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (choices.length() == 10) {
                                        guessRows.forEach { row ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                row.forEach { index ->
                                                    val word = choices.optString(index)
                                                    val selected = alreadyGuessed && myGuessIndex == index
                                                    Surface(
                                                        modifier = Modifier.weight(1f).height(36.dp)
                                                            .clickable(enabled = !alreadyGuessed && !actionBusy && drawingResult.isBlank()) {
                                                                actionBusy = true
                                                                scope.launch {
                                                                    try {
                                                                        val response = PartyXApi.request(
                                                                            context, "/api/game/action",
                                                                            JSONObject().put("matchId", matchId).put("action", JSONObject().put("type", "choose_guess").put("index", index))
                                                                        )
                                                                        if (response.has("error")) {
                                                                            connectionError = when (response.optString("error")) {
                                                                                "already_guessed" -> "این دور قبلاً گزینه‌ای انتخاب کرده‌ای."
                                                                                "invalid_choice" -> "این گزینه معتبر نیست؛ دوباره تلاش کن."
                                                                                "choices_missing" -> "گزینه‌های این دور هنوز از سرور دریافت نشده‌اند؛ چند لحظه صبر کن."
                                                                                "drawer_cannot_guess" -> "نقاش نمی‌تواند گزینه انتخاب کند."
                                                                                "game_finished" -> "این دور تمام شده است."
                                                                                else -> "ثبت انتخاب انجام نشد: ${response.optString("error")}"
                                                                            }
                                                                        } else {
                                                                            connectionError = if (response.optBoolean("correct")) "آفرین! جواب درست بود." else "این گزینه درست نبود؛ دور بعدی را آماده باش."
                                                                        }
                                                                        // Always reload authoritative state, including rejected requests, so stale
                                                                        // choice lists and already-guessed flags cannot leave the buttons stuck.
                                                                        onlineState = PartyXApi.request(context, "/api/game/state", JSONObject().put("matchId", matchId))
                                                                    } catch (_: Exception) {
                                                                        connectionError = "ارتباط هنگام ثبت انتخاب قطع شد."
                                                                    } finally { actionBusy = false }
                                                                }
                                                            },
                                                        color = if (selected) Color(0xFFFFD978) else Color.White,
                                                        shape = RoundedCornerShape(12.dp),
                                                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Color(0xFFB87916) else Color(0xFFE8D6B2)),
                                                        shadowElevation = if (selected) 3.dp else 1.dp
                                                    ) {
                                                        Box(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                                                            Text(word, color = Color(0xFF493719), fontSize = 10.5.sp, fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp))
                                                            Surface(Modifier.align(Alignment.CenterEnd), color = if (selected) Color(0xFF493719) else Color(0xFFFFE9B8), shape = CircleShape) {
                                                                Text(if (selected) "✓" else "${index + 1}", color = if (selected) Color.White else Color(0xFF765016), fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Text("در حال آماده‌سازی گزینه‌های این دور...", color = Color(0xFF8A765B), fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center)
                                    }
                                    if (alreadyGuessed) {
                                        val picked = choices.optString(myGuessIndex, "")
                                        Text(if (picked.isNotBlank()) "انتخاب تو: $picked • منتظر پایان دور باش." else "انتخابت ثبت شده؛ منتظر پایان دور باش.", color = Color(0xFF765016), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("فقط یک بار می‌توانی انتخاب کنی. جای گزینهٔ درست در هر دور عوض می‌شود.", color = Color(0xFF8A765B), fontSize = 10.sp)
                                    }
                                }
                            }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    try {
                                        val response = PartyXApi.request(context, "/api/game/action", JSONObject().put("matchId",matchId).put("action",JSONObject().put("type","report_drawer")))
                                        reportSent = response.optBoolean("success")
                                        connectionError = if (reportSent) "گزارش برای بررسی مدیر سرور ثبت شد." else "ثبت گزارش انجام نشد: ${response.optString("error")}"
                                    } catch (_: Exception) { connectionError = "ارسال گزارش ناموفق بود." }
                                }
                            }, modifier = Modifier.fillMaxWidth(), enabled = !reportSent && drawingResult.isBlank()) { Text(if (reportSent) "گزارش ثبت شد" else "گزارش تخلف نقاش") }
                        }
                        if (connectionError.isNotBlank()) Text(connectionError, color = Color(0xFFFF9A9A), fontSize = 10.sp)
                    }
                }
            }
            "نبرد موجودات" -> {
                val playerList=onlineState?.optJSONArray("players")
                val me=PartyXApi.username(context)
                val enemy=(0 until (playerList?.length() ?: 0)).map { playerList!!.optString(it) }.firstOrNull { it!=me }.orEmpty()
                val energy=onlineState?.optJSONObject("energy")?.optInt(me,10) ?: 10
                val maxEnergy=onlineState?.optInt("energyMax",10) ?: 10
                val towers=onlineState?.optJSONObject("towers")
                val myTower=towers?.optInt(me,900) ?: 900
                val enemyTower=towers?.optInt(enemy,900) ?: 900
                val units=onlineState?.optJSONArray("units") ?: JSONArray()
                val maxTower=onlineState?.optInt("towerMax",900) ?: 900
                val unitCosts=onlineState?.optJSONObject("unitCosts")
                val creatureChoices=listOf(
                    Triple("guardian","🛡️","نگهبان"),
                    Triple("archer","🏹","کماندار"),
                    Triple("golem","🗿","غول سنگی"),
                    Triple("spark","⚡","جرقه"),
                    Triple("assassin","🥷","سایه‌رو"),
                    Triple("bomber","💥","بمب‌انداز")
                ).map { Triple(it.first,it.second + " " + it.third,unitCosts?.optInt(it.first,when(it.first){"guardian"->3;"archer"->4;"golem"->6;"spark"->2;"assassin"->3;else->5}) ?: 3) }
                fun deployCreature(unit:String) {
                    if(actionBusy || resultCode.isNotBlank()) return
                    actionBusy=true
                    scope.launch {
                        try {
                            val sent=PartyXApi.request(context,"/api/game/action",JSONObject().put("matchId",matchId).put("action",JSONObject().put("type","deploy_unit").put("unit",unit).put("lane",selectedCreatureLane)))
                            if(sent.has("error")) connectionError=when(sent.optString("error")) {
                                "energy_low" -> "انرژی کافی نیست؛ کمی صبر کن."
                                "unit_cap" -> "تعداد موجودات هم‌زمان به سقف رسیده است."
                                "event_disabled" -> "این رویداد توسط مدیر سرور غیرفعال شده است."
                                else -> "اعزام موجود انجام نشد."
                            } else {
                                creatureHandOffset=(creatureHandOffset+1)%6
                                selectedCreatureUnit=creatureChoices[creatureHandOffset%6].first
                            }
                            onlineState=PartyXApi.request(context,"/api/game/state",JSONObject().put("matchId",matchId))
                        } catch(_:Exception) { connectionError="اتصال نبرد قطع شد؛ دوباره تلاش می‌کنیم." }
                        finally { actionBusy=false }
                    }
                }
                val duration=onlineState?.optInt("matchDurationSeconds",180) ?: 180
                val elapsed=((System.currentTimeMillis()-(onlineState?.optLong("startedAt",System.currentTimeMillis()) ?: System.currentTimeMillis()))/1000L).toInt()
                val remaining=(duration-elapsed).coerceAtLeast(0)
                val botNames=onlineState?.optJSONArray("botPlayers")
                val botMatch=botNames!=null && botNames.length()>0
                Surface(color=Color(0xFF14243B),shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Color(0xFFFFD978).copy(alpha=.35f)),shadowElevation=12.dp,modifier=Modifier.fillMaxWidth().padding(top=12.dp)) {
                    Column(Modifier.background(Brush.verticalGradient(listOf(Color(0xFF253D55),Color(0xFF14243B)))).padding(12.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("ARENA  •  میدان نبرد",color=Color(0xFFFFD978),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
                                Text(if(botMatch) "نبرد با ربات" else "نبرد آنلاین",color=SessionCream,fontSize=17.sp,fontWeight=FontWeight.Black)
                            }
                            Surface(color=Color(0xFF101A2B),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Color.White.copy(alpha=.10f))) {
                                Text("⏱  %02d:%02d".format(remaining/60,remaining%60),color=Color(0xFFFFD978),fontWeight=FontWeight.Black,fontSize=15.sp,modifier=Modifier.padding(horizontal=11.dp,vertical=8.dp))
                            }
                        }
                        val combat = onlineState?.optJSONObject("combatEvent")
                        val combatKind = combat?.optString("kind").orEmpty()
                        val combatAt = combat?.optLong("at", 0L) ?: 0L
                        val combatId = combat?.optString("id").orEmpty()
                        val combatFresh = combatAt > 0L && System.currentTimeMillis() - combatAt < 6500L
                        val combatLane = combat?.optInt("lane", -1) ?: -1
                        val combatTargetId = combat?.optString("targetId").orEmpty()
                        val combatTarget = combat?.optString("target").orEmpty()
                        if (combatFresh && combatKind.isNotBlank()) {
                            val laneName = if ((combat?.optInt("lane") ?: 0) == 0) "مسیر چپ" else "مسیر راست"
                            val destroyed = combatKind == "tower_destroyed"
                            val message = when (combatKind) {
                                "unit_hit" -> "⚔️ برخورد دو موجود در $laneName"
                                "tower_hit" -> "💥 برج در $laneName ضربه خورد"
                                "tower_destroyed" -> "🏚️ برج در $laneName نابود شد!"
                                else -> ""
                            }
                            if (message.isNotBlank()) {
                                Surface(color = if (destroyed) Color(0xFF542B38) else Color(0xFF263B50), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, if (destroyed) Color(0xFFFF718B) else Color(0xFFFFD978).copy(alpha=.55f)), modifier = Modifier.fillMaxWidth().padding(top = 9.dp)) {
                                    Text(message, color = SessionCream, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp), textAlign = TextAlign.Center)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            (0..1).forEach { lane ->
                                val enemyLaneHp=towers?.optInt("${enemy}_lane$lane",maxTower) ?: maxTower
                                val myLaneHp=towers?.optInt("${me}_lane$lane",maxTower) ?: maxTower
                                val towerWasHit = combatFresh && combatLane == lane && combatKind.startsWith("tower_") &&
                                    (combatTarget == "${enemy}_lane${lane}" || combatTarget == "${me}_lane${lane}")
                                var towerFlash by remember(combatId, lane) { mutableStateOf(towerWasHit) }
                                LaunchedEffect(combatId, lane, towerWasHit) {
                                    if (towerWasHit) { delay(260); towerFlash = false }
                                }
                                val towerScale by animateFloatAsState(targetValue=if(towerFlash) 1.035f else 1f, animationSpec=tween(260), label="tower-impact-$lane")
                                Column(Modifier.weight(1f).graphicsLayer { scaleX=towerScale; scaleY=towerScale }.background(Color(0xFF17283B),RoundedCornerShape(12.dp)).padding(8.dp)) {
                                    Text(if (enemyLaneHp <= 0) "🏚️ برج حریف نابود شد" else if(lane==0) "🔴 برج چپ حریف" else "🔴 برج راست حریف",color=if(enemyLaneHp<=0) Color(0xFFFF718B) else Color(0xFFFF8B9D),fontSize=9.sp,fontWeight=FontWeight.Bold)
                                    LinearProgressIndicator(progress={enemyLaneHp.toFloat().coerceIn(0f,maxTower.toFloat())/maxTower},modifier=Modifier.fillMaxWidth().padding(top=4.dp).height(6.dp),color=Color(0xFFFF718B),trackColor=Color.White.copy(alpha=.10f))
                                    Text("$enemyLaneHp / $maxTower",color=SessionMuted,fontSize=8.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(if (myLaneHp <= 0) "🏚️ برج تو نابود شد" else if(lane==0) "🔵 برج چپ تو" else "🔵 برج راست تو",color=if(myLaneHp<=0) Color(0xFFFF718B) else Color(0xFF70DFA8),fontSize=9.sp,fontWeight=FontWeight.Bold)
                                    LinearProgressIndicator(progress={myLaneHp.toFloat().coerceIn(0f,maxTower.toFloat())/maxTower},modifier=Modifier.fillMaxWidth().padding(top=4.dp).height(6.dp),color=Color(0xFF58D69A),trackColor=Color.White.copy(alpha=.10f))
                                    Text("$myLaneHp / $maxTower",color=SessionMuted,fontSize=8.sp)
                                }
                            }
                        }
                        Text("دو مسیر برای حمله و دفاع",color=SessionCream,fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=14.dp,bottom=6.dp))
                        for(lane in 0..1) {
                            val laneUnits=(0 until units.length()).mapNotNull { units.optJSONObject(it) }.filter { it.optInt("lane")==lane }
                            val selected=selectedCreatureLane==lane
                            Surface(color=if(selected) Color(0xFF314A61) else Color(0xFF172A40),shape=RoundedCornerShape(14.dp),border=BorderStroke(if(selected) 2.dp else 1.dp,if(selected) Color(0xFFFFD978) else Color.White.copy(alpha=.10f)),modifier=Modifier.fillMaxWidth().padding(vertical=4.dp).clickable {
                                selectedCreatureLane=lane
                            }) {
                                Column(Modifier.padding(horizontal=9.dp,vertical=8.dp)) {
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Text("مسیر ${lane+1}",color=if(selected) Color(0xFFFFD978) else SessionCream,fontWeight=FontWeight.Bold,fontSize=11.sp,modifier=Modifier.weight(1f))
                                        Text(if(selected) "برای اعزام انتخاب شده" else "انتخاب مسیر",color=SessionMuted,fontSize=8.sp)
                                    }
                                    Row(Modifier.fillMaxWidth().padding(top=7.dp).heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                            Text("🏰",fontSize=21.sp)
                                            Text("آبی",color=Color(0xFF70D9FF),fontSize=7.sp)
                                        }
                                        BoxWithConstraints(Modifier.weight(1f).padding(horizontal=6.dp).height(48.dp).background(Brush.horizontalGradient(listOf(Color(0xFF203A43),Color(0xFF31505A),Color(0xFF203A43))),RoundedCornerShape(10.dp))) {
                                            val trackWidth=maxWidth
                                            Box(Modifier.fillMaxWidth().height(2.dp).align(Alignment.Center).background(Color(0xFF8BB9A8).copy(alpha=.35f)))
                                            Box(Modifier.size(9.dp).align(Alignment.Center).background(Color(0xFFB4E5D6),CircleShape))
                                            laneUnits.forEach { unit ->
                                                key(unit.optString("id", unit.optString("owner")+"_"+unit.optString("unit")+"_"+unit.optDouble("position"))) {
                                                    val own=unit.optString("owner")==me
                                                    val worldProgress=((if(unit.optInt("side",0)==0) unit.optDouble("position") else 6.0-unit.optDouble("position"))/6.0).toFloat().coerceIn(0f,1f)
                                                    val animatedProgress by animateFloatAsState(targetValue=worldProgress,animationSpec=tween(durationMillis=1450,easing=FastOutSlowInEasing),label="unit-move")
                                                    val unitId=unit.optString("id")
                                                    val wasHit=combatFresh && combatKind=="unit_hit" && combatTargetId==unitId
                                                    var hitFlash by remember(combatId, unitId) { mutableStateOf(wasHit) }
                                                    LaunchedEffect(combatId, unitId, wasHit) {
                                                        if (wasHit) { delay(240); hitFlash=false }
                                                    }
                                                    val hitScale by animateFloatAsState(targetValue=if(hitFlash) 1.28f else 1f,animationSpec=tween(240),label="unit-hit-$unitId")
                                                    val emoji=when(unit.optString("unit")) { "guardian"->"🛡️"; "archer"->"🏹"; "golem"->"🗿"; "assassin"->"🥷"; "bomber"->"💥"; else->"⚡" }
                                                    Column(Modifier.align(Alignment.CenterStart).offset(x=(trackWidth-30.dp)*animatedProgress).width(30.dp).graphicsLayer { scaleX=hitScale; scaleY=hitScale },horizontalAlignment=Alignment.CenterHorizontally) {
                                                        Surface(color=if(own) Color(0xFF15516B) else Color(0xFF71394B),shape=CircleShape,border=BorderStroke(1.dp,if(own) Color(0xFF70D9FF) else Color(0xFFFF8B9D)),shadowElevation=7.dp) {
                                                            Box(Modifier.size(27.dp),contentAlignment=Alignment.Center) { Text(emoji,fontSize=15.sp) }
                                                        }
                                                        val hp=unit.optInt("hp",1).coerceAtLeast(0)
                                                        Box(Modifier.width(25.dp).height(3.dp).background(Color(0xFF522E3A),RoundedCornerShape(3.dp))) {
                                                            Box(Modifier.fillMaxHeight().fillMaxWidth((hp.toFloat()/unit.optInt("maxHp",hp.coerceAtLeast(1)).coerceAtLeast(1)).coerceIn(0f,1f)).background(if(own) Color(0xFF70DFA8) else Color(0xFFFF718B),RoundedCornerShape(3.dp)))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                            Text("🏰",fontSize=21.sp)
                                            Text("قرمز",color=Color(0xFFFF9DA9),fontSize=7.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top=10.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("⚡ انرژی",color=Color(0xFFFFD978),fontSize=12.sp,fontWeight=FontWeight.Black)
                            Spacer(Modifier.width(8.dp))
                            LinearProgressIndicator(progress={(energy.toFloat()/maxEnergy.coerceAtLeast(1)).coerceIn(0f,1f)},modifier=Modifier.weight(1f).height(9.dp),color=Color(0xFFFFD978),trackColor=Color.White.copy(alpha=.12f))
                            Text("  $energy/$maxEnergy",color=SessionCream,fontSize=12.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                }
                val visibleHand=(0 until 4).map { creatureChoices[(creatureHandOffset+it)%creatureChoices.size] }
                val nextHandCard=creatureChoices[(creatureHandOffset+4)%creatureChoices.size]
                Row(Modifier.fillMaxWidth().padding(top=14.dp,bottom=7.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("دسته کارت‌ها",color=SessionCream,fontSize=14.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f))
                    Text("۴ کارت فعال  •  بعدی: ${nextHandCard.second.substringBefore(" ")}",color=SessionMuted,fontSize=9.sp)
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    visibleHand.forEachIndexed { index, (id,label,cost) ->
                        val chosen=selectedCreatureUnit==id
                        val canUse=energy>=cost
                        Surface(modifier=Modifier.weight(1f).height(112.dp).clickable(enabled=canUse && !actionBusy && resultCode.isBlank()) { selectedCreatureUnit=id },color=if(chosen) Color(0xFF4A3C25) else Color(0xFF17263B),shape=RoundedCornerShape(topStart=13.dp,topEnd=13.dp,bottomStart=19.dp,bottomEnd=19.dp),border=BorderStroke(if(chosen) 2.dp else 1.dp,if(chosen) Color(0xFFFFD978) else Color.White.copy(alpha=.13f)),shadowElevation=if(chosen) 14.dp else 4.dp) {
                            Column(Modifier.fillMaxSize().padding(6.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween) {
                                Text(label.substringBefore(" "),fontSize=24.sp)
                                Text(label.substringAfter(" "),color=if(chosen) Color(0xFFFFD978) else SessionCream,fontSize=9.sp,fontWeight=FontWeight.Bold,maxLines=1)
                                Surface(color=if(canUse) Color(0xFF5B4925) else Color(0xFF343B46),shape=RoundedCornerShape(8.dp)) {
                                    Text("$cost ⚡",color=if(canUse) Color(0xFFFFD978) else SessionMuted,fontSize=10.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(horizontal=7.dp,vertical=4.dp))
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                    Surface(color=Color(0xFF26384B),shape=RoundedCornerShape(8.dp),border=BorderStroke(1.dp,Color.White.copy(alpha=.10f))) {
                        Row(Modifier.padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("کارت بعدی",color=SessionMuted,fontSize=8.sp)
                            Text("  ${nextHandCard.second}",color=SessionCream,fontSize=9.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                }
                Button(onClick={deployCreature(selectedCreatureUnit)},enabled=!actionBusy && energy >= (creatureChoices.firstOrNull { it.first==selectedCreatureUnit }?.third ?: 99) && resultCode.isBlank(),modifier=Modifier.fillMaxWidth().padding(top=10.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFFC857),contentColor=Color(0xFF1C2430))) {
                    Text("اعزام نیرو به مسیر ${selectedCreatureLane+1}",fontWeight=FontWeight.Black)
                }
                Text("سطح ارتقای نیروها روی قدرت و سلامت آن‌ها اثر می‌گذارد. برای ارتقا به صفحه رویدادها برگرد.",color=SessionMuted,fontSize=9.sp,modifier=Modifier.padding(top=8.dp),textAlign=TextAlign.Center)
                if(connectionError.isNotBlank()) Text(connectionError,color=Color(0xFFFF9A83),fontSize=11.sp,modifier=Modifier.padding(top=8.dp))
            }
            else -> {
                Card(Modifier.fillMaxWidth().padding(top = 20.dp), colors = CardDefaults.cardColors(containerColor = if (lightTheme) Color.White else Color(0xFF282116)), border = BorderStroke(1.dp, SessionGold.copy(alpha = .35f))) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("اتاق مسابقه باز شد", color = SessionGold, fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("بازی $game از صف خارج شد و صفحهٔ مخصوص آن باز شده است.", color = SessionCream, textAlign = TextAlign.Center, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        Text("این بازی هنوز موتور کامل و قوانین اجرایی همگام‌شده روی سرور ندارد. برای جلوگیری از نمایش نتیجهٔ ساختگی، فعلاً فقط راهنما و صفحهٔ اتاق نمایش داده می‌شود.", color = SessionMuted, textAlign = TextAlign.Center, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
                        OutlinedButton(onClick = { showGuide = true }, Modifier.fillMaxWidth().padding(top = 12.dp)) { Text("مشاهدهٔ دوبارهٔ راهنما") }
                    }
                }
            }
        }
    }
}



@Composable
private fun LudoArenaBoard(players: List<String>, pieces: JSONObject, modifier: Modifier = Modifier, lightTheme: Boolean = false) {
    val track = buildList<Pair<Int,Int>> {
        for (c in 1..13) add(0 to c)
        for (r in 1..13) add(r to 14)
        for (c in 13 downTo 1) add(14 to c)
        for (r in 13 downTo 1) add(r to 0)
    }
    val lane = listOf((1..6).map { it to 7 },(13 downTo 8).map { 7 to it },(13 downTo 8).map { it to 7 },(1..6).map { 7 to it })
    val colors = listOf(Color(0xFF35C978),Color(0xFFFFC247),Color(0xFFE0A52E),Color(0xFFFF596B))
    val bases = listOf(Color(0xFF174A39),Color(0xFF59451D),Color(0xFF1C3D65),Color(0xFF5A2937))
    val tokenCells = HashMap<Pair<Int,Int>,MutableList<Int>>()
    players.forEachIndexed { playerIndex, player ->
        val arr=pieces.optJSONArray(player) ?: org.json.JSONArray()
        for(piece in 0 until 4) {
            val pos=arr.optInt(piece,-1)
            val cell=when {
                pos<0 -> when(playerIndex%4) {
                    0 -> (2+piece/2*2) to (2+piece%2*2)
                    1 -> (2+piece/2*2) to (10+piece%2*2)
                    2 -> (10+piece/2*2) to (10+piece%2*2)
                    else -> (10+piece/2*2) to (2+piece%2*2)
                }
                pos>=52 -> lane[playerIndex%4][(pos-52).coerceIn(0,5)]
                else -> track[((playerIndex*13)+pos)%52]
            }
            tokenCells.getOrPut(cell){mutableListOf()}.add(playerIndex)
        }
    }
    Surface(modifier,color=if(lightTheme) Color(0xFFFFFCF4) else Color(0xFF211A0F),shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Color(0xFFFFC857).copy(alpha=.52f)),shadowElevation=8.dp) {
        Column(Modifier.padding(7.dp).graphicsLayer { rotationX=5f; cameraDistance=25f*density }) {
            for(row in 0..14) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(1.dp)) {
                    for(col in 0..14) {
                        val cell=row to col
                        val pathIndex=track.indexOf(cell)
                        val homeLaneIndex=lane.indexOfFirst { cell in it }
                        val baseIndex=when {
                            row<=5 && col<=5 -> 0
                            row<=5 && col>=9 -> 1
                            row>=9 && col>=9 -> 2
                            row>=9 && col<=5 -> 3
                            else -> -1
                        }
                        val bg=when {
                            baseIndex>=0 -> bases[baseIndex]
                            homeLaneIndex>=0 -> colors[homeLaneIndex].copy(alpha=.68f)
                            pathIndex>=0 -> if(lightTheme) Color(0xFFE9E2D2) else Color(0xFFF0EBDD)
                            row in 6..8 && col in 6..8 -> if(lightTheme) Color(0xFFFFE6A6) else Color(0xFF253D58)
                            else -> if(lightTheme) Color(0xFFF3EBDD) else Color(0xFF14233A)
                        }
                        val tokens=tokenCells[cell]
                        Box(Modifier.weight(1f).aspectRatio(1f).background(bg,RoundedCornerShape(2.dp)),contentAlignment=Alignment.Center) {
                            if(row==7 && col==7) Text("✦",fontSize=10.sp,color=Color(0xFFFFE08A))
                            if(!tokens.isNullOrEmpty()) Row(horizontalArrangement=Arrangement.spacedBy(0.dp),verticalAlignment=Alignment.CenterVertically) {
                                tokens.take(4).forEach { p -> Box(Modifier.size(if(tokens.size>2) 6.dp else 8.dp).background(colors[p%4],CircleShape)) }
                            }
                            if(pathIndex>=0 && pathIndex%13==0 && tokens.isNullOrEmpty()) Box(Modifier.size(5.dp).background(Color(0xFF718096),CircleShape))
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top=7.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                listOf("سبز","زرد","آبی","قرمز").forEachIndexed { index,name ->
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).background(colors[index],CircleShape))
                        Text(" $name",color=if(lightTheme) Color(0xFF66512D) else Color(0xFFC6AD78),fontSize=8.sp)
                    }
                }
            }
        }
    }
}


@Composable
private fun HangmanFigure(wrongGuesses: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val wood = Color(0xFFB88A42)
        val ink = Color(0xFF3A3328)
        val stroke = 6.dp.toPx()
        val baseY = size.height * .88f
        val postX = size.width * .28f
        val topY = size.height * .12f
        drawLine(wood, Offset(size.width * .10f, baseY), Offset(size.width * .58f, baseY), stroke, cap = StrokeCap.Round)
        drawLine(wood, Offset(postX, baseY), Offset(postX, topY), stroke, cap = StrokeCap.Round)
        drawLine(wood, Offset(postX, topY), Offset(size.width * .62f, topY), stroke, cap = StrokeCap.Round)
        drawLine(wood, Offset(size.width * .62f, topY), Offset(size.width * .62f, size.height * .22f), stroke, cap = StrokeCap.Round)
        if (wrongGuesses >= 1) drawCircle(ink, radius = size.height * .075f, center = Offset(size.width * .62f, size.height * .31f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
        if (wrongGuesses >= 2) drawLine(ink, Offset(size.width * .62f, size.height * .39f), Offset(size.width * .62f, size.height * .62f), stroke, cap = StrokeCap.Round)
        if (wrongGuesses >= 3) drawLine(ink, Offset(size.width * .62f, size.height * .45f), Offset(size.width * .51f, size.height * .56f), stroke, cap = StrokeCap.Round)
        if (wrongGuesses >= 4) drawLine(ink, Offset(size.width * .62f, size.height * .45f), Offset(size.width * .73f, size.height * .56f), stroke, cap = StrokeCap.Round)
        if (wrongGuesses >= 5) drawLine(ink, Offset(size.width * .62f, size.height * .62f), Offset(size.width * .52f, size.height * .78f), stroke, cap = StrokeCap.Round)
        if (wrongGuesses >= 6) drawLine(ink, Offset(size.width * .62f, size.height * .62f), Offset(size.width * .72f, size.height * .78f), stroke, cap = StrokeCap.Round)
    }
}
