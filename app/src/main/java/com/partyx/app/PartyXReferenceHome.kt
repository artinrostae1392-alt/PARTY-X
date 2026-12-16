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

private val SpaceBg = Color(0xFF080B18)
private val SpaceCard = Color(0xFF11182B)
private val SpaceCard2 = Color(0xFF171D35)
private val SpaceLine = Color(0xFF283452)
private val SpaceText = Color(0xFFF3F5FF)
private val SpaceMuted = Color(0xFF929DBA)
private val SpaceCyan = Color(0xFF55DDF5)
private val SpaceViolet = Color(0xFF9B8CFF)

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
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF101A35), SpaceBg, Color(0xFF070914))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top=15.dp,bottom=2.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(SpaceCyan.copy(.25f),SpaceViolet.copy(.22f)))).border(1.dp,SpaceCyan.copy(.45f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) {
                Icon(Icons.Default.Casino,null,tint=SpaceCyan,modifier=Modifier.size(25.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal=11.dp)) {
                Text("PARTY X",color=SpaceText,fontSize=18.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
                Text("خوش اومدی، $username",color=SpaceMuted,fontSize=11.sp,maxLines=1)
            }
            IconButton(onClick={onOpenPage("چت")}) { Icon(Icons.Default.NotificationsNone,null,tint=SpaceMuted) }
            IconButton(onClick={onOpenPage("تنظیمات")}) { Icon(Icons.Default.Settings,null,tint=SpaceMuted) }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            SpaceWallet(Icons.Default.MonetizationOn,(profile?.optInt("coins") ?: 0).toString(),"سکه",SpaceCyan,Modifier.weight(1f))
            SpaceWallet(Icons.Default.Diamond,(profile?.optInt("gems") ?: 0).toString(),"جم",SpaceViolet,Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            SpaceStat("جام‌ها",(profile?.optInt("trophies") ?: profile?.optInt("wins") ?: 0).toString(),Icons.Default.EmojiEvents,Modifier.weight(1f))
            SpaceStat("سطح",(profile?.optInt("level",1) ?: 1).toString(),Icons.Default.Bolt,Modifier.weight(1f))
            SpaceStat("بازی‌ها",(profile?.optInt("gamesPlayed") ?: 0).toString(),Icons.Default.SportsEsports,Modifier.weight(1f))
        }
        Box(Modifier.fillMaxWidth().height(158.dp).clip(RoundedCornerShape(23.dp)).background(Brush.linearGradient(listOf(Color(0xFF283E72),Color(0xFF24204E),Color(0xFF171A36)))).border(1.dp,SpaceCyan.copy(.35f),RoundedCornerShape(23.dp))) {
            Box(Modifier.align(Alignment.TopEnd).offset(x=17.dp,y=(-25).dp).size(145.dp).clip(CircleShape).background(SpaceCyan.copy(.08f)))
            Box(Modifier.align(Alignment.BottomEnd).offset(x=(-48).dp,y=35.dp).size(100.dp).clip(CircleShape).background(SpaceViolet.copy(.13f)))
            Column(Modifier.align(Alignment.CenterStart).padding(horizontal=18.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome,null,tint=SpaceCyan,modifier=Modifier.size(16.dp))
                    Text("  مأموریت‌های هفتگی",color=SpaceCyan,fontSize=11.sp,fontWeight=FontWeight.Bold)
                }
                Text("کهکشان جوایز",color=SpaceText,fontSize=20.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=7.dp))
                Text("چالش‌های تازه را کامل کن و جایزه بگیر",color=Color(0xFFC1CBE5),fontSize=10.sp,modifier=Modifier.padding(top=3.dp))
                Surface(color=SpaceCyan,shape=RoundedCornerShape(10.dp),modifier=Modifier.padding(top=11.dp).clickable { onOpenPage("ماموریت‌ها") }) {
                    Row(Modifier.padding(horizontal=12.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text("مشاهده مأموریت‌ها",color=Color(0xFF07111D),fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Icon(Icons.Default.ChevronLeft,null,tint=Color(0xFF07111D),modifier=Modifier.size(15.dp))
                    }
                }
            }
            Icon(Icons.Default.Public,null,tint=SpaceCyan.copy(.45f),modifier=Modifier.align(Alignment.CenterEnd).padding(end=20.dp).size(76.dp))
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("بازی مورد علاقه‌ات رو انتخاب کن",color=SpaceText,fontSize=16.sp,fontWeight=FontWeight.Bold)
                Text("وارد صف عمومی شو و رقابت رو شروع کن",color=SpaceMuted,fontSize=10.sp)
            }
            Surface(color=SpaceCard2,shape=RoundedCornerShape(10.dp),border=BorderStroke(1.dp,SpaceLine)) {
                Text("۸ بازی",color=SpaceCyan,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=10.dp,vertical=7.dp))
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            categories.forEach { item ->
                val selected=category==item
                Surface(Modifier.weight(1f).clickable { category=item },color=if(selected) SpaceCyan else SpaceCard,shape=RoundedCornerShape(10.dp),border=BorderStroke(1.dp,if(selected) SpaceCyan else SpaceLine)) {
                    Text(item,color=if(selected) Color(0xFF06121B) else SpaceMuted,fontSize=8.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.padding(vertical=10.dp,horizontal=2.dp),maxLines=1)
                }
            }
        }
        LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.fillMaxWidth().height(if(shown.size<=4) 356.dp else 712.dp),userScrollEnabled=false,horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(shown) { game ->
                val accent=if(game.first=="اونو") Color(0xFFFF718D) else if(game.first=="مافیا") SpaceViolet else SpaceCyan
                Surface(Modifier.fillMaxWidth().height(173.dp).clickable { onSelectGame(game.first) },color=SpaceCard,shape=RoundedCornerShape(19.dp),border=BorderStroke(1.dp,accent.copy(.30f))) {
                    Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.SpaceBetween) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(.13f)).border(1.dp,accent.copy(.25f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) {
                                Text(game.second,fontSize=27.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            Surface(color=Color(0xFF183B3A),shape=RoundedCornerShape(8.dp)) {
                                Row(Modifier.padding(horizontal=7.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF5BE0A0)))
                                    Text("  آنلاین",color=Color(0xFF8DE7BE),fontSize=8.sp)
                                }
                            }
                        }
                        Column {
                            Text(game.first,color=SpaceText,fontSize=14.sp,fontWeight=FontWeight.Bold)
                            Text(game.third,color=SpaceMuted,fontSize=9.sp,modifier=Modifier.padding(top=3.dp))
                        }
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Brush.horizontalGradient(listOf(accent.copy(.24f),accent.copy(.09f)))).border(1.dp,accent.copy(.24f),RoundedCornerShape(10.dp)).padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("ورود به صف",color=accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ArrowBack,null,tint=accent,modifier=Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            SpaceQuick(Icons.Default.Groups,"کلن‌ها",Modifier.weight(1f)){onOpenPage("کلن")}
            SpaceQuick(Icons.Default.MeetingRoom,"اتاق خصوصی",Modifier.weight(1f)){onOpenPage("اتاق خصوصی")}
            SpaceQuick(Icons.Default.Storefront,"فروشگاه",Modifier.weight(1f)){onOpenPage("فروشگاه")}
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SpaceWallet(icon: androidx.compose.ui.graphics.vector.ImageVector,value:String,label:String,accent:Color,modifier:Modifier) {
    Surface(modifier,color=SpaceCard,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,accent.copy(.28f))) {
        Row(Modifier.padding(horizontal=12.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
            Icon(icon,null,tint=accent,modifier=Modifier.size(21.dp))
            Column(Modifier.weight(1f).padding(start=9.dp)) {
                Text(value,color=SpaceText,fontSize=14.sp,fontWeight=FontWeight.Bold)
                Text(label,color=SpaceMuted,fontSize=9.sp)
            }
            Icon(Icons.Default.AddCircleOutline,null,tint=accent.copy(.75f),modifier=Modifier.size(17.dp))
        }
    }
}

@Composable
private fun SpaceStat(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier) {
    Surface(modifier,color=SpaceCard2,shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,SpaceLine)) {
        Column(Modifier.padding(vertical=10.dp,horizontal=8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Icon(icon,null,tint=SpaceCyan,modifier=Modifier.size(17.dp))
            Text(value,color=SpaceText,fontSize=13.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=4.dp))
            Text(label,color=SpaceMuted,fontSize=9.sp)
        }
    }
}

@Composable
private fun SpaceQuick(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.height(55.dp).clickable(onClick=onClick),color=SpaceCard,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,SpaceLine)) {
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Icon(icon,null,tint=SpaceCyan,modifier=Modifier.size(19.dp))
            Text(label,color=SpaceText,fontSize=9.sp,fontWeight=FontWeight.Medium,modifier=Modifier.padding(top=3.dp))
        }
    }
}
