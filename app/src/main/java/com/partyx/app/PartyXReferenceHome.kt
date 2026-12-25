package com.partyx.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxInk = Color(0xFF282318)
private val PxGold = Color(0xFFFFC629)
private val PxGoldDeep = Color(0xFFF29A18)
private val PxMuted = Color(0xFF897B62)
private val PxPaper = Color(0xFFFFFCF4)

private data class LobbyGame2(
    val title: String,
    val symbol: String,
    val players: String,
    val tint: Color,
    val description: String,
    val tag: String
)

@Composable
fun PartyXReferenceHome(
    username: String,
    profile: JSONObject?,
    onSelectGame: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    onlinePlayers: Int = 0,
    activeEndpoint: String = "",
    lightTheme: Boolean = true
) {
    val games = listOf(
        LobbyGame2("مافیا", "♟", "۴ تا ۱۰ نفر", Color(0xFFE7A52C), "نقش‌ها را پیدا کن", "استراتژی"),
        LobbyGame2("منچ", "🎲", "۲ تا ۴ نفر", Color(0xFFE4A52B), "مهره‌ها را به خانه برسان", "خانوادگی"),
        LobbyGame2("اونو", "UNO", "۲ تا ۱۰ نفر", Color(0xFFE85D43), "کارت آخر را زودتر تمام کن", "کارتی"),
        LobbyGame2("نقاشی و حدس", "✎", "۲ تا ۸ نفر", Color(0xFF4A9DDB), "بکش تا بقیه حدس بزنند", "خلاقیت"),
        LobbyGame2("اسم و فامیل", "ش", "۲ تا ۸ نفر", Color(0xFF3BA982), "سرعت و حافظه‌ات را بسنج", "فکری"),
        LobbyGame2("چهار در یک خط", "●", "۲ نفر", Color(0xFF6D82D8), "چهار مهره را ردیف کن", "رقابتی"),
        LobbyGame2("دوز", "✕", "۲ نفر", Color(0xFFE28B43), "یک رقابت سریع", "سریع"),
        LobbyGame2("دار کلمات", "ABC", "۲ تا ۸ نفر", Color(0xFFB77BC8), "کلمه پنهان را پیدا کن", "کلمات")
    )
    val coins = profile?.optInt("coins")?.toString() ?: "—"
    val gems = profile?.optInt("gems")?.toString() ?: "—"
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)
    val trophies = profile?.let { (if (it.has("trophies")) it.optInt("trophies") else it.optInt("wins")).toString() } ?: "—"
    val initial = username.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val background = if (lightTheme) Color(0xFFFFFAEF) else Color(0xFF15130F)
    val surface = if (lightTheme) Color.White else Color(0xFF242018)
    val ink = if (lightTheme) PxInk else Color(0xFFFFF6E3)
    val muted = if (lightTheme) PxMuted else Color(0xFFB9AA8D)
    val line = if (lightTheme) Color(0xFFEDE3CF) else Color(0xFF4C4230)
    val heroGradient = if (lightTheme) listOf(Color(0xFFFFD95A), Color(0xFFFFB928), Color(0xFFFFE6A0))
        else listOf(Color(0xFF61440E), Color(0xFF3D2D13), Color(0xFF282116))
    val infinite = rememberInfiniteTransition(label = "pxHome")
    val glow by infinite.animateFloat(
        initialValue = .88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heroGlow"
    )

    var homeEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { homeEntered = true }
    val homeAlpha by animateFloatAsState(if (homeEntered) 1f else 0f, tween(520, easing = FastOutSlowInEasing), label = "homeFade")
    val homeOffset by animateFloatAsState(if (homeEntered) 0f else 24f, tween(620, easing = FastOutSlowInEasing), label = "homeRise")

    Column(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = homeAlpha; translationY = homeOffset }
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PARTY X", color = PxGoldDeep, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.4.sp)
                Text("سلام، ${username.ifBlank { "بازیکن" }}", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("امروز کدوم بازی رو انتخاب می‌کنی؟", color = muted, fontSize = 10.sp)
                Surface(
                    color = if (lightTheme) Color(0xFFEAF7EC) else Color(0xFF203528),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (lightTheme) Color(0xFFCBE8D0) else Color(0xFF365B40))
                ) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF35A65A)))
                        Text("  $onlinePlayers بازیکن آنلاین", color = if (lightTheme) Color(0xFF28643A) else Color(0xFFB7E9C0), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            HomeTopAction(Icons.Default.NotificationsNone, "اعلان‌ها") { onOpenPage("اعلان‌ها") }
            Spacer(Modifier.width(7.dp))
            HomeTopAction(Icons.Default.Forum, "پیام‌ها") { onOpenPage("چت") }
            Spacer(Modifier.width(9.dp))
            Surface(
                Modifier.size(43.dp).clickable { onOpenPage("پروفایل") },
                shape = CircleShape,
                color = if (lightTheme) Color(0xFFFFE8A6) else Color(0xFF493719),
                border = BorderStroke(2.dp, PxGold),
                shadowElevation = 5.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initial, color = if (lightTheme) Color(0xFF76500D) else PxGold, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        // New player dashboard: compact, clear hierarchy instead of the previous large player card.
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = surface,
            border = BorderStroke(1.dp, line),
            shadowElevation = 3.dp
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("پیشرفت بازیکن", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("سطح $level", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                            Text("  •  در مسیر قهرمانی", color = muted, fontSize = 9.sp, modifier = Modifier.padding(bottom = 4.dp))
                        }
                    }
                    Box(
                        Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(PxGold, Color(0xFFFFE9A9))))
                            .graphicsLayer { scaleX = glow; scaleY = glow },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFF76500D), modifier = Modifier.size(27.dp))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerMetric("سکه", coins, Icons.Default.MonetizationOn, Color(0xFFE3A21A), lightTheme, Modifier.weight(1f)) { onOpenPage("فروشگاه") }
                    PlayerMetric("جم", gems, Icons.Default.Diamond, Color(0xFF4A9BD6), lightTheme, Modifier.weight(1f)) { onOpenPage("فروشگاه") }
                    PlayerMetric("جام", trophies, Icons.Default.EmojiEvents, Color(0xFFB78335), lightTheme, Modifier.weight(1f)) { onOpenPage("رتبه‌بندی") }
                }
            }
        }

        // Main action is intentionally a single, strong visual focal point.
        PressableHomeCard(onClick = { onOpenPage("اتاق خصوصی") }) {
            Box(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(heroGradient))
            ) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(160.dp)
                        .graphicsLayer { scaleX = glow; scaleY = glow }
                        .background(Brush.radialGradient(listOf(Color.White.copy(alpha = .46f), Color.Transparent)))
                )
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("بازی با دوستات", color = if (lightTheme) Color(0xFF68420B) else Color(0xFFFFE8A6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("اتاق خصوصی بساز", color = if (lightTheme) Color(0xFF30220B) else Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("کد اتاق را به دوستانت بده و با هم بازی کنید.", color = if (lightTheme) Color(0xFF654A20) else Color(0xFFFFE9C0), fontSize = 10.sp)
                        Surface(color = if (lightTheme) Color(0xFF34230A) else Color(0xFFFFD45B), shape = RoundedCornerShape(12.dp)) {
                            Text("ساخت یا ورود به اتاق  ←", color = if (lightTheme) Color.White else Color(0xFF35240A), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                    Box(
                        Modifier.size(67.dp).clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = .38f))
                            .border(1.dp, Color.White.copy(alpha = .65f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MeetingRoom, null, tint = if (lightTheme) Color(0xFF76500D) else PxGold, modifier = Modifier.size(37.dp))
                    }
                }
            }
        }

        // Event is now a compact editorial banner rather than another full-sized card.
        Surface(
            Modifier.fillMaxWidth().clickable { onOpenPage("رویدادها") },
            color = surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, line),
            shadowElevation = 2.dp
        ) {
            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(49.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFFFFE7B4)), contentAlignment = Alignment.Center) {
                    Text("🐉", fontSize = 27.sp)
                }
                Column(Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("رویداد ویژه", color = PxGoldDeep, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    Text("نبرد موجودات", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text("تیمت را ارتقا بده و وارد میدان شو", color = muted, fontSize = 9.sp)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = muted)
            }
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌ها", color = ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("یک بازی را انتخاب کن و وارد رقابت شو", color = muted, fontSize = 10.sp)
            }
            Text("${games.size} بازی", color = PxGoldDeep, fontSize = 10.sp, fontWeight = FontWeight.Black)
        }

        games.forEachIndexed { index, game ->
            GameLaunchCardV2(
                game = game,
                index = index,
                surface = surface,
                ink = ink,
                muted = muted,
                line = line,
                lightTheme = lightTheme,
                modifier = Modifier.fillMaxWidth()
            ) { onSelectGame(game.title) }
        }

        Surface(
            Modifier.fillMaxWidth().clickable { onOpenPage("تنظیمات") },
            color = surface,
            shape = RoundedCornerShape(17.dp),
            border = BorderStroke(1.dp, line),
            shadowElevation = 1.dp
        ) {
            Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Wifi, null, tint = Color(0xFF39A77B), modifier = Modifier.size(19.dp))
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text("اتصال سرور", color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(activeEndpoint.ifBlank { "برای تنظیم اتصال لمس کن" }, color = muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(color = Color(0xFF39A77B).copy(alpha = .12f), shape = CircleShape) {
                    Icon(Icons.Default.ChevronLeft, null, tint = Color(0xFF39A77B), modifier = Modifier.padding(5.dp).size(16.dp))
                }
            }
        }
        Text("PLAY TOGETHER  •  PARTY X", color = muted.copy(alpha = .7f), fontSize = 8.sp, letterSpacing = 1.8.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun PressableHomeCard(onClick: () -> Unit, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .975f else 1f, spring(dampingRatio = .58f, stiffness = 650f), label = "pxHomePress")
    Surface(
        Modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(23.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = .72f)),
        shadowElevation = 8.dp
    ) { content() }
}

