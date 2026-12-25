package com.partyx.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

private val HomeGold = Color(0xFFFFC52F)
private val HomeOrange = Color(0xFFFFA52F)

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
    val muted = if (lightTheme) Color(0xFF887B63) else Color(0xFFC7B895)
    val canvas = if (lightTheme) Color(0xFFFFFBF3) else Color(0xFF11100D)
    val card = if (lightTheme) Color.White else Color(0xFF211E18)
    val line = if (lightTheme) Color(0xFFEFE5D3) else Color(0xFF3B3529)
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)
    val xp = (profile?.optInt("xp", 0) ?: 0).coerceAtLeast(0)
    var selectedGameCategory by remember { mutableStateOf("همه") }
    val games = listOf(
        HomeGame("مافیا", "♟", "۴ تا ۱۰ نفر", "نقش مخفی و استدلال", Color(0xFFD87955), "مهمانی"),
        HomeGame("منچ", "🎲", "۲ تا ۴ نفر", "رقابت کلاسیک", Color(0xFF37A982), "رومیزی"),
        HomeGame("اونو", "UNO", "۲ تا ۱۰ نفر", "کارت و غافلگیری", Color(0xFFE35C54), "رومیزی"),
        HomeGame("نقاشی و حدس", "✎", "۲ تا ۸ نفر", "بکش و کلمه را پیدا کن", Color(0xFF8B78D7), "خلاقانه"),
        HomeGame("اسم و فامیل", "ش", "۲ تا ۸ نفر", "سرعت و اطلاعات", Color(0xFF4A9BC5), "خلاقانه"),
        HomeGame("چهار در یک خط", "●", "۲ نفر", "حرکت حساب‌شده", Color(0xFFD49A31), "رومیزی"),
        HomeGame("دوز", "✕", "۲ نفر", "رقابت سریع", Color(0xFF6D9A69), "رومیزی"),
        HomeGame("دار کلمات", "ABC", "۲ تا ۸ نفر", "حروف را پیدا کن", Color(0xFFB47A54), "خلاقانه")
    )
    val visibleGames = if (selectedGameCategory == "همه") games else games.filter { it.category == selectedGameCategory }

    Column(
        Modifier.fillMaxSize().background(canvas).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { onOpenPage("پروفایل") },
                shape = RoundedCornerShape(17.dp),
                color = if (lightTheme) Color(0xFFFFE6A0) else Color(0xFF493719),
                border = BorderStroke(1.dp, HomeGold.copy(alpha = .65f))
            ) {
                Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Text(username.firstOrNull()?.uppercase() ?: "P", color = Color(0xFF72500D), fontSize = 21.sp, fontWeight = FontWeight.Black)
                }
            }
            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                Text("PARTY X", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("سلام ${username.ifBlank { "بازیکن" }}، آماده‌ای؟", color = muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HomeTopAction(Icons.Default.NotificationsNone, card, line, ink) { onOpenPage("اعلان‌ها") }
            Spacer(Modifier.width(7.dp))
            HomeTopAction(Icons.Default.Settings, card, line, ink) { onOpenPage("تنظیمات") }
        }

        Surface(shape = RoundedCornerShape(27.dp), color = Color.Transparent, shadowElevation = 8.dp) {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(
                        if (lightTheme) listOf(Color(0xFFFFE99D), Color(0xFFFFC83D), Color(0xFFFFA936))
                        else listOf(Color(0xFF493719), Color(0xFF302617), Color(0xFF211A10))
                    )
                ).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ماجراجویی تو ادامه دارد", color = if (lightTheme) Color(0xFF76500C) else Color(0xFFFFD978), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("سطح $level", color = if (lightTheme) Color(0xFF30220B) else Color(0xFFFFF1CF), fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("$xp امتیاز تجربه", color = if (lightTheme) Color(0xFF654A20) else Color(0xFFE1C98F), fontSize = 10.sp)
                    }
                    Surface(color = Color.White.copy(alpha = .30f), shape = RoundedCornerShape(19.dp)) {
                        Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFF79520B), modifier = Modifier.padding(14.dp).size(34.dp))
                    }
                }
                LinearProgressIndicator(
                    progress = { (xp % 100) / 100f },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = if (lightTheme) Color(0xFF80570A) else Color(0xFFFFD15B),
                    trackColor = Color.Black.copy(alpha = .13f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(Color(0xFF239B62), CircleShape))
                    Text("  $onlinePlayers بازیکن در کل بازی آنلاین‌اند", color = if (lightTheme) Color(0xFF5C451A) else Color(0xFFFFE8B4), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    HomeCurrency("🪙", profile?.optInt("coins", 0)?.toString() ?: "—", Modifier.weight(1f))
                    HomeCurrency("🏆", profile?.optInt("trophies", 0)?.toString() ?: "—", Modifier.weight(1f))
                    HomeCurrency("💎", profile?.optInt("gems", 0)?.toString() ?: "—", Modifier.weight(1f))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeQuickAction("اتاق خصوصی", "دعوت از دوستان", Icons.Default.Groups, Modifier.weight(1.1f), card, line, ink, muted, true) { onOpenPage("اتاق خصوصی") }
            HomeQuickAction("فروشگاه", "صندوق و آیتم‌ها", Icons.Default.Storefront, Modifier.weight(1f), card, line, ink, muted, false) { onOpenPage("فروشگاه") }
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌ها", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Black)
                Text("بر اساس حال‌وهوای بازی انتخاب کن", color = muted, fontSize = 10.sp)
            }
            Surface(color = if (lightTheme) Color(0xFFFFEFC5) else Color(0xFF493719), shape = CircleShape) {
                Text("${visibleGames.size.toString().padStart(2, '0')} بازی", color = if (lightTheme) Color(0xFF8B620F) else Color(0xFFFFD978), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
            }
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf("همه", "مهمانی", "رومیزی", "خلاقانه").forEach { category ->
                FilterChip(
                    selected = selectedGameCategory == category,
                    onClick = { selectedGameCategory = category },
                    label = { Text(category, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(13.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HomeGold,
                        selectedLabelColor = Color(0xFF3B2A0B),
                        containerColor = card,
                        labelColor = muted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedGameCategory == category,
                        borderColor = line,
                        selectedBorderColor = HomeOrange
                    )
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            visibleGames.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { game ->
                        HomeGameTile(game, Modifier.weight(1f), card, line, ink, muted) { onSelectGame(game.name) }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        Surface(onClick = { onOpenPage("رویدادها") }, shape = RoundedCornerShape(22.dp), color = card, border = BorderStroke(1.dp, line), shadowElevation = 3.dp) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(if (lightTheme) Color(0xFFFFEFC4) else Color(0xFF473719)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFC58A13), modifier = Modifier.size(23.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                    Text("رویدادها و مأموریت‌ها", color = ink, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    Text("چالش‌های روزانه و جایزه‌های فصل", color = muted, fontSize = 9.sp)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = muted)
            }
        }
        Spacer(Modifier.height(9.dp))
    }
}

private data class HomeGame(val name: String, val symbol: String, val players: String, val description: String, val accent: Color, val category: String)

@Composable
private fun HomeTopAction(icon: androidx.compose.ui.graphics.vector.ImageVector, background: Color, line: Color, tint: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.partyXPressFeedback(), shape = RoundedCornerShape(15.dp), color = background, border = BorderStroke(1.dp, line), shadowElevation = 2.dp) {
        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun HomeQuickAction(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, card: Color, line: Color, ink: Color, muted: Color, highlighted: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(91.dp).partyXPressFeedback(), shape = RoundedCornerShape(21.dp), color = if (highlighted) HomeGold else card, border = BorderStroke(1.dp, if (highlighted) HomeOrange else line), shadowElevation = if (highlighted) 5.dp else 2.dp) {
        Row(Modifier.fillMaxSize().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = if (highlighted) Color.White.copy(alpha = .35f) else if (card == Color.White) Color(0xFFFFF1CF) else Color(0xFF493719), shape = RoundedCornerShape(13.dp)) {
                Icon(icon, null, tint = if (highlighted) Color(0xFF63430A) else HomeGold, modifier = Modifier.padding(10.dp).size(22.dp))
            }
            Column(Modifier.padding(start = 9.dp)) {
                Text(title, color = if (highlighted) Color(0xFF30220B) else ink, fontSize = 11.sp, fontWeight = FontWeight.Black)
                Text(subtitle, color = if (highlighted) Color(0xFF654A20) else muted, fontSize = 8.sp)
            }
        }
    }
}

@Composable
private fun HomeGameTile(game: HomeGame, modifier: Modifier, card: Color, line: Color, ink: Color, muted: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(132.dp).animateContentSize().partyXPressFeedback(), shape = RoundedCornerShape(21.dp), color = card, border = BorderStroke(1.dp, line), shadowElevation = 3.dp) {
        Column(Modifier.fillMaxSize().padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(game.accent.copy(alpha = .24f), game.accent.copy(alpha = .07f)))), contentAlignment = Alignment.Center) {
                    Text(game.symbol, color = game.accent, fontSize = if (game.symbol.length > 2) 12.sp else 23.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, null, tint = muted, modifier = Modifier.size(15.dp))
            }
            Column {
                Text(game.name, color = ink, fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(game.description, color = muted, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.PeopleAlt, null, tint = game.accent, modifier = Modifier.size(10.dp))
                    Text("  ${game.players}", color = muted, fontSize = 8.sp)
                }
            }
        }
    }
}

@Composable
private fun HomeCurrency(symbol: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Color.White.copy(alpha = .30f), shape = RoundedCornerShape(11.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 7.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(symbol, fontSize = 10.sp)
            Text(" $value", color = Color(0xFF4A350B), fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
    }
}
