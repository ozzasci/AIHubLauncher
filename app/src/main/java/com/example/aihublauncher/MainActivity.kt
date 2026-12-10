package com.example.aihublauncher

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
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
import androidx.core.content.ContextCompat
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

data class WebShortcut(
    val id: String,
    val title: String,
    val emoji: String,
    val url: String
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

    // Text-To-Speech (Sesli Okuma) Kurulumu
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("tr", "TR")
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    // Durum Değişkenleri
    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var pinnedPackages by remember {
        mutableStateOf(prefs.getStringSet("pinned_apps", emptySet()) ?: emptySet())
    }
    var webShortcuts by remember {
        mutableStateOf(loadWebShortcuts(prefs))
    }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var selectedModel by remember { mutableStateOf(prefs.getString("gemini_model", "gemini-2.5-flash") ?: "gemini-2.5-flash") }
    var autoSpeak by remember { mutableStateOf(prefs.getBoolean("auto_speak", false)) }

    var showAppDrawer by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAddWebDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var chatInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val chatMessages = remember {
        mutableStateListOf<ChatMessage>().apply {
            val saved = loadChatHistory(prefs)
            if (saved.isNotEmpty()) {
                addAll(saved)
            } else {
                add(
                    ChatMessage(
                        "✨ AI Hub v2 Hazır!\n• Uygulamalar veya 🌐 web kısayolları ekleyebilirsin\n• Mikrofonla konuşabilir, yanıtları sesli dinleyebilirsin\n• Sohbet geçmişin otomatik kaydedilir.",
                        isUser = false,
                        isSystem = true
                    )
                )
            }
        }
    }
    val listState = rememberLazyListState()

    // Canlı Saat & Pil Bilgisi
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var batteryLevel by remember { mutableIntStateOf(100) }

    LaunchedEffect(Unit) {
        allApps = loadInstalledApps(context)
        while (true) {
            val now = Date()
            currentTime = SimpleDateFormat("HH:mm", Locale("tr")).format(now)
            currentDate = SimpleDateFormat("d MMMM EEEE", Locale("tr")).format(now)
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            batteryLevel = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            delay(15000)
        }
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

    fun openWebUrl(url: String) {
        try {
            val fixedUrl = if (!url.contains("://")) "https://$url" else url
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fixedUrl))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
        }
    }

    fun togglePinApp(packageName: String) {
        val updated = pinnedPackages.toMutableSet()
        if (updated.contains(packageName)) updated.remove(packageName) else updated.add(packageName)
        pinnedPackages = updated
        prefs.edit().putStringSet("pinned_apps", updated).apply()
    }

    fun saveWebShortcutList(list: List<WebShortcut>) {
        webShortcuts = list
        saveWebShortcuts(prefs, list)
    }

    fun addMessageAndSave(msg: ChatMessage) {
        chatMessages.add(msg)
        saveChatHistory(prefs, chatMessages)
    }

    // Mesaj veya Sesli Komut İşleyici
    fun handleUserQuery(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return

        addMessageAndSave(ChatMessage(query, isUser = true))

        val lower = query.lowercase(Locale("tr"))
        val isOpenCommand = lower.contains("aç") || lower.contains("başlat") || lower.contains("gir")

        // 1. Önce Web Kısayollarında Ara
        val matchedWeb = if (isOpenCommand) {
            webShortcuts.find { lower.contains(it.title.lowercase(Locale("tr"))) }
        } else null

        if (matchedWeb != null) {
            addMessageAndSave(ChatMessage("🌐 ${matchedWeb.title} açılıyor...", isUser = false))
            openWebUrl(matchedWeb.url)
            return
        }

        // 2. Yüklü Uygulamalarda Ara
        val matchedApp = if (isOpenCommand) {
            allApps.find { lower.contains(it.label.lowercase(Locale("tr"))) }
        } else null

        if (matchedApp != null) {
            addMessageAndSave(ChatMessage("🚀 ${matchedApp.label} başlatılıyor...", isUser = false))
            launchApp(matchedApp.packageName)
            return
        }

        // 3. Gemini API'ye Sor (Sohbet geçmişiyle birlikte)
        if (apiKey.isBlank()) {
            addMessageAndSave(ChatMessage("⚠️ Önce sağ üstteki ⚙️ simgesinden Gemini API anahtarını girmelisin.", isUser = false, isSystem = true))
            showSettingsDialog = true
            return
        }

        isLoading = true
        coroutineScope.launch {
            val reply = callGeminiApiWithHistory(apiKey, selectedModel, chatMessages.toList())
            isLoading = false
            addMessageAndSave(ChatMessage(reply, isUser = false))
            if (autoSpeak) {
                tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, null)
            }
            if (chatMessages.isNotEmpty()) {
                listState.animateScrollToItem(chatMessages.size - 1)
            }
        }
    }

    // Ses Tanıma (Speech-to-Text) Başlatıcısı
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                handleUserQuery(spokenText)
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Dinliyorum...")
            }
            speechLauncher.launch(intent)
        } else {
            Toast.makeText(context, "Sesli komut için mikrofon izni gerekli", Toast.LENGTH_SHORT).show()
        }
    }

    fun startVoiceInput() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Dinliyorum...")
            }
            try {
                speechLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Cihazda ses tanıma servisi bulunamadı", Toast.LENGTH_SHORT).show()
            }
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // ANA EKRAN ARAYÜZÜ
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
        // 1. ÜST BAR (Saat, Tarih, Pil ve Butonlar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(currentTime, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = if (batteryLevel > 20) Color(0xFF4ADE80) else Color(0xFFF87171),
                                modifier = Modifier.size(14.dp)
                            )
                            Text("%$batteryLevel", color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(currentDate, color = Color(0xFF94A3B8), fontSize = 12.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = { showAddWebDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Language, contentDescription = "Web Kısayolu Ekle", tint = Color(0xFF38BDF8))
                }
                IconButton(
                    onClick = { showAppDrawer = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Apps, contentDescription = "Tüm Uygulamalar", tint = Color(0xFF60A5FA))
                }
                IconButton(
                    onClick = {
                        tts?.stop()
                        chatMessages.clear()
                        addMessageAndSave(ChatMessage("🧹 Sohbet geçmişi temizlendi.", isUser = false, isSystem = true))
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Temizle", tint = Color(0xFF94A3B8))
                }
                IconButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color.White)
                }
            }
        }

        HorizontalDivider(color = Color(0xFF1E293B))

        // 2. SABİTLENMİŞ UYGULAMALAR VE WEB KISAYOLLARI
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
                    "SABİTLENENLER (${pinnedApps.size + webShortcuts.size})",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "+ Web",
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { showAddWebDialog = true }
                    )
                    Text(
                        "+ Uygulama",
                        color = Color(0xFF60A5FA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { showAppDrawer = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (pinnedApps.isEmpty() && webShortcuts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp))
                        .clickable { showAppDrawer = true }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF60A5FA))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Uygulama veya web kısayolu sabitle", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.heightIn(max = 195.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Önce Sabitlenmiş Uygulamalar
                    items(pinnedApps, key = { it.packageName }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { launchApp(app.packageName) },
                                    onLongClick = {
                                        togglePinApp(app.packageName)
                                        Toast.makeText(context, "${app.label} kaldırıldı", Toast.LENGTH_SHORT).show()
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

                    // Ardından Özel Web Kısayolları
                    items(webShortcuts, key = { it.id }) { web ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { openWebUrl(web.url) },
                                    onLongClick = {
                                        saveWebShortcutList(webShortcuts.filterNot { it.id == web.id })
                                        Toast.makeText(context, "${web.title} kısayolu silindi", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1E293B))
                                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(web.emoji, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = web.title,
                                color = Color(0xFFBAE6FD),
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

        // 3. GEMINI SOHBET GEÇMİŞİ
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
                        modifier = Modifier.widthIn(max = 315.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = msg.text,
                                color = if (msg.isSystem) Color(0xFF93C5FD) else Color.White,
                                fontSize = if (msg.isSystem) 12.sp else 14.sp
                            )
                            if (!msg.isUser && !msg.isSystem) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Sesli Dinle",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable {
                                                tts?.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, null)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item {
                    Text("Gemini düşünüyor...", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
            }
        }

        // 4. MESAJ VE SESLİ KOMUT ÇUBUĞU
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090D16))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { startVoiceInput() },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B))
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Sesli Komut", tint = Color(0xFF38BDF8))
            }
            Spacer(modifier = Modifier.width(6.dp))
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Sor veya uygulama adı söyle...", color = Color(0xFF64748B), fontSize = 13.sp) },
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
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = {
                    val q = chatInput
                    chatInput = ""
                    handleUserQuery(q)
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B82F6))
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder", tint = Color.White)
            }
        }
    }

    // 5. TÜM UYGULAMALAR ÇEKMECESİ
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

    // 6. ÖZEL WEB KISAYOLU EKLEME PENCERESİ
    if (showAddWebDialog) {
        var title by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("🌐") }
        var url by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddWebDialog = false },
            containerColor = Color(0xFF111827),
            title = { Text("🌐 Web Kısayolu Ekle", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Kısayol Adı (Örn: Sınavım)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { if (it.length <= 4) emoji = it },
                        label = { Text("Emoji İkonu (Örn: 📚, 🚀)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Web Adresi (https://...)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && url.isNotBlank()) {
                        val newShortcut = WebShortcut(
                            id = UUID.randomUUID().toString(),
                            title = title.trim(),
                            emoji = emoji.ifBlank { "🌐" },
                            url = url.trim()
                        )
                        saveWebShortcutList(webShortcuts + newShortcut)
                        showAddWebDialog = false
                        Toast.makeText(context, "${newShortcut.title} eklendi", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Ekle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWebDialog = false }) {
                    Text("İptal", color = Color(0xFF94A3B8))
                }
            }
        )
    }

    // 7. AYARLAR PENCERESİ (API Anahtarı & Otomatik Sesli Okuma)
    if (showSettingsDialog) {
        var tempKey by remember { mutableStateOf(apiKey) }
        var tempAutoSpeak by remember { mutableStateOf(autoSpeak) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = Color(0xFF111827),
            title = { Text("⚙️ AI Hub Ayarları", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text("Gemini API Anahtarı") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Yanıtları Otomatik Sesli Oku", color = Color.White, fontSize = 14.sp)
                        Switch(
                            checked = tempAutoSpeak,
                            onCheckedChange = { tempAutoSpeak = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim()
                    autoSpeak = tempAutoSpeak
                    prefs.edit()
                        .putString("gemini_api_key", apiKey)
                        .putBoolean("auto_speak", autoSpeak)
                        .apply()
                    showSettingsDialog = false
                    Toast.makeText(context, "Ayarlar Kaydedildi", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("İptal", color = Color(0xFF94A3B8))
                }
            }
        )
    }
}

// YARDIMCI FONKSİYONLAR (Kalıcı Kayıt & Gemini API)

fun saveWebShortcuts(prefs: android.content.SharedPreferences, list: List<WebShortcut>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("id", it.id)
            put("title", it.title)
            put("emoji", it.emoji)
            put("url", it.url)
        })
    }
    prefs.edit().putString("web_shortcuts_json", arr.toString()).apply()
}

