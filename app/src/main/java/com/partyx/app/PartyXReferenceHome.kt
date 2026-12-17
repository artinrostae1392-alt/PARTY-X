package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxBg = Color(0xFF17110B)
private val PxCard = Color(0xFF2A1D12)
private val PxGold = Color(0xFFFFC928)
private val PxGoldDeep = Color(0xFFB87516)
private val PxText = Color(0xFFFFF6E5)
private val PxSub = Color(0xFFC5B49B)
private val PxWood = Color(0xFF49351D)

private data class LobbyGame(val title:String,val symbol:String,val tint:Color,val deep:Color,val subtitle:String,val players:String)

@Composable
fun PartyXReferenceHome(username:String, profile:JSONObject?, onSelectGame:(String)->Unit, onOpenPage:(String)->Unit, activeEndpoint:String = "") {
    var introProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { introProgress = 0f; delay(35); introProgress = 1f }
    val games = listOf(
        LobbyGame("دوز","✕  ◯",Color(0xFFFFD45C),Color(0xFF543514),"رقابت سریع دونفره","۲ بازیکن"),
        LobbyGame("اسم و فامیل","ش",Color(0xFFFFC45B),Color(0xFF634018),"سرعت و خلاقیت","۲ تا ۸ بازیکن"),
        LobbyGame("مافیا","♟",Color(0xFFE7A34B),Color(0xFF51291D),"نقش خودت را پیدا کن","۴ تا ۱۰ بازیکن"),
        LobbyGame("چهار در یک خط","●",Color(0xFFFFD45C),Color(0xFF3E321B),"چهار مهره را ردیف کن","۲ بازیکن")
    )
    val more = listOf(
        LobbyGame("منچ","🎲",Color(0xFFFFC928),Color(0xFF614017),"شانس و تاکتیک","۲ تا ۴ بازیکن"),
        LobbyGame("اونو","UNO",Color(0xFFFFD45C),Color(0xFF6B351B),"کارت و رقابت","۲ تا ۱۰ بازیکن"),
        LobbyGame("دار کلمات","ABC",Color(0xFFE9C47C),Color(0xFF51402A),"کلمه را حدس بزن","۲ تا ۸ بازیکن"),
        LobbyGame("نقاشی و حدس","✎",Color(0xFFFFD98A),Color(0xFF584126),"بکش و حدس بزن","۲ تا ۸ بازیکن")
    )
    val coins=profile?.optInt("coins")?.toString() ?: "—"
    val gems=profile?.optInt("gems")?.toString() ?: "—"
    val level=(profile?.optInt("level",1)?:1).coerceAtLeast(1)
    val trophies=profile?.let { (if(it.has("trophies")) it.optInt("trophies") else it.optInt("wins")).toString() } ?: "—"

    Column(Modifier.fillMaxSize().graphicsLayer { alpha = introProgress; translationY = (1f - introProgress) * 22f }.background(Brush.verticalGradient(listOf(Color(0xFF493018),PxBg,Color(0xFF100B07))))
        .verticalScroll(rememberScrollState()).padding(start=14.dp,end=14.dp,top=12.dp,bottom=18.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Surface(color=Color(0xFF302115),shape=RoundedCornerShape(24.dp),
            border=BorderStroke(1.dp,Color(0xFF9B6A32).copy(alpha=.75f)),
            modifier=Modifier.fillMaxWidth(), shadowElevation=9.dp) {
            Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).shadow(7.dp,CircleShape).background(Brush.linearGradient(listOf(Color(0xFFFFE7A0),PxGold,PxGoldDeep)),CircleShape).padding(3.dp).background(Color(0xFF332316),CircleShape),contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.Person,null,tint=PxText,modifier=Modifier.size(28.dp))
                    }
                    Column(Modifier.weight(1f).padding(start=10.dp)) {
                        Text(username.ifBlank{"بازیکن"},color=PxText,fontSize=15.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                        Text("سطح $level  •  آمادهٔ رقابت؟",color=PxGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                    HomeTopAction(Icons.Default.CardGiftcard,"هدیه"){onOpenPage("فروشگاه")}
                    HomeTopAction(Icons.Default.EmojiEvents,"رتبه‌بندی"){onOpenPage("رتبه‌بندی")}
                    HomeTopAction(Icons.Default.Settings,"تنظیمات"){onOpenPage("تنظیمات")}
                }
                Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    HomeCurrency(Icons.Default.MonetizationOn,coins,PxGold,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeCurrency(Icons.Default.Diamond,gems,Color(0xFFFFD98A),Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeCurrency(Icons.Default.EmojiEvents,trophies,Color(0xFFE7A34B),Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
                }
            }
        }
        Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("♛",color=PxGold,fontSize=28.sp)
                Text("PARTY",color=PxText,fontSize=33.sp,fontWeight=FontWeight.Black,letterSpacing=(-1).sp)
                Text(" X",color=PxGold,fontSize=39.sp,fontWeight=FontWeight.Black)
            }
            Text("THE GOLDEN GAME LOUNGE",color=Color(0xFFD9B77D),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
            Surface(color=Color(0xFF3B2918),shape=RoundedCornerShape(30.dp),border=BorderStroke(1.dp,PxGold.copy(alpha=.55f))) {
                Text("★  دورهمی شروع می‌شه!  ★",color=PxGold,fontSize=12.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.padding(horizontal=17.dp,vertical=7.dp))
            }
        }
        Row(verticalAlignment=Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌های ویژه",color=PxText,fontSize=18.sp,fontWeight=FontWeight.Black)
                Text("یک بازی انتخاب کن و وارد رقابت آنلاین شو",color=PxSub,fontSize=10.sp)
            }
            Text("۴ بازی",color=PxGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
        games.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                pair.forEach { game ->
                    Surface(Modifier.weight(1f).height(174.dp).shadow(12.dp,RoundedCornerShape(22.dp)).clickable{onSelectGame(game.title)},
                        color=Color.Transparent,shape=RoundedCornerShape(22.dp),border=BorderStroke(1.3.dp,Color(0xFFFFC45B).copy(alpha=.72f))) {
                        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(game.deep,Color(0xFF342416),Color(0xFF21170F))))) {
                            Box(Modifier.align(Alignment.TopEnd).offset(x=18.dp,y=(-22).dp).size(105.dp).clip(CircleShape).background(game.tint.copy(alpha=.12f)))
                            Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Surface(color=game.tint.copy(alpha=.13f),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,game.tint.copy(alpha=.5f))) {
                                        Box(Modifier.size(53.dp),contentAlignment=Alignment.Center) {
                                            Text(game.symbol,color=game.tint,fontSize=if(game.symbol.length>4)18.sp else 30.sp,fontWeight=FontWeight.Black)
                                        }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text("✦",color=PxGold,fontSize=20.sp)
                                }
                                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(game.title,color=PxText,fontSize=15.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(game.subtitle,color=Color(0xFFE1CFB2),fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Icon(Icons.Default.Groups,null,tint=game.tint,modifier=Modifier.size(12.dp))
                                        Text(" " + game.players,color=game.tint,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                    }
                                }
                                Surface(color=PxGold,shape=RoundedCornerShape(12.dp)) {
                                    Box(Modifier.fillMaxWidth().padding(vertical=8.dp),contentAlignment=Alignment.Center) {
                                        Text("شروع بازی  ›",color=Color(0xFF2B1A08),fontSize=11.sp,fontWeight=FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            HomeQuickAction("اتاق خصوصی",Icons.Default.MeetingRoom,Modifier.weight(1f),Color(0xFF59401F)){onOpenPage("اتاق خصوصی")}
            HomeQuickAction("مدیریت سرور",Icons.Default.Dns,Modifier.weight(1f),Color(0xFF3E3020)){onOpenPage("تنظیمات")}
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌های بیشتر",color=PxText,fontSize=16.sp,fontWeight=FontWeight.Black)
                Text("برای هر سلیقه‌ای یک سرگرمی",color=PxSub,fontSize=9.sp)
            }
            Text("۴ بازی",color=PxSub,fontSize=9.sp)
        }
        more.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                pair.forEach { game ->
                    Surface(Modifier.weight(1f).height(83.dp).clickable{onSelectGame(game.title)},color=PxCard,shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,Color(0xFF8A6234).copy(alpha=.55f))) {
                        Row(Modifier.fillMaxSize().padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                            Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(game.tint.copy(alpha=.13f)),contentAlignment=Alignment.Center) {
                                Text(game.symbol,color=game.tint,fontSize=if(game.symbol.length>3)13.sp else 21.sp,fontWeight=FontWeight.Black)
                            }
                            Column(Modifier.weight(1f).padding(start=8.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                Text(game.title,color=PxText,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                Text(game.players,color=PxGold,fontSize=9.sp)
                            }
                        }
                    }
                }
            }
        }
        if(activeEndpoint.isNotBlank()) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF6FD49A)))
                Text(" سرور انتخاب‌شده: " + activeEndpoint,color=PxSub,fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
        Text("PARTY X  •  PLAY TOGETHER",color=Color(0xFF8E7558),fontSize=8.sp,letterSpacing=1.2.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
    }
}

@Composable
private fun HomeTopAction(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit) {
    Surface(Modifier.padding(start=4.dp).size(34.dp).clickable(onClick=onClick),color=Color(0xFF49331F),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,Color(0xFF8A6336))) {
        Box(contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,tint=PxText,modifier=Modifier.size(17.dp))}
    }
}

@Composable
private fun HomeCurrency(icon:androidx.compose.ui.graphics.vector.ImageVector,value:String,tint:Color,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=tint.copy(alpha=.10f),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,tint.copy(alpha=.35f))) {
        Row(Modifier.padding(horizontal=7.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
            Icon(icon,null,tint=tint,modifier=Modifier.size(15.dp))
            Text(" " + value,color=PxText,fontSize=11.sp,fontWeight=FontWeight.Black,maxLines=1)
        }
    }
}

@Composable
private fun HomeQuickAction(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,base:Color,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=base,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Color(0xFFB18445))) {
        Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
            Icon(icon,null,tint=PxGold,modifier=Modifier.size(17.dp))
            Text("  $label",color=PxText,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
    }
}
