package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val RefGold = Color(0xFFFFB91F)
private val RefBg = Color(0xFF08090C)
private val RefCard = Color(0xFF111318)
private val RefLine = Color(0xFF292B31)

@Composable
fun PartyXReferenceHome(username: String, profile: JSONObject?, onSelectGame: (String) -> Unit, onOpenPage: (String) -> Unit) {
    var category by remember { mutableStateOf("همه") }
    val categories = listOf("همه", "معمایی", "بردی", "کلمات", "کلاسیک")
    val allGames = listOf(
        Triple("اونو","🃏","۲ تا ۱۰ نفر"), Triple("منچ","🎲","۲ تا ۴ نفر"),
        Triple("مافیا","🕵️","۴ تا ۱۰ نفر"), Triple("دوز","⭕","۲ نفر"),
        Triple("دار کلمات","🔤","۲ تا ۸ نفر"), Triple("چهار در یک خط","🔴","۲ نفر"),
        Triple("اسم و فامیل","📝","۲ تا ۸ نفر"), Triple("نقاشی و حدس","🎨","۲ تا ۸ نفر")
    )
    val shown = when(category) {
        "کلمات" -> allGames.filter { it.first == "دار کلمات" || it.first == "اسم و فامیل" }
        "بردی" -> allGames.filter { it.first == "منچ" || it.first == "دوز" || it.first == "چهار در یک خط" }
        "معمایی" -> allGames.filter { it.first == "مافیا" || it.first == "دار کلمات" || it.first == "نقاشی و حدس" }
        "کلاسیک" -> allGames.filter { it.first == "اونو" || it.first == "منچ" || it.first == "دوز" }
        else -> allGames
    }
    Column(Modifier.fillMaxSize().background(RefBg).verticalScroll(rememberScrollState()).padding(horizontal=13.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top=3.dp), verticalAlignment=Alignment.CenterVertically) {
            Surface(shape=RoundedCornerShape(50.dp), color=Color(0xFF292016), border=BorderStroke(1.dp,RefGold.copy(alpha=.65f))) { Text("👑",Modifier.padding(9.dp),fontSize=18.sp) }
            Column(Modifier.weight(1f).padding(horizontal=9.dp)) {
                Text("سلام، " + username, color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
                Text("به PARTY X خوش اومدی",color=Color(0xFF92949B),fontSize=9.sp)
            }
            IconButton(onClick={onOpenPage("چت")}) { Icon(Icons.Default.NotificationsNone,null,tint=Color.White) }
            Surface(color=RefCard,shape=RoundedCornerShape(10.dp),border=BorderStroke(1.dp,RefLine)) {
                Text("🪙 " + (profile?.optInt("coins") ?: 0),color=RefGold,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(9.dp))
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            RefStat("💎", (profile?.optInt("gems") ?: 0).toString(),Modifier.weight(1f))
            RefStat("🏆", (profile?.optInt("trophies") ?: profile?.optInt("wins") ?: 0).toString(),Modifier.weight(1f))
            RefStat("⚡","لول " + (profile?.optInt("level",1) ?: 1),Modifier.weight(1f))
        }
        Surface(Modifier.fillMaxWidth().height(132.dp),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,RefGold.copy(alpha=.55f)),color=RefCard) {
            Box(Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF493012),Color(0xFF21180F),Color(0xFF15161A)))).padding(14.dp)) {
                Column(Modifier.align(Alignment.CenterStart)) {
                    Text("مأموریت‌های هفتگی",color=Color(0xFFFFD66B),fontSize=10.sp,fontWeight=FontWeight.Bold)
                    Text("هر روز بازی کن، جایزه بگیر!",color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=6.dp))
                    Text("ماموریت‌ها و پاداش‌های ویژه",color=Color(0xFFB7B0A3),fontSize=9.sp,modifier=Modifier.padding(top=3.dp))
                    Surface(color=RefGold,shape=RoundedCornerShape(7.dp),modifier=Modifier.padding(top=8.dp).clickable { onOpenPage("ماموریت‌ها") }) {
                        Text("مشاهده مأموریت‌ها",color=Color(0xFF17120A),fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=10.dp,vertical=6.dp))
                    }
                }
                Text("🏆",fontSize=52.sp,modifier=Modifier.align(Alignment.CenterEnd))
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("دسته‌بندی بازی‌ها",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text("همه ›",color=RefGold,fontSize=10.sp,modifier=Modifier.clickable { category="همه" })
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            categories.forEach { item ->
                val selected = category == item
                Surface(Modifier.weight(1f).clickable { category=item },color=if(selected) RefGold else RefCard,shape=RoundedCornerShape(9.dp),border=BorderStroke(1.dp,if(selected) RefGold else RefLine)) {
                    Text(item,color=if(selected) Color.Black else Color(0xFFB9BBC1),fontSize=8.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.padding(vertical=9.dp,horizontal=2.dp),maxLines=1)
                }
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("بازی‌های محبوب",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text("۸ بازی",color=Color(0xFF85878E),fontSize=9.sp)
        }
        LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.fillMaxWidth().height(if(shown.size<=4) 340.dp else 680.dp),userScrollEnabled=false,horizontalArrangement=Arrangement.spacedBy(9.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            items(shown) { game ->
                val accent=if(game.first=="اونو") Color(0xFFB94C49) else RefGold
                Surface(Modifier.fillMaxWidth().height(158.dp).clickable { onSelectGame(game.first) },color=RefCard,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,if(game.first=="اونو") accent.copy(alpha=.65f) else RefLine)) {
                    Column(Modifier.fillMaxSize().padding(10.dp),verticalArrangement=Arrangement.SpaceBetween) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text(game.second,fontSize=34.sp)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.MoreHoriz,null,tint=Color(0xFF777A82),modifier=Modifier.size(18.dp))
                        }
                        Column {
                            Text(game.first,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Black)
                            Text(game.third,color=Color(0xFF8F929A),fontSize=9.sp,modifier=Modifier.padding(top=2.dp))
                        }
                        Row(Modifier.fillMaxWidth().background(accent.copy(alpha=.13f),RoundedCornerShape(8.dp)).padding(horizontal=8.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("ورود به صف",color=Color(0xFFFFD66B),fontSize=9.sp,fontWeight=FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ChevronLeft,null,tint=RefGold,modifier=Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            RefQuick("👥","کلن‌ها",Modifier.weight(1f)) { onOpenPage("کلن") }
            RefQuick("🔐","اتاق خصوصی",Modifier.weight(1f)) { onOpenPage("اتاق خصوصی") }
            RefQuick("🎁","فروشگاه",Modifier.weight(1f)) { onOpenPage("فروشگاه") }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun RefStat(icon:String,value:String,modifier:Modifier) {
    Surface(modifier,color=RefCard,shape=RoundedCornerShape(10.dp),border=BorderStroke(1.dp,RefLine)) {
        Row(Modifier.padding(8.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
            Text(icon,fontSize=12.sp)
            Text(" "+value,color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
    }
}

@Composable
private fun RefQuick(icon:String,label:String,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.height(52.dp).clickable(onClick=onClick),color=RefCard,shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,RefLine)) {
        Row(horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
            Text(icon,fontSize=15.sp)
            Text(" "+label,color=Color.White,fontSize=9.sp,fontWeight=FontWeight.Bold)
        }
    }
}
