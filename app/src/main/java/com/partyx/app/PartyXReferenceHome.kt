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
import androidx.compose.runtime.*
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

private val PxBg = Color(0xFF090711)
private val PxCard = Color(0xFF171426)
private val PxGold = Color(0xFFFFC83D)
private val PxText = Color(0xFFF8F5FF)
private val PxSub = Color(0xFFB3A9C7)
private data class LobbyGame(val title:String,val symbol:String,val tint:Color,val deep:Color,val subtitle:String,val players:String)

@Composable
fun PartyXReferenceHome(username:String, profile:JSONObject?, onSelectGame:(String)->Unit, onOpenPage:(String)->Unit, activeEndpoint:String = "") {
    val games = listOf(
        LobbyGame("دوز","✕  ◯",Color(0xFF35BFFF),Color(0xFF092C72),"سه در یک ردیف؛ با رقیب واقعی","۲ بازیکن"),
        LobbyGame("اسم و فامیل","ش",Color(0xFFFF4FE1),Color(0xFF591078),"حرف بزن، سریع جواب بده","۲ تا ۸ بازیکن"),
        LobbyGame("مافیا","♟",Color(0xFFFF5268),Color(0xFF651326),"نقش خودت را پیدا کن","۴ تا ۱۰ بازیکن"),
        LobbyGame("چهار در یک خط","●",Color(0xFF37BFFF),Color(0xFF073B86),"چهار مهره را ردیف کن","۲ بازیکن")
    )
    val more = listOf(
        LobbyGame("منچ","🎲",Color(0xFFFFC94A),Color(0xFF60400C),"شانس و تاکتیک","۲ تا ۴ بازیکن"),
        LobbyGame("اونو","UNO",Color(0xFFFF7777),Color(0xFF641B30),"کارت و رقابت","۲ تا ۱۰ بازیکن"),
        LobbyGame("دار کلمات","ABC",Color(0xFF75D4B2),Color(0xFF124C42),"کلمه را حدس بزن","۲ تا ۸ بازیکن"),
        LobbyGame("نقاشی و حدس","✎",Color(0xFFB49AFF),Color(0xFF3B286A),"بکش و حدس بزن","۲ تا ۸ بازیکن")
    )
    val coins=profile?.optInt("coins")?.toString() ?: "—"
    val gems=profile?.optInt("gems")?.toString() ?: "—"
    val level=(profile?.optInt("level",1)?:1).coerceAtLeast(1)
    val trophies=profile?.let { (if(it.has("trophies")) it.optInt("trophies") else it.optInt("wins")).toString() } ?: "—"

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF171027),PxBg,Color(0xFF080A12))))
        .verticalScroll(rememberScrollState()).padding(start=13.dp,end=13.dp,top=10.dp,bottom=15.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Surface(color=Color(0xD9161224),shape=RoundedCornerShape(22.dp),border=BorderStroke(1.dp,Color(0xFF6B4E9B).copy(alpha=.65f)),modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).shadow(8.dp,CircleShape).background(Brush.linearGradient(listOf(Color(0xFFFFE18A),PxGold,Color(0xFFB76BFF))),CircleShape).padding(3.dp).background(Color(0xFF211832),CircleShape),contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.Person,null,tint=PxText,modifier=Modifier.size(28.dp))
                    }
                    Column(Modifier.weight(1f).padding(start=9.dp)) {
                        Text(username.ifBlank{"بازیکن"},color=PxText,fontSize=15.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                        Text("Lv. " + level,color=PxGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                    HomeTopAction(Icons.Default.CardGiftcard,"هدیه"){onOpenPage("فروشگاه")}
                    HomeTopAction(Icons.Default.EmojiEvents,"رتبه‌بندی"){onOpenPage("رتبه‌بندی")}
                    HomeTopAction(Icons.Default.Settings,"تنظیمات"){onOpenPage("تنظیمات")}
                }
                Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    HomeCurrency(Icons.Default.MonetizationOn,coins,PxGold,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeCurrency(Icons.Default.Diamond,gems,Color(0xFFB98BFF),Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeCurrency(Icons.Default.EmojiEvents,trophies,Color(0xFFFF9E5E),Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
                }
            }
        }

        Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("♛",color=PxGold,fontSize=27.sp)
                Text("PARTY",color=PxText,fontSize=32.sp,fontWeight=FontWeight.Black,letterSpacing=(-1).sp)
                Text(" X",color=PxGold,fontSize=38.sp,fontWeight=FontWeight.Black)
            }
            Surface(color=Color(0xFF21172D),shape=RoundedCornerShape(30.dp),border=BorderStroke(1.dp,PxGold.copy(alpha=.55f))) {
                Text("★  بازی کن، خوش بگذرون!  ★",color=PxGold,fontSize=12.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.padding(horizontal=17.dp,vertical=6.dp))
            }
        }
        Row(verticalAlignment=Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌های ویژه",color=PxText,fontSize=18.sp,fontWeight=FontWeight.Black)
                Text("یکی رو انتخاب کن و وارد رقابت آنلاین شو",color=PxSub,fontSize=10.sp)
            }
            Text("۴ بازی",color=PxGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
        games.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                pair.forEach { game ->
                    Surface(Modifier.weight(1f).height(171.dp).shadow(8.dp,RoundedCornerShape(22.dp)).clickable{onSelectGame(game.title)},
                        color=Color.Transparent,shape=RoundedCornerShape(22.dp),border=BorderStroke(1.4.dp,game.tint.copy(alpha=.9f))) {
                        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(game.deep,Color(0xFF141329),Color(0xFF10131D))))) {
                            Box(Modifier.align(Alignment.TopEnd).offset(x=18.dp,y=(-22).dp).size(105.dp).clip(CircleShape).background(game.tint.copy(alpha=.16f)))
                            Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Surface(color=game.tint.copy(alpha=.17f),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,game.tint.copy(alpha=.45f))) {
                                        Box(Modifier.size(54.dp),contentAlignment=Alignment.Center) {
                                            Text(game.symbol,color=game.tint,fontSize=if(game.symbol.length>4)18.sp else 31.sp,fontWeight=FontWeight.Black)
                                        }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text("♛",color=PxGold,fontSize=19.sp)
                                }
                                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(game.title,color=PxText,fontSize=15.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(game.subtitle,color=Color(0xFFD4C9E6),fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Icon(Icons.Default.Groups,null,tint=game.tint,modifier=Modifier.size(12.dp))
                                        Text(" " + game.players,color=game.tint,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                    }
                                }
                                Surface(color=PxGold,shape=RoundedCornerShape(12.dp)) {
                                    Box(Modifier.fillMaxWidth().padding(vertical=8.dp),contentAlignment=Alignment.Center) {
                                        Text("شروع بازی  ▶",color=Color(0xFF211609),fontSize=11.sp,fontWeight=FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Surface(Modifier.weight(1f).clickable{onOpenPage("اتاق خصوصی")},color=Color(0xFF292039),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Color(0xFF8A65C5))) {
                Row(Modifier.padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                    Icon(Icons.Default.AddCircle,null,tint=Color(0xFFC6A5FF),modifier=Modifier.size(17.dp))
                    Text(" اتاق خصوصی",color=PxText,fontSize=10.sp,fontWeight=FontWeight.Bold)
                }
            }
            Surface(Modifier.weight(1f).clickable{onOpenPage("تنظیمات")},color=Color(0xFF172A2A),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Color(0xFF397E70))) {
                Row(Modifier.padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                    Icon(Icons.Default.Dns,null,tint=Color(0xFF71D9B6),modifier=Modifier.size(17.dp))
                    Text(" مدیریت سرور",color=PxText,fontSize=10.sp,fontWeight=FontWeight.Bold)
                }
            }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌های بیشتر",color=PxText,fontSize=16.sp,fontWeight=FontWeight.Black)
                Text("همهٔ سرگرمی‌ها در یک‌جا",color=PxSub,fontSize=9.sp)
            }
            Text("۴ بازی",color=PxSub,fontSize=9.sp)
        }
        more.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                pair.forEach { game ->
                    Surface(Modifier.weight(1f).height(91.dp).clickable{onSelectGame(game.title)},color=PxCard,shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,game.tint.copy(alpha=.35f))) {
                        Row(Modifier.fillMaxSize().padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                            Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(game.tint.copy(alpha=.15f)),contentAlignment=Alignment.Center) {
                                Text(game.symbol,color=game.tint,fontSize=if(game.symbol.length>3)13.sp else 21.sp,fontWeight=FontWeight.Black)
                            }
                            Column(Modifier.weight(1f).padding(start=8.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                Text(game.title,color=PxText,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                Text(game.players,color=game.tint,fontSize=9.sp)
                            }
                        }
                    }
                }
            }
        }
        if(activeEndpoint.isNotBlank()) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF48D69A)))
                Text(" سرور انتخاب‌شده: " + activeEndpoint,color=PxSub,fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
        Text("PARTY X  •  PLAY TOGETHER",color=Color(0xFF625878),fontSize=8.sp,letterSpacing=1.2.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
    }
}

@Composable
private fun HomeTopAction(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit) {
    Surface(Modifier.padding(start=4.dp).size(34.dp).clickable(onClick=onClick),color=Color(0xFF2A2139),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,Color(0xFF57436F))) {
        Box(contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,tint=PxText,modifier=Modifier.size(17.dp))}
    }
}

@Composable
private fun HomeCurrency(icon:androidx.compose.ui.graphics.vector.ImageVector,value:String,tint:Color,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=tint.copy(alpha=.11f),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,tint.copy(alpha=.35f))) {
        Row(Modifier.padding(horizontal=7.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
            Icon(icon,null,tint=tint,modifier=Modifier.size(15.dp))
            Text(" " + value,color=PxText,fontSize=11.sp,fontWeight=FontWeight.Black,maxLines=1)
        }
    }
}
