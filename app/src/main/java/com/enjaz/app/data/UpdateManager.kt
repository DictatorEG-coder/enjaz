package com.enjaz.app.data

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import org.json.JSONObject

object UpdateManager {
    private const val MANIFEST_URL = "https://raw.githubusercontent.com/DictatorEG-coder/Dictator-Updates/main/apps/enjaz/stable.json"
    private const val MAX_APK_BYTES = 150L * 1024L * 1024L
    private val main = Handler(Looper.getMainLooper())

    fun check(activity: Activity, report: (String) -> Unit) {
        Thread {
            try {
                val manifest = JSONObject(readUrl(MANIFEST_URL, 1024 * 1024))
                if (manifest.optString("appId") != "enjaz" || manifest.optString("packageName") != activity.packageName) {
                    throw IllegalStateException("ملف التحديثات لا يخص هذا التطبيق.")
                }
                if (!manifest.optBoolean("published", false)) {
                    show(report, "لا يوجد تحديث مستقر منشور حاليًا.")
                    return@Thread
                }
                val latest = manifest.optInt("versionCode", 0)
                val current = activity.packageManager.getPackageInfo(activity.packageName, 0).versionCode
                if (latest <= current) {
                    show(report, "أنت تستخدم أحدث إصدار.")
                    return@Thread
                }
                show(report, "يتوفر إصدار أحدث. جارٍ تنزيله والتحقق من سلامته…")
                val apk = manifest.getJSONObject("apk")
                val url = apk.getString("url")
                val expected = apk.getString("sha256").lowercase()
                require(url.startsWith("https://") && expected.matches(Regex("[a-f0-9]{64}"))) {
                    "بيانات رابط أو بصمة التحديث غير صالحة."
                }
                val file = download(url, expected, apk.optLong("sizeBytes", -1L), activity)
                val archive = activity.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
                    ?: throw IllegalStateException("ملف APK الذي تم تنزيله غير صالح.")
                if (archive.packageName != activity.packageName || archive.versionCode != latest) {
                    file.delete()
                    throw IllegalStateException("هوية التطبيق أو رقم الإصدار داخل APK لا يطابق ملف التحديث.")
                }
                main.post {
                    try {
                        val uri = FileProvider.getUriForFile(activity, activity.packageName + ".updates", file)
                        if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) {
                            activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + activity.packageName)))
                            report("تم تنزيل التحديث والتحقق منه. اسمح بتثبيت التطبيقات لهذا التطبيق ثم اضغط التحقق مرة أخرى.")
                            return@post
                        }
                        val install = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        activity.startActivity(install)
                        report("تم التحقق من ملف التحديث. أكمل التثبيت من نافذة Android.")
                    } catch (e: Exception) {
                        report("تعذر فتح مثبت التحديث: " + (e.message ?: "خطأ غير معروف"))
                    }
                }
            } catch (e: Exception) {
                show(report, "تعذر التحقق من التحديثات: " + (e.message ?: "تحقق من اتصال الإنترنت."))
            }
        }.start()
    }

    private fun readUrl(address: String, maxBytes: Int): String {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            requestMethod = "GET"
            instanceFollowRedirects = true
        }
        try {
            if (connection.responseCode !in 200..299) throw IllegalStateException("خادم التحديثات أعاد خطأ HTTP " + connection.responseCode)
            val bytes = connection.inputStream.use { it.readBytesLimited(maxBytes) }
            return bytes.toString(Charsets.UTF_8)
        } finally { connection.disconnect() }
    }

    private fun java.io.InputStream.readBytesLimited(limit: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = read(buffer)
            if (count < 0) break
            if (output.size() + count > limit) throw IllegalStateException("ملف بيانات التحديث أكبر من الحد المسموح.")
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun download(address: String, expectedHash: String, expectedSize: Long, activity: Activity): File {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20000
            readTimeout = 30000
            requestMethod = "GET"
            instanceFollowRedirects = true
        }
        val target = File(activity.cacheDir, "enjaz-update.apk")
        val temporary = File(activity.cacheDir, "enjaz-update.apk.part")
        try {
            if (connection.responseCode !in 200..299) throw IllegalStateException("فشل تنزيل التحديث (HTTP " + connection.responseCode + ").")
            val length = connection.contentLengthLong
            if (length > MAX_APK_BYTES || expectedSize > MAX_APK_BYTES) throw IllegalStateException("حجم ملف التحديث يتجاوز الحد الآمن.")
            var total = 0L
            val digest = MessageDigest.getInstance("SHA-256")
            connection.inputStream.use { input ->
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_APK_BYTES || (expectedSize > 0 && total > expectedSize)) throw IllegalStateException("حجم ملف التحديث غير مطابق للبيانات المنشورة.")
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                }
            }
            if (expectedSize > 0 && total != expectedSize) throw IllegalStateException("اكتمل التنزيل بحجم غير صحيح.")
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (actual != expectedHash) throw IllegalStateException("فشل التحقق من سلامة ملف APK؛ تم رفض التثبيت.")
            if (!temporary.renameTo(target)) throw IllegalStateException("تعذر تجهيز ملف التثبيت.")
            return target
        } catch (e: Exception) {
            temporary.delete()
            throw e
        } finally { connection.disconnect() }
    }

    private fun show(report: (String) -> Unit, message: String) {
        main.post { report(message) }
    }
}
