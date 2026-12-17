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

private val PxGold = Color(0xFFFFCF57)
private val PxText = Color(0xFFFFF6E5)
private val PxSub = Color(0xFFC5B49B)

private data class LobbyGame(val title:String,val symbol:String,val subtitle:String,val players:String,val shade:Color)

@Composable
fun PartyXReferenceHome(username:String,profile:JSONObject?,onSelectGame:(String)->Unit,onOpenPage:(String)->Unit,activeEndpoint:String="") {
    val games = listOf(
        LobbyGame("دوز","✕ ◯","نبرد سریع دونفره","۲ نفر",Color(0xFF4E6A7D)),
        LobbyGame("مافیا","♟","نقش خودت را پیدا کن","۴ تا ۱۰ نفر",Color(0xFF713B2E)),
        LobbyGame("منچ","🎲","شانس و تاکتیک","۲ تا ۴ نفر",Color(0xFF476B4E)),
        LobbyGame("اونو","UNO","کارت آخر را نگه دار","۲ تا ۱۰ نفر",Color(0xFF8A4B27)),
        LobbyGame("اسم و فامیل","ش","سرعت و خلاقیت","۲ تا ۸ نفر",Color(0xFF766039)),
        LobbyGame("چهار در یک خط","●","چهار مهره را ردیف کن","۲ نفر",Color(0xFF3C6571)),
        LobbyGame("دار کلمات","ABC","کلمه را حدس بزن","۲ تا ۸ نفر",Color(0xFF65517A)),
        LobbyGame("نقاشی و حدس","✎","بکش و حدس بزن","۲ تا ۸ نفر",Color(0xFF687047))
    )
    val coins=profile?.optInt("coins")?.toString()?:"—"
    val gems=profile?.optInt("gems")?.toString()?:"—"
    val level=(profile?.optInt("level",1)?:1).coerceAtLeast(1)
    val trophies=profile?.let{(if(it.has("trophies"))it.optInt("trophies") else it.optInt("wins")).toString()}?:"—"
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit){entered=true}
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF493018),Color(0xFF21170F),Color(0xFF17110B))))
            .verticalScroll(rememberScrollState()).padding(horizontal=14.dp,vertical=12.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp)
    ) {
        Surface(color=Color(0xFF2C1E12),shape=RoundedCornerShape(24.dp),border=BorderStroke(1.dp,PxGold.copy(alpha=.58f)),shadowElevation=14.dp,modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.background(Brush.linearGradient(listOf(Color(0xFF49331B),Color(0xFF24180F)))).padding(12.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(47.dp).shadow(8.dp,CircleShape).background(Brush.linearGradient(listOf(Color(0xFFFFE7A0),PxGold,Color(0xFFB87516))),CircleShape).padding(3.dp).background(Color(0xFF302014),CircleShape),contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.Person,null,tint=PxGold,modifier=Modifier.size(26.dp))
                    }
                    Column(Modifier.weight(1f).padding(start=9.dp)) {
                        Text(username.ifBlank{"بازیکن"},color=PxText,fontSize=14.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                        Text("سطح $level  •  خوش آمدی به سالن بازی",color=PxGold,fontSize=9.sp,fontWeight=FontWeight.Bold)
                    }
                    HomeIconAction(Icons.Default.Forum,"پیام‌ها"){onOpenPage("چت")}
                    Spacer(Modifier.width(5.dp))
                    HomeIconAction(Icons.Default.Tune,"تنظیمات"){onOpenPage("تنظیمات")}
                    Spacer(Modifier.width(5.dp))
                    HomeIconAction(Icons.Default.AccountCircle,"پروفایل"){onOpenPage("پروفایل")}
                }
                Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    HomeWallet(Icons.Default.MonetizationOn,"سکه",coins,PxGold,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeWallet(Icons.Default.Diamond,"جم",gems,Color(0xFFFFD98A),Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    HomeWallet(Icons.Default.EmojiEvents,"جام",trophies,Color(0xFFE7A34B),Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
                }
            }
        }
        Surface(color=Color.Transparent,shape=RoundedCornerShape(26.dp),border=BorderStroke(1.dp,Color(0xFFFFD77A).copy(alpha=.72f)),shadowElevation=17.dp,modifier=Modifier.fillMaxWidth()) {
            Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF775025),Color(0xFF3C2817),Color(0xFF20160E)))).padding(16.dp)) {
                Box(Modifier.align(Alignment.TopEnd).size(105.dp).clip(CircleShape).background(PxGold.copy(alpha=.08f)))
                Column(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("♛",color=PxGold,fontSize=26.sp)
                        Text("PARTY",color=PxText,fontSize=29.sp,fontWeight=FontWeight.Black,letterSpacing=(-1).sp)
                        Text(" X",color=PxGold,fontSize=35.sp,fontWeight=FontWeight.Black)
                    }
                    Text("THE GOLDEN GAME LOUNGE",color=Color(0xFFE5C68F),fontSize=8.sp,fontWeight=FontWeight.Bold,letterSpacing=1.7.sp)
                    Text("رقابت واقعی، دورهمی بی‌پایان",color=PxText,fontSize=17.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=5.dp))
                    Text("بازی دلخواهت را انتخاب کن و وارد صف بازیکنان آنلاین شو.",color=Color(0xFFE0CFB2),fontSize=10.sp)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        Button(onClick={onSelectGame("دوز")},colors=ButtonDefaults.buttonColors(containerColor=PxGold,contentColor=Color(0xFF281707)),shape=RoundedCornerShape(12.dp),contentPadding=PaddingValues(horizontal=14.dp,vertical=8.dp)) {
                            Icon(Icons.Default.PlayArrow,null,modifier=Modifier.size(17.dp)); Text("  شروع سریع",fontWeight=FontWeight.Black,fontSize=10.sp)
                        }
                        OutlinedButton(onClick={onOpenPage("اتاق خصوصی")},border=BorderStroke(1.dp,PxGold.copy(alpha=.8f)),shape=RoundedCornerShape(12.dp),contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)) {
                            Icon(Icons.Default.Lock,null,tint=PxGold,modifier=Modifier.size(15.dp)); Text("  اتاق خصوصی",color=PxText,fontSize=10.sp)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            HomeShortcut("فروشگاه","آیتم‌های تازه",Icons.Default.Storefront,Modifier.weight(1f)){onOpenPage("فروشگاه")}
            HomeShortcut("کلن‌ها","تیم خودت را بساز",Icons.Default.Groups,Modifier.weight(1f)){onOpenPage("کلن")}
            HomeShortcut("قهرمانان","رتبه‌بندی",Icons.Default.EmojiEvents,Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
        }
        Row(verticalAlignment=Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("انتخاب بازی",color=PxText,fontSize=19.sp,fontWeight=FontWeight.Black)
                Text("برای ورود به صف عمومی، کارت بازی را انتخاب کن",color=PxSub,fontSize=9.sp)
            }
            Text("۸ بازی",color=PxGold,fontSize=9.sp,fontWeight=FontWeight.Bold)
        }
        games.chunked(2).forEachIndexed { ri,pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                pair.forEachIndexed { ci,game ->
                    val scale by animateFloatAsState(if(entered)1f else .93f,spring(dampingRatio=.68f,stiffness=330f),label="game$ri$ci")
                    Surface(Modifier.weight(1f).height(145.dp).graphicsLayer{scaleX=scale;scaleY=scale;alpha=if(entered)1f else .35f}.clickable{onSelectGame(game.title)},
                        color=Color.Transparent,shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,Color(0xFFFFD77A).copy(alpha=.48f)),shadowElevation=9.dp) {
                        Box(Modifier.background(Brush.linearGradient(listOf(game.shade,Color(0xFF2B1D12),Color(0xFF1E150E))))) {
                            Box(Modifier.align(Alignment.TopEnd).offset(x=17.dp,y=(-20).dp).size(88.dp).clip(CircleShape).background(PxGold.copy(alpha=.08f)))
                            Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Color(0xFF68471F),Color(0xFF302014)))),contentAlignment=Alignment.Center) {
                                        Text(game.symbol,color=PxGold,fontSize=if(game.symbol.length>3)14.sp else 25.sp,fontWeight=FontWeight.Black)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowOutward,null,tint=PxGold.copy(alpha=.8f),modifier=Modifier.size(16.dp))
                                }
                                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(game.title,color=PxText,fontSize=13.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(game.subtitle,color=Color(0xFFD8C5A7),fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Icon(Icons.Default.Groups,null,tint=PxGold,modifier=Modifier.size(11.dp))
                                        Text("  "+game.players,color=PxGold,fontSize=8.sp,fontWeight=FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Surface(Modifier.fillMaxWidth().clickable{onOpenPage("تنظیمات")},color=Color(0xFF2A1D12),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,Color(0xFF8E6535).copy(alpha=.55f))) {
            Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.Dns,null,tint=PxGold,modifier=Modifier.size(25.dp))
                Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                    Text("وضعیت اتصال و سرور",color=PxText,fontWeight=FontWeight.Bold,fontSize=11.sp)
                    Text("مدیریت آدرس‌ها و تنظیمات اتصال",color=PxSub,fontSize=9.sp)
                }
                Icon(Icons.Default.ChevronLeft,null,tint=PxGold)
            }
        }
        Text("PARTY X  •  PLAY TOGETHER",color=Color(0xFF8E7558),fontSize=8.sp,letterSpacing=1.2.sp,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center)
    }
}

@Composable
private fun HomeIconAction(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit) {
    Surface(Modifier.size(33.dp).clickable(onClick=onClick),color=Color(0xFF49331F),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,Color(0xFF9A713E))) {
        Box(contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,tint=PxText,modifier=Modifier.size(17.dp))}
    }
}

@Composable
private fun HomeWallet(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,value:String,tint:Color,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=tint.copy(alpha=.10f),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,tint.copy(alpha=.35f))) {
        Column(Modifier.padding(horizontal=6.dp,vertical=7.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Row(verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=tint,modifier=Modifier.size(13.dp));Text("  $label",color=PxSub,fontSize=8.sp)}
            Text(value,color=PxText,fontSize=12.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=2.dp))
        }
    }
}

@Composable
private fun HomeShortcut(title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=Color(0xFF302115),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,PxGold.copy(alpha=.28f))) {
        Column(Modifier.padding(vertical=9.dp,horizontal=6.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Icon(icon,null,tint=PxGold,modifier=Modifier.size(19.dp))
            Text(title,color=PxText,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=4.dp))
            Text(subtitle,color=PxSub,fontSize=7.sp,maxLines=1)
        }
    }
}
