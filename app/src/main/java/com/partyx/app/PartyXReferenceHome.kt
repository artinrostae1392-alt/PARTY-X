package com.partyx.app

import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxNight = Color(0xFF17130D)
private val PxPanel = Color(0xFF282116)
private val PxPanelSoft = Color(0xFF342A18)
private val PxBlue = Color(0xFFFFC857)
private val PxViolet = Color(0xFFE0A52E)
private val PxWhite = Color(0xFFFFF2D4)
private val PxMuted = Color(0xFFC6AD78)

private data class LobbyGame2(val title: String, val symbol: String, val players: String, val tint: Color)

@Composable
fun PartyXReferenceHome(
    username: String,
    profile: JSONObject?,
    onSelectGame: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    activeEndpoint: String = "",
    lightTheme: Boolean = false
) {
    val games = listOf(
        LobbyGame2("دوز", "✕", "۲ نفر", Color(0xFFFFC857)),
        LobbyGame2("مافیا", "♟", "۴ تا ۱۰ نفر", Color(0xFFFFC857)),
        LobbyGame2("منچ", "🎲", "۲ تا ۴ نفر", Color(0xFFFFC857)),
        LobbyGame2("اونو", "UNO", "۲ تا ۱۰ نفر", Color(0xFFFFC857)),
        LobbyGame2("اسم و فامیل", "ش", "۲ تا ۸ نفر", Color(0xFFFFC857)),
        LobbyGame2("چهار در یک خط", "●", "۲ نفر", Color(0xFFFFC857)),
        LobbyGame2("دار کلمات", "ABC", "۲ تا ۸ نفر", Color(0xFFFFC857)),
        LobbyGame2("نقاشی و حدس", "✎", "۲ تا ۸ نفر", Color(0xFFFFC857))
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
            .animateContentSize()
            .background(Brush.verticalGradient(if(lightTheme) listOf(Color(0xFFFFFBF0),Color(0xFFFFF1D1)) else listOf(Color(0xFF211A0F), PxNight)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("سلام، ${username.ifBlank { "بازیکن" }}", color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("وقت یه رقابت جذابه!", color = if(lightTheme) Color(0xFF806F54) else PxMuted, fontSize = 12.sp)
            }
            HomeIconButton(Icons.Default.Notifications, "اعلان‌ها", lightTheme) { onOpenPage("اعلان‌ها") }
            Spacer(Modifier.width(7.dp))
            HomeIconButton(Icons.Default.Forum, "چت", lightTheme) { onOpenPage("چت") }
            Spacer(Modifier.width(7.dp))
            HomeIconButton(Icons.Default.Settings, "تنظیمات", lightTheme) { onOpenPage("تنظیمات") }
            Spacer(Modifier.width(8.dp))
            Surface(
                Modifier.size(42.dp).clickable { onOpenPage("پروفایل") },
                shape = CircleShape,
                color = if(lightTheme) Color(0xFFFFF1D1) else PxPanelSoft,
                border = BorderStroke(1.5.dp, PxBlue)
            , shadowElevation = 6.dp) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initial, color = PxBlue, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = if(lightTheme) Color.White else PxPanel,
            border = BorderStroke(1.dp, Color.White.copy(alpha = .07f))
        , shadowElevation = 6.dp) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("سطح $level", color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("پروفایل بازیکن", color = if(lightTheme) Color(0xFF806F54) else PxMuted, fontSize = 10.sp)
                    }
                    TextButton(onClick = { onOpenPage("پروفایل") }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                        Text("مشاهده پروفایل", color = PxBlue, fontSize = 10.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeStat(Icons.Default.MonetizationOn, "سکه", coins, Color(0xFFFFC45C), Modifier.weight(1f), lightTheme) { onOpenPage("فروشگاه") }
                    HomeStat(Icons.Default.Diamond, "جم", gems, PxBlue, Modifier.weight(1f), lightTheme) { onOpenPage("فروشگاه") }
                    HomeStat(Icons.Default.EmojiEvents, "جام", trophies, PxViolet, Modifier.weight(1f), lightTheme) { onOpenPage("رتبه‌بندی") }
                }
            }
        }

        // Private room is the single featured action on the home screen.
        Surface(
            modifier = Modifier.fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(23.dp), clip = false)
                .clickable { onOpenPage("اتاق خصوصی") },
            shape = RoundedCornerShape(23.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, PxBlue.copy(alpha = .48f)),
            shadowElevation = 0.dp
        ) {
            Box(
                Modifier.background(
                    Brush.linearGradient(
                        if (lightTheme) listOf(Color(0xFFFFE8AE), Color(0xFFFFF4D6), Color(0xFFFFEFC9)) else listOf(Color(0xFF493719), Color(0xFF302516), Color(0xFF211A0F))
                    )
                )
            ) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(132.dp)
                        .background(
                            Brush.radialGradient(listOf(PxBlue.copy(alpha = .24f), Color.Transparent))
                        )
                )
                Row(
                    Modifier.padding(horizontal = 17.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("اتاق خصوصی دوستان", color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 19.sp, fontWeight = FontWeight.Black)
                        Text("اتاق بساز، کدت رو بفرست و با دوستات بازی کن", color = if(lightTheme) Color(0xFF80602A) else Color(0xFFC6AD78), fontSize = 10.sp)
                        Spacer(Modifier.height(3.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PxBlue,
                            shadowElevation = 7.dp
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ورود به اتاق خصوصی", color = PxNight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(7.dp))
                                Icon(Icons.Default.ArrowBack, null, tint = PxNight, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if(lightTheme) Color(0xFFFFF1D1) else Color(0xFF211A0F).copy(alpha = .72f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = .13f)),
                        shadowElevation = 12.dp
                    ) {
                        Icon(
                            Icons.Default.MeetingRoom,
                            null,
                            tint = PxBlue,
                            modifier = Modifier.padding(17.dp).size(39.dp)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onOpenPage("رویدادها") },
            shape = RoundedCornerShape(21.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color(0xFFE0A52E).copy(alpha=.55f)),
            shadowElevation = 13.dp
        ) {
            Row(Modifier.background(Brush.linearGradient(if(lightTheme) listOf(Color(0xFFFFD978),Color(0xFFFFF0C9),Color(0xFFFFE7A8)) else listOf(Color(0xFF493719),Color(0xFF302516),Color(0xFF211A0F)))).padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("رویداد ویژه • نبرد موجودات",color=if(lightTheme) Color(0xFF493716) else PxWhite,fontSize=16.sp,fontWeight=FontWeight.Black)
                    Text("موجوداتت را ارتقا بده و از سه مسیر به برج حریف حمله کن.",color=if(lightTheme) Color(0xFF806F54) else Color(0xFFC6AD78),fontSize=10.sp)
                    Text("ورود به رویداد  ←",color=Color(0xFFFFD978),fontSize=11.sp,fontWeight=FontWeight.Bold)
                }
                Surface(color=Color(0xFFFFD978).copy(alpha=.16f),shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,Color(0xFFE0A52E).copy(alpha=.45f))) {
                    Text("🐉",fontSize=34.sp,modifier=Modifier.padding(12.dp))
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("بازی‌ها", color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("۸ بازی", color = if(lightTheme) Color(0xFF806F54) else PxMuted, fontSize = 11.sp)
        }

        games.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { game ->
                    Surface(
                        modifier = Modifier.weight(1f).height(104.dp).clickable { onSelectGame(game.title) },
                        shape = RoundedCornerShape(17.dp),
                        color = if(lightTheme) Color.White else PxPanel,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = .07f))
                    , shadowElevation = 6.dp) {
                        Row(
                            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = game.tint.copy(alpha = .12f)
                            , shadowElevation = 6.dp) {
                                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                    Text(game.symbol, color = game.tint, fontSize = if (game.symbol.length > 2) 12.sp else 23.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(game.title, color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(game.players, color = if(lightTheme) Color(0xFF806F54) else PxMuted, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        Surface(
            Modifier.fillMaxWidth().clickable { onOpenPage("تنظیمات") },
            color = if(lightTheme) Color.White else PxPanel,
            shape = RoundedCornerShape(14.dp)
        , shadowElevation = 6.dp) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CloudDone, null, tint = PxBlue, modifier = Modifier.size(18.dp))
                Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                    Text("وضعیت اتصال", color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(activeEndpoint.ifBlank { "برای تنظیم سرور لمس کن" }, color = if(lightTheme) Color(0xFF806F54) else PxMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = PxMuted, modifier = Modifier.size(18.dp))
            }
        }
        Text("PARTY X", color = PxMuted.copy(alpha = .55f), fontSize = 9.sp, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun HomeIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, lightTheme: Boolean = false, onClick: () -> Unit) {
    Surface(
        Modifier.size(38.dp).clickable(onClick = onClick),
        color = if(lightTheme) Color.White else PxPanel,
        shape = CircleShape,
        border = BorderStroke(1.dp, if(lightTheme) Color(0xFFEED9A6) else PxMuted.copy(alpha = .22f))
    , shadowElevation = 4.dp) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = if(lightTheme) Color(0xFF80602A) else PxWhite, modifier = Modifier.size(18.dp))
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
    lightTheme: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier.clickable(onClick = onClick),
        color = if(lightTheme) Color(0xFFFFF1D1) else PxPanelSoft,
        shape = RoundedCornerShape(12.dp)
    , shadowElevation = 6.dp) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Column {
                Text(label, color = if(lightTheme) Color(0xFF806F54) else PxMuted, fontSize = 9.sp)
                Text(value, color = if(lightTheme) Color(0xFF302719) else PxWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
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
    , shadowElevation = 6.dp) {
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
