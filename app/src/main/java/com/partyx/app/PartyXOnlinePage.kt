package com.partyx.app

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.json.JSONObject
import org.json.JSONArray

private val OnlineGold = Color(0xFFFFC857)
private val OnlinePanel = Color(0xFF332817)
private val OnlineCream = Color(0xFFFFF2D4)
private val OnlineMuted = Color(0xFFC6AD78)


@Composable
private fun PartyXAvatarImage(avatarId: String, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val drawableName = when (avatarId) {
        "🧙" -> "avatar_01"; "🐉" -> "avatar_02"; "🛡️" -> "avatar_03"; "🔥" -> "avatar_04"; "🧚" -> "avatar_05"
        "🏆" -> "avatar_06"; "🥷" -> "avatar_07"; "🎖️" -> "avatar_08"; "🎯" -> "avatar_09"; "👑" -> "avatar_10"
        "👨‍🚀" -> "avatar_11"; "🤖" -> "avatar_12"; "👽" -> "avatar_13"; "🦾" -> "avatar_14"; "🌌" -> "avatar_15"
        "🦊" -> "avatar_16"; "🐼" -> "avatar_17"; "🐱" -> "avatar_18"; "🐰" -> "avatar_19"; "🐨" -> "avatar_20"
        else -> avatarId
    }
    val resourceId = remember(drawableName) {
        context.resources.getIdentifier(drawableName, "drawable", context.packageName)
    }
    if (resourceId != 0) {
        Image(painter = painterResource(resourceId), contentDescription = "آواتار اختصاصی PARTY X", contentScale = ContentScale.Fit, modifier = modifier)
    } else {
        Text("✦", modifier = modifier, color = OnlineGold, textAlign = TextAlign.Center)
    }
}


@Composable
private fun ProfileFrameAvatar(frameId: String, avatar: String, photoUri: String = "", modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val photoBitmap = remember(photoUri) {
        if (photoUri.isBlank()) null else runCatching {
            context.contentResolver.openInputStream(Uri.parse(photoUri))?.use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
    }
    val neon = frameId == "frame_neon"
    val gold = frameId == "frame_gold"
    val colors = when {
        neon -> listOf(Color(0xFFFFB82E), Color(0xFFD49B25), Color(0xFFFF2BD6), Color(0xFFFFB82E))
        gold -> listOf(Color(0xFFFFF1A8), Color(0xFFFFB300), Color(0xFFFFE082), Color(0xFF9A5A00))
        else -> listOf(OnlineGold.copy(alpha = .45f), OnlineGold.copy(alpha = .16f))
    }
    val shape = RoundedCornerShape(if (neon || gold) 23.dp else 18.dp)
    Box(
        modifier = modifier
            .shadow(if (neon) 15.dp else 7.dp, shape)
            .background(Brush.linearGradient(colors), shape)
            .padding(if (neon || gold) 3.dp else 2.dp)
            .background(Color(0xFF342A18), RoundedCornerShape(20.dp))
            .border(1.dp, if (neon) Color(0xFFB7F7FF) else if (gold) Color(0xFFFFE8A3) else OnlineGold.copy(alpha = .35f), RoundedCornerShape(19.dp))
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap.asImageBitmap(),
                contentDescription = "تصویر پروفایل",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            PartyXAvatarImage(avatar, Modifier.fillMaxSize())
        }
    }
}


