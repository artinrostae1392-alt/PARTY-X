package com.partyx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val Gold = Color(0xFFFFC400)
private val Deep = Color(0xFF160D05)
private val Panel = Color(0xFF2A190A)
private val Cream = Color(0xFFFFF2D2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Deep, surface = Panel)) { PartyXApp() } }
    }
}

private data class Game(val name: String, val icon: String, val players: String, val color: Color)
private val games = listOf(
    Game("مافیا", "🕵️", "۲ تا ۱۰ نفر", Color(0xFF9D271C)),
    Game("دوز", "❎", "۲ نفر", Color(0xFF243E78)),
    Game("منچ", "🎲", "۲ تا ۴ نفر", Color(0xFF267A43)),
    Game("دار کلمات", "🔤", "۱ تا ۸ نفر", Color(0xFF9A681A)),
    Game("چهار در یک خط", "🔴", "۲ نفر", Color(0xFF176D9D)),
    Game("اونو", "🃏", "۲ تا ۱۰ نفر", Color(0xFF493078)),
    Game("اسم و فامیل", "📝", "۲ تا ۸ نفر", Color(0xFF8A5A19)),
    Game("نقاشی و حدس", "🎨", "۲ تا ۸ نفر", Color(0xFF47722C))
)

@Composable
fun PartyXApp() {
    var page by remember { mutableStateOf("خانه") }
    var selectedGame by remember { mutableStateOf<String?>(null) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF3B2107), Deep, Color(0xFF090603))))) {
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(50), color = Gold.copy(alpha=.18f)) { Text("👤", Modifier.padding(12.dp), fontSize = 25.sp) }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) { Text("آرتین", color = Cream, fontWeight = FontWeight.Bold); Text("سطح ۱۵", color = Gold, fontSize = 12.sp) }
                    GoldPill("🪙 ۱۲٬۷۵۰  ＋")
                    IconButton(onClick = { page = "تنظیمات" }) { Icon(Icons.Default.Settings, null, tint = Gold) }
                }
                when (page) {
                    "خانه" -> {
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("♛", fontSize = 38.sp, color = Gold)
                            Text("PARTY X", fontSize = 38.sp, fontWeight = FontWeight.Black, color = Gold)
                            Text("PLAY  •  CHAT  •  ENJOY", fontSize = 11.sp, color = Cream.copy(alpha=.8f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                            ActionTile("♛", "کلن", Color(0xFF7623B7)) { page = "کلن" }
                            ActionTile("⌂", "اتاق خصوصی", Color(0xFF075DA8)) { page = "اتاق خصوصی" }
                            ActionTile("⚡", "بازی سریع", Color(0xFF198A43)) { selectedGame = "بازی سریع" }
                        }
                        Text("انتخاب بازی", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(games) { game ->
                                Surface(color = game.color, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().height(116.dp).clickable { selectedGame = game.name }, border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha=.7f))) {
                                    Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        Text(game.icon, fontSize = 31.sp)
                                        Text(game.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(game.players, color = Color.White.copy(alpha=.8f), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            ActionTile("🛍", "فروشگاه", Color(0xFF8B4D0B)) { page = "فروشگاه" }
                            ActionTile("🎁", "کد جایزه", Color(0xFF8B4D0B)) { page = "کد جایزه" }
                        }
                    }
                    "فروشگاه" -> SimplePage("فروشگاه", "استیکرها     پوسته‌ها     آیتم‌ها", "خریدهای درون‌برنامه‌ای فعلاً نمایشی هستند.")
                    "کلن" -> SimplePage("کلن‌ها", "ساخت کلن  •  جست‌وجوی کلن", "کلن‌ها، اعضا و گفت‌وگوی گروهی")
                    "اتاق خصوصی" -> SimplePage("اتاق خصوصی", "ساخت اتاق     ورود با کد", "برای بازی با دوستانت اتاق بساز.")
                    "کد جایزه" -> SimplePage("کد جایزه", "کد جایزه را وارد کن", "پس از اتصال به سرور، کدها بررسی می‌شوند.")
                    "آپدیت" -> UpdatePage()
                    "چت" -> SimplePage("چت", "دوستان     کلن‌ها", "گفت‌وگوها")
                    else -> SimplePage(page, "تنظیمات حساب     زبان     صدا", "مدیریت تنظیمات PARTY X")
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("خانه", "چت", "رتبه‌بندی", "فروشگاه", "آپدیت", "تنظیمات").forEach { item ->
                        Column(Modifier.clickable { page = item }, horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(when(item) { "خانه" -> "⌂"; "چت" -> "▤"; "رتبه‌بندی" -> "🏆"; "فروشگاه" -> "🛍"; "آپدیت" -> "↻"; else -> "⚙" }, color = if(page==item) Gold else Cream, fontSize = 20.sp)
                            Text(item, color = if(page==item) Gold else Cream, fontSize = 10.sp)
                        }
                    }
                }
            }
            if (selectedGame != null) AlertDialog(onDismissRequest = { selectedGame = null }, title = { Text(selectedGame ?: "", color = Gold) }, text = { Text("برای ورود به بازی، اتاق عمومی یا خصوصی را انتخاب کن.", color = Cream) }, confirmButton = { TextButton(onClick = { selectedGame = null }) { Text("متوجه شدم", color = Gold) } }, containerColor = Panel)
        }
    }
}

@Composable private fun GoldPill(text: String) { Surface(color = Color(0xFF5B390A), shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold)) { Text(text, Modifier.padding(horizontal=12.dp, vertical=9.dp), color=Gold, fontWeight=FontWeight.Bold, fontSize=12.sp) } }
@Composable private fun RowScope.ActionTile(icon: String, title: String, color: Color, onClick: () -> Unit) { Surface(color=color, shape=RoundedCornerShape(15.dp), modifier=Modifier.weight(1f).height(66.dp).clickable(onClick=onClick), border=androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha=.5f))) { Column(Modifier.fillMaxSize(), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) { Text(icon, fontSize=20.sp); Text(title, color=Color.White, fontWeight=FontWeight.Bold, fontSize=12.sp) } } }
@Composable private fun ColumnScope.SimplePage(title: String, subtitle: String, description: String) { Column(Modifier.fillMaxWidth().weight(1f).padding(top=30.dp), horizontalAlignment=Alignment.CenterHorizontally) { Text(title, color=Gold, fontSize=26.sp, fontWeight=FontWeight.Bold); Spacer(Modifier.height(20.dp)); Text(subtitle, color=Cream, fontSize=17.sp); Spacer(Modifier.height(16.dp)); Text(description, color=Cream.copy(alpha=.7f)) } }
