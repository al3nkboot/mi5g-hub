package com.midroid.hub

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.midroid.hub.core.UpdateKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val store by lazy { HubStore(this) }
    private var rows by mutableStateOf<List<AppRow>>(emptyList())
    private var loading by mutableStateOf(true)
    private var autoCheck by mutableStateOf(true)
    private var autoDownload by mutableStateOf(false)
    private var message by mutableStateOf<String?>(null)

    private val notifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val locale = Locale("ar")
        Locale.setDefault(locale)
        autoCheck = store.autoCheck
        autoDownload = store.autoDownload
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF0F6E56), background = Color(0xFFF4F1EA))) {
                HubScreen(
                    rows = rows,
                    loading = loading,
                    message = message,
                    autoCheck = autoCheck,
                    autoDownload = autoDownload,
                    onRefresh = { refresh() },
                    onAutoCheck = { enabled ->
                        autoCheck = enabled
                        store.autoCheck = enabled
                        UpdateSchedule.apply(this, enabled)
                    },
                    onAutoDownload = { enabled ->
                        autoDownload = enabled
                        store.autoDownload = enabled
                    },
                    onInstall = { install(it) },
                    onOpen = { open(it) },
                )
            }
        }
        refresh()
    }

    private fun refresh() {
        loading = true
        message = null
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { HubRepository(this@MainActivity).checkAll() } }
            loading = false
            result.onSuccess { rows = it }.onFailure { message = "تعذر الفحص" }
        }
    }

    private fun install(row: AppRow) {
        val asset = row.asset
        if (asset == null) {
            message = "لا يوجد ملف تثبيت لهذا الإصدار"
            return
        }
        if (Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
            startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            message = "اسمح بتثبيت التطبيقات من المجمع، ثم أعد المحاولة"
            return
        }
        Downloads.enqueue(this, asset, row.app.packageName, row.app.title)
        message = "بدأ تنزيل ${row.app.title}. سيطلب النظام تأكيد التثبيت بعد اكتمال التنزيل."
    }

    private fun open(row: AppRow) {
        val launch = packageManager.getLaunchIntentForPackage(row.app.packageName)
        if (launch == null) message = "لا يمكن فتح ${row.app.title} من هنا" else startActivity(launch)
    }
}

@Composable
private fun HubScreen(
    rows: List<AppRow>,
    loading: Boolean,
    message: String?,
    autoCheck: Boolean,
    autoDownload: Boolean,
    onRefresh: () -> Unit,
    onAutoCheck: (Boolean) -> Unit,
    onAutoDownload: (Boolean) -> Unit,
    onInstall: (AppRow) -> Unit,
    onOpen: (AppRow) -> Unit,
) {
    Scaffold(containerColor = Color(0xFFF4F1EA)) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("مجمع Midroid", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "يجمع تطبيقاتك المنشورة ويبحث عن إصدار أحدث. التنزيل يمكن أن يعمل وحده، والتثبيت يؤكَّد من نافذة أندرويد. لا يُستبدل تطبيق بتوقيع مختلف.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            item {
                SettingRow("فحص تلقائي كل 12 ساعة", autoCheck, onAutoCheck)
                SettingRow("تنزيل التحديث تلقائياً للتطبيقات المثبتة", autoDownload, onAutoDownload)
                Button(onClick = onRefresh, modifier = Modifier.padding(top = 8.dp)) { Text("فحص الآن") }
                if (loading) CircularProgressIndicator(modifier = Modifier.padding(top = 12.dp))
                if (message != null) Text(message, modifier = Modifier.padding(top = 8.dp))
            }
            items(rows, key = { it.app.id }) { row ->
                AppCard(row, onInstall, onOpen)
            }
            item {
                Text(
                    "لا يشمل التطبيقات الخاصة بلا إصدار عام، مثل تذكير الفواتير. مواقيتي 1.x ليست تطبيقاً منفصلاً: نفس الحزمة وإصدار أقدم، لذلك المصدر هو مواقيتي 2.0 فقط.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3D4A45),
                )
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun AppCard(row: AppRow, onInstall: (AppRow) -> Unit, onOpen: (AppRow) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(row.app.title, style = MaterialTheme.typography.titleLarge)
            Text(row.app.summary, style = MaterialTheme.typography.bodyMedium)
            Text(statusText(row), style = MaterialTheme.typography.bodyMedium)
            if (row.error != null) Text(row.error, color = Color(0xFF8A3B2C))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (row.kind) {
                    UpdateKind.UPDATE, UpdateKind.NOT_INSTALLED -> {
                        Button(onClick = { onInstall(row) }, enabled = row.asset != null) {
                            Text(if (row.kind == UpdateKind.UPDATE) "تحديث" else "تثبيت")
                        }
                    }
                    else -> Unit
                }
                if (row.installedVersionCode != null) {
                    OutlinedButton(onClick = { onOpen(row) }) { Text("فتح") }
                }
            }
        }
    }
}

private fun statusText(row: AppRow): String {
    val local = row.installedVersionName?.let { "المثبت $it" } ?: "غير مثبت"
    val remote = row.remote?.tag ?: "—"
    val kind = when (row.kind) {
        UpdateKind.UPDATE -> "يتوفر تحديث"
        UpdateKind.UP_TO_DATE -> "محدّث"
        UpdateKind.NOT_INSTALLED -> "متاح للتثبيت"
        UpdateKind.OLDER_REMOTE -> "الإصدار على GitHub أقدم، لن يُنزَّل"
        null -> "بانتظار الفحص"
    }
    return "$kind · $local · GitHub $remote"
}
