package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxBg = Color(0xFF090B10)
private val PxCard = Color(0xFF131720)
private val PxLine = Color(0xFF252D3A)
private val PxGold = Color(0xFFFFC94A)
private val PxText = Color(0xFFF5F6FA)
private val PxSub = Color(0xFF929BAA)
private data class LobbyGame(val title:String,val players:String,val symbol:String,val group:String,val tint:Color,val subtitle:String)

@Composable
fun PartyXReferenceHome(username:String, profile:JSONObject?, onSelectGame:(String)->Unit, onOpenPage:(String)->Unit, activeEndpoint:String = "") {
    var filter by remember { mutableStateOf("همه") }
    val games = listOf(
        LobbyGame("اونو","۲ تا ۱۰ نفر","UNO","سریع",Color(0xFFFF7777),"کارت و رقابت"),
        LobbyGame("منچ","۲ تا ۴ نفر","LUDO","استراتژی",PxGold,"شانس و تاکتیک"),
        LobbyGame("مافیا","۴ تا ۱۰ نفر","M","گروهی",Color(0xFFB49AFF),"نقش‌ها را پیدا کن"),
        LobbyGame("دوز","۲ نفر","X O","سریع",Color(0xFF79B9FF),"یک رقابت کوتاه"),
        LobbyGame("دار کلمات","۲ تا ۸ نفر","ABC","کلمات",Color(0xFF75D4B2),"ذهن و سرعت"),
        LobbyGame("چهار در یک خط","۲ نفر","4","استراتژی",Color(0xFFFFA86B),"چهار مهره پشت‌سرهم"),
        LobbyGame("اسم و فامیل","۲ تا ۸ نفر","A–Z","کلمات",Color(0xFFE6C46D),"سرعت عمل"),
        LobbyGame("نقاشی و حدس","۲ تا ۸ نفر","ART","گروهی",Color(0xFF8FC5D8),"بکش و حدس بزن")
    )
    val filters=listOf("همه","سریع","استراتژی","کلمات","گروهی")
    val shown=if(filter=="همه") games else games.filter{it.group==filter}
    // Do not display a fake zero while the account profile is still loading.
    val coins=profile?.optInt("coins")?.toString() ?: "—"
    val gems=profile?.optInt("gems")?.toString() ?: "—"
    val level=(profile?.optInt("level",1)?:1).coerceAtLeast(1)
    val trophies=profile?.let { (if (it.has("trophies")) it.optInt("trophies") else it.optInt("wins")).toString() } ?: "—"

    Column(Modifier.fillMaxSize().background(PxBg).verticalScroll(rememberScrollState()).padding(start=18.dp,end=18.dp,top=14.dp,bottom=22.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(0xFFFFE08A),PxGold,Color(0xFFCE8B22)))),contentAlignment=Alignment.Center) {
                Text("PX",color=Color(0xFF17130A),fontSize=17.sp,fontWeight=FontWeight.Black,letterSpacing=(-1).sp)
            }
            Column(Modifier.weight(1f).padding(start=10.dp)) {
                Text("PARTY X",color=PxText,fontSize=20.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
                Text("PLAY TOGETHER  •  PARTY ONLINE",color=PxSub,fontSize=9.sp)
            }
            HomeIconButton(Icons.Default.ChatBubbleOutline,"پیام‌ها"){onOpenPage("چت")}
            Spacer(Modifier.width(7.dp))
            HomeIconButton(Icons.Default.PersonOutline,"حساب کاربری"){onOpenPage("پروفایل")}
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("سلام، " + username.ifBlank{"بازیکن"},color=PxText,fontSize=23.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text("امروز قراره چی بازی کنیم؟",color=PxSub,fontSize=11.sp,modifier=Modifier.padding(top=3.dp))
            }
            Surface(color=Color(0xFF292316),shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,Color(0xFF65502A)),modifier=Modifier.clickable{onOpenPage("پروفایل")}) {
                Row(Modifier.padding(horizontal=11.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents,null,tint=PxGold,modifier=Modifier.size(16.dp))
                    Text(" سطح " + level,color=PxGold,fontSize=11.sp,fontWeight=FontWeight.Bold)
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            HomeStat("سکه",coins.toString(),Icons.Default.MonetizationOn,PxGold,Modifier.weight(1f)){onOpenPage("فروشگاه")}
            HomeStat("جم",gems.toString(),Icons.Default.Diamond,Color(0xFF83C8FF),Modifier.weight(1f)){onOpenPage("فروشگاه")}
            HomeStat("جام",trophies.toString(),Icons.Default.EmojiEvents,Color(0xFFFFA66E),Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
        }
        Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(28.dp),color=Color(0xFF171D28),border=BorderStroke(1.dp,Color(0xFF394253))) {
            Box {
                Box(Modifier.align(Alignment.CenterEnd).offset(x=30.dp,y=(-15).dp).size(160.dp).clip(CircleShape).background(PxGold.copy(alpha=.07f)))
                Box(Modifier.align(Alignment.CenterEnd).offset(x=(-12).dp,y=35.dp).size(94.dp).clip(CircleShape).background(Color(0xFF8D79FF).copy(alpha=.08f)))
                Column(Modifier.fillMaxWidth().padding(21.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Surface(color=Color(0xFF302A1E),shape=RoundedCornerShape(30.dp)) {
                            Row(Modifier.padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(PxGold))
                                Text("  اتاق رقابت",color=PxGold,fontSize=9.sp,fontWeight=FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text("PLAY • CONNECT • WIN",color=Color(0xFFB7A16D),fontSize=8.sp,letterSpacing=.6.sp)
                    }
                    Text("رقابت از همین‌جا\nشروع می‌شه.",color=PxText,fontSize=27.sp,lineHeight=35.sp,fontWeight=FontWeight.ExtraBold)
                    Text("بازی موردعلاقه‌ات رو انتخاب کن و با بقیه رقابت کن.",color=PxSub,fontSize=10.sp)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        Surface(color=PxGold,shape=RoundedCornerShape(12.dp),modifier=Modifier.clickable{onOpenPage("اتاق خصوصی")}) {
                            Row(Modifier.padding(horizontal=13.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Default.Add,null,tint=Color(0xFF17130A),modifier=Modifier.size(16.dp))
                                Text(" اتاق خصوصی",color=Color(0xFF17130A),fontSize=10.sp,fontWeight=FontWeight.Bold)
                            }
                        }
                        Surface(color=Color(0xFF252D3B),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Color(0xFF3B4658)),modifier=Modifier.clickable{onOpenPage("راهنمای بازی")}) {
                            Row(Modifier.padding(horizontal=13.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Default.MenuBook,null,tint=PxText,modifier=Modifier.size(15.dp))
                                Text(" راهنما",color=PxText,fontSize=10.sp,fontWeight=FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        Surface(color=PxCard,shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,PxLine),modifier=Modifier.fillMaxWidth().clickable{onOpenPage("تنظیمات")}) {
            Row(Modifier.padding(horizontal=12.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(31.dp).clip(CircleShape).background(Color(0xFF20352F)),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.Dns,null,tint=Color(0xFF75D4B2),modifier=Modifier.size(17.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal=9.dp)) {
                    Text("سرور فعال",color=PxText,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    Text(activeEndpoint.ifBlank{"برای مدیریت و تغییر IP لمس کن"},color=PxSub,fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                Text("مدیریت IP",color=PxGold,fontSize=9.sp,fontWeight=FontWeight.Bold)
                Icon(Icons.Default.ChevronLeft,null,tint=PxGold,modifier=Modifier.size(16.dp))
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment=Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("انتخاب بازی",color=PxText,fontSize=20.sp,fontWeight=FontWeight.ExtraBold)
                    Text("برای شروع، یکی از بازی‌ها رو انتخاب کن",color=PxSub,fontSize=9.sp,modifier=Modifier.padding(top=3.dp))
                }
                Text(shown.size.toString() + " بازی",color=PxGold,fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                filters.forEach { item ->
                    val active=filter==item
                    Surface(Modifier.clickable{filter=item},color=if(active)PxGold else PxCard,shape=RoundedCornerShape(30.dp),border=BorderStroke(1.dp,if(active)PxGold else PxLine)) {
                        Text(item,color=if(active)Color(0xFF17130A)else PxSub,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=14.dp,vertical=8.dp))
                    }
                }
            }
            shown.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                    pair.forEach { game ->
                        Surface(Modifier.weight(1f).height(151.dp).clickable{onSelectGame(game.title)},color=PxCard,shape=RoundedCornerShape(22.dp),border=BorderStroke(1.dp,PxLine)) {
                            Box(Modifier.fillMaxSize()) {
                                Box(Modifier.align(Alignment.TopEnd).offset(x=20.dp,y=(-22).dp).size(92.dp).clip(CircleShape).background(game.tint.copy(alpha=.055f)))
                                Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(game.tint.copy(alpha=.14f)),contentAlignment=Alignment.Center) {
                                        Text(game.symbol,color=game.tint,fontSize=if(game.symbol.length>3)9.sp else 15.sp,fontWeight=FontWeight.Black)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowOutward,null,tint=PxSub,modifier=Modifier.size(15.dp))
                                }
                                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(game.title,color=PxText,fontSize=14.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(game.subtitle,color=PxSub,fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(game.players,color=game.tint,fontSize=9.sp,fontWeight=FontWeight.SemiBold)
                                }
                                }
                            }
                        }
                    }
                    if(pair.size==1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("بخش‌های بازی",color=PxText,fontSize=15.sp,fontWeight=FontWeight.Bold)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                HomeShortcut("فروشگاه",Icons.Default.Storefront,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                HomeShortcut("کلن‌ها",Icons.Default.Groups,Modifier.weight(1f)){onOpenPage("کلن")}
                HomeShortcut("رتبه‌بندی",Icons.Default.Leaderboard,Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
                HomeShortcut("پروفایل",Icons.Default.Person,Modifier.weight(1f)){onOpenPage("پروفایل")}
            }
        }
        Text("PARTY X  •  PLAY TOGETHER",color=Color(0xFF515A68),fontSize=8.sp,letterSpacing=1.3.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
    }
}

@Composable
private fun HomeIconButton(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit) {
    Surface(Modifier.size(40.dp).clickable(onClick=onClick),color=PxCard,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,PxLine)) {
        Box(contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,tint=PxText,modifier=Modifier.size(18.dp))}
    }
}

@Composable
private fun HomeStat(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,tint:Color,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=PxCard,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,PxLine)) {
        Column(Modifier.padding(vertical=10.dp,horizontal=7.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Icon(icon,null,tint=tint,modifier=Modifier.size(14.dp))
                Text(" " + value,color=PxText,fontSize=12.sp,fontWeight=FontWeight.Black,maxLines=1)
            }
            Text(label,color=PxSub,fontSize=9.sp)
        }
    }
}

@Composable
private fun HomeShortcut(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.height(66.dp).clickable(onClick=onClick),color=PxCard,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,PxLine)) {
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Icon(icon,null,tint=PxGold,modifier=Modifier.size(20.dp))
            Text(label,color=PxText,fontSize=8.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=5.dp))
        }
    }
}
