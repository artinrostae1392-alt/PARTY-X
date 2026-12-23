package com.partyx.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxInk = Color(0xFF352719)
private val PxGold = Color(0xFFFFB52E)
private val PxGoldDeep = Color(0xFFF08A24)
private val PxCream = Color(0xFFFFFBF2)
private val PxMuted = Color(0xFF89765B)

private data class LobbyGame2(val title: String, val symbol: String, val players: String, val tint: Color, val description: String)

@Composable
fun PartyXReferenceHome(
    username: String,
    profile: JSONObject?,
    onSelectGame: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    activeEndpoint: String = "",
    lightTheme: Boolean = true
) {
    val games = listOf(
        LobbyGame2("دوز", "✕", "۲ نفر", Color(0xFFFFC857), "رقابت سریع و دونفره"),
        LobbyGame2("مافیا", "♟", "۴ تا ۱۰ نفر", Color(0xFFFFA928), "نقش‌ها را پیدا کن"),
        LobbyGame2("منچ", "🎲", "۲ تا ۴ نفر", Color(0xFFE5A52E), "مهره‌ها را به خانه برسان"),
        LobbyGame2("اونو", "UNO", "۲ تا ۱۰ نفر", Color(0xFFFFB938), "کارت آخر را زودتر تمام کن"),
        LobbyGame2("اسم و فامیل", "ش", "۲ تا ۸ نفر", Color(0xFFD99A27), "ذهن و سرعتت را بسنج"),
        LobbyGame2("چهار در یک خط", "●", "۲ نفر", Color(0xFFFFD978), "چهار مهره را ردیف کن"),
        LobbyGame2("دار کلمات", "ABC", "۲ تا ۸ نفر", Color(0xFFE9B64D), "کلمه پنهان را حدس بزن"),
        LobbyGame2("نقاشی و حدس", "✎", "۲ تا ۸ نفر", Color(0xFFFF9E3D), "بکش تا بقیه حدس بزنند")
    )
    val coins = profile?.optInt("coins")?.toString() ?: "—"
    val gems = profile?.optInt("gems")?.toString() ?: "—"
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)
    val trophies = profile?.let { (if (it.has("trophies")) it.optInt("trophies") else it.optInt("wins")).toString() } ?: "—"
    val initial = username.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val bg = if (lightTheme) listOf(Color(0xFFFFFCF5), Color(0xFFFFF4DC), Color(0xFFFFF9EF)) else listOf(Color(0xFF211A0F), Color(0xFF17130D))
    val ink = if (lightTheme) PxInk else Color(0xFFFFF2D4)
    val muted = if (lightTheme) PxMuted else Color(0xFFC6AD78)
    val panel = if (lightTheme) Color.White else Color(0xFF282116)

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(bg))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("سلام، ${username.ifBlank { "بازیکن" }}", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("آماده‌ای یه خاطره رقابتی بسازی؟", color = muted, fontSize = 11.sp)
            }
            HomeIconButton(Icons.Default.Notifications, "اعلان‌ها", lightTheme) { onOpenPage("اعلان‌ها") }
            Spacer(Modifier.width(6.dp))
            HomeIconButton(Icons.Default.Forum, "چت", lightTheme) { onOpenPage("چت") }
            Spacer(Modifier.width(6.dp))
            HomeIconButton(Icons.Default.Settings, "تنظیمات", lightTheme) { onOpenPage("تنظیمات") }
            Spacer(Modifier.width(7.dp))
            Surface(Modifier.size(42.dp).clickable { onOpenPage("پروفایل") }, shape = CircleShape,
                color = if (lightTheme) Color(0xFFFFE8B4) else Color(0xFF493719),
                border = BorderStroke(2.dp, PxGold), shadowElevation = 7.dp) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initial, color = if (lightTheme) Color(0xFF8A5410) else PxGold, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        // Player identity card with a layered, warm glass treatment.
        Surface(
            Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp), color = Color.Transparent,
            border = BorderStroke(1.dp, Color.White.copy(alpha = .8f))
        ) {
            Box(Modifier.background(Brush.linearGradient(if (lightTheme)
                listOf(Color(0xFFFFD978), Color(0xFFFFF0C9), Color(0xFFFFE4A1))
                else listOf(Color(0xFF493719), Color(0xFF302516), Color(0xFF211A0F))))) {
                Box(Modifier.align(Alignment.TopEnd).size(145.dp).background(Brush.radialGradient(listOf(Color.White.copy(alpha=.55f), Color.Transparent))))
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("کارت بازیکن", color = if (lightTheme) Color(0xFF8A5A18) else PxGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("سطح $level", color = ink, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            Text("هر مسابقه، یک قدم جلوتر", color = muted, fontSize = 10.sp)
                        }
                        Surface(Modifier.size(55.dp), shape = RoundedCornerShape(18.dp), color = Color.White.copy(alpha=.42f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha=.8f)), shadowElevation = 8.dp) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFB77B16), modifier = Modifier.size(31.dp)) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeStat(Icons.Default.MonetizationOn, "سکه", coins, Color(0xFFE6A01C), Modifier.weight(1f), lightTheme) { onOpenPage("فروشگاه") }
                        HomeStat(Icons.Default.Diamond, "جم", gems, Color(0xFFE5A52E), Modifier.weight(1f), lightTheme) { onOpenPage("فروشگاه") }
                        HomeStat(Icons.Default.EmojiEvents, "جام", trophies, Color(0xFFB77B16), Modifier.weight(1f), lightTheme) { onOpenPage("رتبه‌بندی") }
                    }
                }
            }
        }

        // Main action stays visually distinct from the game catalogue.
        PressableHomeCard(onClick = { onOpenPage("اتاق خصوصی") }) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFFFB52E), Color(0xFFFFD978), Color(0xFFFFE8B0))))) {
                Box(Modifier.align(Alignment.TopEnd).size(130.dp).background(Brush.radialGradient(listOf(Color.White.copy(alpha=.65f), Color.Transparent))))
                Row(Modifier.padding(horizontal = 16.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("اتاق خصوصی دوستان", color = Color(0xFF4A3212), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("اتاق بساز، کدت را بفرست و با هم بازی کنید", color = Color(0xFF72501E), fontSize = 10.sp)
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF3B2A17), shadowElevation = 5.dp) {
                            Text("ساخت یا ورود به اتاق  ←", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal=12.dp, vertical=8.dp))
                        }
                    }
                    Surface(Modifier.size(62.dp), shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha=.52f),
                        border = BorderStroke(1.dp, Color.White), shadowElevation = 8.dp) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.MeetingRoom, null, tint = Color(0xFF9A6414), modifier = Modifier.size(36.dp)) }
                    }
                }
            }
        }

        PressableHomeCard(onClick = { onOpenPage("رویدادها") }) {
            Row(Modifier.fillMaxWidth().background(Brush.linearGradient(if (lightTheme) listOf(Color(0xFFFFD978), Color(0xFFFFB52E), Color(0xFFFFE8B0)) else listOf(Color(0xFF493719), Color(0xFF302516), Color(0xFF211A0F)))).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("رویداد ویژه", color = if (lightTheme) Color(0xFF765016) else Color(0xFFFFD978), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("نبرد موجودات", color = if (lightTheme) Color(0xFF3B2A17) else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Text("تیمت را ارتقا بده و وارد میدان شو", color = if (lightTheme) Color(0xFF72501E) else Color(0xFFFFE9BE), fontSize = 10.sp)
                    Text("مشاهده رویداد  ←", color = if (lightTheme) Color(0xFF765016) else Color(0xFFFFD978), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Surface(Modifier.size(66.dp), shape = RoundedCornerShape(21.dp), color = Color.White.copy(alpha=.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha=.18f))) {
                    Box(contentAlignment = Alignment.Center) { Text("🐉", fontSize = 37.sp) }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("انتخاب بازی", color = ink, fontSize = 19.sp, fontWeight = FontWeight.Black)
                Text("یکی را انتخاب کن و وارد رقابت شو", color = muted, fontSize = 10.sp)
            }
            Surface(color = Color(0xFFFFE8B4), shape = RoundedCornerShape(30.dp)) {
                Text("۸ بازی", color = Color(0xFF8A5410), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal=11.dp, vertical=7.dp))
            }
        }

        games.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { game ->
                    GameLaunchCard(game, panel, ink, muted, Modifier.weight(1f)) { onSelectGame(game.title) }
                }
            }
        }

        Surface(Modifier.fillMaxWidth().clickable { onOpenPage("تنظیمات") }, color = panel,
            shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, PxGold.copy(alpha=.26f)), shadowElevation = 5.dp) {
            Row(Modifier.padding(horizontal=13.dp, vertical=12.dp), verticalAlignment=Alignment.CenterVertically) {
                Surface(color = Color(0xFF55B98B).copy(alpha=.13f), shape = RoundedCornerShape(11.dp)) {
                    Icon(Icons.Default.CloudDone, null, tint = Color(0xFF29966B), modifier = Modifier.padding(9.dp).size(18.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                    Text("وضعیت اتصال", color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(activeEndpoint.ifBlank { "برای تنظیم اتصال، لمس کن" }, color = muted, fontSize = 9.sp, maxLines=1, overflow=TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = muted)
            }
        }
        Text("PARTY X  •  PLAY TOGETHER", color = muted.copy(alpha=.65f), fontSize = 8.sp, letterSpacing=2.sp,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun PressableHomeCard(onClick: () -> Unit, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .975f else 1f, spring(dampingRatio=.55f, stiffness=650f), label="homePress")
    Surface(
        Modifier.fillMaxWidth().graphicsLayer { scaleX=scale; scaleY=scale }.clickable(interactionSource=interaction, indication=null, onClick=onClick),
        shape=RoundedCornerShape(23.dp), color=Color.Transparent, border=BorderStroke(1.dp, Color.White.copy(alpha=.75f)),
        shadowElevation=10.dp
    ) { content() }
}

@Composable
private fun GameLaunchCard(game: LobbyGame2, panel: Color, ink: Color, muted: Color, modifier: Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .965f else 1f, spring(dampingRatio=.52f, stiffness=700f), label="gameCardPress")
    Surface(
        modifier.graphicsLayer { scaleX=scale; scaleY=scale }.height(112.dp)
            .clickable(interactionSource=interaction, indication=null, onClick=onClick),
        shape=RoundedCornerShape(20.dp), color=panel,
        border=BorderStroke(1.dp, game.tint.copy(alpha=.25f)), shadowElevation=if(pressed) 2.dp else 8.dp
    ) {
        Column(Modifier.fillMaxSize().padding(11.dp), verticalArrangement=Arrangement.SpaceBetween) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Surface(Modifier.size(44.dp), shape=RoundedCornerShape(15.dp),
                    color=game.tint.copy(alpha=.13f), border=BorderStroke(1.dp, game.tint.copy(alpha=.25f)), shadowElevation=3.dp) {
                    Box(contentAlignment=Alignment.Center) {
                        Text(game.symbol, color=game.tint, fontSize=if(game.symbol.length>2) 12.sp else 25.sp, fontWeight=FontWeight.Black)
                    }
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, null, tint=muted.copy(alpha=.7f), modifier=Modifier.size(14.dp))
            }
            Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
                Text(game.title, color=ink, fontSize=12.sp, fontWeight=FontWeight.Black, maxLines=1, overflow=TextOverflow.Ellipsis)
                Text(game.players + "  •  " + game.description, color=muted, fontSize=8.sp, maxLines=1, overflow=TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HomeIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, lightTheme: Boolean, onClick: () -> Unit) {
    Surface(Modifier.size(36.dp).clickable(onClick=onClick), color=if(lightTheme) Color.White else Color(0xFF282116),
        shape=CircleShape, border=BorderStroke(1.dp, PxGold.copy(alpha=.28f)), shadowElevation=4.dp) {
        Box(contentAlignment=Alignment.Center) { Icon(icon, label, tint=if(lightTheme) Color(0xFF80602A) else Color(0xFFFFF2D4), modifier=Modifier.size(17.dp)) }
    }
}

@Composable
private fun HomeStat(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, tint: Color,
    modifier: Modifier, lightTheme: Boolean, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick=onClick), color=if(lightTheme) Color.White.copy(alpha=.68f) else Color(0xFF342A18),
        shape=RoundedCornerShape(14.dp), border=BorderStroke(1.dp, Color.White.copy(alpha=.65f)), shadowElevation=4.dp) {
        Row(Modifier.padding(horizontal=7.dp, vertical=9.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.Center) {
            Icon(icon, null, tint=tint, modifier=Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Column {
                Text(label, color=if(lightTheme) PxMuted else Color(0xFFC6AD78), fontSize=8.sp)
                Text(value, color=if(lightTheme) PxInk else Color(0xFFFFF2D4), fontSize=12.sp, fontWeight=FontWeight.Black, maxLines=1)
            }
        }
    }
}
