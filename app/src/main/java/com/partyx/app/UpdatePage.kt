package com.partyx.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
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
import java.security.MessageDigest

@Composable
fun UpdatePage(onBack: () -> Unit = {}, mandatory: Boolean = false, initialInfo: JSONObject? = null, lightTheme: Boolean = false) {
    val context = LocalContext.current
    var serverAddress by remember { mutableStateOf(PartyXApi.server(context)) }
    var status by remember { mutableStateOf("نشانی سرور PARTY X را وارد کن.") }
    var updateInfo by remember { mutableStateOf<JSONObject?>(initialInfo) }
    var busy by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadedBytes by remember { mutableLongStateOf(0L) }
    var totalBytes by remember { mutableLongStateOf(-1L) }
    val gold = androidx.compose.ui.graphics.Color(0xFFFFC857)
    val cream = if (lightTheme) androidx.compose.ui.graphics.Color(0xFF302719) else androidx.compose.ui.graphics.Color(0xFFFFF2D4)
    val page = if (lightTheme) androidx.compose.ui.graphics.Color(0xFFFFF9EC) else androidx.compose.ui.graphics.Color(0xFF17130D)
    val panel = if (lightTheme) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFF282116)
    val muted = if (lightTheme) androidx.compose.ui.graphics.Color(0xFF806F54) else androidx.compose.ui.graphics.Color(0xFFC6AD78)

    fun checkForUpdate() {
        if (serverAddress.trim().removeSuffix("/").length < 9) { status = "نشانی سرور معتبر نیست."; return }
        busy = true
        status = "در حال بررسی نسخه..."
        Thread {
            try {
                val endpoint = serverAddress.trim().removeSuffix("/") + "/update/latest.json"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply { connectTimeout=8000; readTimeout=8000 }
                if (connection.responseCode !in 200..299) error("خطای HTTP در دریافت اطلاعات نسخه")
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val manifest = JSONObject(json)
                val code = manifest.optInt("versionCode", 0)
                if (code <= 0 || manifest.optString("versionName").isBlank()) error("اطلاعات نسخه روی سرور ناقص است.")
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
        updateInfo ?: return
        busy = true
        downloadProgress = 0f
        downloadedBytes = 0L
        totalBytes = -1L
        status = "در حال دریافت فایل نصب..."
        Thread {
            try {
                val endpoint = serverAddress.trim().removeSuffix("/") + "/update/latest.apk"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply { connectTimeout=15000; readTimeout=30000 }
                if (connection.responseCode !in 200..299) error("خطای HTTP در دریافت APK")
                val mime = connection.contentType?.substringBefore(";")?.trim()?.lowercase()
                if (mime != null && mime != "application/vnd.android.package-archive" && mime != "application/octet-stream" && mime != "application/zip") error("نوع فایل دریافتی APK نیست.")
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
                if (received < 1024L) error("فایل دریافتی بیش از حد کوچک است.")
                val archive = context.packageManager.getPackageArchiveInfo(apk.absolutePath, 0) ?: error("فایل دانلودشده APK معتبر نیست.")
                if (archive.packageName != context.packageName) error("این فایل متعلق به برنامه PARTY X نیست.")
                val archiveVersion = if (Build.VERSION.SDK_INT >= 28) archive.longVersionCode else archive.versionCode.toLong()
                val expectedVersion = updateInfo?.optInt("versionCode", 0)?.toLong() ?: 0L
                if (archiveVersion != expectedVersion) error("شماره نسخه APK با اطلاعات آپدیت یکسان نیست.")
                val expectedHash = updateInfo?.optString("sha256", "")?.trim()?.lowercase().orEmpty()
                if (expectedHash.isNotBlank()) {
                    val digest = MessageDigest.getInstance("SHA-256")
                    apk.inputStream().use { input ->
                        val buffer = ByteArray(65536)
                        while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) }
                    }
                    val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                    if (!actualHash.equals(expectedHash, ignoreCase = true)) error("هش فایل با مقدار ثبت‌شده در سرور مطابقت ندارد؛ نصب متوقف شد.")
                }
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

    Column(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(if(lightTheme) androidx.compose.ui.graphics.Color(0xFFFFF0C9) else androidx.compose.ui.graphics.Color(0xFF211A0F),page))).padding(horizontal=18.dp, vertical=14.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            Surface(color=if(lightTheme) androidx.compose.ui.graphics.Color(0xFFFFF1D1) else androidx.compose.ui.graphics.Color(0xFF342A18),shape=RoundedCornerShape(16.dp),border=androidx.compose.foundation.BorderStroke(1.dp,gold.copy(alpha=.35f))) { androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.SystemUpdate,null,tint=gold,modifier=Modifier.padding(12.dp).size(25.dp)) }
            Column(Modifier.weight(1f).padding(start=12.dp)) { Text("مرکز به‌روزرسانی",color=cream,fontSize=21.sp,fontWeight=FontWeight.Black); Text("مدیریت نسخه و دریافت امن",color=muted,fontSize=10.sp) }
            if(!mandatory) TextButton(onClick=onBack,enabled=!busy) { Text("بازگشت") }
        }
        Surface(color=panel,shape=RoundedCornerShape(18.dp),border=androidx.compose.foundation.BorderStroke(1.dp,gold.copy(alpha=.25f)),shadowElevation=0.dp) {
            Column(Modifier.padding(17.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) { Text("نسخه نصب‌شده",color=androidx.compose.ui.graphics.Color(0xFFC6AD78),fontSize=11.sp); Spacer(Modifier.weight(1f)); Text("v${BuildConfig.VERSION_NAME}",color=gold,fontSize=15.sp,fontWeight=FontWeight.Black) }
                Text("کد نسخه: ${BuildConfig.VERSION_CODE}",color=cream,fontSize=10.sp)
                if(mandatory) Text("این نسخه از طرف مدیریت سرور اجباری شده است. تا نصب نسخه جدید امکان ورود به بازی وجود ندارد.",color=androidx.compose.ui.graphics.Color(0xFFFF9A83),fontSize=12.sp,fontWeight=FontWeight.Bold)
                else Text("نسخه جدید را بررسی کن؛ در صورت انتشار، جزئیات و دریافت آن همین‌جا نمایش داده می‌شود.",color=cream,fontSize=12.sp)
                OutlinedTextField(value=serverAddress,onValueChange={serverAddress=it},label={Text("نشانی سرور")},placeholder={Text("http://192.168.1.5:8787")},modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(16.dp))
                Button(onClick={PartyXApi.saveServer(context,serverAddress);checkForUpdate()},enabled=!busy,modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(16.dp)) { if(busy) CircularProgressIndicator(modifier=Modifier.size(18.dp),strokeWidth=2.dp) else androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.Search,null); Spacer(Modifier.width(8.dp)); Text("بررسی نسخه جدید",fontWeight=FontWeight.Bold) }
            }
        }
        updateInfo?.let { info ->
            Surface(color=panel,shape=RoundedCornerShape(17.dp),border=androidx.compose.foundation.BorderStroke(1.dp,androidx.compose.ui.graphics.Color(0xFFE0A52E).copy(alpha=.32f))) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text(info.optString("topic").ifBlank { "به‌روزرسانی PARTY X" },color=gold,fontSize=17.sp,fontWeight=FontWeight.Black)
                    Text("نسخه ${info.optString("versionName")}  •  کد ${info.optInt("versionCode")}",color=gold,fontSize=14.sp,fontWeight=FontWeight.Black)
                    Text(info.optString("notes").ifBlank{"توضیحی برای این نسخه ثبت نشده است."},color=cream,fontSize=12.sp)
                    if(info.optInt("versionCode")>BuildConfig.VERSION_CODE) Button(onClick={downloadAndInstall()},enabled=!busy,modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(16.dp)) { Text("دریافت و نصب به‌روزرسانی") }
                    else if(mandatory) Text("نسخه اجباری روی سرور جدیدتر از نسخه نصب‌شده نیست.",color=androidx.compose.ui.graphics.Color(0xFFFF9A83),fontSize=11.sp)
                }
            }
        }
        if(busy || downloadProgress>0f) {
            Surface(color=panel,shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { LinearProgressIndicator(progress={downloadProgress},modifier=Modifier.fillMaxWidth()); Text(if(totalBytes>0) "دانلود: ${(downloadProgress*100).toInt()}٪ • ${downloadedBytes/1024} از ${totalBytes/1024} کیلوبایت" else "دریافت فایل: ${downloadedBytes/1024} کیلوبایت",color=cream,fontSize=11.sp) } }
        }
        if(status.isNotBlank()) Surface(color=if(lightTheme) androidx.compose.ui.graphics.Color(0xFFE6F0F5) else androidx.compose.ui.graphics.Color(0xFF342A18),shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()) { Text(status,color=cream,fontSize=11.sp,modifier=Modifier.padding(13.dp)) }
        Text("نصب نهایی نیازمند تأیید اندروید است و فقط با امضای سازگار با نسخه فعلی انجام می‌شود.",color=muted,fontSize=10.sp)
    }
}
