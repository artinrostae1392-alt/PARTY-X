package com.partyx.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun UpdatePage(onBack: () -> Unit = {}, mandatory: Boolean = false, initialInfo: JSONObject? = null) {
    val context = LocalContext.current
    var serverAddress by remember { mutableStateOf(PartyXApi.server(context)) }
    var status by remember { mutableStateOf("نشانی سرور PARTY X را وارد کن.") }
    var updateInfo by remember { mutableStateOf<JSONObject?>(initialInfo) }
    var busy by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadedBytes by remember { mutableLongStateOf(0L) }
    var totalBytes by remember { mutableLongStateOf(-1L) }
    val gold = androidx.compose.ui.graphics.Color(0xFFFFC400)
    val cream = androidx.compose.ui.graphics.Color(0xFFFFF2D2)

    fun checkForUpdate() {
        if (serverAddress.trim().removeSuffix("/").length < 9) { status = "نشانی سرور معتبر نیست."; return }
        busy = true
        status = "در حال بررسی نسخه..."
        Thread {
            try {
                val endpoint = serverAddress.trim().removeSuffix("/") + "/update/latest.json"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply { connectTimeout=8000; readTimeout=8000 }
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val manifest = JSONObject(json)
                val code = manifest.optInt("versionCode", 0)
                android.os.Handler(context.mainLooper).post {
                    updateInfo = manifest
                    busy = false
                    status = if (code > BuildConfig.VERSION_CODE) "نسخه جدید ${manifest.optString("versionName")} موجود است." else "برنامه به‌روز است یا نسخه منتشرشده جدیدتر نیست."
                }
            } catch (e: Exception) {
                android.os.Handler(context.mainLooper).post { busy=false; status="بررسی آپدیت ناموفق بود: ${e.message ?: "خطای اتصال"}" }
            }
        }.start()
    }

    fun downloadAndInstall() {
        val manifest = updateInfo ?: return
        busy = true
        downloadProgress = 0f
        downloadedBytes = 0L
        totalBytes = -1L
        status = "در حال دریافت فایل نصب..."
        Thread {
            try {
                val endpoint = serverAddress.trim().removeSuffix("/") + "/update/latest.apk"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply { connectTimeout=15000; readTimeout=30000 }
                val apk = File(context.cacheDir, "party-x-update.apk")
                val expected = connection.contentLengthLong
                android.os.Handler(context.mainLooper).post { totalBytes = expected }
                var received = 0L
                connection.inputStream.use { input -> apk.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        received += count
                        val snapshot = received
                        android.os.Handler(context.mainLooper).post {
                            downloadedBytes = snapshot
                            if (expected > 0) downloadProgress = (snapshot.toFloat() / expected).coerceIn(0f, 1f)
                        }
                    }
                } }
                if (expected > 0 && received != expected) error("دانلود ناقص بود؛ دوباره تلاش کن.")
                android.os.Handler(context.mainLooper).post { downloadProgress = 1f; downloadedBytes = received }
                connection.disconnect()
                android.os.Handler(context.mainLooper).post {
                    try {
                        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apk)
                        if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
                            status = "اجازه نصب برنامه از این منبع را فعال کن و دوباره دریافت را بزن."
                            val settings = Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(settings)
                            busy = false
                        } else {
                            val install = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(install)
                            status = "فایل دریافت شد؛ تأیید نصب را در اندروید انجام بده."
                            busy = false
                        }
                    } catch (e: Exception) { busy=false; status="باز کردن نصب‌کننده ناموفق بود: ${e.message}" }
                }
            } catch (e: Exception) {
                android.os.Handler(context.mainLooper).post { busy=false; status="دریافت فایل ناموفق بود: ${e.message ?: "خطای اتصال"}" }
            }
        }.start()
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("به‌روزرسانی PARTY X", color=gold, fontSize=23.sp, fontWeight=FontWeight.Bold)
        Text("نسخه نصب‌شده: ${BuildConfig.VERSION_NAME}  •  کد ${BuildConfig.VERSION_CODE}",color=cream,fontSize=11.sp)
        if(!mandatory) OutlinedButton(onClick=onBack,modifier=Modifier.fillMaxWidth(),enabled=!busy) { Text("بعداً") }
        if(mandatory) {
            Text("این نسخه از طرف مدیریت سرور اجباری شده است. تا نصب نسخه جدید امکان ورود به بازی وجود ندارد.",color=androidx.compose.ui.graphics.Color(0xFFFF9A83),fontSize=13.sp,fontWeight=FontWeight.Bold)
        } else {
            Text("این به‌روزرسانی اختیاری است؛ می‌توانی اکنون دانلود کنی یا با انتخاب «بعداً» وارد بازی شوی.", color=cream, fontSize=12.sp)
        }
        OutlinedTextField(value=serverAddress,onValueChange={serverAddress=it},label={Text("نشانی سرور، مثلاً http://192.168.1.5:8787")},modifier=Modifier.fillMaxWidth(),singleLine=true)
        Button(onClick={ PartyXApi.saveServer(context,serverAddress); checkForUpdate() },enabled=!busy,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp)) { Text("بررسی نسخه جدید") }
        updateInfo?.let { info ->
            Text("نسخه: ${info.optString("versionName")}  •  کد: ${info.optInt("versionCode")}",color=gold)
            Text(info.optString("notes"),color=cream,fontSize=13.sp)
            if(info.optInt("versionCode") > BuildConfig.VERSION_CODE) {
                Button(onClick={downloadAndInstall()},enabled=!busy,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=gold,contentColor=androidx.compose.ui.graphics.Color(0xFF160D05))) { Text("دریافت و نصب آپدیت") }
            } else if(mandatory) {
                Text("نسخه اجباری روی سرور پیدا شد، اما شماره نسخه آن از نسخه نصب‌شده بالاتر نیست. با مدیر سرور تماس بگیر.",color=androidx.compose.ui.graphics.Color(0xFFFF9A83),fontSize=12.sp)
            }
        }
        if(busy || downloadProgress > 0f) {
            LinearProgressIndicator(progress={ downloadProgress }, modifier=Modifier.fillMaxWidth())
            Text(if(totalBytes > 0) "دانلود: ${(downloadProgress * 100).toInt()}٪  •  ${downloadedBytes / 1024} از ${totalBytes / 1024} کیلوبایت" else "دریافت فایل: ${downloadedBytes / 1024} کیلوبایت",color=cream,fontSize=12.sp)
        }
        Text(status,color=cream,fontSize=12.sp)
        Text("نصب نهایی نیازمند تأیید کاربر در اندروید است. آپدیت فقط با APK دارای همان امضای نسخه نصب‌شده انجام می‌شود.",color=cream.copy(alpha=.65f),fontSize=11.sp)
    }
}
