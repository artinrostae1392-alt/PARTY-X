package com.partyx.app

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.json.JSONObject

private val OnlineGold = Color(0xFFFFC400)
private val OnlinePanel = Color(0xFF21140B)
private val OnlineCream = Color(0xFFFFF3D8)
private val OnlineMuted = Color(0xFFBDA987)

@Composable
fun PartyXOnlinePage(page: String, context: Context, selectedGame: String = "", onLogout: () -> Unit = {}, onProfileUpdated: (JSONObject) -> Unit = {}, lightTheme: Boolean = false, onThemeChanged: (Boolean) -> Unit = {}, musicEnabled: Boolean = true, onMusicChanged: (Boolean) -> Unit = {}, musicVolume: Float = 0.28f, onMusicVolumeChanged: (Float) -> Unit = {}, onOpenUpdates: () -> Unit = {}, onGameMatched: (String, String) -> Unit = { _, _ -> }) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val username = PartyXApi.username(context)
    val avatarOptions = listOf("🦊","🐼","🐯","🦁","🐸","🐵","🐺","🐻","🐨","🐰","🐲","🦄","🐙","🦉","🦋","🐢","🦖","🐬","🦈","🤖")
    var selectedAvatar by remember(context) { mutableStateOf(context.getSharedPreferences("partyx_profile", Context.MODE_PRIVATE).getString("avatar", "🦊") ?: "🦊") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var serverUrl by remember { mutableStateOf(PartyXApi.server(context)) }
    var code by remember { mutableStateOf("") }
    var game by remember { mutableStateOf(selectedGame.ifBlank { "مافیا" }) }
    var response by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf(listOf<JSONObject>()) }
    var shop by remember { mutableStateOf(listOf<JSONObject>()) }
    var profile by remember { mutableStateOf<JSONObject?>(null) }
    var recoveryCode by remember { mutableStateOf("") }
    var showRecoveryCode by remember { mutableStateOf(false) }
    var twoFactorEnabled by remember { mutableStateOf(false) }
    var passwordEnabled by remember { mutableStateOf(false) }
    var activeSessionCount by remember { mutableIntStateOf(0) }
    var confirmRecoveryChange by remember { mutableStateOf(false) }
    var serverConnected by remember { mutableStateOf(false) }
    var clans by remember { mutableStateOf(listOf<JSONObject>()) }
    var selectedClan by remember { mutableStateOf<JSONObject?>(null) }
    var clanMessages by remember { mutableStateOf(listOf<JSONObject>()) }
    var clanName by remember { mutableStateOf("") }
    var clanInviteCode by remember { mutableStateOf("") }
    var messageDraft by remember { mutableStateOf("") }
    var chatThreads by remember { mutableStateOf(listOf<JSONObject>()) }
    var selectedChatUser by remember { mutableStateOf("") }
    var chatTarget by remember { mutableStateOf("") }
    var directMessages by remember { mutableStateOf(listOf<JSONObject>()) }

    fun runRequest(path: String, body: JSONObject? = null, onSuccess: (JSONObject) -> Unit = { response = it.toString() }) {
        scope.launch {
            busy = true
            response = ""
            try {
                val result = PartyXApi.request(context, path, body)
                if (result.has("error")) response = when(result.optString("error")) {
                    "invalid_code", "inactive_code" -> "کد نا معتبر است."
                    "already_used" -> "این کد قبلاً برای این حساب استفاده شده است."
                    "room_not_found" -> "اتاقی با این کد پیدا نشد."
                    "clan_name_invalid" -> "نام کلن باید حداقل ۳ حرف داشته باشد."
                    "clan_name_taken" -> "این نام کلن قبلاً انتخاب شده است."
                    "clan_not_found" -> "کلنی با این کد پیدا نشد."
                    "clan_full" -> "ظرفیت کلن تکمیل شده است."
                    "not_clan_member" -> "عضو این کلن نیستی."
                    "user_not_found" -> "این نام کاربری پیدا نشد."
                    "message_empty" -> "متن پیام خالی است."
                    "cannot_message_self" -> "نمی‌توانی به خودت پیام بدهی."
                    "not_enough_coins" -> "سکه کافی برای خرید این آیتم نداری."
                    "already_owned" -> "این آیتم را قبلاً خریده‌ای."
                    "shop_item_not_found" -> "این آیتم در فروشگاه موجود نیست."
                    "item_not_owned" -> "این آیتم در حساب تو نیست."
                    "item_not_equippable" -> "این آیتم قابل استفاده در پروفایل نیست."
                    "password_setup_required" -> "ابتدا یک رمز حداقل ۸ کاراکتری تنظیم کن."
                    else -> "خطا: ${result.optString("error")}"
                } else onSuccess(result)
            } catch (e: Exception) {
                serverConnected = false
                response = "اتصال برقرار نشد. آدرس سرور و روشن بودن برنامه سرور را بررسی کن."
            } finally { busy = false }
        }
    }

    LaunchedEffect(page) {
        if (page == "رتبه‌بندی") runRequest("/api/leaderboard") { result ->
            val array = result.optJSONArray("players")
            rows = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
        }
        if (page == "فروشگاه") {
            runRequest("/api/shop") { result ->
                val array = result.optJSONArray("items")
                shop = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
            }
            runRequest("/api/profile") { profile = it }
        }
        if (page == "پروفایل") runRequest("/api/profile") { profile = it }
        if (page == "کلن") runRequest("/api/clans/list") { result ->
            val array = result.optJSONArray("clans")
            clans = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
        }
        if (page == "چت") runRequest("/api/chat/threads") { result ->
            val array = result.optJSONArray("threads")
            chatThreads = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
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
    val panelColor = if (lightTheme) Color(0xFFFFFFFF) else OnlinePanel
    val textColor = if (lightTheme) Color(0xFF29251F) else OnlineCream
    val mutedColor = if (lightTheme) Color(0xFF756B5D) else OnlineMuted
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)
            .background(
                if (lightTheme) Brush.verticalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFF2EBDD)))
                else Brush.verticalGradient(listOf(Color(0xFF2C1B10), Color(0xFF171116), Color(0xFF100B08))),
                RoundedCornerShape(26.dp)
            )
            .border(BorderStroke(1.dp, OnlineGold.copy(alpha = if (lightTheme) .34f else .26f)), RoundedCornerShape(26.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = if (lightTheme) Color(0xFFFFE9BD) else Color(0xFF493018),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, OnlineGold.copy(alpha = .55f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = OnlineGold.copy(alpha = .18f), shape = RoundedCornerShape(13.dp)) {
                    Icon(
                        when (page) {
                            "رتبه‌بندی" -> Icons.Default.EmojiEvents
                            "فروشگاه" -> Icons.Default.Storefront
                            "پروفایل" -> Icons.Default.Person
                            "تنظیمات" -> Icons.Default.Tune
                            "کلن" -> Icons.Default.Groups
                            "چت" -> Icons.Default.Forum
                            "اتاق خصوصی" -> Icons.Default.MeetingRoom
                            "بازی عمومی" -> Icons.Default.SportsEsports
                            else -> Icons.Default.Apps
                        },
                        null, tint = OnlineGold, modifier = Modifier.padding(10.dp).size(25.dp)
                    )
                }
                Column(Modifier.weight(1f).padding(start = 11.dp)) {
                    Text(page, color = if (lightTheme) Color(0xFF352719) else OnlineCream, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Text("مرکز ${page} در PARTY X", color = if (lightTheme) Color(0xFF80602F) else OnlineMuted, fontSize = 10.sp)
                }
                if (busy) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = OnlineGold, strokeWidth = 2.dp)
                else Icon(Icons.Default.AutoAwesome, null, tint = OnlineGold.copy(alpha = .8f), modifier = Modifier.size(21.dp))
            }
        }
        when (page) {
            "رتبه‌بندی" -> {
                Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.EmojiEvents, null, tint=OnlineGold, modifier=Modifier.size(25.dp)); Spacer(Modifier.width(7.dp)); Text("لیدربورد جام‌ها", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black) }
                Text("بازیکن دارای جام بیشتر در رتبه بالاتر قرار می‌گیرد.", color=mutedColor, fontSize=11.sp)
                Spacer(Modifier.height(12.dp))
                if (rows.isEmpty()) Text("هنوز بازیکنی در جدول ثبت نشده یا سرور در دسترس نیست.", color=textColor)
                LazyColumn(Modifier.fillMaxWidth().heightIn(max=480.dp)) {
                    items(rows) { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical=4.dp).shadow(7.dp, RoundedCornerShape(13.dp)).background(panelColor, RoundedCornerShape(13.dp)).border(1.dp, OnlineGold.copy(alpha=.20f), RoundedCornerShape(13.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                            Text("#${item.optInt("rank")}", color=OnlineGold, fontWeight=FontWeight.Black, modifier=Modifier.width(42.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.optString("username"), color=textColor, fontWeight=FontWeight.Bold)
                                Text("لول ${item.optInt("level")}  •  ${item.optInt("wins")} برد", color=mutedColor, fontSize=10.sp)
                            }
                            Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.EmojiEvents, null, tint=OnlineGold, modifier=Modifier.size(17.dp)); Text(" ${item.optInt("trophies")}", color=OnlineGold, fontWeight=FontWeight.Bold) }
                        }
                    }
                }
            }
            "فروشگاه" -> {
                Text("فروشگاه PARTY X", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("قاب پروفایل، نشان بازیکن و آیتم‌های تزئینی را با سکه بخر.", color=mutedColor, fontSize=11.sp)
                Text("موجودی: ${profile?.optInt("coins") ?: 0} سکه", color=OnlineGold, fontWeight=FontWeight.Bold, modifier=Modifier.fillMaxWidth().padding(top=6.dp))
                Spacer(Modifier.height(10.dp))
                shop.forEach { item ->
                    val inventory = profile?.optJSONArray("inventory")
                    val owned = inventory?.let { a -> (0 until a.length()).any { a.optString(it) == item.optString("id") } } ?: false
                    Row(Modifier.fillMaxWidth().padding(vertical=4.dp).shadow(7.dp, RoundedCornerShape(14.dp)).background(panelColor, RoundedCornerShape(14.dp)).border(1.dp, OnlineGold.copy(alpha=.24f), RoundedCornerShape(14.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                        Icon(if(item.optString("type")=="profile_frame") Icons.Default.CropSquare else if(item.optString("type")=="profile_badge") Icons.Default.Verified else Icons.Default.AutoAwesome, null, tint=OnlineGold, modifier=Modifier.size(27.dp))
                        Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                            Text(item.optString("name"), color=textColor, fontWeight=FontWeight.Bold)
                            Text(if(item.optString("type")=="profile_frame") "قاب نمایشی پروفایل" else if(item.optString("type")=="profile_badge") "نشان اختصاصی پروفایل" else "آیتم تزئینی", color=mutedColor, fontSize=10.sp)
                        }
                        Column(horizontalAlignment=Alignment.End) {
                            Text("${item.optInt("price")} سکه", color=OnlineGold, fontWeight=FontWeight.Bold, fontSize=11.sp)
                            OutlinedButton(onClick={
                                runRequest("/api/shop/buy", JSONObject().put("itemId",item.optString("id"))) { result ->
                                    profile = result.optJSONObject("profile") ?: profile
                                    profile?.let(onProfileUpdated)
                                    response = "خرید ${item.optString("name")} انجام شد."
                                }
                            }, enabled=!busy && !owned, contentPadding=PaddingValues(horizontal=10.dp,vertical=2.dp)) { Text(if(owned) "خریداری‌شده" else "خرید", fontSize=10.sp) }
                        }
                    }
                }
                Divider(Modifier.padding(vertical=14.dp), color=mutedColor.copy(alpha=.35f))
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.CardGiftcard,null,tint=OnlineGold,modifier=Modifier.size(22.dp))
                    Text("کد جایزه",color=OnlineGold,fontSize=18.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(start=7.dp))
                }
                Text("کد دریافت‌شده را اینجا وارد کن تا سکه‌ها به حسابت اضافه شوند.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))
                OutlinedTextField(value=code,onValueChange={code=it.uppercase().take(24)},label={Text("کد جایزه")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=7.dp))
                Button(onClick={
                    runRequest("/api/redeem",JSONObject().put("code",code)) { result ->
                        profile=result.optJSONObject("profile") ?: profile
                        profile?.let(onProfileUpdated)
                        response="${result.optInt("coinsAwarded")} سکه به حسابت اضافه شد."
                        code=""
                    }
                },enabled=!busy && code.isNotBlank(),modifier=Modifier.fillMaxWidth().padding(top=6.dp)) { Text("ثبت کد جایزه") }
            }
            "کلن" -> {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups, null, tint = OnlineGold, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("کلن‌های من", color = OnlineGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                if (selectedClan != null) {
                    val clan = selectedClan!!
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { selectedClan = null; clanMessages = emptyList() }) { Text("بازگشت") }
                        Text(clan.optString("name"), color = textColor, fontWeight = FontWeight.Bold)
                    }
                    Text("کد دعوت: ${clan.optString("inviteCode", clan.optString("id"))}", color = OnlineGold, fontSize = 12.sp)
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 300.dp).padding(top = 8.dp)) {
                        items(clanMessages) { item ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 3.dp).shadow(6.dp, RoundedCornerShape(12.dp)).background(panelColor, RoundedCornerShape(12.dp)).border(1.dp, OnlineGold.copy(alpha=.20f), RoundedCornerShape(12.dp)).padding(10.dp)) {
                                Text(item.optString("sender"), color = OnlineGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(item.optString("text"), color = textColor, fontSize = 13.sp)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = messageDraft, onValueChange = { messageDraft = it.take(1000) }, label = { Text("پیام کلن") }, modifier = Modifier.weight(1f), maxLines = 3)
                        IconButton(enabled = !busy && messageDraft.isNotBlank(), onClick = {
                            val id = clan.optString("id")
                            runRequest("/api/clans/messages", JSONObject().put("clanId", id).put("text", messageDraft)) {
                                messageDraft = ""
                                runRequest("/api/clans/messages", JSONObject().put("clanId", id)) { fresh ->
                                    val arr = fresh.optJSONArray("messages")
                                    clanMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                }
                            }
                        }) { Icon(Icons.Default.Send, null, tint = OnlineGold) }
                    }
                    TextButton(onClick = {
                        runRequest("/api/clans/messages", JSONObject().put("clanId", clan.optString("id"))) { fresh ->
                            val arr = fresh.optJSONArray("messages")
                            clanMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                        }
                    }) { Text("تازه‌سازی پیام‌ها") }
                } else {
                    Text("کلن بساز یا با کد دعوت وارد کلن دوستانت شو.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    OutlinedTextField(value = clanName, onValueChange = { clanName = it.take(24) }, label = { Text("نام کلن جدید") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    Button(onClick = {
                        runRequest("/api/clans/create", JSONObject().put("name", clanName)) { result ->
                            selectedClan = result
                            clanInviteCode = result.optString("inviteCode")
                            clanName = ""
                            clans = clans + result
                        }
                    }, enabled = !busy && clanName.trim().length >= 3, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Icon(Icons.Default.Add, null); Text("  ساخت کلن")
                    }
                    Divider(Modifier.padding(vertical = 12.dp), color = mutedColor.copy(alpha = .35f))
                    OutlinedTextField(value = clanInviteCode, onValueChange = { clanInviteCode = it.filter(Char::isDigit).take(6) }, label = { Text("کد دعوت ۶ رقمی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = {
                        runRequest("/api/clans/join", JSONObject().put("code", clanInviteCode)) { result ->
                            selectedClan = result
                            runRequest("/api/clans/list") { fresh ->
                                val arr = fresh.optJSONArray("clans")
                                clans = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                            }
                        }
                    }, enabled = !busy && clanInviteCode.length == 6, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text("ورود به کلن") }
                    Text("کلن‌های عضو‌شده", color = OnlineGold, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(top = 14.dp))
                    if (clans.isEmpty()) Text("هنوز عضو هیچ کلنی نیستی.", color = mutedColor, modifier = Modifier.padding(8.dp))
                    clans.forEach { clan ->
                        Surface(color = panelColor, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, OnlineGold.copy(alpha = .25f)), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                            Row(Modifier.clickable {
                                selectedClan = clan
                                runRequest("/api/clans/messages", JSONObject().put("clanId", clan.optString("id"))) { fresh ->
                                    val arr = fresh.optJSONArray("messages")
                                    clanMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                }
                            }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Shield, null, tint = OnlineGold)
                                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                    Text(clan.optString("name"), color = textColor, fontWeight = FontWeight.Bold)
                                    Text("${clan.optJSONArray("members")?.length() ?: 1} عضو", color = mutedColor, fontSize = 10.sp)
                                }
                                Icon(Icons.Default.ChevronLeft, null, tint = OnlineGold)
                            }
                        }
                    }
                }
            }
            "چت" -> {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ChatBubbleOutline, null, tint = OnlineGold, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (selectedChatUser.isBlank()) "گفت‌وگوها" else selectedChatUser, color = OnlineGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                if (selectedChatUser.isNotBlank()) {
                    TextButton(onClick = { selectedChatUser = ""; directMessages = emptyList() }) { Text("بازگشت به گفت‌وگوها") }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 330.dp)) {
                        items(directMessages) { item ->
                            val mine = item.optString("sender").equals(username, true)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                                Column(Modifier.widthIn(max = 270.dp).padding(vertical = 3.dp).background(if (mine) Color(0xFFFFE7B0) else panelColor, RoundedCornerShape(13.dp)).padding(10.dp)) {
                                    Text(item.optString("text"), color = if (mine) Color(0xFF382A17) else textColor, fontSize = 13.sp)
                                    Text(if (mine) "شما" else item.optString("sender"), color = if (mine) Color(0xFF80602B) else mutedColor, fontSize = 9.sp)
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
                    TextButton(onClick = {
                        runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                            val arr = fresh.optJSONArray("messages")
                            directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                        }
                    }) { Text("تازه‌سازی پیام‌ها") }
                } else {
                    Text("برای شروع گفت‌وگو، نام کاربری دقیق طرف مقابل را وارد کن.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    OutlinedTextField(value = chatTarget, onValueChange = { chatTarget = it.take(20) }, label = { Text("نام کاربری") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    Button(onClick = {
                        selectedChatUser = chatTarget.trim()
                        runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                            val arr = fresh.optJSONArray("messages")
                            directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                        }
                    }, enabled = !busy && chatTarget.trim().isNotBlank(), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text("باز کردن گفت‌وگو") }
                    Text("گفت‌وگوهای اخیر", color = OnlineGold, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(top = 14.dp))
                    if (chatThreads.isEmpty()) Text("هنوز گفت‌وگویی نداری.", color = mutedColor, modifier = Modifier.padding(8.dp))
                    chatThreads.forEach { thread ->
                        Surface(color = panelColor, shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                            Row(Modifier.clickable {
                                selectedChatUser = thread.optString("username")
                                runRequest("/api/chat/messages", JSONObject().put("username", selectedChatUser)) { fresh ->
                                    val arr = fresh.optJSONArray("messages")
                                    directMessages = if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONObject(it) }
                                }
                            }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountCircle, null, tint = OnlineGold)
                                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                    Text(thread.optString("username"), color = textColor, fontWeight = FontWeight.Bold)
                                    Text(thread.optString("lastMessage"), color = mutedColor, maxLines = 1, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            "بازی عمومی" -> {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Public,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("صف بازی",color=OnlineGold,fontSize=22.sp,fontWeight=FontWeight.Black)
                }
                Text("بازی انتخاب‌شده: $game",color=textColor,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                val guideSummary = when(game) {
                    "مافیا" -> "هدف: شناسایی مافیا با گفت‌وگو و رأی‌گیری؛ نقش‌ها در شب و روز توانایی‌های خود را اجرا می‌کنند."
                    "دوز" -> "هدف: ساختن ردیف سه‌تایی افقی، عمودی یا مورب؛ بازیکنان به نوبت خانهٔ خالی را انتخاب می‌کنند."
                    "منچ" -> "هدف: رساندن مهره‌ها به مقصد؛ با تاس حرکت کن و برای ورود مهره به مسیر معمولاً باید ۶ بیاوری."
                    "دار کلمات" -> "هدف: حدس کلمهٔ مخفی؛ حروف را یکی‌یکی پیشنهاد بده و پیش از تمام شدن فرصت کلمه را کامل کن."
                    "چهار در یک خط" -> "هدف: قرار دادن چهار مهرهٔ هم‌رنگ در یک ردیف؛ مهره در پایین‌ترین خانهٔ خالی ستون قرار می‌گیرد."
                    "اونو" -> "هدف: تمام کردن کارت‌ها؛ کارت هم‌رنگ یا هم‌شماره بازی کن و هنگام داشتن یک کارت، اونو را اعلام کن."
                    "اسم و فامیل" -> "هدف: نوشتن پاسخ معتبر برای موضوع‌ها با حرف مشخص؛ پاسخ‌های متفاوت امتیاز بیشتری می‌گیرند."
                    "نقاشی و حدس" -> "هدف: نقاشی کردن سرنخ بدون نوشتن کلمه؛ بقیه باید کلمه را حدس بزنند."
                    else -> "قوانین بازی را بخوان و برای شروع مسابقه وارد صف شو."
                }
                Surface(color=panelColor,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.28f)),modifier=Modifier.fillMaxWidth().padding(top=8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook,null,tint=OnlineGold,modifier=Modifier.size(18.dp))
                            Text("راهنمای سریع",color=OnlineGold,fontWeight=FontWeight.Bold,modifier=Modifier.padding(start=7.dp))
                        }
                        Text(guideSummary,color=textColor,fontSize=11.sp,modifier=Modifier.padding(top=6.dp))
                        Text("راهنمای کامل پس از ورود به صفحهٔ بازی هم در دسترس است.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))
                    }
                }
                Text("با شروع، وارد صف همان بازی می‌شوی. بازی فقط وقتی شروع می‌شود که ظرفیت بازیکنان کامل شود؛ زمان انتظار از تنظیمات سرور خوانده می‌شود.",color=mutedColor,fontSize=11.sp,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                Button(onClick={
                    scope.launch {
                        busy=true; response="در حال اتصال به سرور..."
                        try {
                            val config=PartyXApi.request(context,"/api/config")
                            val waitSeconds=config.optInt("matchWaitSeconds",20).coerceIn(5,60)
                            val requiredPlayers=when(game) {
                                "دوز","چهار در یک خط" -> 2
                                "منچ" -> 4
                                "مافیا","اونو" -> 10
                                "دار کلمات","اسم و فامیل","نقاشی و حدس" -> 8
                                else -> 2
                            }
                            var matched=false
                            for(attempt in 1..waitSeconds) {
                                val result=PartyXApi.request(context,"/api/matchmaking/join",
                                    JSONObject().put("game",game).put("requiredPlayers",requiredPlayers))
                                serverConnected=true
                                if(result.optBoolean("matched")) {
                                    matched=true
                                    response="ظرفیت بازی تکمیل شد؛ ${result.optJSONArray("players")?.length() ?: requiredPlayers} بازیکن آماده‌اند."
                                    onGameMatched(game, result.optString("matchId"))
                                    break
                                }
                                response="در صف ${result.optInt("playerCount",1)} از $requiredPlayers بازیکن • $attempt از $waitSeconds ثانیه"
                                if(attempt<waitSeconds) delay(1000)
                            }
                            if(!matched) response="در مهلت $waitSeconds ثانیه ظرفیت بازی تکمیل نشد؛ صف پایان یافت."
                        } catch(_:Exception) {
                            serverConnected=false
                            response="اتصال به سرور برقرار نشد؛ سرور را روشن و آدرس را بررسی کن."
                        } finally { busy=false }
                    }
                },enabled=!busy,modifier=Modifier.fillMaxWidth().padding(top=14.dp)) {
                    Icon(Icons.Default.Search,null,modifier=Modifier.size(18.dp))
                    Text(if(busy) "در حال جستجو..." else "ورود به صف بازی")
                }
                OutlinedButton(onClick={runRequest("/api/profile") { profile=it; serverConnected=true; response="اتصال به سرور برقرار است." }},enabled=!busy,modifier=Modifier.fillMaxWidth().padding(top=7.dp)) { Text("آزمایش اتصال") }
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
                Text("اتاق خصوصی", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("ساخت اتاق یا ورود با کد شش‌رقمی", color=mutedColor, fontSize=11.sp)
                OutlinedTextField(value=game,onValueChange={game=it},label={Text("نام بازی")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    runRequest("/api/rooms/create", JSONObject().put("game", game)) { result ->
                        code = result.optString("code")
                        response = "اتاق ساخته شد. کد ورود: $code"
                    }
                }, enabled=!busy, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("＋ ساخت اتاق خصوصی") }
                Divider(Modifier.padding(vertical=12.dp), color=mutedColor.copy(alpha=.35f))
                OutlinedTextField(value=code,onValueChange={code=it.filter(Char::isDigit).take(6)},label={Text("کد اتاق")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    runRequest("/api/rooms/join", JSONObject().put("code", code)) { result ->
                        response = "وارد اتاق ${result.optString("code")} شدی. بازی: ${result.optString("game")}"
                    }
                }, enabled=!busy && code.length==6, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("ورود به اتاق") }
                Text("بازی خصوصی هیچ سکه یا جامی اضافه یا کم نمی‌کند.", color=mutedColor, fontSize=10.sp, modifier=Modifier.padding(top=10.dp))
            }
            "تنظیمات" -> {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Dns,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("اتصال به سرور و حساب", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                }
                Text("حساب: $username", color=textColor, modifier=Modifier.fillMaxWidth().padding(top=5.dp))
                OutlinedButton(onClick=onOpenUpdates,modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Icon(Icons.Default.SystemUpdate,null); Text("  بررسی و دریافت آپدیت بازی") }
                Surface(color=if(serverConnected) Color(0xFF173B2D) else panelColor,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,if(serverConnected) Color(0xFF55D99A) else mutedColor.copy(alpha=.35f)),modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                    Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Icon(if(serverConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,null,tint=if(serverConnected) Color(0xFF55D99A) else mutedColor)
                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                            Text(if(serverConnected) "اتصال برقرار است" else "سرور هنوز آزمایش نشده",color=textColor,fontWeight=FontWeight.Bold)
                            Text(if(serverConnected) "بازی به API برنامه PARTY X SERVER وصل است." else "برای بازی آنلاین، سرور را روشن و اتصال را آزمایش کن.",color=mutedColor,fontSize=10.sp)
                        }
                    }
                }
                OutlinedTextField(value=serverUrl,onValueChange={serverUrl=it},label={Text("آدرس سرور")},placeholder={Text("http://127.0.0.1:8787")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                Text("اگر هر دو برنامه روی یک گوشی هستند، آدرس 127.0.0.1 را نگه دار. برای گوشی دیگر، آدرس Wi-Fi نمایش‌داده‌شده در برنامه سرور را وارد کن.",color=mutedColor,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))
                Button(onClick={
                    PartyXApi.saveServer(context, serverUrl)
                    runRequest("/api/profile") { profile=it; serverConnected=true; response="اتصال برقرار شد؛ بازی به سرور متصل است." }
                }, modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                    Icon(Icons.Default.WifiTethering,null,modifier=Modifier.size(18.dp))
                    Text("  ذخیره و آزمایش اتصال")
                }
                Surface(color=panelColor,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.25f)),modifier=Modifier.fillMaxWidth().padding(top=12.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette,null,tint=OnlineGold,modifier=Modifier.size(20.dp))
                            Text("ظاهر و صدا", color=OnlineGold, fontWeight=FontWeight.Bold, modifier=Modifier.padding(start=8.dp))
                        }
                        Row(Modifier.fillMaxWidth().padding(top=10.dp,bottom=6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (lightTheme) "حالت روشن" else "حالت تاریک", color = textColor, fontWeight = FontWeight.Bold)
                                Text("ظاهر برنامه را تغییر بده؛ انتخابت ذخیره می‌شود.", color = mutedColor, fontSize = 10.sp)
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
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top=14.dp,bottom=6.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Security,null,tint=OnlineGold,modifier=Modifier.size(20.dp))
                    Text("امنیت حساب", color=OnlineGold, fontWeight=FontWeight.Bold, modifier=Modifier.padding(start=8.dp))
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
                        Text("پس از کد بازیابی، رمز دومرحله‌ای هم لازم می‌شود.", color=mutedColor, fontSize=10.sp)
                    }
                    Switch(checked=twoFactorEnabled, onCheckedChange={enabled ->
                        runRequest("/api/auth/two-factor",JSONObject().put("enabled",enabled)) { result ->
                            twoFactorEnabled=result.optBoolean("twoFactorEnabled")
                            response=if(twoFactorEnabled) "رمز دومرحله‌ای فعال شد." else "رمز دومرحله‌ای غیرفعال شد."
                        }
                    })
                }
                OutlinedTextField(value=currentPassword,onValueChange={currentPassword=it},label={Text("رمز فعلی (در صورت وجود)")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=6.dp))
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
                    Text("لول ${it.optInt("level")}  •  ${it.optInt("coins")} سکه  •  ${it.optInt("trophies")} جام", color=textColor, modifier=Modifier.padding(10.dp))
                }
            }
            "پروفایل" -> {
                Text("پروفایل بازیکن", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                profile?.let { p ->
                    val xp = p.optInt("xp")
                    val level = p.optInt("level",1)
                    val progress = (xp % 100) / 100f
                    Surface(color=panelColor,shape=RoundedCornerShape(22.dp),border=BorderStroke(1.dp,OnlineGold.copy(alpha=.45f)),modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Surface(color=OnlineGold.copy(alpha=.18f),shape=RoundedCornerShape(18.dp),border=BorderStroke(2.dp,OnlineGold)) { Text(selectedAvatar,fontSize=34.sp,modifier=Modifier.padding(12.dp)) }
                                Column(Modifier.weight(1f).padding(start=12.dp)) {
                                    Text(p.optString("displayName",p.optString("username")),color=textColor,fontWeight=FontWeight.Black,fontSize=18.sp)
                                    Text("@${p.optString("username")}",color=mutedColor,fontSize=11.sp)
                                    Text("سطح $level",color=OnlineGold,fontWeight=FontWeight.Bold,fontSize=13.sp)
                                }
                                Icon(Icons.Default.EmojiEvents,null,tint=OnlineGold,modifier=Modifier.size(30.dp))
                            }
                            Text("$xp XP  •  ${100-(xp%100)} XP تا سطح بعدی",color=mutedColor,fontSize=11.sp,modifier=Modifier.padding(top=12.dp))
                            LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().padding(top=5.dp),color=OnlineGold,trackColor=mutedColor.copy(alpha=.2f))
                            Row(Modifier.fillMaxWidth().padding(top=14.dp),horizontalArrangement=Arrangement.SpaceBetween) {
                                Column { Text("بردها",color=mutedColor,fontSize=10.sp); Text(p.optInt("wins").toString(),color=textColor,fontWeight=FontWeight.Black,fontSize=18.sp) }
                                Column { Text("باخت‌ها",color=mutedColor,fontSize=10.sp); Text(p.optInt("losses").toString(),color=textColor,fontWeight=FontWeight.Black,fontSize=18.sp) }
                                Column { Text("جام‌ها",color=mutedColor,fontSize=10.sp); Text(p.optInt("trophies").toString(),color=OnlineGold,fontWeight=FontWeight.Black,fontSize=18.sp) }
                                Column { Text("سکه",color=mutedColor,fontSize=10.sp); Text(p.optInt("coins").toString(),color=OnlineGold,fontWeight=FontWeight.Black,fontSize=18.sp) }
                            }
                        }
                    }
                    Text("آواتار پروفایل",color=OnlineGold,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().padding(top=16.dp,bottom=6.dp))
                    Text("یکی از ۲۰ تصویر نمایه را انتخاب کن؛ انتخاب روی همین دستگاه ذخیره می‌شود.",color=mutedColor,fontSize=10.sp,modifier=Modifier.fillMaxWidth().padding(bottom=7.dp))
                    avatarOptions.chunked(5).forEach { avatarRow ->
                        Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                            avatarRow.forEach { avatar ->
                                Surface(
                                    modifier=Modifier.weight(1f).aspectRatio(1f).clickable {
                                        selectedAvatar=avatar
                                        context.getSharedPreferences("partyx_profile",Context.MODE_PRIVATE).edit().putString("avatar",avatar).apply()
                                    },
                                    color=if(selectedAvatar==avatar) OnlineGold.copy(alpha=.24f) else panelColor,
                                    shape=RoundedCornerShape(13.dp),
                                    border=BorderStroke(if(selectedAvatar==avatar) 2.dp else 1.dp,if(selectedAvatar==avatar) OnlineGold else mutedColor.copy(alpha=.25f))
                                ) { Box(contentAlignment=Alignment.Center) { Text(avatar,fontSize=25.sp) } }
                            }
                            repeat(5-avatarRow.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Text("آیتم‌های خریداری‌شده",color=OnlineGold,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().padding(top=16.dp,bottom=6.dp))
                    val inventory = p.optJSONArray("inventory")
                    if(inventory==null || inventory.length()==0) Text("هنوز آیتمی نخریده‌ای؛ از فروشگاه قاب و نشان بخر.",color=mutedColor,fontSize=11.sp)
                    else (0 until inventory.length()).forEach { index ->
                        val itemId = inventory.optString(index)
                        val isFrame = itemId.startsWith("frame_")
                        val isBadge = itemId.startsWith("badge_")
                        val equipped = if(isFrame) p.optString("equippedFrame") == itemId else if(isBadge) p.optString("equippedBadge") == itemId else false
                        Row(Modifier.fillMaxWidth().padding(vertical=4.dp).shadow(6.dp,RoundedCornerShape(12.dp)).background(panelColor,RoundedCornerShape(12.dp)).border(1.dp,OnlineGold.copy(alpha=.20f),RoundedCornerShape(12.dp)).padding(9.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("✦  $itemId",color=textColor,modifier=Modifier.weight(1f),fontSize=11.sp)
                            if(isFrame || isBadge) OutlinedButton(onClick={
                                runRequest("/api/profile/equip",JSONObject().put("itemId",itemId)) { result ->
                                    profile=result.optJSONObject("profile") ?: profile
                                    profile?.let(onProfileUpdated)
                                    response="آیتم روی پروفایلت فعال شد."
                                }
                            },enabled=!busy && !equipped,contentPadding=PaddingValues(horizontal=9.dp,vertical=2.dp)) { Text(if(equipped) "فعال" else "استفاده",fontSize=10.sp) }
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
        if (response.isNotBlank()) Text(response, color=if(response.contains("برقرار شد") || response.contains("ساخته شد") || response.contains("اضافه شد")) Color(0xFF65D88A) else textColor, fontSize=12.sp, modifier=Modifier.padding(top=12.dp))
    }
}
