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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxPanel = Color(0xFF141619)
private val PxPanel2 = Color(0xFF1B1E22)
private val PxLine = Color(0xFF292D32)
private val PxWhite = Color(0xFFF7F5EF)
private val PxMuted = Color(0xFF969BA3)
private val PxGold = Color(0xFFFFC94A)
private val PxGoldDark = Color(0xFF392B0D)

private data class PxGame(val name: String, val mark: String, val players: String, val accent: Color, val category: String)

@Composable
fun PartyXReferenceHome(username: String, profile: JSONObject?, onSelectGame: (String) -> Unit, onOpenPage: (String) -> Unit) {
    var selectedFilter by remember { mutableStateOf("همه") }
    val games = listOf(
        PxGame("اونو", "UNO", "۲ تا ۱۰ بازیکن", Color(0xFFFF6B68), "سریع"),
        PxGame("منچ", "LUDO", "۲ تا ۴ بازیکن", Color(0xFFFFC94A), "استراتژی"),
        PxGame("مافیا", "MAF", "۴ تا ۱۰ بازیکن", Color(0xFFB39BFF), "استراتژی"),
        PxGame("دوز", "XO", "۲ بازیکن", Color(0xFF79B9FF), "سریع"),
        PxGame("دار کلمات", "ABC", "۲ تا ۸ بازیکن", Color(0xFF74D5B2), "کلمات"),
        PxGame("چهار در یک خط", "4 IN", "۲ بازیکن", Color(0xFFFFA86B), "استراتژی"),
        PxGame("اسم و فامیل", "A-Z", "۲ تا ۸ بازیکن", Color(0xFFE7C46E), "کلمات"),
        PxGame("نقاشی و حدس", "ART", "۲ تا ۸ بازیکن", Color(0xFF8FC5D8), "کلمات")
    )
    val filters = listOf("همه", "سریع", "استراتژی", "کلمات")
    val filteredGames = if (selectedFilter == "همه") games else games.filter { it.category == selectedFilter }
    val coins = profile?.optInt("coins") ?: 0
    val gems = profile?.optInt("gems") ?: 0
    val trophies = profile?.optInt("trophies") ?: profile?.optInt("wins") ?: 0
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(PxGold, Color(0xFFE99A20)))), contentAlignment = Alignment.Center) {
                Text("PX", color = Color(0xFF17130A), fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("PARTY X", color = PxWhite, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                Text("بازی‌ها اینجا دور هم جمع می‌شن", color = PxMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
            }
            HeaderAction(Icons.Default.ChatBubbleOutline, "پیام‌ها") { onOpenPage("چت") }
            Spacer(Modifier.width(8.dp))
            HeaderAction(Icons.Default.PersonOutline, "پروفایل") { onOpenPage("پروفایل") }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("سلام، \${username.ifBlank { "بازیکن" }}", color = PxWhite, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("برای یک رقابت جذاب آماده‌ای؟", color = PxMuted, fontSize = 12.sp)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            WalletCard("سکه‌های من", coins.toString(), "✦", Color(0xFFFFD15C), Modifier.weight(1f)) { onOpenPage("فروشگاه") }
            WalletCard("جم‌های من", gems.toString(), "◆", Color(0xFF82C7FF), Modifier.weight(1f)) { onOpenPage("فروشگاه") }
        }

        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp), color = PxPanel, border = BorderStroke(1.dp, Color(0xFF59451D))) {
            Box {
                Box(Modifier.align(Alignment.TopEnd).size(174.dp).offset(x = 48.dp, y = (-48).dp).clip(CircleShape).background(PxGold.copy(alpha = .07f)))
                Box(Modifier.align(Alignment.BottomEnd).padding(end = 58.dp, bottom = 20.dp).size(72.dp).clip(CircleShape).background(PxGold.copy(alpha = .045f)))
                Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(PxGold))
                        Text("میدان رقابت", color = PxGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                        Spacer(Modifier.weight(1f))
                        Surface(color = Color(0xFF28231A), shape = RoundedCornerShape(30.dp)) {
                            Text("PARTY • PLAY • WIN", color = Color(0xFFD8B968), fontSize = 8.sp, letterSpacing = .7.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("بازی رو انتخاب کن؛", color = PxWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Text("رقابت از همین‌جا شروع می‌شه.", color = PxMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        Box(Modifier.padding(start = 8.dp).size(61.dp).clip(RoundedCornerShape(19.dp)).background(Brush.linearGradient(listOf(Color(0xFF4A3812), Color(0xFF241E12)))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.EmojiEvents, null, tint = PxGold, modifier = Modifier.size(31.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Surface(Modifier.clickable { onOpenPage("اتاق خصوصی") }, color = PxGold, shape = RoundedCornerShape(12.dp)) {
                            Row(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, null, tint = Color(0xFF1B160A), modifier = Modifier.size(16.dp))
                                Text("ساخت اتاق خصوصی", color = Color(0xFF1B160A), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                            }
                        }
                        Surface(Modifier.clickable { onOpenPage("راهنمای بازی") }, color = Color(0xFF24272B), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFF383D43))) {
                            Row(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MenuBook, null, tint = PxWhite, modifier = Modifier.size(15.dp))
                                Text("راهنما", color = PxWhite, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 5.dp))
                            }
                        }
                    }
                }
            }
        }

        Surface(Modifier.fillMaxWidth(), color = PxPanel, shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, PxLine)) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(PxGoldDark), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents, null, tint = PxGold, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 11.dp)) {
                    Text("سطح $level", color = PxWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("$trophies جام جمع کردی", color = PxMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                }
                Text("پروفایل", color = PxGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onOpenPage("پروفایل") }.padding(8.dp))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("بازی‌ها", color = PxWhite, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    Text("یکی رو انتخاب کن و وارد صف عمومی شو", color = PxMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                }
                Text("\${filteredGames.size} بازی", color = PxGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                filters.forEach { filter ->
                    val active = selectedFilter == filter
                    Surface(Modifier.clickable { selectedFilter = filter }, color = if (active) PxGold else PxPanel2, shape = RoundedCornerShape(30.dp), border = BorderStroke(1.dp, if (active) PxGold else PxLine)) {
                        Text(filter, color = if (active) Color(0xFF17130A) else PxMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp))
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                filteredGames.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        pair.forEach { game -> GameCard(game, Modifier.weight(1f)) { onSelectGame(game.name) } }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("دسترسی سریع", color = PxWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                QuickDestination("کلن‌ها", Icons.Default.Groups, Modifier.weight(1f)) { onOpenPage("کلن") }
                QuickDestination("فروشگاه", Icons.Default.Storefront, Modifier.weight(1f)) { onOpenPage("فروشگاه") }
                QuickDestination("راهنما", Icons.Default.MenuBook, Modifier.weight(1f)) { onOpenPage("راهنمای بازی") }
            }
        }
        Text("PARTY X  •  PLAY TOGETHER", color = Color(0xFF62676E), fontSize = 8.sp, letterSpacing = 1.5.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun HeaderAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(Modifier.size(41.dp).clickable(onClick = onClick), color = PxPanel2, shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, PxLine)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label, tint = PxWhite, modifier = Modifier.size(18.dp)) }
    }
}

