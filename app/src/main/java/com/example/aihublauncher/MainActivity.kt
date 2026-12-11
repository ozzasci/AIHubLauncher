package com.example.aihublauncher

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.graphics.pdf.PdfRenderer
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.OpenableColumns
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

data class PinnedAppEntry(
    val packageName: String,
    val category: String = "Uygulamalar"
)

data class CategoryTab(
    val name: String,
    val icon: String,
    val isBuiltIn: Boolean = false
)

data class WebShortcut(
    val id: String,
    val title: String,
    val emoji: String,
    val url: String,
    val category: String = "Araçlar"
)

data class NoteItem(
    val id: String,
    val text: String,
    val date: String
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val isSystem: Boolean = false,
    val hasImage: Boolean = false,
    val attachmentName: String? = null
)

data class ModelOption(
    val id: String,
    val title: String,
    val subtitle: String
)

data class QuickPromptChip(
    val id: String,
    val label: String,
    val promptText: String,
    val sendImmediately: Boolean
)

data class ContactMatch(
    val name: String,
    val phoneNumber: String
)

data class FavoriteContact(
    val id: String,
    val name: String,
    val phoneNumber: String
)

data class PendingContactAction(
    val type: String, // "CALL", "WHATSAPP", "SMS"
    val contactName: String,
    val messageBody: String = ""
)

data class WordEntry(
    val lang: String,
    val word: String,
    val reading: String,
    val meaning: String
)

data class AttachedDocument(
    val fileName: String,
    val textContent: String?,
    val pdfPagesBase64: List<String> = emptyList()
)

data class AppThemeColors(
    val id: String,
    val name: String,
    val previewColor: Color,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val surfaceBg: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderColor: Color,
    val userBubble: Color,
    val aiBubble: Color,
    val isLight: Boolean = false
)

val APP_THEMES = listOf(
    AppThemeColors(
        id = "ios_light",
        name = "🍏 iPhone Aydınlık (iOS 18)",
        previewColor = Color(0xFFF2F2F7),
        bgTop = Color(0xFFE5E5EA),
        bgMid = Color(0xFFF2F2F7),
        bgBottom = Color(0xFFD1D1D6),
        cardBg = Color(0xFFFFFFFF),
        surfaceBg = Color(0xFFE5E5EA),
        primaryAccent = Color(0xFF007AFF),
        secondaryAccent = Color(0xFF34C759),
        textPrimary = Color(0xFF000000),
        textSecondary = Color(0xFF3C3C43),
        borderColor = Color(0xFFD1D1D6),
        userBubble = Color(0xFF007AFF),
        aiBubble = Color(0xFFFFFFFF),
        isLight = true
    ),
    AppThemeColors(
        id = "ios_dark",
        name = "📱 iPhone Gece (Titanyum)",
        previewColor = Color(0xFF1C1C1E),
        bgTop = Color(0xFF000000),
        bgMid = Color(0xFF1C1C1E),
        bgBottom = Color(0xFF0A0A0C),
        cardBg = Color(0xFF1C1C1E),
        surfaceBg = Color(0xFF2C2C2E),
        primaryAccent = Color(0xFF0A84FF),
        secondaryAccent = Color(0xFF30D158),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFAEAEB2),
        borderColor = Color(0xFF38383A),
        userBubble = Color(0xFF0A84FF),
        aiBubble = Color(0xFF2C2C2E)
    ),
    AppThemeColors(
        id = "ocean",
        name = "🌊 Okyanus Mavisi",
        previewColor = Color(0xFF0C4A6E),
        bgTop = Color(0xFF082F49),
        bgMid = Color(0xFF0C4A6E),
        bgBottom = Color(0xFF082F49),
        cardBg = Color(0xFF075985),
        surfaceBg = Color(0xFF0369A1),
        primaryAccent = Color(0xFF38BDF8),
        secondaryAccent = Color(0xFF7DD3FC),
        textPrimary = Color(0xFFF0F9FF),
        textSecondary = Color(0xFFBAE6FD),
        borderColor = Color(0xFF0284C7),
        userBubble = Color(0xFF0284C7),
        aiBubble = Color(0xFF075985)
    ),
    AppThemeColors(
        id = "emerald",
        name = "🌿 Zümrüt Yeşili",
        previewColor = Color(0xFF065F46),
        bgTop = Color(0xFF022C22),
        bgMid = Color(0xFF064E3B),
        bgBottom = Color(0xFF022C22),
        cardBg = Color(0xFF065F46),
        surfaceBg = Color(0xFF047857),
        primaryAccent = Color(0xFF34D399),
        secondaryAccent = Color(0xFF6EE7B7),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFFA7F3D0),
        borderColor = Color(0xFF059669),
        userBubble = Color(0xFF059669),
        aiBubble = Color(0xFF065F46)
    ),
    AppThemeColors(
        id = "sunset",
        name = "🌅 Gün Batımı Moru",
        previewColor = Color(0xFF581C87),
        bgTop = Color(0xFF2E1065),
        bgMid = Color(0xFF4C1D95),
        bgBottom = Color(0xFF3B0764),
        cardBg = Color(0xFF5B21B6),
        surfaceBg = Color(0xFF6D28D9),
        primaryAccent = Color(0xFFF472B6),
        secondaryAccent = Color(0xFFFBCFE8),
        textPrimary = Color(0xFFFAF5FF),
        textSecondary = Color(0xFFE9D5FF),
        borderColor = Color(0xFF7C3AED),
        userBubble = Color(0xFFDB2777),
        aiBubble = Color(0xFF5B21B6)
    )
)

val FREE_TIER_MODELS = listOf(
    ModelOption("gemini-2.5-flash-lite", "Gemini 2.5 Flash-Lite", "En Yüksek Kota & Hız • Arama & Görsel"),
    ModelOption("gemini-2.5-flash", "Gemini 2.5 Flash", "Dengeli & Akıllı • Arama & Görsel"),
    ModelOption("gemini-2.0-flash", "Gemini 2.0 Flash", "Alternatif Hızlı Model")
)

val TAB_ICON_PRESETS = listOf(
    "📁", "📱", "🎓", "🏛️", "🛠️", "🏦", "🛒", "💼",
    "🏠", "❤️", "🎮", "🎵", "📰", "✈️", "🩺", "⚖️"
)

const val MAX_FAVORITE_CONTACTS = 10

fun getDefaultCategoryTabs(): List<CategoryTab> = listOf(
    CategoryTab("Uygulamalar", "📱", isBuiltIn = true),
    CategoryTab("Eğitim", "🎓", isBuiltIn = true),
    CategoryTab("Kamu", "🏛️", isBuiltIn = true),
    CategoryTab("Araçlar", "🛠️", isBuiltIn = true)
)

val WORD_BANK = listOf(
    WordEntry("İngilizce", "Ephemeral", "efemerıl", "Kısa ömürlü, geçici"),
    WordEntry("İngilizce", "Ubiquitous", "yubikuitıs", "Her yerde bulunan, yaygın"),
    WordEntry("İngilizce", "Meticulous", "metikülus", "Titiz, kılı kırk yaran"),
    WordEntry("İngilizce", "Resilient", "rizilyınt", "Dirençli, çabuk toparlanan"),
    WordEntry("İngilizce", "Pragmatic", "pragmatik", "Faydacı, uygulamaya dönük"),
    WordEntry("İngilizce", "Ambiguous", "embigyuıs", "Belirsiz, iki anlamlı"),
    WordEntry("Latince", "Carpe Diem", "karpe diyem", "Günü yakala, anı değerlendir"),
    WordEntry("Latince", "Veni, Vidi, Vici", "veni vidi viki", "Geldim, gördüm, yendim"),
    WordEntry("Latince", "Status Quo", "status kuo", "Mevcut durum, süregelen düzen"),
    WordEntry("Latince", "Terra Incognita", "terra inkognita", "Bilinmeyen, keşfedilmemiş toprak"),
    WordEntry("Latince", "Ad Infinitum", "ad infinitum", "Sonsuza dek, sınırsızca"),
    WordEntry("Latince", "Vox Populi", "voks populi", "Halkın sesi, kamuoyu"),
    WordEntry("Farsça", "آسمان (Âsuman)", "âsuman", "Gökyüzü, sema"),
    WordEntry("Farsça", "خورشید (Hurşid)", "hurşid", "Güneş"),
    WordEntry("Farsça", "امید (Ümid)", "ümid", "Umut, beklenti"),
    WordEntry("Farsça", "دانش (Dâniş)", "dâniş", "Bilgi, ilim, irfan"),
    WordEntry("Farsça", "بهار (Bahar)", "bahar", "İlkbahar, tazelik"),
    WordEntry("Farsça", "ستاره (Sitâre)", "sitâre", "Yıldız")
)

const val DEFAULT_SYSTEM_PROMPT = "Sen kullanıcının Android telefonundaki kişisel başlatıcı asistanısın. Kısa, net, samimi ve Türkçe cevap ver."

fun getDefaultQuickChips(): List<QuickPromptChip> = listOf(
    QuickPromptChip("chip_1", "📝 Sınav Sorusu", "Tarih dersi sınav hazırlığı için bana 3 adet çoktan seçmeli deneme sorusu sor ve cevaplarını en altta ver.", true),
    QuickPromptChip("chip_2", "💱 Güncel Döviz", "Güncel Dolar ve Euro TL kuru nedir? Kısa özetle.", true),
    QuickPromptChip("chip_3", "💬 WhatsApp", "WhatsApp'tan ", false),
    QuickPromptChip("chip_4", "🗺️ Yol Tarifi", " haritada yol tarifi başlat", false),
    QuickPromptChip("chip_5", "📌 Not Al", "Not al: ", false)
)

fun getDefaultWebShortcuts(): List<WebShortcut> = listOf(
    WebShortcut("def_1", "AKSİS", "🎓", "https://aksis.istanbul.edu.tr", "Eğitim"),
    WebShortcut("def_2", "AUZEF Sınav", "📝", "https://auzefsinav.istanbul.edu.tr", "Eğitim"),
    WebShortcut("def_3", "AUZEF", "📢", "https://auzef.istanbul.edu.tr", "Eğitim"),
    WebShortcut("def_4", "Kitaplık", "📚", "https://ataturkkitapligi.ibb.gov.tr", "Eğitim"),
    WebShortcut("def_5", "Arşivler", "🏛️", "https://www.devletarsivleri.gov.tr", "Eğitim"),
    WebShortcut("def_6", "Academia", "📖", "https://www.academia.edu", "Eğitim"),
    WebShortcut("def_7", "e-Devlet", "🇹🇷", "https://www.turkiye.gov.tr", "Kamu"),
    WebShortcut("def_8", "Web Tapu", "🏠", "https://webtapu.tkgm.gov.tr", "Kamu"),
    WebShortcut("def_9", "Parsel", "🗺️", "https://parselsorgu.tkgm.gov.tr", "Kamu"),
    WebShortcut("def_10", "e-Nabız", "🏥", "https://enabiz.gov.tr", "Kamu"),
    WebShortcut("def_11", "Vergi", "🧾", "https://ivd.gib.gov.tr", "Kamu"),
    WebShortcut("def_12", "GitHub", "💻", "https://github.com", "Araçlar"),
    WebShortcut("def_13", "AI Studio", "🤖", "https://aistudio.google.com", "Araçlar"),
    WebShortcut("def_14", "NotebookLM", "🗒️", "https://notebooklm.google.com", "Eğitim"),
    WebShortcut("def_15", "Shopier", "🛍️", "https://www.shopier.com", "Araçlar"),
    WebShortcut("def_16", "TCDD Bilet", "🚄", "https://ebilet.tcddtasimacilik.gov.tr", "Araçlar")
)

