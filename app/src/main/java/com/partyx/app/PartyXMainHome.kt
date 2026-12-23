package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

@Composable
fun PartyXMainHome(
    username: String,
    profile: JSONObject?,
    onSelectGame: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    lightTheme: Boolean = true
) {
    val ink = if (lightTheme) Color(0xFF282318) else Color(0xFFFFF7E6)
    val muted = if (lightTheme) Color(0xFF897B62) else Color(0xFFC7B895)
    val paper = if (lightTheme) Color(0xFFFFFCF4) else Color(0xFF17140F)
    val card = if (lightTheme) Color.White else Color(0xFF282219)
    val stroke = if (lightTheme) Color(0xFFEDE3CF) else Color(0xFF4A402F)
    val gold = Color(0xFFFFC629)
    val games = listOf(
        Triple("مافیا", "♟", "۴ تا ۱۰ نفر"),
        Triple("منچ", "🎲", "۲ تا ۴ نفر"),
        Triple("اونو", "UNO", "۲ تا ۱۰ نفر"),
        Triple("نقاشی و حدس", "✎", "۲ تا ۸ نفر"),
        Triple("اسم و فامیل", "ش", "۲ تا ۸ نفر"),
        Triple("چهار در یک خط", "●", "۲ نفر"),
        Triple("دوز", "✕", "۲ نفر"),
        Triple("دار کلمات", "ABC", "۲ تا ۸ نفر")
    )
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFFCF5), Color(0xFFFFF5DF)) else listOf(Color(0xFF17140F), Color(0xFF100F0C))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Surface(color = if (lightTheme) Color(0xFFFFE9B4) else Color(0xFF3D2D13), shape = RoundedCornerShape(30.dp)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFB77B0C), modifier = Modifier.size(12.dp))
                        Text(" PARTY X  •  PLAY TOGETHER", color = Color(0xFF9B680B), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                }
                Text("سلام، ${username.ifBlank { "بازیکن" }}", color = ink, fontSize = 24.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("امروز کدوم رقابت رو شروع می‌کنی؟", color = muted, fontSize = 11.sp)
            }
            Surface(onClick = { onOpenPage("اعلان‌ها") }, shape = RoundedCornerShape(15.dp), color = card, border = BorderStroke(1.dp, stroke)) {
                Icon(Icons.Default.NotificationsNone, null, tint = ink, modifier = Modifier.padding(12.dp).size(21.dp))
            }
        }
        Surface(shape = RoundedCornerShape(25.dp), color = card, border = BorderStroke(1.dp, stroke), shadowElevation = 5.dp) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("سطح بازیکن", color = muted, fontSize = 10.sp)
                    Text("سطح ${(profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)}", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("سکه: ${profile?.optInt("coins")?.toString() ?: "—"}   •   جام: ${profile?.optInt("trophies")?.toString() ?: "—"}", color = muted, fontSize = 11.sp)
                }
                Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFFFE7A1), shadowElevation = 3.dp) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFF8A5A00), modifier = Modifier.padding(16.dp).size(33.dp))
                }
            }
        }
        Surface(
            onClick = { onOpenPage("اتاق خصوصی") },
            shape = RoundedCornerShape(25.dp),
            color = gold,
            shadowElevation = 8.dp
        ) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("بازی با دوستان", color = Color(0xFF76500D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("اتاق خصوصی بساز", color = Color(0xFF30220B), fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("کد اتاق را به دوستانت بده", color = Color(0xFF654A20), fontSize = 11.sp)
                }
                Icon(Icons.Default.MeetingRoom, null, tint = Color(0xFF76500D), modifier = Modifier.size(42.dp))
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌ها", color = ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("برای شروع، یک بازی انتخاب کن", color = muted, fontSize = 10.sp)
            }
            Text("۸ بازی", color = muted, fontSize = 10.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            games.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { item ->
                        val gameAccent = when (item.first) {
                            "مافیا" -> Color(0xFFE58A56)
                            "منچ" -> Color(0xFF43A58A)
                            "اونو" -> Color(0xFFE36B58)
                            "نقاشی و حدس" -> Color(0xFF8A78D8)
                            "اسم و فامیل" -> Color(0xFF4D9BC4)
                            "چهار در یک خط" -> Color(0xFFCE9A36)
                            "دوز" -> Color(0xFF6D9A69)
                            else -> Color(0xFFCE9A36)
                        }
                        Surface(
                            onClick = { onSelectGame(item.first) },
                            modifier = Modifier.weight(1f).height(126.dp),
                            shape = RoundedCornerShape(23.dp),
                            color = card,
                            border = BorderStroke(1.dp, stroke),
                            shadowElevation = 4.dp
                        ) {
                            Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Surface(shape = RoundedCornerShape(15.dp), color = gameAccent.copy(alpha = if (lightTheme) .15f else .22f), border = BorderStroke(1.dp, gameAccent.copy(alpha = .22f))) {
                                        Box(Modifier.size(43.dp), contentAlignment = Alignment.Center) {
                                            Text(item.second, color = gameAccent, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowOutward, null, tint = muted.copy(alpha = .7f), modifier = Modifier.size(16.dp))
                                }
                                Column {
                                    Text(item.first, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                    Text(item.third, color = muted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Surface(onClick = { onOpenPage("رویدادها") }, shape = RoundedCornerShape(18.dp), color = card, border = BorderStroke(1.dp, stroke)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, null, tint = gold)
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text("رویدادهای ویژه", color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("چالش‌ها و رقابت‌های تازه", color = muted, fontSize = 10.sp)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = muted)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