@Composable
private fun WalletCard(label: String, value: String, symbol: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = PxPanel, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, PxLine)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(tint.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                Text(symbol, color = tint, fontSize = 19.sp, fontWeight = FontWeight.Black)
            }
            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                Text(value, color = PxWhite, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1)
                Text(label, color = PxMuted, fontSize = 9.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun GameCard(game: PxGame, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.height(142.dp).clickable(onClick = onClick), color = PxPanel, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, PxLine)) {
        Column(Modifier.fillMaxSize().padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(game.accent.copy(alpha = .23f), game.accent.copy(alpha = .07f)))), contentAlignment = Alignment.Center) {
                    Text(game.mark, color = game.accent, fontSize = if (game.mark.length > 3) 10.sp else 13.sp, fontWeight = FontWeight.Black, letterSpacing = .3.sp, maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, null, tint = Color(0xFF737982), modifier = Modifier.size(15.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(game.name, color = PxWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(game.players, color = PxMuted, fontSize = 9.sp)
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(game.accent.copy(alpha = .11f)).padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("ورود به بازی", color = game.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.PlayArrow, null, tint = game.accent, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun QuickDestination(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.height(72.dp).clickable(onClick = onClick), color = PxPanel, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, PxLine)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = PxGold, modifier = Modifier.size(21.dp))
            Text(label, color = PxWhite, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
