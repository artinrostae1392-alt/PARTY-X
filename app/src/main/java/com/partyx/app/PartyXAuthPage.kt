package com.partyx.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun PartyXAuthPage(onAuthenticated: () -> Unit, connectionMessage: String = "") {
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
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val logoMotion = rememberInfiniteTransition(label = "authLogo")
    val logoScale by logoMotion.animateFloat(initialValue = 1f, targetValue = 1.045f, animationSpec = infiniteRepeatable(animation = tween(1450, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse), label = "logoScale")
    val gold = Color(0xFFFFC928)
    val cream = Color(0xFFFFF5E3)
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF342416), Color(0xFF1B140D), Color(0xFF100B07))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.graphicsLayer { scaleX = logoScale; scaleY = logoScale },
            color = Color(0xFF493018),
            shape = RoundedCornerShape(25.dp),
            border = BorderStroke(1.dp, gold.copy(alpha = .8f)),
            shadowElevation = 14.dp
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription=null, tint=gold, modifier=Modifier.padding(17.dp).size(48.dp))
        }
        Text("PARTY X", color=Color(0xFFFFF2D2), fontSize=38.sp, fontWeight=FontWeight.Black, modifier=Modifier.padding(top = 8.dp))
        Text("به دنیای رقابت‌های گروهی خوش آمدی", color=cream.copy(alpha = .86f), fontSize=13.sp)
        if(connectionMessage.isNotBlank()) {
            Surface(
                modifier=Modifier.fillMaxWidth().padding(top=14.dp),
                color=Color(0xFF3B2A1A), shape=RoundedCornerShape(14.dp),
                border=BorderStroke(1.dp,Color(0xFFB87516).copy(alpha=.7f))
            ) {
                Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(connectionMessage,color=Color(0xFFFFE6BF),fontSize=12.sp)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("ورود","ساخت اکانت").forEach { item ->
                Button(onClick={mode=item;message="";needsTwoFactor=false;password=""}, modifier=Modifier.weight(1f), colors=ButtonDefaults.buttonColors(containerColor=if(mode==item) gold else Color(0xFF3B2A1A),contentColor=if(mode==item) Color.Black else cream)) { Text(item,fontWeight=FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(12.dp))
        if(mode=="ساخت اکانت") OutlinedTextField(displayName,{displayName=it},label={Text("نام نمایشی")},singleLine=true,modifier=Modifier.fillMaxWidth())
        OutlinedTextField(username,{username=it},label={Text("نام کاربری یکتا (انگلیسی)")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=8.dp))
        if(mode=="ساخت اکانت") {
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Checkbox(checked=usePassword,onCheckedChange={usePassword=it})
                Text("تنظیم رمز دومرحله‌ای (اختیاری)",color=cream,fontSize=12.sp)
            }
        }
        if(mode=="ورود") OutlinedTextField(recoveryCode,{recoveryCode=it},label={Text("کد بازیابی")},singleLine=true,modifier=Modifier.fillMaxWidth().padding(top=5.dp))
        if((mode=="ورود" && needsTwoFactor) || (mode=="ساخت اکانت" && usePassword)) OutlinedTextField(password,{password=it},label={Text(if(mode=="ورود") "رمز دو مرحله‌ای" else "رمز عبور (حداقل ۸ کاراکتر)")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth().padding(top=5.dp))
        TextButton(onClick={showServerSettings=!showServerSettings},modifier=Modifier.align(Alignment.End).padding(top=7.dp)) {
            Icon(Icons.Default.Tune,null,tint=gold,modifier=Modifier.size(14.dp))
            Text(if(showServerSettings) "بستن تنظیم اتصال" else "تنظیم اتصال پیشرفته",color=Color(0xFFC5B49B),fontSize=10.sp)
        }
        if(showServerSettings) OutlinedTextField(server,{server=it},label={Text("آدرس سرور")},singleLine=true,modifier=Modifier.fillMaxWidth())
        Button(onClick={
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
                        message="کد بازیابی تأیید شد؛ حالا رمز دو مرحله‌ای را وارد کن."
                    } else message=when(result.optString("error")) {
                        "username_taken" -> "این نام کاربری قبلاً انتخاب شده است."
                        "username_invalid" -> "نام کاربری باید ۳ تا ۲۰ حرف انگلیسی، عدد یا _ باشد."
                        "display_name_invalid" -> "نام نمایشی باید حداقل ۲ حرف باشد."
                        "password_too_short" -> "رمز عبور باید حداقل ۸ کاراکتر باشد."
                        "password_required" -> "این حساب رمز دارد؛ رمز را وارد کن."
                        "wrong_password" -> "رمز عبور اشتباه است."
                        "wrong_recovery_code" -> "کد بازیابی اشتباه است."
                        "wrong_two_factor" -> "رمز دو مرحله‌ای اشتباه است."
                        "account_not_found" -> "حسابی با این نام کاربری پیدا نشد."
                        else -> "خطا: ${result.optString("error")}"
                    }
                } catch(e:Exception) { message=PartyXApi.connectionHint(context) }
                finally { busy=false }
            }
        },enabled=!busy && username.isNotBlank() && (mode=="ورود" || displayName.isNotBlank()) && (mode=="ورود" || !usePassword || password.length>=8) && (mode!="ورود" || recoveryCode.isNotBlank()),modifier=Modifier.fillMaxWidth().padding(top=14.dp),colors=ButtonDefaults.buttonColors(containerColor=gold,contentColor=Color.Black)) {
            Text(if(busy) "در حال اتصال..." else mode,fontWeight=FontWeight.Black)
        }
        if(message.isNotBlank()) Text(message,color=cream,fontSize=12.sp,modifier=Modifier.padding(top=12.dp))
        Text("برای ورود، نام کاربری و کد بازیابی لازم است. اگر رمز دو مرحله‌ای فعال باشد، رمز آن هم پرسیده می‌شود.",color=Color(0xFFC5B49B),fontSize=10.sp,modifier=Modifier.padding(top=18.dp))
    }
    if(createdRecoveryCode.isNotBlank()) {
        AlertDialog(
            onDismissRequest={},
            title={Text("کد بازیابی حساب")},
            text={Column { Text("این کد را در جای امن نگه دار. می‌توانی بعداً آن را در تنظیمات ببینی یا تغییر بدهی."); Spacer(Modifier.height(10.dp)); Text(createdRecoveryCode,fontWeight=FontWeight.Black,color=gold) }},
            confirmButton={ TextButton(onClick={createdRecoveryCode="";onAuthenticated()}) { Text("کد را یادداشت کردم") } }
        )
    }
}