package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SessionGold = Color(0xFFFFC400)
private val SessionCream = Color(0xFFFFF3D8)
private val SessionMuted = Color(0xFFBDA987)

private data class GameGuide(val objective: String, val rules: List<String>, val controls: String)

private fun guideFor(game: String): GameGuide = when (game) {
    "مافیا" -> GameGuide("شهروندان باید مافیا را شناسایی کنند و مافیا باید بدون لو رفتن در بازی بماند.", listOf("در شب، نقش‌های دارای توانایی نوبت خود را انجام می‌دهند.", "در روز بازیکنان گفت‌وگو و سپس رأی‌گیری می‌کنند.", "با حذف همه اعضای گروه مقابل، تیم برنده می‌شود."), "برای رأی دادن، بازیکن موردنظر را انتخاب و رأی خود را ثبت کن.")
    "دوز" -> GameGuide("سه علامت خود را در یک ردیف، ستون یا قطر قرار بده.", listOf("بازیکنان به نوبت X و O می‌گذارند.", "خانهٔ پرشده قابل تغییر نیست.", "اگر صفحه پر شود و برنده‌ای نباشد، بازی مساوی است."), "روی یکی از ۹ خانه خالی بزن.")
    "منچ" -> GameGuide("مهره‌هایت را به خانهٔ پایانی برسان.", listOf("برای وارد کردن مهره به مسیر باید ۶ بیاوری.", "طبق عدد تاس حرکت کن.", "با رسیدن به خانهٔ مهرهٔ حریف، آن را به خانهٔ شروع برمی‌گردانی."), "تاس را بزن و مهرهٔ قابل حرکت را انتخاب کن.")
    "دار کلمات" -> GameGuide("کلمهٔ پنهان را پیش از تمام شدن فرصت حدس بزن.", listOf("هر بار یک حرف پیشنهاد بده.", "حرف درست در جای خودش نمایش داده می‌شود.", "با کامل شدن کلمه برنده می‌شوی."), "حرف‌ها را از صفحه‌کلید انتخاب کن.")
    "چهار در یک خط" -> GameGuide("چهار مهرهٔ هم‌رنگ را افقی، عمودی یا مورب کنار هم قرار بده.", listOf("بازیکنان به نوبت مهره می‌اندازند.", "مهره در پایین‌ترین خانهٔ خالی ستون می‌نشیند.", "اولین بازیکنی که چهار مهرهٔ پیوسته بسازد برنده است."), "ستون موردنظر را انتخاب کن.")
    "اونو" -> GameGuide("زودتر از بقیه کارت‌هایت را تمام کن.", listOf("کارت هم‌رنگ یا هم‌شماره با کارت وسط بازی کن.", "کارت‌های ویژه جهت یا نوبت بازی را تغییر می‌دهند.", "وقتی یک کارت داری باید اعلام اونو کنی."), "کارت قابل بازی را انتخاب کن؛ اگر کارت نداری کارت بکش.")
    "اسم و فامیل" -> GameGuide("برای حرف اعلام‌شده پاسخ‌های معتبر و متفاوت پیدا کن.", listOf("برای هر موضوع یک پاسخ بنویس.", "پاسخ تکراری امتیاز کمتری می‌گیرد.", "پس از پایان زمان، پاسخ‌ها بررسی و امتیازها جمع می‌شوند."), "خانه‌های موضوعات را پر کن و در پایان پاسخ‌ها را ثبت کن.")
    "نقاشی و حدس" -> GameGuide("با نقاشی سرنخ بده و کلمهٔ مخفی را حدس بزن.", listOf("نقاش نباید خود کلمه را بنویسد.", "بقیه بازیکنان حدس خود را ارسال می‌کنند.", "حدس درست امتیاز می‌گیرد و نوبت نقاش عوض می‌شود."), "برای نقاشی از ابزار قلم استفاده کن و حدس را در کادر پیام بنویس.")
    else -> GameGuide("هدف بازی را از راهنمای آن دنبال کن.", listOf("نوبت‌ها را رعایت کن.", "قوانین بازی را پیش از حرکت بخوان.", "برای پایان مسابقه شرط برد را کامل کن."), "طبق دستورهای روی صفحه عمل کن.")
}

