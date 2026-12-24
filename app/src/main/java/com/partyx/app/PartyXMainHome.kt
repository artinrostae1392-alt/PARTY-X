package com.partyx.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

@Composable
fun PartyXMainHome(username: String, profile: JSONObject?, onSelectGame: (String) -> Unit, onOpenPage: (String) -> Unit, lightTheme: Boolean = true) {
    val ink = if (lightTheme) Color(0xFF282317) else Color(0xFFFFF8E8)
    val muted = if (lightTheme) Color(0xFF897B62) else Color(0xFFC7B895)
    val canvas = if (lightTheme) Color(0xFFFFFAF0) else Color(0xFF12110E)
    val card = if (lightTheme) Color.White else Color(0xFF211E18)
    val line = if (lightTheme) Color(0xFFEDE3D0) else Color(0xFF3B3529)
    val gold = Color(0xFFFFC52F)
    val games = listOf(
        listOf("مافیا","♟","۴ تا ۱۰ نفر","استدلال و نقش مخفی","محبوب","DF7958"),
        listOf("منچ","🎲","۲ تا ۴ نفر","رقابت کلاسیک","","3EAA88"),
        listOf("اونو","UNO","۲ تا ۱۰ نفر","کارت و غافلگیری","پرطرفدار","E35C54"),
        listOf("نقاشی و حدس","✎","۲ تا ۸ نفر","بکش و حدس بزن","","8B78D7"),
        listOf("اسم و فامیل","ش","۲ تا ۸ نفر","سرعت و اطلاعات","","4A9BC5"),
        listOf("چهار در یک خط","●","۲ نفر","حرکت حساب‌شده","","D49A31"),
        listOf("دوز","✕","۲ نفر","رقابت سریع","","6D9A69"),
        listOf("دار کلمات","ABC","۲ تا ۸ نفر","حروف را پیدا کن","","B47A54")
    )
    Column(Modifier.fillMaxSize().background(canvas).verticalScroll(rememberScrollState()).padding(horizontal=16.dp, vertical=13.dp), verticalArrangement=Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(29.dp).clip(RoundedCornerShape(9.dp)).background(gold), contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.AutoAwesome,null,tint=Color(0xFF533A08),modifier=Modifier.size(18.dp))
                    }
                    Text(" PARTY X",color=ink,fontWeight=FontWeight.Black,fontSize=14.sp,letterSpacing=1.2.sp)
                    Text("  /  PLAY TOGETHER",color=muted,fontSize=8.sp,fontWeight=FontWeight.Bold)
                }
                Text("سلام، ${username.ifBlank { "بازیکن" }}",color=ink,fontSize=23.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=8.dp),maxLines=1,overflow=TextOverflow.Ellipsis)
                Text("برای یک رقابت تازه آماده‌ای؟",color=muted,fontSize=11.sp)
            }
            Surface(onClick={onOpenPage("اعلان‌ها")},shape=RoundedCornerShape(15.dp),color=card,border=BorderStroke(1.dp,line),shadowElevation=3.dp) {
                Box(Modifier.size(45.dp),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.NotificationsNone,null,tint=ink,modifier=Modifier.size(22.dp))
                    Box(Modifier.align(Alignment.TopEnd).padding(top=9.dp,end=9.dp).size(7.dp).clip(CircleShape).background(Color(0xFFE75C4D)))
                }
            }
        }
        Surface(shape=RoundedCornerShape(23.dp),color=card,border=BorderStroke(1.dp,line),shadowElevation=3.dp) {
            Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(49.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFFFFE59A),gold))),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents,null,tint=Color(0xFF79520B),modifier=Modifier.size(27.dp))
                }
                Column(Modifier.weight(1f).padding(start=11.dp)) {
                    Text("سطح بازیکن",color=muted,fontSize=9.sp)
                    Text("سطح ${(profile?.optInt("level",1) ?: 1).coerceAtLeast(1)}",color=ink,fontSize=20.sp,fontWeight=FontWeight.Black)
                    LinearProgressIndicator(progress={( (profile?.optInt("xp",0) ?: 0) % 100)/100f},modifier=Modifier.fillMaxWidth().padding(top=4.dp).height(5.dp).clip(CircleShape),color=gold,trackColor=line)
                }
                Column(horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    CurrencyChip("🪙",profile?.optInt("coins",0)?.toString() ?: "—",if(lightTheme) Color(0xFFFFF2D1) else Color(0xFF493819),ink)
                    CurrencyChip("🏆",profile?.optInt("trophies",0)?.toString() ?: "—",if(lightTheme) Color(0xFFF0F4FA) else Color(0xFF303846),ink)
                }
            }
        }
        Surface(onClick={onOpenPage("اتاق خصوصی")},shape=RoundedCornerShape(25.dp),color=Color.Transparent,shadowElevation=7.dp) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFFFD75C),Color(0xFFFFB52E),Color(0xFFF49A24)))).padding(horizontal=18.dp,vertical=17.dp)) {
                Box(Modifier.align(Alignment.CenterEnd).size(110.dp).offset(x=18.dp).clip(CircleShape).background(Color.White.copy(alpha=.14f)))
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text("بازی با دوستان",color=Color(0xFF77500A),fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Text("اتاق خصوصی بساز",color=Color(0xFF30220B),fontSize=20.sp,fontWeight=FontWeight.Black)
                        Text("کد اتاق را بساز و دوستانت را دعوت کن",color=Color(0xFF654A20),fontSize=9.sp)
                        Surface(color=Color(0xFF30220B),shape=RoundedCornerShape(9.dp),modifier=Modifier.padding(top=5.dp)) {
                            Text("ساخت اتاق  ←",color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=11.dp,vertical=7.dp))
                        }
                    }
                    Icon(Icons.Default.Groups,null,tint=Color(0xFF76500D),modifier=Modifier.padding(end=8.dp).size(50.dp))
                }
            }
        }
        Row(verticalAlignment=Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("بازی‌ها",color=ink,fontSize=19.sp,fontWeight=FontWeight.Black)
                Text("یک بازی انتخاب کن و وارد رقابت شو",color=muted,fontSize=10.sp)
            }
            Text("۸ بازی",color=muted,fontSize=10.sp)
        }
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            games.chunked(2).forEach { pair ->
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    pair.forEach { g ->
                        val accent=Color(android.graphics.Color.parseColor("#${g[5]}"))
                        Surface(onClick={onSelectGame(g[0])},modifier=Modifier.weight(1f).height(139.dp).animateContentSize(),shape=RoundedCornerShape(21.dp),color=card,border=BorderStroke(1.dp,line),shadowElevation=3.dp) {
                            Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.Top) {
                                    Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(accent.copy(alpha=.24f),accent.copy(alpha=.08f)))),contentAlignment=Alignment.Center) {
                                        Text(g[1],color=accent,fontSize=if(g[1]=="UNO" || g[1]=="ABC") 14.sp else 23.sp,fontWeight=FontWeight.Black)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    if(g[4].isNotBlank()) Surface(color=accent.copy(alpha=.13f),shape=RoundedCornerShape(7.dp)) {
                                        Text(g[4],color=accent,fontSize=8.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=6.dp,vertical=4.dp))
                                    } else Icon(Icons.Default.ArrowOutward,null,tint=muted.copy(alpha=.7f),modifier=Modifier.size(15.dp))
                                }
                                Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                    Text(g[0],color=ink,fontSize=13.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(g[3],color=muted,fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Row(Modifier.fillMaxWidth().padding(top=4.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Icon(Icons.Default.PeopleAlt,null,tint=accent,modifier=Modifier.size(11.dp))
                                        Text(" ${g[2]}",color=muted,fontSize=8.sp)
                                        Spacer(Modifier.weight(1f))
                                        Icon(Icons.Default.ChevronLeft,null,tint=accent,modifier=Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Surface(onClick={onOpenPage("رویدادها")},shape=RoundedCornerShape(20.dp),color=card,border=BorderStroke(1.dp,line),shadowElevation=2.dp) {
            Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(if(lightTheme) Color(0xFFFFEFC4) else Color(0xFF473719)),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome,null,tint=Color(0xFFC58A13),modifier=Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                    Text("رویدادها و رقابت‌های ویژه",color=ink,fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text("چالش‌های تازه، جایزه‌ها و فصل جاری",color=muted,fontSize=9.sp)
                }
                Icon(Icons.Default.ChevronLeft,null,tint=muted)
            }
        }
        Surface(onClick={onOpenPage("فروشگاه")},shape=RoundedCornerShape(18.dp),color=if(lightTheme) Color(0xFFFFF4D9) else Color(0xFF302617),border=BorderStroke(1.dp,if(lightTheme) Color(0xFFF0D89F) else Color(0xFF5C4828))) {
            Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.Storefront,null,tint=Color(0xFFC58A13))
                Column(Modifier.weight(1f).padding(horizontal=9.dp)) {
                    Text("فروشگاه PARTY X",color=ink,fontWeight=FontWeight.Bold,fontSize=11.sp)
                    Text("آیتم‌ها، صندوق‌ها و جایزه‌های روزانه",color=muted,fontSize=9.sp)
                }
                Text("مشاهده",color=Color(0xFF9A6B0E),fontWeight=FontWeight.Bold,fontSize=9.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CurrencyChip(symbol:String,value:String,background:Color,text:Color) {
    Surface(color=background,shape=RoundedCornerShape(9.dp)) {
        Row(Modifier.padding(horizontal=8.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
            Text(symbol,fontSize=10.sp)
            Text(" $value",color=text,fontSize=10.sp,fontWeight=FontWeight.Black)
        }
    }
}
