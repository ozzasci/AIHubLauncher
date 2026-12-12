package com.example.aihublauncher

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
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

data class AppInfo(val label: String, val packageName: String, val icon: Drawable)
data class PinnedAppEntry(val packageName: String, val category: String = "Uygulamalar")
data class CategoryTab(val name: String, val icon: String, val isBuiltIn: Boolean = false)
data class WebShortcut(val id: String, val title: String, val emoji: String, val url: String, val category: String = "Araçlar")
data class NoteItem(val id: String, val text: String, val date: String)
data class ChatMessage(val text: String, val isUser: Boolean, val isSystem: Boolean = false, val hasImage: Boolean = false, val attachmentName: String? = null)
data class ModelOption(val id: String, val title: String, val subtitle: String)
data class QuickPromptChip(val id: String, val label: String, val promptText: String, val sendImmediately: Boolean)
data class ContactMatch(val name: String, val phoneNumber: String)
data class FavoriteContact(val id: String, val name: String, val phoneNumber: String)
data class PendingContactAction(val type: String, val contactName: String, val messageBody: String = "")
data class WordEntry(val lang: String, val word: String, val reading: String, val meaning: String)
data class AttachedDocument(val fileName: String, val textContent: String?, val pdfPagesBase64: List<String> = emptyList())

sealed class HomeGridItem {
    data class App(val app: AppInfo) : HomeGridItem()
    data class Web(val web: WebShortcut) : HomeGridItem()
}

data class AppThemeColors(
    val id: String, val name: String, val previewColor: Color,
    val bgTop: Color, val bgMid: Color, val bgBottom: Color,
    val cardBg: Color, val surfaceBg: Color,
    val primaryAccent: Color, val secondaryAccent: Color,
    val textPrimary: Color, val textSecondary: Color,
    val borderColor: Color, val userBubble: Color, val aiBubble: Color,
    val isLight: Boolean = false
)

val APP_THEMES = listOf(
    AppThemeColors("ios_light", "🍏 iPhone Aydınlık (iOS 18)", Color(0xFFF2F2F7), Color(0xFFE5E5EA), Color(0xFFF2F2F7), Color(0xFFD1D1D6), Color(0xFFFFFFFF), Color(0xFFE5E5EA), Color(0xFF007AFF), Color(0xFF34C759), Color(0xFF000000), Color(0xFF3C3C43), Color(0xFFD1D1D6), Color(0xFF007AFF), Color(0xFFFFFFFF), true),
    AppThemeColors("ios_dark", "📱 iPhone Gece (Titanyum)", Color(0xFF1C1C1E), Color(0xFF000000), Color(0xFF1C1C1E), Color(0xFF0A0A0C), Color(0xFF1C1C1E), Color(0xFF2C2C2E), Color(0xFF0A84FF), Color(0xFF30D158), Color(0xFFFFFFFF), Color(0xFFAEAEB2), Color(0xFF38383A), Color(0xFF0A84FF), Color(0xFF2C2C2E)),
    AppThemeColors("ocean", "🌊 Okyanus Mavisi", Color(0xFF0C4A6E), Color(0xFF082F49), Color(0xFF0C4A6E), Color(0xFF082F49), Color(0xFF075985), Color(0xFF0369A1), Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFFF0F9FF), Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF0284C7), Color(0xFF075985)),
    AppThemeColors("emerald", "🌿 Zümrüt Yeşili", Color(0xFF065F46), Color(0xFF022C22), Color(0xFF064E3B), Color(0xFF022C22), Color(0xFF065F46), Color(0xFF047857), Color(0xFF34D399), Color(0xFF6EE7B7), Color(0xFFECFDF5), Color(0xFFA7F3D0), Color(0xFF059669), Color(0xFF059669), Color(0xFF065F46)),
    AppThemeColors("sunset", "🌅 Gün Batımı Moru", Color(0xFF581C87), Color(0xFF2E1065), Color(0xFF4C1D95), Color(0xFF3B0764), Color(0xFF5B21B6), Color(0xFF6D28D9), Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFFFAF5FF), Color(0xFFE9D5FF), Color(0xFF7C3AED), Color(0xFFDB2777), Color(0xFF5B21B6))
)

val FREE_TIER_MODELS = listOf(
    ModelOption("gemini-2.5-flash-lite", "Gemini 2.5 Flash-Lite", "En Yüksek Kota & Hız • Arama & Görsel"),
    ModelOption("gemini-2.5-flash", "Gemini 2.5 Flash", "Dengeli & Akıllı • Arama & Görsel"),
    ModelOption("gemini-2.0-flash", "Gemini 2.0 Flash", "Alternatif Hızlı Model")
)

val TAB_ICON_PRESETS = listOf("📁", "📱", "🎓", "🏛️", "🛠️", "🏦", "🛒", "💼", "🏠", "❤️", "🎮", "🎵", "📰", "✈️", "🩺", "⚖️")
const val MAX_FAVORITE_CONTACTS = 10
const val DEFAULT_SYSTEM_PROMPT = "Sen kullanıcının Android telefonundaki kişisel başlatıcı asistanısın. Kısa, net, samimi ve Türkçe cevap ver."

fun getDefaultCategoryTabs(): List<CategoryTab> = listOf(
    CategoryTab("Uygulamalar", "📱", true),
    CategoryTab("Eğitim", "🎓", true),
    CategoryTab("Kamu", "🏛️", true),
    CategoryTab("Araçlar", "🛠️", true)
)

