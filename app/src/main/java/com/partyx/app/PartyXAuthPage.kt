package com.partyx.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject

private val AuthGold = Color(0xFFFFC857)
private val AuthCream = Color(0xFFFFF2D4)
private val AuthMuted = Color(0xFFC6AD78)
private val AuthPanel = Color(0xFF282116)

@Composable
fun PartyXAuthPage(onAuthenticated: () -> Unit, connectionMessage: String = "", lightTheme: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("ورود") }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var needsTwoFactor by remember { mutableStateOf(false) }
    var createdRecoveryCode by remember { mutableStateOf("") }
    var usePassword by remember { mutableStateOf(false) }
    var server by remember { mutableStateOf(PartyXApi.server(context)) }
    var showServerSettings by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showRecovery by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(if (lightTheme) listOf(Color(0xFFFFF9EC), Color(0xFFFFEFC9)) else listOf(Color(0xFF211A0F), Color(0xFF100D08))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal=20.dp, vertical=22.dp),
        horizontalAlignment=Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        Box(contentAlignment=Alignment.Center, modifier=Modifier.size(96.dp)) {
            Box(Modifier.size(108.dp).clip(CircleShape).background(AuthGold.copy(alpha=.08f)))
            Surface(
                modifier=Modifier.size(78.dp).shadow(18.dp, RoundedCornerShape(18.dp)),
                color=Color.Transparent, shape=RoundedCornerShape(18.dp),
                border=BorderStroke(1.5.dp, AuthGold)
            , shadowElevation = 5.dp) {
                Box(Modifier.background(Brush.linearGradient(if(lightTheme) listOf(Color(0xFFFFD978),Color(0xFFFFEFC9),Color(0xFFFFF9EC)) else listOf(Color(0xFF9B7026),Color(0xFF493719),Color(0xFF282116)))).padding(3.dp)
                    .background(if(lightTheme) Color(0xFFFFFCF5) else Color(0xFF282116),RoundedCornerShape(17.dp)),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents,null,tint=AuthGold,modifier=Modifier.size(42.dp))
                }
            }
        }
        Text("PARTY X",color=if(lightTheme) Color(0xFF302719) else AuthCream,fontSize=35.sp,fontWeight=FontWeight.Black,letterSpacing=1.5.sp,modifier=Modifier.padding(top=7.dp))
        Text("ONLINE GAME ARENA",color=Color(0xFFE0A52E),fontSize=8.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
        Text("یک رقابت تازه منتظرته",color=if(lightTheme) Color(0xFF806F54) else AuthMuted,fontSize=12.sp,modifier=Modifier.padding(top=8.dp))
        Surface(color=if(lightTheme) Color.White else Color(0xFF282116),shape=RoundedCornerShape(50.dp),border=BorderStroke(1.dp,Color(0xFFE0A52E).copy(alpha=.35f)), shadowElevation = 5.dp) { Row(Modifier.padding(horizontal=13.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically){ Icon(Icons.Default.Shield,null,tint=Color(0xFFE0A52E),modifier=Modifier.size(13.dp)); Text("  ورود امن با کد بازیابی",color=if(lightTheme) Color(0xFF806F54) else AuthMuted,fontSize=9.sp) } }
        Spacer(Modifier.height(22.dp))

        Surface(
            modifier=Modifier.fillMaxWidth(),
            color=if(lightTheme) Color.White else Color.Transparent, shape=RoundedCornerShape(20.dp),
            border=BorderStroke(1.dp,Color(0xFFE0A52E).copy(alpha=.38f)), shadowElevation=0.dp
        ) {
            Column(
                Modifier.background(Brush.verticalGradient(if(lightTheme) listOf(Color.White,Color(0xFFFFF8E8)) else listOf(Color(0xFF342A18),Color(0xFF211A0F))),RoundedCornerShape(20.dp))
                    .padding(19.dp).animateContentSize(),
                verticalArrangement=Arrangement.spacedBy(12.dp)
            ) {
                Text(if(mode=="ورود") "ورود به حساب" else "ساخت حساب جدید",color=if(lightTheme) Color(0xFF302719) else AuthCream,fontSize=21.sp,fontWeight=FontWeight.Black)
                Text(if(mode=="ورود") "به جمع بازیکنان PARTY X برگرد." else "در چند قدم کوتاه، حساب خودت را بساز.",color=if(lightTheme) Color(0xFF806F54) else AuthMuted,fontSize=10.sp)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(if(lightTheme) Color(0xFFFFF1D1) else Color(0xFF211A0F)).padding(4.dp),
                    horizontalArrangement=Arrangement.spacedBy(5.dp)
                ) {
                    listOf("ورود","ساخت اکانت").forEach { item ->
                        val selected = mode==item
                        Surface(
                            modifier=Modifier.weight(1f).clickable {
                                mode=item; message=""; needsTwoFactor=false; password=""; showPassword=false
                            },
                            color=if(selected) AuthGold else Color.Transparent,
                            shape=RoundedCornerShape(12.dp)
                        , shadowElevation = 5.dp) {
                            Row(Modifier.padding(vertical=11.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
                                Icon(if(item=="ورود") Icons.Default.Login else Icons.Default.PersonAdd,null,tint=if(selected) Color(0xFF2B1D08) else AuthMuted,modifier=Modifier.size(16.dp))
                                Text("  $item",color=if(selected) Color(0xFF2B1D08) else AuthMuted,fontSize=11.sp,fontWeight=FontWeight.Black)
                            }
                        }
                    }
                }
                AnimatedVisibility(visible=mode=="ساخت اکانت",enter=fadeIn()+slideInVertically { -it/5 }) {
                    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        AuthInput(displayName,{displayName=it},"نام نمایشی",Icons.Default.Badge)
                    }
                }
                AuthInput(username,{username=it},"نام کاربری یکتا (انگلیسی)",Icons.Default.AlternateEmail)
                if(mode=="ورود") {
                    OutlinedTextField(
                        value=recoveryCode,onValueChange={recoveryCode=it.uppercase()},
                        modifier=Modifier.fillMaxWidth(),singleLine=true,
                        label={Text("کد بازیابی")},leadingIcon={Icon(Icons.Default.VpnKey,null)},
                        visualTransformation=if(showRecovery) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon={IconButton(onClick={showRecovery=!showRecovery}){Icon(if(showRecovery) Icons.Default.VisibilityOff else Icons.Default.Visibility,null)}},
                        shape=RoundedCornerShape(17.dp),
                        colors=authFieldColors()
                    )
                }
                AnimatedVisibility(visible=(mode=="ورود" && needsTwoFactor)||(mode=="ساخت اکانت" && usePassword),enter=fadeIn()+slideInVertically { -it/5 }) {
                    OutlinedTextField(
                        value=password,onValueChange={password=it},
                        modifier=Modifier.fillMaxWidth(),singleLine=true,
                        label={Text(if(mode=="ورود") "رمز دومرحله‌ای" else "رمز عبور (حداقل ۸ کاراکتر)")},
                        leadingIcon={Icon(Icons.Default.Lock,null)},
                        visualTransformation=if(showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon={IconButton(onClick={showPassword=!showPassword}){Icon(if(showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,null)}},
                        shape=RoundedCornerShape(17.dp),colors=authFieldColors()
                    )
                }
                if(mode=="ساخت اکانت") {
                    Surface(color=if(lightTheme) Color(0xFFFFF7E5) else Color(0xFF342A18),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,AuthGold.copy(alpha=.2f)),modifier=Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                        Row(Modifier.padding(horizontal=10.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                            Checkbox(checked=usePassword,onCheckedChange={usePassword=it;password="";showPassword=false},colors=CheckboxDefaults.colors(checkedColor=AuthGold,checkmarkColor=Color(0xFF282116)))
                            Column(Modifier.weight(1f)) {
                                Text("رمز دومرحله‌ای",color=AuthCream,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                Text("اختیاری؛ یک لایه امنیتی بیشتر",color=AuthMuted,fontSize=9.sp)
                            }
                            Icon(Icons.Default.Shield,null,tint=AuthGold,modifier=Modifier.size(19.dp))
                        }
                    }
                }
                TextButton(onClick={showServerSettings=!showServerSettings},modifier=Modifier.align(Alignment.End)) {
                    Icon(Icons.Default.Settings,null,tint=AuthMuted,modifier=Modifier.size(14.dp))
                    Text(if(showServerSettings) "بستن تنظیم اتصال" else "تنظیم اتصال پیشرفته",color=AuthMuted,fontSize=9.sp)
                }
                AnimatedVisibility(showServerSettings,enter=fadeIn()+slideInVertically { -it/4 }) {
                    Column {
                        OutlinedTextField(value=server,onValueChange={server=it},label={Text("آدرس سرور")},singleLine=true,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp),colors=authFieldColors())
                        Text("فقط در صورت داشتن آدرس سرور دیگر، این گزینه را تغییر بده.",color=AuthMuted,fontSize=9.sp,modifier=Modifier.padding(top=4.dp))
                    }
                }
                Button(
                    onClick={
                        PartyXApi.saveServer(context,server)
                        scope.launch {
                            busy=true; message=""
                            try {
                                val body=JSONObject().put("username",username.trim()).put("password",if(mode=="ساخت اکانت" && !usePassword) "" else if(mode=="ورود" && !needsTwoFactor) "" else password)
                                if(mode=="ساخت اکانت") body.put("displayName",displayName.trim()) else body.put("recoveryCode",recoveryCode.trim())
                                val result=PartyXApi.authenticate(context,if(mode=="ساخت اکانت") "/api/auth/register" else "/api/auth/login",body)
                                if(result.optBoolean("success")) {
                                    PartyXApi.saveSession(context,result.optString("username"),result.optString("token"))
                                    if(result.has("recoveryCode")) createdRecoveryCode=result.optString("recoveryCode") else onAuthenticated()
                                } else if(result.optString("error")=="two_factor_required" || result.optString("error")=="password_required") {
                                    needsTwoFactor=true
                                    message="کد بازیابی تأیید شد؛ حالا رمز دومرحله‌ای را وارد کن."
                                } else message=when(result.optString("error")) {
                                    "username_taken" -> "این نام کاربری قبلاً انتخاب شده است."
                                    "username_invalid" -> "نام کاربری باید ۳ تا ۲۰ حرف انگلیسی، عدد یا _ باشد."
                                    "display_name_invalid" -> "نام نمایشی باید حداقل ۲ حرف باشد."
                                    "password_too_short" -> "رمز عبور باید حداقل ۸ کاراکتر باشد."
                                    "password_required" -> "این حساب رمز دارد؛ رمز را وارد کن."
                                    "wrong_password" -> "رمز عبور اشتباه است."
                                    "wrong_recovery_code" -> "کد بازیابی اشتباه است."
                                    "wrong_two_factor" -> "رمز دومرحله‌ای اشتباه است."
                                    "account_not_found" -> "حسابی با این نام کاربری پیدا نشد."
                                    "registration_disabled" -> "ثبت‌نام در حال حاضر توسط سرور بسته شده است."
                                    "account_banned" -> "این حساب توسط مدیریت مسدود شده است."
                                    else -> "خطا: ${result.optString("error")}"
                                }
                            } catch(e:Exception) { message=PartyXApi.connectionHint(context) }
                            finally { busy=false }
                        }
                    },
                    enabled=!busy && username.isNotBlank() && (mode=="ورود" || displayName.trim().length>=2) &&
                        (mode=="ورود" || !usePassword || password.length>=8) &&
                        (mode!="ورود" || recoveryCode.isNotBlank()) &&
                        ((mode!="ورود" || !needsTwoFactor) || password.isNotBlank()),
                    modifier=Modifier.fillMaxWidth().height(56.dp),
                    colors=ButtonDefaults.buttonColors(containerColor=AuthGold,contentColor=Color(0xFF2B1D08),disabledContainerColor=Color(0xFF6D552B)),
                    shape=RoundedCornerShape(18.dp)
                ) {
                    if(busy) CircularProgressIndicator(modifier=Modifier.size(19.dp),strokeWidth=2.dp,color=Color(0xFF2B1D08))
                    else {
                        Icon(if(mode=="ورود") Icons.Default.Login else Icons.Default.PersonAdd,null,modifier=Modifier.size(18.dp))
                        Text(if(mode=="ورود") "  ورود به بازی" else "  ساخت حساب",fontWeight=FontWeight.Black,fontSize=13.sp)
                    }
                }
                if(message.isNotBlank()) {
                    Surface(color=Color(0xFF49271F),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Color(0xFFE28B70).copy(alpha=.55f)),modifier=Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                        Row(Modifier.padding(11.dp),verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Default.Info,null,tint=Color(0xFFFFB49A),modifier=Modifier.size(17.dp))
                            Text(message,color=Color(0xFFFFD8C8),fontSize=10.sp,modifier=Modifier.padding(start=7.dp))
                        }
                    }
                }
                if(connectionMessage.isNotBlank()) {
                    Surface(color=if(lightTheme) Color(0xFFFFF1D1) else Color(0xFF342A18),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,AuthGold.copy(alpha=.4f)),modifier=Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                        Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudOff,null,tint=AuthGold,modifier=Modifier.size(17.dp))
                            Text(connectionMessage,color=AuthCream,fontSize=10.sp,modifier=Modifier.padding(start=7.dp))
                        }
                    }
                }
                Text("کد بازیابی را خصوصی و در جای امن نگه دار؛ برای ورود دوباره به آن نیاز داری.",color=AuthMuted,fontSize=9.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().padding(top=2.dp))
            }
        }
        Text("PARTY X  •  PLAY TOGETHER",color=Color(0xFFC6AD78),fontSize=8.sp,letterSpacing=1.5.sp,modifier=Modifier.padding(top=17.dp,bottom=8.dp))
    }
    if(createdRecoveryCode.isNotBlank()) {
        AlertDialog(
            onDismissRequest={},
            containerColor=Color(0xFF342A18),
            title={Text("کد بازیابی حساب",color=AuthGold,fontWeight=FontWeight.Black)},
            text={Column {
                Text("این کد را همین حالا یادداشت کن و در اختیار دیگران قرار نده.",color=AuthCream)
                Spacer(Modifier.height(12.dp))
                Surface(color=if(lightTheme) Color(0xFFFFF7E5) else Color(0xFF211A0F),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,AuthGold.copy(alpha=.45f)),modifier=Modifier.fillMaxWidth(), shadowElevation = 5.dp) {
                    Text(createdRecoveryCode,color=AuthGold,fontWeight=FontWeight.Black,fontSize=18.sp,textAlign=TextAlign.Center,modifier=Modifier.padding(13.dp))
                }
            }},
            confirmButton={TextButton(onClick={createdRecoveryCode="";onAuthenticated()}){Text("کد را یادداشت کردم",color=AuthGold)}}
        )
    }
}

@Composable
private fun AuthInput(value:String,onValueChange:(String)->Unit,label:String,icon:androidx.compose.ui.graphics.vector.ImageVector) {
    OutlinedTextField(value=value,onValueChange=onValueChange,modifier=Modifier.fillMaxWidth(),singleLine=true,
        label={Text(label)},leadingIcon={Icon(icon,null)},shape=RoundedCornerShape(14.dp),colors=authFieldColors())
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor=AuthGold, unfocusedBorderColor=Color(0xFF8B6B2B),
    focusedLabelColor=AuthGold, unfocusedLabelColor=AuthMuted,
    cursorColor=AuthGold, focusedTextColor=AuthCream, unfocusedTextColor=AuthCream,
    focusedLeadingIconColor=AuthGold, unfocusedLeadingIconColor=AuthMuted,
    focusedTrailingIconColor=AuthGold, unfocusedTrailingIconColor=AuthMuted
)
