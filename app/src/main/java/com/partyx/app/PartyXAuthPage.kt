package com.partyx.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject

private val AuthGold = Color(0xFFFFC629)
private val AuthInk = Color(0xFF2C2416)
private val AuthMuted = Color(0xFF8A7B61)

@Composable
fun PartyXAuthPage(onAuthenticated: () -> Unit, connectionMessage: String = "", lightTheme: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val page = if (lightTheme) Color(0xFFFFFAEF) else Color(0xFF15130F)
    val panel = if (lightTheme) Color.White else Color(0xFF242018)
    val ink = if (lightTheme) AuthInk else Color(0xFFFFF6E3)
    val muted = if (lightTheme) AuthMuted else Color(0xFFB9AA8D)
    val line = if (lightTheme) Color(0xFFEDE3CF) else Color(0xFF4C4230)
    var mode by remember { mutableStateOf("ورود") }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var needsTwoFactor by remember { mutableStateOf(false) }
    var createdRecoveryCode by remember { mutableStateOf("") }
    var usePassword by remember { mutableStateOf(false) }
    var server by remember { mutableStateOf(PartyXApi.server(context)) }
    var showServerSettings by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showRecovery by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val motion = rememberInfiniteTransition(label = "authHero")
    val pulse by motion.animateFloat(.96f, 1.04f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "authPulse")

    Column(
        Modifier.fillMaxSize().background(page).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 19.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Surface(
                    modifier = Modifier.size(43.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = AuthGold,
                    shadowElevation = 5.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SportsEsports, null, tint = AuthInk, modifier = Modifier.size(25.dp))
                    }
                }
                Column {
                    Text("PARTY X", color = ink, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                    Text("بازی‌های گروهی، یک‌جا", color = muted, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Surface(
                color = if (lightTheme) Color(0xFFFFF1CF) else Color(0xFF302817),
                shape = CircleShape,
                border = BorderStroke(1.dp, AuthGold.copy(alpha = .45f))
            ) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, null, tint = AuthGold, modifier = Modifier.size(14.dp))
                    Text("  حساب امن", color = if (lightTheme) AuthInk else Color(0xFFFFE7A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Surface(
            Modifier.fillMaxWidth(),
            color = Color.Transparent,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 7.dp
        ) {
            Column(
                Modifier.background(
                    Brush.linearGradient(
                        if (lightTheme) listOf(Color(0xFFFFEFC2), Color(0xFFFFD66E), Color(0xFFFFB94D))
                        else listOf(Color(0xFF493719), Color(0xFF342713), Color(0xFF211A10))
                    ),
                    RoundedCornerShape(26.dp)
                ).padding(19.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color.White.copy(alpha = .30f), shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Groups, null, tint = if (lightTheme) Color(0xFF75500E) else Color(0xFFFFD978), modifier = Modifier.size(14.dp))
                            Text("  فضای بازی گروهی", color = if (lightTheme) Color(0xFF75500E) else Color(0xFFFFE7B0), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Stars, null, tint = if (lightTheme) Color(0xFF8A5B08) else Color(0xFFFFD978), modifier = Modifier.size(25.dp))
                }
                Text("بازی از همین‌جا شروع می‌شه!", color = if (lightTheme) Color(0xFF62430C) else Color(0xFFFFE7A8), fontSize = 21.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 13.dp))
                Text("وارد حساب شو یا در چند لحظه حساب تازه بساز.", color = if (lightTheme) Color(0xFF795C27) else Color(0xFFE0C88F), fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                Row(Modifier.padding(top = 15.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("منچ", "مافیا", "اونو", "نقاشی").forEach { game ->
                        Surface(color = Color.White.copy(alpha = .28f), shape = RoundedCornerShape(9.dp)) {
                            Text(game, color = if (lightTheme) Color(0xFF75500E) else Color(0xFFFFE7B0), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(17.dp))

        Surface(Modifier.fillMaxWidth(), color = panel, shape = RoundedCornerShape(30.dp), border = BorderStroke(1.dp, line), shadowElevation = 12.dp) {
            Column(Modifier.padding(19.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (mode == "ورود") "خوش برگشتی!" else "حساب تازه بساز", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Black)
                        Text(if (mode == "ورود") "برای ادامه، اطلاعات ورودت را وارد کن." else "شناسه و نام نمایشی خودت را انتخاب کن.", color = muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Surface(color = if (lightTheme) Color(0xFFFFF1CF) else Color(0xFF493719), shape = RoundedCornerShape(14.dp)) {
                        Icon(if (mode == "ورود") Icons.Default.Login else Icons.Default.PersonAdd, null,
                            tint = AuthGold, modifier = Modifier.padding(11.dp).size(20.dp))
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                        .background(if (lightTheme) Color(0xFFFFF2D3) else Color(0xFF191711)).padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf("ورود", "ساخت حساب").forEach { item ->
                        val selected = mode == item
                        Surface(
                            Modifier.weight(1f).height(47.dp).clickable {
                                mode = item; message = ""; needsTwoFactor = false; password = ""; showPassword = false
                            },
                            color = if (selected) AuthGold else Color.Transparent,
                            shape = RoundedCornerShape(13.dp),
                            shadowElevation = if (selected) 2.dp else 0.dp
                        ) {
                            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (item == "ورود") Icons.Default.Login else Icons.Default.PersonAdd, null,
                                    tint = if (selected) AuthInk else muted, modifier = Modifier.size(16.dp))
                                Text("  $item", color = if (selected) AuthInk else muted, fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Medium)
                            }
                        }
                    }
                }
                AnimatedVisibility(mode == "ساخت حساب", enter = fadeIn() + slideInVertically { -it / 5 }) {
                    AuthInput(displayName, { displayName = it }, "نامی که دیگران می‌بینند", Icons.Default.Badge, lightTheme)
                }
                AuthInput(username, { username = it }, "شناسه کاربری انگلیسی", Icons.Default.AlternateEmail, lightTheme)
                if (mode == "ورود") {
                    OutlinedTextField(
                        value = recoveryCode, onValueChange = { recoveryCode = it.uppercase() }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("کد بازیابی حساب") }, leadingIcon = { Icon(Icons.Default.VpnKey, null) },
                        visualTransformation = if (showRecovery) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { showRecovery = !showRecovery }) { Icon(if (showRecovery) Icons.Default.VisibilityOff else Icons.Default.Visibility, null) } },
                        shape = RoundedCornerShape(15.dp), colors = authFieldColors(lightTheme)
                    )
                }
                AnimatedVisibility((mode == "ورود" && needsTwoFactor) || (mode == "ساخت حساب" && usePassword), enter = fadeIn() + slideInVertically { -it / 5 }) {
                    OutlinedTextField(
                        value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text(if (mode == "ورود") "رمز دومرحله‌ای" else "رمز عبور (حداقل ۸ نویسه)") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { showPassword = !showPassword }) { Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null) } },
                        shape = RoundedCornerShape(15.dp), colors = authFieldColors(lightTheme)
                    )
                }
                if (mode == "ساخت حساب") {
                    Surface(color = if (lightTheme) Color(0xFFFFF7E5) else Color(0xFF302817), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, line)) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = usePassword, onCheckedChange = { usePassword = it; password = ""; showPassword = false }, colors = CheckboxDefaults.colors(checkedColor = AuthGold, checkmarkColor = AuthInk))
                            Column(Modifier.weight(1f)) {
                                Text("فعال‌سازی رمز دومرحله‌ای", color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("اختیاری؛ امنیت بیشتر برای ورودهای بعدی", color = muted, fontSize = 9.sp)
                            }
                            Icon(Icons.Default.Security, null, tint = AuthGold, modifier = Modifier.size(19.dp))
                        }
                    }
                }
                TextButton(onClick = { showServerSettings = !showServerSettings }, modifier = Modifier.align(Alignment.End)) {
                    Icon(Icons.Default.Tune, null, tint = muted, modifier = Modifier.size(14.dp))
                    Text(if (showServerSettings) "بستن تنظیمات سرور" else "تنظیم آدرس سرور", color = muted, fontSize = 9.sp)
                }
                AnimatedVisibility(showServerSettings, enter = fadeIn() + slideInVertically { -it / 4 }) {
                    Column {
                        OutlinedTextField(value = server, onValueChange = { server = it }, label = { Text("نشانی سرور") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), colors = authFieldColors(lightTheme))
                        Text("این مقدار را فقط هنگام تغییر سرور ویرایش کن.", color = muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
                Button(
                    onClick = {
                        PartyXApi.saveServer(context, server)
                        scope.launch {
                            busy = true; message = ""
                            try {
                                val body = JSONObject().put("username", username.trim()).put("password", if (mode == "ساخت حساب" && !usePassword) "" else if (mode == "ورود" && !needsTwoFactor) "" else password)
                                if (mode == "ساخت حساب") body.put("displayName", displayName.trim()) else body.put("recoveryCode", recoveryCode.trim())
                                val result = PartyXApi.authenticate(context, if (mode == "ساخت حساب") "/api/auth/register" else "/api/auth/login", body)
                                if (result.optBoolean("success")) {
                                    PartyXApi.saveSession(context, result.optString("username"), result.optString("token"))
                                    if (result.has("recoveryCode")) createdRecoveryCode = result.optString("recoveryCode") else onAuthenticated()
                                } else if (result.optString("error") == "two_factor_required" || result.optString("error") == "password_required") {
                                    needsTwoFactor = true
                                    message = "کد بازیابی پذیرفته شد؛ رمز دومرحله‌ای را وارد کن."
                                } else message = when (result.optString("error")) {
                                    "username_taken" -> "این شناسه قبلاً انتخاب شده است."
                                    "username_invalid" -> "شناسه باید ۳ تا ۲۰ نویسه و شامل حروف انگلیسی، عدد یا _ باشد."
                                    "display_name_invalid" -> "نام نمایشی باید دست‌کم ۲ نویسه داشته باشد."
                                    "password_too_short" -> "رمز عبور باید حداقل ۸ نویسه باشد."
                                    "password_required" -> "برای این حساب رمز لازم است."
                                    "wrong_password" -> "رمز واردشده درست نیست."
                                    "wrong_recovery_code" -> "کد بازیابی با این حساب مطابقت ندارد."
                                    "wrong_two_factor" -> "رمز دومرحله‌ای درست نیست."
                                    "account_not_found" -> "حسابی با این شناسه پیدا نشد."
                                    "registration_disabled" -> "ثبت حساب جدید فعلاً غیرفعال است."
                                    "account_banned" -> "دسترسی این حساب توسط مدیریت محدود شده است."
                                    else -> "ورود انجام نشد: ${result.optString("error")}"
                                }
                            } catch (e: Exception) { message = PartyXApi.connectionHint(context) }
                            finally { busy = false }
                        }
                    },
                    enabled = !busy && username.isNotBlank() && (mode == "ورود" || displayName.trim().length >= 2) &&
                        (mode == "ورود" || !usePassword || password.length >= 8) &&
                        (mode != "ورود" || recoveryCode.isNotBlank()) && ((mode != "ورود" || !needsTwoFactor) || password.isNotBlank()),
                    modifier = Modifier.fillMaxWidth().height(56.dp).shadow(5.dp, RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = AuthGold, contentColor = AuthInk, disabledContainerColor = Color(0xFF806B3D)),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp, color = AuthInk)
                    else {
                        Icon(if (mode == "ورود") Icons.Default.ArrowForward else Icons.Default.RocketLaunch, null, modifier = Modifier.size(18.dp))
                        Text(if (mode == "ورود") "  ورود به دنیای بازی" else "  ساخت حساب و شروع", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
                if (message.isNotBlank()) AuthNotice(message, lightTheme, false)
                if (connectionMessage.isNotBlank()) AuthNotice(connectionMessage, lightTheme, true)
                Text("کد بازیابی کلید ورود توست؛ آن را محرمانه نگه دار.", color = muted, fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
        Text("با هم بازی کن؛ خاطره بساز.", color = muted, fontSize = 9.sp, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
    }
    if (createdRecoveryCode.isNotBlank()) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = panel,
            title = { Text("کد ورود بعدی‌ات", color = AuthGold, fontWeight = FontWeight.Black) },
            text = {
                Column {
                    Text("این کد را همین حالا در جایی امن یادداشت کن. بعداً برای ورود به آن نیاز داری.", color = ink)
                    Spacer(Modifier.height(12.dp))
                    Surface(color = if (lightTheme) Color(0xFFFFF7E5) else Color(0xFF191711), shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, AuthGold.copy(alpha = .5f)), modifier = Modifier.fillMaxWidth()) {
                        Text(createdRecoveryCode, color = AuthGold, fontWeight = FontWeight.Black, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(13.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { createdRecoveryCode = ""; onAuthenticated() }) { Text("کد را ذخیره کردم", color = AuthGold) } }
        )
    }
}

@Composable
private fun AuthInput(value: String, onValueChange: (String) -> Unit, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, lightTheme: Boolean) {
    OutlinedTextField(value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(label) }, leadingIcon = { Icon(icon, null) }, shape = RoundedCornerShape(15.dp), colors = authFieldColors(lightTheme))
}

@Composable
private fun authFieldColors(lightTheme: Boolean) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AuthGold, unfocusedBorderColor = if (lightTheme) Color(0xFFD8C9A8) else Color(0xFF665638),
    focusedLabelColor = AuthGold, unfocusedLabelColor = if (lightTheme) AuthMuted else Color(0xFFB9AA8D),
    cursorColor = AuthGold, focusedTextColor = if (lightTheme) AuthInk else Color(0xFFFFF6E3), unfocusedTextColor = if (lightTheme) AuthInk else Color(0xFFFFF6E3),
    focusedLeadingIconColor = AuthGold, unfocusedLeadingIconColor = if (lightTheme) AuthMuted else Color(0xFFB9AA8D),
    focusedTrailingIconColor = AuthGold, unfocusedTrailingIconColor = if (lightTheme) AuthMuted else Color(0xFFB9AA8D)
)

@Composable
private fun AuthNotice(message: String, lightTheme: Boolean, connection: Boolean) {
    val fg = if (lightTheme) Color(0xFF6D4820) else Color(0xFFFFD8C8)
    val bg = when {
        lightTheme && connection -> Color(0xFFFFF2D9)
        lightTheme -> Color(0xFFFFE8E2)
        connection -> Color(0xFF3B321F)
        else -> Color(0xFF49271F)
    }
    val edge = if (connection) Color(0xFFB88A32) else Color(0xFFC56B52)
    Surface(color = bg, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, edge.copy(alpha = .45f)), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (connection) Icons.Default.CloudOff else Icons.Default.Info, null, tint = AuthGold, modifier = Modifier.size(17.dp))
            Text(message, color = fg, fontSize = 10.sp, modifier = Modifier.padding(start = 7.dp))
        }
    }
}
