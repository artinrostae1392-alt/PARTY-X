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
    onApplyEndpoint: (String) -> Unit
) {
    val gold = Color(0xFF4DE1E8)
    val cream = Color(0xFFF3F6FF)
    val muted = Color(0xFF9AAAC5)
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
            Brush.verticalGradient(listOf(Color(0xFF1B3154), Color(0xFF0D172B), Color(0xFF080D1C)))
        )
    ) {
        Box(Modifier.fillMaxWidth().height(220.dp).align(Alignment.TopCenter).background(
            Brush.verticalGradient(listOf(Color(0xFF3D4F91).copy(alpha = .30f), Color.Transparent))
        ))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(CircleShape).clickable { showConnection = !showConnection }
                        .background(Color(0xFF17233B).copy(alpha = .68f))
                        .border(1.dp, gold.copy(alpha = .24f), CircleShape)
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Tune, null, tint = muted, modifier = Modifier.size(14.dp))
                    Text("اتصال", color = muted, fontSize = 9.sp, modifier = Modifier.padding(start = 5.dp))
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
                        .background(Color(0xFF151F35), RoundedCornerShape(18.dp))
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
                            focusedBorderColor = gold, unfocusedBorderColor = Color(0xFF755735),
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
                        colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF281707)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                        Text("  ذخیره و تلاش مجدد", fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                Box(
                    Modifier.size(194.dp).graphicsLayer { scaleX = orbit; scaleY = orbit }
                        .border(1.dp, gold.copy(alpha = .20f), CircleShape)
                )
                Box(
                    Modifier.size(160.dp).graphicsLayer { scaleX = glow; scaleY = glow }
                        .border(1.dp, gold.copy(alpha = .32f), CircleShape)
                )
                Box(
                    Modifier.size(122.dp).shadow(22.dp, RoundedCornerShape(34.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFFFE6A0), Color(0xFFD99A30), Color(0xFF704318))), RoundedCornerShape(34.dp))
                        .padding(3.dp).background(Color(0xFF24170C), RoundedCornerShape(31.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, null, tint = gold, modifier = Modifier.size(48.dp))
                        Text("PX", color = cream, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                }
                CircularProgressIndicator(
                    modifier = Modifier.size(207.dp),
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
            Text("THE GOLDEN GAME LOUNGE", color = Color(0xFFD4B77F), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(30.dp))
            Text("در حال آماده‌سازی دنیای بازی$dots", color = cream, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("اتصال امن و دریافت اطلاعات اولیه", color = muted, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
            Spacer(Modifier.weight(1f))
            Text("PLAY TOGETHER  •  PARTY X", color = Color(0xFF8F7555), fontSize = 8.sp, letterSpacing = 1.5.sp)
        }
    }
}
