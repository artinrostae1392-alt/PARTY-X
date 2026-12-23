package com.partyx.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun PartyXLoadingPage(
    currentEndpoint: String,
    onApplyEndpoint: (String) -> Unit,
    lightTheme: Boolean = true
) {
    val gold = Color(0xFFFFC857)
    val cream = if (lightTheme) Color(0xFF302719) else Color(0xFFFFF2D4)
    val muted = if (lightTheme) Color(0xFF806F54) else Color(0xFFC6AD78)
    val pageBackground = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF17130D)
    val panelBackground = if (lightTheme) Color.White else Color(0xFF282116)
    val panelBorder = if (lightTheme) Color(0xFFEED9A6) else Color(0xFF8B6B2B).copy(alpha = .42f)
    var showConnection by remember { mutableStateOf(false) }
    var endpoint by remember(currentEndpoint) { mutableStateOf(currentEndpoint) }
    var hint by remember { mutableStateOf("") }
    var dots by remember { mutableIntStateOf(0) }
    val motion = rememberInfiniteTransition(label = "loadingMotion")
    val glow by motion.animateFloat(0.94f, 1.06f, infiniteRepeatable(tween(1300), RepeatMode.Reverse), label = "glow")
    val orbit by motion.animateFloat(0.82f, 1.0f, infiniteRepeatable(tween(1700), RepeatMode.Reverse), label = "orbit")
    LaunchedEffect(Unit) {
        while (true) {
            dots = (dots + 1) % 4
            delay(430)
        }
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFF1D1), pageBackground, Color(0xFFFFFDF7)) else listOf(Color(0xFF211A0F), pageBackground, Color(0xFF100D08)))
        )
    ) {
        Box(Modifier.fillMaxWidth().height(220.dp).align(Alignment.TopCenter).background(
            Brush.verticalGradient(listOf(Color(0xFFFFC857).copy(alpha = if (lightTheme) .20f else .12f), Color.Transparent))
        ))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(CircleShape).clickable { showConnection = !showConnection }
                        .background(panelBackground.copy(alpha = .88f))
                        .border(1.dp, gold.copy(alpha = .24f), CircleShape)
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Tune, null, tint = muted, modifier = Modifier.size(14.dp))
                    Text("تنظیم IP سرور", color = muted, fontSize = 9.sp, modifier = Modifier.padding(start = 5.dp))
                }
            }

            AnimatedVisibility(
                visible = showConnection,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 8.dp)
                        .shadow(14.dp, RoundedCornerShape(18.dp))
                        .background(panelBackground, RoundedCornerShape(18.dp))
                        .border(1.dp, gold.copy(alpha = .40f), RoundedCornerShape(18.dp))
                        .padding(13.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Hub, null, tint = gold, modifier = Modifier.size(17.dp))
                        Text("تنظیم آدرس سرور", color = cream, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 7.dp))
                        Spacer(Modifier.weight(1f))
                        Text("پیشرفته", color = muted, fontSize = 9.sp)
                    }
                    Text("این بخش فقط برای تغییر آدرس اتصال است.", color = muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                    OutlinedTextField(
                        value = endpoint,
                        onValueChange = { endpoint = it; hint = "" },
                        singleLine = true,
                        label = { Text("آدرس IP یا دامنه سرور") },
                        placeholder = { Text("http://192.168.1.10:8787") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gold, unfocusedBorderColor = panelBorder,
                            focusedLabelColor = gold, cursorColor = gold,
                            focusedTextColor = cream, unfocusedTextColor = cream
                        )
                    )
                    if (hint.isNotBlank()) Text(hint, color = Color(0xFFFFB49A), fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                    Button(
                        onClick = {
                            val value = endpoint.trim().trimEnd('/')
                            if ((value.startsWith("http://") || value.startsWith("https://")) && value.length >= 12) {
                                onApplyEndpoint(value)
                                hint = "آدرس ذخیره شد؛ در حال بررسی اتصال..."
                                showConnection = false
                            } else hint = "آدرس معتبر نیست؛ با http:// یا https:// وارد کن."
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = if (lightTheme) Color(0xFF493716) else Color(0xFF17130D)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                        Text("  ذخیره و تلاش مجدد", fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(176.dp)) {
                Box(
                    Modifier.size(164.dp).graphicsLayer { scaleX = orbit; scaleY = orbit }
                        .border(1.dp, gold.copy(alpha = .20f), CircleShape)
                )
                Box(
                    Modifier.size(138.dp).graphicsLayer { scaleX = glow; scaleY = glow }
                        .border(1.dp, gold.copy(alpha = .32f), CircleShape)
                )
                Box(
                    Modifier.size(108.dp).shadow(22.dp, RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(gold, Color(0xFF4DE1E8), Color(0xFF151F35))), RoundedCornerShape(34.dp))
                        .padding(3.dp).background(if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF17130D), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, null, tint = gold, modifier = Modifier.size(48.dp))
                        Text("PX", color = cream, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                }
                CircularProgressIndicator(
                    modifier = Modifier.size(178.dp),
                    color = gold,
                    trackColor = gold.copy(alpha = .10f),
                    strokeWidth = 2.dp
                )
            }
            Spacer(Modifier.height(27.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("PARTY", color = cream, fontSize = 37.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                Text(" X", color = gold, fontSize = 43.sp, fontWeight = FontWeight.Black)
            }
            Text("ONLINE GAME ARENA", color = Color(0xFF9B83FF), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(30.dp))
            Surface(color=panelBackground,shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,gold.copy(alpha=.24f)),modifier=Modifier.fillMaxWidth().padding(horizontal=8.dp), shadowElevation = 8.dp) { Column(Modifier.padding(horizontal=18.dp,vertical=16.dp),horizontalAlignment=Alignment.CenterHorizontally) { Text("در حال آماده‌سازی دنیای بازی$dots", color = cream, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center); Text("بررسی همه آدرس‌های ذخیره‌شده و انتخاب سرور فعال", color = muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 7.dp)); LinearProgressIndicator(modifier=Modifier.fillMaxWidth().padding(top=14.dp),color=gold,trackColor=gold.copy(alpha=.12f)) } }
            Spacer(Modifier.weight(1f))
            Text("PLAY TOGETHER  •  PARTY X", color = muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
        }
    }
}