@Composable
private fun ProfileStatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier, lightTheme: Boolean = false) {
    val surface = if (lightTheme) Color(0xFFFFFEFA) else Color(0xFF28231A)
    val ink = if (lightTheme) Color(0xFF5C4215) else Color(0xFFFFE9B5)
    val muted = if (lightTheme) Color(0xFF8A795D) else Color(0xFFC6AD78)
    Surface(
        modifier = modifier,
        color = Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 7.dp,
        border = BorderStroke(1.dp, accent.copy(alpha = .38f))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        if (lightTheme) listOf(Color.White, Color(0xFFFFF8E9), accent.copy(alpha = .10f))
                        else listOf(Color(0xFF332A1B), surface, Color(0xFF211D16))
                    )
                )
                .padding(horizontal = 13.dp, vertical = 12.dp)
        ) {
            Box(Modifier.width(25.dp).height(3.dp).background(accent, RoundedCornerShape(5.dp)))
            Text(label, color = muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
            Text(value, color = ink, fontWeight = FontWeight.Black, fontSize = 21.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

data class PartyXOnlinePageCallbacks(
    val onLogout: () -> Unit = {},
    val onProfileUpdated: (JSONObject) -> Unit = {},
    val lightTheme: Boolean = false,
    val onThemeChanged: (Boolean) -> Unit = {},
    val musicEnabled: Boolean = true,
    val onMusicChanged: (Boolean) -> Unit = {},
    val musicVolume: Float = 0.32f,
    val onMusicVolumeChanged: (Float) -> Unit = {},
    val soundEffectsEnabled: Boolean = true,
    val onSoundEffectsChanged: (Boolean) -> Unit = {},
    val soundEffectsVolume: Float = 0.65f,
    val onSoundEffectsVolumeChanged: (Float) -> Unit = {},
    val visualEffectsEnabled: Boolean = true,
    val onVisualEffectsChanged: (Boolean) -> Unit = {},
    val onPlayUiSound: () -> Unit = {},
    val onOpenUpdates: () -> Unit = {},
    val onGameMatched: (String, String) -> Unit = { _, _ -> },
    val onOpenGuide: (String) -> Unit = {},
    val onStartEventGame: () -> Unit = {},
    val onOpenMissions: () -> Unit = {}
)

@Composable
fun PartyXOnlinePage(page: String, context: Context, selectedGame: String = "", callbacks: PartyXOnlinePageCallbacks = PartyXOnlinePageCallbacks()) {
    val onLogout = callbacks.onLogout
    val onProfileUpdated = callbacks.onProfileUpdated
    val lightTheme = callbacks.lightTheme
    val onThemeChanged = callbacks.onThemeChanged
    val musicEnabled = callbacks.musicEnabled
    val onMusicChanged = callbacks.onMusicChanged
    val musicVolume = callbacks.musicVolume
    val onMusicVolumeChanged = callbacks.onMusicVolumeChanged
    val soundEffectsEnabled = callbacks.soundEffectsEnabled
    val onSoundEffectsChanged = callbacks.onSoundEffectsChanged
    val soundEffectsVolume = callbacks.soundEffectsVolume
    val onSoundEffectsVolumeChanged = callbacks.onSoundEffectsVolumeChanged
    val visualEffectsEnabled = callbacks.visualEffectsEnabled
    val onVisualEffectsChanged = callbacks.onVisualEffectsChanged
    val onPlayUiSound = callbacks.onPlayUiSound
    val onOpenUpdates = callbacks.onOpenUpdates
    val onGameMatched = callbacks.onGameMatched
    val onOpenGuide = callbacks.onOpenGuide
    val onStartEventGame = callbacks.onStartEventGame
    val onOpenMissions = callbacks.onOpenMissions
    var pageEntrance by remember(page) { mutableFloatStateOf(0f) }
    LaunchedEffect(page, visualEffectsEnabled) {
        if (visualEffectsEnabled) {
            pageEntrance = 0f
            delay(25)
            pageEntrance = 1f
        } else pageEntrance = 1f
    }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val username = PartyXApi.username(context)
    val profilePresetGroups = listOf(
        "فانتزی" to listOf(Triple("جادوگر", "avatar_01", 0xFFE0A52EL), Triple("اژدهای آتشین", "avatar_02", 0xFFFF7043L), Triple("شوالیه", "avatar_03", 0xFF78909CL), Triple("ققنوس", "avatar_04", 0xFFFF5252L), Triple("پری جنگل", "avatar_05", 0xFF66BB6AL)),
        "رقابتی و حرفه‌ای" to listOf(Triple("قهرمان", "avatar_06", 0xFFFFC107L), Triple("نینجا", "avatar_07", 0xFF546E7AL), Triple("فرمانده", "avatar_08", 0xFF42A5F5L), Triple("شکارچی", "avatar_09", 0xFFEF5350L), Triple("سلطان بازی", "avatar_10", 0xFFFFB300L)),
        "فضایی و آینده‌نگر" to listOf(Triple("فضانورد", "avatar_11", 0xFF4DD0E1L), Triple("ربات نئون", "avatar_12", 0xFFFFB82EL), Triple("بیگانه", "avatar_13", 0xFF76FF03L), Triple("سایبر", "avatar_14", 0xFFD49B25L), Triple("کهکشانی", "avatar_15", 0xFFAB47BCL)),
        "مینیمال" to listOf(Triple("روباه", "avatar_16", 0xFFFF8A65L), Triple("پاندا", "avatar_17", 0xFF90A4AEL), Triple("گربه", "avatar_18", 0xFFFFCA28L), Triple("خرگوش", "avatar_19", 0xFFEC9BC8L), Triple("کوالا", "avatar_20", 0xFF80CBC4L))
    )
    val profilePrefs = remember(context) { context.getSharedPreferences("partyx_profile", Context.MODE_PRIVATE) }
    var selectedAvatar by remember(context) { mutableStateOf(profilePrefs.getString("avatar", "🦊") ?: "🦊") }
    var selectedAvatarUri by remember(context) { mutableStateOf(profilePrefs.getString("avatar_uri", "") ?: "") }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            selectedAvatarUri = uri.toString()
            profilePrefs.edit().putString("avatar_uri", selectedAvatarUri).apply()
        }
    }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var serverUrl by remember { mutableStateOf(PartyXApi.server(context)) }
    var endpointInput by remember { mutableStateOf("") }
    var endpointRefresh by remember { mutableIntStateOf(0) }
    var endpointStatuses by remember { mutableStateOf<Map<String, Boolean?>>(emptyMap()) }
    var blockedEndpointState by remember { mutableStateOf(PartyXApi.blockedEndpoints(context)) }
    var code by remember { mutableStateOf("") }
    var game by remember(selectedGame) { mutableStateOf(selectedGame.ifBlank { "مافیا" }) }
    var response by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf(listOf<JSONObject>()) }
    var shop by remember { mutableStateOf(listOf<JSONObject>()) }
    var dailyOffers by remember { mutableStateOf(listOf<JSONObject>()) }
    var dailyMissions by remember { mutableStateOf(listOf<JSONObject>()) }
    var battlePassData by remember { mutableStateOf<JSONObject?>(null) }
    var levelChests by remember { mutableStateOf(listOf<JSONObject>()) }
    var creatureEventData by remember { mutableStateOf<JSONObject?>(null) }
    var profile by remember { mutableStateOf<JSONObject?>(null) }
    var previewShopItem by remember { mutableStateOf<JSONObject?>(null) }
    var showWalletHistory by remember { mutableStateOf(false) }
    var chestRewardMessage by remember { mutableStateOf("") }
    var settingsCategory by remember(page) { mutableStateOf("همه") }
    var showEndpointManager by remember(page) { mutableStateOf(false) }
    var recoveryCode by remember { mutableStateOf("") }
    var showRecoveryCode by remember { mutableStateOf(false) }
    var twoFactorEnabled by remember { mutableStateOf(false) }
    var passwordEnabled by remember { mutableStateOf(false) }
    var activeSessionCount by remember { mutableIntStateOf(0) }
    var confirmRecoveryChange by remember { mutableStateOf(false) }
    var serverConnected by remember { mutableStateOf(false) }
    var performanceLevel by remember(context) { mutableIntStateOf(PartyXApi.performanceLevel(context)) }
    var clans by remember { mutableStateOf(listOf<JSONObject>()) }
    var clanSearch by remember { mutableStateOf("") }
    var selectedClan by remember { mutableStateOf<JSONObject?>(null) }
    var clanMessages by remember { mutableStateOf(listOf<JSONObject>()) }
    var privateRoomData by remember { mutableStateOf<JSONObject?>(null) }
    var privateRoomActive by remember { mutableStateOf(false) }
    var privateRoomReady by remember { mutableStateOf(false) }
    var clanName by remember { mutableStateOf("") }
    var clanInviteCode by remember { mutableStateOf("") }
    var messageDraft by remember { mutableStateOf("") }
    var chatThreads by remember { mutableStateOf(listOf<JSONObject>()) }
    var selectedChatUser by remember { mutableStateOf("") }
    var chatTarget by remember { mutableStateOf("") }
    var showCreateGroup by remember { mutableStateOf(false) }
    var directMessages by remember { mutableStateOf(listOf<JSONObject>()) }
    var editDisplayName by remember { mutableStateOf("") }
    var editUsername by remember { mutableStateOf("") }
    var groupName by remember { mutableStateOf("") }
    var groupCode by remember { mutableStateOf("") }
    var groupPublic by remember { mutableStateOf(true) }
    var groups by remember { mutableStateOf(listOf<JSONObject>()) }
    var selectedGroupCode by remember { mutableStateOf("") }
    var groupMessages by remember { mutableStateOf(listOf<JSONObject>()) }
    var pendingGroupRequests by remember { mutableStateOf(listOf<String>()) }
    var groupMessageDraft by remember { mutableStateOf("") }
    var reportReason by remember { mutableStateOf("") }
    var reportTarget by remember { mutableStateOf("") }

    fun runRequest(path: String, body: JSONObject? = null, onSuccess: (JSONObject) -> Unit = { response = it.toString() }) {
        scope.launch {
            busy = true
            response = ""
            try {
                val result = PartyXApi.request(context, path, body)
                if (result.optString("error") == "unauthorized") {
                    PartyXApi.clearSession(context)
                    response = "نشست ورودت دیگر معتبر نیست؛ دوباره با کد بازیابی وارد شو."
                    onLogout()
                    return@launch
                }
                if (result.has("error")) response = when(result.optString("error")) {
                    "invalid_code", "inactive_code" -> "کد نا معتبر است."
                    "already_used" -> "این کد قبلاً برای این حساب استفاده شده است."
                    "room_not_found" -> "اتاقی با این کد پیدا نشد."
                    "host_only" -> "فقط میزبان اتاق می‌تواند بازی را شروع کند."
                    "not_enough_players" -> "تعداد بازیکنان برای شروع بازی کافی نیست."
                    "players_not_ready" -> "همه بازیکنان باید آماده شوند."
                    "clan_name_invalid" -> "نام کلن باید حداقل ۳ حرف داشته باشد."
                    "clan_name_taken" -> "این نام کلن قبلاً انتخاب شده است."
                    "clan_not_found" -> "کلنی با این کد پیدا نشد."
                    "clan_full" -> "ظرفیت کلن تکمیل شده است."
                    "not_clan_member" -> "عضو این کلن نیستی."
                    "user_not_found" -> "این نام کاربری پیدا نشد."
                    "username_taken" -> "این نام کاربری قبلاً انتخاب شده است."
                    "username_invalid" -> "نام کاربری باید ۳ تا ۲۰ نویسه و فقط شامل حروف انگلیسی، عدد یا _ باشد."
                    "display_name_invalid" -> "نام نمایشی باید حداقل ۲ نویسه داشته باشد."
                    "group_not_found" -> "گروهی با این کد پیدا نشد."
                    "group_name_invalid" -> "نام گروه باید حداقل ۳ نویسه داشته باشد."
                    "not_group_member" -> "برای دیدن پیام‌ها باید عضو گروه باشی."
                    "not_group_owner" -> "فقط سازنده گروه می‌تواند درخواست‌ها را مدیریت کند."
                    "message_empty" -> "متن پیام خالی است."
                    "cannot_message_self" -> "نمی‌توانی به خودت پیام بدهی."
                    "not_enough_coins" -> "سکه کافی برای خرید این آیتم نداری."
                    "not_enough_gems" -> "جم کافی برای خرید این آیتم نداری."
                    "currency_low" -> "ارز اختصاصی رویداد برای ارتقای این موجود کافی نیست."
                    "max_level" -> "این موجود به بالاترین سطح رسیده است."
                    "event_disabled" -> "رویداد فعلاً توسط مدیر سرور غیرفعال شده است."
                    "invalid_gem_amount" -> "مقدار تبدیل جم باید بین ۱ تا ۱۰۰۰ باشد."
                    "coin_balance_limit" -> "موجودی سکه به سقف مجاز رسیده است."
                    "already_owned" -> "این آیتم را قبلاً خریده‌ای."
                    "shop_item_not_found" -> "این آیتم در فروشگاه موجود نیست."
                    "item_not_owned" -> "این آیتم در حساب تو نیست."
                    "item_not_equippable" -> "این آیتم قابل استفاده در پروفایل نیست."
                    "password_setup_required" -> "ابتدا یک رمز حداقل ۸ کاراکتری تنظیم کن."
                    "password_required" -> "برای این تغییر، رمز فعلی حساب را وارد کن."
                    "wrong_password" -> "رمز فعلی درست نیست؛ دوباره بررسی کن."
                    "maintenance_mode" -> "سرور موقتاً در حالت تعمیر است."
                    else -> "خطا: ${result.optString("error")}"
                } else {
                    serverConnected = true
                    onSuccess(result)
                }
            } catch (e: Exception) {
                serverConnected = false
                response = "اتصال برقرار نشد. آدرس سرور و روشن بودن برنامه سرور را بررسی کن."
            } finally { busy = false }
        }
    }

    LaunchedEffect(page, code, privateRoomActive) {
        if (page == "اتاق خصوصی" && privateRoomActive && code.length == 6) {
            while (true) {
                try {
                    val latest = PartyXApi.request(context, "/api/rooms/info", JSONObject().put("code", code))
                    if (!latest.has("error")) {
                        privateRoomData = latest
                        val ready = latest.optJSONArray("ready") ?: org.json.JSONArray()
                        privateRoomReady = (0 until ready.length()).any { ready.optString(it) == username }
                        if (latest.optBoolean("started", false) && latest.optString("matchId").isNotBlank()) {
                            privateRoomActive = false
                            onGameMatched(latest.optString("game"), latest.optString("matchId"))
                        }
                    }
                } catch (_: Exception) { }
                delay(1800)
            }
        }
    }

    LaunchedEffect(page) {
        if (page == "رویدادها") runRequest("/api/events/status") { creatureEventData = it }
        if (page == "رتبه‌بندی") runRequest("/api/leaderboard") { result ->
            val array = result.optJSONArray("players")
            rows = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
        }
        if (page == "فروشگاه") {
            runRequest("/api/shop") { result ->
                val array = result.optJSONArray("items")
                shop = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
            }
            runRequest("/api/shop/daily") { result -> val a=result.optJSONArray("offers"); dailyOffers=if(a==null) emptyList() else (0 until a.length()).map{a.getJSONObject(it)} }
            runRequest("/api/missions") { result -> val a=result.optJSONArray("missions"); dailyMissions=if(a==null) emptyList() else (0 until a.length()).map{a.getJSONObject(it)} }
            runRequest("/api/battlepass") { battlePassData = it }
            runRequest("/api/chests") { result -> val a=result.optJSONArray("chests"); levelChests=if(a==null) emptyList() else (0 until a.length()).map{a.getJSONObject(it)} }
            runRequest("/api/profile") { profile = it; onProfileUpdated(it) }
        }
        if (page == "پروفایل") runRequest("/api/profile") { profile = it; onProfileUpdated(it); editDisplayName = it.optString("displayName"); editUsername = it.optString("username") }
        if (page == "کلن") runRequest("/api/clans/list") { result ->
            val array = result.optJSONArray("clans")
            clans = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
        }
        if (page == "چت") {
            runRequest("/api/chat/threads") { result ->
                val array = result.optJSONArray("threads")
                chatThreads = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
            }
            runRequest("/api/groups/list") { result ->
                val array = result.optJSONArray("groups")
                groups = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
            }
        }
        if (page == "تنظیمات") runRequest("/api/auth/security") { security ->
            recoveryCode = security.optString("recoveryCode")
            twoFactorEnabled = security.optBoolean("twoFactorEnabled")
            passwordEnabled = security.optBoolean("passwordEnabled")
            activeSessionCount = security.optJSONArray("sessions")?.length() ?: 0
        }
    }

    if(confirmRecoveryChange) AlertDialog(
        onDismissRequest={confirmRecoveryChange=false},
        title={Text("تغییر کد بازیابی؟")},
        text={Text("کد قبلی فوراً باطل می‌شود و کد جدید جایگزین آن خواهد شد.")},
        confirmButton={ TextButton(onClick={
            confirmRecoveryChange=false
            runRequest("/api/auth/recovery/change",JSONObject()) { result ->
                recoveryCode=result.optString("recoveryCode")
                showRecoveryCode=true
                response="کد بازیابی جدید ساخته شد؛ آن را کپی و نگهداری کن."
            }
        }) { Text("تغییر کد") } },
        dismissButton={ TextButton(onClick={confirmRecoveryChange=false}) { Text("انصراف") } }
    )
    val OnlineGold = Color(0xFFFFC857)
    val pageBackground = if (lightTheme) Color(0xFFFFF8E9) else Color(0xFF10100E)
    val panelColor = if (lightTheme) Color(0xFFFFFFFF) else Color(0xFF211F1A)
    val textColor = if (lightTheme) Color(0xFF241B0D) else Color(0xFFFFF9ED)
    val mutedColor = if (lightTheme) Color(0xFF6D604A) else Color(0xFFC9BEA5)
    val shellStroke = if (lightTheme) Color(0xFFE8DCC4) else Color(0xFF403A30)
    val accentSurface = if (lightTheme) Color(0xFFFFE8A6) else Color(0xFF493719)
    val pageSubtitle = when (page) {
        "رتبه‌بندی" -> "جایگاه بازیکن‌ها و مسیر رسیدن به صدر جدول"
        "فروشگاه" -> "ویترین آیتم‌ها و صندوق‌های قابل دریافت"
        "ماموریت‌ها" -> "پیشرفت روزانه و جایزه‌های قابل دریافت"
        "پروفایل" -> "هویت بازیکنی، دستاوردها و ظاهر دلخواهت"
        "تنظیمات" -> "تجربه بازی و امنیت حسابت را مدیریت کن"
        "کلن" -> "با بازیکن‌های دیگر گروه بساز و همکاری کن"
        "چت" -> "گفت‌وگوها و ارتباط‌های داخل PARTY X"
        "اتاق خصوصی" -> "یک فضای اختصاصی برای بازی با دوستانت بساز"
        "بازی عمومی" -> "برای شروع یک رقابت آنلاین آماده شو"
        "رویدادها" -> "چالش‌های ویژه و پیشرفت‌های رویدادی"
        "اعلان‌ها" -> "خبرهای تازه و اتفاق‌های حساب تو"
        else -> "همه‌چیز برای یک دور بازی تازه آماده است"
    }
    val pageIcon = when (page) {
        "رتبه‌بندی" -> Icons.Default.EmojiEvents
        "فروشگاه" -> Icons.Default.Storefront
        "ماموریت‌ها" -> Icons.Default.Flag
        "پروفایل" -> Icons.Default.Person
        "تنظیمات" -> Icons.Default.Tune
        "کلن" -> Icons.Default.Groups
        "چت" -> Icons.Default.Forum
        "اتاق خصوصی" -> Icons.Default.MeetingRoom
        "بازی عمومی" -> Icons.Default.SportsEsports
        "رویدادها" -> Icons.Default.Bolt
        "اعلان‌ها" -> Icons.Default.Notifications
        else -> Icons.Default.Apps
    }
    Column(
        Modifier.fillMaxWidth()
            .animateContentSize()
            .then(if (page == "فروشگاه" || page == "پروفایل" || page == "تنظیمات" || page == "رتبه‌بندی" || page == "اعلان‌ها" || page == "رویدادها") Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .graphicsLayer { alpha = pageEntrance; translationY = (1f - pageEntrance) * 8f }
            .background(Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFFCF6), Color(0xFFFFF8E9)) else listOf(Color(0xFF191711), Color(0xFF11100D))), RoundedCornerShape(28.dp))
            .border(1.dp, shellStroke, RoundedCornerShape(28.dp))
            .padding(horizontal = 15.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(23.dp),
            color = if (lightTheme) Color.White else Color(0xFF211E17),
            border = BorderStroke(1.dp, shellStroke),
            shadowElevation = 3.dp
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(if (lightTheme) listOf(Color(0xFFFFF7E5), Color.White, Color(0xFFFFFDF8)) else listOf(Color(0xFF302719), Color(0xFF211E17), Color(0xFF292319))))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = accentSurface, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, OnlineGold.copy(alpha = .48f)), shadowElevation = 2.dp) {
                    Icon(pageIcon, null, tint = if (lightTheme) Color(0xFF80520E) else OnlineGold, modifier = Modifier.padding(13.dp).size(25.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                    Text("PARTY X  /  " + page.uppercase(), color = if (lightTheme) Color(0xFFB17A13) else OnlineGold, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(page, color = textColor, fontSize = 21.sp, fontWeight = FontWeight.Black)
                    Text(pageSubtitle, color = mutedColor, fontSize = 10.sp, lineHeight = 15.sp)
                }
                Surface(
                    color = if (busy) Color(0xFFFFF0D0) else if (lightTheme) Color(0xFFEAF7EF) else Color(0xFF203528),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.dp, if (busy) OnlineGold.copy(alpha = .35f) else Color(0xFF73B98A).copy(alpha = .5f))
                ) {
                    Row(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (busy) CircularProgressIndicator(modifier = Modifier.size(12.dp), color = OnlineGold, strokeWidth = 1.7.dp)
                        else Box(Modifier.size(7.dp).background(Color(0xFF35A86B), CircleShape))
                        Text(if (busy) "در حال انجام" else "متصل", color = if (busy) Color(0xFF80520E) else Color(0xFF278451), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(shellStroke))
            Box(Modifier.padding(horizontal = 9.dp).size(6.dp).background(OnlineGold, CircleShape))
            Box(Modifier.weight(1f).height(1.dp).background(shellStroke))
        }
        // Render the selected online page once; the legacy duplicate header block was removed.
        when (page) {
            "رتبه‌بندی" -> {
                Surface(
                    color=panelColor,
                    shape=RoundedCornerShape(16.dp),
                    border=BorderStroke(1.dp,Color(0xFFFFC857).copy(alpha=.42f)),
                    shadowElevation = 6.dp,
                    modifier=Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.background(Brush.linearGradient(listOf(Color(0xFF342A18),Color(0xFF211A0F),Color(0xFF342A18))))
                            .padding(horizontal=15.dp,vertical=17.dp),
                        verticalAlignment=Alignment.CenterVertically
                    ) {
                        Surface(color=Color(0xFFFFC857).copy(alpha=.16f),shape=RoundedCornerShape(16.dp), shadowElevation = 5.dp) {
                            Icon(Icons.Default.EmojiEvents,null,tint=Color(0xFFFFC857),modifier=Modifier.padding(13.dp).size(31.dp))
                        }
                        Column(Modifier.weight(1f).padding(start=12.dp)) {
                            Text("تالار قهرمانان",color=Color(0xFFFFF2D4),fontSize=19.sp,fontWeight=FontWeight.Black)
                            Text("رقابت بازیکنان بر پایه جام و برد",color=Color(0xFFC6AD78),fontSize=10.sp,modifier=Modifier.padding(top=3.dp))
                        }
                        Column(horizontalAlignment=Alignment.End) {
                            Text(rows.size.toString(),color=Color(0xFFFFC857),fontWeight=FontWeight.Black,fontSize=19.sp)
                            Text("بازیکن",color=Color(0xFFC6AD78),fontSize=9.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (rows.isEmpty()) Text("هنوز بازیکنی در جدول ثبت نشده یا سرور در دسترس نیست.", color=textColor)
                LazyColumn(Modifier.fillMaxWidth().heightIn(max=500.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    items(rows) { item ->
                        val rank=item.optInt("rank")
                        val rankColor=when(rank) { 1 -> Color(0xFFFFC857); 2 -> Color(0xFFCFD8DC); 3 -> Color(0xFFCE8B55); else -> OnlineGold.copy(alpha=.75f) }
                        Surface(
                            color=if(rank==1) Color(0xFF493719) else panelColor,
                            shape=RoundedCornerShape(16.dp),
                            border=BorderStroke(if(rank<=3) 1.5.dp else 1.dp,rankColor.copy(alpha=if(rank<=3) .82f else .24f)),
                            shadowElevation = 6.dp,
                            modifier=Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(horizontal=12.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically) {
                                Surface(color=rankColor.copy(alpha=.16f),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,rankColor.copy(alpha=.45f)), shadowElevation = 5.dp) {
                                    Column(Modifier.width(42.dp).padding(vertical=7.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                        if(rank==1) Icon(Icons.Default.WorkspacePremium,null,tint=rankColor,modifier=Modifier.size(19.dp))
                                        else Text(if(rank==2) "Ⅱ" else if(rank==3) "Ⅲ" else "#",color=rankColor,fontWeight=FontWeight.Black,fontSize=15.sp)
                                        Text(rank.toString(),color=rankColor,fontWeight=FontWeight.Black,fontSize=11.sp)
                                    }
                                }
                                Column(Modifier.weight(1f).padding(horizontal=11.dp)) {
                                    Text(item.optString("displayName",item.optString("username")),color=textColor,fontWeight=FontWeight.Black,fontSize=13.sp)
                                    Text("@${item.optString("username")}",color=mutedColor,fontSize=10.sp)
                                    Text("لول ${item.optInt("level")}  •  ${item.optInt("wins")} برد",color=mutedColor,fontSize=9.sp)
                                }
                                Column(horizontalAlignment=Alignment.End) {
                                    Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.EmojiEvents,null,tint=rankColor,modifier=Modifier.size(17.dp)); Text(" ${item.optInt("trophies")}",color=rankColor,fontWeight=FontWeight.Black,fontSize=16.sp) }
                                    Text("جام",color=mutedColor,fontSize=9.sp)
                                }
                            }
                        }
                    }
                }
            }
            "فروشگاه" -> {
                val coinsNow = profile?.optInt("coins") ?: 0
                val gemsNow = profile?.optInt("gems") ?: 0
                var shopCategory by remember { mutableStateOf("همه") }
                var gemExchangeAmount by remember { mutableStateOf("1") }
                val categories = listOf("همه","پیشنهاد ویژه","بازی‌ها","بوم نقاشی","پروفایل","قاب","نشان","ایموجی","چت")
                Surface(
                    Modifier.fillMaxWidth(),
                    color = Color.Transparent,
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 14.dp,
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .62f))
                ) {
                    Column(
                        Modifier
                            .background(
                                if (lightTheme) Brush.linearGradient(listOf(Color(0xFFFFE6A0), Color(0xFFFFF8E8), Color(0xFFFFD16A)))
                                else Brush.linearGradient(listOf(Color(0xFF493719), Color(0xFF302516), Color(0xFF1E190F))),
                                RoundedCornerShape(26.dp)
                            )
                            .padding(17.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(54.dp).background(
                                    Brush.linearGradient(listOf(Color(0xFFFFD978), Color(0xFFFFA928))),
                                    RoundedCornerShape(17.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Storefront, null, tint = Color(0xFF49300B), modifier = Modifier.size(29.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                Text("بازار PARTY X", color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                Text("ویترین آیتم‌ها و صندوق‌ها؛ مأموریت‌ها در صفحه‌ای جدا", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                            }
                            Surface(
                                color = if (lightTheme) Color.White.copy(alpha = .82f) else Color.Black.copy(alpha = .22f),
                                shape = RoundedCornerShape(11.dp),
                                border = BorderStroke(1.dp, OnlineGold.copy(alpha = .35f))
                            ) {
                                Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(shop.size.toString(), color = if (lightTheme) Color(0xFF80520E) else OnlineGold, fontSize = 15.sp, fontWeight = FontWeight.Black)
                                    Text("آیتم", color = mutedColor, fontSize = 8.sp)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 15.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Surface(
                                Modifier.weight(1f),
                                color = if (lightTheme) Color.White.copy(alpha = .88f) else Color(0xFF17130D).copy(alpha = .48f),
                                shape = RoundedCornerShape(17.dp),
                                border = BorderStroke(1.dp, OnlineGold.copy(alpha = .25f))
                            ) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("🪙", fontSize = 23.sp)
                                    Column(Modifier.padding(start = 8.dp)) {
                                        Text("موجودی سکه", color = mutedColor, fontSize = 9.sp)
                                        Text(coinsNow.toString(), color = textColor, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    }
                                }
                            }
                            Surface(
                                Modifier.weight(1f),
                                color = if (lightTheme) Color.White.copy(alpha = .88f) else Color(0xFF17130D).copy(alpha = .48f),
                                shape = RoundedCornerShape(17.dp),
                                border = BorderStroke(1.dp, Color(0xFFB69AFF).copy(alpha = .38f))
                            ) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("💎", fontSize = 23.sp)
                                    Column(Modifier.padding(start = 8.dp)) {
                                        Text("موجودی جم", color = mutedColor, fontSize = 9.sp)
                                        Text(gemsNow.toString(), color = textColor, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("آیتم‌های معمولی با سکه؛ صندوق‌ها با جم", color = mutedColor, fontSize = 9.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { showWalletHistory = true }, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                                Icon(Icons.Default.ReceiptLong, null, tint = if (lightTheme) Color(0xFF80520E) else OnlineGold, modifier = Modifier.size(16.dp))
                                Text("تاریخچه", color = if (lightTheme) Color(0xFF80520E) else OnlineGold, fontSize = 10.sp)
                            }
                        }
                    }
                }

                Surface(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    color = if (lightTheme) Color.White else panelColor,
                    shape = RoundedCornerShape(23.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .48f)),
                    shadowElevation = 9.dp
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = OnlineGold.copy(alpha = .16f), shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.ShoppingCart, null, tint = OnlineGold, modifier = Modifier.padding(9.dp).size(22.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                Text("خرید درون‌برنامه‌ای", color = textColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                Text("بسته‌های سکه و جم با قیمت مشخص", color = mutedColor, fontSize = 10.sp)
                            }
                            Surface(color = OnlineGold.copy(alpha = .14f), shape = RoundedCornerShape(9.dp)) {
                                Text("فروشگاه", color = OnlineGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("بسته‌های سکه", color = OnlineGold, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Surface(color = OnlineGold.copy(alpha = .14f), shape = RoundedCornerShape(8.dp)) {
                                Text("نمایشی", color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                        }
                        val coinPacks = listOf(
                            "۲۵۰ سکه" to "۱۰٬۰۰۰ تومان",
                            "۶۰۰ سکه" to "۲۰٬۰۰۰ تومان",
                            "۱٬۵۰۰ سکه" to "۴۵٬۰۰۰ تومان",
                            "۴٬۰۰۰ سکه" to "۹۹٬۰۰۰ تومان",
                            "۱۰٬۰۰۰ سکه" to "۲۱۹٬۰۰۰ تومان"
                        )
                        coinPacks.chunked(2).forEach { packRow ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                packRow.forEach { pack ->
                                    Surface(
                                        Modifier.weight(1f).padding(vertical = 3.dp),
                                        color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF302719),
                                        shape = RoundedCornerShape(15.dp),
                                        border = BorderStroke(1.dp, OnlineGold.copy(alpha = .22f))
                                    ) {
                                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("🪙", fontSize = 19.sp)
                                                Spacer(Modifier.weight(1f))
                                                Icon(Icons.Default.Lock, null, tint = mutedColor.copy(alpha = .8f), modifier = Modifier.size(13.dp))
                                            }
                                            Text(pack.first, color = textColor, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                            Text(pack.second, color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                    }
                                }
                                if (packRow.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("بسته‌های جم ویژه", color = Color(0xFFB69AFF), fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Surface(color = Color(0xFFB69AFF).copy(alpha = .14f), shape = RoundedCornerShape(8.dp)) {
                                Text("نمایشی", color = Color(0xFFB69AFF), fontWeight = FontWeight.Bold, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                        }
                        val gemPacks = listOf(
                            "۳ جم" to "۱۹٬۰۰۰ تومان",
                            "۱۰ جم" to "۴۹٬۰۰۰ تومان",
                            "۲۵ جم" to "۱۰۹٬۰۰۰ تومان",
                            "۶۰ جم" to "۲۲۹٬۰۰۰ تومان"
                        )
                        gemPacks.chunked(2).forEach { packRow ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                packRow.forEach { pack ->
                                    Surface(
                                        Modifier.weight(1f).padding(vertical = 3.dp),
                                        color = if (lightTheme) Color(0xFFF5F0FF) else Color(0xFF2C243A),
                                        shape = RoundedCornerShape(15.dp),
                                        border = BorderStroke(1.dp, Color(0xFFB69AFF).copy(alpha = .25f))
                                    ) {
                                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("💎", fontSize = 19.sp)
                                                Spacer(Modifier.weight(1f))
                                                Icon(Icons.Default.Lock, null, tint = mutedColor.copy(alpha = .8f), modifier = Modifier.size(13.dp))
                                            }
                                            Text(pack.first, color = textColor, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                            Text(pack.second, color = Color(0xFF9A79D5), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                    }
                                }
                                if (packRow.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        Text("خرید آنلاین هنوز به درگاه پرداخت متصل نشده؛ قیمت‌ها فعلاً برای نمایش و نهایی‌سازی اقتصاد بازی هستند.", color = mutedColor, fontSize = 9.sp, modifier = Modifier.padding(top = 9.dp))
                        Divider(color = mutedColor.copy(alpha = .18f), modifier = Modifier.padding(vertical = 10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SwapHoriz, null, tint = OnlineGold, modifier = Modifier.size(21.dp))
                            Text("تبدیل جم به سکه", color = textColor, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.padding(start = 7.dp))
                        }
                        Text("هر ۱ جم = ۲۰۰ سکه؛ جم ارز ویژه و کمیاب بازی است.", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = gemExchangeAmount,
                                onValueChange = { gemExchangeAmount = it.filter(Char::isDigit).take(4) },
                                label = { Text("تعداد جم") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 9.dp)) {
                                Text("دریافتی", color = mutedColor, fontSize = 9.sp)
                                Text("${(gemExchangeAmount.toIntOrNull() ?: 0).coerceIn(0, 1000) * 200} سکه", color = OnlineGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                        Button(
                            onClick = {
                                val amount = gemExchangeAmount.toIntOrNull()
                                if (amount == null || amount !in 1..1000) {
                                    response = "تعداد جم باید بین ۱ تا ۱۰۰۰ باشد."
                                } else {
                                    runRequest("/api/economy/exchange", JSONObject().put("gems", amount)) { result ->
                                        profile = result.optJSONObject("profile") ?: profile
                                        response = "${result.optInt("gemsSpent")} جم تبدیل شد و ${result.optInt("coinsAwarded")} سکه دریافت کردی."
                                    }
                                }
                            },
                            enabled = !busy && (gemExchangeAmount.toIntOrNull() ?: 0) in 1..1000 && gemsNow >= (gemExchangeAmount.toIntOrNull() ?: 0),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OnlineGold, contentColor = Color(0xFF2B1D08)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("تبدیل جم به سکه", fontWeight = FontWeight.Black) }
                        if (gemsNow < (gemExchangeAmount.toIntOrNull() ?: 0)) {
                            Text("موجودی جم برای این تبدیل کافی نیست.", color = Color(0xFFD66A55), fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }

                Row(Modifier.fillMaxWidth().padding(top=17.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("پیشنهادهای روزانه",color=textColor,fontWeight=FontWeight.Black,fontSize=18.sp)
                        Text("هدیه‌هایی که مدیریت سرور برای بازیکنان فعال کرده",color=mutedColor,fontSize=10.sp)
                    }
                    Surface(color=Color(0xFF54C98A).copy(alpha=.15f),shape=RoundedCornerShape(9.dp)) { Text("رایگان",color=Color(0xFF54C98A),fontWeight=FontWeight.Black,fontSize=10.sp,modifier=Modifier.padding(horizontal=9.dp,vertical=6.dp)) }
                }
                if(dailyOffers.isEmpty()) {
                    Surface(Modifier.fillMaxWidth(),color=if(lightTheme) Color(0xFFFFFCF5) else panelColor,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,mutedColor.copy(alpha=.2f))) {
                        Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("🎁",fontSize=27.sp)
                            Column(Modifier.padding(start=10.dp)) {
                                Text("فعلاً هدیه رایگانی در ویترین نیست",color=textColor,fontWeight=FontWeight.Bold,fontSize=12.sp)
                                Text("هر زمان مدیر سرور آیتمی اضافه کند، اینجا نمایش داده می‌شود.",color=mutedColor,fontSize=10.sp)
                            }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        dailyOffers.forEach { offer ->
                            val claimed=offer.optBoolean("dailyClaimed")
                            Surface(Modifier.width(248.dp),color=if(lightTheme) Color(0xFFEAF8EF) else Color(0xFF203C32),shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,Color(0xFF54C98A).copy(alpha=.55f))) {
                                Column(Modifier.padding(12.dp)) {
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Box(Modifier.size(58.dp).background(Color(0xFF54C98A).copy(alpha=.16f),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center) { Text(offer.optString("preview","🎁"),fontSize=31.sp) }
                                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                                            Text(offer.optString("name"),color=textColor,fontWeight=FontWeight.Black,fontSize=12.sp,maxLines=2)
                                            Text(if(offer.optBoolean("dailyUnlimited")) "موجودی نامحدود" else "باقی‌مانده: "+offer.optInt("dailyStock"),color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=3.dp))
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth().padding(top=10.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Text(if(claimed) "سهم امروز دریافت شده" else "هدیه رایگان",color=Color(0xFF54C98A),fontWeight=FontWeight.Bold,fontSize=10.sp,modifier=Modifier.weight(1f))
                                        Button(onClick={runRequest("/api/shop/daily/claim",JSONObject().put("itemId",offer.optString("id"))){result->
                                            profile=result.optJSONObject("profile")?:profile
                                            dailyOffers=dailyOffers.map{current->if(current.optString("id")==offer.optString("id"))JSONObject(current.toString()).put("dailyClaimed",true).put("dailyStock",result.optInt("remaining",current.optInt("dailyStock"))) else current}
                                            response="آیتم رایگان به کلکسیونت اضافه شد."
                                        }},enabled=!claimed&&!busy&&(offer.optBoolean("dailyUnlimited")||offer.optInt("dailyStock")>0),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF54C98A),contentColor=Color(0xFF10271B)),contentPadding=PaddingValues(horizontal=13.dp,vertical=6.dp),shape=RoundedCornerShape(10.dp)) { Text(if(claimed) "دریافت شد" else "دریافت",fontSize=10.sp,fontWeight=FontWeight.Black) }
                                    }
                                }
                            }
                        }
                    }
                }
                battlePassData?.let { pass ->
                    val passTiers = pass.optJSONArray("tiers") ?: org.json.JSONArray()
                    val completedMissions = pass.optInt("completedMissions").coerceAtLeast(0)
                    val totalMissions = pass.optInt("totalTiers",30) * pass.optInt("missionsPerTier",3)
                    val passProgress = (completedMissions.toFloat()/totalMissions.coerceAtLeast(1)).coerceIn(0f,1f)
                    Surface(Modifier.fillMaxWidth().padding(top=14.dp),color=if(lightTheme) Color(0xFFFFF8E9) else Color(0xFF292318),shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.55f))) {
                        Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Surface(color=OnlineGold.copy(alpha=.18f),shape=RoundedCornerShape(13.dp)) { Text("🏆",fontSize=25.sp,modifier=Modifier.padding(9.dp)) }
                                Column(Modifier.weight(1f).padding(start=10.dp)) {
                                    Text("بتل‌پس PARTY X",color=textColor,fontWeight=FontWeight.Black,fontSize=17.sp)
                                    Text("فصل ۳۰ روزه • ${pass.optInt("daysRemaining")} روز باقی‌مانده",color=mutedColor,fontSize=10.sp)
                                }
                                Surface(color=OnlineGold.copy(alpha=.18f),shape=RoundedCornerShape(10.dp)) { Text("${pass.optInt("tiersCompleted")}/30",color=OnlineGold,fontWeight=FontWeight.Black,fontSize=12.sp,modifier=Modifier.padding(horizontal=9.dp,vertical=7.dp)) }
                            }
                            LinearProgressIndicator(progress={passProgress},modifier=Modifier.fillMaxWidth().height(8.dp),color=OnlineGold,trackColor=mutedColor.copy(alpha=.2f))
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text("$completedMissions / $totalMissions مأموریت تکمیل‌شده",color=mutedColor,fontSize=10.sp,modifier=Modifier.weight(1f))
                                Text("هر ۳ مأموریت = یک جایزه",color=OnlineGold,fontSize=9.sp,fontWeight=FontWeight.Bold)
                            }
                            Text("مسیر جوایز",color=textColor,fontWeight=FontWeight.Black,fontSize=13.sp)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                for (index in 0 until passTiers.length()) {
                                    val tierData = passTiers.optJSONObject(index) ?: continue
                                    val tier = tierData.optInt("tier")
                                    val reward = tierData.optJSONObject("reward") ?: JSONObject()
                                    val unlocked = tierData.optBoolean("unlocked")
                                    val claimed = tierData.optBoolean("claimed")
                                    val finalTier = tier == 30
                                    Surface(Modifier.width(126.dp),color=if(finalTier) (if(lightTheme) Color(0xFFFFE6B5) else Color(0xFF46351C)) else if(unlocked) (if(lightTheme) Color(0xFFFFF0CC) else Color(0xFF3A3020)) else panelColor,shape=RoundedCornerShape(14.dp),border=BorderStroke(if(finalTier) 2.dp else 1.dp,if(finalTier) OnlineGold else mutedColor.copy(alpha=.25f))) {
                                        Column(Modifier.padding(9.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                            Text(if(finalTier) "🛡️" else reward.optString("preview","🎁"),fontSize=26.sp)
                                            Text(if(finalTier) "مرحله نهایی" else "مرحله $tier",color=textColor,fontWeight=FontWeight.Black,fontSize=11.sp)
                                            Text(reward.optString("label","جایزه"),color=mutedColor,fontSize=9.sp,maxLines=2,minLines=2)
                                            Text("${tier*3} مأموریت",color=mutedColor,fontSize=8.sp)
                                            Button(onClick={runRequest("/api/battlepass/claim",JSONObject().put("tier",tier)){result->
                                                profile=result.optJSONObject("profile")?:profile
                                                battlePassData=result.optJSONObject("battlePass")?:battlePassData
                                                response="جایزه مرحله $tier دریافت شد: "+(result.optJSONObject("reward")?.optString("label")?:"جایزه")
                                            }},enabled=unlocked&&!claimed&&!busy,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(horizontal=4.dp,vertical=5.dp),colors=ButtonDefaults.buttonColors(containerColor=if(claimed) Color(0xFF54C98A) else OnlineGold,contentColor=Color(0xFF2D2416),disabledContainerColor=mutedColor.copy(alpha=.15f),disabledContentColor=mutedColor),shape=RoundedCornerShape(9.dp)) {
                                                Text(if(claimed) "دریافت شد" else if(unlocked) "دریافت جایزه" else "قفل",fontSize=9.sp,fontWeight=FontWeight.Black)
                                            }
                                        }
                                    }
                                }
                            }
                            Text("جایزه آخر فصل: صندوق آهنی • با تکمیل ۹۰ مأموریت",color=OnlineGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                }

                Surface(Modifier.fillMaxWidth().padding(top=10.dp),color=if(lightTheme) Color(0xFFFFF5E5) else Color(0xFF211D3A),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Color(0xFFE0A52E).copy(alpha=.45f))) {
                    Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Icon(Icons.Default.Diamond,null,tint=Color(0xFFE0A52E),modifier=Modifier.size(23.dp))
                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                            Text("کاربرد جم در فروشگاه",color=textColor,fontWeight=FontWeight.Bold,fontSize=12.sp)
                            Text("جم فقط برای خرید صندوق‌ها و تبدیل به سکه استفاده می‌شود؛ تمام آیتم‌های فروشگاه با سکه خریداری می‌شوند.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=3.dp))
                        }
                    }
                }
                OutlinedButton(onClick={showWalletHistory=true},modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=OnlineGold)) { Icon(Icons.Default.ReceiptLong,null); Text("  تاریخچه سکه، جم و خریدها") }
                Surface(Modifier.fillMaxWidth().padding(top=12.dp),color=if(lightTheme) Color(0xFFFFFCF5) else panelColor,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.22f))) {
                    Column(Modifier.padding(11.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.Palette,null,tint=OnlineGold,modifier=Modifier.size(19.dp)); Column(Modifier.weight(1f).padding(start=8.dp)) { Text("شخصی‌سازی سریع",color=textColor,fontWeight=FontWeight.Black,fontSize=13.sp); Text("آواتار و رنگ مشترک بازی‌ها",color=mutedColor,fontSize=9.sp) } }
                        Row(verticalAlignment=Alignment.CenterVertically) { ProfileFrameAvatar(profile?.optString("equippedFrame") ?: "",selectedAvatar,selectedAvatarUri,Modifier.size(54.dp)); Column(Modifier.weight(1f).padding(horizontal=10.dp)) { Text("تصویر پروفایل",color=textColor,fontWeight=FontWeight.Bold,fontSize=11.sp); Text(if(selectedAvatarUri.isBlank()) "آواتار آماده" else "عکس شخصی انتخاب‌شده",color=mutedColor,fontSize=9.sp) }; TextButton(onClick={ selectedAvatarUri=""; profilePrefs.edit().remove("avatar_uri").apply(); response="عکس پروفایل حذف شد و آواتار آماده جایگزین شد." },enabled=selectedAvatarUri.isNotBlank()) { Text("حذف عکس",fontSize=10.sp,color=Color(0xFFFF8B8B)) } }
                        Text("رنگ اصلی همه بازی‌ها",color=textColor,fontWeight=FontWeight.Bold,fontSize=11.sp)
                        Text("پوسته‌های خریداری‌شده را فعال کن؛ رنگ انتخابی در تمام مسابقه‌ها مشترک است.",color=mutedColor,fontSize=9.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top=17.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("بازار آیتم‌ها",color=textColor,fontWeight=FontWeight.Black,fontSize=18.sp)
                        Text("چیز تازه‌ای برای بازی و پروفایلت پیدا کن",color=mutedColor,fontSize=10.sp)
                    }
                    Surface(color=OnlineGold.copy(alpha=.13f),shape=RoundedCornerShape(10.dp)) {
                        Text("${shop.size} آیتم",color=OnlineGold,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=9.dp,vertical=6.dp))
                    }
                }
                Surface(
                    Modifier.fillMaxWidth().padding(top = 5.dp),
                    color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF211A10),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .24f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        categories.forEach { category ->
                            val selected = shopCategory == category
                            Surface(
                                onClick = { shopCategory = category },
                                color = if (selected) OnlineGold else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                border = if (selected) null else BorderStroke(1.dp, shellStroke),
                                modifier = Modifier.partyXPressFeedback()
                            ) {
                                Text(
                                    category,
                                    color = if (selected) Color(0xFF30220A) else textColor,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
                val visibleItems = shop.filter {
                    when(shopCategory) {
                        "همه" -> true
                        "پیشنهاد ویژه" -> it.optBoolean("saleEnabled",false)
                        "بازی‌ها" -> it.optString("type")=="game_theme"
                        "پروفایل" -> it.optString("type").startsWith("profile_")
                        else -> it.optString("category")==shopCategory
                    }
                }
                Text(if(shopCategory=="همه") "پیشنهادهای فروشگاه" else shopCategory,color=textColor,fontWeight=FontWeight.Black,fontSize=16.sp,modifier=Modifier.fillMaxWidth().padding(top=13.dp,bottom=7.dp))
                visibleItems.forEachIndexed { index,item ->
                    val id=item.optString("id")
                    val inventory=profile?.optJSONArray("inventory")
                    val owned=inventory?.let { a -> (0 until a.length()).any { a.optString(it)==id } } ?: false
                    val gemPrice=item.optInt("gemPrice")
                    val price=item.optInt("price")
                    val requiredLevel=item.optInt("minLevel",1).coerceAtLeast(1)
                    val currentLevel=(profile?.optInt("level",1) ?: 1).coerceAtLeast(1)
                    val levelLocked=currentLevel<requiredLevel
                    val originalPrice=if(gemPrice>0) item.optInt("originalGemPrice",gemPrice) else item.optInt("originalPrice",price)
                    val saleActive=item.optBoolean("saleEnabled",false) && originalPrice>(if(gemPrice>0) gemPrice else price)
                    val preview=item.optString("preview","✨")
                    val type=item.optString("type")
                    val rareColor=if(gemPrice>0) Color(0xFFE0A52E) else when(index%3) { 0 -> Color(0xFFFFD978); 1 -> Color(0xFFFFA928); else -> Color(0xFFE0A52E) }
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            .shadow(8.dp, RoundedCornerShape(20.dp))
                            .background(
                                if (lightTheme) Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF9EC)))
                                else Brush.verticalGradient(listOf(Color(0xFF302719), Color(0xFF211A10))),
                                RoundedCornerShape(20.dp)
                            )
                            .border(1.dp, rareColor.copy(alpha = .48f), RoundedCornerShape(20.dp))
                            .padding(13.dp)             .padding(11.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                            Surface(color=rareColor.copy(alpha=.16f),shape=RoundedCornerShape(50.dp),border=BorderStroke(1.dp,rareColor.copy(alpha=.6f)), shadowElevation = 5.dp) {
                                Text(if(gemPrice>0) "ویژه" else "معمولی",color=rareColor,fontSize=9.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(horizontal=10.dp,vertical=5.dp))
                            }
                            Spacer(Modifier.weight(1f))
                            Text(if(owned) "در کلکسیون تو" else item.optString("category","آیتم تزئینی"),color=mutedColor,fontSize=9.sp)
                        }
                        Box(
                            Modifier.fillMaxWidth().padding(top=10.dp).height(112.dp)
                                .background(
                                    if (lightTheme) Brush.linearGradient(listOf(Color(0xFFFFFCF4), rareColor.copy(alpha = .13f), Color(0xFFFFF0D0)))
                                    else Brush.linearGradient(listOf(rareColor.copy(alpha = .20f), Color(0xFF493719), Color(0xFF211A0F))),
                                    RoundedCornerShape(16.dp)
                                )
                                .border(1.dp, rareColor.copy(alpha = .24f), RoundedCornerShape(16.dp)),
                            contentAlignment=Alignment.Center
                        ) {
                            when(type) {
                                "profile_frame" -> ProfileFrameAvatar(id,selectedAvatar,selectedAvatarUri,Modifier.size(88.dp).graphicsLayer { rotationY=10f; shadowElevation=14f })
                                "profile_background" -> Box(Modifier.fillMaxWidth(.82f).height(83.dp).graphicsLayer { rotationX=7f; shadowElevation=12f }.background(Brush.linearGradient(when(id) { "profile_background_aurora" -> listOf(Color(0xFF174B4D),Color(0xFF527A9A),Color(0xFF563B78)); "profile_background_galaxy" -> listOf(Color(0xFF38235F),Color(0xFF172B57),Color(0xFF70426F)); else -> listOf(Color(0xFF111A36),Color(0xFF435B83),Color(0xFF1A2C50)) }),RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center) { Text("PARTY X",color=Color.White,fontWeight=FontWeight.Black,fontSize=18.sp) }
                                "drawing_brush" -> {
                                    val brushColor=when(id) { "drawing_brush_pink" -> Color(0xFFF472B6); "drawing_brush_cyan" -> Color(0xFF00CFE8); "drawing_brush_gold" -> Color(0xFFFFC247); else -> Color(0xFFE0A52E) }
                                    Box(Modifier.size(68.dp).background(brushColor,CircleShape).border(3.dp,Color.White.copy(alpha=.85f),CircleShape),contentAlignment=Alignment.Center) { Text("✦",color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Black) }
                                }
                                "drawing_canvas" -> {
                                    val canvasColor=when(id) { "drawing_canvas_sky" -> Color(0xFFE6F4FF); "drawing_canvas_rose" -> Color(0xFFFFE4EF); "drawing_canvas_night" -> Color(0xFF493719); "drawing_canvas_mint" -> Color(0xFFDDF7E9); "drawing_canvas_sunset" -> Color(0xFFFFD7A8); "drawing_canvas_rainbow" -> Color(0xFFFFE6C7); "drawing_canvas_forest" -> Color(0xFFDDF2D2); "drawing_canvas_lavender" -> Color(0xFFEEE6FF); "drawing_canvas_lemon" -> Color(0xFFFFF3B8); else -> Color.White }
                                    Box(Modifier.fillMaxWidth(.78f).height(88.dp).background(canvasColor,RoundedCornerShape(14.dp)).border(2.dp,Color(0xFFC6AD78),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center) { Text("نقاشی PARTY X",color=if(id=="drawing_canvas_night") Color.White else Color(0xFF493719),fontWeight=FontWeight.Bold) }
                                }
                                "game_theme" -> {
                                    val swatch=when(id) { "game_theme_violet" -> Color(0xFFE0A52E); "game_theme_sunset" -> Color(0xFFFFB45C); "game_theme_forest" -> Color(0xFF63D69A); "game_theme_rose" -> Color(0xFFFF6FAE); "game_theme_ocean" -> Color(0xFF78A9FF); else -> Color(0xFFFFC857) }
                                    Row(horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.CenterVertically) {
                                        repeat(3) { tile -> Surface(Modifier.size(width=54.dp,height=67.dp).graphicsLayer { rotationY=(tile-1)*-9f; rotationX=8f; shadowElevation=13f },color=Color(0xFF493719),shape=RoundedCornerShape(13.dp),border=BorderStroke(1.4.dp,swatch.copy(alpha=.8f))) { Box(contentAlignment=Alignment.Center) { Text(if(tile==0) "X" else if(tile==1) "O" else "✦",color=swatch,fontSize=22.sp,fontWeight=FontWeight.Black) } } }
                                    }
                                }
                                else -> Text(preview,fontSize=62.sp,modifier=Modifier.graphicsLayer { rotationY=12f; rotationX=7f; shadowElevation=18f })
                            }
                        }
                        Text(item.optString("name"),color=if(lightTheme) Color(0xFF493719) else Color(0xFFFFF2D4),fontWeight=FontWeight.Black,fontSize=15.sp,modifier=Modifier.fillMaxWidth().padding(top=11.dp))
                        Text(when(type) { "drawing_canvas" -> "وقتی نقاش انتخابش کند، همه بازیکنان همین بوم را می‌بینند"; "game_theme" -> "پوسته هماهنگ برای ظاهر تمام بازی‌ها"; "profile_frame" -> "قاب نمایشی برای تصویر پروفایل"; "profile_background" -> "پس‌زمینه اختصاصی کارت بازیکن"; else -> "آیتم تزئینی PARTY X" },color=if(lightTheme) Color(0xFF806B48) else Color(0xFFC6AD78),fontSize=10.sp,modifier=Modifier.padding(top=3.dp))
                        if(saleActive) {
                            Surface(color=Color(0xFF8F352D),shape=RoundedCornerShape(8.dp),modifier=Modifier.padding(top=7.dp)) {
                                Text(item.optString("promoText","تخفیف ویژه"),color=Color.White,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=9.dp,vertical=5.dp))
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top=10.dp),verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                if(saleActive) Text(if(gemPrice>0) "💎 $originalPrice جم" else "🪙 $originalPrice سکه",color=if(lightTheme) Color(0xFF9B896A) else Color(0xFFC6AD78),fontSize=10.sp,textDecoration=TextDecoration.LineThrough)
                                Text(if(gemPrice>0) "💎 $gemPrice جم • غیرفعال" else "🪙 $price سکه",color=if(gemPrice>0) Color(0xFFB7A7D8) else if(saleActive) Color(0xFFFF8B78) else rareColor,fontWeight=FontWeight.Black,fontSize=14.sp)
                                if(owned) Text("قبلاً خریداری شده",color=Color(0xFF72D7A5),fontSize=9.sp)
                                if(levelLocked) Text("🔒 نیاز به لول $requiredLevel  •  لول فعلی: $currentLevel",color=Color(0xFFFFB36B),fontSize=10.sp,fontWeight=FontWeight.Bold)
                            }
                            if(owned && type=="drawing_canvas") {
                                OutlinedButton(onClick={runRequest("/api/profile/equip",JSONObject().put("itemId",id)) { result -> profile=result.optJSONObject("profile") ?: profile; profile?.let(onProfileUpdated); response="بوم برای نوبت نقاشی بعدی انتخاب شد." }},enabled=!busy,modifier=Modifier.padding(end=6.dp)) { Text(if(profile?.optString("equippedDrawingCanvas")==id) "انتخاب‌شده" else "انتخاب بوم",fontSize=10.sp) }
                            }
                            Button(
                                onClick={previewShopItem=JSONObject(item.toString())},
                                enabled=!busy && !owned && !levelLocked && gemPrice<=0 && coinsNow>=price,
                                contentPadding=PaddingValues(horizontal=18.dp,vertical=7.dp),
                                colors=ButtonDefaults.buttonColors(containerColor=rareColor,contentColor=Color(0xFF211A0F),disabledContainerColor=if(lightTheme) Color(0xFFE7D8B9) else Color(0xFF493719),disabledContentColor=if(lightTheme) Color(0xFF806B48) else Color(0xFFC6AD78)),
                                shape=RoundedCornerShape(13.dp)
                            ) { Text(if(owned) "خریداری‌شده" else if(levelLocked) "قفل لولی" else if(gemPrice>0) "فعلاً غیرفعال" else "خرید با سکه",fontWeight=FontWeight.Black,fontSize=11.sp) }
                        }
                    }
                }
                Divider(Modifier.padding(vertical=14.dp),color=mutedColor.copy(alpha=.35f))
                Divider(Modifier.padding(vertical=12.dp),color=mutedColor.copy(alpha=.35f))
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("🎁",fontSize=22.sp)
                    Text("صندوق‌های قابل خرید",color=textColor,fontSize=17.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(start=7.dp))
                }
                Text("صندوق‌ها فقط با جم خریداری می‌شوند؛ هر صندوق یک جایزه تصادفی دارد و خرید در هر لولی آزاد است.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=4.dp,bottom=8.dp))
                levelChests.forEach { chest ->
                    val chestId=chest.optString("id")
                    val price=chest.optInt("priceGems")
                    val canBuy=chest.optBoolean("canBuy")
                    val rewards=chest.optJSONArray("rewards") ?: JSONArray()
                    val chestColors=when(chestId) {
                        "chest_gold" -> listOf(Color(0xFFFFE7A0),Color(0xFFFFC13D),Color(0xFFFFF3C9))
                        "chest_silver" -> listOf(Color(0xFFF8FAFF),Color(0xFFD9E2EF),Color(0xFFEAF0F8))
                        else -> listOf(Color(0xFFFFE5C7),Color(0xFFE9B17C),Color(0xFFFFF0DC))
                    }
                    Column(Modifier.fillMaxWidth().padding(vertical=7.dp).shadow(14.dp,RoundedCornerShape(23.dp))
                        .background(Brush.linearGradient(chestColors),RoundedCornerShape(23.dp))
                        .border(1.5.dp,Color.White.copy(alpha=.9f),RoundedCornerShape(23.dp))
                        .padding(14.dp).animateContentSize()) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Box(Modifier.size(62.dp).shadow(7.dp,CircleShape).background(Brush.radialGradient(listOf(Color.White,Color(0xFFFFF8E8))),CircleShape)
                                .border(1.dp,Color(0xFFD9A33B),CircleShape),contentAlignment=Alignment.Center) {
                                Text(chest.optString("preview","🎁"),fontSize=35.sp)
                            }
                            Column(Modifier.weight(1f).padding(horizontal=12.dp)) {
                                Text(chest.optString("name"),color=Color(0xFF3B2A13),fontWeight=FontWeight.Black,fontSize=16.sp)
                                Text("بدون محدودیت لول",color=Color(0xFF73521B),fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text("💎 "+price.toString()+" جم",color=Color(0xFF795015),fontSize=12.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=3.dp))
                            }
                            Button(onClick={
                                runRequest("/api/chests/buy",JSONObject().put("chestId",chestId)) { result ->
                                    profile=result.optJSONObject("profile") ?: profile
                                    profile?.let(onProfileUpdated)
                                    val prize=result.optJSONObject("reward")
                                    response="جایزه صندوق: "+(prize?.optString("label") ?: "دریافت شد")
                                    chestRewardMessage=prize?.optString("label") ?: "جایزه دریافت شد"
                                    runRequest("/api/chests") { fresh -> val a=fresh.optJSONArray("chests"); levelChests=if(a==null) emptyList() else (0 until a.length()).map{a.getJSONObject(it)} }
                                }
                            },enabled=!busy && canBuy,colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF80520E),contentColor=Color.White,disabledContainerColor=Color(0xFFB9A88A)),shape=RoundedCornerShape(14.dp),contentPadding=PaddingValues(horizontal=12.dp,vertical=9.dp)) {
                                Text(if(canBuy) "خرید و بازکردن" else "جم کافی نیست",fontSize=10.sp,fontWeight=FontWeight.Black)
                            }
                        }
                        Text(chest.optString("description"),color=Color(0xFF63471F),fontSize=10.sp,modifier=Modifier.padding(top=10.dp))
                        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(top=10.dp,bottom=6.dp)) {
                            Text("جایزه‌های احتمالی",color=Color(0xFF493719),fontSize=11.sp,fontWeight=FontWeight.Black)
                            Spacer(Modifier.weight(1f))
                            Text(rewards.length().toString()+" جایزه",color=Color(0xFF795015),fontSize=9.sp)
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                            for(i in 0 until rewards.length()) {
                                val prize=rewards.optJSONObject(i) ?: continue
                                Surface(color=Color.White.copy(alpha=.86f),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,Color(0xFFD6AE62))) {
                                    Text("✦  "+prize.optString("label"),color=Color(0xFF493719),fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=11.dp,vertical=8.dp))
                                }
                            }
                        }
                    }
                }
                                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.CardGiftcard,null,tint=OnlineGold,modifier=Modifier.size(22.dp))
                    Text("کد جایزه",color=OnlineGold,fontSize=18.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(start=7.dp))
                }
                Text("کد جایزه را وارد کن تا پاداش به حسابت اضافه شود.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))
                OutlinedTextField(value=code,onValueChange={code=it.uppercase().take(24)},label={Text("کد جایزه")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=7.dp))
                Button(onClick={
                    runRequest("/api/redeem",JSONObject().put("code",code)) { result ->
                        profile=result.optJSONObject("profile") ?: profile
                        profile?.let(onProfileUpdated)
                        response="${result.optInt("coinsAwarded")} سکه به حسابت اضافه شد."
                        code=""
                    }
                },enabled=!busy && code.isNotBlank(),modifier=Modifier.fillMaxWidth().padding(top=6.dp)) { Text("ثبت کد جایزه") }
                if(showWalletHistory) AlertDialog(
                    onDismissRequest={showWalletHistory=false},
                    title={Text("تاریخچه دارایی‌ها",fontWeight=FontWeight.Black)},
                    text={
                        val history=profile?.optJSONArray("walletHistory")
                        Column(Modifier.heightIn(max=380.dp).verticalScroll(rememberScrollState())) {
                            Text("تغییرات سکه، جم، هدیه‌ها، خریدها و پاداش بازی‌ها",color=mutedColor,fontSize=11.sp)
                            if(history==null || history.length()==0) Text("هنوز تراکنشی ثبت نشده است.",modifier=Modifier.padding(top=12.dp),color=textColor)
                            else for(index in history.length()-1 downTo 0) {
                                val entry=history.optJSONObject(index) ?: JSONObject()
                                Surface(Modifier.fillMaxWidth().padding(top=7.dp),color=if(lightTheme) Color(0xFFFFF8E8) else Color(0xFF493719),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.35f))) {
                                    Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Icon(when(entry.optString("asset")) { "gems" -> Icons.Default.Diamond; "item" -> Icons.Default.CardGiftcard; else -> Icons.Default.MonetizationOn },null,tint=OnlineGold)
                                        Text(entry.optString("text"),color=textColor,fontSize=11.sp,modifier=Modifier.padding(start=8.dp))
                                    }
                                }
                            }
                        }
                    },
                    confirmButton={TextButton(onClick={showWalletHistory=false}) { Text("بستن") }}
                )
                if(chestRewardMessage.isNotBlank()) AlertDialog(
                    onDismissRequest={chestRewardMessage=""},
                    containerColor=if(lightTheme) Color(0xFFFFF8E8) else Color(0xFF2C2418),
                    title={Text("صندوق باز شد!",color=if(lightTheme) Color(0xFF493719) else Color(0xFFFFD36B),fontWeight=FontWeight.Black,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())},
                    text={
                        Column(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                            Box(Modifier.size(112.dp).shadow(16.dp,CircleShape).background(Brush.radialGradient(listOf(Color.White,Color(0xFFFFD66B),Color(0xFFFFB52E))),CircleShape)
                                .border(2.dp,Color(0xFFFFE7A0),CircleShape),contentAlignment=Alignment.Center) { Text("🎁",fontSize=62.sp) }
                            Text("جایزه تو",color=if(lightTheme) Color(0xFF8A6427) else Color(0xFFFFD36B),fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=14.dp))
                            Surface(color=if(lightTheme) Color(0xFFFFE5A3) else Color(0xFF59431F),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,Color(0xFFFFC857))) {
                                Text(chestRewardMessage,color=if(lightTheme) Color(0xFF493719) else Color.White,fontSize=18.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(horizontal=22.dp,vertical=13.dp))
                            }
                            Text("جایزه به موجودی حسابت اضافه شد.",color=if(lightTheme) Color(0xFF725A35) else Color(0xFFE8D6B2),fontSize=11.sp,modifier=Modifier.padding(top=10.dp))
                        }
                    },
                    confirmButton={Button(onClick={chestRewardMessage=""},colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFFB52E),contentColor=Color(0xFF493719)),shape=RoundedCornerShape(13.dp)) { Text("عالیه!",fontWeight=FontWeight.Black) }}
                )
                previewShopItem?.let { previewItem ->
                    val previewId=previewItem.optString("id")
                    val previewType=previewItem.optString("type")
                    val previewOwned=profile?.optJSONArray("inventory")?.let { inv -> (0 until inv.length()).any { inv.optString(it)==previewId } } ?: false
                    val previewGemPrice=previewItem.optInt("gemPrice")
                    val previewPrice=previewItem.optInt("price")
                    val previewRequiredLevel=previewItem.optInt("minLevel",1).coerceAtLeast(1)
                    val previewCurrentLevel=(profile?.optInt("level",1) ?: 1).coerceAtLeast(1)
                    val previewLevelLocked=previewCurrentLevel<previewRequiredLevel
                    AlertDialog(
                        onDismissRequest={previewShopItem=null},
                        title={Text("پیش‌نمایش آیتم",fontWeight=FontWeight.Black)},
                        text={
                            Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth()) {
                                Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.linearGradient(listOf(Color(0xFF594321),Color(0xFF263A59),Color(0xFF342A18))),RoundedCornerShape(18.dp)).border(2.dp,Color(0xFFFFD36A),RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center) {
                                    when(previewType) {
                                        "profile_frame" -> ProfileFrameAvatar(previewId,selectedAvatar,selectedAvatarUri,Modifier.size(100.dp))
                                        "profile_background" -> Text("PARTY X",color=Color.White,fontWeight=FontWeight.Black,fontSize=25.sp)
                                        else -> Text(previewItem.optString("preview","✨"),fontSize=65.sp)
                                    }
                                }
                                Text(previewItem.optString("name"),color=textColor,fontWeight=FontWeight.Black,fontSize=17.sp,modifier=Modifier.padding(top=12.dp))
                                Text(previewItem.optString("description","آیتم اختصاصی PARTY X"),color=mutedColor,fontSize=11.sp,modifier=Modifier.padding(top=5.dp))
                                Text(if(previewGemPrice>0) "فعلاً خرید با جم غیرفعال است" else "قیمت: " + previewPrice + " سکه",color=OnlineGold,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=10.dp))
                                if(previewRequiredLevel>1) Text(if(previewLevelLocked) "🔒 برای خرید به لول $previewRequiredLevel نیاز داری (لول فعلی: $previewCurrentLevel)" else "✓ شرط لول $previewRequiredLevel باز شده",color=if(previewLevelLocked) Color(0xFFCF7043) else Color(0xFF26965D),fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=6.dp))
                            }
                        },
                        confirmButton={
                            TextButton(enabled=!busy && !previewOwned && !previewLevelLocked && previewGemPrice<=0 && (profile?.optInt("coins") ?: 0)>=previewPrice,onClick={
                                runRequest("/api/shop/buy",JSONObject().put("itemId",previewId)) { result ->
                                    profile=result.optJSONObject("profile") ?: profile
                                    profile?.let(onProfileUpdated)
                                    response="خرید " + previewItem.optString("name") + " انجام شد."
                                    previewShopItem=null
                                }
                            }) { Text(if(previewOwned) "خریداری‌شده" else if(previewLevelLocked) "لول کافی نیست" else if(previewGemPrice>0) "غیرفعال" else "خرید با سکه") }
                        },
                        dismissButton={TextButton(onClick={previewShopItem=null}) { Text("بستن") }}
                    )
                }
            }
            "کلن" -> {
                val filteredClans = clans.filter {
                    it.optString("name").contains(clanSearch, ignoreCase = true)
                }
                val activeClan = selectedClan
                Surface(
                    color = panelColor,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .30f)),
                    shadowElevation = 11.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = OnlineGold.copy(alpha = .14f), shape = RoundedCornerShape(15.dp), shadowElevation = 5.dp) {
                                Icon(Icons.Default.Groups, null, tint = OnlineGold, modifier = Modifier.padding(12.dp).size(27.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                Text("کلن‌های PARTY X", color = textColor, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text("دوستانت را جمع کن، گفتگو کن و با هم بازی کن", color = mutedColor, fontSize = 11.sp)
                            }
                            Surface(color = OnlineGold.copy(alpha = .12f), shape = CircleShape, shadowElevation = 5.dp) {
                                Text("${clans.size}", color = OnlineGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                        if (activeClan == null) {
                            Spacer(Modifier.height(15.dp))
                            OutlinedTextField(
                                value = clanSearch,
                                onValueChange = { clanSearch = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(15.dp),
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = mutedColor) },
                                placeholder = { Text("جست‌وجوی کلن‌های من") }
                            )
                            Spacer(Modifier.height(12.dp))
                            Surface(color = OnlineGold.copy(alpha = .09f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AddCircle, null, tint = OnlineGold)
                                        Text("ساخت کلن جدید", color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                                    }
                                    Text("یک نام انتخاب کن و گروه خودت را بساز.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                    OutlinedTextField(
                                        value = clanName,
                                        onValueChange = { clanName = it.take(24) },
                                        label = { Text("نام کلن") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    )
                                    Button(
                                        onClick = {
                                            runRequest("/api/clans/create", JSONObject().put("name", clanName)) { result ->
                                                selectedClan = result
                                                clanInviteCode = result.optString("inviteCode")
                                                clanName = ""
                                                clans = clans + result
                                            }
                                        },
                                        enabled = !busy && clanName.trim().length >= 3,
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        shape = RoundedCornerShape(13.dp)
                                    ) {
                                        Icon(Icons.Default.Groups, null)
                                        Text("  ساخت کلن")
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Surface(color = panelColor, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, mutedColor.copy(alpha = .22f)), modifier = Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Key, null, tint = OnlineGold)
                                        Text("ورود با کد دعوت", color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                                        OutlinedTextField(
                                            value = clanInviteCode,
                                            onValueChange = { clanInviteCode = it.filter(Char::isDigit).take(6) },
                                            label = { Text("کد ۶ رقمی") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = {
                                                runRequest("/api/clans/join", JSONObject().put("code", clanInviteCode)) { result ->
                                                    selectedClan = result
                                                    runRequest("/api/clans/list") { fresh ->
                                                        val arr = fresh.optJSONArray("clans")
                                                        clans = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                                    }
                                                }
                                            },
                                            enabled = !busy && clanInviteCode.length == 6,
                                            shape = RoundedCornerShape(13.dp)
                                        ) { Text("ورود") }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("کلن‌های من", color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("${filteredClans.size} کلن", color = mutedColor, fontSize = 10.sp)
                            }
                            if (filteredClans.isEmpty()) {
                                Surface(color = panelColor, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, mutedColor.copy(alpha = .18f)), modifier = Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Groups, null, tint = mutedColor, modifier = Modifier.size(34.dp))
                                        Text(if (clans.isEmpty()) "هنوز عضو کلنی نیستی" else "کلنی با این نام پیدا نشد", color = textColor, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                                        Text("با ساخت کلن یا دریافت کد دعوت شروع کن.", color = mutedColor, fontSize = 11.sp, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                            filteredClans.forEach { clan ->
                                val memberCount = clan.optJSONArray("members")?.length() ?: 1
                                Surface(
                                    color = panelColor,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .22f)),
                                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp).clickable {
                                        selectedClan = clan
                                        runRequest("/api/clans/messages", JSONObject().put("clanId", clan.optString("id"))) { fresh ->
                                            val arr = fresh.optJSONArray("messages")
                                            clanMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                        }
                                    }
                                , shadowElevation = 5.dp) {
                                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = OnlineGold.copy(alpha = .13f), shape = RoundedCornerShape(14.dp), shadowElevation = 5.dp) {
                                            Icon(Icons.Default.Shield, null, tint = OnlineGold, modifier = Modifier.padding(12.dp).size(23.dp))
                                        }
                                        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                                            Text(clan.optString("name"), color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("$memberCount عضو  •  لمس برای ورود به گفتگو", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                                        }
                                        Icon(Icons.Default.ChevronLeft, null, tint = mutedColor)
                                    }
                                }
                            }
                        } else {
                            val clan = activeClan
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                                IconButton(onClick = { selectedClan = null; clanMessages = emptyList() }) {
                                    Icon(Icons.Default.ArrowBack, "بازگشت", tint = textColor)
                                }
                                Surface(color = OnlineGold.copy(alpha = .13f), shape = RoundedCornerShape(13.dp), shadowElevation = 5.dp) {
                                    Icon(Icons.Default.Shield, null, tint = OnlineGold, modifier = Modifier.padding(10.dp).size(25.dp))
                                }
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text(clan.optString("name"), color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${clan.optJSONArray("members")?.length() ?: 1} عضو", color = mutedColor, fontSize = 10.sp)
                                }
                                IconButton(enabled = !busy, onClick = {
                                    runRequest("/api/clans/messages", JSONObject().put("clanId", clan.optString("id"))) { fresh ->
                                        val arr = fresh.optJSONArray("messages")
                                        clanMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                    }
                                }) { Icon(Icons.Default.Refresh, "تازه‌سازی", tint = OnlineGold) }
                            }
                            Surface(color = OnlineGold.copy(alpha = .08f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(top = 9.dp), shadowElevation = 5.dp) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("کد دعوت کلن", color = mutedColor, fontSize = 10.sp)
                                        Text(clan.optString("inviteCode", clan.optString("id")), color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                    IconButton(onClick = { clipboard.setText(AnnotatedString(clan.optString("inviteCode", clan.optString("id")))); response = "کد دعوت کپی شد." }) {
                                        Icon(Icons.Default.ContentCopy, "کپی کد", tint = OnlineGold)
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("گفت‌وگوی کلن", color = textColor, fontWeight = FontWeight.Bold)
                                Text("${clanMessages.size} پیام", color = mutedColor, fontSize = 10.sp)
                            }
                            if (clanMessages.isEmpty()) {
                                Column(Modifier.fillMaxWidth().heightIn(min = 115.dp).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Icon(Icons.Default.ChatBubbleOutline, null, tint = mutedColor, modifier = Modifier.size(30.dp))
                                    Text("هنوز پیامی نیست؛ گفتگو را شروع کن.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                                }
                            } else {
                                LazyColumn(
                                    Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 330.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    items(clanMessages) { item ->
                                        val mine = item.optString("sender") == username
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.Start else Arrangement.End) {
                                            Column(
                                                Modifier.widthIn(max = 285.dp)
                                                    .background(if (mine) OnlineGold.copy(alpha = .13f) else panelColor, RoundedCornerShape(15.dp))
                                                    .border(1.dp, if (mine) OnlineGold.copy(alpha = .25f) else mutedColor.copy(alpha = .18f), RoundedCornerShape(15.dp))
                                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                            ) {
                                                Text(if (mine) "تو" else item.optString("sender", "بازیکن"), color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                Text(item.optString("text"), color = textColor, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = messageDraft,
                                    onValueChange = { messageDraft = it.take(1000) },
                                    placeholder = { Text("پیام بنویس...") },
                                    modifier = Modifier.weight(1f),
                                    maxLines = 4,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                FilledIconButton(
                                    enabled = !busy && messageDraft.isNotBlank(),
                                    onClick = {
                                        val id = clan.optString("id")
                                        runRequest("/api/clans/messages", JSONObject().put("clanId", id).put("text", messageDraft)) {
                                            messageDraft = ""
                                            runRequest("/api/clans/messages", JSONObject().put("clanId", id)) { fresh ->
                                                val arr = fresh.optJSONArray("messages")
                                                clanMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                            }
                                        }
                                    },
                                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = OnlineGold, contentColor = Color(0xFF080D1C))
                                ) { Icon(Icons.Default.Send, "ارسال") }
                            }
                            Text("پیام‌ها با سرور همگام می‌شوند؛ برای دریافت پیام‌های تازه از تازه‌سازی استفاده کن.", color = mutedColor, fontSize = 9.sp, modifier = Modifier.padding(top = 7.dp))
                        }
                    }
                }
            }
            "چت" -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (lightTheme) Color.White else panelColor,
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .32f)),
                    shadowElevation = 7.dp
                ) {
                    Column(Modifier.fillMaxWidth().background(
                        Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFF8E8), Color.White) else listOf(Color(0xFF332817), Color(0xFF211E17))
                    )).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = OnlineGold.copy(alpha = .18f), shape = RoundedCornerShape(16.dp)) {
                                Icon(if (selectedGroupCode.isNotBlank()) Icons.Default.Groups else Icons.Default.Forum, null, tint = OnlineGold, modifier = Modifier.padding(12.dp).size(27.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(if (selectedGroupCode.isNotBlank()) "گفت‌وگوی گروه" else if (selectedChatUser.isBlank()) "مرکز پیام‌ها" else selectedChatUser,
                                    color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                Text(if (selectedChatUser.isNotBlank()) "گفت‌وگوی خصوصی با بازیکن" else if (selectedGroupCode.isNotBlank()) "پیام‌های اعضای گروه" else "ارتباط خصوصی و گروهی در یک فضای واحد",
                                    color = mutedColor, fontSize = 10.sp)
                            }
                            Surface(color = if (lightTheme) Color(0xFFFFE9B5) else Color(0xFF493719), shape = RoundedCornerShape(12.dp)) {
                                Column(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${chatThreads.size + groups.size}", color = OnlineGold, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                    Text("گفت‌وگو", color = mutedColor, fontSize = 8.sp)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(Modifier.weight(1f), color = if (lightTheme) Color(0xFFFFF5DC) else Color(0xFF302719), shape = RoundedCornerShape(14.dp)) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, null, tint = OnlineGold, modifier = Modifier.size(17.dp))
                                    Text("${chatThreads.size} خصوصی", color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 7.dp))
                                }
                            }
                            Surface(Modifier.weight(1f), color = if (lightTheme) Color(0xFFFFF5DC) else Color(0xFF302719), shape = RoundedCornerShape(14.dp)) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Groups, null, tint = OnlineGold, modifier = Modifier.size(17.dp))
                                    Text("${groups.size} گروه", color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 7.dp))
                                }
                            }
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
                    color = if (lightTheme) Color(0xFFFFFCF5) else panelColor,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .26f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null, tint = OnlineGold, modifier = Modifier.size(19.dp))
                        Text("بازیکن یا کد گروه را پیدا کن", color = mutedColor, fontSize = 10.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
                        Text("جست‌وجو", color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 11.dp),
                    color = if (lightTheme) Color(0xFFFFFCF5) else panelColor,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .30f)),
                    shadowElevation = 4.dp
                ) {
                    Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("پیدا کردن گفت‌وگو", color = textColor, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text("نام کاربری یا کد ۶ رقمی گروه", color = mutedColor, fontSize = 9.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            OutlinedTextField(
                                value = chatTarget,
                                onValueChange = { chatTarget = it.take(20) },
                                placeholder = { Text("مثلاً username یا ۱۲۳۴۵۶", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = OnlineGold) },
                                singleLine = true,
                                shape = RoundedCornerShape(15.dp),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OnlineGold,
                                    unfocusedBorderColor = OnlineGold.copy(alpha = .28f),
                                    focusedContainerColor = if (lightTheme) Color.White else Color(0xFF211E18),
                                    unfocusedContainerColor = if (lightTheme) Color.White else Color(0xFF211E18)
                                )
                            )
                            Button(
                                enabled = !busy && chatTarget.trim().isNotBlank(),
                                onClick = {
                                    val query = chatTarget.trim()
                                    if (query.matches(Regex("[0-9]{6}"))) {
                                        runRequest("/api/groups/join", JSONObject().put("code", query)) { result ->
                                            groupCode = query
                                            response = if (result.optBoolean("requestPending")) "درخواست عضویت ارسال شد؛ پس از تأیید مدیر گروه می‌توانی وارد شوی." else "عضویت گروه انجام شد."
                                            runRequest("/api/groups/list") { fresh ->
                                                val arr = fresh.optJSONArray("groups")
                                                groups = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                            }
                                        }
                                    } else {
                                        runRequest("/api/users/search", JSONObject().put("username", query)) { userResult ->
                                            selectedChatUser = userResult.optString("username")
                                            selectedGroupCode = ""
                                            showCreateGroup = false
                                            runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                                                val arr = fresh.optJSONArray("messages")
                                                directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OnlineGold, contentColor = Color(0xFF2B1D08))
                            ) {
                                Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
                                Text("بگرد", fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                        OutlinedButton(
                            onClick = { showCreateGroup = !showCreateGroup; selectedChatUser = ""; selectedGroupCode = "" },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OnlineGold.copy(alpha = .55f)),
                            contentPadding = PaddingValues(vertical = 9.dp)
                        ) {
                            Icon(Icons.Default.GroupAdd, null, tint = OnlineGold, modifier = Modifier.size(18.dp))
                            Text(if (showCreateGroup) "بستن فرم ساخت گروه" else "ساخت گروه جدید", color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(start = 7.dp))
                        }
                    }
                }
                if (showCreateGroup && selectedChatUser.isBlank() && selectedGroupCode.isBlank()) {
                    Surface(color = if (lightTheme) Color(0xFFFFFCF5) else panelColor, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, OnlineGold.copy(alpha = .38f)),
                        shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Column(Modifier.padding(13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GroupAdd, null, tint = OnlineGold)
                                Text("ساخت گروه جدید", color = OnlineGold, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 7.dp).weight(1f))
                                TextButton(onClick = { showCreateGroup = false }) { Text("بستن", color = mutedColor) }
                            }
                            OutlinedTextField(value = groupName, onValueChange = { groupName = it.take(32) }, label = { Text("نام گروه") },
                                singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(if (groupPublic) "گروه عمومی" else "گروه خصوصی", color = textColor, fontWeight = FontWeight.Bold)
                                    Text(if (groupPublic) "عضویت مستقیم با کد گروه" else "عضویت پس از تأیید مدیر", color = mutedColor, fontSize = 10.sp)
                                }
                                Switch(checked = groupPublic, onCheckedChange = { groupPublic = it })
                            }
                            Button(onClick = {
                                runRequest("/api/groups/create", JSONObject().put("name", groupName).put("public", groupPublic)) { result ->
                                    groupName = ""; showCreateGroup = false
                                    response = "گروه ساخته شد؛ کد عضویت: ${result.optString("code")}"
                                    runRequest("/api/groups/list") { fresh ->
                                        val arr = fresh.optJSONArray("groups")
                                        groups = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                    }
                                }
                            }, enabled = !busy && groupName.trim().length >= 3, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OnlineGold, contentColor = Color(0xFF2B1D08))) {
                                Text("ساخت گروه", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                if (selectedGroupCode.isNotBlank()) {
                    TextButton(onClick={selectedGroupCode="";groupMessages=emptyList();showCreateGroup=false}) { Text("بازگشت به فهرست گفت‌وگوها") }
                    Text("کد گروه: $selectedGroupCode",color=OnlineGold,fontSize=11.sp)
                    if(groups.firstOrNull { it.optString("code")==selectedGroupCode }?.optString("owner") == username) {
                        Row(Modifier.fillMaxWidth().padding(top=8.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("درخواست‌های عضویت",color=OnlineGold,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                            TextButton(onClick={
                                runRequest("/api/groups/requests",JSONObject().put("code",selectedGroupCode)) { result ->
                                    val arr=result.optJSONArray("requests")
                                    pendingGroupRequests=if(arr==null) emptyList() else (0 until arr.length()).map { arr.optString(it) }
                                }
                            }) { Text("بررسی درخواست‌ها") }
                        }
                        pendingGroupRequests.forEach { requestedUser ->
                            Row(Modifier.fillMaxWidth().padding(vertical=3.dp).background(panelColor,RoundedCornerShape(12.dp)).padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                                Text("@$requestedUser",color=textColor,modifier=Modifier.weight(1f))
                                TextButton(onClick={
                                    runRequest("/api/groups/request/decide",JSONObject().put("code",selectedGroupCode).put("username",requestedUser).put("accept",true)) {
                                        pendingGroupRequests=pendingGroupRequests.filterNot { it==requestedUser }
                                    }
                                }) { Text("تأیید",color=Color(0xFF35A66C)) }
                                TextButton(onClick={
                                    runRequest("/api/groups/request/decide",JSONObject().put("code",selectedGroupCode).put("username",requestedUser).put("accept",false)) {
                                        pendingGroupRequests=pendingGroupRequests.filterNot { it==requestedUser }
                                    }
                                }) { Text("رد",color=Color(0xFFD65A4A)) }
                            }
                        }
                    }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max=330.dp)) {
                        items(groupMessages) { item ->
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=if(item.optString("sender").equals(username,true)) Arrangement.End else Arrangement.Start) {
                                Column(Modifier.widthIn(max=270.dp).padding(vertical=3.dp).shadow(7.dp,RoundedCornerShape(13.dp)).background(if(lightTheme) Color(0xFFFFF8E8) else panelColor,RoundedCornerShape(13.dp)).border(1.dp,if(item.optString("sender").equals(username,true)) OnlineGold.copy(alpha=.32f) else shellStroke,RoundedCornerShape(13.dp)).padding(10.dp)) {
                                    Text(item.optString("text"),color=textColor,fontSize=13.sp)
                                    Text("@${item.optString("sender")}",color=mutedColor,fontSize=9.sp)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top=8.dp),verticalAlignment=Alignment.CenterVertically) {
                        OutlinedTextField(value=groupMessageDraft,onValueChange={groupMessageDraft=it.take(1000)},label={Text("پیام گروه")},modifier=Modifier.weight(1f),maxLines=3)
                        IconButton(enabled=!busy && groupMessageDraft.isNotBlank(),onClick={
                            runRequest("/api/groups/messages",JSONObject().put("code",selectedGroupCode).put("text",groupMessageDraft)) {
                                groupMessageDraft=""
                                runRequest("/api/groups/messages",JSONObject().put("code",selectedGroupCode)) { fresh ->
                                    val arr=fresh.optJSONArray("messages")
                                    groupMessages=if(arr==null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                }
                            }
                        }) { Icon(Icons.Default.Send,null,tint=OnlineGold) }
                    }
                    TextButton(onClick={
                        runRequest("/api/groups/messages",JSONObject().put("code",selectedGroupCode)) { fresh ->
                            val arr=fresh.optJSONArray("messages")
                            groupMessages=if(arr==null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                        }
                    }) { Text("تازه‌سازی پیام‌های گروه") }
                } else if (selectedChatUser.isNotBlank()) {
                    TextButton(onClick = { selectedChatUser = ""; directMessages = emptyList(); showCreateGroup = false }) { Text("بازگشت به گفت‌وگوها") }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 330.dp)) {
                        items(directMessages) { item ->
                            val mine = item.optString("sender").equals(username, true)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                                Column(Modifier.widthIn(max = 270.dp).padding(vertical = 3.dp).background(if (mine) { if (lightTheme) Color(0xFFFFE6A6) else Color(0xFF5A4522) } else panelColor, RoundedCornerShape(13.dp)).border(1.dp, if(mine) OnlineGold.copy(alpha=.28f) else shellStroke, RoundedCornerShape(13.dp)).padding(10.dp)) {
                                    Text(item.optString("text"), color = textColor, fontSize = 13.sp)
                                    Text(if (mine) "شما" else if(item.optBoolean("senderVerified")) "پشتیبانی رسمی  ✓" else "@"+item.optString("sender"), color = if (mine) Color(0xFF80520E) else if(item.optBoolean("senderVerified")) Color(0xFFFFC857) else mutedColor, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = messageDraft, onValueChange = { messageDraft = it.take(1000) }, label = { Text("پیام خصوصی") }, modifier = Modifier.weight(1f), maxLines = 3)
                        IconButton(enabled = !busy && messageDraft.isNotBlank(), onClick = {
                            runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser).put("text", messageDraft)) {
                                messageDraft = ""
                                runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                                    val arr = fresh.optJSONArray("messages")
                                    directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                }
                            }
                        }) { Icon(Icons.Default.Send, null, tint = OnlineGold) }
                    }
                    Surface(color=panelColor,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Color(0xFFD66A55).copy(alpha=.35f)),modifier=Modifier.fillMaxWidth().padding(top=10.dp), shadowElevation = 5.dp) {
                        Column(Modifier.padding(10.dp)) {
                            Text("گزارش این کاربر",color=Color(0xFFE0A52E),fontWeight=FontWeight.Bold,fontSize=12.sp)
                            OutlinedTextField(value=reportReason,onValueChange={reportReason=it.take(500)},label={Text("دلیل گزارش را بنویس")},modifier=Modifier.fillMaxWidth().padding(top=5.dp),minLines=2,maxLines=3)
                            TextButton(enabled=!busy && reportReason.trim().length>=5,onClick={
                                reportTarget=selectedChatUser
                                runRequest("/api/users/report",JSONObject().put("username",reportTarget).put("reason",reportReason)) { result ->
                                    response="گزارش شما ثبت شد و برای بررسی به مدیریت ارسال شد."
                                    reportReason=""
                                }
                            },modifier=Modifier.align(Alignment.End)) { Text("ارسال گزارش",color=Color(0xFFE0A52E)) }
                        }
                    }
                    TextButton(onClick = {
                        runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                            val arr = fresh.optJSONArray("messages")
                            directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                        }
                    }) { Text("تازه‌سازی پیام‌ها") }
                } else {
                    if (showCreateGroup) Spacer(Modifier.height(2.dp))
                    Row(
                        Modifier.fillMaxWidth().padding(top = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = OnlineGold.copy(alpha = .16f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Groups, null, tint = OnlineGold, modifier = Modifier.padding(9.dp).size(19.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 9.dp)) {
                            Text("گروه‌های من", color = textColor, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            Text("گروه‌هایی که عضو آن‌ها هستی", color = mutedColor, fontSize = 9.sp)
                        }
                        Surface(color = if (lightTheme) Color(0xFFFFE9B5) else Color(0xFF493719), shape = RoundedCornerShape(11.dp)) {
                            Text("${groups.size}", color = OnlineGold, fontWeight = FontWeight.Black, fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                    if (groups.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            color = if (lightTheme) Color(0xFFFFFCF5) else panelColor,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, shellStroke)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Groups, null, tint = mutedColor, modifier = Modifier.size(29.dp))
                                Text("هنوز عضو گروهی نیستی", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 7.dp))
                                Text("با کد گروه وارد شو یا گروه تازه‌ای بساز.", color = mutedColor, fontSize = 10.sp,
                                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 3.dp))
                            }
                        }
                    } else {
                        groups.forEach { group ->
                            Surface(
                                color = if (lightTheme) Color.White else panelColor,
                                shape = RoundedCornerShape(19.dp),
                                border = BorderStroke(1.dp, OnlineGold.copy(alpha = .27f)),
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable {
                                    selectedGroupCode = group.optString("code")
                                    runRequest("/api/groups/messages", JSONObject().put("code", selectedGroupCode)) { fresh ->
                                        val arr = fresh.optJSONArray("messages")
                                        groupMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                    }
                                },
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().background(
                                        Brush.horizontalGradient(
                                            if (lightTheme) listOf(Color(0xFFFFFBF0), Color.White)
                                            else listOf(Color(0xFF382D1B), Color(0xFF252119))
                                        )
                                    ).padding(13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = OnlineGold.copy(alpha = .17f),
                                        shape = RoundedCornerShape(15.dp),
                                        border = BorderStroke(1.dp, OnlineGold.copy(alpha = .30f))
                                    ) {
                                        Icon(Icons.Default.Groups, null, tint = OnlineGold, modifier = Modifier.padding(12.dp).size(23.dp))
                                    }
                                    Column(Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(group.optString("name"), color = textColor, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                        Text("کد عضویت: ${group.optString("code")}", color = mutedColor, fontSize = 10.sp)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(color = if (group.optBoolean("public")) Color(0xFF2E9D68).copy(alpha = .13f) else OnlineGold.copy(alpha = .14f),
                                                shape = RoundedCornerShape(7.dp)) {
                                                Text(if (group.optBoolean("public")) "عمومی" else "خصوصی",
                                                    color = if (group.optBoolean("public")) Color(0xFF2E9D68) else OnlineGold,
                                                    fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                            }
                                            Text("${group.optInt("memberCount")} عضو", color = mutedColor, fontSize = 9.sp)
                                        }
                                    }
                                    Icon(Icons.Default.ChevronLeft, null, tint = OnlineGold, modifier = Modifier.size(23.dp))
                                }
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 19.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = OnlineGold.copy(alpha = .16f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Forum, null, tint = OnlineGold, modifier = Modifier.padding(9.dp).size(19.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 9.dp)) {
                            Text("گفت‌وگوهای اخیر", color = textColor, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            Text("پیام‌های خصوصی و ارتباط‌های تازه", color = mutedColor, fontSize = 9.sp)
                        }
                        Surface(color = if (lightTheme) Color(0xFFFFE9B5) else Color(0xFF493719), shape = RoundedCornerShape(11.dp)) {
                            Text("${chatThreads.size}", color = OnlineGold, fontWeight = FontWeight.Black, fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                    if (chatThreads.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            color = if (lightTheme) Color(0xFFFFFCF5) else panelColor,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, shellStroke)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.ChatBubbleOutline, null, tint = mutedColor, modifier = Modifier.size(29.dp))
                                Text("هنوز گفت‌وگوی خصوصی نداری", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 7.dp))
                                Text("نام کاربری یک بازیکن را جست‌وجو کن تا گفتگو را شروع کنی.", color = mutedColor,
                                    fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 3.dp))
                            }
                        }
                    } else {
                        chatThreads.forEach { thread ->
                            Surface(
                                color = if (lightTheme) Color.White else panelColor,
                                shape = RoundedCornerShape(19.dp),
                                border = BorderStroke(1.dp, mutedColor.copy(alpha = .20f)),
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().clickable {
                                        selectedChatUser = thread.optString("username")
                                        runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                                            val arr = fresh.optJSONArray("messages")
                                            directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                        }
                                    }.padding(13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = OnlineGold.copy(alpha = .16f),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, OnlineGold.copy(alpha = .28f))
                                    ) {
                                        Icon(Icons.Default.Person, null, tint = OnlineGold, modifier = Modifier.padding(12.dp).size(23.dp))
                                    }
                                    Column(Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(thread.optString("displayName", thread.optString("username")),
                                                color = textColor, fontWeight = FontWeight.Black, fontSize = 12.sp, maxLines = 1)
                                            if (thread.optBoolean("verified")) {
                                                Icon(Icons.Default.Verified, null, tint = Color(0xFFDAA72D),
                                                    modifier = Modifier.padding(start = 4.dp).size(14.dp))
                                            }
                                        }
                                        Text("@${thread.optString("username")}", color = mutedColor, fontSize = 9.sp)
                                        Text(thread.optString("lastMessage").ifBlank { "برای ادامه، وارد گفت‌وگو شو" },
                                            color = mutedColor, maxLines = 1, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                                    }
                                    Surface(color = accentSurface, shape = CircleShape) {
                                        Icon(Icons.Default.ChevronLeft, null, tint = OnlineGold, modifier = Modifier.padding(6.dp).size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "رویدادها" -> {
                val event = creatureEventData?.optJSONObject("event")
                val playerEvent = creatureEventData?.optJSONObject("profile")
                val levels = playerEvent?.optJSONObject("unitLevels")
                val eventEnabled = event?.optBoolean("enabled",true) ?: true
                val currency = playerEvent?.optInt("currency",0) ?: 0
                val currencyName = event?.optString("currencyName","جوهر") ?: "جوهر"
                val baseCost = event?.optInt("upgradeBaseCost",25) ?: 25
                val creatures=listOf(
                    Triple("guardian","🛡️","نگهبان فولادی"),
                    Triple("archer","🏹","کماندار"),
                    Triple("golem","🗿","غول سنگی"),
                    Triple("spark","⚡","جرقه"),
                    Triple("assassin","🗡️","آدمکش سایه"),
                    Triple("bomber","💣","بمب‌انداز")
                )
                Column(verticalArrangement=Arrangement.spacedBy(13.dp)) {
                    Surface(color=Color.Transparent,shape=RoundedCornerShape(24.dp),border=BorderStroke(1.dp,Color(0xFFFFD36B).copy(alpha=.55f)),modifier=Modifier.fillMaxWidth(),shadowElevation=16.dp) {
                        Column(Modifier.background(Brush.verticalGradient(listOf(Color(0xFF293F69),Color(0xFF172B49),Color(0xFF101A30)))).padding(16.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("ARENA • PARTY X",color=Color(0xFFFFD36B),fontSize=10.sp,fontWeight=FontWeight.Black,letterSpacing=1.5.sp)
                                    Text(event?.optString("title","نبرد موجودات") ?: "نبرد موجودات",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=4.dp))
                                    Text("فصل نبرد • ارتش خودت را بساز",color=Color(0xFFC8D6F1),fontSize=11.sp,modifier=Modifier.padding(top=3.dp))
                                }
                                Surface(color=if(eventEnabled) Color(0xFF1E684E) else Color(0xFF643B42),shape=RoundedCornerShape(20.dp)) {
                                    Text(if(eventEnabled) "● زنده" else "غیرفعال",color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=12.dp,vertical=8.dp))
                                }
                            }
                            // Two-lane arena preview; live battle state remains server-authoritative.
                            Surface(color=Color(0xFF0D2030),shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Color(0xFF7DA6C8).copy(alpha=.35f)),modifier=Modifier.fillMaxWidth().padding(top=14.dp)) {
                                Column(Modifier.padding(10.dp)) {
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Text("🏰",fontSize=25.sp)
                                        Spacer(Modifier.weight(1f))
                                        Text("میدان دو‌مسیره",color=Color(0xFFDCEBFF),fontSize=11.sp,fontWeight=FontWeight.Bold)
                                        Spacer(Modifier.weight(1f))
                                        Text("🏰",fontSize=25.sp)
                                    }
                                    for(lane in 0..1) {
                                        Row(Modifier.fillMaxWidth().padding(top=6.dp).height(25.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                                            Box(Modifier.weight(1f).height(2.dp).background(Color(0xFF5E9E9B)))
                                            Text(if(lane==0) "⚔️" else "🛡️",fontSize=14.sp,modifier=Modifier.padding(horizontal=9.dp))
                                            Box(Modifier.weight(1f).height(2.dp).background(Color(0xFFB77C74)))
                                        }
                                    }
                                    Text("پایگاه تو                                      پایگاه رقیب",color=Color(0xFF91A9C6),fontSize=9.sp,modifier=Modifier.fillMaxWidth().padding(top=5.dp),textAlign=TextAlign.Center)
                                }
                            }
                            Row(Modifier.fillMaxWidth().padding(top=13.dp),verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("موجودی رویداد",color=Color(0xFFC9D8F0),fontSize=10.sp)
                                    Text("$currency $currencyName",color=Color(0xFFFFD978),fontSize=23.sp,fontWeight=FontWeight.Black)
                                }
                                Column(horizontalAlignment=Alignment.End) {
                                    Text("ارتقای ارتش",color=Color(0xFFC9D8F0),fontSize=10.sp)
                                    Text("${creatures.count { (id,_,_) -> (levels?.optInt(id,1) ?: 1)>1 }} / 6",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Black)
                                }
                            }
                            Button(onClick=onStartEventGame,enabled=eventEnabled && !busy,modifier=Modifier.fillMaxWidth().padding(top=12.dp).height(50.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFFD36B),contentColor=Color(0xFF202A42))) {
                                Icon(Icons.Default.SportsEsports,null)
                                Text("  ورود به میدان نبرد",fontWeight=FontWeight.Black,fontSize=14.sp)
                            }
                        }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("کارت‌های ارتش",color=OnlineGold,fontSize=18.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f))
                        Text("۶ واحد قابل ارتقا",color=mutedColor,fontSize=10.sp)
                    }
                    creatures.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            pair.forEach { (id,emoji,name) ->
                                val level=levels?.optInt(id,1) ?: 1
                                val cost=baseCost*level
                                Surface(color=panelColor,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,if(level>=10) Color(0xFFFFD36B).copy(alpha=.65f) else Color(0xFF8A9FC4).copy(alpha=.24f)),modifier=Modifier.weight(1f),shadowElevation=9.dp) {
                                    Column(Modifier.background(Brush.verticalGradient(listOf(Color(0xFF263754),panelColor))).padding(11.dp)) {
                                        Row(verticalAlignment=Alignment.CenterVertically) {
                                            Text(emoji,fontSize=27.sp)
                                            Spacer(Modifier.weight(1f))
                                            Surface(color=Color(0xFF3B4964),shape=RoundedCornerShape(8.dp)) {
                                                Text("Lv.$level",color=Color(0xFFFFD978),fontSize=9.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(horizontal=7.dp,vertical=4.dp))
                                            }
                                        }
                                        Text(name,color=textColor,fontWeight=FontWeight.Bold,fontSize=12.sp,modifier=Modifier.padding(top=7.dp))
                                        Row(Modifier.fillMaxWidth().padding(top=7.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                                            repeat(5) { index -> Box(Modifier.weight(1f).height(4.dp).background(if(index < (level.coerceAtMost(5))) Color(0xFFFFC85A) else Color(0xFF53627A),RoundedCornerShape(4.dp))) }
                                        }
                                        Text("هزینه: $cost $currencyName",color=mutedColor,fontSize=9.sp,modifier=Modifier.padding(top=7.dp))
                                        Button(onClick={
                                            runRequest("/api/events/upgrade",JSONObject().put("unit",id)) { result ->
                                                creatureEventData=JSONObject(creatureEventData?.toString() ?: "{}").put("profile",result.optJSONObject("profile") ?: JSONObject())
                                                response="$name ارتقا یافت."
                                            }
                                        },enabled=eventEnabled && !busy && level<20 && currency>=cost,modifier=Modifier.fillMaxWidth().padding(top=6.dp),contentPadding=PaddingValues(horizontal=5.dp,vertical=4.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF5B451D),contentColor=Color.White)) {
                                            Text(if(level>=20) "حداکثر سطح" else "ارتقا",fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            if(pair.size==1) Spacer(Modifier.weight(1f))
                        }
                    }
                    Text("جوایز این رویداد با ارز اختصاصی خودش محاسبه می‌شوند و از سکه و جم اصلی جدا هستند.",color=mutedColor,fontSize=10.sp)
                }
            }
            "بازی عمومی" -> {
                val requiredPlayers = when(game) {
                    "مافیا" -> 5                    "دوز","چهار در یک خط","منچ","اونو","دار کلمات","اسم و فامیل","نقاشی و حدس" -> 2
                    else -> 2
                }
                val maxPlayers = when(game) {
                    "منچ","اونو" -> 4
                    "مافیا" -> 10
                    "دار کلمات" -> 6
                    "اسم و فامیل","نقاشی و حدس" -> 8
                    else -> 2
                }
                val startCountdownSeconds = if (game == "منچ") 6 else 2
                var queueSeconds by remember(game) { mutableIntStateOf(20) }
                var queueCount by remember(game) { mutableIntStateOf(1) }
                var countdown by remember(game) { mutableIntStateOf(0) }
                var queueFinished by remember(game) { mutableStateOf(false) }
                LaunchedEffect(page, game) {
                    if(page=="بازی عمومی") {
                        busy=true
                        queueFinished=false
                        countdown=0
                        response="در حال اتصال به صف..."
                        try {
                            val config=PartyXApi.request(context,"/api/config")
                            val waitSeconds=config.optInt("matchWaitSeconds",20).coerceIn(5,60)
                            queueSeconds=waitSeconds
                            var remaining=waitSeconds
                            var wasCounting=false
                            while(remaining>0 && !queueFinished) {
                                val result=PartyXApi.request(context,"/api/matchmaking/join",
                                    JSONObject().put("game",game).put("requiredPlayers",requiredPlayers).put("maxPlayers",maxPlayers).put("countdownSeconds",startCountdownSeconds))
                                serverConnected=true
                                queueCount=result.optInt("playerCount",1)
                                if(result.optBoolean("matched")) {
                                    queueFinished=true
                                    countdown=0
                                    response="بازیکنان آماده‌اند؛ بازی شروع می‌شود."
                                    onGameMatched(game,result.optString("matchId"))
                                    break
                                }
                                if(result.optBoolean("countdown")) {
                                    wasCounting=true
                                    countdown=result.optInt("countdownRemaining",startCountdownSeconds).coerceIn(1,startCountdownSeconds)
                                    response="بازیکنان پیدا شدند؛ شروع بازی تا $countdown..."
                                } else {
                                    if(wasCounting) {
                                        remaining=waitSeconds
                                        queueSeconds=waitSeconds
                                        wasCounting=false
                                    } else {
                                        remaining--
                                        queueSeconds=remaining
                                    }
                                    countdown=0
                                    response="در صف $queueCount از $maxPlayers جایگاه • شروع با $requiredPlayers نفر • $remaining ثانیه"
                                }
                                delay(1000)
                            }
                            if(!queueFinished) {
                                response="بازیکنی پیدا نشد؛ به صفحهٔ خانه برمی‌گردی."
                                delay(1200)
                                onGameMatched("", "")
                            }
                        } catch(_:Exception) {
                            serverConnected=false
                            response="اتصال به سرور برقرار نشد؛ سرور را روشن و آدرس را بررسی کن."
                        } finally { busy=false }
                    }
                }
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Public,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("صف بازی",color=OnlineGold,fontSize=22.sp,fontWeight=FontWeight.Black)
                }
                Text("بازی انتخاب‌شده: $game",color=textColor,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                Surface(color=panelColor,shape=RoundedCornerShape(20.dp),border=BorderStroke(1.5.dp,OnlineGold.copy(alpha=.48f)),modifier=Modifier.fillMaxWidth().padding(top=12.dp), shadowElevation = 13.dp) {
                    Column(Modifier.background(Brush.verticalGradient(if(lightTheme) listOf(Color(0xFFFFFEFA),Color(0xFFFFF3D5),Color(0xFFFFE6B0)) else listOf(Color(0xFF3B2D1A),Color(0xFF282116),Color(0xFF1D1912))),RoundedCornerShape(20.dp)).padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        if(countdown>0) {
                            Text("شروع بازی",color=mutedColor,fontSize=12.sp,fontWeight=FontWeight.Bold)
                            Text(countdown.toString(),color=OnlineGold,fontSize=60.sp,fontWeight=FontWeight.Black)
                        } else {
                            Text("زمان باقی‌مانده",color=mutedColor,fontSize=12.sp,fontWeight=FontWeight.Bold)
                            Text(queueSeconds.toString(),color=OnlineGold,fontSize=56.sp,fontWeight=FontWeight.Black)
                        }
                        Text("$queueCount از $maxPlayers جایگاه • حداقل $requiredPlayers نفر",color=textColor,fontWeight=FontWeight.Bold)
                        Text(response.ifBlank { "در حال پیدا کردن بازیکنان..." },color=mutedColor,fontSize=11.sp)
                        if(busy) LinearProgressIndicator(modifier=Modifier.fillMaxWidth().padding(top=12.dp),color=OnlineGold)
                    }
                }
                OutlinedButton(onClick={onOpenGuide(game)},modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                    Icon(Icons.Default.MenuBook,null)
                    Text(" راهنمای کامل $game")
                }
                Text(if (game == "منچ") "با رسیدن نفر دوم، شمارش معکوس ۶ ثانیه‌ای آغاز می‌شود و تا ۴ نفر می‌توانند وارد شوند." else "با رسیدن به حداقل نفرات، شمارش معکوس ۲ ثانیه‌ای آغاز می‌شود؛ ظرفیت این بازی $maxPlayers نفر است.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=8.dp))
            }
            "راهنمای بازی" -> {
                val guideTitle = game
                val guide = when(game) {
                    "دوز" -> listOf("هدف بازی: سه مهرهٔ خودت را در یک خط افقی، عمودی یا مورب قرار بده.","بازیکنان یکی‌درمیان خانه‌های خالی صفحهٔ ۳×۳ را انتخاب می‌کنند.","هر خانه فقط یک‌بار قابل انتخاب است؛ خانهٔ اشغال‌شده را نمی‌توان تغییر داد.","اگر هیچ‌کدام سه‌تایی نسازند و صفحه پر شود، بازی مساوی است.","نکته: هم‌زمان برای ساختن ردیف خودت و جلوگیری از ردیف حریف برنامه‌ریزی کن.")
                    "چهار در یک خط" -> listOf("هدف: چهار مهرهٔ هم‌رنگ را افقی، عمودی یا مورب کنار هم قرار بده.","در نوبت خود یک ستون را انتخاب کن؛ مهره در پایین‌ترین خانهٔ خالی آن ستون می‌نشیند.","ستون پرشده قابل انتخاب نیست.","اولین بازیکنی که چهار مهرهٔ پیوسته بسازد برنده است.","اگر صفحه پر شود و چهار مهره‌ای ساخته نشود، بازی مساوی است.")
                    "دار کلمات" -> listOf("یک کلمهٔ مخفی به شکل خانه‌های خالی نمایش داده می‌شود.","هر نوبت فقط یک حرف فارسی حدس بزن.","حروف درست در جای مناسب آشکار می‌شوند و حروف اشتباه از فرصت‌ها کم می‌کنند.","حرف تکراری قابل ثبت نیست.","با کامل کردن کلمه برنده می‌شوی؛ تمام شدن فرصت‌ها یعنی پایان دور.")
                    "اونو" -> listOf("هدف: زودتر از بقیه کارت‌های دستت را تمام کن.","در نوبت خود کارتی با رنگ یا عدد/نماد مشابه کارت روی زمین بازی کن.","کارت تغییر رنگ اجازه می‌دهد رنگ بعدی را انتخاب کنی.","کارت‌های ویژه می‌توانند نوبت نفر بعد را رد کنند، جهت را عوض کنند یا کارت اضافه بدهند.","وقتی با دو کارت در دست، یکی را بازی می‌کنی، اعلام اونو به‌صورت خودکار انجام می‌شود.","قوانین انباشتن کارت‌های +۲ و +۴ و چالش کارت +۴ در این نسخه پیاده‌سازی نشده‌اند.")
                    "اسم و فامیل" -> listOf("در هر دور یک حرف برای همهٔ بازیکنان تعیین می‌شود.","برای هر موضوع پاسخ بنویس که با همان حرف شروع شود.","موضوع‌های این نسخه: نام، نام خانوادگی، شهر، کشور، غذا و حیوان.","دو ربات پاسخ‌ها را از نظر حرف آغازین و واژه‌نامهٔ داخلی بررسی می‌کنند.","پاسخ معتبر ۱ امتیاز دارد؛ اگر دست‌کم یک نفر آن موضوع را خالی گذاشته باشد، پاسخ معتبر تو ۲ امتیاز می‌گیرد.","پاسخ ردشده را می‌توانی برای بررسی مدیر سرور گزارش کنی.","پس از ثبت همهٔ بازیکنان، پاسخ‌های همه و امتیاز نهایی نمایش داده می‌شود.")
                    "منچ" -> listOf("هدف کلی منچ رساندن مهره‌ها به خانهٔ پایانی خودت است.","از تاس برای تعیین تعداد خانه‌های حرکت استفاده می‌شود.","در قوانین رایج، برای خارج کردن مهره از خانهٔ شروع معمولاً باید ۶ بیاوری.","مهره‌ها طبق مسیر صفحه حرکت می‌کنند و برخورد با مهرهٔ حریف ممکن است آن را به خانهٔ شروع برگرداند.","توجه: منطق آنلاین کامل منچ هنوز در این نسخه آماده نشده است.")
                    "مافیا" -> listOf("بازیکنان به دو گروه اصلی شهروندان و مافیا تقسیم می‌شوند.","در شب، نقش‌های دارای توانایی مخفیانه عمل می‌کنند؛ در روز همه گفت‌وگو می‌کنند.","شهروندان با تحلیل رفتار و اطلاعات به دنبال شناسایی مافیا هستند.","با رأی‌گیری بازیکنان دربارهٔ حذف یک نفر تصمیم می‌گیرند.","توجه: نقش‌دهی، فازهای شب و روز و رأی‌گیری آنلاین کامل هنوز در این نسخه پیاده‌سازی نشده‌اند.")
                    "نقاشی و حدس" -> listOf("یک بازیکن باید مفهوم انتخاب‌شده را با نقاشی نشان دهد.","نوشتن خود کلمه یا گفتن مستقیم پاسخ، راهنمایی محسوب نمی‌شود.","بقیهٔ بازیکنان حدس خود را ارسال می‌کنند.","نقاش و حدس‌زننده‌ها طبق قوانین دور امتیاز می‌گیرند.","توجه: ابزار نقاشی و همگام‌سازی حدس‌ها هنوز در نسخهٔ آنلاین کامل نشده است.")
                    else -> listOf("هدف و قوانین بازی در این صفحه نمایش داده می‌شود.","برای شروع، به صفحهٔ خانه برگرد و بازی موردنظر را انتخاب کن.")
                }
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("راهنمای کامل $guideTitle",color=OnlineGold,fontSize=20.sp,fontWeight=FontWeight.Black)
                }
                guide.forEachIndexed { index, item ->
                    Surface(color=panelColor,shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.20f)),modifier=Modifier.fillMaxWidth().padding(top=8.dp), shadowElevation = 5.dp) {
                        Row(Modifier.padding(12.dp),verticalAlignment=Alignment.Top) {
                            Text((index+1).toString()+".",color=OnlineGold,fontWeight=FontWeight.Black)
                            Text(item,color=textColor,fontSize=12.sp,modifier=Modifier.padding(start=8.dp))
                        }
                    }
                }
                OutlinedButton(onClick={onOpenGuide("")},modifier=Modifier.fillMaxWidth().padding(top=12.dp)) { Text("بازگشت به خانه") }
            }
            "کد جایزه" -> {
                Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.CardGiftcard, null, tint=OnlineGold, modifier=Modifier.size(25.dp)); Spacer(Modifier.width(7.dp)); Text("کد جایزه", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black) }
                OutlinedTextField(value=code,onValueChange={code=it},label={Text("کد جایزه")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    runRequest("/api/redeem", JSONObject().put("code", code)) { result ->
                        val updatedProfile = result.optJSONObject("profile")
                        if (updatedProfile != null) {
                            profile = updatedProfile
                            onProfileUpdated(updatedProfile)
                        } else {
                            runRequest("/api/profile") { fresh -> profile = fresh; onProfileUpdated(fresh) }
                        }
                        response = "${result.optInt("coinsAwarded")} سکه به حسابت اضافه شد."
                        code = ""
                    }
                }, enabled=!busy && code.isNotBlank(), modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text(if(busy) "در حال بررسی..." else "ثبت کد") }
            }
            "اتاق خصوصی" -> {
                if (privateRoomActive && privateRoomData != null) {
                    val room = privateRoomData!!
                    val players = room.optJSONArray("players") ?: org.json.JSONArray()
                    val readyPlayers = room.optJSONArray("ready") ?: org.json.JSONArray()
                    val hostName = room.optString("host")
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = Color(0xFF342A18), shape = RoundedCornerShape(22.dp), border = BorderStroke(1.dp, Color(0xFFFFC857).copy(alpha=.45f)), modifier = Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                            Column(Modifier.padding(17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.MeetingRoom, null, tint = Color(0xFFFFC857), modifier = Modifier.size(34.dp))
                                Text("لابی اتاق خصوصی", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(top=7.dp))
                                Text("بازی: ${room.optString("game", game)}", color = Color(0xFFC6AD78), fontSize = 12.sp)
                                Text(code, color = Color(0xFFFFC857), fontSize = 30.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical=7.dp))
                                OutlinedButton(onClick={ clipboard.setText(AnnotatedString(code)); response="کد دعوت کپی شد." }) {
                                    Icon(Icons.Default.ContentCopy,null); Text("  کپی کد دعوت")
                                }
                            }
                        }
                        Surface(color=panelColor,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.25f)),modifier=Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                            Column(Modifier.padding(14.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Text("بازیکنان اتاق",color=textColor,fontWeight=FontWeight.Bold,fontSize=15.sp,modifier=Modifier.weight(1f))
                                    Text("${players.length()} نفر",color=OnlineGold,fontSize=11.sp)
                                }
                                Spacer(Modifier.height(8.dp))
                                for (i in 0 until players.length()) {
                                    val playerName=players.optString(i)
                                    val ready=(0 until readyPlayers.length()).any { readyPlayers.optString(it)==playerName }
                                    Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Surface(color=OnlineGold.copy(alpha=.13f),shape=CircleShape, shadowElevation = 5.dp) {
                                            Icon(Icons.Default.Person,null,tint=OnlineGold,modifier=Modifier.padding(8.dp).size(18.dp))
                                        }
                                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                                            Text(playerName,color=textColor,fontWeight=FontWeight.SemiBold,fontSize=12.sp)
                                            Text(if(playerName==hostName) "میزبان" else "بازیکن",color=mutedColor,fontSize=10.sp)
                                        }
                                        Text(if(ready) "آماده" else "در انتظار",color=if(ready) Color(0xFF55D99A) else mutedColor,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    }
                                    if(i < players.length()-1) Divider(color=mutedColor.copy(alpha=.15f))
                                }
                                Text("وضعیت آمادگی هر بازیکن به‌صورت خودکار به‌روز می‌شود.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=7.dp))
                            }
                        }
                        Button(onClick={
                            runRequest("/api/rooms/ready",JSONObject().put("code",code).put("ready",!privateRoomReady)) { result ->
                                privateRoomData=result
                                privateRoomReady=!privateRoomReady
                            }
                        },enabled=!busy,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=if(privateRoomReady) Color(0xFF43516B) else Color(0xFF167D83))) {
                            Icon(if(privateRoomReady) Icons.Default.HourglassEmpty else Icons.Default.CheckCircle,null)
                            Text(if(privateRoomReady) "  لغو آمادگی" else "  من آماده‌ام")
                        }
                        val allReady = players.length() >= (if (room.optString("game") == "مافیا") 5 else 2) &&
                            (0 until players.length()).all { playerIndex ->
                                (0 until readyPlayers.length()).any { readyPlayers.optString(it) == players.optString(playerIndex) }
                            }
                        if (username == hostName) {
                            Button(
                                onClick = {
                                    runRequest("/api/rooms/start", JSONObject().put("code", code)) { result ->
                                        if (result.optBoolean("success") && result.optString("matchId").isNotBlank()) {
                                            privateRoomActive = false
                                            onGameMatched(result.optString("game"), result.optString("matchId"))
                                        }
                                    }
                                },
                                enabled = !busy && allReady,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6754C8))
                            ) {
                                Icon(Icons.Default.PlayArrow, null)
                                Text(if (allReady) "  شروع بازی" else "  منتظر آمادگی همه بازیکنان")
                            }
                        } else {
                            Text("برای شروع بازی، منتظر میزبان بمان.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                        OutlinedButton(onClick={
                            runRequest("/api/rooms/leave",JSONObject().put("code",code)) {
                                privateRoomActive=false
                                privateRoomReady=false
                                privateRoomData=null
                                code=""
                                response="از اتاق خارج شدی."
                            }
                        },enabled=!busy,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.ExitToApp,null); Text("  خروج از اتاق")
                        }
                    }
                } else {
                val privateGames = listOf("مافیا", "دوز", "منچ", "UNO", "اسم و فامیل", "چهار در یک خط", "دار کلمات", "نقاشی و حدس")
                var roomMode by remember { mutableStateOf("ساخت اتاق") }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFC857).copy(alpha = .30f)),
                        modifier = Modifier.fillMaxWidth()
                    , shadowElevation = 5.dp) {
                        Row(
                            Modifier.background(Brush.linearGradient(listOf(Color(0xFF193A58), Color(0xFF202448), Color(0xFF282116))))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = Color(0xFFFFC857).copy(alpha = .13f), shape = RoundedCornerShape(16.dp), shadowElevation = 5.dp) {
                                Icon(Icons.Default.MeetingRoom, null, tint = Color(0xFFFFC857), modifier = Modifier.padding(13.dp).size(31.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text("اتاق خصوصی دوستان", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                Text("اتاق بساز، کد را بفرست و با دوستانت بازی کن.", color = Color(0xFFC6AD78), fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF211A0F), RoundedCornerShape(15.dp)).padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        listOf("ساخت اتاق", "ورود با کد").forEach { tab ->
                            val active = roomMode == tab
                            Surface(
                                color = if (active) Color(0xFF263D5D) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).clickable { roomMode = tab }
                            , shadowElevation = 5.dp) {
                                Row(Modifier.padding(vertical = 11.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (tab == "ساخت اتاق") Icons.Default.AddCircle else Icons.Default.VpnKey, null, tint = if (active) Color(0xFFFFC857) else mutedColor, modifier = Modifier.size(17.dp))
                                    Text(tab, color = if (active) Color.White else mutedColor, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.padding(start = 6.dp))
                                }
                            }
                        }
                    }
                    if (roomMode == "ساخت اتاق") {
                        Surface(
                            color = panelColor,
                            shape = RoundedCornerShape(19.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFC857).copy(alpha = .24f)),
                            modifier = Modifier.fillMaxWidth()
                        , shadowElevation = 5.dp) {
                            Column(Modifier.padding(15.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.SportsEsports, null, tint = Color(0xFFFFC857), modifier = Modifier.size(21.dp))
                                    Text("  انتخاب بازی", color = textColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Text("بازی اتاقت را مشخص کن؛ بعد کد دعوت ساخته می‌شود.", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp, bottom = 11.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    privateGames.chunked(2).forEach { pair ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                            pair.forEach { option ->
                                                val chosen = game == option
                                                Surface(
                                                    color = if (chosen) Color(0xFF25445E) else Color(0xFF1B2942),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, if (chosen) Color(0xFFFFC857) else Color(0xFF34435D)),
                                                    modifier = Modifier.weight(1f).clickable { game = option }
                                                , shadowElevation = 5.dp) {
                                                    Row(Modifier.padding(horizontal = 9.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                        if (chosen) Icon(Icons.Default.CheckCircle, null, tint = Color(0xFFFFC857), modifier = Modifier.size(14.dp).padding(end = 2.dp))
                                                        Text(option, color = if (chosen) Color.White else mutedColor, fontSize = 11.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium)
                                                    }
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        runRequest("/api/rooms/create", JSONObject().put("game", game)) { result ->
                                            code = result.optString("code")
                                            privateRoomData = result
                                            privateRoomActive = true
                                            privateRoomReady = false
                                            response = "اتاق ساخته شد. کد دعوت را برای دوستانت بفرست."
                                        }
                                    },
                                    enabled = !busy && game.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().padding(top = 13.dp),
                                    shape = RoundedCornerShape(13.dp)
                                ) {
                                    Icon(Icons.Default.Add, null)
                                    Text("  ساخت اتاق برای ${game}")
                                }
                            }
                        }
                        if (code.length == 6) {
                            Surface(
                                color = Color(0xFF342A18),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, Color(0xFFFFC857).copy(alpha = .45f)),
                                modifier = Modifier.fillMaxWidth()
                            , shadowElevation = 5.dp) {
                                Column(Modifier.padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("کد دعوت اتاق تو", color = mutedColor, fontSize = 11.sp)
                                    Text(code, color = Color(0xFFFFC857), fontSize = 31.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical = 7.dp))
                                    OutlinedButton(
                                        onClick = { clipboard.setText(AnnotatedString(code)); response = "کد اتاق کپی شد." },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp))
                                        Text("  کپی کد دعوت")
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = panelColor,
                            shape = RoundedCornerShape(19.dp),
                            border = BorderStroke(1.dp, Color(0xFFE0A52E).copy(alpha = .28f)),
                            modifier = Modifier.fillMaxWidth()
                        , shadowElevation = 5.dp) {                            Column(Modifier.padding(15.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VpnKey, null, tint = Color(0xFFFFE2A0), modifier = Modifier.size(21.dp))
                                    Text("  ورود به اتاق دوستت", color = textColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Text("کد شش‌رقمی را از میزبان بگیر و اینجا وارد کن.", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it.filter(Char::isDigit).take(6) },
                                    label = { Text("کد ۶ رقمی اتاق") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(13.dp)
                                )
                                Text("${code.length} از ۶ رقم", color = mutedColor, fontSize = 10.sp, modifier = Modifier.align(Alignment.End).padding(top = 4.dp))
                                Button(
                                    onClick = {
                                        runRequest("/api/rooms/join", JSONObject().put("code", code)) { result ->
                                            code = result.optString("code")
                                            privateRoomData = result
                                            privateRoomActive = true
                                            val readyList = result.optJSONArray("ready") ?: org.json.JSONArray()
                                            privateRoomReady = (0 until readyList.length()).any { readyList.optString(it) == username }
                                            response = "وارد اتاق ${result.optString("code")} شدی. بازی: ${result.optString("game")}"
                                        }
                                    },
                                    enabled = !busy && code.length == 6,
                                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                    shape = RoundedCornerShape(13.dp)
                                ) {
                                    Icon(Icons.Default.Login, null)
                                    Text("  ورود به اتاق")
                                }
                            }
                        }
                    }
                    Surface(
                        color = Color(0xFF142B36),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    , shadowElevation = 5.dp) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = Color(0xFF75D9C2), modifier = Modifier.size(18.dp))
                            Text("اتاق خصوصی فقط با کد دعوت قابل دسترسی است؛ بازی خصوصی روی سکه و جام رتبه‌بندی تأثیری ندارد.", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
                }
            }
            "ماموریت‌ها" -> {
                Surface(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    color = Color.Transparent,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .55f)),
                    shadowElevation = 9.dp
                ) {
                    Row(
                        Modifier.background(
                            if (lightTheme) Brush.linearGradient(listOf(Color(0xFFFFE9A8), Color(0xFFFFF8E9)))
                            else Brush.linearGradient(listOf(Color(0xFF493719), Color(0xFF211A10))),
                            RoundedCornerShape(24.dp)
                        ).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = OnlineGold.copy(alpha = .2f), shape = RoundedCornerShape(15.dp)) {
                            Icon(Icons.Default.Flag, null, tint = OnlineGold, modifier = Modifier.padding(12.dp).size(25.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text("ماموریت‌های روزانه", color = textColor, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            Text("هر روز بازی کن، پیشرفت کن و سکه بگیر", color = mutedColor, fontSize = 10.sp)
                        }
                        Surface(color = OnlineGold.copy(alpha = .16f), shape = RoundedCornerShape(10.dp)) {
                            Text("روزانه", color = OnlineGold, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top=18.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text("ماموریت‌های روزانه",color=textColor,fontWeight=FontWeight.Black,fontSize=18.sp); Text("بازی کن، پیشرفت کن و سکه بگیر",color=mutedColor,fontSize=10.sp) }
                                    Surface(color=OnlineGold.copy(alpha=.15f),shape=RoundedCornerShape(9.dp)) { Text("تا ۵۰ سکه",color=OnlineGold,fontWeight=FontWeight.Black,fontSize=10.sp,modifier=Modifier.padding(horizontal=9.dp,vertical=6.dp)) }
                                }
                                dailyMissions.forEach { mission ->
                                    val progress=mission.optInt("progress").coerceAtLeast(0)
                                    val target=mission.optInt("target",1).coerceAtLeast(1)
                                    val completed=mission.optBoolean("completed")
                                    val claimed=mission.optBoolean("claimed")
                                    val fraction=(progress.toFloat()/target.toFloat()).coerceIn(0f,1f)
                                    val icon=when(mission.optString("id")) { "win_one" -> Icons.Default.EmojiEvents; "play_three" -> Icons.Default.LocalFireDepartment; else -> Icons.Default.SportsEsports }
                                    Surface(Modifier.fillMaxWidth().padding(vertical=4.dp),color=if(lightTheme) Color(0xFFFFFCF5) else panelColor,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,if(completed&&!claimed) OnlineGold.copy(alpha=.65f) else mutedColor.copy(alpha=.17f))) {
                                        Column(Modifier.padding(12.dp)) {
                                            Row(verticalAlignment=Alignment.CenterVertically) {
                                                Surface(color=OnlineGold.copy(alpha=.14f),shape=RoundedCornerShape(12.dp)) { Icon(icon,null,tint=OnlineGold,modifier=Modifier.padding(9.dp).size(21.dp)) }
                                                Column(Modifier.weight(1f).padding(horizontal=10.dp)) { Text(mission.optString("title"),color=textColor,fontWeight=FontWeight.Black,fontSize=12.sp); Text(mission.optString("description"),color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=2.dp)) }
                                                Column(horizontalAlignment=Alignment.End) { Text("🪙 "+mission.optInt("reward"),color=OnlineGold,fontWeight=FontWeight.Black,fontSize=13.sp); Text("جایزه",color=mutedColor,fontSize=9.sp) }
                                            }
                                            Row(Modifier.fillMaxWidth().padding(top=11.dp),verticalAlignment=Alignment.CenterVertically) {
                                                LinearProgressIndicator(progress={fraction},modifier=Modifier.weight(1f).height(7.dp),color=if(completed) Color(0xFF54C98A) else OnlineGold,trackColor=mutedColor.copy(alpha=.2f))
                                                Text("$progress / $target",color=mutedColor,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(start=9.dp))
                                            }
                                            Row(Modifier.fillMaxWidth().padding(top=8.dp),verticalAlignment=Alignment.CenterVertically) {
                                                Text(when { claimed -> "جایزه به حسابت اضافه شده"; completed -> "ماموریت کامل شد؛ جایزه‌ات آماده است"; else -> "ادامه بده تا جایزه آزاد شود" },color=if(claimed) Color(0xFF54C98A) else mutedColor,fontSize=9.sp,modifier=Modifier.weight(1f))
                                                if(!claimed) Button(onClick={runRequest("/api/missions/claim",JSONObject().put("missionId",mission.optString("id"))){result->
                                                    profile=result.optJSONObject("profile")?:profile
                                                    result.optJSONObject("battlePass")?.let { battlePassData=it }
                                                    dailyMissions=dailyMissions.map{current->if(current.optString("id")==mission.optString("id"))JSONObject(current.toString()).put("claimed",true) else current}
                                                    response="جایزه "+result.optInt("reward")+" سکه‌ای مأموریت دریافت شد."
                                                }},modifier=Modifier.partyXPressFeedback(),enabled=completed&&!busy,colors=ButtonDefaults.buttonColors(containerColor=if(completed) OnlineGold else mutedColor.copy(alpha=.2f),contentColor=Color(0xFF2D2416)),contentPadding=PaddingValues(horizontal=12.dp,vertical=5.dp),shape=RoundedCornerShape(9.dp)) { Text(if(completed) "دریافت جایزه" else "قفل",fontSize=9.sp,fontWeight=FontWeight.Black) }
                                            }
                                        }
                                    }
                                }
            }
            "تنظیمات" -> {
                Surface(
                    color = if (lightTheme) Color.White else panelColor,
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = if (lightTheme) .48f else .34f)),
                    shadowElevation = 11.dp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)
                ) {
                    Row(
                        Modifier.background(
                            if (lightTheme) Brush.horizontalGradient(listOf(Color(0xFFFFFCF4), Color(0xFFFFF1CC)))
                            else Brush.horizontalGradient(listOf(Color(0xFF211A10), Color(0xFF3A2B17)))
                        ).padding(horizontal = 17.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = OnlineGold.copy(alpha = .18f), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.Tune, null, tint = OnlineGold, modifier = Modifier.padding(10.dp).size(23.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text("تنظیمات برنامه", color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Text("مدیریت ظاهر، اتصال و امنیت حساب", color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        Surface(
                            color = if (serverConnected) Color(0xFF1F7D4A).copy(alpha = .13f) else accentSurface,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (serverConnected) Color(0xFF55B982).copy(alpha = .45f) else mutedColor.copy(alpha = .22f))
                        ) {
                            Row(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(6.dp).background(if (serverConnected) Color(0xFF27945A) else mutedColor, CircleShape))
                                Text(if (serverConnected) "متصل" else "آفلاین", color = if (serverConnected) Color(0xFF27945A) else mutedColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                            }
                        }
                    }
                }
                val settingsCategories = listOf(
                    Triple("همه", Icons.Default.Dashboard, "نمای کلی"),
                    Triple("اتصال", Icons.Default.Wifi, "سرور و نسخه"),
                    Triple("ظاهر و صدا", Icons.Default.Palette, "تم و صدا"),
                    Triple("عملکرد", Icons.Default.Tune, "سرعت و مصرف"),
                    Triple("امنیت", Icons.Default.Security, "حفاظت حساب")
                )
                Column(
                    Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    settingsCategories.chunked(2).forEach { categoryRow ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            categoryRow.forEach { (label, icon, description) ->
                                val selected = settingsCategory == label
                                Surface(
                                    onClick = { settingsCategory = label },
                                    modifier = Modifier.weight(1f).height(82.dp).partyXPressFeedback(),
                                    color = if (selected) {
                                        if (lightTheme) Color(0xFFFFE7A8) else Color(0xFF493719)
                                    } else if (lightTheme) Color.White else panelColor,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        if (selected) 1.8.dp else 1.dp,
                                        if (selected) OnlineGold else shellStroke
                                    ),
                                    shadowElevation = if (selected) 7.dp else 2.dp
                                ) {
                                    Row(
                                        Modifier.fillMaxSize().padding(horizontal = 11.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = OnlineGold.copy(alpha = if (selected) .28f else .13f),
                                            shape = RoundedCornerShape(13.dp)
                                        ) {
                                            Icon(
                                                icon,
                                                null,
                                                tint = if (selected) {
                                                    if (lightTheme) Color(0xFF80520E) else OnlineGold
                                                } else mutedColor,
                                                modifier = Modifier.padding(9.dp).size(21.dp)
                                            )
                                        }
                                        Column(
                                            Modifier.weight(1f).padding(start = 9.dp),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                label,
                                                color = textColor,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                description,
                                                color = mutedColor,
                                                fontSize = 8.sp,
                                                maxLines = 1,
                                                modifier = Modifier.padding(top = 3.dp)
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                null,
                                                tint = OnlineGold,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (categoryRow.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                val settingsHint = when (settingsCategory) {
                    "اتصال" -> "آدرس سرور، وضعیت ارتباط و نسخه نصب‌شده را مدیریت کن."
                    "ظاهر و صدا" -> "تم روز و شب، موسیقی، افکت‌ها و انیمیشن‌ها را تنظیم کن."
                    "عملکرد" -> "مصرف اینترنت، باتری و سرعت به‌روزرسانی بازی را کنترل کن."
                    "امنیت" -> "کد بازیابی و ورود دومرحله‌ای حساب را مدیریت کن."
                    else -> "همه تنظیمات مهم برنامه را از یک مرکز کنترل کن."
                }
                Surface(
                    Modifier.fillMaxWidth().padding(bottom = 9.dp),
                    color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF2A241A),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .28f))
                ) {
                    Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TipsAndUpdates, null, tint = OnlineGold, modifier = Modifier.size(19.dp))
                        Text(settingsHint, color = mutedColor, fontSize = 10.sp, modifier = Modifier.padding(start = 9.dp))
                    }
                }
                if(settingsCategory=="همه" || settingsCategory=="اتصال") {
                Surface(
                    color=if(lightTheme) Color.White else panelColor,
                    shape=RoundedCornerShape(17.dp),
                    border=BorderStroke(1.dp,OnlineGold.copy(alpha=.42f)),
                    shadowElevation=12.dp,
                    modifier=Modifier.fillMaxWidth().padding(bottom=11.dp)
                ) {
                    Row(
                        Modifier.background(if(lightTheme) Brush.horizontalGradient(listOf(Color(0xFFFFFCF5),Color(0xFFFFF1D1),Color(0xFFFFF1D1))) else Brush.horizontalGradient(listOf(Color(0xFF342A18),Color(0xFF342A18),Color(0xFF493719))))
                            .padding(horizontal=14.dp,vertical=13.dp),
                        verticalAlignment=Alignment.CenterVertically
                    ) {
                        Surface(color=OnlineGold.copy(alpha=.16f),shape=RoundedCornerShape(13.dp)) {
                            Icon(Icons.Default.Info,null,tint=OnlineGold,modifier=Modifier.padding(10.dp).size(22.dp))
                        }
                        Column(Modifier.weight(1f).padding(start=11.dp)) {
                            Text("نسخه برنامه",color=textColor,fontWeight=FontWeight.Bold,fontSize=13.sp)
                            Text("نسخه ${BuildConfig.VERSION_NAME}",color=OnlineGold,fontWeight=FontWeight.Black,fontSize=17.sp)
                            Text("کد نسخه: ${BuildConfig.VERSION_CODE}",color=mutedColor,fontSize=10.sp)
                        }
                        Surface(color=Color(0xFF55D99A).copy(alpha=.13f),shape=RoundedCornerShape(50.dp)) {
                            Text("نصب‌شده",color=Color(0xFF72D7A5),fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=10.dp,vertical=6.dp))
                        }
                    }
                }
                Surface(color=if(lightTheme) Color.White else Color.Transparent, shape=RoundedCornerShape(16.dp), border=BorderStroke(1.dp,OnlineGold.copy(alpha=.58f)), shadowElevation = 14.dp, modifier=Modifier.fillMaxWidth().graphicsLayer { rotationX=1.2f; cameraDistance=22f*density }) {
                Column(Modifier.fillMaxWidth().background(if(lightTheme) Brush.verticalGradient(listOf(Color.White,Color(0xFFFFF8E8),Color(0xFFFFF1D1))) else Brush.verticalGradient(listOf(Color(0xFF211A0F),Color(0xFF342A18),Color(0xFF282116))),RoundedCornerShape(16.dp)).padding(16.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Dns,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("اتصال به سرور و حساب", color=textColor, fontSize=22.sp, fontWeight=FontWeight.Black)
                }
                Text("حساب: $username", color=textColor, modifier=Modifier.fillMaxWidth().padding(top=5.dp))
                OutlinedButton(onClick=onOpenUpdates,modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Icon(Icons.Default.SystemUpdate,null); Text("  بررسی و دریافت آپدیت بازی") }
                Surface(color=if(serverConnected) { if(lightTheme) Color(0xFFEAF8EF) else Color(0xFF493719) } else if(lightTheme) Color(0xFFFFF8E8) else panelColor,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,if(serverConnected) Color(0xFF55D99A) else mutedColor.copy(alpha=.35f)),shadowElevation=7.dp,modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                    Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Icon(if(serverConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,null,tint=if(serverConnected) Color(0xFF55D99A) else mutedColor)
                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                            Text(if(serverConnected) "اتصال برقرار است" else "سرور هنوز آزمایش نشده",color=textColor,fontWeight=FontWeight.Bold)
                            Text(if(serverConnected) "بازی به API برنامه PARTY X SERVER وصل است." else "برای بازی آنلاین، سرور را روشن و اتصال را آزمایش کن.",color=mutedColor,fontSize=10.sp)
                        }
                    }
                }
                Text("آدرس فعال فعلی",color=textColor,fontWeight=FontWeight.Bold,fontSize=12.sp,modifier=Modifier.padding(top=10.dp))
                OutlinedTextField(value=serverUrl,onValueChange={serverUrl=it},label={Text("آدرس سرور")},placeholder={Text("http://127.0.0.1:8787")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=6.dp))
                Button(onClick={
                    PartyXApi.saveServer(context, serverUrl)
                    runRequest("/api/profile") { profile=it; serverConnected=true; response="اتصال برقرار شد؛ این آدرس به‌عنوان آدرس فعال انتخاب شد." }
                }, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) {
                    Icon(Icons.Default.WifiTethering,null,modifier=Modifier.size(18.dp))
                    Text("  ذخیره و آزمایش آدرس فعال")
                }
                Divider(Modifier.padding(vertical=12.dp),color=mutedColor.copy(alpha=.25f))
                Surface(
                    onClick = { showEndpointManager = !showEndpointManager },
                    color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF2A241A),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .28f)),
                    modifier = Modifier.fillMaxWidth().animateContentSize()
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dns, null, tint = OnlineGold, modifier = Modifier.size(19.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                            Text("مدیریت چند آدرس سرور", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(if (showEndpointManager) "فهرست آدرس‌ها باز است" else "آدرس‌های جایگزین و شخصی", color = mutedColor, fontSize = 9.sp)
                        }
                        Icon(if (showEndpointManager) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = OnlineGold)
                    }
                }
                if (showEndpointManager) {
                Text("برنامه ابتدا آدرس فعال را امتحان می‌کند. تا وقتی پاسخ‌گو باشد جابه‌جا نمی‌شود؛ اگر از دسترس خارج شود، آدرس بعدی را امتحان می‌کند.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=8.dp,bottom=8.dp))
                OutlinedTextField(value=endpointInput,onValueChange={endpointInput=it},label={Text("آدرس شخصی جدید")},placeholder={Text("http://192.168.1.10:8787")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    if(PartyXApi.addPersonalEndpoint(context,endpointInput)) {
                        endpointInput=""
                        endpointRefresh++
                        response="آدرس شخصی اضافه شد."
                    } else response="آدرس معتبر نیست؛ باید با http:// یا https:// شروع شود."
                },enabled=endpointInput.isNotBlank(),modifier=Modifier.fillMaxWidth().padding(top=6.dp)) {
                    Icon(Icons.Default.Add,null); Text("  افزودن آدرس شخصی")
                }
                val allEndpoints=remember(endpointRefresh,serverUrl) { (listOf(PartyXApi.server(context))+PartyXApi.officialEndpoints(context)+PartyXApi.personalEndpoints(context)).distinct() }
                allEndpoints.forEach { endpoint ->
                    val isCurrent=PartyXApi.server(context)==endpoint
                    val isBlocked=endpoint in blockedEndpointState
                    val tested=endpointStatuses[endpoint]
                    Surface(color=if(lightTheme) Color(0xFFFFFCF5) else panelColor,shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,if(isCurrent) Color(0xFFFFC857) else mutedColor.copy(alpha=.25f)),shadowElevation=6.dp,modifier=Modifier.fillMaxWidth().padding(top=7.dp)) {
                        Column(Modifier.padding(10.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(endpoint,color=textColor,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    val statusLabel=when {
                                        isBlocked -> "اتصال به این IP توسط کاربر متوقف شده"
                                        isCurrent -> "متصل / آدرس فعال"
                                        tested==true -> "آماده اتصال"
                                        tested==false -> "غیرقابل‌دسترس"
                                        else -> "بررسی‌نشده"
                                    }
                                    val statusColor=when {
                                        isBlocked -> Color(0xFFEF9A9A)
                                        isCurrent || tested==true -> Color(0xFFFFC857)
                                        tested==false -> Color(0xFFE57373)
                                        else -> mutedColor
                                    }
                                    Text(statusLabel,color=statusColor,fontSize=10.sp,modifier=Modifier.padding(top=3.dp))
                                }
                                TextButton(
                                    onClick={
                                        scope.launch {
                                            val reachable=PartyXApi.probeEndpoint(endpoint)
                                            endpointStatuses=endpointStatuses + (endpoint to reachable)
                                            if(reachable && !isBlocked) {
                                                PartyXApi.saveServer(context,endpoint)
                                                serverUrl=endpoint
                                                runRequest("/api/profile") { profile=it; serverConnected=true; response="اتصال با این IP برقرار شد و به‌عنوان سرور فعال انتخاب شد." }
                                            } else {
                                                response=if(isBlocked) "ابتدا این IP را فعال کن." else "این IP در دسترس نیست؛ آدرس دیگری را انتخاب کن."
                                            }
                                        }
                                    },
                                    enabled=!isCurrent && !isBlocked
                                ) { Text(if(isCurrent) "فعال" else "انتخاب",color=if(isCurrent) Color(0xFFFFC857) else OnlineGold,fontSize=10.sp) }
                                TextButton(onClick={
                                    val next=!isBlocked
                                    PartyXApi.setEndpointBlocked(context,endpoint,next)
                                    blockedEndpointState=PartyXApi.blockedEndpoints(context)
                                    endpointRefresh++
                                    if(next && isCurrent) serverUrl=PartyXApi.server(context)
                                }) { Text(if(isBlocked) "فعال‌سازی" else "وصل نشو",color=if(isBlocked) Color(0xFFFFC857) else Color(0xFFE57373),fontSize=10.sp) }
                                if(endpoint in PartyXApi.personalEndpoints(context)) {
                                    TextButton(onClick={
                                        PartyXApi.removePersonalEndpoint(context,endpoint)
                                        endpointRefresh++
                                        serverUrl=PartyXApi.server(context)
                                    }) { Text("حذف",color=mutedColor,fontSize=10.sp) }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(onClick={
                    scope.launch {
                        val results=mutableMapOf<String,Boolean?>()
                        allEndpoints.forEach { endpoint -> results[endpoint]=if(endpoint in blockedEndpointState) null else PartyXApi.probeEndpoint(endpoint) }
                        endpointStatuses=results
                        val available=results.entries.firstOrNull { it.value==true }?.key
                        if(available!=null && PartyXApi.server(context)!=available) {
                            PartyXApi.saveServer(context,available)
                            serverUrl=available
                        }
                        response=if(available!=null) "بررسی تمام شد؛ یک آدرس فعال پیدا شد." else "هیچ آدرس قابل‌دسترسی پیدا نشد."
                    }
                },modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Icon(Icons.Default.Refresh,null); Text("  بررسی وضعیت همه آدرس‌ها") }
                Text("آدرس‌هایی که گزینه «وصل نشو» برایشان فعال شود، تا زمان فعال‌سازی دوباره در انتخاب خودکار شرکت نمی‌کنند.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=6.dp))
                }
                }
                }
                }
                if(settingsCategory=="همه" || settingsCategory=="ظاهر و صدا") {
                Surface(color=if(lightTheme) Color(0xFFFFFCF5) else panelColor,shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.30f)),shadowElevation=9.dp,modifier=Modifier.fillMaxWidth().padding(top=12.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette,null,tint=OnlineGold,modifier=Modifier.size(20.dp))
                            Text("ظاهر و صدا", color=textColor, fontWeight=FontWeight.Bold, modifier=Modifier.padding(start=8.dp))
                        }
                        Row(Modifier.fillMaxWidth().padding(top=10.dp,bottom=6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (lightTheme) "حالت روز • زرد و سفید" else "حالت شب • طلایی و ذغالی", color = textColor, fontWeight = FontWeight.Bold)
                                Text("ظاهر دلخواهت را برای تمام بخش‌های بازی انتخاب کن.", color = mutedColor, fontSize = 10.sp)
                            }
                            Switch(checked = lightTheme, onCheckedChange = onThemeChanged)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("موسیقی پس‌زمینه", color = textColor, fontWeight = FontWeight.Bold)
                                Text("موسیقی اختصاصی PARTY X در صفحه‌های برنامه.", color = mutedColor, fontSize = 10.sp)
                            }
                            Switch(checked = musicEnabled, onCheckedChange = onMusicChanged)
                        }
                        Text("بلندی موسیقی: ${(musicVolume * 100).toInt()}٪", color = mutedColor, fontSize = 10.sp)
                        Slider(value = musicVolume, onValueChange = onMusicVolumeChanged, enabled = musicEnabled, valueRange = 0f..1f)
                        Row(Modifier.fillMaxWidth().padding(top=5.dp),verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("افکت‌های صوتی", color=textColor, fontWeight=FontWeight.Bold)
                                Text("صدای کلیک، تأیید و رویدادهای رابط کاربری.", color=mutedColor, fontSize=10.sp)
                            }
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                TextButton(onClick=onPlayUiSound,enabled=soundEffectsEnabled) { Text("تست صدا",color=OnlineGold) }
                                Switch(checked=soundEffectsEnabled,onCheckedChange=onSoundEffectsChanged)
                            }
                        }
                        Text("بلندی افکت‌ها: ${(soundEffectsVolume * 100).toInt()}٪",color=mutedColor,fontSize=10.sp)
                        Slider(value=soundEffectsVolume,onValueChange=onSoundEffectsVolumeChanged,enabled=soundEffectsEnabled,valueRange=0f..1f)
                        Row(Modifier.fillMaxWidth().padding(top=5.dp),verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("جلوه‌های حرکتی و بصری",color=textColor,fontWeight=FontWeight.Bold)
                                Text("حرکت نرم بین صفحه‌ها و انیمیشن‌های رابط.",color=mutedColor,fontSize=10.sp)
                            }
                            Switch(checked=visualEffectsEnabled,onCheckedChange=onVisualEffectsChanged)
                        }
                    }
                }
                }
                if(settingsCategory=="همه" || settingsCategory=="عملکرد") {
                Surface(
                    color = if (lightTheme) Color.White else panelColor,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .32f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Column(Modifier.weight(1f)) {
                                                        Text("عملکرد و سرعت بازی", color = OnlineGold, fontWeight = FontWeight.Bold)
                                                        Text("سطح $performanceLevel از ۵ • " + when(performanceLevel) { 1 -> "صرفه‌جویی باتری"; 2 -> "مناسب گوشی‌های ضعیف مثل J5"; 3 -> "متعادل و پیشنهادی"; 4 -> "سریع"; else -> "بیشترین واکنش‌پذیری" }, color = mutedColor, fontSize = 10.sp)
                                                    }
                                                    TextButton(onClick = { performanceLevel = 3; PartyXApi.savePerformanceLevel(context, 3) }) { Text("بازنشانی ۳", color = OnlineGold) }
                                                }
                                                Slider(value = performanceLevel.toFloat().coerceIn(1f, 5f), onValueChange = { value -> performanceLevel = (value + 0.5f).toInt().coerceIn(1, 5); PartyXApi.savePerformanceLevel(context, performanceLevel) }, valueRange = 1f..5f, steps = 3)
                                                Text("سطح پایین‌تر مصرف اینترنت و باتری را کم می‌کند؛ سطح بالاتر بازی را سریع‌تر به‌روزرسانی می‌کند اما درخواست‌های بیشتری می‌فرستد. برای گوشی‌های قدیمی سطح ۲ پیشنهاد می‌شود.", color = mutedColor, fontSize = 10.sp)
                    }
                }
                }
                if(settingsCategory=="همه" || settingsCategory=="امنیت") {
                Surface(
                    color = if (lightTheme) Color.White else panelColor,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .32f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(bottom=7.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Security,null,tint=OnlineGold,modifier=Modifier.size(20.dp))
                    Text("امنیت حساب", color=OnlineGold, fontWeight=FontWeight.Bold, modifier=Modifier.padding(start=8.dp))
                }
                OutlinedButton(onClick={
                    scope.launch {
                        busy=true
                        try {
                            val freshProfile=PartyXApi.request(context,"/api/profile")
                            val freshShop=PartyXApi.request(context,"/api/shop")
                            val freshSecurity=PartyXApi.request(context,"/api/auth/security")
                            val authError=listOf(freshProfile,freshShop,freshSecurity).firstOrNull { it.optString("error")=="unauthorized" }
                            if(authError!=null) {
                                PartyXApi.clearSession(context)
                                response="نشست ورود معتبر نیست؛ دوباره با کد بازیابی وارد شو."
                                onLogout()
                            } else if(listOf(freshProfile,freshShop,freshSecurity).any { it.has("error") }) {
                                response="سرور پاسخ داد، اما یکی از سرویس‌های حساب یا فروشگاه خطا دارد."
                            } else {
                                profile=freshProfile
                                onProfileUpdated(freshProfile)
                                val items=freshShop.optJSONArray("items") ?: JSONArray()
                                shop=(0 until items.length()).map { items.getJSONObject(it) }
                                recoveryCode=freshSecurity.optString("recoveryCode")
                                twoFactorEnabled=freshSecurity.optBoolean("twoFactorEnabled")
                                passwordEnabled=freshSecurity.optBoolean("passwordEnabled")
                                activeSessionCount=freshSecurity.optJSONArray("sessions")?.length() ?: 0
                                serverConnected=true
                                response="حساب، فروشگاه و تنظیمات امنیتی دوباره بارگذاری شدند."
                            }
                        } catch(e:Exception) {
                            serverConnected=false
                            response="بارگذاری دوباره ناموفق بود؛ آدرس سرور و روشن‌بودنش را بررسی کن."
                        } finally { busy=false }
                    }
                },enabled=!busy,modifier=Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Sync,null)
                    Text("  بررسی و بارگذاری دوباره حساب و فروشگاه")
                }
                Text("کد بازیابی اختصاصی", color=textColor, fontSize=12.sp, modifier=Modifier.padding(top=8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                    OutlinedTextField(
                        value=if(showRecoveryCode) recoveryCode else if(recoveryCode.isNotBlank()) "•••••-•••••-•••••-•••••" else "",
                        onValueChange={},
                        readOnly=true,
                        label={Text("کد بازیابی")},
                        singleLine=true,
                        modifier=Modifier.weight(1f)
                    )
                    TextButton(onClick={showRecoveryCode=!showRecoveryCode}) { Text(if(showRecoveryCode) "◉" else "⊙", color=OnlineGold, fontSize=22.sp) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={if(recoveryCode.isNotBlank()) { clipboard.setText(AnnotatedString(recoveryCode)); response="کد بازیابی کپی شد." }}, enabled=showRecoveryCode && recoveryCode.isNotBlank(), modifier=Modifier.weight(1f)) { Text("کپی کد") }
                    OutlinedButton(onClick={confirmRecoveryChange=true}, enabled=!busy, modifier=Modifier.weight(1f)) { Text("تغییر کد") }
                }
                Text("کد بازیابی برای این حساب یکتا است؛ با تغییر آن، کد قبلی فوراً باطل می‌شود.", color=mutedColor, fontSize=10.sp)
                Divider(Modifier.padding(vertical=10.dp), color=mutedColor.copy(alpha=.35f))
                Text("رمز دومرحله‌ای", color=textColor, fontWeight=FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if(twoFactorEnabled) "فعال است" else "غیرفعال است", color=textColor)
                        Text("پس از کد بازیابی، رمز دومرحله‌ای هم لازم می‌شود. رمز فعلی را در کادر پایین وارد کن و سپس این گزینه را تغییر بده.", color=mutedColor, fontSize=10.sp)
                    }
                    Switch(checked=twoFactorEnabled, enabled=!busy && (!passwordEnabled || currentPassword.isNotBlank()), onCheckedChange={enabled ->
                        runRequest("/api/auth/two-factor",JSONObject().put("enabled",enabled).put("password",currentPassword)) { result ->
                            twoFactorEnabled=result.optBoolean("twoFactorEnabled")
                            response=if(twoFactorEnabled) "رمز دومرحله‌ای فعال شد." else "رمز دومرحله‌ای غیرفعال شد."
                        }
                    })
                }
                OutlinedTextField(value=currentPassword,onValueChange={currentPassword=it},label={Text("رمز فعلی برای تأیید امنیت و تغییر رمز")},singleLine=true,visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth().padding(top=6.dp))
                OutlinedTextField(value=newPassword,onValueChange={newPassword=it},label={Text("رمز جدید دومرحله‌ای؛ خالی = حذف رمز")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=6.dp))
                Button(onClick={
                    runRequest("/api/auth/password",JSONObject().put("currentPassword",currentPassword).put("newPassword",newPassword)) {
                        passwordEnabled=it.optBoolean("passwordEnabled")
                        response=if(passwordEnabled) "رمز ذخیره شد؛ حالا می‌توانی تأیید دومرحله‌ای را فعال کنی." else "رمز حذف شد و تأیید دومرحله‌ای نیز خاموش شد."
                        if(!passwordEnabled) twoFactorEnabled=false
                        currentPassword=""; newPassword=""
                    }
                },enabled=!busy && (newPassword.isEmpty() || newPassword.length>=8),modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("ذخیره رمز") }
                Divider(Modifier.padding(vertical=10.dp), color=mutedColor.copy(alpha=.35f))
                Text("نشست‌های فعال: $activeSessionCount", color=textColor, modifier=Modifier.fillMaxWidth())
                Text("با این گزینه تمام دستگاه‌ها، از جمله همین دستگاه، از حساب خارج می‌شوند.", color=mutedColor, fontSize=10.sp)
                Button(onClick={
                    runRequest("/api/auth/sessions/revoke-all",JSONObject()) {
                        PartyXApi.clearSession(context)
                        onLogout()
                    }
                },enabled=!busy,modifier=Modifier.fillMaxWidth().padding(top=6.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF8A2828))) { Text("بیرون انداختن تمام نشست‌ها") }
                Button(onClick={ scope.launch { try { PartyXApi.request(context,"/api/auth/logout",JSONObject()) } catch (_:Exception) { }; PartyXApi.clearSession(context); onLogout() } },modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF8A2828))) { Text("خروج از حساب") }
                profile?.let {
                    Surface(color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF352A18), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Text("لول ${it.optInt("level")}  •  ${it.optInt("coins")} سکه  •  ${it.optInt("trophies")} جام", color=textColor, fontWeight=FontWeight.Bold, modifier=Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                }
                }
                }
                }
                }
            "پروفایل" -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF241D12),
                    border = BorderStroke(1.dp, OnlineGold.copy(alpha = .30f)),
                    shadowElevation = 5.dp
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(15.dp),
                            color = OnlineGold.copy(alpha = .18f),
                            border = BorderStroke(1.dp, OnlineGold.copy(alpha = .35f))
                        ) {
                            Icon(Icons.Default.AutoAwesome, null, tint = OnlineGold, modifier = Modifier.padding(10.dp).size(23.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text("نمایهٔ بازیکن", color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Text("هویت، پیشرفت، آمار و آیتم‌های انتخاب‌شده", color = mutedColor, fontSize = 10.sp)
                        }
                        Surface(color = OnlineGold, shape = RoundedCornerShape(10.dp)) {
                            Text("PLAYER", color = Color(0xFF30220A), fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                        }
                    }
                }
                profile?.let { p ->
                    val xp = p.optInt("xp")
                    val level = p.optInt("level",1)
                    val progress = (xp % 100) / 100f
                    val profileBackdrop = when(p.optString("equippedProfileBackground")) {
                        "profile_background_midnight" -> listOf(Color(0xFF10182E),Color(0xFF27365B),Color(0xFF342A18))
                        "profile_background_aurora" -> listOf(Color(0xFF173B43),Color(0xFF31506C),Color(0xFF30234F))
                        "profile_background_galaxy" -> listOf(Color(0xFF281C4C),Color(0xFF182B50),Color(0xFF4A285C))
                        else -> if (lightTheme) listOf(Color(0xFFFFFDF7),Color(0xFFFFF1D1),Color(0xFFFFE6AC)) else listOf(Color(0xFF342A18),Color(0xFF342A18),Color(0xFF211A0F))
                    }
                    PartyXProfileShowcase(
                        profile = p,
                        selectedAvatar = selectedAvatar,
                        selectedAvatarUri = selectedAvatarUri,
                        lightTheme = lightTheme,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        gold = OnlineGold
                    )
                    val userWarnings = p.optJSONArray("warnings")
                    if (userWarnings != null && userWarnings.length() > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            color = if (lightTheme) Color(0xFFFFF5DF) else Color(0xFF382A16),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0xFFE0A52E).copy(alpha = .55f))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, null, tint = Color(0xFFE0A52E), modifier = Modifier.size(19.dp))
                                    Text("سوابق اخطار", color = textColor, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
                                    Text(userWarnings.length().toString(), color = Color(0xFFE0A52E), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                }
                                for (i in 0 until userWarnings.length()) {
                                    val warning = userWarnings.optJSONObject(i) ?: continue
                                    Surface(color = if (lightTheme) Color.White.copy(alpha = .72f) else Color.Black.copy(alpha = .16f), shape = RoundedCornerShape(11.dp)) {
                                        Text(warning.optString("text"), color = textColor, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(10.dp))
                                    }
                                }
                            }
                        }
                    }
                    val gameNotifications = p.optJSONArray("notifications")
                    if (gameNotifications != null && gameNotifications.length() > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            color = if (lightTheme) Color(0xFFEAF8EF) else Color(0xFF173B36),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0xFF4DE1A8).copy(alpha = .48f))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Notifications, null, tint = Color(0xFF55D99A), modifier = Modifier.size(19.dp))
                                    Text("اعلان‌های بازی و اصلاح نتیجه", color = textColor, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
                                    Text(gameNotifications.length().toString(), color = Color(0xFF55D99A), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                }
                                for (i in 0 until gameNotifications.length()) {
                                    val note = gameNotifications.optJSONObject(i) ?: continue
                                    Surface(color = if (lightTheme) Color.White.copy(alpha = .72f) else Color.Black.copy(alpha = .16f), shape = RoundedCornerShape(11.dp)) {
                                        Text(note.optString("text"), color = textColor, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(10.dp))
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
                        shape = RoundedCornerShape(17.dp),
                        color = if (lightTheme) Color(0xFFFFF9ED) else Color(0xFF211A10),
                        border = BorderStroke(1.dp, OnlineGold.copy(alpha = .24f))
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = OnlineGold.copy(alpha = .16f), shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.Edit, null, tint = OnlineGold, modifier = Modifier.padding(9.dp).size(19.dp))
                            }
                            Column(Modifier.padding(start = 10.dp)) {
                                Text("ویرایش هویت حساب", color = textColor, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text("نام نمایشی و شناسهٔ ورودت را مدیریت کن.", color = mutedColor, fontSize = 10.sp)
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        color = if (lightTheme) Color(0xFFFFFCF5) else Color(0xFF211A10),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, OnlineGold.copy(alpha = .28f)),
                        shadowElevation = 4.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Badge, null, tint = OnlineGold, modifier = Modifier.size(20.dp))
                                Text("اطلاعات نمایشی حساب", color = textColor, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
                            }
                            OutlinedTextField(
                                value = editDisplayName,
                                onValueChange = { editDisplayName = it.take(30) },
                                label = { Text("نام برای نمایش") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editUsername,
                                onValueChange = { editUsername = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(20) },
                                label = { Text("نام کاربری") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("نام کاربری: ۳ تا ۲۰ حرف انگلیسی، عدد یا _ . نام نمایشی می‌تواند تکراری باشد.", color = mutedColor, fontSize = 10.sp)
                            Button(
                                onClick = {
                                    runRequest("/api/profile/update", JSONObject().put("displayName", editDisplayName).put("username", editUsername)) { result ->
                                        profile = result
                                        onProfileUpdated(result)
                                        PartyXApi.saveSession(context, result.optString("username"), PartyXApi.token(context))
                                        editUsername = result.optString("username")
                                        editDisplayName = result.optString("displayName")
                                        response = "اطلاعات حساب ذخیره شد."
                                    }
                                },
                                enabled = !busy && editDisplayName.trim().length >= 2 && editUsername.trim().length >= 3,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = OnlineGold, contentColor = Color(0xFF30220A)),
                                shape = RoundedCornerShape(13.dp)
                            ) {
                                Icon(Icons.Default.Save, null, modifier = Modifier.size(17.dp))
                                Text("  ذخیره تغییرات", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("برای ورود به تنظیمات حساب و برنامه از زبانه «تنظیمات» در نوار پایین استفاده کن.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        color = if (lightTheme) Color(0xFFFFFCF5) else Color(0xFF211A10),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, OnlineGold.copy(alpha = .38f)),
                        shadowElevation = 7.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = OnlineGold.copy(alpha = .18f), shape = RoundedCornerShape(13.dp)) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = OnlineGold, modifier = Modifier.padding(10.dp).size(21.dp))
                                }
                                Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("کارگاه شخصی‌سازی", color = textColor, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                    Text("ظاهر بازیکنت را مطابق سلیقه‌ات تنظیم کن", color = mutedColor, fontSize = 10.sp)
                                }
                                Text("CUSTOM", color = OnlineGold, fontSize = 8.sp, fontWeight = FontWeight.Black)
                            }
                            Surface(color = panelColor, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, OnlineGold.copy(alpha = .22f))) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Text("تصویر پروفایل", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ProfileFrameAvatar(p.optString("equippedFrame"), selectedAvatar, selectedAvatarUri, Modifier.size(66.dp))
                                        Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(if (selectedAvatarUri.isBlank()) "آواتار انتخابی" else "عکس شخصی انتخاب شده", color = textColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text("عکس فقط روی همین دستگاه ذخیره می‌شود.", color = mutedColor, fontSize = 9.sp)
                                        }
                                        OutlinedButton(onClick = { avatarPicker.launch(arrayOf("image/*")) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                                            Text("انتخاب عکس", fontSize = 10.sp)
                                        }
                                    }
                                    if (selectedAvatarUri.isNotBlank()) {
                                        TextButton(onClick = {
                                            selectedAvatarUri = ""
                                            profilePrefs.edit().remove("avatar_uri").apply()
                                        }) { Text("حذف عکس شخصی", color = OnlineMuted, fontSize = 10.sp) }
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("آواتارهای آماده", color = textColor, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("۲۰ طرح", color = mutedColor, fontSize = 9.sp)
                            }
                            Text("برای انتخاب، روی یکی از کارت‌ها بزن.", color = mutedColor, fontSize = 10.sp)
                            profilePresetGroups.forEach { (category, presets) ->
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(category, color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    presets.chunked(2).forEach { presetRow ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            presetRow.forEach { preset ->
                                                val presetName = preset.first
                                                val avatar = preset.second
                                                val presetColor = Color(preset.third)
                                                val selected = selectedAvatar == avatar && selectedAvatarUri.isBlank()
                                                Surface(
                                                    modifier = Modifier.weight(1f).height(88.dp).clickable {
                                                        selectedAvatar = avatar
                                                        selectedAvatarUri = ""
                                                        profilePrefs.edit().putString("avatar", avatar).remove("avatar_uri").apply()
                                                    },
                                                    color = if (selected) presetColor.copy(alpha = .17f) else panelColor,
                                                    shape = RoundedCornerShape(17.dp),
                                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) presetColor else mutedColor.copy(alpha = .22f)),
                                                    shadowElevation = if (selected) 6.dp else 1.dp
                                                ) {
                                                    Column(Modifier.fillMaxSize().padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                        PartyXAvatarImage(avatar, Modifier.size(43.dp))
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(presetName, color = if (selected) presetColor else textColor, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                                                            if (selected) Icon(Icons.Default.CheckCircle, null, tint = presetColor, modifier = Modifier.padding(start = 3.dp).size(12.dp))
                                                        }
                                                    }
                                                }
                                            }
                                            if (presetRow.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("قاب فعلی", color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                if (p.optString("equippedFrame").isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            runRequest("/api/profile/frame/reset", JSONObject()) { result ->
                                                profile = result.optJSONObject("profile") ?: profile
                                                profile?.let(onProfileUpdated)
                                                response = "قاب پروفایل به حالت اولیه برگشت."
                                            }
                                        },
                                        enabled = !busy,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.RestartAlt, null, modifier = Modifier.size(15.dp))
                                        Text(" بازنشانی", fontSize = 10.sp)
                                    }
                                } else {
                                    Text("قاب پیش‌فرض", color = mutedColor, fontSize = 10.sp)
                                }
                            }
                            Divider(color = mutedColor.copy(alpha = .18f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("مجموعه آیتم‌های من", color = textColor, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                val inventoryCount = p.optJSONArray("inventory")?.length() ?: 0
                                Text("$inventoryCount آیتم", color = mutedColor, fontSize = 9.sp)
                            }
                            val inventory = p.optJSONArray("inventory")
                            if (inventory == null || inventory.length() == 0) {
                                Surface(color = panelColor, shape = RoundedCornerShape(14.dp)) {
                                    Text("هنوز آیتمی نخریده‌ای؛ قاب‌ها و نشان‌ها را در فروشگاه ببین.", color = mutedColor, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(12.dp))
                                }
                            } else {
                                (0 until inventory.length()).forEach { index ->
                                    val itemId = inventory.optString(index)
                                    val isFrame = itemId.startsWith("frame_")
                                    val isBadge = itemId.startsWith("badge_")
                                    val isBackground = itemId.startsWith("profile_background_")
                                    val equipped = if (isFrame) p.optString("equippedFrame") == itemId else if (isBadge) p.optString("equippedBadge") == itemId else if (isBackground) p.optString("equippedProfileBackground") == itemId else false
                                    val itemName = when (itemId) {
                                        "frame_gold" -> "قاب طلایی"
                                        "frame_neon" -> "قاب نئون"
                                        "frame_royal" -> "قاب سلطنتی"
                                        "frame_spectrum" -> "قاب طیف رنگی"
                                        "badge_champion" -> "نشان قهرمان"
                                        "badge_veteran" -> "نشان بازیکن باسابقه"
                                        "game_theme_ice" -> "پوسته یخی"
                                        "game_theme_violet" -> "پوسته بنفش"
                                        "game_theme_sunset" -> "پوسته غروب"
                                        "game_theme_forest" -> "پوسته جنگل"
                                        "game_theme_rose" -> "پوسته رز"
                                        "game_theme_ocean" -> "پوسته اقیانوس"
                                        "profile_background_midnight" -> "پس‌زمینه نیمه‌شب"
                                        "profile_background_aurora" -> "پس‌زمینه شفق"
                                        "profile_background_galaxy" -> "پس‌زمینه کهکشانی"
                                        else -> itemId
                                    }
                                    Surface(color = panelColor, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, if (equipped) OnlineGold.copy(alpha = .55f) else mutedColor.copy(alpha = .16f))) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(if (equipped) Icons.Default.CheckCircle else Icons.Default.Star, null, tint = if (equipped) OnlineGold else mutedColor, modifier = Modifier.size(17.dp))
                                            Text(itemName, color = textColor, fontSize = 10.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
                                            if (isFrame || isBadge || isBackground) {
                                                if (equipped) {
                                                    Text("فعال", color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                } else {
                                                    TextButton(
                                                        onClick = {
                                                            runRequest("/api/profile/equip", JSONObject().put("itemId", itemId)) { result ->
                                                                profile = result.optJSONObject("profile") ?: profile
                                                                profile?.let(onProfileUpdated)
                                                                response = "آیتم روی پروفایلت فعال شد."
                                                            }
                                                        },
                                                        enabled = !busy,
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                    ) { Text("استفاده", fontSize = 10.sp, color = OnlineGold) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Button(onClick={runRequest("/api/profile"){profile=it;onProfileUpdated(it)}},modifier=Modifier.fillMaxWidth().padding(top=12.dp)) { Text("به‌روزرسانی پروفایل") }
                } ?: Text("برای دریافت اطلاعات، سرور را در تنظیمات متصل کن.", color=mutedColor)
            }
            else -> {
                Text(page, color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("برای استفاده از امکانات آنلاین، اتصال سرور را از تنظیمات انجام بده.", color=textColor)
            }
        }
        if (response.isNotBlank()) {
            val responseSuccess = response.contains("برقرار شد") || response.contains("ساخته شد") || response.contains("اضافه شد") || response.contains("ثبت شد") || response.contains("انجام شد")
            Surface(
                color = (if (responseSuccess) Color(0xFF55D99A) else Color(0xFFE0A52E)).copy(alpha = .10f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, (if (responseSuccess) Color(0xFF55D99A) else Color(0xFFE0A52E)).copy(alpha = .28f)),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            , shadowElevation = 5.dp) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (responseSuccess) Icons.Default.CheckCircle else Icons.Default.Info,
                        null,
                        tint = if (responseSuccess) Color(0xFF55D99A) else Color(0xFFFFE2A0),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(response, color = textColor, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun PartyXProfileShowcase(
    profile: JSONObject,
    selectedAvatar: String,
    selectedAvatarUri: String,
    lightTheme: Boolean,
    textColor: Color,
    mutedColor: Color,
    gold: Color
) {
    val xp = profile.optInt("xp").coerceAtLeast(0)
    val level = profile.optInt("level", 1).coerceAtLeast(1)
    val wins = profile.optInt("wins").coerceAtLeast(0)
    val losses = profile.optInt("losses").coerceAtLeast(0)
    val played = wins + losses
    val winRate = if (played == 0) 0 else wins * 100 / played
    val progress = (xp % 100) / 100f
    val backgroundId = profile.optString("equippedProfileBackground")
    val customBackdrop = when (backgroundId) {
        "profile_background_midnight" -> listOf(Color(0xFF10182E), Color(0xFF27365B))
        "profile_background_aurora" -> listOf(Color(0xFF173B43), Color(0xFF31506C))
        "profile_background_galaxy" -> listOf(Color(0xFF281C4C), Color(0xFF182B50))
        else -> if (lightTheme) listOf(Color(0xFFFFFDF7), Color(0xFFFFE7AE))
            else listOf(Color(0xFF29251D), Color(0xFF171612))
    }
    val customDark = backgroundId in setOf("profile_background_midnight", "profile_background_aurora", "profile_background_galaxy")
    val ink = if (customDark || !lightTheme) Color(0xFFFFF8E8) else Color(0xFF34250D)
    val secondaryInk = if (customDark || !lightTheme) Color(0xFFD4C7AA) else Color(0xFF796443)
    val panel = if (customDark || !lightTheme) Color(0xFF111827).copy(alpha = .46f) else Color.White.copy(alpha = .78f)
    val outline = gold.copy(alpha = if (customDark || !lightTheme) .34f else .48f)

    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, outline),
            shadowElevation = 8.dp
        ) {
            Column(
                Modifier.background(Brush.linearGradient(customBackdrop))
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("PLAYER CARD", color = secondaryInk, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.7.sp)
                        Text("کارت بازیکن", color = ink, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    }
                    Surface(color = gold, shape = RoundedCornerShape(12.dp), shadowElevation = 3.dp) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = Color(0xFF382506), modifier = Modifier.size(14.dp))
                            Text(" سطح $level", color = Color(0xFF382506), fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Surface(color = panel, shape = RoundedCornerShape(21.dp), border = BorderStroke(1.dp, outline)) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(
                            Modifier.size(78.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(gold.copy(alpha = .48f), gold.copy(alpha = .08f))))
                                .border(2.dp, gold, CircleShape).padding(5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ProfileFrameAvatar(profile.optString("equippedFrame"), selectedAvatar, selectedAvatarUri, Modifier.fillMaxSize())
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(profile.optString("displayName", profile.optString("username")), color = ink, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1)
                            Text("@${profile.optString("username")}", color = secondaryInk, fontSize = 10.sp, maxLines = 1)
                            Text("عضو PARTY X", color = gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Surface(color = gold.copy(alpha = .18f), shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, outline)) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.EmojiEvents, null, tint = gold, modifier = Modifier.size(22.dp))
                                    Text(profile.optInt("trophies").toString(), color = ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Text("جام", color = secondaryInk, fontSize = 9.sp)
                        }
                    }
                }
                Surface(color = panel, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, outline)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("پیشرفت سطح", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                Text("هر ۱۰۰ امتیاز تجربه یک مرحله", color = secondaryInk, fontSize = 9.sp)
                            }
                            Text("$xp XP", color = gold, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(secondaryInk.copy(alpha = .22f))) {
                            Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(gold, Color(0xFFFFE9A6)))))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("سطح $level", color = secondaryInk, fontSize = 9.sp)
                            Text("${100 - (xp % 100)} XP تا مرحله بعد", color = secondaryInk, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("آمار بازیکن", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Text("$played مسابقه انجام‌شده", color = mutedColor, fontSize = 9.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ProfileStatCard("برد", wins.toString(), Color(0xFF36A875), Modifier.weight(1f), lightTheme)
            ProfileStatCard("باخت", losses.toString(), Color(0xFFE18A73), Modifier.weight(1f), lightTheme)
            ProfileStatCard("نرخ برد", "$winRate٪", Color(0xFF4CA9D8), Modifier.weight(1f), lightTheme)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ProfileStatCard("سکه", profile.optInt("coins").toString(), gold, Modifier.weight(1f), lightTheme)
            ProfileStatCard("جم", profile.optInt("gems").toString(), Color(0xFF9B83E8), Modifier.weight(1f), lightTheme)
            ProfileStatCard("بازی", played.toString(), Color(0xFF6D82D8), Modifier.weight(1f), lightTheme)
        }
    }
}
