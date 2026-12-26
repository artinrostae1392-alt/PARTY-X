package com.partyx.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun PartyXLoadingPage(
    currentEndpoint: String,
    onApplyEndpoint: (String) -> Unit,
    onConnectionSettingsVisibilityChanged: (Boolean) -> Unit,
    lightTheme: Boolean = true
) {
    val gold = Color(0xFFFFC629)
    val page = if (lightTheme) Color(0xFFFFFAEF) else Color(0xFF15130F)
    val panel = if (lightTheme) Color.White else Color(0xFF242018)
    val ink = if (lightTheme) Color(0xFF282318) else Color(0xFFFFF6E3)
    val muted = if (lightTheme) Color(0xFF897B62) else Color(0xFFB9AA8D)
    val border = if (lightTheme) Color(0xFFEDE3CF) else Color(0xFF4C4230)
    var showConnection by remember { mutableStateOf(false) }
    var endpoint by remember(currentEndpoint) { mutableStateOf(currentEndpoint) }
    var hint by remember { mutableStateOf("") }
    var dots by remember { mutableIntStateOf(0) }
    val motion = rememberInfiniteTransition(label = "pxStartup")
    val pulse by motion.animateFloat(
        .96f, 1.04f,
        infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "startupPulse"
    )
    BackHandler(enabled = showConnection) {
        showConnection = false
        onConnectionSettingsVisibilityChanged(false)
    }

    LaunchedEffect(showConnection) {
        if (!showConnection) {
            while (true) {
                dots = (dots + 1) % 4
                delay(420)
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFFCF5), Color(0xFFFFF3D8), Color(0xFFFFE7B0)) else listOf(Color(0xFF17140F), Color(0xFF211A10), Color(0xFF302516))))) {
        Box(
            Modifier.fillMaxWidth().height(270.dp).align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(gold.copy(alpha = if (lightTheme) .25f else .10f), Color.Transparent)))
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 23.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
                    .background(panel.copy(alpha = if (lightTheme) .88f else .96f))
                    .border(1.dp, border, RoundedCornerShape(19.dp))
                    .padding(horizontal = 13.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(modifier = Modifier.size(38.dp), shape = RoundedCornerShape(12.dp), color = gold) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SportsEsports, null, tint = Color(0xFF49330A), modifier = Modifier.size(22.dp))
                    }
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("PARTY X", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                    Text("ورود به دنیای بازی‌های گروهی", color = muted, fontSize = 9.sp)
                }
                Surface(
                    Modifier.size(38.dp).clickable {
                        val opening = !showConnection
                        showConnection = opening
                        onConnectionSettingsVisibilityChanged(opening)
                    },
                    color = if (lightTheme) Color(0xFFFFF1CF) else Color(0xFF302817),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, gold.copy(alpha = .35f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Tune, null, tint = gold, modifier = Modifier.size(19.dp))
                    }
                }
            }

            AnimatedVisibility(showConnection, enter = fadeIn(), exit = fadeOut()) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(20.dp))
                        .background(panel).border(1.dp, border, RoundedCornerShape(20.dp)).padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("تغییر آدرس اتصال", color = ink, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            showConnection = false
                            onConnectionSettingsVisibilityChanged(false)
                        }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "بستن تنظیم اتصال", tint = muted, modifier = Modifier.size(17.dp))
                        }
                    }
                    Text("تا وقتی این بخش باز است، تلاش اتصال متوقف می‌ماند.", color = muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                    OutlinedTextField(
                        value = endpoint,
                        onValueChange = { endpoint = it; hint = "" },
                        singleLine = true,
                        label = { Text("آدرس سرور") },
                        placeholder = { Text("http://192.168.1.10:8787") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gold, unfocusedBorderColor = border,
                            focusedLabelColor = gold, cursorColor = gold,
                            focusedTextColor = ink, unfocusedTextColor = ink
                        )
                    )
                    if (hint.isNotBlank()) Text(hint, color = Color(0xFFCE654B), fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
                    Button(
                        onClick = {
                            val value = endpoint.trim().trimEnd('/')
                            if ((value.startsWith("http://") || value.startsWith("https://")) && value.length >= 12) {
                                onApplyEndpoint(value)
                                hint = "آدرس ذخیره شد؛ در حال بررسی..."
                                showConnection = false
                                onConnectionSettingsVisibilityChanged(false)
                            } else hint = "آدرس معتبر نیست؛ با http:// یا https:// وارد کن."
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF30220B)),
                        shape = RoundedCornerShape(13.dp)
                    ) { Text("ذخیره و اتصال", fontWeight = FontWeight.Black) }
                }
            }

            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(190.dp)) {
                Box(
                    Modifier.size(164.dp).graphicsLayer { scaleX = if (showConnection) 1f else pulse; scaleY = if (showConnection) 1f else pulse }
                        .border(1.dp, gold.copy(alpha = .24f), CircleShape)
                )
                Box(Modifier.size(137.dp).border(1.dp, gold.copy(alpha = .38f), CircleShape))
                Box(
                    Modifier.size(112.dp).clip(RoundedCornerShape(32.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFFFE58B), gold, Color(0xFFF39A19)))),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SportsEsports, null, tint = Color(0xFF49330A), modifier = Modifier.size(43.dp))
                        Text("PARTY", color = Color(0xFF49330A), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.7.sp)
                    }
                }
                if (!showConnection) CircularProgressIndicator(
                    Modifier.size(186.dp), color = gold,
                    trackColor = gold.copy(alpha = .10f), strokeWidth = 2.5.dp
                )
            }
            Spacer(Modifier.height(19.dp))
            Text(if (showConnection) "تنظیم آدرس سرور" else "همه‌چیز برای بازی آماده می‌شود", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Text(if (showConnection) "اتصال پس از بستن این بخش از سر گرفته می‌شود." else "لطفاً چند لحظه صبر کن${"•".repeat(dots)}", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
            Spacer(Modifier.height(25.dp))
            Surface(
                Modifier.fillMaxWidth(),
                color = panel,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, border),
                shadowElevation = 7.dp
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = if (lightTheme) Color(0xFFFFF1CF) else Color(0xFF302817), shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.Hub, null, tint = gold, modifier = Modifier.padding(8.dp).size(18.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(if (showConnection) "اتصال موقتاً متوقف است" else "در حال برقراری ارتباط", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text(if (showConnection) "پس از بستن تنظیمات دوباره آغاز می‌شود" else "آماده‌سازی سرویس بازی", color = muted, fontSize = 9.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        if (!showConnection) CircularProgressIndicator(Modifier.size(18.dp), color = gold, strokeWidth = 2.dp)
                    }
                    HorizontalDivider(color = border)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, null, tint = gold, modifier = Modifier.size(16.dp))
                        Text("اطلاعات حساب و اتصال امن حفظ می‌شوند", color = muted, fontSize = 9.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                    if (!showConnection) LinearProgressIndicator(
                        Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                        color = gold, trackColor = gold.copy(alpha = .13f)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text("PLAY TOGETHER  •  PARTY X", color = muted.copy(alpha = .7f), fontSize = 8.sp, letterSpacing = 1.7.sp)
        }
    }
}
