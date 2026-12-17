package com.partyx.app
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxBg = Color(0xFF0A0A0B)
private val PxCard = Color(0xFF151517)
private val PxRaised = Color(0xFF202023)
private val PxBorder = Color(0xFF303034)
private val PxGold = Color(0xFFFFC629)
private val PxWhite = Color(0xFFF8F7F2)
private val PxMuted = Color(0xFF99999F)
private data class LobbyGame(val title:String,val players:String,val symbol:String,val group:String,val tint:Color)

@Composable
fun PartyXReferenceHome(username:String, profile:JSONObject?, onSelectGame:(String)->Unit, onOpenPage:(String)->Unit) {
    var filter by remember { mutableStateOf("همه") }
    val games = listOf(
        LobbyGame("اونو","۲ تا ۱۰ نفر","UNO","سریع",Color(0xFFFF7777)),
        LobbyGame("منچ","۲ تا ۴ نفر","LUDO","استراتژی",PxGold),
        LobbyGame("مافیا","۴ تا ۱۰ نفر","MAFIA","گروهی",Color(0xFFB49AFF)),
        LobbyGame("دوز","۲ نفر","X O","سریع",Color(0xFF79B9FF)),
        LobbyGame("دار کلمات","۲ تا ۸ نفر","ABC","کلمات",Color(0xFF75D4B2)),
        LobbyGame("چهار در یک خط","۲ نفر","4 IN","استراتژی",Color(0xFFFFA86B)),
        LobbyGame("اسم و فامیل","۲ تا ۸ نفر","A-Z","کلمات",Color(0xFFE6C46D)),
        LobbyGame("نقاشی و حدس","۲ تا ۸ نفر","ART","گروهی",Color(0xFF8FC5D8))
    )
    val filters=listOf("همه","سریع","استراتژی","کلمات","گروهی")
    val shown=if(filter=="همه") games else games.filter{it.group==filter}
    val coins=profile?.optInt("coins")?:0
    val gems=profile?.optInt("gems")?:0
    val level=(profile?.optInt("level",1)?:1).coerceAtLeast(1)
    val trophies=profile?.optInt("trophies")?:profile?.optInt("wins")?:0
    Column(Modifier.fillMaxSize().background(PxBg).verticalScroll(rememberScrollState()).padding(start=16.dp,end=16.dp,top=12.dp,bottom=18.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(PxGold,Color(0xFFE69A16)))),contentAlignment=Alignment.Center){Text("PX",color=Color(0xFF17130A),fontSize=17.sp,fontWeight=FontWeight.Black)}
            Column(Modifier.weight(1f).padding(start=10.dp)){Text("PARTY X",color=PxWhite,fontSize=19.sp,fontWeight=FontWeight.Black,letterSpacing=1.7.sp);Text("دورهمیِ رقابتی تو شروع می‌شه",color=PxMuted,fontSize=9.sp)}
            LobbyIconButton(Icons.Default.ChatBubbleOutline,"پیام‌ها"){onOpenPage("چت")}
            Spacer(Modifier.width(8.dp))
            LobbyIconButton(Icons.Default.NotificationsNone,"اعلان‌ها"){onOpenPage("چت")}
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)){Text("خوش اومدی،",color=PxMuted,fontSize=11.sp);Text(username.ifBlank{"بازیکن"},color=PxWhite,fontSize=22.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)}
            Surface(color=PxCard,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,PxBorder),modifier=Modifier.clickable{onOpenPage("پروفایل")}){
                Row(Modifier.padding(horizontal=11.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.EmojiEvents,null,tint=PxGold,modifier=Modifier.size(17.dp));Text(" سطح $level",color=PxWhite,fontSize=11.sp,fontWeight=FontWeight.Bold)}
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){
            BalancePill("سکه",coins.toString(),Icons.Default.MonetizationOn,PxGold,Modifier.weight(1f)){onOpenPage("فروشگاه")}
            BalancePill("جم",gems.toString(),Icons.Default.Diamond,Color(0xFF8CCBFF),Modifier.weight(1f)){onOpenPage("فروشگاه")}
            BalancePill("جام",trophies.toString(),Icons.Default.EmojiEvents,Color(0xFFFFA86B),Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
        }
        Surface(Modifier.fillMaxWidth().heightIn(min=184.dp),shape=RoundedCornerShape(25.dp),color=PxCard,border=BorderStroke(1.dp,Color(0xFF5B471C))){
            Box {
                Box(Modifier.align(Alignment.CenterEnd).offset(x=42.dp).size(174.dp).clip(CircleShape).background(PxGold.copy(alpha=.07f)))
                Box(Modifier.align(Alignment.CenterEnd).offset(x=5.dp).size(118.dp).clip(CircleShape).background(PxGold.copy(alpha=.055f)))
                Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Surface(color=Color(0xFF302611),shape=RoundedCornerShape(30.dp)){Row(Modifier.padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(6.dp).clip(CircleShape).background(PxGold));Text("  میدان رقابت",color=PxGold,fontSize=9.sp,fontWeight=FontWeight.Bold)}}
                        Spacer(Modifier.weight(1f));Text("PLAY • COMPETE • WIN",color=Color(0xFFB99A53),fontSize=8.sp,letterSpacing=.7.sp)
                    }
                    Text("وقتشه بازی رو\nشروع کنی!",color=PxWhite,fontSize=25.sp,lineHeight=31.sp,fontWeight=FontWeight.Black)
                    Text("بازی دلخواهت رو انتخاب کن یا با دوستات اتاق بساز.",color=PxMuted,fontSize=10.sp)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Surface(color=PxGold,shape=RoundedCornerShape(11.dp),modifier=Modifier.clickable{onOpenPage("اتاق خصوصی")}){
                            Row(Modifier.padding(horizontal=13.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Add,null,tint=Color.Black,modifier=Modifier.size(15.dp));Text(" اتاق خصوصی",color=Color.Black,fontSize=10.sp,fontWeight=FontWeight.Bold)}
                        }
                        Surface(color=PxRaised,shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,PxBorder),modifier=Modifier.clickable{onOpenPage("راهنمای بازی")}){
                            Row(Modifier.padding(horizontal=13.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.MenuBook,null,tint=PxWhite,modifier=Modifier.size(15.dp));Text(" راهنمای بازی",color=PxWhite,fontSize=10.sp,fontWeight=FontWeight.SemiBold)}
                        }
                    }
                }
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(11.dp)){
            Row(verticalAlignment=Alignment.Bottom){Column(Modifier.weight(1f)){Text("بازی مورد علاقه‌ات؟",color=PxWhite,fontSize=18.sp,fontWeight=FontWeight.Black);Text("برای ورود به صف عمومی، یک بازی را انتخاب کن",color=PxMuted,fontSize=9.sp)};Text("${shown.size} بازی",color=PxGold,fontSize=10.sp,fontWeight=FontWeight.Bold)}
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                filters.forEach{item->val active=filter==item;Surface(Modifier.clickable{filter=item},color=if(active)PxGold else PxCard,shape=RoundedCornerShape(30.dp),border=BorderStroke(1.dp,if(active)PxGold else PxBorder)){Text(item,color=if(active)Color(0xFF17130A)else PxMuted,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=14.dp,vertical=8.dp))}}
            }
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                shown.forEach{game->
                    Surface(Modifier.fillMaxWidth().height(76.dp).clickable{onSelectGame(game.title)},color=PxCard,shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,PxBorder)){
                        Row(Modifier.fillMaxSize().padding(horizontal=11.dp),verticalAlignment=Alignment.CenterVertically){
                            Box(Modifier.size(49.dp).clip(RoundedCornerShape(14.dp)).background(game.tint.copy(alpha=.13f)),contentAlignment=Alignment.Center){Text(game.symbol,color=game.tint,fontSize=if(game.symbol.length>3)9.sp else 13.sp,fontWeight=FontWeight.Black)}
                            Column(Modifier.weight(1f).padding(horizontal=11.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(game.title,color=PxWhite,fontSize=13.sp,fontWeight=FontWeight.Bold);Text(game.players,color=PxMuted,fontSize=9.sp)}
                            Surface(color=game.tint.copy(alpha=.12f),shape=RoundedCornerShape(9.dp)){Row(Modifier.padding(horizontal=9.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically){Text("بازی",color=game.tint,fontSize=9.sp,fontWeight=FontWeight.Bold);Icon(Icons.Default.ChevronLeft,null,tint=game.tint,modifier=Modifier.size(14.dp))}}
                        }
                    }
                }
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
            Text("دنیای PARTY X",color=PxWhite,fontSize=15.sp,fontWeight=FontWeight.Bold)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                LobbyShortcut("فروشگاه",Icons.Default.Storefront,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                LobbyShortcut("کلن‌ها",Icons.Default.Groups,Modifier.weight(1f)){onOpenPage("کلن")}
                LobbyShortcut("رتبه‌بندی",Icons.Default.Leaderboard,Modifier.weight(1f)){onOpenPage("رتبه‌بندی")}
                LobbyShortcut("پروفایل",Icons.Default.Person,Modifier.weight(1f)){onOpenPage("پروفایل")}
            }
        }
        Text("PARTY X  •  PLAY TOGETHER",color=Color(0xFF5D5D62),fontSize=8.sp,letterSpacing=1.4.sp,modifier=Modifier.fillMaxWidth(),textAlign=androidx.compose.ui.text.style.TextAlign.Center)
    }
}
@Composable
private fun LobbyIconButton(icon:androidx.compose.ui.graphics.vector.ImageVector,label:String,onClick:()->Unit){
    Surface(Modifier.size(40.dp).clickable(onClick=onClick),color=PxCard,shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,PxBorder)){Box(contentAlignment=Alignment.Center){Icon(icon,contentDescription=label,tint=PxWhite,modifier=Modifier.size(18.dp))}}
}
@Composable
private fun BalancePill(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,tint:Color,modifier:Modifier,onClick:()->Unit){
    Surface(modifier.clickable(onClick=onClick),color=PxCard,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,PxBorder)){
        Column(Modifier.padding(vertical=10.dp,horizontal=8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){Row(verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=tint,modifier=Modifier.size(14.dp));Text(" $value",color=PxWhite,fontSize=12.sp,fontWeight=FontWeight.Black,maxLines=1)};Text(label,color=PxMuted,fontSize=9.sp)}
    }
}
@Composable
private fun LobbyShortcut(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit){
    Surface(modifier.height(66.dp).clickable(onClick=onClick),color=PxCard,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,PxBorder)){Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Icon(icon,null,tint=PxGold,modifier=Modifier.size(20.dp));Text(label,color=PxWhite,fontSize=8.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=5.dp))}}
}
