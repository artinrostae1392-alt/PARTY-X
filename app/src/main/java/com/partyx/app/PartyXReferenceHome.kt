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
        Row(Modifier.fillMaxWidth().padding(top=8.dp,bottom=3.dp), verticalAlignment=Alignment.CenterVertically) {
            Surface(shape=RoundedCornerShape(14.dp), color=Color(0xFF2B2112), border=BorderStroke(1.dp,RefGold.copy(alpha=.7f))) {
                Icon(Icons.Default.EmojiEvents,null,tint=RefGold,modifier=Modifier.padding(10.dp).size(23.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                Text("PARTY X", color=RefGold,fontSize=16.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                Text("سلام، " + username,color=Color(0xFFB7B8BE),fontSize=10.sp,maxLines=1)
            }
            IconButton(onClick={onOpenPage("چت")}) { Icon(Icons.Default.NotificationsNone,null,tint=Color.White) }
            IconButton(onClick={onOpenPage("تنظیمات")}) { Icon(Icons.Default.Settings,null,tint=Color(0xFFB7B8BE)) }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            Surface(Modifier.weight(1f),color=Color(0xFF17191E),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,RefGold.copy(alpha=.45f))) {
                Row(Modifier.padding(horizontal=10.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.MonetizationOn,null,tint=RefGold,modifier=Modifier.size(18.dp))
                    Text("  " + (profile?.optInt("coins") ?: 0),color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("سکه",color=Color(0xFF9A9CA3),fontSize=9.sp)
                }
            }
            Surface(Modifier.weight(1f),color=Color(0xFF17191E),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,RefLine)) {
                Row(Modifier.padding(horizontal=10.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Diamond,null,tint=Color(0xFF55C8E8),modifier=Modifier.size(18.dp))
                    Text("  " + (profile?.optInt("gems") ?: 0),color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("جم",color=Color(0xFF9A9CA3),fontSize=9.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            RefStat("🏆", (profile?.optInt("trophies") ?: profile?.optInt("wins") ?: 0).toString(),Modifier.weight(1f))
            RefStat("⚡","لول " + (profile?.optInt("level",1) ?: 1),Modifier.weight(1f))
            RefStat("🎮",(profile?.optInt("gamesPlayed") ?: 0).toString() + " بازی",Modifier.weight(1f))
        }
        Surface(Modifier.fillMaxWidth().height(142.dp),shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,RefGold.copy(alpha=.7f)),color=RefCard) {
            Box(Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF523711),Color(0xFF2A2115),Color(0xFF15171C)))).padding(15.dp)) {
                Column(Modifier.align(Alignment.CenterStart)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Icon(Icons.Default.Star,null,tint=RefGold,modifier=Modifier.size(14.dp))
                        Text("  مأموریت‌های هفتگی",color=Color(0xFFFFD66B),fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                    Text("بازی کن؛ جایزه بگیر!",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=7.dp))
                    Text("چالش‌های تازه و پاداش‌های ویژه منتظر تو هستند",color=Color(0xFFC6BBA8),fontSize=9.sp,modifier=Modifier.padding(top=4.dp))
                    Surface(color=RefGold,shape=RoundedCornerShape(8.dp),modifier=Modifier.padding(top=9.dp).clickable { onOpenPage("ماموریت‌ها") }) {
                        Row(Modifier.padding(horizontal=11.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("مشاهده مأموریت‌ها",color=Color(0xFF17120A),fontSize=9.sp,fontWeight=FontWeight.Bold)
                            Icon(Icons.Default.ChevronLeft,null,tint=Color(0xFF17120A),modifier=Modifier.size(14.dp))
                        }
                    }
                }
                Icon(Icons.Default.EmojiEvents,null,tint=RefGold.copy(alpha=.88f),modifier=Modifier.align(Alignment.CenterEnd).size(58.dp))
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
                Surface(Modifier.fillMaxWidth().height(164.dp).clickable { onSelectGame(game.first) },color=RefCard,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,if(game.first=="اونو") accent.copy(alpha=.75f) else RefLine)) {
                    Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Surface(color=accent.copy(alpha=.16f),shape=RoundedCornerShape(12.dp)) {
                                Text(game.second,fontSize=29.sp,modifier=Modifier.padding(7.dp))
                            }
                            Spacer(Modifier.weight(1f))
                            Surface(color=Color(0xFF20232A),shape=RoundedCornerShape(7.dp)) {
                                Text("آنلاین",color=Color(0xFF9DA2AA),fontSize=8.sp,modifier=Modifier.padding(horizontal=7.dp,vertical=4.dp))
                            }
                        }
                        Column {
                            Text(game.first,color=Color.White,fontSize=14.sp,fontWeight=FontWeight.Black)
                            Text(game.third,color=Color(0xFF8F929A),fontSize=9.sp,modifier=Modifier.padding(top=3.dp))
                        }
                        Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF614512),Color(0xFF332714))),RoundedCornerShape(9.dp)).border(1.dp,RefGold.copy(alpha=.32f),RoundedCornerShape(9.dp)).padding(horizontal=9.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("ورود به بازی",color=Color(0xFFFFD66B),fontSize=9.sp,fontWeight=FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ArrowBack,null,tint=RefGold,modifier=Modifier.size(13.dp))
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