class MainActivity : ComponentActivity() {
    var incomingSharedText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        setContent {
            BackHandler(enabled = true) {}
            LauncherHomeScreen(
                sharedText = incomingSharedText,
                onSharedTextConsumed = { incomingSharedText = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank()) {
                incomingSharedText = shared
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(
    sharedText: String? = null,
    onSharedTextConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("AIHubPrefs", Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    // Text-To-Speech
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
    var pinnedAppEntries by remember { mutableStateOf(loadPinnedAppEntries(prefs)) }
    var webShortcuts by remember { mutableStateOf(loadWebShortcuts(prefs)) }
    var quickChips by remember { mutableStateOf(loadQuickChips(prefs)) }
    var notesList by remember { mutableStateOf(loadNotes(prefs)) }
    var favoriteContacts by remember { mutableStateOf(loadFavoriteContacts(prefs)) }
    var categoryTabs by remember { mutableStateOf(loadCategoryTabs(prefs)) }

    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var selectedModel by remember {
        mutableStateOf(prefs.getString("gemini_model", "gemini-2.5-flash-lite") ?: "gemini-2.5-flash-lite")
    }
    var selectedThemeId by remember {
        mutableStateOf(prefs.getString("app_theme_id", "ios_dark") ?: "ios_dark")
    }
    var systemPrompt by remember {
        mutableStateOf(prefs.getString("gemini_system_prompt", DEFAULT_SYSTEM_PROMPT) ?: DEFAULT_SYSTEM_PROMPT)
    }
    var wordLangFilter by remember {
        mutableStateOf(prefs.getString("word_lang_filter", "Tümü") ?: "Tümü")
    }
    var cityName by remember { mutableStateOf(prefs.getString("weather_city", "Ankara") ?: "Ankara") }
    var autoSpeak by remember { mutableStateOf(prefs.getBoolean("auto_speak", false)) }
    var useWallpaper by remember { mutableStateOf(prefs.getBoolean("use_wallpaper", false)) }
    var enableWebSearch by remember { mutableStateOf(prefs.getBoolean("enable_web_search", true)) }
    var showWordCard by remember { mutableStateOf(prefs.getBoolean("show_word_card", true)) }
    var isGridExpanded by remember { mutableStateOf(prefs.getBoolean("grid_expanded", true)) }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var isFlashlightOn by remember { mutableStateOf(false) }

    val theme = remember(selectedThemeId) {
        APP_THEMES.find { it.id == selectedThemeId } ?: APP_THEMES[1]
    }

    // Günlük Kelime Seçimi
    val filteredWords = remember(wordLangFilter) {
        if (wordLangFilter == "Tümü") WORD_BANK else WORD_BANK.filter { it.lang == wordLangFilter }
    }
    var wordOffset by remember { mutableIntStateOf(0) }
    val currentWord = remember(filteredWords, wordOffset) {
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = filteredWords.ifEmpty { WORD_BANK }
        list[(dayIndex + wordOffset) % list.size]
    }

    var showAppDrawer by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAddWebDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingTab by remember { mutableStateOf<CategoryTab?>(null) }
    var appCategoryPickerTarget by remember { mutableStateOf<AppInfo?>(null) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showAddFavContactDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var chatInput by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedDoc by remember { mutableStateOf<AttachedDocument?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var pendingContactAction by remember { mutableStateOf<PendingContactAction?>(null) }

    // Paylaşım Menüsünden Gelen Metni Yakala
    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank()) {
            chatInput = "Şu metni özetle ve açıkla:\n$sharedText"
            Toast.makeText(context, "Paylaşılan metin asistan kutusuna aktarıldı", Toast.LENGTH_SHORT).show()
            onSharedTextConsumed()
        }
    }

    // Hava Durumu & Saat & Pil
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var batteryLevel by remember { mutableIntStateOf(100) }
    var weatherText by remember { mutableStateOf("🌤️ --°C") }

    val wallpaperDrawable = remember(useWallpaper) {
        if (useWallpaper) loadSystemWallpaperSafely(context) else null
    }

    val chatMessages = remember {
        mutableStateListOf<ChatMessage>().apply {
            val saved = loadChatHistory(prefs).filter { !it.isSystem }
            if (saved.isNotEmpty()) {
                addAll(saved)
            }
        }
    }
    val listState = rememberLazyListState()
    val hasActiveChat = chatMessages.isNotEmpty() || isLoading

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

    LaunchedEffect(cityName) {
        weatherText = fetchWeatherInfo(cityName)
    }

    // KESİN SEKME AYRIMI: Uygulama hangi sekme için işaretlendiyse SADECE o sekmede (ve "Tümü" sekmesinde) görünür!
    val displayedApps = remember(allApps, pinnedAppEntries, selectedCategory) {
        val appMap = allApps.associateBy { it.packageName }
        pinnedAppEntries.mapNotNull { entry ->
            val app = appMap[entry.packageName] ?: return@mapNotNull null
            val matches = if (selectedCategory == "Tümü") {
                true
            } else {
                entry.category.equals(selectedCategory, ignoreCase = true)
            }
            if (matches) app else null
        }
    }

    val displayedWebShortcuts = remember(webShortcuts, selectedCategory) {
        if (selectedCategory == "Tümü") {
            webShortcuts
        } else {
            webShortcuts.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }
    }

    fun toggleFlashlight() {
        try {
            val camManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = camManager.cameraIdList.firstOrNull() ?: return
            val nextState = !isFlashlightOn
            camManager.setTorchMode(cameraId, nextState)
            isFlashlightOn = nextState
        } catch (e: Exception) {
            Toast.makeText(context, "El feneri kontrol edilemedi", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AI Hub", text))
        Toast.makeText(context, "Panoya kopyalandı", Toast.LENGTH_SHORT).show()
    }

    fun shareText(text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Yanıtı Paylaş"))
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

    fun savePinnedAppList(list: List<PinnedAppEntry>) {
        pinnedAppEntries = list
        savePinnedAppEntries(prefs, list)
    }

    fun assignAppToCategory(packageName: String, targetCategory: String) {
        val filtered = pinnedAppEntries.filterNot { it.packageName == packageName }
        savePinnedAppList(filtered + PinnedAppEntry(packageName, targetCategory))
    }

    fun unpinApp(packageName: String) {
        savePinnedAppList(pinnedAppEntries.filterNot { it.packageName == packageName })
    }

    fun saveWebShortcutList(list: List<WebShortcut>) {
        webShortcuts = list
        saveWebShortcuts(prefs, list)
    }

    fun saveQuickChipList(list: List<QuickPromptChip>) {
        quickChips = list
        saveQuickChips(prefs, list)
    }

    fun saveNotesList(list: List<NoteItem>) {
        notesList = list
        saveNotes(prefs, list)
    }

    fun saveFavContactList(list: List<FavoriteContact>) {
        favoriteContacts = list
        saveFavoriteContacts(prefs, list)
    }

    fun saveCategoryTabList(list: List<CategoryTab>) {
        categoryTabs = list
        saveCategoryTabs(prefs, list)
    }

    fun addMessageAndSave(msg: ChatMessage) {
        chatMessages.add(msg)
        saveChatHistory(prefs, chatMessages)
    }

    fun dialDirect(name: String, phone: String) {
        try {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(dialIntent)
            addMessageAndSave(ChatMessage("📞 $name ($phone) arama ekranına yazıldı.", isUser = false))
        } catch (e: Exception) {
            addMessageAndSave(ChatMessage("⚠️ Arama ekranı açılamadı: ${e.localizedMessage}", isUser = false))
        }
    }

    fun openWhatsAppDirect(name: String, phone: String, message: String = "") {
        val intlPhone = formatPhoneForWhatsApp(phone)
        val encodedText = URLEncoder.encode(message, "UTF-8")
        val waUrl = if (message.isNotBlank()) {
            "https://api.whatsapp.com/send?phone=$intlPhone&text=$encodedText"
        } else {
            "https://api.whatsapp.com/send?phone=$intlPhone"
        }
        try {
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(waIntent)
            val preview = if (message.isNotBlank()) ": \"$message\"" else ""
            addMessageAndSave(ChatMessage("💬 $name için WhatsApp sohbeti açıldı$preview", isUser = false))
        } catch (e: Exception) {
            addMessageAndSave(ChatMessage("⚠️ WhatsApp açılamadı: ${e.localizedMessage}", isUser = false))
        }
    }

    fun executeContactAction(action: PendingContactAction) {
        val match = findContactByName(context, action.contactName)
        if (match == null) {
            addMessageAndSave(
                ChatMessage(
                    "🔍 Rehberde \"${action.contactName}\" ile eşleşen kayıt bulunamadı.",
                    isUser = false
                )
            )
            return
        }

        when (action.type) {
            "CALL" -> dialDirect(match.name, match.phoneNumber)
            "WHATSAPP" -> openWhatsAppDirect(match.name, match.phoneNumber, action.messageBody)
            "SMS" -> {
                try {
                    val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(match.phoneNumber)}")).apply {
                        if (action.messageBody.isNotBlank()) {
                            putExtra("sms_body", action.messageBody)
                        }
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(smsIntent)
                    val preview = if (action.messageBody.isNotBlank()) ": \"${action.messageBody}\"" else ""
                    addMessageAndSave(ChatMessage("✉️ ${match.name} (${match.phoneNumber}) için SMS ekranı açıldı$preview", isUser = false))
                } catch (e: Exception) {
                    addMessageAndSave(ChatMessage("⚠️ SMS uygulaması açılamadı: ${e.localizedMessage}", isUser = false))
                }
            }
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingContactAction
        pendingContactAction = null
        if (granted && pending != null) {
            executeContactAction(pending)
        } else if (!granted) {
            addMessageAndSave(ChatMessage("⚠️ Rehber izni verilmedi.", isUser = false))
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { contactUri ->
        if (contactUri != null) {
            val picked = resolvePickedContact(context, contactUri)
            if (picked != null) {
                if (favoriteContacts.size >= MAX_FAVORITE_CONTACTS) {
                    Toast.makeText(context, "En fazla $MAX_FAVORITE_CONTACTS hızlı kişi ekleyebilirsiniz", Toast.LENGTH_SHORT).show()
                } else {
                    val newFav = FavoriteContact(UUID.randomUUID().toString(), picked.name, picked.phoneNumber)
                    saveFavContactList(favoriteContacts + newFav)
                    Toast.makeText(context, "${picked.name} hızlı kişilere eklendi", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Seçilen kişide telefon numarası bulunamadı", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun requestContactAction(action: PendingContactAction) {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            executeContactAction(action)
        } else {
            pendingContactAction = action
            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    fun tryExecuteDeviceCommand(query: String): Boolean {
        val trimmed = query.trim()
        val lower = trimmed.lowercase(Locale("tr"))

        // 0A. Çevrimdışı Hesap Makinesi
        val mathCleaned = trimmed.replace(",", ".").replace("x", "*").replace("×", "*").replace("÷", "/")
        if (mathCleaned.matches(Regex("^[0-9+\\-*/().\\s]+$")) && mathCleaned.any { it in "+-*/" }) {
            val result = evaluateSimpleMath(mathCleaned)
            if (result != null && !result.isNaN() && !result.isInfinite()) {
                val df = DecimalFormat("#,##0.####")
                addMessageAndSave(ChatMessage("🧮 Sonuç: ${df.format(result)}", isUser = false))
                return true
            }
        }

        // 0B. Çevrimdışı Tarih Hesaplayıcı
        val dayOffsetMatch = Regex("(\\d+)\\s*gün\\s*(sonra|sonrası|önce|öncesi)").find(lower)
        if (dayOffsetMatch != null) {
            val days = dayOffsetMatch.groupValues[1].toIntOrNull()
            val direction = if (dayOffsetMatch.groupValues[2].startsWith("önce")) -1 else 1
            if (days != null) {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, days * direction)
                val formattedDate = SimpleDateFormat("d MMMM yyyy EEEE", Locale("tr")).format(cal.time)
                val label = if (direction > 0) "$days gün sonrası" else "$days gün öncesi"
                addMessageAndSave(ChatMessage("📅 $label: $formattedDate", isUser = false))
                return true
            }
        }

        // 1. WhatsApp Hızlı Mesaj
        if (lower.contains("whatsapp") || lower.contains("vatsap")) {
            var rawName = ""
            var rawMsg = ""

            val personFirstRegex = Regex(
                "^(.+?)(?:['’]?(?:e|a|ye|ya))\\s+(?:whatsapp|vatsap)(?:['’]?(?:tan|ten|dan|den|ta|te|da|de|'ı|'i|ı|i))?\\s*(?:mesaj(?:ı|ini|ını)?\\s*)?(?:yaz|gönder|yolla|ilet|at)?\\s*[:\\-]?\\s*(.*)$",
                RegexOption.IGNORE_CASE
            )
            val matchA = personFirstRegex.find(trimmed)

            if (matchA != null) {
                rawName = matchA.groupValues[1]
                rawMsg = matchA.groupValues[2]
            } else {
                val withoutPrefix = trimmed
                    .replace(Regex("^(?:whatsapp|vatsap)(?:['’]?(?:tan|ten|dan|den|ta|te|da|de))?\\s*", RegexOption.IGNORE_CASE), "")
                    .trim()

                val appFirstRegex = Regex(
                    "^(.+?)(?:['’]?(?:e|a|ye|ya))\\s*(?:mesaj(?:ı|ini|ını)?\\s*)?[:\\-]?\\s*(.+)$",
                    RegexOption.IGNORE_CASE
                )
                val matchB = appFirstRegex.find(withoutPrefix)
                if (matchB != null) {
                    rawName = matchB.groupValues[1]
                    rawMsg = matchB.groupValues[2]
                }
            }

            if (rawName.isNotBlank()) {
                val cleanName = rawName
                    .replace(Regex("\\s+(?:bey|hanım|abi|abla|hocam)$", RegexOption.IGNORE_CASE), "")
                    .trim()
                val cleanMsg = rawMsg
                    .replace(Regex("\\s+(?:diye\\s+)?(?:yaz|gönder|yolla|ilet|mesaj\\s+at|mesajı\\s+gönder|mesaj\\s+gönder)$", RegexOption.IGNORE_CASE), "")
                    .trim()
                    .trim('\'', '"', '“', '”', '‘', '’')
                    .trim()

                if (cleanName.isNotEmpty()) {
                    requestContactAction(PendingContactAction("WHATSAPP", cleanName, cleanMsg))
                    return true
                }
            }
        }

        // 2. SMS Hızlı Mesaj
        if (lower.contains("sms at") || lower.contains("sms gönder") || lower.contains("mesaj at") || lower.contains("mesaj gönder")) {
            val smsRegex = Regex("^(.+?)(?:['’]?(?:e|a|ye|ya))\\s+(?:sms|mesaj)\\s+(?:at|gönder|yolla)\\s*[:\\-]?\\s*(.*)$", RegexOption.IGNORE_CASE)
            val match = smsRegex.find(trimmed)
            if (match != null) {
                val rawName = match.groupValues[1]
                    .replace(Regex("(?i)\\s+(bey|hanım|abi|abla|hocam)$"), "")
                    .trim()
                val rawMsg = match.groupValues[2]
                    .trim()
                    .trim('\'', '"', '“', '”', '‘', '’')
                    .trim()

                if (rawName.isNotEmpty()) {
                    requestContactAction(PendingContactAction("SMS", rawName, rawMsg))
                    return true
                }
            }
        }

        // 3. Google Haritalar Yol Tarifi & Yer Arama
        if (lower.contains("yol tarifi") || lower.contains("rota çiz") || lower.contains("navigasyon") || lower.contains("haritada aç") || lower.contains("haritada ara") || lower.contains("haritada göster")) {
            val destination = trimmed
                .replace(Regex("(?i)(yol\\s+tarifi(\\s+başlat|\\s+ver|\\s+al)?|rota\\s+çiz|navigasyon(\\s+başlat)?|haritada\\s+(aç|ara|göster))"), "")
                .replace(Regex("[’']?(e|a|ye|ya|ne|na)$", RegexOption.IGNORE_CASE), "")
                .trim()

            if (destination.isNotEmpty()) {
                val isNav = lower.contains("yol tarifi") || lower.contains("rota") || lower.contains("navigasyon")
                val mapUri = if (isNav) {
                    Uri.parse("google.navigation:q=${Uri.encode(destination)}")
                } else {
                    Uri.parse("geo:0,0?q=${Uri.encode(destination)}")
                }
                return try {
                    val mapIntent = Intent(Intent.ACTION_VIEW, mapUri).apply {
                        setPackage("com.google.android.apps.maps")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(mapIntent)
                    addMessageAndSave(ChatMessage("🗺️ \"$destination\" için Google Haritalar başlatıldı.", isUser = false))
                    true
                } catch (e: Exception) {
                    val webMapUrl = "https://www.google.com/maps/search/?api=1&query=${URLEncoder.encode(destination, "UTF-8")}"
                    openWebUrl(webMapUrl)
                    addMessageAndSave(ChatMessage("🗺️ \"$destination\" haritada açılıyor...", isUser = false))
                    true
                }
            }
        }

        // 4. Zamanlayıcı
        if (lower.contains("zamanlayıcı") || lower.contains("sayaç") || lower.contains("geri sayım")) {
            val numMatch = Regex("(\\d+)").find(lower)
            val value = numMatch?.groupValues?.get(1)?.toIntOrNull()
            if (value != null && value > 0) {
                val seconds = if (lower.contains("saniye") || lower.contains("sn")) value else value * 60
                val timerIntent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                    putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                    putExtra(AlarmClock.EXTRA_MESSAGE, "AI Hub Zamanlayıcı")
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                return try {
                    context.startActivity(timerIntent)
                    addMessageAndSave(ChatMessage("⏱️ $value ${if (lower.contains("sn") || lower.contains("saniye")) "saniye" else "dakika"} zamanlayıcı açıldı.", isUser = false))
                    true
                } catch (e: Exception) {
                    val clockApp = allApps.find {
                        val l = it.label.lowercase(Locale("tr"))
                        l == "saat" || l == "clock" || it.packageName.contains("clock") || it.packageName.contains("deskclock")
                    }
                    if (clockApp != null) {
                        launchApp(clockApp.packageName)
                        addMessageAndSave(ChatMessage("⏱️ Saat uygulaması açıldı.", isUser = false))
                    } else {
                        addMessageAndSave(ChatMessage("⚠️ Zamanlayıcı açılamadı: ${e.localizedMessage}", isUser = false))
                    }
                    true
                }
            }
        }

        // 5. Alarm Kurma
        if (lower.contains("alarm")) {
            val timeMatch = Regex("(\\d{1,2})[:.\\s](\\d{2})").find(lower)
            val hourOnlyMatch = Regex("(?:saat\\s+)?(\\d{1,2})").find(lower)

            val hour = timeMatch?.groupValues?.get(1)?.toIntOrNull()
                ?: hourOnlyMatch?.groupValues?.get(1)?.toIntOrNull()
            val minute = timeMatch?.groupValues?.get(2)?.toIntOrNull() ?: 0

            if (hour != null && hour in 0..23 && minute in 0..59) {
                val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
                val alarmIntent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, hour)
                    putExtra(AlarmClock.EXTRA_MINUTES, minute)
                    putExtra(AlarmClock.EXTRA_MESSAGE, "AI Hub Alarm")
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                return try {
                    context.startActivity(alarmIntent)
                    addMessageAndSave(ChatMessage("⏰ $formatted için alarm ekranı açıldı.", isUser = false))
                    true
                } catch (e: Exception) {
                    val clockApp = allApps.find {
                        val l = it.label.lowercase(Locale("tr"))
                        l == "saat" || l == "clock" || it.packageName.contains("clock") || it.packageName.contains("deskclock")
                    }
                    if (clockApp != null) {
                        launchApp(clockApp.packageName)
                        addMessageAndSave(ChatMessage("⏰ Saat uygulaması açıldı ($formatted için ayarlayabilirsiniz).", isUser = false))
                    } else {
                        addMessageAndSave(ChatMessage("⚠️ Alarm açılamadı: ${e.localizedMessage}", isUser = false))
                    }
                    true
                }
            }
        }

        // 6. Telefon Araması
        if (lower.endsWith(" ara") || lower.contains(" numarasını ara")) {
            val digits = trimmed.replace(Regex("[^0-9+]"), "")
            if (digits.length >= 3) {
                return try {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(dialIntent)
                    addMessageAndSave(ChatMessage("📞 $digits arama ekranına yazıldı.", isUser = false))
                    true
                } catch (e: Exception) {
                    addMessageAndSave(ChatMessage("⚠️ Arama ekranı açılamadı: ${e.localizedMessage}", isUser = false))
                    true
                }
            } else {
                val cleanedName = trimmed
                    .replace(Regex("(?i)(numarasını\\s+ara|ara)$"), "")
                    .replace(Regex("[’']\\s*(i|ı|u|ü|yi|yı|yu|yü|e|a|ye|ya|ni|nı|nu|nü)$", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("(?i)\\s+(bey|hanım|abi|abla|hocam)$"), "")
                    .trim()

                if (cleanedName.isNotEmpty()) {
                    requestContactAction(PendingContactAction("CALL", cleanedName))
                    return true
                }
            }
        }

        return false
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            attachedBitmap = scaleBitmapDown(bitmap, 1024)
            attachedDoc = null
            Toast.makeText(context, "Fotoğraf eklendi, sorunuzu yazıp gönderin", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val bmp = loadBitmapFromUri(context, uri)
            if (bmp != null) {
                attachedBitmap = scaleBitmapDown(bmp, 1024)
                attachedDoc = null
                Toast.makeText(context, "Görsel eklendi, sorunuzu yazıp gönderin", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val doc = extractDocumentFromUri(context, uri)
                if (doc != null) {
                    attachedDoc = doc
                    attachedBitmap = null
                    Toast.makeText(context, "📄 ${doc.fileName} eklendi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Belge okunamadı (PDF veya TXT seçin)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun handleUserQuery(rawQuery: String) {
        val currentImage = attachedBitmap
        val currentDoc = attachedDoc
        val query = rawQuery.trim().ifEmpty {
            when {
                currentDoc != null -> "Bu belgeyi (${currentDoc.fileName}) ana hatlarıyla özetle ve önemli noktaları maddeler halinde çıkar."
                currentImage != null -> "Bu görseli analiz et ve önemli kısımları açıkla."
                else -> ""
            }
        }
        if (query.isEmpty()) return

        attachedBitmap = null
        attachedDoc = null

        val userMsgText = if (currentDoc?.textContent != null) {
            "$query\n\n[Belge: ${currentDoc.fileName}]\n${currentDoc.textContent.take(14000)}"
        } else {
            query
        }

        addMessageAndSave(
            ChatMessage(
                text = query,
                isUser = true,
                hasImage = currentImage != null,
                attachmentName = currentDoc?.fileName
            )
        )

        val lower = query.lowercase(Locale("tr"))

        if (currentImage == null && currentDoc == null && (lower.startsWith("not al") || lower.startsWith("not ekle") || lower.startsWith("kaydet:"))) {
            val noteContent = query.replaceFirst(Regex("^(not al|not ekle|kaydet)\\s*:?\\s*", RegexOption.IGNORE_CASE), "").trim()
            if (noteContent.isNotEmpty()) {
                val dateStr = SimpleDateFormat("d MMM HH:mm", Locale("tr")).format(Date())
                val newNote = NoteItem(UUID.randomUUID().toString(), noteContent, dateStr)
                saveNotesList(listOf(newNote) + notesList)
                addMessageAndSave(ChatMessage("📌 Not kaydedildi: \"$noteContent\"", isUser = false))
                return
            }
        }

        if (currentImage == null && currentDoc == null && tryExecuteDeviceCommand(query)) {
            return
        }

        val isOpenCommand = currentImage == null && currentDoc == null && (lower.contains("aç") || lower.contains("başlat") || lower.contains("gir"))

        val matchedWeb = if (isOpenCommand) {
            webShortcuts.find { lower.contains(it.title.lowercase(Locale("tr"))) }
        } else null

        if (matchedWeb != null) {
            addMessageAndSave(ChatMessage("🌐 ${matchedWeb.title} açılıyor...", isUser = false))
            openWebUrl(matchedWeb.url)
            return
        }

        val matchedApp = if (isOpenCommand) {
            allApps.find { lower.contains(it.label.lowercase(Locale("tr"))) }
        } else null

        if (matchedApp != null) {
            addMessageAndSave(ChatMessage("🚀 ${matchedApp.label} başlatılıyor...", isUser = false))
            launchApp(matchedApp.packageName)
            return
        }

        if (apiKey.isBlank()) {
            addMessageAndSave(ChatMessage("⚠️ Önce ⚙️ Ayarlar simgesinden Gemini API anahtarını girmelisin.", isUser = false, isSystem = true))
            showSettingsDialog = true
            return
        }

        val hasMedia = currentImage != null || (currentDoc != null && currentDoc.pdfPagesBase64.isNotEmpty())

        isLoading = true
        coroutineScope.launch {
            val reply = callGeminiApiMultimodal(
                apiKey = apiKey,
                model = selectedModel,
                systemInstructionText = systemPrompt,
                history = chatMessages.toList(),
                latestOverridePrompt = userMsgText,
                imageBitmap = currentImage,
                pdfPagesBase64 = currentDoc?.pdfPagesBase64 ?: emptyList(),
                useGoogleSearch = enableWebSearch && !hasMedia && currentDoc == null
            )
            isLoading = false
            addMessageAndSave(ChatMessage(reply, isUser = false))
            if (autoSpeak && !reply.startsWith("❌")) {
                tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, null)
            }
            if (chatMessages.isNotEmpty()) {
                listState.animateScrollToItem(chatMessages.size - 1)
            }
        }
    }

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

    val glassCardColor = theme.cardBg.copy(alpha = if (theme.isLight) 0.88f else 0.72f)
    val glassSurfaceColor = theme.surfaceBg.copy(alpha = if (theme.isLight) 0.90f else 0.78f)
    val glassBorderColor = if (theme.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.14f)

    // iPhone (iOS) TARZI ANA EKRAN KAPSAYICISI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.bgTop)
    ) {
        if (wallpaperDrawable != null) {
            Image(
                painter = rememberDrawablePainter(drawable = wallpaperDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.35f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            theme.bgTop.copy(alpha = if (wallpaperDrawable != null) 0.78f else 1f),
                            theme.bgMid.copy(alpha = if (wallpaperDrawable != null) 0.74f else 1f),
                            theme.bgBottom.copy(alpha = if (wallpaperDrawable != null) 0.82f else 1f)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. iOS TARZI DURUM & WIDGET ÜST ALANI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = currentTime,
                        color = theme.textPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = currentDate,
                        color = theme.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Dinamik Ada / Buzlu Cam Durum Hapları
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = glassSurfaceColor,
                            shape = CircleShape,
                            modifier = Modifier
                                .border(1.dp, glassBorderColor, CircleShape)
                                .clickable { showSettingsDialog = true }
                        ) {
                            Text(
                                text = "$cityName $weatherText",
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            color = glassSurfaceColor,
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, glassBorderColor, CircleShape)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = if (batteryLevel > 20) Color(0xFF30D158) else Color(0xFFFF453A),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "%$batteryLevel",
                                    color = theme.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Kompakt Kontrol Merkezi İkonları (El Feneri, Wi-Fi, Temizle, Ayarlar)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isFlashlightOn) Color(0xFFFFD60A) else glassSurfaceColor)
                                .border(1.dp, glassBorderColor, CircleShape)
                                .clickable { toggleFlashlight() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFlashlightOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                contentDescription = "El Feneri",
                                tint = if (isFlashlightOn) Color.Black else theme.textPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(glassSurfaceColor)
                                .border(1.dp, glassBorderColor, CircleShape)
                                .clickable {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Wi-Fi ayarları açılamadı", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Wifi, contentDescription = "Wi-Fi", tint = theme.primaryAccent, modifier = Modifier.size(15.dp))
                        }
                        if (hasActiveChat) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(glassSurfaceColor)
                                    .border(1.dp, glassBorderColor, CircleShape)
                                    .clickable {
                                        tts?.stop()
                                        chatMessages.clear()
                                        saveChatHistory(prefs, emptyList())
                                        Toast.makeText(context, "Sohbet gizlendi", Toast.LENGTH_SHORT).show()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Temizle", tint = Color(0xFFFF453A), modifier = Modifier.size(15.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(theme.primaryAccent)
                                .clickable { showSettingsDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // 2. iOS WIDGET ŞERİDİ: HIZLI KİŞİLER (10 KİŞİ) + GÜNLÜK KELİME KARTI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                favoriteContacts.forEach { fav ->
                    val initials = fav.name.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercaseChar().toString() }
                        .ifEmpty { "?" }

                    Surface(
                        color = glassCardColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, glassBorderColor, CircleShape)
                            .combinedClickable(
                                onClick = { dialDirect(fav.name, fav.phoneNumber) },
                                onLongClick = { openWhatsAppDirect(fav.name, fav.phoneNumber) }
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(theme.primaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = fav.name.substringBefore(" "),
                                color = theme.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    color = glassCardColor,
                    shape = CircleShape,
                    modifier = Modifier
                        .border(1.dp, glassBorderColor, CircleShape)
                        .combinedClickable(
                            onClick = {
                                if (favoriteContacts.size < MAX_FAVORITE_CONTACTS) {
                                    contactPickerLauncher.launch(null)
                                } else {
                                    showAddFavContactDialog = true
                                }
                            },
                            onLongClick = { showAddFavContactDialog = true }
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Hızlı Kişi", tint = theme.primaryAccent, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (favoriteContacts.isEmpty()) "Kişi Ekle" else "${favoriteContacts.size}/$MAX_FAVORITE_CONTACTS",
                            color = theme.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (showWordCard) {
                    Surface(
                        color = glassCardColor,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.border(1.dp, glassBorderColor, RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column {
                                Text(
                                    text = "${currentWord.word} • ${currentWord.lang}",
                                    color = theme.primaryAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentWord.meaning,
                                    color = theme.textPrimary,
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Telaffuz",
                                tint = theme.secondaryAccent,
                                modifier = Modifier
                                    .size(17.dp)
                                    .clickable {
                                        tts?.speak(currentWord.reading, TextToSpeech.QUEUE_FLUSH, null, null)
                                    }
                            )
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Sonraki Kelime",
                                tint = theme.textSecondary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { wordOffset += 1 }
                            )
                        }
                    }
                }
            }

            // 3. iOS BUZLU CAM ANA EKRAN IZGARASI (4 SÜTUNLU BÜYÜK SİMGELER + KESİN SEKME AYRIMI)
            Surface(
                color = glassCardColor,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, glassBorderColor, RoundedCornerShape(24.dp))
                    .animateContentSize()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    isGridExpanded = !isGridExpanded
                                    prefs.edit().putBoolean("grid_expanded", isGridExpanded).apply()
                                }
                                .padding(vertical = 2.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = "$selectedCategory (${displayedApps.size + displayedWebShortcuts.size})",
                                color = theme.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (isGridExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = theme.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "+ Sekme",
                                color = Color(0xFFFF9F0A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { showAddCategoryDialog = true }
                            )
                            Text(
                                "+ Web",
                                color = theme.secondaryAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { showAddWebDialog = true }
                            )
                            Text(
                                "+ Uygulama",
                                color = theme.primaryAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { showAppDrawer = true }
                            )
                        }
                    }

                    // iOS Tarzı Yuvarlak Kategori Sekmeleri
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isAllSelected = selectedCategory == "Tümü"
                        Surface(
                            color = if (isAllSelected) theme.primaryAccent else glassSurfaceColor,
                            shape = CircleShape,
                            modifier = Modifier
                                .border(1.dp, if (isAllSelected) theme.primaryAccent else glassBorderColor, CircleShape)
                                .clickable { selectedCategory = "Tümü" }
                        ) {
                            Text(
                                text = "✨ Tümü",
                                color = if (isAllSelected) Color.White else theme.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                            )
                        }

                        categoryTabs.forEach { tab ->
                            val isSelected = selectedCategory == tab.name
                            Surface(
                                color = if (isSelected) theme.primaryAccent else glassSurfaceColor,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, if (isSelected) theme.primaryAccent else glassBorderColor, CircleShape)
                                    .combinedClickable(
                                        onClick = { selectedCategory = tab.name },
                                        onLongClick = { editingTab = tab }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (tab.icon.isNotBlank()) {
                                        Text(text = tab.icon, fontSize = 13.sp)
                                    }
                                    Text(
                                        text = tab.name,
                                        color = if (isSelected) Color.White else theme.textSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    if (displayedApps.isEmpty() && displayedWebShortcuts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(glassSurfaceColor.copy(alpha = 0.5f))
                                .border(1.dp, glassBorderColor, RoundedCornerShape(16.dp))
                                .clickable { showAppDrawer = true }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = theme.primaryAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "\"$selectedCategory\" sekmesine + Uygulama veya + Web ekleyin",
                                    color = theme.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        val gridMaxHeight = when {
                            !hasActiveChat && isGridExpanded -> 430.dp
                            isGridExpanded -> 250.dp
                            else -> 105.dp
                        }

                        // 4 SÜTUNLU BÜYÜK iPHONE SİMGE IZGARASI
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.heightIn(max = gridMaxHeight),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayedApps, key = { it.packageName }) { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .combinedClickable(
                                            onClick = { launchApp(app.packageName) },
                                            onLongClick = { appCategoryPickerTarget = app }
                                        )
                                        .padding(vertical = 2.dp)
                                ) {
                                    Image(
                                        painter = rememberDrawablePainter(drawable = app.icon),
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .shadow(4.dp, RoundedCornerShape(16.dp))
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = app.label,
                                        color = theme.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            items(displayedWebShortcuts, key = { it.id }) { web ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .combinedClickable(
                                            onClick = { openWebUrl(web.url) },
                                            onLongClick = {
                                                saveWebShortcutList(webShortcuts.filterNot { it.id == web.id })
                                                Toast.makeText(context, "${web.title} silindi", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        .padding(vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .shadow(4.dp, RoundedCornerShape(16.dp))
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(glassSurfaceColor)
                                            .border(1.dp, theme.primaryAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(web.emoji, fontSize = 26.sp)
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = web.title,
                                        color = theme.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. DİNAMİK iMESSAGE TARZI SOHBET GEÇMİŞİ (Sadece mesaj yazılınca açılır)
            if (hasActiveChat) {
                Surface(
                    color = glassCardColor,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .border(1.dp, glassBorderColor, RoundedCornerShape(22.dp))
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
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
                                        msg.isSystem -> theme.primaryAccent.copy(alpha = 0.16f)
                                        msg.isUser -> theme.userBubble
                                        else -> theme.aiBubble
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .widthIn(max = 310.dp)
                                        .border(
                                            width = if (!msg.isUser && !msg.isSystem) 1.dp else 0.dp,
                                            color = if (!msg.isUser && !msg.isSystem) glassBorderColor else Color.Transparent,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        if (msg.hasImage) {
                                            Text(
                                                "🖼️ [Görsel Eklendi]",
                                                color = if (msg.isUser) Color.White else theme.primaryAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                        }
                                        if (!msg.attachmentName.isNullOrBlank()) {
                                            Text(
                                                "📄 [${msg.attachmentName}]",
                                                color = if (msg.isUser) Color.White else theme.primaryAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                        }
                                        Text(
                                            text = msg.text,
                                            color = when {
                                                msg.isSystem -> theme.primaryAccent
                                                msg.isUser -> Color.White
                                                else -> theme.textPrimary
                                            },
                                            fontSize = if (msg.isSystem) 12.sp else 14.sp
                                        )
                                        if (!msg.isUser && !msg.isSystem) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "Kopyala",
                                                    tint = theme.textSecondary,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { copyToClipboard(msg.text) }
                                                )
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = "Paylaş",
                                                    tint = theme.textSecondary,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { shareText(msg.text) }
                                                )
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "Sesli Dinle",
                                                    tint = theme.textSecondary,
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
                                Text(
                                    if (enableWebSearch) "Gemini araştırıyor..." else "Gemini düşünüyor...",
                                    color = theme.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // 5. HIZLI KOMUT ÇİPLERİ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                quickChips.forEach { chip ->
                    Surface(
                        color = glassCardColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, glassBorderColor, CircleShape)
                            .clickable {
                                if (chip.sendImmediately) {
                                    handleUserQuery(chip.promptText)
                                } else {
                                    chatInput = chip.promptText
                                }
                            }
                    ) {
                        Text(
                            text = chip.label,
                            color = theme.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
                Surface(
                    color = theme.primaryAccent.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier
                        .border(1.dp, theme.primaryAccent, CircleShape)
                        .clickable { showSettingsDialog = true }
                ) {
                    Text(
                        text = "+ Buton",
                        color = theme.primaryAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }

            // 6. EKLENEN GÖRSEL VEYA PDF/TXT BELGE ÖNİZLEME
            AnimatedVisibility(visible = attachedBitmap != null || attachedDoc != null) {
                Surface(
                    color = glassCardColor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, glassBorderColor, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (attachedBitmap != null) {
                            Image(
                                bitmap = attachedBitmap!!.asImageBitmap(),
                                contentDescription = "Seçilen Görsel",
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Görsel hazır. Sorunu yaz veya gönder.",
                                color = theme.primaryAccent,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (attachedDoc != null) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = theme.primaryAccent, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "📄 ${attachedDoc!!.fileName} hazır.",
                                color = theme.primaryAccent,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        IconButton(
                            onClick = {
                                attachedBitmap = null
                                attachedDoc = null
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Kaldır", tint = Color(0xFFFF453A), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // 7. iMESSAGE TARZI İNCE VE UZUN MESAJ ÇUBUĞU
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(glassCardColor)
                        .border(1.dp, glassBorderColor, CircleShape)
                        .clickable { cameraLauncher.launch(null) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Kamera", tint = Color(0xFF30D158), modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(glassCardColor)
                        .border(1.dp, glassBorderColor, CircleShape)
                        .clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Image, contentDescription = "Galeri", tint = Color(0xFFBF5AF2), modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(glassCardColor)
                        .border(1.dp, glassBorderColor, CircleShape)
                        .clickable { documentLauncher.launch(arrayOf("application/pdf", "text/plain")) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Description, contentDescription = "Belge", tint = Color(0xFFFF9F0A), modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(glassCardColor)
                        .border(1.dp, glassBorderColor, CircleShape)
                        .clickable { startVoiceInput() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Sesli", tint = theme.primaryAccent, modifier = Modifier.size(15.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(glassCardColor)
                        .border(1.dp, glassBorderColor, CircleShape)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (chatInput.isEmpty()) {
                        Text(
                            text = "iMessage / Gemini Asistan...",
                            color = theme.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = theme.textPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(theme.primaryAccent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(theme.primaryAccent)
                        .clickable {
                            val q = chatInput
                            chatInput = ""
                            handleUserQuery(q)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder", tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }

            // 8. iPHONE ALT DOCK ÇUBUĞU (Telefon, Safari/Web, Notlarım, Uygulama Arşivi)
            Surface(
                color = glassCardColor,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, glassBorderColor, RoundedCornerShape(26.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosDockIcon(
                        icon = Icons.Default.Call,
                        label = "Telefon",
                        bgColor = Color(0xFF30D158),
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_DIAL))
                            } catch (_: Exception) {}
                        }
                    )
                    IosDockIcon(
                        icon = Icons.Default.EditNote,
                        label = if (notesList.isEmpty()) "Notlar" else "Not (${notesList.size})",
                        bgColor = Color(0xFFFFD60A),
                        iconTint = Color.Black,
                        onClick = { showNotesDialog = true }
                    )
                    IosDockIcon(
                        icon = Icons.Default.CameraAlt,
                        label = "Kamera",
                        bgColor = Color(0xFF636366),
                        onClick = { cameraLauncher.launch(null) }
                    )
                    IosDockIcon(
                        icon = Icons.Default.Apps,
                        label = "Arşiv",
                        bgColor = theme.primaryAccent,
                        onClick = { showAppDrawer = true }
                    )
                }
            }
        }
    }

    // 9A. YENİ ÖZEL SEKME OLUŞTURMA PENCERESİ (Simge Seçicili)
    if (showAddCategoryDialog) {
        var newTabName by remember { mutableStateOf("") }
        var selectedIcon by remember { mutableStateOf("📁") }

        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            containerColor = theme.cardBg,
            title = { Text("🗂️ Yeni Sekme Oluştur", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTabName,
                        onValueChange = { newTabName = it },
                        label = { Text("Sekme Adı (Örn: Banka, Alışveriş, Sınav)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                    Text("Sekme Simgesi Seçin:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TAB_ICON_PRESETS.forEach { preset ->
                            val isChosen = selectedIcon == preset
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isChosen) theme.primaryAccent else theme.surfaceBg)
                                    .border(1.dp, if (isChosen) theme.primaryAccent else theme.borderColor, RoundedCornerShape(10.dp))
                                    .clickable { selectedIcon = preset },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(preset, fontSize = 18.sp)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = selectedIcon,
                        onValueChange = { if (it.length <= 4) selectedIcon = it },
                        label = { Text("Veya Klavyeden Özel Emoji Girin") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val clean = newTabName.trim()
                    if (clean.isNotEmpty() && !clean.equals("Tümü", ignoreCase = true) && !categoryTabs.any { it.name.equals(clean, ignoreCase = true) }) {
                        val added = CategoryTab(clean, selectedIcon.ifBlank { "📁" }, isBuiltIn = false)
                        saveCategoryTabList(categoryTabs + added)
                        selectedCategory = clean
                        showAddCategoryDialog = false
                        Toast.makeText(context, "\"$clean\" sekmesi oluşturuldu", Toast.LENGTH_SHORT).show()
                    } else if (clean.isNotEmpty()) {
                        Toast.makeText(context, "Bu isimde bir sekme zaten var", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Oluştur")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("İptal", color = theme.textSecondary)
                }
            }
        )
    }

    // 9B. SEKME DÜZENLEME / SİMGE DEĞİŞTİRME / YER DEĞİŞTİRME PENCERESİ
    editingTab?.let { targetTab ->
        val currentIndex = categoryTabs.indexOfFirst { it.name == targetTab.name }
        var editedIcon by remember(targetTab) { mutableStateOf(targetTab.icon) }

        AlertDialog(
            onDismissRequest = { editingTab = null },
            containerColor = theme.cardBg,
            title = {
                Text("${editedIcon.ifBlank { "📁" }} \"${targetTab.name}\" Sekmesi", color = theme.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sekme Sırasını Değiştir:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (currentIndex > 0) {
                                    val mutable = categoryTabs.toMutableList()
                                    Collections.swap(mutable, currentIndex, currentIndex - 1)
                                    saveCategoryTabList(mutable)
                                    editingTab = mutable[currentIndex - 1]
                                }
                            },
                            enabled = currentIndex > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sola Taşı", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                if (currentIndex in 0 until categoryTabs.lastIndex) {
                                    val mutable = categoryTabs.toMutableList()
                                    Collections.swap(mutable, currentIndex, currentIndex + 1)
                                    saveCategoryTabList(mutable)
                                    editingTab = mutable[currentIndex + 1]
                                }
                            },
                            enabled = currentIndex in 0 until categoryTabs.lastIndex,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sağa Taşı", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    HorizontalDivider(color = theme.borderColor)

                    Text("Sekme Simgesi Seçin:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TAB_ICON_PRESETS.forEach { preset ->
                            val isChosen = editedIcon == preset
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isChosen) theme.primaryAccent else theme.surfaceBg)
                                    .border(1.dp, if (isChosen) theme.primaryAccent else theme.borderColor, RoundedCornerShape(10.dp))
                                    .clickable { editedIcon = preset },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(preset, fontSize = 18.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editedIcon,
                        onValueChange = { if (it.length <= 4) editedIcon = it },
                        label = { Text("Özel Emoji Simgesi") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )

                    if (!targetTab.isBuiltIn) {
                        TextButton(
                            onClick = {
                                saveCategoryTabList(categoryTabs.filterNot { it.name == targetTab.name })
                                if (selectedCategory == targetTab.name) selectedCategory = "Tümü"
                                editingTab = null
                                Toast.makeText(context, "\"${targetTab.name}\" sekmesi silindi", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🗑️ Bu Özel Sekmeyi Sil", color = Color(0xFFFF453A), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val updated = categoryTabs.map {
                        if (it.name == targetTab.name) it.copy(icon = editedIcon.trim().ifBlank { "📁" }) else it
                    }
                    saveCategoryTabList(updated)
                    editingTab = null
                    Toast.makeText(context, "Sekme güncellendi", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTab = null }) {
                    Text("Kapat", color = theme.textSecondary)
                }
            }
        )
    }

    // 9C. UYGULAMA SEKME SEÇİM / TAŞIMA / KALDIRMA PENCERESİ
    appCategoryPickerTarget?.let { targetApp ->
        val existingEntry = pinnedAppEntries.find { it.packageName == targetApp.packageName }
        AlertDialog(
            onDismissRequest = { appCategoryPickerTarget = null },
            containerColor = theme.cardBg,
            title = { Text("📱 ${targetApp.label}", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (existingEntry != null) "Şu anki sekmesi: ${existingEntry.category}\nTaşımak istediğiniz sekmeyi seçin:"
                        else "Bu uygulamayı hangi sekmeye eklemek istersiniz?",
                        color = theme.textSecondary,
                        fontSize = 12.sp
                    )
                    Column(
                        modifier = Modifier
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryTabs.forEach { tab ->
                            val isCurrent = existingEntry?.category.equals(tab.name, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isCurrent) theme.primaryAccent.copy(alpha = 0.22f) else theme.surfaceBg)
                                    .border(1.dp, if (isCurrent) theme.primaryAccent else theme.borderColor, RoundedCornerShape(10.dp))
                                    .clickable {
                                        assignAppToCategory(targetApp.packageName, tab.name)
                                        appCategoryPickerTarget = null
                                        Toast.makeText(context, "${targetApp.label} → ${tab.name} sekmesine eklendi", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(tab.icon, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tab.name,
                                    color = theme.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCurrent) {
                                    Text("✔ Seçili", color = theme.primaryAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (existingEntry != null) {
                        TextButton(
                            onClick = {
                                unpinApp(targetApp.packageName)
                                appCategoryPickerTarget = null
                                Toast.makeText(context, "${targetApp.label} ana ekrandan kaldırıldı", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🗑️ Ana Ekrandan Kaldır", color = Color(0xFFFF453A), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { appCategoryPickerTarget = null }) {
                    Text("Kapat", color = theme.primaryAccent)
                }
            }
        )
    }

    // 10. SIK KULLANILAN KİŞİLER YÖNETİM PENCERESİ
    if (showAddFavContactDialog) {
        AlertDialog(
            onDismissRequest = { showAddFavContactDialog = false },
            containerColor = theme.cardBg,
            title = { Text("📞 Hızlı Kişiler (${favoriteContacts.size}/$MAX_FAVORITE_CONTACTS)", color = theme.textPrimary) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Tek dokununca arama ekranı açılır, uzun basınca WhatsApp sohbeti başlar.",
                        color = theme.textSecondary,
                        fontSize = 12.sp
                    )
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(favoriteContacts, key = { it.id }) { fav ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.surfaceBg)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fav.name, color = theme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(fav.phoneNumber, color = theme.textSecondary, fontSize = 11.sp)
                                }
                                IconButton(onClick = {
                                    saveFavContactList(favoriteContacts.filterNot { it.id == fav.id })
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Kaldır", tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    if (favoriteContacts.size < MAX_FAVORITE_CONTACTS) {
                        Button(
                            onClick = {
                                showAddFavContactDialog = false
                                contactPickerLauncher.launch(null)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("+ Rehberden Kişi Seç")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddFavContactDialog = false }) {
                    Text("Kapat", color = theme.primaryAccent)
                }
            }
        )
    }

    // 11. NOTLARIM PENCERESİ
    if (showNotesDialog) {
        var newNoteInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNotesDialog = false },
            containerColor = theme.cardBg,
            title = { Text("📌 Hızlı Notlarım (${notesList.size})", color = theme.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 360.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newNoteInput,
                            onValueChange = { newNoteInput = it },
                            placeholder = { Text("Yeni not yaz...", fontSize = 13.sp, color = theme.textSecondary) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (newNoteInput.isNotBlank()) {
                                    val dateStr = SimpleDateFormat("d MMM HH:mm", Locale("tr")).format(Date())
                                    saveNotesList(listOf(NoteItem(UUID.randomUUID().toString(), newNoteInput.trim(), dateStr)) + notesList)
                                    newNoteInput = ""
                                }
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.primaryAccent)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Ekle", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (notesList.isEmpty()) {
                        Text("Henüz kayıtlı not yok. Sohbette 'Not al: ...' yazarak da ekleyebilirsin.", color = theme.textSecondary, fontSize = 12.sp)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(notesList, key = { it.id }) { note ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(theme.surfaceBg)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(note.text, color = theme.textPrimary, fontSize = 13.sp)
                                        Text(note.date, color = theme.textSecondary, fontSize = 10.sp)
                                    }
                                    IconButton(onClick = {
                                        saveNotesList(notesList.filterNot { it.id == note.id })
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotesDialog = false }) {
                    Text("Kapat", color = theme.primaryAccent)
                }
            }
        )
    }

    // 12. TÜM UYGULAMALAR ARŞİVİ (App Library Tarzı)
    if (showAppDrawer) {
        ModalBottomSheet(
            onDismissRequest = {
                showAppDrawer = false
                searchQuery = ""
            },
            containerColor = theme.cardBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.85f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    "Uygulama Arşivi (${allApps.size})",
                    color = theme.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "İstediğiniz sekmeye eklemek için ★ simgesine dokunun.",
                    color = theme.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Uygulama ara...", color = theme.textSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = theme.textSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimary,
                        unfocusedTextColor = theme.textPrimary,
                        focusedBorderColor = theme.primaryAccent,
                        unfocusedBorderColor = theme.borderColor
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                val filteredApps = remember(allApps, searchQuery) {
                    if (searchQuery.isBlank()) allApps
                    else allApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredApps) { app ->
                        val pinnedEntry = pinnedAppEntries.find { it.packageName == app.packageName }
                        val isPinned = pinnedEntry != null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(theme.surfaceBg)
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
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = theme.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (pinnedEntry != null) {
                                    Text(
                                        text = "📌 ${pinnedEntry.category}",
                                        color = theme.primaryAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(onClick = {
                                if (!isPinned && selectedCategory != "Tümü") {
                                    assignAppToCategory(app.packageName, selectedCategory)
                                    Toast.makeText(context, "${app.label} → $selectedCategory sekmesine eklendi", Toast.LENGTH_SHORT).show()
                                } else {
                                    appCategoryPickerTarget = app
                                }
                            }) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Sekmeye Sabitle",
                                    tint = if (isPinned) Color(0xFFFF9F0A) else theme.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 13. ÖZEL WEB KISAYOLU EKLEME PENCERESİ
    if (showAddWebDialog) {
        var title by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("🌐") }
        var url by remember { mutableStateOf("") }
        val webCategories = remember(categoryTabs) {
            categoryTabs.map { it.name }
        }
        var category by remember {
            mutableStateOf(
                if (selectedCategory in webCategories) selectedCategory else (webCategories.firstOrNull() ?: "Araçlar")
            )
        }

        AlertDialog(
            onDismissRequest = { showAddWebDialog = false },
            containerColor = theme.cardBg,
            title = { Text("🌐 Web Kısayolu Ekle", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Kısayol Adı (Örn: Sınavım)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { if (it.length <= 4) emoji = it },
                        label = { Text("Emoji İkonu (Örn: 📚, 🚀)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Web Adresi (https://...)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        webCategories.forEach { cat ->
                            val tabIcon = categoryTabs.find { it.name == cat }?.icon ?: ""
                            Surface(
                                color = if (category == cat) theme.primaryAccent else theme.surfaceBg,
                                shape = CircleShape,
                                modifier = Modifier.clickable { category = cat }
                            ) {
                                Text(
                                    text = "$tabIcon $cat".trim(),
                                    color = if (category == cat) Color.White else theme.textPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            saveWebShortcutList(getDefaultWebShortcuts())
                            showAddWebDialog = false
                            Toast.makeText(context, "16 varsayılan link yenilendi", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔄 16 Varsayılan Linki Geri Yükle", color = theme.primaryAccent, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && url.isNotBlank()) {
                        val newShortcut = WebShortcut(
                            id = UUID.randomUUID().toString(),
                            title = title.trim(),
                            emoji = emoji.ifBlank { "🌐" },
                            url = url.trim(),
                            category = category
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
                    Text("İptal", color = theme.textSecondary)
                }
            }
        )
    }

    // 14. AYARLAR PENCERESİ
    if (showSettingsDialog) {
        var tempKey by remember { mutableStateOf(apiKey) }
        var tempModel by remember { mutableStateOf(selectedModel) }
        var tempSystemPrompt by remember { mutableStateOf(systemPrompt) }
        var tempThemeId by remember { mutableStateOf(selectedThemeId) }
        var tempCity by remember { mutableStateOf(cityName) }
        var tempAutoSpeak by remember { mutableStateOf(autoSpeak) }
        var tempWallpaper by remember { mutableStateOf(useWallpaper) }
        var tempWebSearch by remember { mutableStateOf(enableWebSearch) }
        var tempShowWordCard by remember { mutableStateOf(showWordCard) }
        var tempWordLang by remember { mutableStateOf(wordLangFilter) }

        var newChipLabel by remember { mutableStateOf("") }
        var newChipPrompt by remember { mutableStateOf("") }
        var newChipAutoSend by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = theme.cardBg,
            title = { Text("⚙️ AI Hub Ayarları & Tema", color = theme.textPrimary) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🎨 Tema Rengi Seçin:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    APP_THEMES.forEach { itemTheme ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (tempThemeId == itemTheme.id) theme.primaryAccent.copy(alpha = 0.2f) else theme.surfaceBg)
                                .clickable {
                                    tempThemeId = itemTheme.id
                                    selectedThemeId = itemTheme.id
                                    prefs.edit().putString("app_theme_id", itemTheme.id).apply()
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(itemTheme.previewColor)
                                    .border(1.dp, Color.Gray, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(itemTheme.name, color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            RadioButton(
                                selected = tempThemeId == itemTheme.id,
                                onClick = {
                                    tempThemeId = itemTheme.id
                                    selectedThemeId = itemTheme.id
                                    prefs.edit().putString("app_theme_id", itemTheme.id).apply()
                                }
                            )
                        }
                    }

                    HorizontalDivider(color = theme.borderColor)

                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text("Gemini API Anahtarı") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )

                    OutlinedTextField(
                        value = tempCity,
                        onValueChange = { tempCity = it },
                        label = { Text("Hava Durumu Şehri (Örn: Ankara, Trabzon)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )

                    OutlinedTextField(
                        value = tempSystemPrompt,
                        onValueChange = { tempSystemPrompt = it },
                        label = { Text("🧠 Gemini Sistem Talimatı (Persona)") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )

                    Text("📖 Günlük Kelime Kartı Dili:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tümü", "İngilizce", "Latince", "Farsça").forEach { lang ->
                            Surface(
                                color = if (tempWordLang == lang) theme.primaryAccent else theme.surfaceBg,
                                shape = CircleShape,
                                modifier = Modifier.clickable { tempWordLang = lang }
                            ) {
                                Text(
                                    text = lang,
                                    color = if (tempWordLang == lang) Color.White else theme.textPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Günlük Kelime Kartını Göster", color = theme.textPrimary, fontSize = 12.sp)
                        Switch(checked = tempShowWordCard, onCheckedChange = { tempShowWordCard = it })
                    }

                    Text("Model Seçimi:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    FREE_TIER_MODELS.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (tempModel == option.id) theme.primaryAccent.copy(alpha = 0.2f) else theme.surfaceBg)
                                .clickable { tempModel = option.id }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = tempModel == option.id, onClick = { tempModel = option.id })
                            Column {
                                Text(option.title, color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text(option.subtitle, color = theme.textSecondary, fontSize = 10.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Canlı Google İnternet Araması", color = theme.textPrimary, fontSize = 12.sp)
                        Switch(checked = tempWebSearch, onCheckedChange = { tempWebSearch = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Yanıtları Otomatik Sesli Oku", color = theme.textPrimary, fontSize = 12.sp)
                        Switch(checked = tempAutoSpeak, onCheckedChange = { tempAutoSpeak = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Telefon Duvar Kağıdını Göster", color = theme.textPrimary, fontSize = 12.sp)
                        Switch(checked = tempWallpaper, onCheckedChange = { tempWallpaper = it })
                    }

                    HorizontalDivider(color = theme.borderColor)
                    Text("Yedekleme & Geri Yükleme:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val backupJson = exportBackupJson(prefs)
                                copyToClipboard(backupJson)
                                Toast.makeText(context, "Tüm ayarlar ve notlar panoya yedeklendi", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("📋 Yedekle", fontSize = 11.sp, color = theme.primaryAccent)
                        }
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val pasted = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
                                if (!pasted.isNullOrBlank() && importBackupJson(prefs, pasted)) {
                                    apiKey = prefs.getString("gemini_api_key", "") ?: ""
                                    tempKey = apiKey
                                    selectedModel = prefs.getString("gemini_model", "gemini-2.5-flash-lite") ?: "gemini-2.5-flash-lite"
                                    tempModel = selectedModel
                                    systemPrompt = prefs.getString("gemini_system_prompt", DEFAULT_SYSTEM_PROMPT) ?: DEFAULT_SYSTEM_PROMPT
                                    tempSystemPrompt = systemPrompt
                                    cityName = prefs.getString("weather_city", "Ankara") ?: "Ankara"
                                    tempCity = cityName
                                    webShortcuts = loadWebShortcuts(prefs)
                                    quickChips = loadQuickChips(prefs)
                                    notesList = loadNotes(prefs)
                                    favoriteContacts = loadFavoriteContacts(prefs)
                                    categoryTabs = loadCategoryTabs(prefs)
                                    pinnedAppEntries = loadPinnedAppEntries(prefs)
                                    Toast.makeText(context, "✅ Yedek başarıyla geri yüklendi", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Panoda geçerli bir AI Hub yedeği bulunamadı", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("📥 Geri Yükle", fontSize = 11.sp, color = Color(0xFF30D158))
                        }
                    }

                    HorizontalDivider(color = theme.borderColor)
                    Text("Alt Çubuk Hızlı Butonları:", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    quickChips.forEach { chip ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.surfaceBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(chip.label, color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(chip.promptText, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = { saveQuickChipList(quickChips.filterNot { it.id == chip.id }) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color(0xFFFF453A), modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newChipLabel,
                        onValueChange = { newChipLabel = it },
                        label = { Text("Yeni Buton Adı (Örn: ☕ Mola Fikri)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                    OutlinedTextField(
                        value = newChipPrompt,
                        onValueChange = { newChipPrompt = it },
                        label = { Text("Gönderilecek Komut Metni") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Dokununca Anında Gönder", color = theme.textSecondary, fontSize = 11.sp)
                        Switch(checked = newChipAutoSend, onCheckedChange = { newChipAutoSend = it })
                    }
                    Button(
                        onClick = {
                            if (newChipLabel.isNotBlank() && newChipPrompt.isNotBlank()) {
                                val added = QuickPromptChip(
                                    id = UUID.randomUUID().toString(),
                                    label = newChipLabel.trim(),
                                    promptText = newChipPrompt.trim(),
                                    sendImmediately = newChipAutoSend
                                )
                                saveQuickChipList(quickChips + added)
                                newChipLabel = ""
                                newChipPrompt = ""
                                Toast.makeText(context, "${added.label} eklendi", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Yeni Hızlı Buton Ekle", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim()
                    selectedModel = tempModel.trim()
                    systemPrompt = tempSystemPrompt.trim().ifBlank { DEFAULT_SYSTEM_PROMPT }
                    selectedThemeId = tempThemeId
                    cityName = tempCity.trim().ifBlank { "Ankara" }
                    autoSpeak = tempAutoSpeak
                    useWallpaper = tempWallpaper
                    enableWebSearch = tempWebSearch
                    showWordCard = tempShowWordCard
                    wordLangFilter = tempWordLang
                    prefs.edit()
                        .putString("gemini_api_key", apiKey)
                        .putString("gemini_model", selectedModel)
                        .putString("gemini_system_prompt", systemPrompt)
                        .putString("app_theme_id", selectedThemeId)
                        .putString("weather_city", cityName)
                        .putBoolean("auto_speak", autoSpeak)
                        .putBoolean("use_wallpaper", useWallpaper)
                        .putBoolean("enable_web_search", enableWebSearch)
                        .putBoolean("show_word_card", showWordCard)
                        .putString("word_lang_filter", wordLangFilter)
                        .apply()
                    showSettingsDialog = false
                    Toast.makeText(context, "Ayarlar Kaydedildi", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("İptal", color = theme.textSecondary)
                }
            }
        )
    }
}

@Composable
fun IosDockIcon(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    iconTint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(4.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray
        )
    }
}

// YARDIMCI FONKSİYONLAR

fun savePinnedAppEntries(prefs: android.content.SharedPreferences, list: List<PinnedAppEntry>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("packageName", it.packageName)
            put("category", it.category)
        })
    }
    prefs.edit().putString("pinned_apps_v10_json", arr.toString()).apply()
}

fun loadPinnedAppEntries(prefs: android.content.SharedPreferences): List<PinnedAppEntry> {
    val rawV10 = prefs.getString("pinned_apps_v10_json", null)
    if (rawV10 != null) {
        return try {
            val arr = JSONArray(rawV10)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                PinnedAppEntry(
                    packageName = obj.getString("packageName"),
                    category = obj.optString("category", "Uygulamalar")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    val legacySet = prefs.getStringSet("pinned_apps", emptySet()) ?: emptySet()
    val migrated = legacySet.map { PinnedAppEntry(it, "Uygulamalar") }
    if (migrated.isNotEmpty()) {
        savePinnedAppEntries(prefs, migrated)
    }
    return migrated
}

fun saveCategoryTabs(prefs: android.content.SharedPreferences, list: List<CategoryTab>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("name", it.name)
            put("icon", it.icon)
            put("isBuiltIn", it.isBuiltIn)
        })
    }
    prefs.edit().putString("category_tabs_v9_json", arr.toString()).apply()
}

fun loadCategoryTabs(prefs: android.content.SharedPreferences): List<CategoryTab> {
    val rawV9 = prefs.getString("category_tabs_v9_json", null)
    if (rawV9 != null) {
        return try {
            val arr = JSONArray(rawV9)
            if (arr.length() == 0) return getDefaultCategoryTabs()
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                CategoryTab(
                    name = obj.getString("name"),
                    icon = obj.optString("icon", "📁"),
                    isBuiltIn = obj.optBoolean("isBuiltIn", false)
                )
            }
        } catch (e: Exception) {
            getDefaultCategoryTabs()
        }
    }

    val legacyRaw = prefs.getString("custom_categories_json", null)
    val base = getDefaultCategoryTabs().toMutableList()
    if (legacyRaw != null) {
        try {
            val legacyArr = JSONArray(legacyRaw)
            for (i in 0 until legacyArr.length()) {
                val name = legacyArr.getString(i)
                if (base.none { it.name.equals(name, ignoreCase = true) }) {
                    base.add(CategoryTab(name, "📁", isBuiltIn = false))
                }
            }
        } catch (_: Exception) {}
    }
    saveCategoryTabs(prefs, base)
    return base
}

fun evaluateSimpleMath(expr: String): Double? {
    return try {
        object : Any() {
            var pos = -1
            var ch = 0
            fun nextChar() {
                ch = if (++pos < expr.length) expr[pos].code else -1
            }
            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }
            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expr.length) throw RuntimeException("Unexpected")
                return x
            }
            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+'.code) -> x += parseTerm()
                        eat('-'.code) -> x -= parseTerm()
                        else -> return x
                    }
                }
            }
            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*'.code) -> x *= parseFactor()
                        eat('/'.code) -> x /= parseFactor()
                        else -> return x
                    }
                }
            }
            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()
                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                    while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                    x = expr.substring(startPos, pos).toDouble()
                } else {
                    throw RuntimeException("Unexpected")
                }
                return x
            }
        }.parse()
    } catch (e: Exception) {
        null
    }
}

suspend fun extractDocumentFromUri(context: Context, uri: Uri): AttachedDocument? = withContext(Dispatchers.IO) {
    try {
        var fileName = "belge"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIdx >= 0) {
                fileName = cursor.getString(nameIdx) ?: "belge"
            }
        }
        val mime = context.contentResolver.getType(uri) ?: ""
        if (mime == "application/pdf" || fileName.lowercase(Locale.US).endsWith(".pdf")) {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@withContext null
            val pagesBase64 = mutableListOf<String>()
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val maxPages = minOf(renderer.pageCount, 4)
                    for (i in 0 until maxPages) {
                        renderer.openPage(i).use { page ->
                            val scale = 1.5f
                            val w = (page.width * scale).toInt().coerceAtMost(1200)
                            val h = (page.height * scale).toInt().coerceAtMost(1600)
                            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                            Canvas(bmp).drawColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            pagesBase64.add(bitmapToBase64(bmp))
                            bmp.recycle()
                        }
                    }
                }
            }
            if (pagesBase64.isEmpty()) null else AttachedDocument(fileName, null, pagesBase64)
        } else {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
            if (text.isBlank()) null else AttachedDocument(fileName, text, emptyList())
        }
    } catch (e: Exception) {
        null
    }
}

fun resolvePickedContact(context: Context, contactUri: Uri): ContactMatch? {
    return try {
        context.contentResolver.query(contactUri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                val contactId = if (idIdx >= 0) cursor.getString(idIdx) else return null
                val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "Kişi" else "Kişi"

                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(contactId),
                    null
                )?.use { phoneCursor ->
                    if (phoneCursor.moveToFirst()) {
                        val numIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val phone = if (numIdx >= 0) phoneCursor.getString(numIdx)?.trim() ?: "" else ""
                        if (phone.isNotEmpty()) {
                            return ContactMatch(name, phone)
                        }
                    }
                }
            }
        }
        null
    } catch (e: Exception) {
        null
    }
}

fun formatPhoneForWhatsApp(rawPhone: String): String {
    var digits = rawPhone.replace(Regex("[^0-9]"), "")
    if (digits.startsWith("00")) {
        digits = digits.substring(2)
    } else if (digits.startsWith("0") && digits.length == 11) {
        digits = "90" + digits.substring(1)
    } else if (digits.length == 10 && digits.startsWith("5")) {
        digits = "90$digits"
    }
    return digits
}

fun normalizeTurkishForSearch(input: String): String {
    return input
        .lowercase(Locale("tr"))
        .replace('ı', 'i')
        .replace('ğ', 'g')
        .replace('ü', 'u')
        .replace('ş', 's')
        .replace('ö', 'o')
        .replace('ç', 'c')
        .replace(Regex("[^a-z0-9\\s]"), "")
        .trim()
}

fun findContactByName(context: Context, queryName: String): ContactMatch? {
    return try {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        val trLocale = Locale("tr")
        val rawLower = queryName.lowercase(trLocale).trim()
        val stemLower = rawLower.replace(Regex("(mı|mi|mu|mü|yı|yi|yu|yü|ı|i|u|ü)$"), "")

        val normQuery = normalizeTurkishForSearch(queryName)
        val normStem = normalizeTurkishForSearch(stemLower)

        val allMatches = mutableListOf<ContactMatch>()

        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val fullName = if (nameIndex >= 0) cursor.getString(nameIndex)?.trim() ?: "" else ""
                val number = if (numIndex >= 0) cursor.getString(numIndex)?.trim() ?: "" else ""
                if (fullName.isNotEmpty() && number.isNotEmpty()) {
                    allMatches.add(ContactMatch(fullName, number))
                }
            }
        }

        allMatches.firstOrNull { it.name.lowercase(trLocale) == rawLower }?.let { return it }

        allMatches.firstOrNull {
            val n = normalizeTurkishForSearch(it.name)
            n == normQuery || (normStem.length >= 3 && n == normStem) || n.startsWith("$normQuery ")
        }?.let { return it }

        allMatches.firstOrNull {
            val n = normalizeTurkishForSearch(it.name)
            n.contains(normQuery) || (normStem.length >= 3 && n.contains(normStem))
        }
    } catch (e: Exception) {
        null
    }
}

fun saveFavoriteContacts(prefs: android.content.SharedPreferences, list: List<FavoriteContact>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("id", it.id)
            put("name", it.name)
            put("phoneNumber", it.phoneNumber)
        })
    }
    prefs.edit().putString("favorite_contacts_json", arr.toString()).apply()
}

fun loadFavoriteContacts(prefs: android.content.SharedPreferences): List<FavoriteContact> {
    val raw = prefs.getString("favorite_contacts_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            FavoriteContact(obj.getString("id"), obj.getString("name"), obj.getString("phoneNumber"))
        }
    } catch (e: Exception) {
        emptyList()
    }
}

fun exportBackupJson(prefs: android.content.SharedPreferences): String {
    return JSONObject().apply {
        put("aihub_backup_v1", true)
        put("gemini_api_key", prefs.getString("gemini_api_key", ""))
        put("gemini_model", prefs.getString("gemini_model", "gemini-2.5-flash-lite"))
        put("gemini_system_prompt", prefs.getString("gemini_system_prompt", DEFAULT_SYSTEM_PROMPT))
        put("app_theme_id", prefs.getString("app_theme_id", "ios_dark"))
        put("weather_city", prefs.getString("weather_city", "Ankara"))
        put("web_shortcuts_json", prefs.getString("web_shortcuts_json", "[]"))
        put("quick_chips_json", prefs.getString("quick_chips_json", "[]"))
        put("notes_json", prefs.getString("notes_json", "[]"))
        put("favorite_contacts_json", prefs.getString("favorite_contacts_json", "[]"))
        put("category_tabs_v9_json", prefs.getString("category_tabs_v9_json", "[]"))
        put("pinned_apps_v10_json", prefs.getString("pinned_apps_v10_json", "[]"))
    }.toString()
}

fun importBackupJson(prefs: android.content.SharedPreferences, jsonStr: String): Boolean {
    return try {
        val obj = JSONObject(jsonStr)
        if (!obj.optBoolean("aihub_backup_v1", false)) return false
        val editor = prefs.edit()
            .putString("gemini_api_key", obj.optString("gemini_api_key", ""))
            .putString("gemini_model", obj.optString("gemini_model", "gemini-2.5-flash-lite"))
            .putString("gemini_system_prompt", obj.optString("gemini_system_prompt", DEFAULT_SYSTEM_PROMPT))
            .putString("app_theme_id", obj.optString("app_theme_id", "ios_dark"))
            .putString("weather_city", obj.optString("weather_city", "Ankara"))
            .putString("web_shortcuts_json", obj.optString("web_shortcuts_json", "[]"))
            .putString("quick_chips_json", obj.optString("quick_chips_json", "[]"))
            .putString("notes_json", obj.optString("notes_json", "[]"))
            .putString("favorite_contacts_json", obj.optString("favorite_contacts_json", "[]"))
            .putBoolean("defaults_seeded_v2", true)

        if (obj.has("pinned_apps_v10_json")) {
            editor.putString("pinned_apps_v10_json", obj.optString("pinned_apps_v10_json", "[]"))
        } else if (obj.has("pinned_apps")) {
            val pinnedArr = obj.optJSONArray("pinned_apps")
            val pinnedSet = mutableSetOf<String>()
            if (pinnedArr != null) {
                for (i in 0 until pinnedArr.length()) {
                    pinnedSet.add(pinnedArr.getString(i))
                }
            }
            editor.remove("pinned_apps_v10_json")
            editor.putStringSet("pinned_apps", pinnedSet)
        }

        if (obj.has("category_tabs_v9_json")) {
            editor.putString("category_tabs_v9_json", obj.optString("category_tabs_v9_json", "[]"))
        } else if (obj.has("custom_categories_json")) {
            editor.remove("category_tabs_v9_json")
            editor.putString("custom_categories_json", obj.optString("custom_categories_json", "[]"))
        }
        editor.apply()
        true
    } catch (e: Exception) {
        false
    }
}

@SuppressLint("MissingPermission")
fun loadSystemWallpaperSafely(context: Context): Drawable? {
    return try {
        WallpaperManager.getInstance(context).drawable
    } catch (e: Exception) {
        null
    }
}

suspend fun fetchWeatherInfo(city: String): String = withContext(Dispatchers.IO) {
    try {
        val encoded = URLEncoder.encode(city, "UTF-8")
        val url = URL("https://wttr.in/$encoded?format=%c%t")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        conn.setRequestProperty("User-Agent", "curl/7.68.0")
        val text = conn.inputStream.bufferedReader().use { it.readText() }.trim()
        if (text.isNotEmpty() && text.length < 25) text else "🌤️ --°C"
    } catch (e: Exception) {
        "🌤️ --°C"
    }
}

fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val ratio = maxDimension.toFloat() / maxOf(bitmap.width, bitmap.height)
    if (ratio >= 1f) return bitmap
    val newWidth = (bitmap.width * ratio).toInt()
    val newHeight = (bitmap.height * ratio).toInt()
    return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
}

fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    } catch (e: Exception) {
        null
    }
}

fun bitmapToBase64(bitmap: Bitmap): String {
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
    return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
}

fun saveQuickChips(prefs: android.content.SharedPreferences, list: List<QuickPromptChip>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("id", it.id)
            put("label", it.label)
            put("promptText", it.promptText)
            put("sendImmediately", it.sendImmediately)
        })
    }
    prefs.edit().putString("quick_chips_json", arr.toString()).apply()
}

fun loadQuickChips(prefs: android.content.SharedPreferences): List<QuickPromptChip> {
    val raw = prefs.getString("quick_chips_json", null) ?: return getDefaultQuickChips()
    return try {
        val arr = JSONArray(raw)
        if (arr.length() == 0) return getDefaultQuickChips()
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            QuickPromptChip(
                id = obj.getString("id"),
                label = obj.getString("label"),
                promptText = obj.getString("promptText"),
                sendImmediately = obj.optBoolean("sendImmediately", true)
            )
        }
    } catch (e: Exception) {
        getDefaultQuickChips()
    }
}

fun saveNotes(prefs: android.content.SharedPreferences, list: List<NoteItem>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("id", it.id)
            put("text", it.text)
            put("date", it.date)
        })
    }
    prefs.edit().putString("notes_json", arr.toString()).apply()
}

fun loadNotes(prefs: android.content.SharedPreferences): List<NoteItem> {
    val raw = prefs.getString("notes_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            NoteItem(obj.getString("id"), obj.getString("text"), obj.getString("date"))
        }
    } catch (e: Exception) {
        emptyList()
    }
}

fun saveWebShortcuts(prefs: android.content.SharedPreferences, list: List<WebShortcut>) {
    val arr = JSONArray()
    list.forEach {
        arr.put(JSONObject().apply {
            put("id", it.id)
            put("title", it.title)
            put("emoji", it.emoji)
            put("url", it.url)
            put("category", it.category)
        })
    }
    prefs.edit().putString("web_shortcuts_json", arr.toString()).putBoolean("defaults_seeded_v2", true).apply()
}

fun loadWebShortcuts(prefs: android.content.SharedPreferences): List<WebShortcut> {
    val raw = prefs.getString("web_shortcuts_json", null)
    val seededV2 = prefs.getBoolean("defaults_seeded_v2", false)

    if (raw == null || !seededV2) {
        val defaults = getDefaultWebShortcuts()
        saveWebShortcuts(prefs, defaults)
        return defaults
    }

    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            WebShortcut(
                id = obj.getString("id"),
                title = obj.getString("title"),
                emoji = obj.getString("emoji"),
                url = obj.getString("url"),
                category = obj.optString("category", "Araçlar")
            )
        }
    } catch (e: Exception) {
        getDefaultWebShortcuts()
    }
}

fun saveChatHistory(prefs: android.content.SharedPreferences, messages: List<ChatMessage>) {
    val arr = JSONArray()
    messages.takeLast(30).forEach {
        arr.put(JSONObject().apply {
            put("text", it.text)
            put("isUser", it.isUser)
            put("isSystem", it.isSystem)
            put("hasImage", it.hasImage)
            if (it.attachmentName != null) put("attachmentName", it.attachmentName)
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
                isSystem = obj.optBoolean("isSystem", false),
                hasImage = obj.optBoolean("hasImage", false),
                attachmentName = obj.optString("attachmentName", "").ifBlank { null }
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

suspend fun callGeminiApiMultimodal(
    apiKey: String,
    model: String,
    systemInstructionText: String,
    history: List<ChatMessage>,
    latestOverridePrompt: String,
    imageBitmap: Bitmap?,
    pdfPagesBase64: List<String>,
    useGoogleSearch: Boolean
): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        val filteredHistory = history.filter { !it.isSystem }.takeLast(12)
        val contentsArray = JSONArray()

        filteredHistory.forEachIndexed { index, msg ->
            val partsArray = JSONArray()
            val isLatestUser = (index == filteredHistory.lastIndex && msg.isUser)
            partsArray.put(JSONObject().put("text", if (isLatestUser) latestOverridePrompt else msg.text))

            if (isLatestUser && imageBitmap != null) {
                val base64Data = bitmapToBase64(imageBitmap)
                partsArray.put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", base64Data)
                        }
                    )
                )
            }

            if (isLatestUser && pdfPagesBase64.isNotEmpty()) {
                pdfPagesBase64.forEach { pageB64 ->
                    partsArray.put(
                        JSONObject().put(
                            "inlineData",
                            JSONObject().apply {
                                put("mimeType", "image/jpeg")
                                put("data", pageB64)
                            }
                        )
                    )
                }
            }

            contentsArray.put(JSONObject().apply {
                put("role", if (msg.isUser) "user" else "model")
                put("parts", partsArray)
            })
        }

        val requestBody = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstructionText)))
            })
            put("contents", contentsArray)
            if (useGoogleSearch) {
                put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            }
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

        val candidate = json.getJSONArray("candidates").getJSONObject(0)
        val mainText = candidate
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")

        val chunks = candidate.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
        val sources = mutableListOf<String>()
        if (chunks != null) {
            for (i in 0 until minOf(chunks.length(), 3)) {
                val webObj = chunks.optJSONObject(i)?.optJSONObject("web")
                val title = webObj?.optString("title")
                if (!title.isNullOrBlank() && !sources.contains(title)) {
                    sources.add(title)
                }
            }
        }

        if (sources.isNotEmpty()) {
            "$mainText\n\n🌐 Kaynaklar: ${sources.joinToString(" • ")}"
        } else {
            mainText
        }
    } catch (e: Exception) {
        "❌ Bağlantı hatası: ${e.localizedMessage}"
    }
}
