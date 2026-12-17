package com.partyx.app

import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxNight = Color(0xFF090F1E)
private val PxSurface = Color(0xFF151F35)
private val PxBlue = Color(0xFF4DE1E8)
private val PxViolet = Color(0xFF9B83FF)
private val PxWhite = Color(0xFFF3F6FF)
private val PxMuted = Color(0xFF9AAAC5)
private data class LobbyGame2(val title:String,val symbol:String,val subtitle:String,val players:String,val tint:Color)

@Composable
fun PartyXReferenceHome(username:String,profile:JSONObject?,onSelectGame:(String)->Unit,onOpenPage:(String)->Unit,activeEndpoint:String="") {
    val games=listOf(
        LobbyGame2("دوز","✕ ◯","نبرد دونفره","۲ نفر",Color(0xFF45D9E5)),
        LobbyGame2("مافیا","♟","راز نقش‌ها","۴ تا ۱۰",Color(0xFFFF647C)),
        LobbyGame2("منچ","🎲","شانس و تاکتیک","۲ تا ۴",Color(0xFF70E0A1)),
        LobbyGame2("اونو","UNO","کارت آخر","۲ تا ۱۰",Color(0xFF4DE1E8)),
        LobbyGame2("اسم و فامیل","ش","سرعت و خلاقیت","۲ تا ۸",Color(0xFFB69AFF)),
        LobbyGame2("چهار در یک خط","●","چهار مهره ردیف کن","۲ نفر",Color(0xFF6AB7FF)),
        LobbyGame2("دار کلمات","ABC","کلمه را پیدا کن","۲ تا ۸",Color(0xFF9B83FF)),
        LobbyGame2("نقاشی و حدس","✎","بکش و حدس بزن","۲ تا ۸",Color(0xFFFB86D1))
    )
    val coins=profile?.optInt("coins")?.toString()?:"—"
    val gems=profile?.optInt("gems")?.toString()?:"—"
    val level=(profile?.optInt("level",1)?:1).coerceAtLeast(1)
    val trophies=profile?.let{(if(it.has("trophies"))it.optInt("trophies") else it.optInt("wins")).toString()}?:"—"
    var visible by remember{mutableStateOf(false)}
    LaunchedEffect(Unit){visible=true}
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF182A49),PxNight,Color(0xFF080C17)))).verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Column(Modifier.weight(1f)){Text("سلام، "+username.ifBlank{"بازیکن"},color=PxWhite,fontSize=20.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis);Text("آماده‌ای وارد رقابت بشی؟",color=PxMuted,fontSize=11.sp)}
            HomeRoundButton(Icons.Default.Notifications,"اعلان‌ها"){onOpenPage("اعلان‌ها")}
            Spacer(Modifier.width(8.dp))
            HomeRoundButton(Icons.Default.Forum,"پیام‌ها"){onOpenPage("چت")}
            Spacer(Modifier.width(8.dp))
            Surface(Modifier.size(43.dp).clickable{onOpenPage("پروفایل")},color=Color.Transparent,shape=CircleShape,border=BorderStroke(2.dp,PxBlue)){Box(Modifier.background(Brush.linearGradient(listOf(PxViolet,PxBlue))),contentAlignment=Alignment.Center){Text(username.take(1).uppercase().ifBlank{"P"},color=PxNight,fontSize=18.sp,fontWeight=FontWeight.Black)}}
        }
        Surface(color=Color.Transparent,shape=RoundedCornerShape(25.dp),border=BorderStroke(1.dp,Color(0xFF5C9BCA).copy(alpha=.55f)),shadowElevation=15.dp,modifier=Modifier.fillMaxWidth()){
            Column(Modifier.background(Brush.linearGradient(listOf(Color(0xFF1D5472),Color(0xFF293C75),Color(0xFF34265F)))).padding(15.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){Text("PLAYER PROFILE",color=PxBlue,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp);Text("سطح "+level,color=PxWhite,fontSize=23.sp,fontWeight=FontWeight.Black);Text("در مسیر قهرمانی",color=Color(0xFFC6D9F2),fontSize=10.sp)}
                    Box(Modifier.size(70.dp).shadow(12.dp,CircleShape).background(Brush.linearGradient(listOf(PxBlue,PxViolet)),CircleShape).padding(3.dp).background(Color(0xFF18243E),CircleShape),contentAlignment=Alignment.Center){Text(username.take(1).uppercase().ifBlank{"P"},color=PxWhite,fontSize=30.sp,fontWeight=FontWeight.Black)}
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    HomeStat(Icons.Default.MonetizationOn,"سکه",coins,Color(0xFF9B83FF),Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeStat(Icons.Default.Diamond,"جم",gems,PxBlue,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeStat(Icons.Default.EmojiEvents,"جام",trophies,Color(0xFFFF8A9B),Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
                }
                Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Color.White.copy(alpha=.12f))){Box(Modifier.fillMaxWidth(.42f).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(PxBlue,PxViolet))))}
                Text("پیشرفت تا سطح بعدی",color=Color(0xFFC6D9F2),fontSize=9.sp)
            }
        }
        Surface(color=Color.Transparent,shape=RoundedCornerShape(26.dp),border=BorderStroke(1.dp,PxViolet.copy(alpha=.5f),),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.background(Brush.linearGradient(listOf(Color(0xFF3A3B86),Color(0xFF1C4770),Color(0xFF102B46)))).padding(17.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text("PARTY X  /  ONLINE ARENA",color=PxBlue,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.5.sp)
                Text("میدان رقابت آماده‌ست!",color=PxWhite,fontSize=21.sp,fontWeight=FontWeight.Black)
                Text("یک بازی انتخاب کن، وارد صف شو و با بازیکن‌های واقعی رقابت کن.",color=Color(0xFFD1DCF1),fontSize=10.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){
                    Button(onClick={onSelectGame("دوز")},shape=RoundedCornerShape(13.dp),colors=ButtonDefaults.buttonColors(containerColor=PxBlue,contentColor=Color(0xFF071525))){Icon(Icons.Default.Bolt,null);Text("شروع سریع",fontWeight=FontWeight.Black)}
                    OutlinedButton(onClick={onOpenPage("اتاق خصوصی")},shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,Color.White.copy(alpha=.45f))){Icon(Icons.Default.Lock,null,tint=PxWhite);Text("اتاق خصوصی",color=PxWhite)}
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            HomeQuick(Icons.Default.Storefront,"فروشگاه",Modifier.weight(1f)){onOpenPage("فروشگاه")}
            HomeQuick(Icons.Default.Groups,"کلن‌ها",Modifier.weight(1f)){onOpenPage("کلن")}
            HomeQuick(Icons.Default.Leaderboard,"رتبه‌ها",Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
            HomeQuick(Icons.Default.Settings,"تنظیمات",Modifier.weight(1f)){onOpenPage("تنظیمات")}
        }
        Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("میدان بازی",color=PxWhite,fontSize=20.sp,fontWeight=FontWeight.Black);Text("بازی دلخواهت را انتخاب کن و وارد رقابت شو",color=PxMuted,fontSize=10.sp)};Text("۸ بازی",color=PxBlue,fontSize=10.sp,fontWeight=FontWeight.Bold)}
        games.chunked(2).forEachIndexed{ri,pair->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){pair.forEachIndexed{ci,g->
            val scale by animateFloatAsState(if(visible)1f else .88f,spring(dampingRatio=.66f,stiffness=260f),label="arena"+ri+ci)
            Surface(Modifier.weight(1f).height(166.dp).graphicsLayer{scaleX=scale;scaleY=scale;alpha=if(visible)1f else .25f}.clickable{onSelectGame(g.title)},color=Color.Transparent,shape=RoundedCornerShape(23.dp),border=BorderStroke(1.dp,g.tint.copy(alpha=.55f)),shadowElevation=12.dp){
                Box(Modifier.background(Brush.linearGradient(listOf(g.tint.copy(alpha=.30f),Color(0xFF18243B),Color(0xFF10182B))))){
                    Box(Modifier.align(Alignment.TopEnd).offset(x=18.dp,y=(-22).dp).size(88.dp).clip(CircleShape).background(g.tint.copy(alpha=.09f)))
                    Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.SpaceBetween){
                        Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(45.dp).clip(RoundedCornerShape(14.dp)).background(g.tint.copy(alpha=.16f)),contentAlignment=Alignment.Center){Text(g.symbol,color=g.tint,fontSize=if(g.symbol.length>3)13.sp else 25.sp,fontWeight=FontWeight.Black)};Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowOutward,null,tint=g.tint,modifier=Modifier.size(17.dp))}
                        Column(verticalArrangement=Arrangement.spacedBy(4.dp)){Text(g.title,color=PxWhite,fontSize=14.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis);Text(g.subtitle,color=PxMuted,fontSize=9.sp);Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Groups,null,tint=g.tint,modifier=Modifier.size(12.dp));Text("  "+g.players+" نفر",color=g.tint,fontSize=9.sp,fontWeight=FontWeight.Bold)}}
                    }
                }
            }
        }}}
        Surface(Modifier.fillMaxWidth().clickable{onOpenPage("تنظیمات")},color=PxSurface,shape=RoundedCornerShape(19.dp),border=BorderStroke(1.dp,PxBlue.copy(alpha=.22f)),shadowElevation=7.dp){
            Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.CloudDone,null,tint=PxBlue,modifier=Modifier.size(24.dp));Column(Modifier.weight(1f).padding(horizontal=10.dp)){Text("اتصال سرور",color=PxWhite,fontSize=11.sp,fontWeight=FontWeight.Bold);Text(activeEndpoint.ifBlank{"تنظیمات و وضعیت اتصال"},color=PxMuted,fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)};Icon(Icons.Default.ChevronLeft,null,tint=PxBlue)}
        }
        Text("PARTY X • PLAY TOGETHER",color=PxMuted.copy(alpha=.6f),fontSize=8.sp,letterSpacing=1.8.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
    }
}
@Composable private fun HomeRoundButton(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit){Surface(Modifier.size(39.dp).clickable(onClick=onClick),color=PxSurface,shape=CircleShape,border=BorderStroke(1.dp,Color.White.copy(alpha=.12f))){Box(contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,tint=PxWhite,modifier=Modifier.size(18.dp))}}}
@Composable private fun HomeStat(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,value:String,tint:Color,modifier:Modifier,onClick:()->Unit){Surface(modifier.clickable(onClick=onClick),color=tint.copy(alpha=.10f),shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,tint.copy(alpha=.3f))){Column(Modifier.padding(horizontal=5.dp,vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally){Row(verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=tint,modifier=Modifier.size(14.dp));Text("  "+label,color=PxMuted,fontSize=8.sp)};Text(value,color=PxWhite,fontSize=13.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=3.dp))}}}
@Composable private fun HomeQuick(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,modifier:Modifier,onClick:()->Unit){Surface(modifier.clickable(onClick=onClick),color=PxSurface,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Color.White.copy(alpha=.09f))){Column(Modifier.padding(vertical=11.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=PxBlue,modifier=Modifier.size(19.dp));Text(label,color=PxWhite,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=5.dp))}}}