val WORD_BANK = listOf(
    WordEntry("İngilizce", "Ephemeral", "efemerıl", "Kısa ömürlü, geçici"),
    WordEntry("İngilizce", "Ubiquitous", "yubikuitıs", "Her yerde bulunan, yaygın"),
    WordEntry("İngilizce", "Meticulous", "metikülus", "Titiz, kılı kırk yaran"),
    WordEntry("İngilizce", "Resilient", "rizilyınt", "Dirençli, çabuk toparlanan"),
    WordEntry("Latince", "Carpe Diem", "karpe diyem", "Günü yakala, anı değerlendir"),
    WordEntry("Latince", "Veni, Vidi, Vici", "veni vidi viki", "Geldim, gördüm, yendim"),
    WordEntry("Latince", "Status Quo", "status kuo", "Mevcut durum, süregelen düzen"),
    WordEntry("Farsça", "آسمان (Âsuman)", "âsuman", "Gökyüzü, sema"),
    WordEntry("Farsça", "خورشید (Hurşid)", "hurşid", "Güneş"),
    WordEntry("Farsça", "امید (Ümid)", "ümid", "Umut, beklenti"),
    WordEntry("Farsça", "دانش (Dâniş)", "dâniş", "Bilgi, ilim, irfan")
)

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
            LauncherHomeScreen(sharedText = incomingSharedText, onSharedTextConsumed = { incomingSharedText = null })
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }
    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() }?.let { incomingSharedText = it }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(sharedText: String? = null, onSharedTextConsumed: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("AIHubPrefs", Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { if (it == TextToSpeech.SUCCESS) engine?.language = Locale("tr", "TR") }
        tts = engine
        onDispose { engine.stop(); engine.shutdown() }
    }

    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var pinnedAppEntries by remember { mutableStateOf(loadPinnedAppEntries(prefs)) }
    var hiddenAppPackages by remember { mutableStateOf(loadHiddenPackages(prefs)) }
    var appUsageMap by remember { mutableStateOf(loadDailyAppUsage(prefs)) }
    var customDockPackages by remember { mutableStateOf(loadCustomDockPackages(prefs)) }
    var webShortcuts by remember { mutableStateOf(loadWebShortcuts(prefs)) }
    var quickChips by remember { mutableStateOf(loadQuickChips(prefs)) }
    var notesList by remember { mutableStateOf(loadNotes(prefs)) }
    var favoriteContacts by remember { mutableStateOf(loadFavoriteContacts(prefs)) }
    var categoryTabs by remember { mutableStateOf(loadCategoryTabs(prefs)) }

    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var selectedModel by remember { mutableStateOf(prefs.getString("gemini_model", "gemini-2.5-flash-lite") ?: "gemini-2.5-flash-lite") }
    var selectedThemeId by remember { mutableStateOf(prefs.getString("app_theme_id", "ios_dark") ?: "ios_dark") }
    var systemPrompt by remember { mutableStateOf(prefs.getString("gemini_system_prompt", DEFAULT_SYSTEM_PROMPT) ?: DEFAULT_SYSTEM_PROMPT) }
    var wordLangFilter by remember { mutableStateOf(prefs.getString("word_lang_filter", "Tümü") ?: "Tümü") }
    var cityName by remember { mutableStateOf(prefs.getString("weather_city", "Ankara") ?: "Ankara") }
    var autoSpeak by remember { mutableStateOf(prefs.getBoolean("auto_speak", false)) }
    var useWallpaper by remember { mutableStateOf(prefs.getBoolean("use_wallpaper", false)) }
    var enableWebSearch by remember { mutableStateOf(prefs.getBoolean("enable_web_search", true)) }
    var showWordCard by remember { mutableStateOf(prefs.getBoolean("show_word_card", true)) }
    var isGridExpanded by remember { mutableStateOf(prefs.getBoolean("grid_expanded", true)) }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var isFlashlightOn by remember { mutableStateOf(false) }
    var isGeminiPanelOpen by remember { mutableStateOf(false) }

    val theme = remember(selectedThemeId) { APP_THEMES.find { it.id == selectedThemeId } ?: APP_THEMES[1] }

    val filteredWords = remember(wordLangFilter) { if (wordLangFilter == "Tümü") WORD_BANK else WORD_BANK.filter { it.lang == wordLangFilter } }
    var wordOffset by remember { mutableIntStateOf(0) }
    val currentWord = remember(filteredWords, wordOffset) {
        val list = filteredWords.ifEmpty { WORD_BANK }
        list[(Calendar.getInstance().get(Calendar.DAY_OF_YEAR) + wordOffset) % list.size]
    }

    var showAppDrawer by remember { mutableStateOf(false) }
    var showHiddenInDrawer by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var qrDecodedResult by remember { mutableStateOf<String?>(null) }
    var isQrDecoding by remember { mutableStateOf(false) }
    var showAddWebDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingTab by remember { mutableStateOf<CategoryTab?>(null) }
    var editingWebShortcut by remember { mutableStateOf<WebShortcut?>(null) }
    var editingDockSlotIndex by remember { mutableStateOf<Int?>(null) }
    var dockSearchQuery by remember { mutableStateOf("") }
    var appCategoryPickerTarget by remember { mutableStateOf<AppInfo?>(null) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var isVoiceNoteProcessing by remember { mutableStateOf(false) }
    var showAddFavContactDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var universalContacts by remember { mutableStateOf<List<ContactMatch>>(emptyList()) }

    var chatInput by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedDoc by remember { mutableStateOf<AttachedDocument?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var pendingContactAction by remember { mutableStateOf<PendingContactAction?>(null) }

    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank()) {
            isGeminiPanelOpen = true
            chatInput = "Şu metni özetle ve açıkla:\n$sharedText"
            Toast.makeText(context, "Paylaşılan metin asistan kutusuna aktarıldı", Toast.LENGTH_SHORT).show()
            onSharedTextConsumed()
        }
    }

    // Evrensel Arama için rehber izni varsa kişileri arka planda yükle
    LaunchedEffect(showAppDrawer) {
        if (showAppDrawer && ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            universalContacts = loadAllContactsSafe(context)
        }
    }

    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var batteryLevel by remember { mutableIntStateOf(100) }
    var weatherText by remember { mutableStateOf("🌤️ --°C") }
    val wallpaperDrawable = remember(useWallpaper) { if (useWallpaper) loadSystemWallpaperSafely(context) else null }

    val chatMessages = remember { mutableStateListOf<ChatMessage>().apply { addAll(loadChatHistory(prefs).filter { !it.isSystem }) } }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        allApps = loadInstalledApps(context)
        while (true) {
            val now = Date()
            currentTime = SimpleDateFormat("HH:mm", Locale("tr")).format(now)
            currentDate = SimpleDateFormat("d MMMM EEEE", Locale("tr")).format(now)
            batteryLevel = (context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            delay(15000)
        }
    }
    LaunchedEffect(cityName) { weatherText = fetchWeatherInfo(cityName) }

    val displayedApps = remember(allApps, pinnedAppEntries, selectedCategory) {
        val appMap = allApps.associateBy { it.packageName }
        pinnedAppEntries.mapNotNull { e -> appMap[e.packageName]?.takeIf { selectedCategory == "Tümü" || e.category.equals(selectedCategory, true) } }
    }
    val displayedWebShortcuts = remember(webShortcuts, selectedCategory) {
        if (selectedCategory == "Tümü") webShortcuts else webShortcuts.filter { it.category.equals(selectedCategory, true) }
    }
    val combinedGridItems = remember(displayedApps, displayedWebShortcuts) {
        displayedApps.map { HomeGridItem.App(it) } + displayedWebShortcuts.map { HomeGridItem.Web(it) }
    }

    val topUsedApps = remember(allApps, appUsageMap, hiddenAppPackages) {
        val appMap = allApps.associateBy { it.packageName }
        appUsageMap.entries
            .filter { it.value > 0 && !hiddenAppPackages.contains(it.key) && appMap.containsKey(it.key) }
            .sortedByDescending { it.value }
            .take(4)
            .mapNotNull { e -> appMap[e.key]?.let { it to e.value } }
    }

    fun toggleFlashlight() {
        try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull() ?: return
            val next = !isFlashlightOn; cm.setTorchMode(id, next); isFlashlightOn = next
        } catch (_: Exception) { Toast.makeText(context, "El feneri kontrol edilemedi", Toast.LENGTH_SHORT).show() }
    }

    fun openSystemSettingsSafe(action: String, msg: String) {
        try { context.startActivity(Intent(action)) } catch (_: Exception) { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
    }

    fun copyToClipboard(text: String) {
        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("AI Hub", text))
        Toast.makeText(context, "Panoya kopyalandı", Toast.LENGTH_SHORT).show()
    }

    fun shareText(text: String) {
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { putExtra(Intent.EXTRA_TEXT, text); type = "text/plain" }, "Yanıtı Paylaş"))
    }

    fun launchApp(pkg: String) {
        val i = context.packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) { appUsageMap = recordAppLaunchUsage(prefs, pkg); context.startActivity(i) }
        else Toast.makeText(context, "Uygulama açılamadı", Toast.LENGTH_SHORT).show()
    }

    fun openWebUrl(url: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(if (!url.contains("://")) "https://$url" else url))) }
        catch (_: Exception) { Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show() }
    }

    fun savePinnedAppList(list: List<PinnedAppEntry>) { pinnedAppEntries = list; savePinnedAppEntries(prefs, list) }
    fun assignAppToCategory(pkg: String, cat: String) { savePinnedAppList(pinnedAppEntries.filterNot { it.packageName == pkg } + PinnedAppEntry(pkg, cat)) }
    fun unpinApp(pkg: String) { savePinnedAppList(pinnedAppEntries.filterNot { it.packageName == pkg }) }
    fun movePinnedApp(pkg: String, delta: Int) {
        val idx = pinnedAppEntries.indexOfFirst { it.packageName == pkg }
        if (idx >= 0 && (idx + delta) in pinnedAppEntries.indices) {
            val m = pinnedAppEntries.toMutableList(); Collections.swap(m, idx, idx + delta); savePinnedAppList(m)
        }
    }

    fun saveWebShortcutList(list: List<WebShortcut>) { webShortcuts = list; saveWebShortcuts(prefs, list) }
    fun moveWebShortcut(id: String, delta: Int) {
        val idx = webShortcuts.indexOfFirst { it.id == id }
        if (idx >= 0 && (idx + delta) in webShortcuts.indices) {
            val m = webShortcuts.toMutableList(); Collections.swap(m, idx, idx + delta); saveWebShortcutList(m)
        }
    }

    fun toggleHideApp(pkg: String) {
        val updated = hiddenAppPackages.toMutableSet().apply { if (contains(pkg)) remove(pkg) else add(pkg) }
        hiddenAppPackages = updated; saveHiddenPackages(prefs, updated)
    }

    fun saveQuickChipList(list: List<QuickPromptChip>) { quickChips = list; saveQuickChips(prefs, list) }
    fun saveNotesList(list: List<NoteItem>) { notesList = list; saveNotes(prefs, list) }
    fun saveFavContactList(list: List<FavoriteContact>) { favoriteContacts = list; saveFavoriteContacts(prefs, list) }
    fun saveCategoryTabList(list: List<CategoryTab>) { categoryTabs = list; saveCategoryTabs(prefs, list) }
    fun setDockSlotPackage(idx: Int, pkg: String) {
        val updated = customDockPackages.toMutableList().apply { while (size < 4) add(""); this[idx] = pkg }
        customDockPackages = updated; saveCustomDockPackages(prefs, updated)
    }
    fun addMessageAndSave(msg: ChatMessage) { chatMessages.add(msg); saveChatHistory(prefs, chatMessages) }

    // QR Kod / Barkod Görüntüsü Çözümleme
    fun decodeQrFromBitmap(bmp: Bitmap) {
        if (apiKey.isBlank()) {
            Toast.makeText(context, "QR çözümleme için önce Gemini API anahtarı girin", Toast.LENGTH_SHORT).show()
            showSettingsDialog = true
            return
        }
        val scaled = scaleBitmapDown(bmp, 1024)
        isQrDecoding = true
        qrDecodedResult = null
        showQrDialog = true
        coroutineScope.launch {
            val prompt = "Bu görseldeki QR kodu veya barkodu oku. Eğer içinde bir web bağlantısı (URL), Wi-Fi şifresi, IBAN veya metin varsa YALNIZCA okunan ham içeriği yaz; açıklama ekleme."
            val result = callGeminiApiMultimodal(
                apiKey = apiKey,
                model = selectedModel,
                systemInstructionText = "Sen hassas bir QR kod ve barkod okuyucusun. Yalnızca kodu çöz ve içindeki metni/linki döndür.",
                history = listOf(ChatMessage(prompt, true, hasImage = true)),
                latestOverridePrompt = prompt,
                imageBitmap = scaled,
                pdfPagesBase64 = emptyList(),
                useGoogleSearch = false
            )
            isQrDecoding = false
            qrDecodedResult = result.trim()
        }
    }

    val qrCameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) decodeQrFromBitmap(bmp)
    }

    val qrGalleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { loadBitmapFromUri(context, it)?.let { bmp -> decodeQrFromBitmap(bmp) } }
    }

    val voiceMemoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
            if (!spoken.isNullOrBlank()) {
                val dateStr = SimpleDateFormat("d MMM HH:mm", Locale("tr")).format(Date())
                if (apiKey.isNotBlank()) {
                    isVoiceNoteProcessing = true
                    coroutineScope.launch {
                        val formatted = callGeminiApiMultimodal(apiKey, selectedModel, "Kullanıcının sesli notunu kısa bir başlıkla düzenli Türkçe nota dönüştür.", listOf(ChatMessage("Şu sesli notu başlıklandırıp düzenle: $spoken", true)), "Şu sesli notu başlıklandırıp düzenle: $spoken", null, emptyList(), false)
                        isVoiceNoteProcessing = false
                        saveNotesList(listOf(NoteItem(UUID.randomUUID().toString(), if (formatted.startsWith("❌")) "🎙️ $spoken" else "🎙️ $formatted", dateStr)) + notesList)
                        Toast.makeText(context, "🎙️ Sesli not kaydedildi", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    saveNotesList(listOf(NoteItem(UUID.randomUUID().toString(), "🎙️ $spoken", dateStr)) + notesList)
                    Toast.makeText(context, "🎙️ Sesli not kaydedildi", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun startVoiceMemo() {
        try {
            voiceMemoLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
            })
        } catch (_: Exception) { Toast.makeText(context, "Ses tanıma servisi bulunamadı", Toast.LENGTH_SHORT).show() }
    }

    fun dialDirect(name: String, phone: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}")).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
            addMessageAndSave(ChatMessage("📞 $name ($phone) arama ekranına yazıldı.", false))
        } catch (e: Exception) { addMessageAndSave(ChatMessage("⚠️ Arama açılamadı: ${e.localizedMessage}", false)) }
    }

    fun openWhatsAppDirect(name: String, phone: String, message: String = "") {
        val intl = formatPhoneForWhatsApp(phone)
        val waUrl = if (message.isNotBlank()) "https://api.whatsapp.com/send?phone=$intl&text=${URLEncoder.encode(message, "UTF-8")}" else "https://api.whatsapp.com/send?phone=$intl"
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
            addMessageAndSave(ChatMessage("💬 $name için WhatsApp açıldı${if (message.isNotBlank()) ": \"$message\"" else ""}", false))
        } catch (e: Exception) { addMessageAndSave(ChatMessage("⚠️ WhatsApp açılamadı: ${e.localizedMessage}", false)) }
    }

    fun executeContactAction(action: PendingContactAction) {
        val match = findContactByName(context, action.contactName) ?: run {
            addMessageAndSave(ChatMessage("🔍 Rehberde \"${action.contactName}\" bulunamadı.", false)); return
        }
        when (action.type) {
            "CALL" -> dialDirect(match.name, match.phoneNumber)
            "WHATSAPP" -> openWhatsAppDirect(match.name, match.phoneNumber, action.messageBody)
            "SMS" -> try {
                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(match.phoneNumber)}")).apply {
                    if (action.messageBody.isNotBlank()) putExtra("sms_body", action.messageBody)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                addMessageAndSave(ChatMessage("✉️ ${match.name} için SMS ekranı açıldı.", false))
            } catch (e: Exception) { addMessageAndSave(ChatMessage("⚠️ SMS açılamadı: ${e.localizedMessage}", false)) }
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val p = pendingContactAction; pendingContactAction = null
        if (granted && p != null) executeContactAction(p) else if (!granted) addMessageAndSave(ChatMessage("⚠️ Rehber izni verilmedi.", false))
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        uri?.let {
            resolvePickedContact(context, it)?.let { picked ->
                if (favoriteContacts.size < MAX_FAVORITE_CONTACTS) {
                    saveFavContactList(favoriteContacts + FavoriteContact(UUID.randomUUID().toString(), picked.name, picked.phoneNumber))
                    Toast.makeText(context, "${picked.name} eklendi", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun requestContactAction(action: PendingContactAction) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) executeContactAction(action)
        else { pendingContactAction = action; contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS) }
    }

    fun tryExecuteDeviceCommand(query: String): Boolean {
        val trimmed = query.trim(); val lower = trimmed.lowercase(Locale("tr"))
        val mathCleaned = trimmed.replace(",", ".").replace("x", "*").replace("×", "*").replace("÷", "/")
        if (mathCleaned.matches(Regex("^[0-9+\\-*/().\\s]+$")) && mathCleaned.any { it in "+-*/" }) {
            evaluateSimpleMath(mathCleaned)?.takeIf { !it.isNaN() && !it.isInfinite() }?.let {
                addMessageAndSave(ChatMessage("🧮 Sonuç: ${DecimalFormat("#,##0.####").format(it)}", false)); return true
            }
        }
        Regex("(\\d+)\\s*gün\\s*(sonra|sonrası|önce|öncesi)").find(lower)?.let { m ->
            val days = m.groupValues[1].toIntOrNull() ?: return@let
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days * if (m.groupValues[2].startsWith("önce")) -1 else 1) }
            addMessageAndSave(ChatMessage("📅 ${SimpleDateFormat("d MMMM yyyy EEEE", Locale("tr")).format(cal.time)}", false)); return true
        }
        if (lower.contains("whatsapp") || lower.contains("vatsap")) {
            var rawName = ""; var rawMsg = ""
            val mA = Regex("^(.+?)(?:['’]?(?:e|a|ye|ya))\\s+(?:whatsapp|vatsap)(?:['’]?(?:tan|ten|dan|den|ta|te|da|de|'ı|'i|ı|i))?\\s*(?:mesaj(?:ı|ini|ını)?\\s*)?(?:yaz|gönder|yolla|ilet|at)?\\s*[:\\-]?\\s*(.*)$", RegexOption.IGNORE_CASE).find(trimmed)
            if (mA != null) { rawName = mA.groupValues[1]; rawMsg = mA.groupValues[2] }
            else {
                val wp = trimmed.replace(Regex("^(?:whatsapp|vatsap)(?:['’]?(?:tan|ten|dan|den|ta|te|da|de))?\\s*", RegexOption.IGNORE_CASE), "").trim()
                Regex("^(.+?)(?:['’]?(?:e|a|ye|ya))\\s*(?:mesaj(?:ı|ini|ını)?\\s*)?[:\\-]?\\s*(.+)$", RegexOption.IGNORE_CASE).find(wp)?.let { rawName = it.groupValues[1]; rawMsg = it.groupValues[2] }
            }
            if (rawName.isNotBlank()) {
                val cleanName = rawName.replace(Regex("\\s+(?:bey|hanım|abi|abla|hocam)$", RegexOption.IGNORE_CASE), "").trim()
                val cleanMsg = rawMsg.replace(Regex("\\s+(?:diye\\s+)?(?:yaz|gönder|yolla|ilet|mesaj\\s+at|mesajı\\s+gönder|mesaj\\s+gönder)$", RegexOption.IGNORE_CASE), "").trim().trim('\'', '"', '“', '”', '‘', '’').trim()
                if (cleanName.isNotEmpty()) { requestContactAction(PendingContactAction("WHATSAPP", cleanName, cleanMsg)); return true }
            }
        }
        if (lower.contains("sms at") || lower.contains("sms gönder") || lower.contains("mesaj at") || lower.contains("mesaj gönder")) {
            Regex("^(.+?)(?:['’]?(?:e|a|ye|ya))\\s+(?:sms|mesaj)\\s+(?:at|gönder|yolla)\\s*[:\\-]?\\s*(.*)$", RegexOption.IGNORE_CASE).find(trimmed)?.let { m ->
                val cleanName = m.groupValues[1].replace(Regex("(?i)\\s+(bey|hanım|abi|abla|hocam)$"), "").trim()
                val cleanMsg = m.groupValues[2].trim().trim('\'', '"', '“', '”', '‘', '’').trim()
                if (cleanName.isNotEmpty()) { requestContactAction(PendingContactAction("SMS", cleanName, cleanMsg)); return true }
            }
        }
        if (lower.contains("yol tarifi") || lower.contains("rota çiz") || lower.contains("navigasyon") || lower.contains("haritada")) {
            val dest = trimmed.replace(Regex("(?i)(yol\\s+tarifi(\\s+başlat|\\s+ver|\\s+al)?|rota\\s+çiz|navigasyon(\\s+başlat)?|haritada\\s+(aç|ara|göster))"), "").replace(Regex("[’']?(e|a|ye|ya|ne|na)$", RegexOption.IGNORE_CASE), "").trim()
            if (dest.isNotEmpty()) {
                val uri = if (lower.contains("yol tarifi") || lower.contains("rota") || lower.contains("navigasyon")) Uri.parse("google.navigation:q=${Uri.encode(dest)}") else Uri.parse("geo:0,0?q=${Uri.encode(dest)}")
                try { context.startActivity(Intent(Intent.ACTION_VIEW, uri).apply { setPackage("com.google.android.apps.maps"); addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }) }
                catch (_: Exception) { openWebUrl("https://www.google.com/maps/search/?api=1&query=${URLEncoder.encode(dest, "UTF-8")}") }
                addMessageAndSave(ChatMessage("🗺️ \"$dest\" için harita açıldı.", false)); return true
            }
        }
        if (lower.contains("alarm")) {
            val tm = Regex("(\\d{1,2})[:.\\s](\\d{2})").find(lower); val hm = Regex("(?:saat\\s+)?(\\d{1,2})").find(lower)
            val h = tm?.groupValues?.get(1)?.toIntOrNull() ?: hm?.groupValues?.get(1)?.toIntOrNull(); val min = tm?.groupValues?.get(2)?.toIntOrNull() ?: 0
            if (h != null && h in 0..23 && min in 0..59) {
                try {
                    context.startActivity(Intent(AlarmClock.ACTION_SET_ALARM).apply { putExtra(AlarmClock.EXTRA_HOUR, h); putExtra(AlarmClock.EXTRA_MINUTES, min); putExtra(AlarmClock.EXTRA_SKIP_UI, false); addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                    addMessageAndSave(ChatMessage("⏰ ${String.format(Locale.US, "%02d:%02d", h, min)} alarmı açıldı.", false)); return true
                } catch (_: Exception) {}
            }
        }
        if (lower.endsWith(" ara") || lower.contains(" numarasını ara")) {
            val digits = trimmed.replace(Regex("[^0-9+]"), "")
            if (digits.length >= 3) {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                addMessageAndSave(ChatMessage("📞 $digits arama ekranına yazıldı.", false)); return true
            } else {
                val cleaned = trimmed.replace(Regex("(?i)(numarasını\\s+ara|ara)$"), "").replace(Regex("[’']\\s*(i|ı|u|ü|yi|yı|yu|yü|e|a|ye|ya|ni|nı|nu|nü)$", RegexOption.IGNORE_CASE), "").replace(Regex("(?i)\\s+(bey|hanım|abi|abla|hocam)$"), "").trim()
                if (cleaned.isNotEmpty()) { requestContactAction(PendingContactAction("CALL", cleaned)); return true }
            }
        }
        return false
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) { attachedBitmap = scaleBitmapDown(bmp, 1024); attachedDoc = null; Toast.makeText(context, "Fotoğraf eklendi", Toast.LENGTH_SHORT).show() }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { loadBitmapFromUri(context, it)?.let { b -> attachedBitmap = scaleBitmapDown(b, 1024); attachedDoc = null; Toast.makeText(context, "Görsel eklendi", Toast.LENGTH_SHORT).show() } }
    }
    val documentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { coroutineScope.launch { extractDocumentFromUri(context, it)?.let { d -> attachedDoc = d; attachedBitmap = null; Toast.makeText(context, "📄 ${d.fileName} eklendi", Toast.LENGTH_SHORT).show() } } }
    }

    fun handleUserQuery(rawQuery: String) {
        val currentImage = attachedBitmap; val currentDoc = attachedDoc
        val query = rawQuery.trim().ifEmpty {
            when {
                currentDoc != null -> "Bu belgeyi (${currentDoc.fileName}) ana hatlarıyla özetle."
                currentImage != null -> "Bu görseli analiz et."
                else -> ""
            }
        }
        if (query.isEmpty()) return
        isGeminiPanelOpen = true; attachedBitmap = null; attachedDoc = null

        val userMsgText = if (currentDoc?.textContent != null) "$query\n\n[Belge: ${currentDoc.fileName}]\n${currentDoc.textContent.take(14000)}" else query
        addMessageAndSave(ChatMessage(query, isUser = true, hasImage = currentImage != null, attachmentName = currentDoc?.fileName))

        val lower = query.lowercase(Locale("tr"))
        if (currentImage == null && currentDoc == null && (lower.startsWith("not al") || lower.startsWith("not ekle") || lower.startsWith("kaydet:"))) {
            val content = query.replaceFirst(Regex("^(not al|not ekle|kaydet)\\s*:?\\s*", RegexOption.IGNORE_CASE), "").trim()
            if (content.isNotEmpty()) {
                saveNotesList(listOf(NoteItem(UUID.randomUUID().toString(), content, SimpleDateFormat("d MMM HH:mm", Locale("tr")).format(Date()))) + notesList)
                addMessageAndSave(ChatMessage("📌 Not kaydedildi: \"$content\"", false)); return
            }
        }
        if (currentImage == null && currentDoc == null && tryExecuteDeviceCommand(query)) return

        val isOpen = currentImage == null && currentDoc == null && (lower.contains("aç") || lower.contains("başlat") || lower.contains("gir"))
        if (isOpen) {
            webShortcuts.find { lower.contains(it.title.lowercase(Locale("tr"))) }?.let { addMessageAndSave(ChatMessage("🌐 ${it.title} açılıyor...", false)); openWebUrl(it.url); return }
            allApps.find { lower.contains(it.label.lowercase(Locale("tr"))) }?.let { addMessageAndSave(ChatMessage("🚀 ${it.label} başlatılıyor...", false)); launchApp(it.packageName); return }
        }

        if (apiKey.isBlank()) { addMessageAndSave(ChatMessage("⚠️ Önce ⚙️ Ayarlar'dan Gemini API anahtarını girmelisin.", false, isSystem = true)); showSettingsDialog = true; return }

        val hasMedia = currentImage != null || (currentDoc != null && currentDoc.pdfPagesBase64.isNotEmpty())
        isLoading = true
        coroutineScope.launch {
            val reply = callGeminiApiMultimodal(apiKey, selectedModel, systemPrompt, chatMessages.toList(), userMsgText, currentImage, currentDoc?.pdfPagesBase64 ?: emptyList(), enableWebSearch && !hasMedia && currentDoc == null)
            isLoading = false; addMessageAndSave(ChatMessage(reply, false))
            if (autoSpeak && !reply.startsWith("❌")) tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, null)
            if (chatMessages.isNotEmpty()) listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.takeIf { it.isNotBlank() }?.let { handleUserQuery(it) }
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR") })
    }
    fun startVoiceInput() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            try { speechLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR") }) } catch (_: Exception) {}
        } else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val glassCardColor = theme.cardBg.copy(alpha = if (theme.isLight) 0.88f else 0.72f)
    val glassSurfaceColor = theme.surfaceBg.copy(alpha = if (theme.isLight) 0.90f else 0.78f)
    val glassBorderColor = if (theme.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.14f)

    Box(modifier = Modifier.fillMaxSize().background(theme.bgTop)) {
        if (wallpaperDrawable != null) {
            Image(painter = rememberDrawablePainter(drawable = wallpaperDrawable), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.35f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(theme.bgTop.copy(alpha = if (wallpaperDrawable != null) 0.78f else 1f), theme.bgMid.copy(alpha = if (wallpaperDrawable != null) 0.74f else 1f), theme.bgBottom.copy(alpha = if (wallpaperDrawable != null) 0.82f else 1f))))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. iOS DURUM & HAVA DURUMU ALTINDA ✨ GEMINI BUTONU
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.clickable { showControlCenter = true }) {
                    Text(currentTime, color = theme.textPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                    Text(currentDate, color = theme.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = glassSurfaceColor, shape = CircleShape, modifier = Modifier.border(1.dp, glassBorderColor, CircleShape).clickable { showSettingsDialog = true }) {
                            Text("$cityName $weatherText", color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                        Surface(color = glassSurfaceColor, shape = CircleShape, modifier = Modifier.border(1.dp, glassBorderColor, CircleShape).clickable { showControlCenter = true }) {
                            Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.BatteryChargingFull, null, tint = if (batteryLevel > 20) Color(0xFF30D158) else Color(0xFFFF453A), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("%$batteryLevel", color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (isGeminiPanelOpen) theme.primaryAccent else glassSurfaceColor,
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, theme.primaryAccent, CircleShape).clickable { isGeminiPanelOpen = !isGeminiPanelOpen }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("✨", fontSize = 12.sp)
                                Text(if (isGeminiPanelOpen) "Gemini Açık" else "Gemini", color = if (isGeminiPanelOpen) Color.White else theme.primaryAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(if (isFlashlightOn) Color(0xFFFFD60A) else glassSurfaceColor).border(1.dp, glassBorderColor, CircleShape).clickable { toggleFlashlight() }, contentAlignment = Alignment.Center) {
                            Icon(if (isFlashlightOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff, "El Feneri", tint = if (isFlashlightOn) Color.Black else theme.textPrimary, modifier = Modifier.size(15.dp))
                        }
                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassSurfaceColor).border(1.dp, glassBorderColor, CircleShape).clickable { showControlCenter = true }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Menu, "Kontrol Merkezi", tint = theme.primaryAccent, modifier = Modifier.size(15.dp))
                        }
                        if (isGeminiPanelOpen && chatMessages.isNotEmpty()) {
                            Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassSurfaceColor).border(1.dp, glassBorderColor, CircleShape).clickable { tts?.stop(); chatMessages.clear(); saveChatHistory(prefs, emptyList()) }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Delete, "Temizle", tint = Color(0xFFFF453A), modifier = Modifier.size(15.dp))
                            }
                        }
                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(theme.primaryAccent).clickable { showSettingsDialog = true }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Settings, "Ayarlar", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // 2. WIDGET ŞERİDİ (10 Hızlı Kişi + Günlük Kelime Kartı)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                favoriteContacts.forEach { fav ->
                    val initials = fav.name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercaseChar().toString() }.ifEmpty { "?" }
                    Surface(color = glassCardColor, shape = CircleShape, modifier = Modifier.border(1.dp, glassBorderColor, CircleShape).combinedClickable(onClick = { dialDirect(fav.name, fav.phoneNumber) }, onLongClick = { openWhatsAppDirect(fav.name, fav.phoneNumber) })) {
                        Row(modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(theme.primaryAccent), contentAlignment = Alignment.Center) { Text(initials, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(6.dp))
                            Text(fav.name.substringBefore(" "), color = theme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
                Surface(color = glassCardColor, shape = CircleShape, modifier = Modifier.border(1.dp, glassBorderColor, CircleShape).combinedClickable(onClick = { if (favoriteContacts.size < MAX_FAVORITE_CONTACTS) contactPickerLauncher.launch(null) else showAddFavContactDialog = true }, onLongClick = { showAddFavContactDialog = true })) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PersonAdd, null, tint = theme.primaryAccent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (favoriteContacts.isEmpty()) "Kişi Ekle" else "${favoriteContacts.size}/$MAX_FAVORITE_CONTACTS", color = theme.textSecondary, fontSize = 11.sp)
                    }
                }
                if (showWordCard) {
                    Surface(color = glassCardColor, shape = RoundedCornerShape(18.dp), modifier = Modifier.border(1.dp, glassBorderColor, RoundedCornerShape(18.dp))) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column {
                                Text("${currentWord.word} • ${currentWord.lang}", color = theme.primaryAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(currentWord.meaning, color = theme.textPrimary, fontSize = 11.sp)
                            }
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = theme.secondaryAccent, modifier = Modifier.size(17.dp).clickable { tts?.speak(currentWord.reading, TextToSpeech.QUEUE_FLUSH, null, null) })
                            Icon(Icons.Default.Refresh, null, tint = theme.textSecondary, modifier = Modifier.size(16.dp).clickable { wordOffset += 1 })
                        }
                    }
                }
            }

            // 3. YATAY KAYDIRMALI (SLIDE) iPHONE ANA EKRAN IZGARASI
            Surface(
                color = glassCardColor,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (!isGeminiPanelOpen) Modifier.weight(1f) else Modifier)
                    .border(1.dp, glassBorderColor, RoundedCornerShape(24.dp))
                    .animateContentSize()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { isGridExpanded = !isGridExpanded; prefs.edit().putBoolean("grid_expanded", isGridExpanded).apply() }.padding(4.dp)) {
                            Text("$selectedCategory (${combinedGridItems.size})", color = theme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(if (isGridExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = theme.primaryAccent, modifier = Modifier.size(18.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("+ Sekme", color = Color(0xFFFF9F0A), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showAddCategoryDialog = true })
                            Text("+ Web", color = theme.secondaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showAddWebDialog = true })
                            Text("+ Uygulama", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showAppDrawer = true })
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val allSel = selectedCategory == "Tümü"
                        Surface(color = if (allSel) theme.primaryAccent else glassSurfaceColor, shape = CircleShape, modifier = Modifier.border(1.dp, if (allSel) theme.primaryAccent else glassBorderColor, CircleShape).clickable { selectedCategory = "Tümü" }) {
                            Text("✨ Tümü", color = if (allSel) Color.White else theme.textSecondary, fontSize = 12.sp, fontWeight = if (allSel) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp))
                        }
                        categoryTabs.forEach { tab ->
                            val sel = selectedCategory == tab.name
                            Surface(color = if (sel) theme.primaryAccent else glassSurfaceColor, shape = CircleShape, modifier = Modifier.border(1.dp, if (sel) theme.primaryAccent else glassBorderColor, CircleShape).combinedClickable(onClick = { selectedCategory = tab.name }, onLongClick = { editingTab = tab })) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (tab.icon.isNotBlank()) Text(tab.icon, fontSize = 13.sp)
                                    Text(tab.name, color = if (sel) Color.White else theme.textSecondary, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        }
                    }

                    if (combinedGridItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glassSurfaceColor.copy(alpha = 0.5f)).border(1.dp, glassBorderColor, RoundedCornerShape(16.dp)).clickable { showAppDrawer = true }.padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("\"$selectedCategory\" sekmesine + Uygulama veya + Web ekleyin", color = theme.textSecondary, fontSize = 12.sp)
                        }
                    } else {
                        val rowsPerPage = when {
                            !isGeminiPanelOpen && isGridExpanded -> 4
                            isGridExpanded -> 2
                            else -> 1
                        }
                        val pages = remember(combinedGridItems, rowsPerPage) {
                            combinedGridItems.chunked(4 * rowsPerPage)
                        }
                        val gridPagerState = rememberLazyListState()
                        val currentPageIndex by remember {
                            derivedStateOf {
                                val firstIdx = gridPagerState.firstVisibleItemIndex
                                val offset = gridPagerState.firstVisibleItemScrollOffset
                                if (offset > 220 && firstIdx + 1 < pages.size) firstIdx + 1 else firstIdx
                            }
                        }

                        LaunchedEffect(gridPagerState.isScrollInProgress, pages.size) {
                            if (!gridPagerState.isScrollInProgress && pages.isNotEmpty()) {
                                val target = currentPageIndex.coerceIn(0, pages.lastIndex)
                                gridPagerState.animateScrollToItem(target)
                            }
                        }

                        LaunchedEffect(selectedCategory) {
                            gridPagerState.scrollToItem(0)
                        }

                        LazyRow(
                            state = gridPagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (!isGeminiPanelOpen) Modifier.weight(1f) else Modifier)
                        ) {
                            itemsIndexed(pages) { _, pageItems ->
                                val rows = pageItems.chunked(4)
                                Column(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rows.forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowItems.forEach { item ->
                                                when (item) {
                                                    is HomeGridItem.App -> {
                                                        val app = item.app
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .combinedClickable(
                                                                    onClick = { launchApp(app.packageName) },
                                                                    onLongClick = { appCategoryPickerTarget = app }
                                                                )
                                                                .padding(vertical = 2.dp)
                                                        ) {
                                                            Image(
                                                                painter = rememberDrawablePainter(app.icon),
                                                                contentDescription = app.label,
                                                                modifier = Modifier.size(56.dp).shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                                                            )
                                                            Spacer(Modifier.height(5.dp))
                                                            Text(app.label, color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                                        }
                                                    }
                                                    is HomeGridItem.Web -> {
                                                        val web = item.web
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .combinedClickable(
                                                                    onClick = { openWebUrl(web.url) },
                                                                    onLongClick = { editingWebShortcut = web }
                                                                )
                                                                .padding(vertical = 2.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.size(56.dp).shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(glassSurfaceColor).border(1.dp, theme.primaryAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(web.emoji, fontSize = 26.sp)
                                                            }
                                                            Spacer(Modifier.height(5.dp))
                                                            Text(web.title, color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                                        }
                                                    }
                                                }
                                            }
                                            repeat(4 - rowItems.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (pages.size > 1) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(pages.size) { dotIdx ->
                                    val isCurrent = currentPageIndex == dotIdx
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .size(if (isCurrent) 9.dp else 6.dp)
                                            .clip(CircleShape)
                                            .background(if (isCurrent) theme.primaryAccent else theme.textSecondary.copy(alpha = 0.4f))
                                            .clickable {
                                                coroutineScope.launch { gridPagerState.animateScrollToItem(dotIdx) }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. ✨ GEMINI BUTONUNA TIKLANINCA AÇILAN ASİSTAN PANELİ
            if (isGeminiPanelOpen) {
                Surface(
                    color = glassCardColor,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth().border(1.dp, theme.primaryAccent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                ) {
                    if (chatMessages.isEmpty() && !isLoading) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("✨ Gemini Asistan hazır.\nAşağıdaki hızlı butonları seçin veya mesajınızı yazın.", color = theme.textSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
                            items(chatMessages) { msg ->
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart) {
                                    Surface(color = if (msg.isUser) theme.userBubble else theme.aiBubble, shape = RoundedCornerShape(18.dp), modifier = Modifier.widthIn(max = 310.dp).border(if (!msg.isUser) 1.dp else 0.dp, glassBorderColor, RoundedCornerShape(18.dp))) {
                                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                            if (msg.hasImage) Text("🖼️ [Görsel Eklendi]", color = if (msg.isUser) Color.White else theme.primaryAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            if (!msg.attachmentName.isNullOrBlank()) Text("📄 [${msg.attachmentName}]", color = if (msg.isUser) Color.White else theme.primaryAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text(msg.text, color = if (msg.isUser) Color.White else theme.textPrimary, fontSize = 14.sp)
                                            if (!msg.isUser && !msg.isSystem) {
                                                Spacer(Modifier.height(6.dp))
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                    Icon(Icons.Default.ContentCopy, null, tint = theme.textSecondary, modifier = Modifier.size(16.dp).clickable { copyToClipboard(msg.text) })
                                                    Spacer(Modifier.width(14.dp))
                                                    Icon(Icons.Default.Share, null, tint = theme.textSecondary, modifier = Modifier.size(16.dp).clickable { shareText(msg.text) })
                                                    Spacer(Modifier.width(14.dp))
                                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = theme.textSecondary, modifier = Modifier.size(18.dp).clickable { tts?.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, null) })
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (isLoading) item { Text(if (enableWebSearch) "Gemini araştırıyor..." else "Gemini düşünüyor...", color = theme.textSecondary, fontSize = 12.sp) }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    quickChips.forEach { chip ->
                        Surface(color = glassCardColor, shape = CircleShape, modifier = Modifier.border(1.dp, glassBorderColor, CircleShape).clickable { if (chip.sendImmediately) handleUserQuery(chip.promptText) else chatInput = chip.promptText }) {
                            Text(chip.label, color = theme.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp))
                        }
                    }
                    Surface(color = theme.primaryAccent.copy(alpha = 0.2f), shape = CircleShape, modifier = Modifier.border(1.dp, theme.primaryAccent, CircleShape).clickable { showSettingsDialog = true }) {
                        Text("+ Buton", color = theme.primaryAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp))
                    }
                }

                AnimatedVisibility(visible = attachedBitmap != null || attachedDoc != null) {
                    Surface(color = glassCardColor, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, glassBorderColor, RoundedCornerShape(16.dp))) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (attachedBitmap != null) {
                                Image(bitmap = attachedBitmap!!.asImageBitmap(), contentDescription = null, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)))
                                Spacer(Modifier.width(10.dp))
                                Text("Görsel hazır.", color = theme.primaryAccent, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            } else if (attachedDoc != null) {
                                Icon(Icons.Default.Description, null, tint = theme.primaryAccent, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("📄 ${attachedDoc!!.fileName} hazır.", color = theme.primaryAccent, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            }
                            IconButton(onClick = { attachedBitmap = null; attachedDoc = null }, modifier = Modifier.size(26.dp)) {
                                Icon(Icons.Default.Close, null, tint = Color(0xFFFF453A), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassCardColor).border(1.dp, glassBorderColor, CircleShape).clickable { cameraLauncher.launch(null) }, contentAlignment = Alignment.Center) { Icon(Icons.Default.CameraAlt, null, tint = Color(0xFF30D158), modifier = Modifier.size(15.dp)) }
                    Spacer(Modifier.width(4.dp))
                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassCardColor).border(1.dp, glassBorderColor, CircleShape).clickable { galleryLauncher.launch("image/*") }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, tint = Color(0xFFBF5AF2), modifier = Modifier.size(15.dp)) }
                    Spacer(Modifier.width(4.dp))
                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassCardColor).border(1.dp, glassBorderColor, CircleShape).clickable { documentLauncher.launch(arrayOf("application/pdf", "text/plain")) }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Description, null, tint = Color(0xFFFF9F0A), modifier = Modifier.size(15.dp)) }
                    Spacer(Modifier.width(4.dp))
                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassCardColor).border(1.dp, glassBorderColor, CircleShape).clickable { qrDecodedResult = null; showQrDialog = true }, contentAlignment = Alignment.Center) { Text("QR", color = theme.secondaryAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(4.dp))
                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(glassCardColor).border(1.dp, glassBorderColor, CircleShape).clickable { startVoiceInput() }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Mic, null, tint = theme.primaryAccent, modifier = Modifier.size(15.dp)) }
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f).height(38.dp).clip(CircleShape).background(glassCardColor).border(1.dp, glassBorderColor, CircleShape).padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
                        if (chatInput.isEmpty()) Text("iMessage / Gemini...", color = theme.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicTextField(value = chatInput, onValueChange = { chatInput = it }, singleLine = true, textStyle = TextStyle(color = theme.textPrimary, fontSize = 13.sp), cursorBrush = SolidColor(theme.primaryAccent), modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.primaryAccent).clickable { val q = chatInput; chatInput = ""; handleUserQuery(q) }, contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White, modifier = Modifier.size(17.dp)) }
                }
            }

            // 5. ÖZELLEŞTİRİLEBİLİR iPHONE ALT DOCK ÇUBUĞU
            val appMapForDock = remember(allApps) { allApps.associateBy { it.packageName } }
            Surface(color = glassCardColor, shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth().border(1.dp, glassBorderColor, RoundedCornerShape(26.dp))) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    for (slotIdx in 0..3) {
                        val pkg = customDockPackages.getOrNull(slotIdx).orEmpty()
                        val customApp = if (pkg.isNotBlank()) appMapForDock[pkg] else null
                        if (customApp != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(14.dp)).combinedClickable(onClick = { launchApp(customApp.packageName) }, onLongClick = { dockSearchQuery = ""; editingDockSlotIndex = slotIdx }).padding(horizontal = 4.dp, vertical = 2.dp)) {
                                Image(painter = rememberDrawablePainter(customApp.icon), contentDescription = customApp.label, modifier = Modifier.size(48.dp).shadow(4.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)))
                                Spacer(Modifier.height(3.dp))
                                Text(customApp.label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = theme.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 58.dp))
                            }
                        } else {
                            when (slotIdx) {
                                0 -> IosDockIcon(Icons.Default.Call, "Telefon", Color(0xFF30D158), labelColor = theme.textSecondary, onClick = { try { context.startActivity(Intent(Intent.ACTION_DIAL)) } catch (_: Exception) {} }, onLongClick = { dockSearchQuery = ""; editingDockSlotIndex = 0 })
                                1 -> IosDockIcon(Icons.Default.EditNote, if (notesList.isEmpty()) "Notlar" else "Not (${notesList.size})", Color(0xFFFFD60A), iconTint = Color.Black, labelColor = theme.textSecondary, onClick = { showNotesDialog = true }, onLongClick = { dockSearchQuery = ""; editingDockSlotIndex = 1 })
                                2 -> IosDockIcon(Icons.Default.CameraAlt, "Kamera", Color(0xFF636366), labelColor = theme.textSecondary, onClick = { cameraLauncher.launch(null) }, onLongClick = { dockSearchQuery = ""; editingDockSlotIndex = 2 })
                                else -> IosDockIcon(Icons.Default.Apps, "Arşiv", theme.primaryAccent, labelColor = theme.textSecondary, onClick = { showAppDrawer = true }, onLongClick = { dockSearchQuery = ""; editingDockSlotIndex = 3 })
                            }
                        }
                    }
                }
            }
        }
    }

    // DİYALOG PENCERELERİ
    if (showControlCenter) {
        AlertDialog(
            onDismissRequest = { showControlCenter = false },
            containerColor = theme.cardBg,
            title = { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("🎛️ Kontrol Merkezi", color = theme.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold); Text("%$batteryLevel • $weatherText", color = theme.primaryAccent, fontSize = 12.sp) } },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlCenterTile(Modifier.weight(1f), Icons.Default.Wifi, "Wi-Fi", "Ağ Ayarları", true, theme.primaryAccent, theme.surfaceBg, theme.textPrimary) { showControlCenter = false; openSystemSettingsSafe(Settings.ACTION_WIFI_SETTINGS, "Wi-Fi açılamadı") }
                        ControlCenterTile(Modifier.weight(1f), Icons.Default.Share, "Bluetooth", "Cihazlar", true, Color(0xFF0A84FF), theme.surfaceBg, theme.textPrimary) { showControlCenter = false; openSystemSettingsSafe(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth açılamadı") }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlCenterTile(Modifier.weight(1f), Icons.Default.Place, "Konum (GPS)", "Servisler", true, Color(0xFF30D158), theme.surfaceBg, theme.textPrimary) { showControlCenter = false; openSystemSettingsSafe(Settings.ACTION_LOCATION_SOURCE_SETTINGS, "Konum açılamadı") }
                        ControlCenterTile(Modifier.weight(1f), if (isFlashlightOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff, "El Feneri", if (isFlashlightOn) "Açık" else "Kapalı", isFlashlightOn, Color(0xFFFFD60A), theme.surfaceBg, theme.textPrimary) { toggleFlashlight() }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlCenterTile(Modifier.weight(1f), Icons.Default.CameraAlt, "QR Okuyucu", "Kod & Barkod Tara", true, Color(0xFFBF5AF2), theme.surfaceBg, theme.textPrimary) { showControlCenter = false; qrDecodedResult = null; showQrDialog = true }
                        ControlCenterTile(Modifier.weight(1f), Icons.Default.Settings, "Ekran & Işık", "Parlaklık", false, Color(0xFFFF9F0A), theme.surfaceBg, theme.textPrimary) { showControlCenter = false; openSystemSettingsSafe(Settings.ACTION_DISPLAY_SETTINGS, "Ekran ayarları açılamadı") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showControlCenter = false }) { Text("Kapat", color = theme.primaryAccent) } }
        )
    }

    // QR KOD & BARKOD OKUYUCU PENCERESİ
    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = theme.cardBg,
            title = { Text("📷 QR Kod & Barkod Okuyucu", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { qrCameraLauncher.launch(null) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CameraAlt, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Kamera", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { qrGalleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Image, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Galeri", fontSize = 12.sp)
                        }
                    }
                    if (isQrDecoding) {
                        Text("🔍 QR kod çözümleniyor...", color = theme.primaryAccent, fontSize = 12.sp)
                    } else if (!qrDecodedResult.isNullOrBlank()) {
                        val decoded = qrDecodedResult!!
                        val looksLikeUrl = decoded.startsWith("http://", true) || decoded.startsWith("https://", true) || decoded.startsWith("www.", true)
                        Surface(color = theme.surfaceBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(decoded, color = theme.textPrimary, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (looksLikeUrl) {
                                Button(onClick = { showQrDialog = false; openWebUrl(decoded) }, modifier = Modifier.weight(1f)) { Text("🌐 Bağlantıyı Aç", fontSize = 12.sp) }
                            }
                            OutlinedButton(onClick = { copyToClipboard(decoded) }, modifier = Modifier.weight(1f)) { Text("📋 Kopyala", fontSize = 12.sp) }
                        }
                    } else {
                        Text("Kamerayla QR kodu çekin veya galeriden QR ekran görüntüsü seçin.", color = theme.textSecondary, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQrDialog = false }) { Text("Kapat", color = theme.primaryAccent) } }
        )
    }

    editingDockSlotIndex?.let { slotIdx ->
        val filteredDock = remember(allApps, dockSearchQuery) { if (dockSearchQuery.isBlank()) allApps else allApps.filter { it.label.contains(dockSearchQuery, true) } }
        AlertDialog(
            onDismissRequest = { editingDockSlotIndex = null },
            containerColor = theme.cardBg,
            title = { Text("📱 Dock ${slotIdx + 1}. Yuva", color = theme.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dockSearchQuery, onValueChange = { dockSearchQuery = it }, placeholder = { Text("Uygulama ara...", color = theme.textSecondary, fontSize = 13.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filteredDock) { app ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(theme.surfaceBg).clickable { setDockSlotPackage(slotIdx, app.packageName); editingDockSlotIndex = null }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(painter = rememberDrawablePainter(app.icon), contentDescription = app.label, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)))
                                Spacer(Modifier.width(10.dp))
                                Text(app.label, color = theme.textPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    TextButton(onClick = { setDockSlotPackage(slotIdx, ""); editingDockSlotIndex = null }, modifier = Modifier.fillMaxWidth()) { Text("🔄 Varsayılan İkona Sıfırla", color = theme.primaryAccent, fontSize = 12.sp) }
                }
            },
            confirmButton = { TextButton(onClick = { editingDockSlotIndex = null }) { Text("Kapat", color = theme.textSecondary) } }
        )
    }

    editingWebShortcut?.let { targetWeb ->
        val webIdx = webShortcuts.indexOfFirst { it.id == targetWeb.id }
        var edTitle by remember(targetWeb) { mutableStateOf(targetWeb.title) }
        var edEmoji by remember(targetWeb) { mutableStateOf(targetWeb.emoji) }
        var edUrl by remember(targetWeb) { mutableStateOf(targetWeb.url) }
        var edCat by remember(targetWeb) { mutableStateOf(targetWeb.category) }
        val tabs = remember(categoryTabs) { categoryTabs.map { it.name } }
        AlertDialog(
            onDismissRequest = { editingWebShortcut = null },
            containerColor = theme.cardBg,
            title = { Text("🌐 Web Kısayolunu Düzenle", color = theme.textPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { moveWebShortcut(targetWeb.id, -1) }, enabled = webIdx > 0, modifier = Modifier.weight(1f)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Sola Taşı", fontSize = 12.sp) }
                        OutlinedButton(onClick = { moveWebShortcut(targetWeb.id, 1) }, enabled = webIdx in 0 until webShortcuts.lastIndex, modifier = Modifier.weight(1f)) { Text("Sağa Taşı", fontSize = 12.sp); Spacer(Modifier.width(4.dp)); Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp)) }
                    }
                    OutlinedTextField(value = edTitle, onValueChange = { edTitle = it }, label = { Text("Kısayol Adı") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = edEmoji, onValueChange = { if (it.length <= 4) edEmoji = it }, label = { Text("Emoji") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = edUrl, onValueChange = { edUrl = it }, label = { Text("Web Adresi") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tabs.forEach { cat ->
                            val icon = categoryTabs.find { it.name == cat }?.icon ?: ""
                            Surface(color = if (edCat == cat) theme.primaryAccent else theme.surfaceBg, shape = CircleShape, modifier = Modifier.clickable { edCat = cat }) {
                                Text("$icon $cat".trim(), color = if (edCat == cat) Color.White else theme.textPrimary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                    TextButton(onClick = { saveWebShortcutList(webShortcuts.filterNot { it.id == targetWeb.id }); editingWebShortcut = null }, modifier = Modifier.fillMaxWidth()) { Text("🗑️ Sil", color = Color(0xFFFF453A), fontSize = 12.sp) }
                }
            },
            confirmButton = { Button(onClick = { if (edTitle.isNotBlank() && edUrl.isNotBlank()) { saveWebShortcutList(webShortcuts.map { if (it.id == targetWeb.id) it.copy(title = edTitle.trim(), emoji = edEmoji.trim().ifBlank { "🌐" }, url = edUrl.trim(), category = edCat) else it }); editingWebShortcut = null } }) { Text("Kaydet") } },
            dismissButton = { TextButton(onClick = { editingWebShortcut = null }) { Text("İptal", color = theme.textSecondary) } }
        )
    }

    if (showAddCategoryDialog) {
        var newTabName by remember { mutableStateOf("") }; var selectedIcon by remember { mutableStateOf("📁") }
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            containerColor = theme.cardBg,
            title = { Text("🗂️ Yeni Sekme Oluştur", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newTabName, onValueChange = { newTabName = it }, label = { Text("Sekme Adı") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TAB_ICON_PRESETS.forEach { preset -> Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(if (selectedIcon == preset) theme.primaryAccent else theme.surfaceBg).clickable { selectedIcon = preset }, contentAlignment = Alignment.Center) { Text(preset, fontSize = 18.sp) } }
                    }
                    OutlinedTextField(value = selectedIcon, onValueChange = { if (it.length <= 4) selectedIcon = it }, label = { Text("Özel Emoji") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                }
            },
            confirmButton = { Button(onClick = { val clean = newTabName.trim(); if (clean.isNotEmpty() && !clean.equals("Tümü", true) && categoryTabs.none { it.name.equals(clean, true) }) { saveCategoryTabList(categoryTabs + CategoryTab(clean, selectedIcon.ifBlank { "📁" }, false)); selectedCategory = clean; showAddCategoryDialog = false } }) { Text("Oluştur") } },
            dismissButton = { TextButton(onClick = { showAddCategoryDialog = false }) { Text("İptal", color = theme.textSecondary) } }
        )
    }

    editingTab?.let { targetTab ->
        val idx = categoryTabs.indexOfFirst { it.name == targetTab.name }
        var edIcon by remember(targetTab) { mutableStateOf(targetTab.icon) }
        AlertDialog(
            onDismissRequest = { editingTab = null },
            containerColor = theme.cardBg,
            title = { Text("${edIcon.ifBlank { "📁" }} \"${targetTab.name}\"", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (idx > 0) { val m = categoryTabs.toMutableList(); Collections.swap(m, idx, idx - 1); saveCategoryTabList(m); editingTab = m[idx - 1] } }, enabled = idx > 0, modifier = Modifier.weight(1f)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Sola Taşı", fontSize = 12.sp) }
                        OutlinedButton(onClick = { if (idx in 0 until categoryTabs.lastIndex) { val m = categoryTabs.toMutableList(); Collections.swap(m, idx, idx + 1); saveCategoryTabList(m); editingTab = m[idx + 1] } }, enabled = idx in 0 until categoryTabs.lastIndex, modifier = Modifier.weight(1f)) { Text("Sağa Taşı", fontSize = 12.sp); Spacer(Modifier.width(4.dp)); Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp)) }
                    }
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TAB_ICON_PRESETS.forEach { preset -> Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(if (edIcon == preset) theme.primaryAccent else theme.surfaceBg).clickable { edIcon = preset }, contentAlignment = Alignment.Center) { Text(preset, fontSize = 18.sp) } }
                    }
                    OutlinedTextField(value = edIcon, onValueChange = { if (it.length <= 4) edIcon = it }, label = { Text("Özel Emoji") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    if (!targetTab.isBuiltIn) TextButton(onClick = { saveCategoryTabList(categoryTabs.filterNot { it.name == targetTab.name }); if (selectedCategory == targetTab.name) selectedCategory = "Tümü"; editingTab = null }, modifier = Modifier.fillMaxWidth()) { Text("🗑️ Sil", color = Color(0xFFFF453A), fontSize = 12.sp) }
                }
            },
            confirmButton = { Button(onClick = { saveCategoryTabList(categoryTabs.map { if (it.name == targetTab.name) it.copy(icon = edIcon.trim().ifBlank { "📁" }) else it }); editingTab = null }) { Text("Kaydet") } },
            dismissButton = { TextButton(onClick = { editingTab = null }) { Text("Kapat", color = theme.textSecondary) } }
        )
    }

    appCategoryPickerTarget?.let { targetApp ->
        val appIdx = pinnedAppEntries.indexOfFirst { it.packageName == targetApp.packageName }
        val existing = if (appIdx >= 0) pinnedAppEntries[appIdx] else null
        AlertDialog(
            onDismissRequest = { appCategoryPickerTarget = null },
            containerColor = theme.cardBg,
            title = { Text("📱 ${targetApp.label}", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (existing != null) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { movePinnedApp(targetApp.packageName, -1) }, enabled = appIdx > 0, modifier = Modifier.weight(1f)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Sola Taşı", fontSize = 12.sp) }
                            OutlinedButton(onClick = { movePinnedApp(targetApp.packageName, 1) }, enabled = appIdx in 0 until pinnedAppEntries.lastIndex, modifier = Modifier.weight(1f)) { Text("Sağa Taşı", fontSize = 12.sp); Spacer(Modifier.width(4.dp)); Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp)) }
                        }
                    }
                    Column(modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        categoryTabs.forEach { tab ->
                            val isCur = existing?.category.equals(tab.name, true)
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (isCur) theme.primaryAccent.copy(alpha = 0.22f) else theme.surfaceBg).clickable { assignAppToCategory(targetApp.packageName, tab.name); appCategoryPickerTarget = null }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(tab.icon, fontSize = 16.sp); Spacer(Modifier.width(8.dp)); Text(tab.name, color = theme.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                if (isCur) Text("✔", color = theme.primaryAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (existing != null) TextButton(onClick = { unpinApp(targetApp.packageName); appCategoryPickerTarget = null }, modifier = Modifier.fillMaxWidth()) { Text("🗑️ Ana Ekrandan Kaldır", color = Color(0xFFFF453A), fontSize = 12.sp) }
                }
            },
            confirmButton = { TextButton(onClick = { appCategoryPickerTarget = null }) { Text("Kapat", color = theme.primaryAccent) } }
        )
    }

    if (showAddFavContactDialog) {
        AlertDialog(
            onDismissRequest = { showAddFavContactDialog = false },
            containerColor = theme.cardBg,
            title = { Text("📞 Hızlı Kişiler (${favoriteContacts.size}/$MAX_FAVORITE_CONTACTS)", color = theme.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(favoriteContacts, key = { it.id }) { fav ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(theme.surfaceBg).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text(fav.name, color = theme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold); Text(fav.phoneNumber, color = theme.textSecondary, fontSize = 11.sp) }
                                IconButton(onClick = { saveFavContactList(favoriteContacts.filterNot { it.id == fav.id }) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp)) }
                            }
                        }
                    }
                    if (favoriteContacts.size < MAX_FAVORITE_CONTACTS) Button(onClick = { showAddFavContactDialog = false; contactPickerLauncher.launch(null) }, modifier = Modifier.fillMaxWidth()) { Text("+ Rehberden Kişi Seç") }
                }
            },
            confirmButton = { TextButton(onClick = { showAddFavContactDialog = false }) { Text("Kapat", color = theme.primaryAccent) } }
        )
    }

    if (showNotesDialog) {
        var newNote by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNotesDialog = false },
            containerColor = theme.cardBg,
            title = { Text("📌 Hızlı Notlarım (${notesList.size})", color = theme.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 380.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = newNote, onValueChange = { newNote = it }, placeholder = { Text("Yeni not yaz...", fontSize = 13.sp, color = theme.textSecondary) }, modifier = Modifier.weight(1f), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = { startVoiceMemo() }, modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFFF9F0A))) { Icon(Icons.Default.Mic, "Sesli Not", tint = Color.White) }
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = { if (newNote.isNotBlank()) { saveNotesList(listOf(NoteItem(UUID.randomUUID().toString(), newNote.trim(), SimpleDateFormat("d MMM HH:mm", Locale("tr")).format(Date()))) + notesList); newNote = "" } }, modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(theme.primaryAccent)) { Icon(Icons.Default.Add, null, tint = Color.White) }
                    }
                    if (isVoiceNoteProcessing) { Spacer(Modifier.height(6.dp)); Text("🎙️ Sesli not düzenleniyor...", color = theme.primaryAccent, fontSize = 12.sp) }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(notesList, key = { it.id }) { note ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(theme.surfaceBg).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text(note.text, color = theme.textPrimary, fontSize = 13.sp); Text(note.date, color = theme.textSecondary, fontSize = 10.sp) }
                                IconButton(onClick = { saveNotesList(notesList.filterNot { it.id == note.id }) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp)) }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showNotesDialog = false }) { Text("Kapat", color = theme.primaryAccent) } }
        )
    }

    // 12. EVRENSEL HIZLI ARAMA + UYGULAMA ARŞİVİ
    if (showAppDrawer) {
        ModalBottomSheet(onDismissRequest = { showAppDrawer = false; searchQuery = "" }, containerColor = theme.cardBg) {
            Column(modifier = Modifier.fillMaxHeight(0.88f).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Evrensel Arama & Arşiv", color = theme.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (hiddenAppPackages.isNotEmpty()) TextButton(onClick = { showHiddenInDrawer = !showHiddenInDrawer }) { Text(if (showHiddenInDrawer) "Gizlileri Sakla" else "Gizliler (${hiddenAppPackages.size})", color = theme.primaryAccent, fontSize = 12.sp) }
                }

                if (topUsedApps.isNotEmpty() && searchQuery.isBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Surface(color = theme.surfaceBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, theme.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("⭐ Bugün En Sık Kullanılanlar", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                topUsedApps.forEach { (app, count) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { showAppDrawer = false; launchApp(app.packageName) }.padding(4.dp)) {
                                        Image(painter = rememberDrawablePainter(app.icon), contentDescription = app.label, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
                                        Spacer(Modifier.height(3.dp))
                                        Text(app.label, color = theme.textPrimary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 64.dp))
                                        Text("${count}x açıldı", color = theme.secondaryAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Uygulama, kişi, link, not veya 12*8 ara...", color = theme.textSecondary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = theme.textSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, null, tint = theme.textSecondary, modifier = Modifier.size(18.dp)) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary)
                )

                Spacer(Modifier.height(10.dp))

                // Evrensel Arama Sonuçları (Matematik, Web Kısayolları, Notlar, Kişiler + Uygulamalar)
                val qTrim = searchQuery.trim()
                val mathRes = remember(qTrim) {
                    val cleaned = qTrim.replace(",", ".").replace("x", "*").replace("×", "*").replace("÷", "/")
                    if (cleaned.matches(Regex("^[0-9+\\-*/().\\s]+$")) && cleaned.any { it in "+-*/" }) {
                        evaluateSimpleMath(cleaned)?.takeIf { !it.isNaN() && !it.isInfinite() }?.let { DecimalFormat("#,##0.####").format(it) }
                    } else null
                }
                val matchedWebs = remember(webShortcuts, qTrim) {
                    if (qTrim.length < 2) emptyList() else webShortcuts.filter { it.title.contains(qTrim, true) || it.url.contains(qTrim, true) }.take(4)
                }
                val matchedNotes = remember(notesList, qTrim) {
                    if (qTrim.length < 2) emptyList() else notesList.filter { it.text.contains(qTrim, true) }.take(3)
                }
                val matchedContacts = remember(universalContacts, qTrim) {
                    if (qTrim.length < 2) emptyList() else {
                        val nq = normalizeTurkishForSearch(qTrim)
                        universalContacts.filter { normalizeTurkishForSearch(it.name).contains(nq) || it.phoneNumber.contains(qTrim) }.take(4)
                    }
                }
                val filteredApps = remember(allApps, qTrim, hiddenAppPackages, showHiddenInDrawer) {
                    allApps.filter { (showHiddenInDrawer || !hiddenAppPackages.contains(it.packageName)) && (qTrim.isBlank() || it.label.contains(qTrim, true)) }
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 1. Anlık Matematik Sonucu
                    if (mathRes != null) {
                        item {
                            Surface(color = theme.primaryAccent.copy(alpha = 0.18f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, theme.primaryAccent, RoundedCornerShape(14.dp)).clickable { copyToClipboard(mathRes) }) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("🧮", fontSize = 20.sp); Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("Hesaplama Sonucu: $mathRes", color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text("Kopyalamak için dokunun", color = theme.textSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Eşleşen Rehber Kişileri
                    if (matchedContacts.isNotEmpty()) {
                        item { Text("📞 Kişiler (${matchedContacts.size})", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        items(matchedContacts) { c ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(theme.surfaceBg).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, color = theme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(c.phoneNumber, color = theme.textSecondary, fontSize = 11.sp)
                                }
                                IconButton(onClick = { showAppDrawer = false; dialDirect(c.name, c.phoneNumber) }) { Icon(Icons.Default.Call, "Ara", tint = Color(0xFF30D158), modifier = Modifier.size(20.dp)) }
                                IconButton(onClick = { showAppDrawer = false; openWhatsAppDirect(c.name, c.phoneNumber) }) { Text("💬", fontSize = 18.sp) }
                            }
                        }
                    }

                    // 3. Eşleşen Web Kısayolları
                    if (matchedWebs.isNotEmpty()) {
                        item { Text("🌐 Web Kısayolları (${matchedWebs.size})", color = theme.secondaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        items(matchedWebs, key = { "uweb_${it.id}" }) { w ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(theme.surfaceBg).clickable { showAppDrawer = false; openWebUrl(w.url) }.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(w.emoji, fontSize = 20.sp); Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(w.title, color = theme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    Text(w.url, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    // 4. Eşleşen Notlar
                    if (matchedNotes.isNotEmpty()) {
                        item { Text("📌 Notlar (${matchedNotes.size})", color = Color(0xFFFFD60A), fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        items(matchedNotes, key = { "unote_${it.id}" }) { n ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(theme.surfaceBg).clickable { copyToClipboard(n.text) }.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(n.text, color = theme.textPrimary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${n.date} • Kopyalamak için dokun", color = theme.textSecondary, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    // 5. Uygulamalar
                    if (qTrim.isNotEmpty() && filteredApps.isNotEmpty()) {
                        item { Text("📱 Uygulamalar (${filteredApps.size})", color = theme.primaryAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                    items(filteredApps) { app ->
                        val entry = pinnedAppEntries.find { it.packageName == app.packageName }
                        val isHidden = hiddenAppPackages.contains(app.packageName)
                        val todayCount = appUsageMap[app.packageName] ?: 0
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(theme.surfaceBg).alpha(if (isHidden) 0.55f else 1f).clickable { showAppDrawer = false; launchApp(app.packageName) }.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(painter = rememberDrawablePainter(app.icon), contentDescription = app.label, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.label, color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (entry != null) Text("📌 ${entry.category}", color = theme.primaryAccent, fontSize = 11.sp)
                                    if (todayCount > 0) Text("📊 Bugün ${todayCount}x", color = theme.secondaryAccent, fontSize = 11.sp)
                                    if (isHidden) Text("🙈 Gizli", color = Color(0xFFFF9F0A), fontSize = 11.sp)
                                }
                            }
                            IconButton(onClick = { toggleHideApp(app.packageName) }) { Icon(if (isHidden) Icons.Default.Add else Icons.Default.Close, "Gizle/Göster", tint = theme.textSecondary, modifier = Modifier.size(18.dp)) }
                            IconButton(onClick = { if (entry == null && selectedCategory != "Tümü") assignAppToCategory(app.packageName, selectedCategory) else appCategoryPickerTarget = app }) { Icon(if (entry != null) Icons.Filled.Star else Icons.Outlined.StarBorder, null, tint = if (entry != null) Color(0xFFFF9F0A) else theme.textSecondary) }
                        }
                    }
                }
            }
        }
    }

    if (showAddWebDialog) {
        var title by remember { mutableStateOf("") }; var emoji by remember { mutableStateOf("🌐") }; var url by remember { mutableStateOf("") }
        val cats = remember(categoryTabs) { categoryTabs.map { it.name } }
        var category by remember { mutableStateOf(if (selectedCategory in cats) selectedCategory else (cats.firstOrNull() ?: "Araçlar")) }
        AlertDialog(
            onDismissRequest = { showAddWebDialog = false },
            containerColor = theme.cardBg,
            title = { Text("🌐 Web Kısayolu Ekle", color = theme.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Kısayol Adı") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = emoji, onValueChange = { if (it.length <= 4) emoji = it }, label = { Text("Emoji") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Web Adresi") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cats.forEach { cat ->
                            val ic = categoryTabs.find { it.name == cat }?.icon ?: ""
                            Surface(color = if (category == cat) theme.primaryAccent else theme.surfaceBg, shape = CircleShape, modifier = Modifier.clickable { category = cat }) {
                                Text("$ic $cat".trim(), color = if (category == cat) Color.White else theme.textPrimary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                    TextButton(onClick = { saveWebShortcutList(getDefaultWebShortcuts()); showAddWebDialog = false }, modifier = Modifier.fillMaxWidth()) { Text("🔄 16 Varsayılan Linki Yükle", color = theme.primaryAccent, fontSize = 12.sp) }
                }
            },
            confirmButton = { Button(onClick = { if (title.isNotBlank() && url.isNotBlank()) { saveWebShortcutList(webShortcuts + WebShortcut(UUID.randomUUID().toString(), title.trim(), emoji.ifBlank { "🌐" }, url.trim(), category)); showAddWebDialog = false } }) { Text("Ekle") } },
            dismissButton = { TextButton(onClick = { showAddWebDialog = false }) { Text("İptal", color = theme.textSecondary) } }
        )
    }

    if (showSettingsDialog) {
        var tempKey by remember { mutableStateOf(apiKey) }; var tempModel by remember { mutableStateOf(selectedModel) }
        var tempPrompt by remember { mutableStateOf(systemPrompt) }; var tempTheme by remember { mutableStateOf(selectedThemeId) }
        var tempCity by remember { mutableStateOf(cityName) }; var tempSpeak by remember { mutableStateOf(autoSpeak) }
        var tempWall by remember { mutableStateOf(useWallpaper) }; var tempSearch by remember { mutableStateOf(enableWebSearch) }
        var tempWordCard by remember { mutableStateOf(showWordCard) }; var tempLang by remember { mutableStateOf(wordLangFilter) }
        var newLabel by remember { mutableStateOf("") }; var newPrompt by remember { mutableStateOf("") }; var newAuto by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = theme.cardBg,
            title = { Text("⚙️ AI Hub Ayarları", color = theme.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    APP_THEMES.forEach { t ->
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (tempTheme == t.id) theme.primaryAccent.copy(alpha = 0.2f) else theme.surfaceBg).clickable { tempTheme = t.id; selectedThemeId = t.id; prefs.edit().putString("app_theme_id", t.id).apply() }.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(20.dp).clip(CircleShape).background(t.previewColor).border(1.dp, Color.Gray, CircleShape))
                            Spacer(Modifier.width(10.dp)); Text(t.name, color = theme.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            RadioButton(selected = tempTheme == t.id, onClick = { tempTheme = t.id; selectedThemeId = t.id; prefs.edit().putString("app_theme_id", t.id).apply() })
                        }
                    }
                    OutlinedTextField(value = tempKey, onValueChange = { tempKey = it }, label = { Text("Gemini API Anahtarı") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = tempCity, onValueChange = { tempCity = it }, label = { Text("Şehir") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = tempPrompt, onValueChange = { tempPrompt = it }, label = { Text("Sistem Talimatı") }, maxLines = 2, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tümü", "İngilizce", "Latince", "Farsça").forEach { l -> Surface(color = if (tempLang == l) theme.primaryAccent else theme.surfaceBg, shape = CircleShape, modifier = Modifier.clickable { tempLang = l }) { Text(l, color = if (tempLang == l) Color.White else theme.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) } }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Kelime Kartı", color = theme.textPrimary, fontSize = 12.sp); Switch(tempWordCard, { tempWordCard = it }) }
                    FREE_TIER_MODELS.forEach { opt ->
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (tempModel == opt.id) theme.primaryAccent.copy(alpha = 0.2f) else theme.surfaceBg).clickable { tempModel = opt.id }.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = tempModel == opt.id, onClick = { tempModel = opt.id })
                            Column { Text(opt.title, color = theme.textPrimary, fontSize = 12.sp); Text(opt.subtitle, color = theme.textSecondary, fontSize = 10.sp) }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Canlı Google Araması", color = theme.textPrimary, fontSize = 12.sp); Switch(tempSearch, { tempSearch = it }) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Otomatik Sesli Oku", color = theme.textPrimary, fontSize = 12.sp); Switch(tempSpeak, { tempSpeak = it }) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Duvar Kağıdını Göster", color = theme.textPrimary, fontSize = 12.sp); Switch(tempWall, { tempWall = it }) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { copyToClipboard(exportBackupJson(prefs)) }, modifier = Modifier.weight(1f)) { Text("📋 Yedekle", fontSize = 11.sp) }
                        OutlinedButton(onClick = {
                            val pasted = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip?.getItemAt(0)?.text?.toString()
                            if (!pasted.isNullOrBlank() && importBackupJson(prefs, pasted)) {
                                apiKey = prefs.getString("gemini_api_key", "") ?: ""; tempKey = apiKey
                                webShortcuts = loadWebShortcuts(prefs); quickChips = loadQuickChips(prefs); notesList = loadNotes(prefs)
                                favoriteContacts = loadFavoriteContacts(prefs); categoryTabs = loadCategoryTabs(prefs); pinnedAppEntries = loadPinnedAppEntries(prefs)
                                customDockPackages = loadCustomDockPackages(prefs); hiddenAppPackages = loadHiddenPackages(prefs)
                                Toast.makeText(context, "✅ Geri yüklendi", Toast.LENGTH_SHORT).show()
                            }
                        }, modifier = Modifier.weight(1f)) { Text("📥 Geri Yükle", fontSize = 11.sp) }
                    }
                    quickChips.forEach { chip ->
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(theme.surfaceBg).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(chip.label, color = theme.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { saveQuickChipList(quickChips.filterNot { it.id == chip.id }) }, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF453A), modifier = Modifier.size(16.dp)) }
                        }
                    }
                    OutlinedTextField(value = newLabel, onValueChange = { newLabel = it }, label = { Text("Yeni Buton Adı") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    OutlinedTextField(value = newPrompt, onValueChange = { newPrompt = it }, label = { Text("Komut Metni") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = theme.textPrimary, unfocusedTextColor = theme.textPrimary))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Anında Gönder", color = theme.textSecondary, fontSize = 11.sp); Switch(newAuto, { newAuto = it }) }
                    Button(onClick = { if (newLabel.isNotBlank() && newPrompt.isNotBlank()) { saveQuickChipList(quickChips + QuickPromptChip(UUID.randomUUID().toString(), newLabel.trim(), newPrompt.trim(), newAuto)); newLabel = ""; newPrompt = "" } }, modifier = Modifier.fillMaxWidth()) { Text("+ Buton Ekle", fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim(); selectedModel = tempModel.trim(); systemPrompt = tempPrompt.trim().ifBlank { DEFAULT_SYSTEM_PROMPT }
                    selectedThemeId = tempTheme; cityName = tempCity.trim().ifBlank { "Ankara" }; autoSpeak = tempSpeak; useWallpaper = tempWall; enableWebSearch = tempSearch; showWordCard = tempWordCard; wordLangFilter = tempLang
                    prefs.edit().putString("gemini_api_key", apiKey).putString("gemini_model", selectedModel).putString("gemini_system_prompt", systemPrompt).putString("app_theme_id", selectedThemeId).putString("weather_city", cityName).putBoolean("auto_speak", autoSpeak).putBoolean("use_wallpaper", useWallpaper).putBoolean("enable_web_search", enableWebSearch).putBoolean("show_word_card", showWordCard).putString("word_lang_filter", wordLangFilter).apply()
                    showSettingsDialog = false
                }) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showSettingsDialog = false }) { Text("İptal", color = theme.textSecondary) } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosDockIcon(icon: ImageVector, label: String, bgColor: Color, iconTint: Color = Color.White, labelColor: Color = Color.Gray, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(14.dp)).combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(horizontal = 4.dp, vertical = 2.dp)) {
        Box(modifier = Modifier.size(48.dp).shadow(4.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)).background(bgColor), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(24.dp)) }
        Spacer(Modifier.height(3.dp)); Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = labelColor)
    }
}

@Composable
fun ControlCenterTile(modifier: Modifier = Modifier, icon: ImageVector, title: String, subtitle: String, isActive: Boolean, activeColor: Color, surfaceColor: Color, textColor: Color, onClick: () -> Unit) {
    Column(modifier = modifier.clip(RoundedCornerShape(16.dp)).background(if (isActive) activeColor.copy(alpha = 0.22f) else surfaceColor).border(1.dp, if (isActive) activeColor else Color.Transparent, RoundedCornerShape(16.dp)).clickable { onClick() }.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(if (isActive) activeColor else Color.Gray.copy(alpha = 0.35f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = if (isActive && activeColor == Color(0xFFFFD60A)) Color.Black else Color.White, modifier = Modifier.size(18.dp)) }
        Text(title, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = textColor.copy(alpha = 0.7f), fontSize = 10.sp)
    }
}

// YARDIMCI FONKSİYONLAR

fun loadAllContactsSafe(context: Context): List<ContactMatch> = try {
    val list = mutableListOf<ContactMatch>()
    context.contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null)?.use { c ->
        while (c.moveToNext()) {
            val fn = c.getString(0)?.trim() ?: ""; val num = c.getString(1)?.trim() ?: ""
            if (fn.isNotEmpty() && num.isNotEmpty()) list.add(ContactMatch(fn, num))
        }
    }
    list.distinctBy { "${it.name}_${it.phoneNumber}" }
} catch (_: Exception) { emptyList() }

fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun loadDailyAppUsage(prefs: SharedPreferences): Map<String, Int> {
    val today = todayDateKey()
    if (prefs.getString("app_usage_date_v14", "") != today) {
        prefs.edit().putString("app_usage_date_v14", today).putString("app_usage_map_v14", "{}").apply()
        return emptyMap()
    }
    return try {
        val obj = JSONObject(prefs.getString("app_usage_map_v14", "{}") ?: "{}")
        mutableMapOf<String, Int>().apply { obj.keys().forEach { k -> put(k, obj.optInt(k, 0)) } }
    } catch (_: Exception) { emptyMap() }
}

fun recordAppLaunchUsage(prefs: SharedPreferences, pkg: String): Map<String, Int> {
    val current = loadDailyAppUsage(prefs).toMutableMap()
    current[pkg] = (current[pkg] ?: 0) + 1
    val obj = JSONObject().apply { current.forEach { (k, v) -> put(k, v) } }
    prefs.edit().putString("app_usage_date_v14", todayDateKey()).putString("app_usage_map_v14", obj.toString()).apply()
    return current
}

fun saveHiddenPackages(prefs: SharedPreferences, set: Set<String>) { prefs.edit().putStringSet("hidden_apps_v13", set).apply() }
fun loadHiddenPackages(prefs: SharedPreferences): Set<String> = prefs.getStringSet("hidden_apps_v13", emptySet()) ?: emptySet()

fun saveCustomDockPackages(prefs: SharedPreferences, list: List<String>) {
    prefs.edit().putString("custom_dock_v12_json", JSONArray().apply { list.take(4).forEach { put(it) } }.toString()).apply()
}

fun loadCustomDockPackages(prefs: SharedPreferences): List<String> {
    val raw = prefs.getString("custom_dock_v12_json", null) ?: return listOf("", "", "", "")
    return try { val arr = JSONArray(raw); MutableList(4) { i -> if (i < arr.length()) arr.getString(i) else "" } } catch (_: Exception) { listOf("", "", "", "") }
}

fun savePinnedAppEntries(prefs: SharedPreferences, list: List<PinnedAppEntry>) {
    prefs.edit().putString("pinned_apps_v10_json", JSONArray().apply { list.forEach { put(JSONObject().apply { put("packageName", it.packageName); put("category", it.category) }) } }.toString()).apply()
}

fun loadPinnedAppEntries(prefs: SharedPreferences): List<PinnedAppEntry> {
    val raw = prefs.getString("pinned_apps_v10_json", null)
    if (raw != null) return try { val arr = JSONArray(raw); (0 until arr.length()).map { val o = arr.getJSONObject(it); PinnedAppEntry(o.getString("packageName"), o.optString("category", "Uygulamalar")) } } catch (_: Exception) { emptyList() }
    val migrated = (prefs.getStringSet("pinned_apps", emptySet()) ?: emptySet()).map { PinnedAppEntry(it, "Uygulamalar") }
    if (migrated.isNotEmpty()) savePinnedAppEntries(prefs, migrated)
    return migrated
}

fun saveCategoryTabs(prefs: SharedPreferences, list: List<CategoryTab>) {
    prefs.edit().putString("category_tabs_v9_json", JSONArray().apply { list.forEach { put(JSONObject().apply { put("name", it.name); put("icon", it.icon); put("isBuiltIn", it.isBuiltIn) }) } }.toString()).apply()
}

fun loadCategoryTabs(prefs: SharedPreferences): List<CategoryTab> {
    val raw = prefs.getString("category_tabs_v9_json", null)
    if (raw != null) return try { val arr = JSONArray(raw); if (arr.length() == 0) getDefaultCategoryTabs() else (0 until arr.length()).map { val o = arr.getJSONObject(it); CategoryTab(o.getString("name"), o.optString("icon", "📁"), o.optBoolean("isBuiltIn", false)) } } catch (_: Exception) { getDefaultCategoryTabs() }
    val base = getDefaultCategoryTabs().toMutableList()
    prefs.getString("custom_categories_json", null)?.let { r -> try { val a = JSONArray(r); for (i in 0 until a.length()) { val n = a.getString(i); if (base.none { it.name.equals(n, true) }) base.add(CategoryTab(n, "📁", false)) } } catch (_: Exception) {} }
    saveCategoryTabs(prefs, base); return base
}

fun evaluateSimpleMath(expr: String): Double? = try {
    object : Any() {
        var pos = -1; var ch = 0
        fun nextChar() { ch = if (++pos < expr.length) expr[pos].code else -1 }
        fun eat(c: Int): Boolean { while (ch == ' '.code) nextChar(); if (ch == c) { nextChar(); return true }; return false }
        fun parse(): Double { nextChar(); val x = parseExpression(); if (pos < expr.length) throw RuntimeException(); return x }
        fun parseExpression(): Double { var x = parseTerm(); while (true) { when { eat('+'.code) -> x += parseTerm(); eat('-'.code) -> x -= parseTerm(); else -> return x } } }
        fun parseTerm(): Double { var x = parseFactor(); while (true) { when { eat('*'.code) -> x *= parseFactor(); eat('/'.code) -> x /= parseFactor(); else -> return x } } }
        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor(); if (eat('-'.code)) return -parseFactor()
            val start = pos
            return if (eat('('.code)) { val x = parseExpression(); eat(')'.code); x }
            else if (ch in '0'.code..'9'.code || ch == '.'.code) { while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar(); expr.substring(start, pos).toDouble() }
            else throw RuntimeException()
        }
    }.parse()
} catch (_: Exception) { null }

suspend fun extractDocumentFromUri(context: Context, uri: Uri): AttachedDocument? = withContext(Dispatchers.IO) {
    try {
        var name = "belge"
        context.contentResolver.query(uri, null, null, null, null)?.use { c -> val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (c.moveToFirst() && i >= 0) name = c.getString(i) ?: "belge" }
        val mime = context.contentResolver.getType(uri) ?: ""
        if (mime == "application/pdf" || name.lowercase(Locale.US).endsWith(".pdf")) {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@withContext null
            val pages = mutableListOf<String>()
            pfd.use { d ->
                PdfRenderer(d).use { r ->
                    for (i in 0 until minOf(r.pageCount, 4)) {
                        r.openPage(i).use { p ->
                            val bmp = Bitmap.createBitmap((p.width * 1.5f).toInt().coerceAtMost(1200), (p.height * 1.5f).toInt().coerceAtMost(1600), Bitmap.Config.ARGB_8888)
                            android.graphics.Canvas(bmp).drawColor(android.graphics.Color.WHITE)
                            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            pages.add(bitmapToBase64(bmp)); bmp.recycle()
                        }
                    }
                }
            }
            if (pages.isEmpty()) null else AttachedDocument(name, null, pages)
        } else {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
            if (text.isBlank()) null else AttachedDocument(name, text, emptyList())
        }
    } catch (_: Exception) { null }
}

fun resolvePickedContact(context: Context, uri: Uri): ContactMatch? = try {
    context.contentResolver.query(uri, null, null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val id = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
            val name = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)) ?: "Kişi"
            context.contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER), "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?", arrayOf(id), null)?.use { pc ->
                if (pc.moveToFirst()) { val phone = pc.getString(0)?.trim() ?: ""; if (phone.isNotEmpty()) return ContactMatch(name, phone) }
            }
        }
    }; null
} catch (_: Exception) { null }

fun formatPhoneForWhatsApp(raw: String): String {
    var d = raw.replace(Regex("[^0-9]"), "")
    if (d.startsWith("00")) d = d.substring(2) else if (d.startsWith("0") && d.length == 11) d = "90" + d.substring(1) else if (d.length == 10 && d.startsWith("5")) d = "90$d"
    return d
}

fun normalizeTurkishForSearch(input: String): String = input.lowercase(Locale("tr")).replace('ı', 'i').replace('ğ', 'g').replace('ü', 'u').replace('ş', 's').replace('ö', 'o').replace('ç', 'c').replace(Regex("[^a-z0-9\\s]"), "").trim()

fun findContactByName(context: Context, queryName: String): ContactMatch? = try {
    val tr = Locale("tr"); val rawL = queryName.lowercase(tr).trim(); val stemL = rawL.replace(Regex("(mı|mi|mu|mü|yı|yi|yu|yü|ı|i|u|ü)$"), "")
    val nQ = normalizeTurkishForSearch(queryName); val nS = normalizeTurkishForSearch(stemL); val list = loadAllContactsSafe(context)
    list.firstOrNull { it.name.lowercase(tr) == rawL }
        ?: list.firstOrNull { val n = normalizeTurkishForSearch(it.name); n == nQ || (nS.length >= 3 && n == nS) || n.startsWith("$nQ ") }
        ?: list.firstOrNull { val n = normalizeTurkishForSearch(it.name); n.contains(nQ) || (nS.length >= 3 && n.contains(nS)) }
} catch (_: Exception) { null }

fun saveFavoriteContacts(prefs: SharedPreferences, list: List<FavoriteContact>) {
    prefs.edit().putString("favorite_contacts_json", JSONArray().apply { list.forEach { put(JSONObject().apply { put("id", it.id); put("name", it.name); put("phoneNumber", it.phoneNumber) }) } }.toString()).apply()
}

fun loadFavoriteContacts(prefs: SharedPreferences): List<FavoriteContact> {
    val raw = prefs.getString("favorite_contacts_json", null) ?: return emptyList()
    return try { val arr = JSONArray(raw); (0 until arr.length()).map { val o = arr.getJSONObject(it); FavoriteContact(o.getString("id"), o.getString("name"), o.getString("phoneNumber")) } } catch (_: Exception) { emptyList() }
}

fun exportBackupJson(prefs: SharedPreferences): String = JSONObject().apply {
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
    put("custom_dock_v12_json", prefs.getString("custom_dock_v12_json", "[]"))
    put("hidden_apps_v13", JSONArray((prefs.getStringSet("hidden_apps_v13", emptySet()) ?: emptySet()).toList()))
}.toString()

fun importBackupJson(prefs: SharedPreferences, jsonStr: String): Boolean = try {
    val obj = JSONObject(jsonStr)
    if (!obj.optBoolean("aihub_backup_v1", false)) false else {
        val hiddenSet = mutableSetOf<String>()
        obj.optJSONArray("hidden_apps_v13")?.let { arr -> for (i in 0 until arr.length()) hiddenSet.add(arr.getString(i)) }
        prefs.edit()
            .putString("gemini_api_key", obj.optString("gemini_api_key", ""))
            .putString("gemini_model", obj.optString("gemini_model", "gemini-2.5-flash-lite"))
            .putString("gemini_system_prompt", obj.optString("gemini_system_prompt", DEFAULT_SYSTEM_PROMPT))
            .putString("app_theme_id", obj.optString("app_theme_id", "ios_dark"))
            .putString("weather_city", obj.optString("weather_city", "Ankara"))
            .putString("web_shortcuts_json", obj.optString("web_shortcuts_json", "[]"))
            .putString("quick_chips_json", obj.optString("quick_chips_json", "[]"))
            .putString("notes_json", obj.optString("notes_json", "[]"))
            .putString("favorite_contacts_json", obj.optString("favorite_contacts_json", "[]"))
            .putString("category_tabs_v9_json", obj.optString("category_tabs_v9_json", "[]"))
            .putString("pinned_apps_v10_json", obj.optString("pinned_apps_v10_json", "[]"))
            .putString("custom_dock_v12_json", obj.optString("custom_dock_v12_json", "[]"))
            .putStringSet("hidden_apps_v13", hiddenSet)
            .putBoolean("defaults_seeded_v2", true)
            .apply()
        true
    }
} catch (_: Exception) { false }

@SuppressLint("MissingPermission")
fun loadSystemWallpaperSafely(context: Context): Drawable? = try { WallpaperManager.getInstance(context).drawable } catch (_: Exception) { null }

suspend fun fetchWeatherInfo(city: String): String = withContext(Dispatchers.IO) {
    try {
        val conn = (URL("https://wttr.in/${URLEncoder.encode(city, "UTF-8")}?format=%c%t").openConnection() as HttpURLConnection).apply { connectTimeout = 5000; readTimeout = 5000; setRequestProperty("User-Agent", "curl/7.68.0") }
        val text = conn.inputStream.bufferedReader().use { it.readText() }.trim()
        if (text.isNotEmpty() && text.length < 25) text else "🌤️ --°C"
    } catch (_: Exception) { "🌤️ --°C" }
}

fun scaleBitmapDown(bitmap: Bitmap, maxDim: Int): Bitmap {
    val ratio = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height)
    return if (ratio >= 1f) bitmap else Bitmap.createScaledBitmap(bitmap, (bitmap.width * ratio).toInt(), (bitmap.height * ratio).toInt(), true)
}

fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? = try { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } } catch (_: Exception) { null }

fun bitmapToBase64(bitmap: Bitmap): String {
    val stream = ByteArrayOutputStream(); bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
    return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
}

fun saveQuickChips(prefs: SharedPreferences, list: List<QuickPromptChip>) {
    prefs.edit().putString("quick_chips_json", JSONArray().apply { list.forEach { put(JSONObject().apply { put("id", it.id); put("label", it.label); put("promptText", it.promptText); put("sendImmediately", it.sendImmediately) }) } }.toString()).apply()
}

fun loadQuickChips(prefs: SharedPreferences): List<QuickPromptChip> {
    val raw = prefs.getString("quick_chips_json", null) ?: return getDefaultQuickChips()
    return try { val arr = JSONArray(raw); if (arr.length() == 0) getDefaultQuickChips() else (0 until arr.length()).map { val o = arr.getJSONObject(it); QuickPromptChip(o.getString("id"), o.getString("label"), o.getString("promptText"), o.optBoolean("sendImmediately", true)) } } catch (_: Exception) { getDefaultQuickChips() }
}

fun saveNotes(prefs: SharedPreferences, list: List<NoteItem>) {
    prefs.edit().putString("notes_json", JSONArray().apply { list.forEach { put(JSONObject().apply { put("id", it.id); put("text", it.text); put("date", it.date) }) } }.toString()).apply()
}

fun loadNotes(prefs: SharedPreferences): List<NoteItem> {
    val raw = prefs.getString("notes_json", null) ?: return emptyList()
    return try { val arr = JSONArray(raw); (0 until arr.length()).map { val o = arr.getJSONObject(it); NoteItem(o.getString("id"), o.getString("text"), o.getString("date")) } } catch (_: Exception) { emptyList() }
}

fun saveWebShortcuts(prefs: SharedPreferences, list: List<WebShortcut>) {
    prefs.edit().putString("web_shortcuts_json", JSONArray().apply { list.forEach { put(JSONObject().apply { put("id", it.id); put("title", it.title); put("emoji", it.emoji); put("url", it.url); put("category", it.category) }) } }.toString()).putBoolean("defaults_seeded_v2", true).apply()
}

fun loadWebShortcuts(prefs: SharedPreferences): List<WebShortcut> {
    val raw = prefs.getString("web_shortcuts_json", null)
    if (raw == null || !prefs.getBoolean("defaults_seeded_v2", false)) { val d = getDefaultWebShortcuts(); saveWebShortcuts(prefs, d); return d }
    return try { val arr = JSONArray(raw); (0 until arr.length()).map { val o = arr.getJSONObject(it); WebShortcut(o.getString("id"), o.getString("title"), o.getString("emoji"), o.getString("url"), o.optString("category", "Araçlar")) } } catch (_: Exception) { getDefaultWebShortcuts() }
}

fun saveChatHistory(prefs: SharedPreferences, messages: List<ChatMessage>) {
    prefs.edit().putString("chat_history_json", JSONArray().apply { messages.takeLast(30).forEach { put(JSONObject().apply { put("text", it.text); put("isUser", it.isUser); put("isSystem", it.isSystem); put("hasImage", it.hasImage); if (it.attachmentName != null) put("attachmentName", it.attachmentName) }) } }.toString()).apply()
}

fun loadChatHistory(prefs: SharedPreferences): List<ChatMessage> {
    val raw = prefs.getString("chat_history_json", null) ?: return emptyList()
    return try { val arr = JSONArray(raw); (0 until arr.length()).map { val o = arr.getJSONObject(it); ChatMessage(o.getString("text"), o.getBoolean("isUser"), o.optBoolean("isSystem", false), o.optBoolean("hasImage", false), o.optString("attachmentName", "").ifBlank { null }) } } catch (_: Exception) { emptyList() }
}

suspend fun loadInstalledApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    pm.queryIntentActivities(Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }, PackageManager.MATCH_ALL)
        .filter { it.activityInfo.packageName != context.packageName }
        .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale("tr")) }
}

