package com.partyx.app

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
import androidx.compose.runtime.Composable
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

private val PxNight = Color(0xFF080D19)
private val PxPanel = Color(0xFF111B2D)
private val PxPanelSoft = Color(0xFF17243A)
private val PxBlue = Color(0xFF52DCE8)
private val PxViolet = Color(0xFF9B8BFF)
private val PxWhite = Color(0xFFF4F7FF)
private val PxMuted = Color(0xFF91A0B8)

private data class LobbyGame2(val title: String, val symbol: String, val players: String, val tint: Color)

@Composable
fun PartyXReferenceHome(
    username: String,
    profile: JSONObject?,
    onSelectGame: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    activeEndpoint: String = ""
) {
    val games = listOf(
        LobbyGame2("دوز", "✕", "۲ نفر", Color(0xFF52DCE8)),
        LobbyGame2("مافیا", "♟", "۴ تا ۱۰ نفر", Color(0xFFFF718B)),
        LobbyGame2("منچ", "🎲", "۲ تا ۴ نفر", Color(0xFF75D9A0)),
        LobbyGame2("اونو", "UNO", "۲ تا ۱۰ نفر", Color(0xFFFFC45C)),
        LobbyGame2("اسم و فامیل", "ش", "۲ تا ۸ نفر", Color(0xFFB49AFF)),
        LobbyGame2("چهار در یک خط", "●", "۲ نفر", Color(0xFF78B8FF)),
        LobbyGame2("دار کلمات", "ABC", "۲ تا ۸ نفر", Color(0xFF9B8BFF)),
        LobbyGame2("نقاشی و حدس", "✎", "۲ تا ۸ نفر", Color(0xFFFF8BCB))
    )
    val coins = profile?.optInt("coins")?.toString() ?: "—"
    val gems = profile?.optInt("gems")?.toString() ?: "—"
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)
    val trophies = profile?.let {
        (if (it.has("trophies")) it.optInt("trophies") else it.optInt("wins")).toString()
    } ?: "—"
    val initial = username.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF101A2D), PxNight)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("سلام، ${username.ifBlank { "بازیکن" }}", color = PxWhite, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("وقت یه رقابت جذابه!", color = PxMuted, fontSize = 12.sp)
            }
            HomeIconButton(Icons.Default.Notifications, "اعلان‌ها") { onOpenPage("اعلان‌ها") }
            Spacer(Modifier.width(8.dp))
            HomeIconButton(Icons.Default.Forum, "چت") { onOpenPage("چت") }
            Spacer(Modifier.width(10.dp))
            Surface(
                Modifier.size(42.dp).clickable { onOpenPage("پروفایل") },
                shape = CircleShape,
                color = PxPanelSoft,
                border = BorderStroke(1.5.dp, PxBlue)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initial, color = PxBlue, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = PxPanel,
            border = BorderStroke(1.dp, Color.White.copy(alpha = .07f))
        ) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("سطح $level", color = PxWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("پروفایل بازیکن", color = PxMuted, fontSize = 10.sp)
                    }
                    TextButton(onClick = { onOpenPage("پروفایل") }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                        Text("مشاهده پروفایل", color = PxBlue, fontSize = 10.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeStat(Icons.Default.MonetizationOn, "سکه", coins, Color(0xFFFFC45C), Modifier.weight(1f)) { onOpenPage("فروشگاه") }
                    HomeStat(Icons.Default.Diamond, "جم", gems, PxBlue, Modifier.weight(1f)) { onOpenPage("فروشگاه") }
                    HomeStat(Icons.Default.EmojiEvents, "جام", trophies, PxViolet, Modifier.weight(1f)) { onOpenPage("رتبه‌بندی") }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF172A43),
            border = BorderStroke(1.dp, PxBlue.copy(alpha = .20f))
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("آماده‌ای؟", color = PxWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("بازی رو انتخاب کن و وارد رقابت شو", color = PxMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(3.dp))
                    Button(
                        onClick = { onSelectGame("دوز") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PxBlue, contentColor = PxNight),
                        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Bolt, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("شروع سریع", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(17.dp),
                    color = PxBlue.copy(alpha = .10f)
                ) {
                    Icon(Icons.Default.SportsEsports, null, tint = PxBlue, modifier = Modifier.padding(17.dp).size(38.dp))
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("بازی‌ها", color = PxWhite, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("۸ بازی", color = PxMuted, fontSize = 11.sp)
        }

        games.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { game ->
                    Surface(
                        modifier = Modifier.weight(1f).height(104.dp).clickable { onSelectGame(game.title) },
                        shape = RoundedCornerShape(17.dp),
                        color = PxPanel,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = .07f))
                    ) {
                        Row(
                            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = game.tint.copy(alpha = .12f)
                            ) {
                                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                    Text(game.symbol, color = game.tint, fontSize = if (game.symbol.length > 2) 12.sp else 23.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(game.title, color = PxWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(game.players, color = PxMuted, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            HomeShortcut(Icons.Default.Lock, "اتاق خصوصی", Modifier.weight(1f)) { onOpenPage("اتاق خصوصی") }
            HomeShortcut(Icons.Default.Storefront, "فروشگاه", Modifier.weight(1f)) { onOpenPage("فروشگاه") }
            HomeShortcut(Icons.Default.Groups, "کلن", Modifier.weight(1f)) { onOpenPage("کلن") }
            HomeShortcut(Icons.Default.Leaderboard, "رتبه‌ها", Modifier.weight(1f)) { onOpenPage("رتبه‌بندی") }
        }

        Surface(
            Modifier.fillMaxWidth().clickable { onOpenPage("تنظیمات") },
            color = PxPanel,
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CloudDone, null, tint = PxBlue, modifier = Modifier.size(18.dp))
                Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                    Text("وضعیت اتصال", color = PxWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(activeEndpoint.ifBlank { "برای تنظیم سرور لمس کن" }, color = PxMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = PxMuted, modifier = Modifier.size(18.dp))
            }
        }
        Text("PARTY X", color = PxMuted.copy(alpha = .55f), fontSize = 9.sp, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun HomeIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        Modifier.size(38.dp).clickable(onClick = onClick),
        color = PxPanel,
        shape = CircleShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = PxWhite, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HomeStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier.clickable(onClick = onClick),
        color = PxPanelSoft,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Column {
                Text(label, color = PxMuted, fontSize = 9.sp)
                Text(value, color = PxWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HomeShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier.clickable(onClick = onClick),
        color = PxPanel,
        shape = RoundedCornerShape(13.dp)
    ) {
        Column(
            Modifier.padding(vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, null, tint = PxBlue, modifier = Modifier.size(18.dp))
            Text(label, color = PxWhite, fontSize = 9.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}
