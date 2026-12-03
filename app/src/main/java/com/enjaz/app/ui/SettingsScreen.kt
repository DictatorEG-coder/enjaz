package com.enjaz.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enjaz.app.R
import com.enjaz.app.data.*
import com.enjaz.app.theme.*

fun openUrl(ctx: Context, url: String): Boolean = try {
    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (e: Exception) { false }

@Composable
fun SettingsScreen(
    settings: AppSettings, usage: UsageHelper,
    onFavorites: () -> Unit, onMonitor: () -> Unit, onNotifs: () -> Unit,
    onCheckUpdates: ((String) -> Unit) -> Unit
) {
    val ctx = LocalContext.current
    var msg by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        ScreenTitle(EIcons.Settings, "الإعدادات")
        msg?.let { Text(it, color = Gold, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(12.dp))

        // عن التطبيق
        Panel(null, "") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.enjaz_logo), "شعار إنجاز",
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("إنجاز | ENJAZ", color = Gold, fontSize = 20.sp, fontFamily = FontFamily.Serif)
                    Text("الإصدار 0.5.0", color = TextSoft.copy(alpha = 0.7f), fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Panel({ Icon(EIcons.Plan, null, tint = Gold, modifier = Modifier.size(20.dp)) }, "التحديثات") {
            Text("تحقق من توفر إصدار أحدث من إنجاز.", color = TextSoft, fontSize = 14.sp)
            Button(onClick = { onCheckUpdates { msg = it } },
                colors = ButtonDefaults.buttonColors(containerColor = Crimson, contentColor = Gold),
                modifier = Modifier.fillMaxWidth()) {
                Text("التحقق من وجود تحديثات")
            }
        }
        Spacer(Modifier.height(10.dp))

        Panel({ Icon(EIcons.Quote, null, tint = Gold, modifier = Modifier.size(20.dp)) }, "نبرة إنجاز") {
            Row {
                Mode.values().forEach { m ->
                    FilterChip(selected = settings.mode == m, onClick = { settings.updateMode(m) },
                        label = { Text(m.label) }, modifier = Modifier.padding(end = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        NavRow({ Icon(EIcons.Bell, null, tint = Gold) }, "الإشعارات التلقائية",
            if (settings.notifEnabled) "مفعّلة" else "متوقفة", onNotifs)
        Spacer(Modifier.height(8.dp))
        NavRow({ PhoneWarnIcon() }, "مراقبة التطبيقات",
            if (settings.monitoringEnabled) "مفعّلة" else "متوقفة", onMonitor)
        Spacer(Modifier.height(8.dp))
        NavRow({ Icon(EIcons.Quote, null, tint = Gold) }, "الحكم المحفوظة", "", onFavorites)
        Spacer(Modifier.height(10.dp))

        Spacer(Modifier.height(24.dp))
    }


}

@Composable
private fun NavRow(icon: @Composable () -> Unit, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(color = Surface1, shape = RoundedCornerShape(14.dp), modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            icon()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextSoft, fontSize = 16.sp)
                if (subtitle.isNotEmpty()) Text(subtitle, color = Gold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun Panel(icon: (@Composable () -> Unit)?, title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Surface1, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            if (icon != null) { SectionHeader(icon, title); Spacer(Modifier.height(6.dp)) }
            content()
        }
    }
}
