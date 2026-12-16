package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxBackground = Color(0xFF0B0B0D)
private val PxSurface = Color(0xFF171719)
private val PxSurfaceRaised = Color(0xFF202024)
private val PxStroke = Color(0xFF34343A)
private val PxText = Color(0xFFFFFEFA)
private val PxSubtle = Color(0xFFA5A4A0)
private val PxAccent = Color(0xFFFFC629)
private val PxAccentSoft = Color(0xFF3A2D0C)

@Composable
fun PartyXReferenceHome(username: String, profile: JSONObject?, onSelectGame: (String) -> Unit, onOpenPage: (String) -> Unit) {
    var selectedFilter by remember { mutableStateOf("همه") }
    val games = listOf(
        Triple("اونو", "🃏", "۲ تا ۱۰ بازیکن"), Triple("منچ", "🎲", "۲ تا ۴ بازیکن"),
        Triple("مافیا", "🕵️", "۴ تا ۱۰ بازیکن"), Triple("دوز", "⭕", "۲ بازیکن"),
        Triple("دار کلمات", "🔤", "۲ تا ۸ بازیکن"), Triple("چهار در یک خط", "🔴", "۲ بازیکن"),
        Triple("اسم و فامیل", "📝", "۲ تا ۸ بازیکن"), Triple("نقاشی و حدس", "🎨", "۲ تا ۸ بازیکن")
    )
    val filters = listOf("همه", "استراتژی", "کلمات", "سریع")
    val filtered = when (selectedFilter) {
        "استراتژی" -> games.filter { it.first in listOf("منچ", "مافیا", "دوز", "چهار در یک خط") }
        "کلمات" -> games.filter { it.first in listOf("دار کلمات", "اسم و فامیل", "نقاشی و حدس") }
        "سریع" -> games.filter { it.first in listOf("اونو", "دوز", "چهار در یک خط") }
        else -> games
    }
    val coins = profile?.optInt("coins") ?: 0
    val gems = profile?.optInt("gems") ?: 0
    val trophies = profile?.optInt("trophies") ?: profile?.optInt("wins") ?: 0
    val level = profile?.optInt("level", 1) ?: 1

    Column(Modifier.fillMaxSize().background(PxBackground).verticalScroll(rememberScrollState())
        .padding(start = 17.dp, end = 17.dp, top = 13.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PARTY X", color = PxText, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 2.2.sp)
                Text("مرکز بازی و رقابت", color = PxSubtle, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
            }
            HomeHeaderButton(Icons.Default.ChatBubbleOutline, "پیام‌ها") { onOpenPage("چت") }
            Spacer(Modifier.width(8.dp))
            HomeHeaderButton(Icons.Default.PersonOutline, "پروفایل") { onOpenPage("پروفایل") }
        }
        Column {
            Text("سلام، $username 👋", color = PxText, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("امروز قراره چه کسی برنده بشه؟", color = PxSubtle, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WalletTile("موجودی سکه", coins.toString(), "🪙", Modifier.weight(1f)) { onOpenPage("فروشگاه") }
            WalletTile("موجودی جم", gems.toString(), "💎", Modifier.weight(1f)) { onOpenPage("فروشگاه") }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = PxSurface,
            border = BorderStroke(1.dp, Color(0xFF66501B))) {
            Box(Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF30250B), Color(0xFF1D1A12), PxSurface))).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(PxAccent))
                            Text("  رقابت عمومی", color = PxAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("بزن بریم بازی؟", color = PxText, fontSize = 21.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))
                        Text("بازی مورد علاقه‌ات رو انتخاب کن و وارد صف شو.", color = PxSubtle, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                        Surface(Modifier.padding(top = 13.dp).clickable { onOpenPage("اتاق خصوصی") },
                            color = PxAccent, shape = RoundedCornerShape(11.dp)) {
                            Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, null, tint = Color(0xFF17130A), modifier = Modifier.size(15.dp))
                                Text("  ساخت اتاق خصوصی", color = Color(0xFF17130A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Box(Modifier.padding(start = 8.dp).size(76.dp).clip(RoundedCornerShape(23.dp))
                        .background(Color(0xFFFFC629).copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                        Text("🏆", fontSize = 39.sp)
                    }
                }
            }
        }
        Surface(Modifier.fillMaxWidth(), color = PxSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, PxStroke)) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(39.dp).clip(CircleShape).background(PxAccentSoft), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents, null, tint = PxAccent, modifier = Modifier.size(21.dp))
                }
                Column(Modifier.weight(1f).padding(start = 11.dp)) {
                    Text("پیشرفت بازیکن", color = PxText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("سطح $level  •  $trophies جام", color = PxSubtle, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                }
                Text("مشاهده", color = PxAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onOpenPage("پروفایل") }.padding(7.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("انتخاب بازی", color = PxText, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("برای ورود به صف، روی کارت بازی بزن", color = PxSubtle, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                }
                Text(filtered.size.toString() + " بازی", color = PxAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                filters.forEach { filter ->
                    val active = selectedFilter == filter
                    Surface(Modifier.clickable { selectedFilter = filter },
                        color = if (active) PxAccent else PxSurfaceRaised, shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(1.dp, if (active) PxAccent else PxStroke)) {
                        Text(filter, color = if (active) Color(0xFF17130A) else PxSubtle, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                filtered.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        pair.forEach { game -> GameLaunchCard(game.first, game.second, game.third, Modifier.weight(1f)) { onSelectGame(game.first) } }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("بخش‌های بیشتر", color = PxText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                HomeDestination("کلن‌ها", Icons.Default.Groups, Modifier.weight(1f)) { onOpenPage("کلن") }
                HomeDestination("فروشگاه", Icons.Default.Storefront, Modifier.weight(1f)) { onOpenPage("فروشگاه") }
                HomeDestination("راهنما", Icons.Default.MenuBook, Modifier.weight(1f)) { onOpenPage("راهنمای بازی") }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("PARTY X  •  PLAY TOGETHER", color = Color(0xFF626168), fontSize = 8.sp, letterSpacing = 1.3.sp)
        }
    }
}

@Composable
private fun HomeHeaderButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(Modifier.size(42.dp).clickable(onClick = onClick), color = PxSurfaceRaised,
        shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, PxStroke)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label, tint = PxText, modifier = Modifier.size(19.dp)) }
    }
}

@Composable
private fun WalletTile(label: String, value: String, emoji: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = PxSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, PxStroke)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 23.sp)
            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                Text(value, color = PxText, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(label, color = PxSubtle, fontSize = 9.sp)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = PxAccent, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun GameLaunchCard(title: String, emoji: String, players: String, modifier: Modifier, onClick: () -> Unit) {
    val tint = when (title) {
        "اونو" -> Color(0xFFFF7B82)
        "مافیا" -> Color(0xFFB69AFF)
        "نقاشی و حدس" -> Color(0xFF73CDB7)
        "منچ" -> Color(0xFFFFC629)
        else -> Color(0xFFE5BD61)
    }
    Surface(modifier.height(137.dp).clickable(onClick = onClick), color = PxSurface,
        shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, PxStroke)) {
        Column(Modifier.fillMaxSize().padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = .13f)),
                    contentAlignment = Alignment.Center) { Text(emoji, fontSize = 25.sp) }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, null, tint = PxSubtle, modifier = Modifier.size(15.dp))
            }
            Column {
                Text(title, color = PxText, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(players, color = PxSubtle, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp))
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(PxAccentSoft)
                .padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("بازی کن", color = PxAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.PlayArrow, null, tint = PxAccent, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun HomeDestination(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.height(70.dp).clickable(onClick = onClick), color = PxSurface,
        shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, PxStroke)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = PxAccent, modifier = Modifier.size(21.dp))
            Text(label, color = PxText, fontSize = 10.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 5.dp))
        }
    }
}
