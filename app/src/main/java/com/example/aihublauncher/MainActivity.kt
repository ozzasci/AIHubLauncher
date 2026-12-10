package com.example.aihublauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val isSystem: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BackHandler(enabled = true) {}
            LauncherHomeScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("AIHubPrefs", Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var pinnedPackages by remember {
        mutableStateOf(prefs.getStringSet("pinned_apps", emptySet()) ?: emptySet())
    }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var selectedModel by remember { mutableStateOf(prefs.getString("gemini_model", "gemini-2.5-flash") ?: "gemini-2.5-flash") }

    var showAppDrawer by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var chatInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage(
                "✨ AI Hub Launcher Hazır!\n'Tüm Uygulamalar' butonundan favori uygulamalarını sabitleyebilir, ⚙️ simgesinden API anahtarını girerek benimle sohbet edebilirsin.",
                isUser = false,
                isSystem = true
            )
        )
    }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        allApps = loadInstalledApps(context)
    }

    val pinnedApps = remember(allApps, pinnedPackages) {
        allApps.filter { pinnedPackages.contains(it.packageName) }
    }

    fun launchApp(packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            context.startActivity(launchIntent)
        } else {
            Toast.makeText(context, "Uygulama açılamadı", Toast.LENGTH_SHORT).show()
        }
    }

    fun togglePinApp(packageName: String) {
        val updated = pinnedPackages.toMutableSet()
        if (updated.contains(packageName)) {
            updated.remove(packageName)
        } else {
            updated.add(packageName)
        }
        pinnedPackages = updated
        prefs.edit().putStringSet("pinned_apps", updated).apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF090D16), Color(0xFF111827), Color(0xFF090D16))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val currentTime = remember { SimpleDateFormat("HH:mm", Locale("tr")).format(Date()) }
            val currentDate = remember { SimpleDateFormat("d MMMM EEEE", Locale("tr")).format(Date()) }

            Column {
                Text(currentTime, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(currentDate, color = Color(0xFF94A3B8), fontSize = 13.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { showAppDrawer = true },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Apps, contentDescription = "Tüm Uygulamalar", tint = Color(0xFF60A5FA))
                }
                IconButton(
                    onClick = {
                        chatMessages.clear()
                        chatMessages.add(ChatMessage("🧹 Sohbet temizlendi.", isUser = false, isSystem = true))
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Temizle", tint = Color(0xFF94A3B8))
                }
                IconButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color.White)
                }
            }
        }

        HorizontalDivider(color = Color(0xFF1E293B))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x66111827))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SABTLENEN UYGULAMALAR (${pinnedApps.size})",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "+ Uygulama Seç",
                    color = Color(0xFF60A5FA),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showAppDrawer = true }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (pinnedApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp))
                        .clickable { showAppDrawer = true }
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF60A5FA))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Telefondan uygulama seçip buraya sabitle", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.heightIn(max = 190.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(pinnedApps) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { launchApp(app.packageName) },
                                    onLongClick = {
                                        togglePinApp(app.packageName)
                                        Toast.makeText(context, "${app.label} sabitlemeden çıkarıldı", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                .padding(4.dp)
                        ) {
                            Image(
                                painter = rememberDrawablePainter(drawable = app.icon),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = app.label,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFF1E293B))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(chatMessages) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = when {
                        msg.isSystem -> Alignment.Center
                        msg.isUser -> Alignment.CenterEnd
                        else -> Alignment.CenterStart
                    }
                ) {
                    Surface(
                        color = when {
                            msg.isSystem -> Color(0x263B82F6)
                            msg.isUser -> Color(0xFF2563EB)
                            else -> Color(0xFF1E293B)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isSystem) Color(0xFF93C5FD) else Color.White,
                            fontSize = if (msg.isSystem) 12.sp else 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            if (isLoading) {
                item {
                    Text("Gemini yanıt yazıyor...", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090D16))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Gemini'ye sor veya 'WhatsApp'ı aç' yaz...", color = Color(0xFF64748B), fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF111827),
                    unfocusedContainerColor = Color(0xFF111827),
                    focusedBorderColor = Color(0xFF3B82F6),
                    unfocusedBorderColor = Color(0xFF1E293B)
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val query = chatInput.trim()
                    if (query.isEmpty()) return@IconButton
                    chatInput = ""
                    chatMessages.add(ChatMessage(query, isUser = true))

                    val lower = query.lowercase(Locale("tr"))
                    val matchedApp = if (lower.contains("aç") || lower.contains("başlat")) {
                        allApps.find { lower.contains(it.label.lowercase(Locale("tr"))) }
                    } else null

                    if (matchedApp != null) {
                        chatMessages.add(ChatMessage("🚀 ${matchedApp.label} başlatılıyor...", isUser = false))
                        launchApp(matchedApp.packageName)
                    } else if (apiKey.isBlank()) {
                        chatMessages.add(ChatMessage("⚠️ Önce sağ üstteki ⚙️ simgesinden Gemini API anahtarını girmelisin.", isUser = false, isSystem = true))
                        showSettingsDialog = true
                    } else {
                        isLoading = true
                        coroutineScope.launch {
                            val reply = callGeminiApi(apiKey, selectedModel, query)
                            isLoading = false
                            chatMessages.add(ChatMessage(reply, isUser = false))
                            listState.animateScrollToItem(chatMessages.size - 1)
                        }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B82F6))
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder", tint = Color.White)
            }
        }
    }

    if (showAppDrawer) {
        ModalBottomSheet(
            onDismissRequest = {
                showAppDrawer = false
                searchQuery = ""
            },
            containerColor = Color(0xFF111827)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.85f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    "Telefondaki Uygulamalar (${allApps.size})",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Ana ekrana sabitlemek için ★ simgesine, açmak için uygulamaya dokun.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Uygulama ara...", color = Color(0xFF64748B)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF3B82F6),
                        unfocusedBorderColor = Color(0xFF334155)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                val filteredApps = remember(allApps, searchQuery) {
                    if (searchQuery.isBlank()) allApps
                    else allApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredApps) { app ->
                        val isPinned = pinnedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E293B))
                                .clickable {
                                    showAppDrawer = false
                                    launchApp(app.packageName)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = rememberDrawablePainter(drawable = app.icon),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = app.label,
                                color = Color.White,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { togglePinApp(app.packageName) }) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Sabitle",
                                    tint = if (isPinned) Color(0xFFFACC15) else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        var tempKey by remember { mutableStateOf(apiKey) }
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = Color(0xFF111827),
            title = { Text("⚙️ Gemini API Ayarları", color = Color.White) },
            text = {
                Column {
                    Text(
                        "Google AI Studio'dan aldığın ücretsiz API anahtarını gir:",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text("API Anahtarı (AIzaSy...)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim()
                    prefs.edit().putString("gemini_api_key", apiKey).apply()
                    showSettingsDialog = false
                    Toast.makeText(context, "API Anahtarı Kaydedildi", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("ptal", color = Color(0xFF94A3B8))
                }
            }
        )
    }
}

suspend fun loadInstalledApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
    val myPackage = context.packageName

    resolveInfos
        .filter { it.activityInfo.packageName != myPackage }
        .map {
            AppInfo(
                label = it.loadLabel(pm).toString(),
                packageName = it.activityInfo.packageName,
                icon = it.loadIcon(pm)
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale("tr")) }
}

suspend fun callGeminiApi(apiKey: String, model: String, prompt: String): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        val requestBody = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", "Sen kullanıcının Android telefonundaki kişisel başlatıcı asistanısın. Kısa, net ve Türkçe cevap ver.")))
            })
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }))
        }

        conn.outputStream.use { os ->
            os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
        }

        val responseCode = conn.responseCode
        val stream = if (responseCode in 200..299) conn.inputStream else conn.errorStream
        val responseText = stream.bufferedReader().use { it.readText() }
        val json = JSONObject(responseText)

        if (responseCode !in 200..299) {
            val errorMsg = json.optJSONObject("error")?.optString("message") ?: "Bilinmeyen API hatası"
            return@withContext "❌ Hata ($responseCode): $errorMsg"
        }

        json.getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
    } catch (e: Exception) {
        "❌ Bağlantı hatası: ${e.localizedMessage}"
    }
}
