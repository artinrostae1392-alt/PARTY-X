package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val HomeBg = Color(0xFF090A0D)
private val HomePanel = Color(0xFF15171C)
private val HomePanel2 = Color(0xFF1D2027)
private val HomeLine = Color(0xFF30343D)
private val HomeWhite = Color(0xFFF7F7F5)
private val HomeMuted = Color(0xFFA6A9B0)
private val HomeGold = Color(0xFFFFC928)
private val HomeGoldDark = Color(0xFFB77D00)

@Composable
fun PartyXReferenceHome(username: String, profile: JSONObject?, onSelectGame: (String) -> Unit, onOpenPage: (String) -> Unit) {
    var category by remember { mutableStateOf("همه") }
    val categories = listOf("همه", "بردی", "کلمات", "گروهی", "کلاسیک")
    val allGames = listOf(
        Triple("اونو","🃏","۲ تا ۱۰ نفر"), Triple("منچ","🎲","۲ تا ۴ نفر"),
        Triple("مافیا","🕵️","۴ تا ۱۰ نفر"), Triple("دوز","⭕","۲ نفر"),
        Triple("دار کلمات","🔤","۲ تا ۸ نفر"), Triple("چهار در یک خط","🔴","۲ نفر"),
        Triple("اسم و فامیل","📝","۲ تا ۸ نفر"), Triple("نقاشی و حدس","🎨","۲ تا ۸ نفر")
    )
    val shown = when(category) {
        "کلمات" -> allGames.filter { it.first == "دار کلمات" || it.first == "اسم و فامیل" }
        "بردی" -> allGames.filter { it.first == "منچ" || it.first == "دوز" || it.first == "چهار در یک خط" }
        "گروهی" -> allGames.filter { it.first == "مافیا" || it.first == "نقاشی و حدس" || it.first == "اونو" }
        "کلاسیک" -> allGames.filter { it.first == "اونو" || it.first == "منچ" || it.first == "دوز" }
        else -> allGames
    }
    Column(
        Modifier.fillMaxSize()
            .background(HomeBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top=15.dp), verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PARTY X", color=HomeWhite, fontSize=23.sp, fontWeight=FontWeight.Black, letterSpacing=2.sp)
                Text("خوش اومدی، $username", color=HomeMuted, fontSize=12.sp, maxLines=1)
            }
            Surface(color=HomePanel2, shape=RoundedCornerShape(13.dp), border=BorderStroke(1.dp,HomeLine),
                modifier=Modifier.size(43.dp).clickable { onOpenPage("چت") }) {
                Box(contentAlignment=Alignment.Center) { Icon(Icons.Default.NotificationsNone,null,tint=HomeGold) }
            }
            Spacer(Modifier.width(8.dp))
            Surface(color=HomePanel2, shape=RoundedCornerShape(13.dp), border=BorderStroke(1.dp,HomeLine),
                modifier=Modifier.size(43.dp).clickable { onOpenPage("تنظیمات") }) {
                Box(contentAlignment=Alignment.Center) { Icon(Icons.Default.Settings,null,tint=HomeWhite) }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            HomeBalance("سکه", (profile?.optInt("coins") ?: 0).toString(), Icons.Default.MonetizationOn, Modifier.weight(1f))
            HomeBalance("جم", (profile?.optInt("gems") ?: 0).toString(), Icons.Default.Diamond, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            HomeMiniStat("جام‌ها",(profile?.optInt("trophies") ?: profile?.optInt("wins") ?: 0).toString(),Icons.Default.EmojiEvents,Modifier.weight(1f))
            HomeMiniStat("سطح",(profile?.optInt("level",1) ?: 1).toString(),Icons.Default.Bolt,Modifier.weight(1f))
            HomeMiniStat("بازی‌ها",(profile?.optInt("gamesPlayed") ?: 0).toString(),Icons.Default.SportsEsports,Modifier.weight(1f))
        }
        Surface(color=HomePanel, shape=RoundedCornerShape(22.dp), border=BorderStroke(1.dp,HomeGold.copy(alpha=.55f)),
            modifier=Modifier.fillMaxWidth()) {
            Row(Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF33270C),Color(0xFF1C1B18),HomePanel)))
                .padding(17.dp), verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("وقت رقابته!",color=HomeGold,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Text("دوستاتو به چالش بکش",color=HomeWhite,fontSize=19.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=5.dp))
                    Text("یک بازی انتخاب کن و وارد صف عمومی شو.",color=HomeMuted,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))
                    Surface(color=HomeGold,shape=RoundedCornerShape(10.dp),modifier=Modifier.padding(top=12.dp).clickable { onOpenPage("اتاق خصوصی") }) {
                        Text("ساخت اتاق خصوصی",color=Color(0xFF17130A),fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=12.dp,vertical=8.dp))
                    }
                }
                Box(Modifier.size(72.dp).clip(CircleShape).background(HomeGold.copy(alpha=.12f)).border(1.dp,HomeGold.copy(alpha=.35f),CircleShape),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents,null,tint=HomeGold,modifier=Modifier.size(39.dp))
                }
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌ها",color=HomeWhite,fontSize=19.sp,fontWeight=FontWeight.Black)
                Text("برای شروع، یکی را انتخاب کن",color=HomeMuted,fontSize=10.sp)
            }
            Text("۸ بازی",color=HomeGold,fontSize=11.sp,fontWeight=FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            categories.forEach { item ->
                val selected = category == item
                Surface(Modifier.weight(1f).clickable { category=item },
                    color=if(selected) HomeGold else HomePanel,
                    shape=RoundedCornerShape(10.dp),
                    border=BorderStroke(1.dp,if(selected) HomeGold else HomeLine)) {
                    Text(item,color=if(selected) Color(0xFF17130A) else HomeMuted,fontSize=9.sp,
                        fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,
                        modifier=Modifier.padding(vertical=10.dp,horizontal=2.dp),maxLines=1)
                }
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
            shown.chunked(2).forEach { rowGames ->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                    rowGames.forEach { game ->
                        val accent = if(game.first=="اونو") Color(0xFFFF7587) else if(game.first=="مافیا") Color(0xFFB39BFF) else HomeGold
                        Surface(Modifier.weight(1f).height(145.dp).clickable { onSelectGame(game.first) },
                            color=HomePanel,shape=RoundedCornerShape(17.dp),
                            border=BorderStroke(1.dp,HomeLine)) {
                            Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha=.13f)),contentAlignment=Alignment.Center) {
                                        Text(game.second,fontSize=25.sp)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.Circle,null,tint=Color(0xFF4BCB83),modifier=Modifier.size(7.dp))
                                }
                                Column {
                                    Text(game.first,color=HomeWhite,fontSize=13.sp,fontWeight=FontWeight.Bold)
                                    Text(game.third,color=HomeMuted,fontSize=9.sp,modifier=Modifier.padding(top=3.dp))
                                }
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(HomeGold.copy(alpha=.12f)).padding(horizontal=9.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically) {
                                    Text("ورود به صف",color=HomeGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowBack,null,tint=HomeGold,modifier=Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                    if(rowGames.size==1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            HomeShortcut("کلن‌ها",Icons.Default.Groups,Modifier.weight(1f)){onOpenPage("کلن")}
            HomeShortcut("فروشگاه",Icons.Default.Storefront,Modifier.weight(1f)){onOpenPage("فروشگاه")}
            HomeShortcut("راهنما",Icons.Default.MenuBook,Modifier.weight(1f)){onOpenPage("راهنمای بازی")}
        }
    }
}

@Composable
private fun HomeBalance(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier) {
    Surface(modifier,color=HomePanel,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,HomeLine)) {
        Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
            Icon(icon,null,tint=HomeGold,modifier=Modifier.size(23.dp))
            Column(Modifier.weight(1f).padding(start=9.dp)) {
                Text(value,color=HomeWhite,fontSize=15.sp,fontWeight=FontWeight.Black)
                Text(label,color=HomeMuted,fontSize=9.sp)
            }
            Icon(Icons.Default.AddCircleOutline,null,tint=HomeGold.copy(alpha=.75f),modifier=Modifier.size(16.dp))
        }
    }
}

@Composable
private fun HomeMiniStat(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier) {
    Surface(modifier,color=HomePanel2,shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,HomeLine)) {
        Column(Modifier.padding(vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Icon(icon,null,tint=HomeGold,modifier=Modifier.size(17.dp))
            Text(value,color=HomeWhite,fontSize=13.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=3.dp))
            Text(label,color=HomeMuted,fontSize=9.sp)
        }
    }
}

@Composable
private fun HomeShortcut(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.height(57.dp).clickable(onClick=onClick),color=HomePanel,shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,HomeLine)) {
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Icon(icon,null,tint=HomeGold,modifier=Modifier.size(19.dp))
            Text(label,color=HomeWhite,fontSize=9.sp,fontWeight=FontWeight.Medium,modifier=Modifier.padding(top=3.dp))
        }
    }
}
