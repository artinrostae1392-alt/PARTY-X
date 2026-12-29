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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private data class PxArcadeEntry(
    val title: String,
    val code: String,
    val players: String,
    val category: String,
    val accent: Color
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
    val background = if (lightTheme) Color(0xFFFFFFFF) else Color(0xFF080808)
    val surface = if (lightTheme) Color(0xFFF4F4F1) else Color(0xFF171717)
    val foreground = if (lightTheme) Color(0xFF151515) else Color(0xFFF4F4F0)
    val secondary = if (lightTheme) Color(0xFF77776F) else Color(0xFFAAAAA0)
    val stroke = if (lightTheme) Color(0xFFE2E2DC) else Color(0xFF303030)
    val yellow = Color(0xFFFFC928)
    val games = remember {
        listOf(
            PxArcadeEntry("مافیا", "MF", "۴–۱۰ نفر", "گروهی", Color(0xFFB66A48)),
            PxArcadeEntry("منچ", "LU", "۲–۴ نفر", "رومیزی", Color(0xFF399B72)),
            PxArcadeEntry("اونو", "UNO", "۲–۱۰ نفر", "کارتی", Color(0xFFE05A50)),
            PxArcadeEntry("نقاشی و حدس", "DR", "۲–۸ نفر", "خلاقانه", Color(0xFF7186D5)),
            PxArcadeEntry("اسم و فامیل", "NF", "۲–۸ نفر", "فکری", Color(0xFF359BB4)),
            PxArcadeEntry("چهار در یک خط", "4X", "۲ نفر", "رومیزی", Color(0xFFB78A35)),
            PxArcadeEntry("دوز", "XO", "۲ نفر", "سریع", Color(0xFF7E9B62)),
            PxArcadeEntry("دار کلمات", "ABC", "۲–۸ نفر", "کلمات", Color(0xFF9A75B5))
        )
    }
    val categories = listOf("همه", "گروهی", "رومیزی", "کارتی", "خلاقانه", "فکری", "سریع", "کلمات")
    var selectedCategory by remember { mutableStateOf("همه") }
    val visibleGames = if (selectedCategory == "همه") games else games.filter { it.category == selectedCategory }
    val displayName = username.ifBlank { "بازیکن" }
    val level = (profile?.optInt("level", 1) ?: 1).coerceAtLeast(1)
    val coins = profile?.optInt("coins")?.toString() ?: "—"
    val gems = profile?.optInt("gems")?.toString() ?: "—"

    Column(
        modifier = Modifier.fillMaxSize().background(background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PARTY X", color = foreground, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                Text("سلام $displayName  •  سطح $level", color = secondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                onClick = { onOpenPage("اعلان‌ها") },
                shape = CircleShape,
                color = surface,
                border = BorderStroke(1.dp, stroke),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.NotificationsNone, null, tint = foreground, modifier = Modifier.size(20.dp))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().shadow(7.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFFFE27A), yellow, Color(0xFFEBAE0C))))
                .clickable { onOpenPage("اتاق خصوصی") }.padding(horizontal = 17.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("ورود به بازی", color = Color(0xFF17130A), fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("اتاق بساز و دوستانت را دعوت کن", color = Color(0xFF514016), fontSize = 10.sp)
            }
            Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF17130A), modifier = Modifier.size(25.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PxArcadeStat("آنلاین", onlinePlayers.toString(), Icons.Default.Wifi, surface, foreground, secondary, stroke, Modifier.weight(1f))
            PxArcadeStat("سکه", coins, Icons.Default.MonetizationOn, surface, foreground, secondary, stroke, Modifier.weight(1f)) {
                onOpenPage("فروشگاه")
            }
            PxArcadeStat("جم", gems, Icons.Default.Diamond, surface, foreground, secondary, stroke, Modifier.weight(1f)) {
                onOpenPage("فروشگاه")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("انتخاب بازی", color = foreground, fontSize = 19.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Text("${visibleGames.size} عنوان", color = secondary, fontSize = 10.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            categories.forEach { category ->
                val selected = selectedCategory == category
                Surface(
                    onClick = { selectedCategory = category },
                    color = if (selected) yellow else surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (selected) yellow else stroke),
                    shadowElevation = if (selected) 3.dp else 0.dp
                ) {
                    Text(
                        category,
                        color = if (selected) Color(0xFF17130A) else secondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            visibleGames.forEachIndexed { index, game ->
                Surface(
                    onClick = { onSelectGame(game.title) },
                    color = surface,
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, stroke),
                    shadowElevation = if (lightTheme) 3.dp else 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            (index + 1).toString().padStart(2, '0'),
                            color = secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(27.dp)
                        )
                        Box(Modifier.size(49.dp), contentAlignment = Alignment.TopStart) {
                            Box(
                                Modifier.padding(start = 4.dp, top = 5.dp).size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(game.accent.copy(alpha = if (lightTheme) .32f else .42f))
                            )
                            Box(
                                Modifier.padding(start = 1.dp, top = 1.dp).size(42.dp)
                                    .shadow(5.dp, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(
                                        game.accent.copy(alpha = if (lightTheme) .28f else .38f),
                                        game.accent.copy(alpha = if (lightTheme) .12f else .22f),
                                        surface
                                    )))
                                    .graphicsLayer { rotationZ = -2f },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(game.code, color = game.accent, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(game.title, color = foreground, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${game.category}  •  ${game.players}", color = secondary, fontSize = 9.sp)
                        }
                        Icon(Icons.Default.ChevronLeft, null, tint = yellow, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(surface)
                .clickable { onOpenPage("تنظیمات") }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Settings, null, tint = yellow, modifier = Modifier.size(18.dp))
            Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                Text("اتصال و تنظیمات", color = foreground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(activeEndpoint.ifBlank { "مدیریت سرور و تنظیمات برنامه" }, color = secondary, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ArrowBack, null, tint = secondary, modifier = Modifier.size(16.dp))
        }
        Text("PLAY TOGETHER  /  PARTY X", color = secondary, fontSize = 8.sp, letterSpacing = 1.5.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun PxArcadeStat(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    background: Color,
    foreground: Color,
    secondary: Color,
    stroke: Color,
    modifier: Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier,
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        color = background,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, stroke),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, null, tint = Color(0xFFE4AD16), modifier = Modifier.size(13.dp))
                Text(label, color = secondary, fontSize = 9.sp)
            }
            Text(value, color = foreground, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
    }
}
