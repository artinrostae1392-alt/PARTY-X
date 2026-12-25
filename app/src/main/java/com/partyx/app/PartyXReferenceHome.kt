package com.partyx.app

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val PxGoldNew = Color(0xFFFFC52E)
private data class PxNewGame(val title:String,val mark:String,val players:String,val group:String,val hint:String,val accent:Color)

@Composable
fun PartyXReferenceHome(
    username:String, profile:JSONObject?, onSelectGame:(String)->Unit, onOpenPage:(String)->Unit,
    onlinePlayers:Int=0, activeEndpoint:String="", lightTheme:Boolean=true
) {
    val bg=if(lightTheme) Color(0xFFF6F5F0) else Color(0xFF11130F)
    val card=if(lightTheme) Color.White else Color(0xFF1E211B)
    val ink=if(lightTheme) Color(0xFF20231D) else Color(0xFFF5F2E8)
    val muted=if(lightTheme) Color(0xFF858579) else Color(0xFFAAA99B)
    val line=if(lightTheme) Color(0xFFE7E5DC) else Color(0xFF363A30)
    val games=listOf(
        PxNewGame("مافیا","♟","۴ تا ۱۰ نفر","مهمانی","نقش‌ها را کشف کن",Color(0xFFB66C4B)),
        PxNewGame("منچ","🎲","۲ تا ۴ نفر","رومیزی","مهره‌ها را به خانه برسان",Color(0xFF3E9D76)),
        PxNewGame("اونو","UNO","۲ تا ۱۰ نفر","کارتی","کارت‌ها را زودتر تمام کن",Color(0xFFE45B4F)),
        PxNewGame("نقاشی و حدس","✎","۲ تا ۸ نفر","خلاقانه","بکش و حدس بزن",Color(0xFF7186D5)),
        PxNewGame("اسم و فامیل","ش","۲ تا ۸ نفر","فکری","سرعت و دانشت را بسنج",Color(0xFF359BB4)),
        PxNewGame("چهار در یک خط","●","۲ نفر","رومیزی","چهار مهره را ردیف کن",Color(0xFFB78A35)),
        PxNewGame("دوز","✕","۲ نفر","سریع","یک رقابت کوتاه",Color(0xFF7E9B62)),
        PxNewGame("دار کلمات","ABC","۲ تا ۸ نفر","کلمات","کلمه پنهان را پیدا کن",Color(0xFF9A75B5))
    )
    var filter by remember { mutableStateOf("همه") }
    val filters=listOf("همه","مهمانی","رومیزی","کارتی","خلاقانه","فکری","سریع","کلمات")
    val shown=if(filter=="همه") games else games.filter{it.group==filter}
    val name=username.ifBlank{"بازیکن"}
    Column(Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(horizontal=16.dp,vertical=14.dp),
        verticalArrangement=Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PARTY X  /  PLAY TOGETHER",color=Color(0xFFE4A01C),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.3.sp)
                Text("سلام، "+name,color=ink,fontSize=22.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF35A66A)))
                    Text("  "+onlinePlayers+" بازیکن آنلاین",color=muted,fontSize=10.sp)
                }
            }
            PxHomeIcon(Icons.Default.NotificationsNone,card,line,ink){onOpenPage("اعلان‌ها")}
            Spacer(Modifier.width(8.dp))
            PxHomeIcon(Icons.Default.Person,card,line,ink){onOpenPage("پروفایل")}
        }
        Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(25.dp),color=Color.Transparent,shadowElevation=4.dp) {
            Column(Modifier.background(Brush.linearGradient(if(lightTheme) listOf(Color(0xFFFFE58B),Color(0xFFFFC33B),Color(0xFFFFAA32)) else listOf(Color(0xFF604512),Color(0xFF3B2E16),Color(0xFF292419))))
                .padding(17.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("داشبورد بازیکن",color=Color(0xFF72500B),fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Text("سطح "+((profile?.optInt("level",1)?:1).coerceAtLeast(1)),color=Color(0xFF30220B),fontSize=27.sp,fontWeight=FontWeight.Black)
                        Text("هر بازی، یک تجربه تازه",color=Color(0xFF72500B),fontSize=10.sp)
                    }
                    Surface(color=Color.White.copy(alpha=.3f),shape=RoundedCornerShape(17.dp)) {
                        Icon(Icons.Default.EmojiEvents,null,tint=Color(0xFF79520B),modifier=Modifier.padding(13.dp).size(32.dp))
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    PxWallet("سکه",profile?.optInt("coins")?.toString()?:"—",Icons.Default.MonetizationOn,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    PxWallet("جم",profile?.optInt("gems")?.toString()?:"—",Icons.Default.Diamond,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                    PxWallet("فروشگاه","مشاهده",Icons.Default.Storefront,Modifier.weight(1f)){onOpenPage("فروشگاه")}
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            PxHomeFeature("اتاق خصوصی","دعوت از دوستان",Icons.Default.Groups,Modifier.weight(1.1f),true){onOpenPage("اتاق خصوصی")}
            PxHomeFeature("مأموریت‌ها","جایزه‌های روزانه",Icons.Default.Flag,Modifier.weight(1f),false){onOpenPage("ماموریت‌ها")}
        }
        Row(verticalAlignment=Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌ها",color=ink,fontSize=20.sp,fontWeight=FontWeight.Black)
                Text("بازی مورد علاقه‌ات را انتخاب کن",color=muted,fontSize=10.sp)
            }
            Text(shown.size.toString()+" بازی",color=Color(0xFFE4A01C),fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth().padding(bottom=1.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            filters.forEach { f ->
                FilterChip(selected=filter==f,onClick={filter=f},label={Text(f,fontSize=9.sp,fontWeight=FontWeight.Bold)},
                    shape=RoundedCornerShape(11.dp),colors=FilterChipDefaults.filterChipColors(
                        selectedContainerColor=PxGoldNew,selectedLabelColor=Color(0xFF382807),containerColor=card,labelColor=muted),
                    border=FilterChipDefaults.filterChipBorder(enabled=true,selected=filter==f,borderColor=line,selectedBorderColor=Color(0xFFE4A01C)))
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            shown.chunked(2).forEach { pair ->
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    pair.forEach { g -> PxNewGameCard(g,Modifier.weight(1f),card,ink,muted,line,lightTheme){onSelectGame(g.title)} }
                    if(pair.size==1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Surface(Modifier.fillMaxWidth().clickable{onOpenPage("تنظیمات")},color=card,shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,line)) {
            Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.Wifi,null,tint=Color(0xFF35A66A),modifier=Modifier.size(19.dp))
                Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                    Text("وضعیت اتصال",color=ink,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Text(activeEndpoint.ifBlank{"تنظیمات سرور و اتصال"},color=muted,fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.ChevronLeft,null,tint=muted)
            }
        }
        Text("PARTY X  •  PLAY WITH EVERYONE",color=muted.copy(alpha=.7f),fontSize=8.sp,letterSpacing=1.2.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun PxHomeIcon(icon:androidx.compose.ui.graphics.vector.ImageVector,bg:Color,line:Color,tint:Color,onClick:()->Unit) {
    Surface(onClick=onClick,modifier=Modifier.size(43.dp),shape=RoundedCornerShape(15.dp),color=bg,border=BorderStroke(1.dp,line)) {
        Box(contentAlignment=Alignment.Center){Icon(icon,null,tint=tint,modifier=Modifier.size(20.dp))}
    }
}

@Composable
private fun PxWallet(title:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit) {
    Surface(onClick=onClick,modifier=modifier,color=Color.White.copy(alpha=.3f),shape=RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(vertical=7.dp,horizontal=5.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Icon(icon,null,tint=Color(0xFF62450C),modifier=Modifier.size(17.dp))
            Text(value,color=Color(0xFF392909),fontSize=11.sp,fontWeight=FontWeight.Black,maxLines=1)
            Text(title,color=Color(0xFF634A1B),fontSize=8.sp)
        }
    }
}

@Composable
private fun PxHomeFeature(title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,highlight:Boolean,onClick:()->Unit) {
    val bg=if(highlight) PxGoldNew else MaterialTheme.colorScheme.surface
    val fg=if(highlight) Color(0xFF392909) else MaterialTheme.colorScheme.onSurface
    val source= remember{MutableInteractionSource()}
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if(pressed).97f else 1f,spring(dampingRatio=.6f,stiffness=650f),label="featurePress")
    Surface(modifier=modifier.height(82.dp).graphicsLayer{scaleX=scale;scaleY=scale}.clickable(interactionSource=source,indication=null,onClick=onClick),
        color=bg,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,if(highlight) Color(0xFFFFD76B) else Color(0xFF888777).copy(alpha=.2f)),shadowElevation=2.dp) {
        Row(Modifier.fillMaxSize().padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
            Icon(icon,null,tint=if(highlight) Color(0xFF5D410B) else Color(0xFFE4A01C),modifier=Modifier.size(24.dp))
            Column(Modifier.padding(start=8.dp)) {
                Text(title,color=fg,fontSize=11.sp,fontWeight=FontWeight.Black)
                Text(subtitle,color=fg.copy(alpha=.7f),fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PxNewGameCard(game:PxNewGame,modifier:Modifier,panel:Color,ink:Color,muted:Color,line:Color,light:Boolean,onClick:()->Unit) {
    val source= remember{MutableInteractionSource()}
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if(pressed).965f else 1f,spring(dampingRatio=.58f,stiffness=700f),label="gameCardPress")
    Surface(modifier=modifier.height(140.dp).graphicsLayer{scaleX=scale;scaleY=scale}
        .clickable(interactionSource=source,indication=null,onClick=onClick).animateContentSize(),
        color=panel,shape=RoundedCornerShape(19.dp),border=BorderStroke(1.dp,if(light)game.accent.copy(alpha=.25f) else line),
        shadowElevation=if(pressed)0.dp else 2.dp) {
        Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(game.accent.copy(alpha=if(light).12f else .2f)),contentAlignment=Alignment.Center) {
                    Text(game.mark,color=game.accent,fontSize=if(game.mark.length>2)12.sp else 22.sp,fontWeight=FontWeight.Black)
                }
                Spacer(Modifier.weight(1f))
                Surface(color=game.accent.copy(alpha=.12f),shape=RoundedCornerShape(8.dp)) {
                    Text(game.group,color=game.accent,fontSize=8.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=6.dp,vertical=4.dp))
                }
            }
            Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Text(game.title,color=ink,fontSize=12.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text(game.hint,color=muted,fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups,null,tint=game.accent,modifier=Modifier.size(12.dp))
                    Text("  "+game.players,color=muted,fontSize=8.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.ArrowForward,null,tint=game.accent,modifier=Modifier.size(15.dp))
                }
            }
        }
    }
}
