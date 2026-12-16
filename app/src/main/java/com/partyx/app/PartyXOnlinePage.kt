package com.partyx.app

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
fun PartyXOnlinePage(page: String, context: Context, selectedGame: String = "", onLogout: () -> Unit = {}, onProfileUpdated: (JSONObject) -> Unit = {}) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val username = PartyXApi.username(context)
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
        if (page == "فروشگاه") runRequest("/api/shop") { result ->
            val array = result.optJSONArray("items")
            shop = if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }
        }
        if (page == "پروفایل") runRequest("/api/profile") { profile = it }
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
    Column(Modifier.fillMaxWidth().padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when (page) {
            "رتبه‌بندی" -> {
                Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.EmojiEvents, null, tint=OnlineGold, modifier=Modifier.size(25.dp)); Spacer(Modifier.width(7.dp)); Text("لیدربورد جام‌ها", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black) }
                Text("بازیکن دارای جام بیشتر در رتبه بالاتر قرار می‌گیرد.", color=OnlineMuted, fontSize=11.sp)
                Spacer(Modifier.height(12.dp))
                if (rows.isEmpty()) Text("هنوز بازیکنی در جدول ثبت نشده یا سرور در دسترس نیست.", color=OnlineCream)
                LazyColumn(Modifier.fillMaxWidth().heightIn(max=480.dp)) {
                    items(rows) { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical=4.dp).background(OnlinePanel, RoundedCornerShape(13.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                            Text("#${item.optInt("rank")}", color=OnlineGold, fontWeight=FontWeight.Black, modifier=Modifier.width(42.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.optString("username"), color=OnlineCream, fontWeight=FontWeight.Bold)
                                Text("لول ${item.optInt("level")}  •  ${item.optInt("wins")} برد", color=OnlineMuted, fontSize=10.sp)
                            }
                            Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.EmojiEvents, null, tint=OnlineGold, modifier=Modifier.size(17.dp)); Text(" ${item.optInt("trophies")}", color=OnlineGold, fontWeight=FontWeight.Bold) }
                        }
                    }
                }
            }
            "فروشگاه" -> {
                Text("فروشگاه PARTY X", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("استیکرهای ویژه با سکه خریداری می‌شوند.", color=OnlineMuted, fontSize=11.sp)
                Spacer(Modifier.height(10.dp))
                shop.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical=4.dp).background(OnlinePanel, RoundedCornerShape(14.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint=OnlineGold, modifier=Modifier.size(27.dp))
                        Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                            Text(item.optString("name"), color=OnlineCream, fontWeight=FontWeight.Bold)
                            Text("استیکر متحرک اختصاصی", color=OnlineMuted, fontSize=10.sp)
                        }
                        Row(verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.MonetizationOn, null, tint=OnlineGold, modifier=Modifier.size(18.dp)); Text(" ${item.optInt("price")}", color=OnlineGold, fontWeight=FontWeight.Bold) }
                    }
                }
                Text("خرید و نمایش فایل‌های استیکر هنوز به مرحله بعدی اتصال نیاز دارد.", color=OnlineMuted, fontSize=10.sp)
            }
            "بازی عمومی" -> {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Public,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("بازی عمومی",color=OnlineGold,fontSize=22.sp,fontWeight=FontWeight.Black)
                }
                Text("بازی انتخاب‌شده: $game",color=OnlineCream,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                Text("با شروع جستجو، بازی به سرور وصل می‌شود و حداکثر ۲۰ ثانیه برای پیدا کردن بازیکن منتظر می‌ماند.",color=OnlineMuted,fontSize=11.sp,modifier=Modifier.fillMaxWidth().padding(top=5.dp))
                Button(onClick={
                    scope.launch {
                        busy=true; response="در حال اتصال به سرور..."
                        try {
                            var matched=false
                            for(attempt in 1..20) {
                                val result=PartyXApi.request(context,"/api/rooms/public/join",JSONObject().put("game",game))
                                if(result.optBoolean("matched")) {
                                    matched=true
                                    response="بازیکن پیدا شد؛ اتاق ${result.optString("code")} آماده است. بازیکنان: ${result.optJSONArray("players")?.length() ?: 1}"
                                    break
                                }
                                serverConnected=true
                                response="در حال جستجوی بازیکن... $attempt/20 ثانیه"
                                if(attempt<20) delay(1000)
                            }
                            if(!matched) response="در ۲۰ ثانیه بازیکنی پیدا نشد. دوباره تلاش کن."
                        } catch(_:Exception) {
                            serverConnected=false
                            response="اتصال به سرور برقرار نشد؛ سرور را روشن و آدرس را بررسی کن."
                        } finally { busy=false }
                    }
                },enabled=!busy,modifier=Modifier.fillMaxWidth().padding(top=14.dp)) {
                    Icon(Icons.Default.Search,null,modifier=Modifier.size(18.dp))
                    Text(if(busy) "در حال جستجو..." else "شروع جستجوی بازی")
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
                Text("ساخت اتاق یا ورود با کد شش‌رقمی", color=OnlineMuted, fontSize=11.sp)
                OutlinedTextField(value=game,onValueChange={game=it},label={Text("نام بازی")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    runRequest("/api/rooms/create", JSONObject().put("game", game)) { result ->
                        code = result.optString("code")
                        response = "اتاق ساخته شد. کد ورود: $code"
                    }
                }, enabled=!busy, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("＋ ساخت اتاق خصوصی") }
                Divider(Modifier.padding(vertical=12.dp), color=OnlineMuted.copy(alpha=.35f))
                OutlinedTextField(value=code,onValueChange={code=it.filter(Char::isDigit).take(6)},label={Text("کد اتاق")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    runRequest("/api/rooms/join", JSONObject().put("code", code)) { result ->
                        response = "وارد اتاق ${result.optString("code")} شدی. بازی: ${result.optString("game")}"
                    }
                }, enabled=!busy && code.length==6, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("ورود به اتاق") }
                Text("بازی خصوصی هیچ سکه یا جامی اضافه یا کم نمی‌کند.", color=OnlineMuted, fontSize=10.sp, modifier=Modifier.padding(top=10.dp))
            }
            "تنظیمات" -> {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Dns,null,tint=OnlineGold,modifier=Modifier.size(25.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("اتصال به سرور و حساب", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                }
                Text("حساب: $username", color=OnlineCream, modifier=Modifier.fillMaxWidth().padding(top=5.dp))
                Surface(color=if(serverConnected) Color(0xFF173B2D) else OnlinePanel,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,if(serverConnected) Color(0xFF55D99A) else OnlineMuted.copy(alpha=.35f)),modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                    Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Icon(if(serverConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,null,tint=if(serverConnected) Color(0xFF55D99A) else OnlineMuted)
                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                            Text(if(serverConnected) "اتصال برقرار است" else "سرور هنوز آزمایش نشده",color=OnlineCream,fontWeight=FontWeight.Bold)
                            Text(if(serverConnected) "بازی به API برنامه PARTY X SERVER وصل است." else "برای بازی آنلاین، سرور را روشن و اتصال را آزمایش کن.",color=OnlineMuted,fontSize=10.sp)
                        }
                    }
                }
                OutlinedTextField(value=serverUrl,onValueChange={serverUrl=it},label={Text("آدرس سرور")},placeholder={Text("http://127.0.0.1:8787")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                Text("اگر هر دو برنامه روی یک گوشی هستند، آدرس 127.0.0.1 را نگه دار. برای گوشی دیگر، آدرس Wi-Fi نمایش‌داده‌شده در برنامه سرور را وارد کن.",color=OnlineMuted,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))
                Button(onClick={
                    PartyXApi.saveServer(context, serverUrl)
                    runRequest("/api/profile") { profile=it; serverConnected=true; response="اتصال برقرار شد؛ بازی به سرور متصل است." }
                }, modifier=Modifier.fillMaxWidth().padding(top=10.dp)) {
                    Icon(Icons.Default.WifiTethering,null,modifier=Modifier.size(18.dp))
                    Text("  ذخیره و آزمایش اتصال")
                }
                Divider(Modifier.padding(vertical=12.dp), color=OnlineMuted.copy(alpha=.35f))
                Text("امنیت حساب", color=OnlineGold, fontWeight=FontWeight.Bold)
                Text("کد بازیابی اختصاصی", color=OnlineCream, fontSize=12.sp, modifier=Modifier.padding(top=8.dp))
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
                Text("کد بازیابی برای این حساب یکتا است؛ با تغییر آن، کد قبلی فوراً باطل می‌شود.", color=OnlineMuted, fontSize=10.sp)
                Divider(Modifier.padding(vertical=10.dp), color=OnlineMuted.copy(alpha=.35f))
                Text("رمز دومرحله‌ای", color=OnlineCream, fontWeight=FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if(twoFactorEnabled) "فعال است" else "غیرفعال است", color=OnlineCream)
                        Text("پس از کد بازیابی، رمز دومرحله‌ای هم لازم می‌شود.", color=OnlineMuted, fontSize=10.sp)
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
                Divider(Modifier.padding(vertical=10.dp), color=OnlineMuted.copy(alpha=.35f))
                Text("نشست‌های فعال: $activeSessionCount", color=OnlineCream, modifier=Modifier.fillMaxWidth())
                Text("با این گزینه تمام دستگاه‌ها، از جمله همین دستگاه، از حساب خارج می‌شوند.", color=OnlineMuted, fontSize=10.sp)
                Button(onClick={
                    runRequest("/api/auth/sessions/revoke-all",JSONObject()) {
                        PartyXApi.clearSession(context)
                        onLogout()
                    }
                },enabled=!busy,modifier=Modifier.fillMaxWidth().padding(top=6.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF8A2828))) { Text("بیرون انداختن تمام نشست‌ها") }
                Button(onClick={ scope.launch { try { PartyXApi.request(context,"/api/auth/logout",JSONObject()) } catch (_:Exception) { }; PartyXApi.clearSession(context); onLogout() } },modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF8A2828))) { Text("خروج از حساب") }
                profile?.let {
                    Text("لول ${it.optInt("level")}  •  ${it.optInt("coins")} سکه  •  ${it.optInt("trophies")} جام", color=OnlineCream, modifier=Modifier.padding(10.dp))
                }
            }
            "پروفایل" -> {
                Text("پروفایل بازیکن", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                profile?.let { Text("${it.optString("username")}  •  لول ${it.optInt("level")}  •  ${it.optInt("coins")} سکه  •  ${it.optInt("trophies")} جام", color=OnlineCream) }
                    ?: Text("برای دریافت اطلاعات، سرور را در تنظیمات متصل کن.", color=OnlineMuted)
            }
            else -> {
                Text(page, color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("برای استفاده از امکانات آنلاین، اتصال سرور را از تنظیمات انجام بده.", color=OnlineCream)
            }
        }
        if (response.isNotBlank()) Text(response, color=if(response.contains("برقرار شد") || response.contains("ساخته شد") || response.contains("اضافه شد")) Color(0xFF65D88A) else OnlineCream, fontSize=12.sp, modifier=Modifier.padding(top=12.dp))
    }
}
