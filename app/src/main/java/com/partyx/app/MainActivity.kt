package com.partyx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val Gold = Color(0xFFFFC400)
private val Gold2 = Color(0xFFFF9D00)
private val Deep = Color(0xFF100904)
private val Panel = Color(0xFF21140B)
private val Cream = Color(0xFFFFF3D8)
private val Muted = Color(0xFFBDA987)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Deep, surface = Panel)) { PartyXApp() } }
    }
}

private data class Game(val name: String, val icon: String, val players: String, val color: Color)
private val games = listOf(
    Game("مافیا", "🕵🏻", "۲ تا ۱۰", Color(0xFF8F211B)),
    Game("دوز", "🎲", "۲ نفر", Color(0xFF263B78)),
    Game("منچ", "🧩", "۲ تا ۴", Color(0xFF287747)),
    Game("دار کلمات", "❔", "۱ تا ۸", Color(0xFF77501A)),
    Game("چهار در یک خط", "🔴", "۲ نفر", Color(0xFF12618B)),
    Game("اونو", "🃏", "۲ تا ۱۰", Color(0xFF553080)),
    Game("اسم و فامیل", "🔤", "۲ تا ۸", Color(0xFF986015)),
    Game("نقاشی و حدس", "🎨", "۲ تا ۸", Color(0xFF526D2A))
)