suspend fun callGeminiApiMultimodal(
    apiKey: String, model: String, systemInstructionText: String,
    history: List<ChatMessage>, latestOverridePrompt: String,
    imageBitmap: Bitmap?, pdfPagesBase64: List<String>, useGoogleSearch: Boolean
): String = withContext(Dispatchers.IO) {
    try {
        val conn = (URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; setRequestProperty("Content-Type", "application/json"); doOutput = true
        }
        val filtered = history.filter { !it.isSystem }.takeLast(12)
        val contentsArray = JSONArray()
        filtered.forEachIndexed { idx, msg ->
            val parts = JSONArray()
            val isLatest = (idx == filtered.lastIndex && msg.isUser)
            parts.put(JSONObject().put("text", if (isLatest) latestOverridePrompt else msg.text))
            if (isLatest && imageBitmap != null) parts.put(JSONObject().put("inlineData", JSONObject().apply { put("mimeType", "image/jpeg"); put("data", bitmapToBase64(imageBitmap)) }))
            if (isLatest && pdfPagesBase64.isNotEmpty()) pdfPagesBase64.forEach { b64 -> parts.put(JSONObject().put("inlineData", JSONObject().apply { put("mimeType", "image/jpeg"); put("data", b64) })) }
            contentsArray.put(JSONObject().apply { put("role", if (msg.isUser) "user" else "model"); put("parts", parts) })
        }
        val body = JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstructionText))))
            put("contents", contentsArray)
            if (useGoogleSearch) put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        val resText = (if (code in 200..299) conn.inputStream else conn.errorStream).bufferedReader().use { it.readText() }
        val json = JSONObject(resText)
        if (code !in 200..299) return@withContext "❌ Hata ($code): ${json.optJSONObject("error")?.optString("message") ?: "API hatası"}"
        val cand = json.getJSONArray("candidates").getJSONObject(0)
        val mainText = cand.getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
        val chunks = cand.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
        val sources = mutableListOf<String>()
        if (chunks != null) for (i in 0 until minOf(chunks.length(), 3)) chunks.optJSONObject(i)?.optJSONObject("web")?.optString("title")?.takeIf { it.isNotBlank() && !sources.contains(it) }?.let { sources.add(it) }
        if (sources.isNotEmpty()) "$mainText\n\n🌐 Kaynaklar: ${sources.joinToString(" • ")}" else mainText
    } catch (e: Exception) { "❌ Bağlantı hatası: ${e.localizedMessage}" }
}
