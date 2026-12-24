package com.partyx.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onlinePlayers: Int = 0,
    onSelectGame: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    lightTheme: Boolean = true
) {
    val ink = if (lightTheme) Color(0xFF282317) else Color(0xFFFFF8E8)
    val muted = if (lightTheme) Color(0xFF8A7B61) else Color(0xFFC7B895)
    val canvas = if (lightTheme) Color(0xFFFFFAF1) else Color(0xFF11100D)
    val card = if (lightTheme) Color.White else Color(0xFF211E18)
    val line = if (lightTheme) Color(0xFFEDE3D0) else Color(0xFF3B3529)
    val gold = Color(0xFFFFC52F)
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)
    val xp = (profile?.optInt("xp", 0) ?: 0).coerceAtLeast(0)
    val games = listOf(
        listOf("مافیا","♟","۴ تا ۱۰ نفر","نقش مخفی و استدلال","DF7958"),
        listOf("منچ","🎲","۲ تا ۴ نفر","رقابت کلاسیک","3EAA88"),
        listOf("اونو","UNO","۲ تا ۱۰ نفر","کارت و غافلگیری","E35C54"),
        listOf("نقاشی و حدس","✎","۲ تا ۸ نفر","بکش و کلمه را پیدا کن","8B78D7"),
        listOf("اسم و فامیل","ش","۲ تا ۸ نفر","سرعت و اطلاعات","4A9BC5"),
        listOf("چهار در یک خط","●","۲ نفر","حرکت حساب‌شده","D49A31"),
        listOf("دوز","✕","۲ نفر","رقابت سریع","6D9A69"),
        listOf("دار کلمات","ABC","۲ تا ۸ نفر","حروف را پیدا کن","B47A54")
    )

    Column(
        Modifier.fillMaxSize().background(canvas).verticalScroll(rememberScrollState()).padding(horizontal = 17.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // New top bar: player identity and utility actions are grouped together.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { onOpenPage("پروفایل") },
                shape = CircleShape,
                color = if (lightTheme) Color(0xFFFFE7A8) else Color(0xFF493719),
                border = BorderStroke(1.dp, gold.copy(alpha = .55f))
            ) {
                Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Text(username.firstOrNull()?.uppercase() ?: "P", color = Color(0xFF72500D), fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("PARTY X", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                Text("سلام، ${username.ifBlank { "بازیکن" }}", color = muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                    Box(Modifier.size(6.dp).background(Color(0xFF39B978), CircleShape))
                    Text(" ${onlinePlayers} بازیکن آنلاین در کل بازی", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            HomeIconAction(Icons.Default.NotificationsNone, card, line, ink) { onOpenPage("اعلان‌ها") }
            Spacer(Modifier.width(7.dp))
            HomeIconAction(Icons.Default.Settings, card, line, ink) { onOpenPage("تنظیمات") }
        }

        // New player summary layout: level card first, currencies below it.
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            shadowElevation = 9.dp
        ) {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(
                        if (lightTheme) listOf(Color(0xFFFFE89B), Color(0xFFFFC642), Color(0xFFFFAD32))
                        else listOf(Color(0xFF493719), Color(0xFF302617), Color(0xFF211A10))
                    )
                ).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مسیر پیشرفت تو", color = if (lightTheme) Color(0xFF77500A) else Color(0xFFFFD978), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("سطح $level", color = if (lightTheme) Color(0xFF30220B) else Color(0xFFFFF1CF), fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("$xp امتیاز تجربه", color = if (lightTheme) Color(0xFF654A20) else Color(0xFFE1C98F), fontSize = 10.sp)
                    }
                    Surface(color = Color.White.copy(alpha = .28f), shape = RoundedCornerShape(18.dp)) {
                        Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFF79520B), modifier = Modifier.padding(13.dp).size(34.dp))
                    }
                }
                LinearProgressIndicator(
                    progress = { (xp % 100) / 100f },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = if (lightTheme) Color(0xFF80570A) else Color(0xFFFFD15B),
                    trackColor = Color.Black.copy(alpha = .13f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeCurrency("🪙", profile?.optInt("coins", 0)?.toString() ?: "—", Modifier.weight(1f))
                    HomeCurrency("🏆", profile?.optInt("trophies", 0)?.toString() ?: "—", Modifier.weight(1f))
                    HomeCurrency("💎", profile?.optInt("gems", 0)?.toString() ?: "—", Modifier.weight(1f))
                }
            }
        }

        // Primary actions have moved into a dedicated two-button control strip.
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Surface(
                onClick = { onOpenPage("اتاق خصوصی") },
                modifier = Modifier.weight(1.25f).height(112.dp),
                shape = RoundedCornerShape(21.dp),
                color = card,
                border = BorderStroke(1.dp, gold.copy(alpha = .65f)),
                shadowElevation = 3.dp
            ) {
                Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Icon(Icons.Default.Groups, null, tint = Color(0xFFC58A13), modifier = Modifier.size(25.dp))
                    Column {
                        Text("اتاق خصوصی", color = ink, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text("دعوت از دوستان", color = muted, fontSize = 9.sp)
                    }
                }
            }
            Surface(
                onClick = { onOpenPage("فروشگاه") },
                modifier = Modifier.weight(1f).height(112.dp),
                shape = RoundedCornerShape(21.dp),
                color = if (lightTheme) Color(0xFFFFF3D5) else Color(0xFF302617),
                border = BorderStroke(1.dp, line),
                shadowElevation = 2.dp
            ) {
                Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Icon(Icons.Default.Storefront, null, tint = Color(0xFFC58A13), modifier = Modifier.size(25.dp))
                    Column {
                        Text("بازار بازی", color = ink, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text("صندوق و آیتم‌ها", color = muted, fontSize = 9.sp)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("انتخاب بازی", color = ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("برای شروع، یکی از بازی‌ها را انتخاب کن", color = muted, fontSize = 10.sp)
            }
            Surface(color = if (lightTheme) Color(0xFFFFEFC5) else Color(0xFF493719), shape = RoundedCornerShape(9.dp)) {
                Text("۸ بازی", color = if (lightTheme) Color(0xFF8B620F) else Color(0xFFFFD978), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
            }
        }

        // Games are now full-width horizontal cards rather than the old two-column tiles.
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            games.forEachIndexed { index, g ->
                val accent = Color(android.graphics.Color.parseColor("#${g[4]}"))
                Surface(
                    onClick = { onSelectGame(g[0]) },
                    modifier = Modifier.fillMaxWidth().height(91.dp).animateContentSize(),
                    shape = RoundedCornerShape(22.dp),
                    color = card,
                    border = BorderStroke(1.dp, line),
                    shadowElevation = 5.dp
                ) {
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(accent.copy(alpha = .24f), accent.copy(alpha = .07f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(g[1], color = accent, fontSize = if (g[1] == "UNO" || g[1] == "ABC") 14.sp else 25.sp, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(g[0], color = ink, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            Text(g[3], color = muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                                Icon(Icons.Default.PeopleAlt, null, tint = accent, modifier = Modifier.size(11.dp))
                                Text("  ${g[2]}", color = muted, fontSize = 8.sp)
                            }
                        }
                        Surface(color = accent.copy(alpha = .12f), shape = RoundedCornerShape(11.dp)) {
                            Icon(Icons.Default.ArrowForward, null, tint = accent, modifier = Modifier.padding(9.dp).size(17.dp))
                        }
                    }
                }
            }
        }

        Surface(
            onClick = { onOpenPage("رویدادها") },
            shape = RoundedCornerShape(20.dp),
            color = card,
            border = BorderStroke(1.dp, line),
            shadowElevation = 2.dp
        ) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(if (lightTheme) Color(0xFFFFEFC4) else Color(0xFF473719)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFC58A13), modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text("رویدادها و مأموریت‌ها", color = ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("چالش‌های روزانه و جایزه‌های فصل", color = muted, fontSize = 9.sp)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = muted)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HomeIconAction(icon: androidx.compose.ui.graphics.vector.ImageVector, background: Color, line: Color, tint: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp), color = background, border = BorderStroke(1.dp, line), shadowElevation = 2.dp) {
        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HomeCurrency(symbol: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Color.White.copy(alpha = .30f), shape = RoundedCornerShape(11.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(symbol, fontSize = 10.sp)
            Text(" $value", color = Color(0xFF4A350B), fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
    }
}