@Composable
fun PartyXApp() {
    var page by remember { mutableStateOf("خانه") }
    var selectedGame by remember { mutableStateOf<String?>(null) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF4A2608), Deep, Color(0xFF080503))))) {
            Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFF4A2D16), border = BorderStroke(1.dp, Gold)) {
                        Text("👦🏻", Modifier.padding(9.dp), fontSize = 25.sp)
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text("Artin", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text("Lv.15", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Box(Modifier.fillMaxWidth(.78f).height(6.dp).background(Color(0xFF49331B), CircleShape)) {
                            Box(Modifier.fillMaxWidth(.55f).fillMaxHeight().background(Brush.horizontalGradient(listOf(Gold, Gold2)), CircleShape))
                        }
                    }
                    Surface(color = Color(0xFF402708), shape = RoundedCornerShape(22.dp), border = BorderStroke(1.dp, Gold)) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙", fontSize = 17.sp); Text(" 12,750", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("  ＋", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    IconButton(onClick = { page = "اعلان‌ها" }) { Icon(Icons.Default.Notifications, null, tint = Cream) }
                    IconButton(onClick = { page = "تنظیمات" }) { Icon(Icons.Default.Settings, null, tint = Cream) }
                }
                if (page == "خانه") {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Column(Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("♛", color = Gold, fontSize = 39.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("PARTY", color = Color.White, fontSize = 37.sp, fontWeight = FontWeight.Black)
                                Text(" X", color = Gold, fontSize = 43.sp, fontWeight = FontWeight.Black)
                            }
                            Text("Play  •  Chat  •  Enjoy", color = Cream, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            ActionTile("♛", "کلن", Color(0xFF781BC0), Modifier.weight(1f)) { page = "کلن" }
                            ActionTile("⌂", "اتاق خصوصی", Color(0xFF0864B6), Modifier.weight(1f)) { page = "اتاق خصوصی" }
                            ActionTile("♟", "بازی سریع", Color(0xFF219A35), Modifier.weight(1f)) { selectedGame = "بازی سریع" }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 13.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("بازی‌ها", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f)); Text("همه بازی‌ها", color = Gold, fontSize = 11.sp)
                        }
                        LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.fillMaxWidth().height(238.dp), userScrollEnabled = false, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(games) { game ->
                                Surface(color = game.color, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().height(115.dp).clickable { selectedGame = game.name }, border = BorderStroke(1.dp, Gold.copy(alpha=.65f)), shadowElevation = 5.dp) {
                                    Column(Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        Text(game.icon, fontSize = 27.sp)
                                        Text(game.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 12.sp)
                                        Text("♟ ${game.players}", color = Cream, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 11.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActionTile("🛍️", "فروشگاه", Color(0xFF8A4A08), Modifier.weight(1f)) { page = "فروشگاه" }
                            ActionTile("🎁", "کد جایزه", Color(0xFF8A4A08), Modifier.weight(1f)) { page = "کد جایزه" }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 9.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoPanel("🏪", "فروشگاه", "استیکر، پوسته و آیتم‌ها", Modifier.weight(1f)) { page = "فروشگاه" }
                            InfoPanel("🎁", "کد جایزه", "کد خود را وارد کنید", Modifier.weight(1f)) { page = "کد جایزه" }
                        }
                    }
                } else if (page == "آپدیت") {
                    UpdatePage()
                } else {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(page, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(18.dp))
                        Text(when(page) { "فروشگاه" -> "استیکرها  •  پوسته‌ها  •  آیتم‌ها"; "کلن" -> "ساخت کلن  •  جست‌وجوی کلن"; "اتاق خصوصی" -> "ساخت اتاق  •  ورود با کد"; "کد جایزه" -> "کد جایزه را وارد کنید"; "چت" -> "دوستان  •  گفت‌وگوهای کلن"; else -> "تنظیمات حساب  •  زبان  •  اعلان‌ها" }, color = Cream, fontSize = 16.sp)
                        if (page == "فروشگاه") Text("خریدهای درون‌برنامه‌ای در این نسخه فقط نمایشی هستند.", color = Muted, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp).background(Color(0xE8170E08), RoundedCornerShape(17.dp)).padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("خانه", "چت", "رتبه‌بندی", "فروشگاه", "تنظیمات").forEach { item ->
                        Column(Modifier.clickable { page = item }, horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(when(item) { "خانه" -> "⌂"; "چت" -> "▤"; "رتبه‌بندی" -> "🏆"; "فروشگاه" -> "▣"; else -> "⚙" }, color = if(page==item) Gold else Muted, fontSize = 21.sp)
                            Text(item, color = if(page==item) Gold else Cream, fontSize = 10.sp, fontWeight = if(page==item) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
            if (selectedGame != null) AlertDialog(onDismissRequest = { selectedGame = null }, title = { Text(selectedGame ?: "", color = Gold) }, text = { Text("برای ورود به بازی، اتاق عمومی یا خصوصی را انتخاب کن.", color = Cream) }, confirmButton = { TextButton(onClick = { selectedGame = null }) { Text("متوجه شدم", color = Gold) } }, containerColor = Panel)
        }
    }
}

@Composable private fun ActionTile(icon: String, title: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color = color, shape = RoundedCornerShape(14.dp), modifier = modifier.height(62.dp).clickable(onClick=onClick), border = BorderStroke(1.dp, Gold.copy(alpha=.55f)), shadowElevation = 5.dp) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(icon, fontSize=22.sp); Text(title, color=Color.White, fontWeight=FontWeight.Bold, fontSize=11.sp) }
    }
}
@Composable private fun InfoPanel(icon: String, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color=Brush.verticalGradient(listOf(Color(0xFF57300D), Panel)).let { Panel }, shape=RoundedCornerShape(14.dp), modifier=modifier.height(77.dp).clickable(onClick=onClick), border=BorderStroke(1.dp,Gold.copy(alpha=.45f))) {
        Row(Modifier.fillMaxSize().padding(8.dp), verticalAlignment=Alignment.CenterVertically) {
            Text(icon,fontSize=27.sp); Column(Modifier.weight(1f).padding(horizontal=7.dp)) { Text(title,color=Cream,fontWeight=FontWeight.Bold,fontSize=13.sp); Text(subtitle,color=Muted,fontSize=9.sp,maxLines=2) }; Text("❯",color=Gold,fontSize=19.sp)
        }
    }
}