fun loadWebShortcuts(prefs: android.content.SharedPreferences): List<WebShortcut> {
    val raw = prefs.getString("web_shortcuts_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            WebShortcut(
                id = obj.getString("id"),
                title = obj.getString("title"),
                emoji = obj.getString("emoji"),
                url = obj.getString("url")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}

fun saveChatHistory(prefs: android.content.SharedPreferences, messages: List<ChatMessage>) {
    val arr = JSONArray()
    messages.takeLast(30).forEach {
        arr.put(JSONObject().apply {
            put("text", it.text)
            put("isUser", it.isUser)
            put("isSystem", it.isSystem)
        })
    }
    prefs.edit().putString("chat_history_json", arr.toString()).apply()
}

fun loadChatHistory(prefs: android.content.SharedPreferences): List<ChatMessage> {
    val raw = prefs.getString("chat_history_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            ChatMessage(
                text = obj.getString("text"),
                isUser = obj.getBoolean("isUser"),
                isSystem = obj.optBoolean("isSystem", false)
            )
        }
    } catch (e: Exception) {
        emptyList()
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

suspend fun callGeminiApiWithHistory(apiKey: String, model: String, history: List<ChatMessage>): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        val contentsArray = JSONArray()
        history.filter { !it.isSystem }.takeLast(12).forEach { msg ->
            contentsArray.put(JSONObject().apply {
                put("role", if (msg.isUser) "user" else "model")
                put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
            })
        }

        val requestBody = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", "Sen kullanıcının Android telefonundaki kişisel başlatıcı asistanısın. Kısa, net, samimi ve Türkçe cevap ver.")))
            })
            put("contents", contentsArray)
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