@Composable
fun PartyXGameSessionPage(game: String, onBack: () -> Unit) {
    val guide = remember(game) { guideFor(game) }
    var showGuide by remember(game) { mutableStateOf(true) }
    var ticTurn by remember(game) { mutableStateOf("X") }
    val ticBoard = remember(game) { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var ticResult by remember(game) { mutableStateOf("") }
    val winningLines = remember { listOf(listOf(0,1,2), listOf(3,4,5), listOf(6,7,8), listOf(0,3,6), listOf(1,4,7), listOf(2,5,8), listOf(0,4,8), listOf(2,4,6)) }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF100904)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = SessionGold) }
            Text(game, color = SessionGold, fontSize = 22.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            IconButton(onClick = { showGuide = !showGuide }) { Icon(Icons.Default.MenuBook, null, tint = SessionGold) }
        }
        if (showGuide) {
            Card(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF24180E)),
                border = BorderStroke(1.dp, SessionGold.copy(alpha = .55f))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("راهنمای بازی", color = SessionGold, fontWeight = FontWeight.Black, fontSize = 17.sp)
                    Text(guide.objective, color = SessionCream, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
                    guide.rules.forEachIndexed { index, rule ->
                        Text("${index + 1}. $rule", color = SessionMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    }
                    Text("کنترل‌ها: ${guide.controls}", color = SessionCream, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                }
            }
        } else {
            TextButton(onClick = { showGuide = true }) { Text("نمایش راهنمای بازی", color = SessionGold) }
        }

        when (game) {
            "دوز" -> {
                Text(if (ticResult.isBlank()) "نوبت بازیکن $ticTurn" else ticResult, color = SessionCream, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    for (row in 0..2) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            for (col in 0..2) {
                                val index = row * 3 + col
                                Surface(
                                    Modifier.weight(1f).aspectRatio(1f).clickable(enabled = ticBoard[index].isEmpty() && ticResult.isBlank()) {
                                        ticBoard[index] = ticTurn
                                        when {
                                            winningLines.any { line -> line.all { ticBoard[it] == ticTurn } } -> ticResult = "بازیکن $ticTurn برنده شد!"
                                            ticBoard.none { it.isEmpty() } -> ticResult = "بازی مساوی شد."
                                            else -> ticTurn = if (ticTurn == "X") "O" else "X"
                                        }
                                    },
                                    color = Color(0xFF21140B), shape = RoundedCornerShape(15.dp),
                                    border = BorderStroke(1.dp, SessionGold.copy(alpha = .45f)), shadowElevation = 4.dp
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(ticBoard[index], color = if (ticBoard[index] == "X") SessionGold else Color(0xFF7AB8FF), fontSize = 42.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
                Button(onClick = { for (i in ticBoard.indices) ticBoard[i] = ""; ticTurn = "X"; ticResult = "" }, Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    Text("شروع دوباره")
                }
                Text("این نسخهٔ دوز روی همین گوشی اجرا می‌شود؛ همگام‌سازی حرکت با بازیکن دیگر هنوز پیاده‌سازی نشده است.", color = SessionMuted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
            }
            else -> {
                Card(
                    Modifier.fillMaxWidth().padding(top = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF24180E)),
                    border = BorderStroke(1.dp, SessionGold.copy(alpha = .35f))
                ) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("اتاق مسابقه باز شد", color = SessionGold, fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("بازی $game از صف خارج شد و صفحهٔ مخصوص آن باز شده است.", color = SessionCream, textAlign = TextAlign.Center, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        Text("توجه: منطق کامل نوبت‌ها و همگام‌سازی چندنفرهٔ این بازی هنوز تکمیل نشده؛ این صفحه فعلاً راهنما و ورودی اتاق را فراهم می‌کند.", color = SessionMuted, textAlign = TextAlign.Center, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
                        OutlinedButton(onClick = { showGuide = true }, Modifier.fillMaxWidth().padding(top = 12.dp)) { Text("مشاهدهٔ دوبارهٔ راهنما") }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onBack, Modifier.fillMaxWidth()) { Text("بازگشت به بازی‌ها") }
    }
}