@Composable
private fun GameLaunchCardV2(
    game: LobbyGame2,
    index: Int,
    surface: Color,
    ink: Color,
    muted: Color,
    line: Color,
    lightTheme: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    var entered by remember(game.title) { mutableStateOf(false) }
    LaunchedEffect(game.title) { kotlinx.coroutines.delay(index * 65L); entered = true }
    val entrance by animateFloatAsState(if (entered) 1f else 0f, tween(360, easing = FastOutSlowInEasing), label = "gameCardEntrance")
    val rise by animateFloatAsState(if (entered) 0f else 18f, tween(420, easing = FastOutSlowInEasing), label = "gameCardRise")
    val scale by animateFloatAsState(if (pressed) .975f else 1f, spring(dampingRatio = .58f, stiffness = 680f), label = "pxGameCard")
    Surface(
        modifier.graphicsLayer { alpha = entrance; translationY = rise; scaleX = scale; scaleY = scale }
            .height(94.dp)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(21.dp),
        border = BorderStroke(1.dp, if (lightTheme) game.tint.copy(alpha = .24f) else line),
        shadowElevation = if (pressed) 1.dp else 5.dp
    ) {
        Row(
            Modifier.fillMaxSize().background(
                if (lightTheme) Brush.horizontalGradient(listOf(Color.White, game.tint.copy(alpha = .055f), Color(0xFFFFFCF5)))
                else Brush.horizontalGradient(listOf(Color(0xFF28231A), surface, game.tint.copy(alpha = .07f))),
                RoundedCornerShape(21.dp)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.fillMaxHeight().width(4.dp).background(
                    Brush.verticalGradient(listOf(game.tint.copy(alpha = .45f), game.tint, game.tint.copy(alpha = .55f)))
                )
            )
            Box(
                Modifier.padding(start = 11.dp).size(57.dp).clip(RoundedCornerShape(17.dp))
                    .background(Brush.linearGradient(listOf(game.tint.copy(alpha = .25f), game.tint.copy(alpha = .08f))))
                    .border(1.dp, game.tint.copy(alpha = .38f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(game.symbol, color = game.tint, fontSize = if (game.symbol.length > 2) 12.sp else 26.sp, fontWeight = FontWeight.Black)
            }
            Column(
                Modifier.weight(1f).padding(horizontal = 11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(game.title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Spacer(Modifier.width(7.dp))
                    Surface(color = game.tint.copy(alpha = .13f), shape = RoundedCornerShape(8.dp)) {
                        Text(game.tag, color = game.tint, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                    }
                }
                Text(game.description, color = muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups, null, tint = game.tint.copy(alpha = .85f), modifier = Modifier.size(11.dp))
                    Text(game.players, color = muted, fontSize = 8.sp, modifier = Modifier.padding(start = 4.dp))
                    Spacer(Modifier.weight(1f))
                    Text("ورود به بازی", color = if (lightTheme) PxGoldDeep else Color(0xFFFFD978), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
            Surface(
                color = game.tint.copy(alpha = if (lightTheme) .12f else .18f),
                shape = CircleShape,
                border = BorderStroke(1.dp, game.tint.copy(alpha = .20f))
            ) {
                Icon(Icons.Default.ArrowBackIosNew, null, tint = game.tint, modifier = Modifier.padding(10.dp).size(11.dp))
            }
            Spacer(Modifier.width(10.dp))
        }
    }
}
@Composable
private fun HomeTopAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        Modifier.size(36.dp).clickable(onClick = onClick),
        color = Color.Transparent,
        shape = CircleShape,
        border = BorderStroke(1.dp, PxGold.copy(alpha = .34f))
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, label, tint = PxMuted, modifier = Modifier.size(17.dp)) }
    }
}

@Composable
private fun PlayerMetric(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    lightTheme: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier.clickable(onClick = onClick),
        color = if (lightTheme) Color(0xFFFFF8E8) else Color(0xFF30291E),
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(1.dp, if (lightTheme) Color(0xFFF0E4C9) else Color(0xFF51432D))
    ) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Column {
                Text(label, color = if (lightTheme) Color(0xFF897B62) else Color(0xFFC6B58F), fontSize = 8.sp)
                Text(value, color = if (lightTheme) PxInk else Color(0xFFFFF3D8), fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
        }
    }
}
