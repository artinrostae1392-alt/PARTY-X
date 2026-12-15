package com.partyx.app

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject

private val OnlineGold = Color(0xFFFFC400)
private val OnlinePanel = Color(0xFF21140B)
private val OnlineCream = Color(0xFFFFF3D8)
private val OnlineMuted = Color(0xFFBDA987)

@Composable
fun PartyXOnlinePage(page: String, context: Context, selectedGame: String = "", onLogout: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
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

    fun runRequest(path: String, body: JSONObject? = null, onSuccess: (JSONObject) -> Unit = { response = it.toString() }) {
        scope.launch {
            busy = true
            response = ""
            try {
                val result = PartyXApi.request(context, path, body)
                if (result.has("error")) response = when(result.optString("error")) {
                    "invalid_code" -> "کد جایزه معتبر نیست."
                    "already_used" -> "این کد قبلاً برای این حساب استفاده شده است."
                    "room_not_found" -> "اتاقی با این کد پیدا نشد."
                    else -> "خطا: ${result.optString("error")}"
                } else onSuccess(result)
            } catch (e: Exception) {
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
    }

    Column(Modifier.fillMaxWidth().padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when (page) {
            "رتبه‌بندی" -> {
                Text("🏆 لیدربورد جام‌ها", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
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
                            Text("🏆 ${item.optInt("trophies")}", color=OnlineGold, fontWeight=FontWeight.Bold)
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
                        Text("✨", fontSize=26.sp)
                        Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                            Text(item.optString("name"), color=OnlineCream, fontWeight=FontWeight.Bold)
                            Text("استیکر متحرک اختصاصی", color=OnlineMuted, fontSize=10.sp)
                        }
                        Text("🪙 ${item.optInt("price")}", color=OnlineGold, fontWeight=FontWeight.Bold)
                    }
                }
                Text("خرید و نمایش فایل‌های استیکر هنوز به مرحله بعدی اتصال نیاز دارد.", color=OnlineMuted, fontSize=10.sp)
            }
            "کد جایزه" -> {
                Text("🎁 کد جایزه", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                OutlinedTextField(value=code,onValueChange={code=it},label={Text("کد جایزه")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    runRequest("/api/redeem", JSONObject().put("code", code)) { result ->
                        response = "${result.optInt("coinsAwarded")} سکه به حسابت اضافه شد."
                        code = ""
                    }
                }, enabled=!busy && code.isNotBlank(), modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text(if(busy) "در حال بررسی..." else "ثبت کد") }
            }
            "اتاق خصوصی" -> {
                Text("اتاق خصوصی", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("ساخت اتاق یا ورود با کد شش‌رقمی", color=OnlineMuted, fontSize=11.sp)
                OutlinedTextField(value=game,onValueChange={game=it},label={Text("نام بازی")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick=runRequest("/api/rooms/create", JSONObject().put("game", game)) { result ->
                    code = result.optString("code")
                    response = "اتاق ساخته شد. کد ورود: $code"
                }, enabled=!busy, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("＋ ساخت اتاق خصوصی") }
                Divider(Modifier.padding(vertical=12.dp), color=OnlineMuted.copy(alpha=.35f))
                OutlinedTextField(value=code,onValueChange={code=it.filter(Char::isDigit).take(6)},label={Text("کد اتاق")},singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick=runRequest("/api/rooms/join", JSONObject().put("code", code)) { result ->
                    response = "وارد اتاق ${result.optString("code")} شدی. بازی: ${result.optString("game")}"
                }, enabled=!busy && code.length==6, modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("ورود به اتاق") }
                Text("بازی خصوصی هیچ سکه یا جامی اضافه یا کم نمی‌کند.", color=OnlineMuted, fontSize=10.sp, modifier=Modifier.padding(top=10.dp))
            }
            "تنظیمات" -> {
                Text("اتصال و حساب", color=OnlineGold, fontSize=22.sp, fontWeight=FontWeight.Black)
                Text("حساب: $username", color=OnlineCream, modifier=Modifier.fillMaxWidth())
                OutlinedTextField(value=serverUrl,onValueChange={serverUrl=it},label={Text("آدرس سرور")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
                Button(onClick={
                    PartyXApi.saveServer(context, serverUrl)
                    runRequest("/api/profile") { profile=it; response="اتصال برقرار شد." }
                }, modifier=Modifier.fillMaxWidth().padding(top=10.dp)) { Text("ذخیره و آزمایش اتصال") }
                Divider(Modifier.padding(vertical=12.dp), color=OnlineMuted.copy(alpha=.35f))
                Text("امنیت حساب", color=OnlineGold, fontWeight=FontWeight.Bold)
                OutlinedTextField(value=currentPassword,onValueChange={currentPassword=it},label={Text("رمز فعلی (اگر فعال است)")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=6.dp))
                OutlinedTextField(value=newPassword,onValueChange={newPassword=it},label={Text("رمز جدید؛ خالی = غیرفعال‌کردن رمز")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=6.dp))
                Button(onClick={
                    runRequest("/api/auth/password",JSONObject().put("currentPassword",currentPassword).put("newPassword",newPassword)) {
                        response=if(it.optBoolean("passwordEnabled")) "رمز عبور فعال شد." else "رمز عبور غیرفعال شد."
                        currentPassword=""; newPassword=""
                    }
                },enabled=!busy && (newPassword.isEmpty() || newPassword.length>=8),modifier=Modifier.fillMaxWidth().padding(top=8.dp)) { Text("ذخیره تنظیم امنیتی") }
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
