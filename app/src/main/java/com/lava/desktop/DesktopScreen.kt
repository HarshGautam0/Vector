package com.lava.desktop

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.pow

private val AccentBlue = Color(0xFF0878D1)

private fun readableOn(color: Color): Color {
    fun channel(value: Float): Float = if (value <= 0.04045f) value / 12.92f else ((value + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
    val luminance = 0.2126f * channel(color.red) + 0.7152f * channel(color.green) + 0.0722f * channel(color.blue)
    return if (luminance > 0.42f) Color(0xFF17212B) else Color.White
}

private val AccentChoices = listOf(
    Color(0xFF0878D1), // Blue
    Color(0xFF00A6A6), // Teal
    Color(0xFF7654D6), // Purple
    Color(0xFFE06A32), // Orange
    Color(0xFFD34D83), // Pink
    Color(0xFF388E3C), // Green
    Color(0xFFE53935), // Red
    Color(0xFF00BCD4), // Cyan
    Color(0xFFFFB300), // Amber
    Color(0xFF3F51B5), // Indigo
    Color(0xFF8BC34A), // Lime
    Color(0xFFFF7043)  // Coral
)

private data class DesktopTheme(
    val name: String,
    val start: Color,
    val middle: Color,
    val end: Color,
    val panel: Color,
    val dark: Boolean
)

private val DesktopThemes = listOf(
    DesktopTheme("Aurora Blue", Color(0xFF0756A8), Color(0xFF1678D2), Color(0xFF62B5ED), Color(0xEB10243E), true),
    DesktopTheme("Midnight Black", Color(0xFF080D18), Color(0xFF17243A), Color(0xFF263B59), Color(0xF2253042), true),
    DesktopTheme("Neon Purple", Color(0xFF28145C), Color(0xFF5931A5), Color(0xFF9872E8), Color(0xF2252038), true),
    DesktopTheme("Ocean Teal", Color(0xFF064C55), Color(0xFF087F8C), Color(0xFF36B8B0), Color(0xF2F0FBFA), false),
    DesktopTheme("Light Glass", Color(0xFF8AB8D8), Color(0xFFB8D6E8), Color(0xFFE0EFF8), Color(0xF2FFFFFF), false),
    DesktopTheme("Graphite", Color(0xFF17191F), Color(0xFF30343D), Color(0xFF555D69), Color(0xF2262931), true),
    DesktopTheme("Rose Gold", Color(0xFF6D3F4B), Color(0xFFB56D78), Color(0xFFE4A6A0), Color(0xF2FFF7F5), false),
    DesktopTheme("Forest Green", Color(0xFF123B2B), Color(0xFF236447), Color(0xFF4A9870), Color(0xF222382E), true),
    DesktopTheme("Sunset", Color(0xFF512B62), Color(0xFFB34D56), Color(0xFFFF9B54), Color(0xF2FFF7F0), false),
    DesktopTheme("Arctic Silver", Color(0xFF526779), Color(0xFF9BAFBE), Color(0xFFE4EDF2), Color(0xF2F5F8FA), false),
    DesktopTheme("Crimson Night", Color(0xFF250D18), Color(0xFF5A1C32), Color(0xFF9E3150), Color(0xF22C1822), true)
)

private enum class DesktopPanel { START, SETTINGS, NOTES, CALENDAR, WEATHER, CALCULATOR, QUICK_SETTINGS, STOPWATCH, TIMER, MUSIC, PHOTO }

private data class InstalledApp(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap
)

private tailrec fun Context.findActivity(): android.app.Activity? = when (this) {
    is android.app.Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun DesktopScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("lava_desktop_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val appWidgetManager = remember { AppWidgetManager.getInstance(context) }
    val appWidgetHost = remember { AppWidgetHost(context, 0x564543) }
   
    LaunchedEffect(Unit) { DesktopWorkspaceManager.ensureMigrated(prefs) }
    //val launchLockScreenPicker = rememberLockScreenWallpaperLauncher()

    var currentDesktop by remember { mutableIntStateOf(prefs.getInt("current_desktop", 1)) }
    var desktopPackages by remember { mutableStateOf(DesktopWorkspaceManager.getDesktopApps(prefs, currentDesktop)) }
    var openedAppPackages by remember { mutableStateOf(DesktopWorkspaceManager.getOpenedApps(prefs, currentDesktop)) }
    var pinnedPackages by remember { mutableStateOf(DesktopWorkspaceManager.getPinnedApps(prefs, currentDesktop)) }
    var nativeWidgetIds by remember { mutableStateOf(DesktopWorkspaceManager.getWidgetIds(prefs, currentDesktop)) }
    var nativeWidgetWidths by remember { mutableStateOf(DesktopWorkspaceManager.getWidgetWidths(prefs, currentDesktop)) }
    var nativeWidgetHeights by remember { mutableStateOf(DesktopWorkspaceManager.getWidgetHeights(prefs, currentDesktop)) }
    var photoVisible by remember { mutableStateOf(DesktopWorkspaceManager.getPhotoVisible(prefs, currentDesktop)) }
    var photoUri by remember { mutableStateOf(DesktopWorkspaceManager.getPhotoUri(prefs, currentDesktop)) }
    var wallpaperUri by remember { mutableStateOf(DesktopWorkspaceManager.getWallpaperUri(prefs, currentDesktop)) }
    var noteText by remember { mutableStateOf(DesktopWorkspaceManager.getNote(prefs, currentDesktop)) }
    var snapToGrid by remember { mutableStateOf(DesktopWorkspaceManager.getSnapToGrid(prefs, currentDesktop)) }
    var draggingFromStartApp by remember { mutableStateOf<InstalledApp?>(null) }
    var draggingFromStartOffset by remember { mutableStateOf(Offset.Zero) }


    LaunchedEffect(currentDesktop) {
        desktopPackages = DesktopWorkspaceManager.getDesktopApps(prefs, currentDesktop)
        openedAppPackages = DesktopWorkspaceManager.getOpenedApps(prefs, currentDesktop)
        pinnedPackages = DesktopWorkspaceManager.getPinnedApps(prefs, currentDesktop)
        nativeWidgetIds = DesktopWorkspaceManager.getWidgetIds(prefs, currentDesktop)
        nativeWidgetWidths = DesktopWorkspaceManager.getWidgetWidths(prefs, currentDesktop)
        nativeWidgetHeights = DesktopWorkspaceManager.getWidgetHeights(prefs, currentDesktop)
        photoVisible = DesktopWorkspaceManager.getPhotoVisible(prefs, currentDesktop)
        photoUri = DesktopWorkspaceManager.getPhotoUri(prefs, currentDesktop)
        wallpaperUri = DesktopWorkspaceManager.getWallpaperUri(prefs, currentDesktop)
        noteText = DesktopWorkspaceManager.getNote(prefs, currentDesktop)
        snapToGrid = DesktopWorkspaceManager.getSnapToGrid(prefs, currentDesktop)
    }

    var pendingWidgetId by remember { mutableIntStateOf(-1) }
    var pendingWidgetProvider by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }
    var showWidgetProviderPicker by remember { mutableStateOf(false) }
    var availableWidgetProviders by remember { mutableStateOf<List<AppWidgetProviderInfo>>(emptyList()) }
    var openPanel by remember { mutableStateOf<DesktopPanel?>(null) }
    var draggingShortcut by remember { mutableStateOf(false) }
    var activeNativeWidgetId by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(activeNativeWidgetId) {
        val selectedId = activeNativeWidgetId ?: return@LaunchedEffect
        delay(7000)
        if (activeNativeWidgetId == selectedId) activeNativeWidgetId = null
    }
    var searchText by remember { mutableStateOf("") }
    var welcomeName by remember { mutableStateOf(prefs.getString("welcome_name", "Welcome") ?: "Welcome") }
    var city by remember { mutableStateOf(prefs.getString("weather_city", "Muzaffarnagar") ?: "Muzaffarnagar") }
    var weatherText by remember { mutableStateOf(prefs.getString("weather_text", "Set your city and fetch current weather") ?: "") }
    var weatherBusy by remember { mutableStateOf(false) }
    var musicUri by remember { mutableStateOf(prefs.getString("music_uri", null)) }
    var stopwatchRunning by remember { mutableStateOf(false) }
    var stopwatchStartedAt by remember { mutableLongStateOf(0L) }
    var stopwatchElapsed by remember { mutableLongStateOf(0L) }
    var timerMinutes by remember { mutableIntStateOf(1) }
    var timerRemaining by remember { mutableLongStateOf(0L) }
    var timerRunning by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var musicPlaying by remember { mutableStateOf(false) }
    var themeIndex by remember { mutableIntStateOf(prefs.getInt("theme_index", 0).coerceIn(0, DesktopThemes.lastIndex)) }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent_index", 0).coerceIn(0, AccentChoices.lastIndex)) }
    var taskbarTransparent by remember { mutableStateOf(prefs.getBoolean("taskbar_transparent", true)) }
    var taskbarAccentMode by remember { mutableStateOf(prefs.getBoolean("taskbar_accent_mode", false)) }
    var splitFirstAppPkg by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPercent by remember { mutableIntStateOf(readBatteryPercent(context)) }
    var calculatorDisplay by remember { mutableStateOf("0") }
    var calculatorFirst by remember { mutableDoubleStateOf(0.0) }
    var calculatorOperator by remember { mutableStateOf("") }
    var calculatorFresh by remember { mutableStateOf(true) }
    DisposableEffect(Unit) { onDispose { try { mediaPlayer?.release() } catch (_: Exception) { } } }
    val theme = DesktopThemes[themeIndex]
    val accent = AccentChoices[accentIndex]
    val textColor = if (theme.dark) Color.White else Color(0xFF182536)
    val panelColor = theme.panel

    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            wallpaperUri = uri.toString()
            DesktopWorkspaceManager.setWallpaperUri(prefs, currentDesktop, wallpaperUri)
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            photoUri = uri.toString()
            DesktopWorkspaceManager.setPhotoUri(prefs, currentDesktop, photoUri)
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        }
    }

    val musicPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            musicUri = uri.toString()
            prefs.edit().putString("music_uri", musicUri).apply()
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        }
    }


    fun saveNativeWidget(id: Int) {
        if (id >= 0 && appWidgetManager.getAppWidgetInfo(id) != null) {
            nativeWidgetIds = (nativeWidgetIds + id).distinct()
            DesktopWorkspaceManager.saveWidgetIds(prefs, currentDesktop, nativeWidgetIds)

        }
        pendingWidgetId = -1
        pendingWidgetProvider = null
        showWidgetProviderPicker = false
    }

    fun discardPendingWidget() {
        val id = pendingWidgetId
        if (id >= 0) {
            try { appWidgetHost.deleteAppWidgetId(id) } catch (_: Exception) { }
        }
        pendingWidgetId = -1
        pendingWidgetProvider = null
    }

    val widgetConfigureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        if (result.resultCode == android.app.Activity.RESULT_OK && id >= 0) {
            saveNativeWidget(id)
        } else {
            discardPendingWidget()
        }
    }

    val widgetBindLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val provider = pendingWidgetProvider
        if (result.resultCode == android.app.Activity.RESULT_OK && id >= 0 && provider != null) {
            if (provider.configure != null) {
                val configureIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                    .setComponent(provider.configure)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                try { widgetConfigureLauncher.launch(configureIntent) }
                catch (_: Exception) { saveNativeWidget(id) }
            } else {
                saveNativeWidget(id)
            }
        } else {
            discardPendingWidget()
        }
    }

    fun addProviderWidget(provider: AppWidgetProviderInfo) {
        val id = appWidgetHost.allocateAppWidgetId()
        pendingWidgetId = id
        pendingWidgetProvider = provider
        showWidgetProviderPicker = false
        try {
            if (appWidgetManager.bindAppWidgetIdIfAllowed(id, provider.provider)) {
                if (provider.configure != null) {
                    val configureIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                        .setComponent(provider.configure)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                    widgetConfigureLauncher.launch(configureIntent)
                } else {
                    saveNativeWidget(id)
                }
            } else {
                val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider)
                widgetBindLauncher.launch(bindIntent)
            }
        } catch (_: Exception) {
            discardPendingWidget()
            Toast.makeText(context, "Couldn't add this widget on this device", Toast.LENGTH_LONG).show()
        }
    }

    val nativeWidgetPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val returnedId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
        val selectedId = if (returnedId >= 0) returnedId else pendingWidgetId
        val selectedProvider = if (selectedId >= 0) appWidgetManager.getAppWidgetInfo(selectedId) else null
        @Suppress("DEPRECATION")
        val providerComponent = result.data?.getParcelableExtra<ComponentName>(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER)
        val providerFromResult = selectedProvider ?: providerComponent?.let { component ->
            appWidgetManager.installedProviders.firstOrNull { it.provider == component }
        }
        if (result.resultCode == android.app.Activity.RESULT_OK && selectedId >= 0 && providerFromResult != null) {
            pendingWidgetId = selectedId
            pendingWidgetProvider = providerFromResult
            if (selectedProvider != null) {
                if (providerFromResult.configure != null) {
                    val configureIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                        .setComponent(providerFromResult.configure)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, selectedId)
                    try { widgetConfigureLauncher.launch(configureIntent) }
                    catch (_: Exception) { saveNativeWidget(selectedId) }
                } else {
                    saveNativeWidget(selectedId)
                }
            } else {
                try {
                    if (appWidgetManager.bindAppWidgetIdIfAllowed(selectedId, providerFromResult.provider)) {
                        if (providerFromResult.configure != null) {
                            val configureIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                                .setComponent(providerFromResult.configure)
                                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, selectedId)
                            widgetConfigureLauncher.launch(configureIntent)
                        } else saveNativeWidget(selectedId)
                    } else {
                        val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, selectedId)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerFromResult.provider)
                        widgetBindLauncher.launch(bindIntent)
                    }
                } catch (_: Exception) {
                    discardPendingWidget()
                    availableWidgetProviders = appWidgetManager.installedProviders
                    showWidgetProviderPicker = availableWidgetProviders.isNotEmpty()
                }
            }
        } else {
            if (selectedId >= 0) {
                try { appWidgetHost.deleteAppWidgetId(selectedId) } catch (_: Exception) { }
            }
            pendingWidgetId = -1
            pendingWidgetProvider = null
            availableWidgetProviders = appWidgetManager.installedProviders
            showWidgetProviderPicker = availableWidgetProviders.isNotEmpty()
            if (availableWidgetProviders.isEmpty()) {
                Toast.makeText(context, "No compatible Android widgets are available", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun openNativeWidgetPicker() {
        availableWidgetProviders = appWidgetManager.installedProviders
        showWidgetProviderPicker = availableWidgetProviders.isNotEmpty()
        if (availableWidgetProviders.isEmpty()) {
            Toast.makeText(context, "No compatible Android widgets are available", Toast.LENGTH_LONG).show()
        }
    }

    fun removeNativeWidget(id: Int) {
        nativeWidgetIds = nativeWidgetIds - id
        DesktopWorkspaceManager.saveWidgetIds(prefs, currentDesktop, nativeWidgetIds)
        appWidgetHost.deleteAppWidgetId(id)
    }

    DisposableEffect(appWidgetHost) {
        try { appWidgetHost.startListening() } catch (_: Exception) { }
        onDispose { try { appWidgetHost.stopListening() } catch (_: Exception) { } }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scope.launch {
                weatherBusy = true
                val detectedCity = withContext(Dispatchers.IO) { resolveDeviceCity(context) }
                if (detectedCity != null) {
                    city = detectedCity
                    weatherText = try { fetchCurrentWeather(detectedCity) } catch (_: Exception) {
                        "Weather unavailable. Check your internet connection."
                    }
                    prefs.edit().putString("weather_city", detectedCity).putString("weather_text", weatherText).apply()
                } else {
                    weatherText = "Couldn't detect your city. Enable device location and try again."
                }
                weatherBusy = false
            }
        } else {
            weatherText = "Location permission was denied. You can enter a city manually."
        }
    }

    val apps = remember {
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        context.packageManager.queryIntentActivities(launchIntent, 0)
            .mapNotNull { resolveInfo ->
                val info = resolveInfo.activityInfo ?: return@mapNotNull null
                val label = resolveInfo.loadLabel(context.packageManager)?.toString()?.trim()
                if (label.isNullOrBlank() || info.packageName == context.packageName) null
                else try {
                    InstalledApp(label, info.packageName,
                        resolveInfo.loadIcon(context.packageManager).toBitmap().asImageBitmap())
                } catch (_: Exception) { null }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase(Locale.getDefault()) }
    }

    fun saveSet(key: String, values: Set<String>) {
        prefs.edit().putStringSet(key, values.toSet()).apply()
    }
    fun closePanel() { openPanel = null }
    fun togglePanel(panel: DesktopPanel) {
        openPanel = if (openPanel == panel) null else panel
    }
    fun openGoogleDiscover() {
        closePanel()
        try {
            val activity = context.findActivity()
            val googleIntent = context.packageManager.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
            val launchIntent = googleIntent ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/"))
            if (activity != null) {
                activity.startActivity(launchIntent)
                activity.overridePendingTransition(
                    R.anim.vector_slide_in_from_left,
                    R.anim.vector_slide_out_to_right
                )
            } else {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Google is not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWebSearch(query: String, inChrome: Boolean) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) {
            Toast.makeText(context, "Enter something to search", Toast.LENGTH_SHORT).show()
            return
        }
        val searchUrl = "https://www.google.com/search?q=" + URLEncoder.encode(cleaned, "UTF-8")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl))
        if (inChrome) intent.setPackage("com.android.chrome")
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            if (inChrome) Toast.makeText(context, "Chrome is not installed or available", Toast.LENGTH_LONG).show()
            else Toast.makeText(context, "No browser is available to open the search", Toast.LENGTH_LONG).show()
        }
    }
        fun launchApp(app: InstalledApp) {
        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
        if (intent != null) {
            closePanel()
            openedAppPackages = (openedAppPackages.filter { it != app.packageName } + app.packageName).takeLast(10)
            DesktopWorkspaceManager.saveOpenedApps(prefs, currentDesktop, openedAppPackages)
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open ${app.name}", Toast.LENGTH_SHORT).show()
            }
        } else Toast.makeText(context, "This app cannot be opened", Toast.LENGTH_SHORT).show()
    }
    fun pinApp(packageName: String) {
        pinnedPackages = pinnedPackages + packageName
        DesktopWorkspaceManager.savePinnedApps(prefs, currentDesktop, pinnedPackages)
    }
    fun unpinApp(packageName: String) {
        pinnedPackages = pinnedPackages - packageName
        DesktopWorkspaceManager.savePinnedApps(prefs, currentDesktop, pinnedPackages)
    }
    fun addDesktopApp(packageName: String) {
        if (packageName in desktopPackages) return
        DesktopWorkspaceManager.clearShortcutOffsets(prefs, currentDesktop, packageName)
        desktopPackages = desktopPackages + packageName
        DesktopWorkspaceManager.saveDesktopApps(prefs, currentDesktop, desktopPackages)
    }
    fun removeDesktopApp(packageName: String) {
        desktopPackages = desktopPackages - packageName
        DesktopWorkspaceManager.saveDesktopApps(prefs, currentDesktop, desktopPackages)
    }


    LaunchedEffect(apps) {
        if (prefs.getStringSet("desktop_apps", null) == null) {
            val defaults = apps.filter {
                it.name.contains("file", true) || it.name.contains("gallery", true) ||
                    it.name.contains("photos", true) || it.name.contains("play store", true)
            }.take(4).map { it.packageName }.toSet()
            desktopPackages = defaults
            saveSet("desktop_apps", defaults)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            batteryPercent = readBatteryPercent(context)
            delay(1_000)
        }
    }

    LaunchedEffect(stopwatchRunning) {
        while (stopwatchRunning) { stopwatchElapsed = System.currentTimeMillis() - stopwatchStartedAt; delay(50) }
    }
    LaunchedEffect(timerRunning) {
        while (timerRunning && timerRemaining > 0L) { delay(1000); timerRemaining = (timerRemaining - 1000L).coerceAtLeast(0L) }
        if (timerRunning && timerRemaining == 0L) {
            timerRunning = false
            Toast.makeText(context, "Timer finished", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        if (weatherText.startsWith("Set your city")) {
            weatherBusy = true
            val detectedCity = if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                withContext(Dispatchers.IO) { resolveDeviceCity(context) }
            } else null
            if (detectedCity != null) city = detectedCity
            val targetCity = detectedCity ?: city
            weatherText = try { fetchCurrentWeather(targetCity) } catch (_: Exception) {
                "Weather unavailable. Open Weather to check your city or internet connection."
            }
            weatherBusy = false
            prefs.edit().putString("weather_city", targetCity).putString("weather_text", weatherText).apply()
        }
    }

    val wallpaperBitmap = remember(wallpaperUri) {
        if (wallpaperUri == null) null else try {
            context.contentResolver.openInputStream(Uri.parse(wallpaperUri!!))?.use {
                BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
        } catch (_: Exception) { null }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val availableWidthPx = availableWidth.value
        val availableHeightPx = availableHeight.value
        val isPortrait = availableWidth < availableHeight
        val compact = availableWidth < 420.dp || availableHeight < 430.dp
        val dockHeight = if (compact) 54.dp else 62.dp
        val sidePadding = if (compact) 10.dp else 18.dp
        val visibleDesktopApps = apps.filter { desktopPackages.contains(it.packageName) }
                val orientationKey = if (isPortrait) "portrait" else "landscape"
        val shortcutW = if (compact) 74f else 86f
        val shortcutH = if (compact) 86f else 96f

        fun loadOffset(key: String, fallback: Offset): Offset =
            DesktopWorkspaceManager.loadOffset(prefs, currentDesktop, key, orientationKey, fallback)

        fun saveOffset(key: String, value: Offset) =
            DesktopWorkspaceManager.saveOffset(prefs, currentDesktop, key, orientationKey, value)

        val allObstacles = remember(
            currentDesktop, orientationKey, visibleDesktopApps, photoVisible, nativeWidgetIds,
            nativeWidgetWidths, nativeWidgetHeights, availableWidthPx, availableHeightPx
        ) {
            val list = mutableListOf<DesktopBounds>()

            // 1. Lock in Photo Frame first (if visible)
            if (photoVisible) {
                val pPos = loadOffset("photo", Offset(170f, 110f))
                val pW = prefs.getFloat("pinch_w_photo_d$currentDesktop", 175f)
                val pH = prefs.getFloat("pinch_h_photo_d$currentDesktop", 125f)
                list += DesktopBounds("photo", Rect(pPos.x, pPos.y, pPos.x + pW, pPos.y + pH))
            }

            // 2. Lock in ALL already-placed widgets so they never move
            val unplacedWidgets = mutableListOf<Triple<Int, Float, Float>>()
            nativeWidgetIds.forEach { wId ->
                val prov = appWidgetManager.getAppWidgetInfo(wId)
                if (prov != null) {
                    val wW = (nativeWidgetWidths[wId] ?: maxOf(prov.minWidth, if (compact) 190 else 220)).toFloat()
                    val wH = (nativeWidgetHeights[wId] ?: maxOf(prov.minHeight, 140)).toFloat()
                    if (DesktopWorkspaceManager.hasSavedOffset(prefs, currentDesktop, "native_widget_$wId", orientationKey)) {
                        val wPos = loadOffset("native_widget_$wId", Offset(12f, 190f))
                        list += DesktopBounds("widget_$wId", Rect(wPos.x, wPos.y, wPos.x + wW, wPos.y + wH))
                    } else {
                        unplacedWidgets += Triple(wId, wW, wH)
                    }
                }
            }

            // 3. Lock in ALL already-placed shortcuts BEFORE placing new widgets
            val unplacedApps = mutableListOf<InstalledApp>()
            visibleDesktopApps.forEach { app ->
                val key = "shortcut_${app.packageName}"
                if (DesktopWorkspaceManager.hasSavedOffset(prefs, currentDesktop, key, orientationKey)) {
                    val saved = loadOffset(key, Offset.Zero)
                    list += DesktopBounds(key, Rect(saved.x, saved.y, saved.x + shortcutW, saved.y + shortcutH))
                } else {
                    unplacedApps += app
                }
            }

            // 4. Now find empty slots for newly added widgets without displacing settled icons
            unplacedWidgets.forEachIndexed { idx, (wId, wW, wH) ->
                val defX = 12f + (idx % 2).toFloat() * (if (compact) 150f else 185f)
                val defY = 190f + (idx / 2) * 210f
                val wPos = GridCollisionManager.findFirstEmptyPosition(
                    wW, wH, availableWidthPx, availableHeightPx, dockHeight.value, sidePadding.value, list, "widget_$wId", snapToGrid = snapToGrid
                )?.also { saveOffset("native_widget_$wId", it) } ?: Offset(defX, defY)

                list += DesktopBounds("widget_$wId", Rect(wPos.x, wPos.y, wPos.x + wW, wPos.y + wH))
            }

            // 5. Finally find empty slots for newly added shortcuts
            unplacedApps.forEach { app ->
                val key = "shortcut_${app.packageName}"
                val sPos = GridCollisionManager.findFirstEmptyPosition(
                    shortcutW, shortcutH, availableWidthPx, availableHeightPx, dockHeight.value, sidePadding.value, list, key, snapToGrid = snapToGrid
                )?.also { saveOffset(key, it) } ?: Offset(sidePadding.value, 84f)

                list += DesktopBounds(key, Rect(sPos.x, sPos.y, sPos.x + shortcutW, sPos.y + shortcutH))
            }

            list
        }



        // Wallpaper is user-selected when available; otherwise use a calm Windows-like blue gradient.
        Box(
    Modifier.fillMaxSize()
        .background(Brush.linearGradient(listOf(theme.start, theme.middle, theme.end)))
)
        if (wallpaperBitmap != null) {
            Image(wallpaperBitmap!!, "Desktop wallpaper", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        // Long-press on the empty desktop opens the native Android widget picker.
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .pointerInput(openPanel) {
                    detectTapGestures(
                        onLongPress = {
                            if (openPanel == null) openNativeWidgetPicker()
                        }
                    )
                }
                .pointerInput(openPanel) {
                    var horizontalDistance = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            horizontalDistance += dragAmount
                            change.consume()
                        },
                        onDragEnd = {
                            if (horizontalDistance > 90f && openPanel == null) openGoogleDiscover()
                            horizontalDistance = 0f
                        },
                        onDragCancel = { horizontalDistance = 0f }
                    )
                }
        )
        if (openPanel != null && draggingFromStartApp == null) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (theme.dark) .28f else .12f))
                .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                    closePanel()
                })
        }

        if (draggingShortcut) {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                color = Color(0xFFE53935), shape = RoundedCornerShape(24.dp), shadowElevation = 8.dp
            ) {
                Row(Modifier.padding(horizontal = 22.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Release here to remove", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Assign every desktop shortcut a distinct cell; retain saved positions only when free.
            if (visibleDesktopApps.isNotEmpty()) {
            Box(Modifier.fillMaxSize()) {
                visibleDesktopApps.forEach { app ->
                    val key = "shortcut_${app.packageName}"
                    val position = allObstacles.firstOrNull { it.id == key }?.rect?.topLeft ?: Offset(sidePadding.value, 84f)
                    MovableWidget(
                        keyName = "${key}_d$currentDesktop",
                        initial = position,
                        maxX = (availableWidthPx - shortcutW).coerceAtLeast(0f),
                        maxY = (availableHeightPx - dockHeight.value - shortcutH).coerceAtLeast(0f),
                        onMove = { saveOffset(key, it) },
                        resolvePosition = { candidate ->
                            GridCollisionManager.resolveNonOverlappingDrop(
                                desired = candidate,
                                itemWidth = shortcutW,
                                itemHeight = shortcutH,
                                screenWidth = availableWidthPx,
                                screenHeight = availableHeightPx,
                                dockHeight = dockHeight.value,
                                sidePadding = sidePadding.value,
                                obstacles = allObstacles,
                                ignoreId = key,
                                snapToGrid = snapToGrid
                            ) ?: position
                        },

                        resizable = false,
                        onDragStart = { draggingShortcut = true },
                        onDragEnd = { finalPosition ->
                            draggingShortcut = false
                            if (finalPosition.y <= 76f) removeDesktopApp(app.packageName)
                        }
                    ) {
                        DesktopAppShortcut(app, compact, onClick = { launchApp(app) })
                    }
                }
            }
        }

        if (photoVisible) {
            val photoPos = allObstacles.firstOrNull { it.id == "photo" }?.rect?.topLeft ?: Offset(170f, 110f)
            val currentPhotoW = prefs.getFloat("pinch_w_photo_d$currentDesktop", 175f)
            val currentPhotoH = prefs.getFloat("pinch_h_photo_d$currentDesktop", 125f)
            PinchMovableBox(
                keyName = "photo_d$currentDesktop",
                prefs = prefs,
                initialOffset = photoPos,
                defaultWidth = 175f,
                defaultHeight = 125f,
                minWidth = 110f,
                minHeight = 90f,
                maxScreenWidth = availableWidthPx,
                maxScreenHeight = availableHeightPx,
                accent = accent,
                onMove = { saveOffset("photo", it) },
                canResize = { newW, newH ->
                    GridCollisionManager.canResizeWithoutOverlap(
                        photoPos, newW, newH, availableWidthPx, availableHeightPx, dockHeight.value, allObstacles, "photo"
                    )
                },
                resolveDrop = { candidate ->
                    GridCollisionManager.resolveNonOverlappingDrop(
                        candidate, currentPhotoW, currentPhotoH, availableWidthPx, availableHeightPx, dockHeight.value, sidePadding.value, allObstacles, "photo"
                    ) ?: photoPos
                }
            ) { w, h ->
                val photoBitmap = remember(photoUri) {
                    try { photoUri?.let { context.contentResolver.openInputStream(Uri.parse(it))?.use { stream -> BitmapFactory.decodeStream(stream)?.asImageBitmap() } } }
                    catch (_: Exception) { null }
                }
                if (photoBitmap != null) {
                    Image(photoBitmap, "Photo frame", Modifier.size(w.dp, h.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                } else {
                    Surface(
                        modifier = Modifier.size(w.dp, h.dp).clip(RoundedCornerShape(14.dp)).clickable { togglePanel(DesktopPanel.PHOTO) },
                        color = panelColor.copy(alpha = .82f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .65f))
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("Choose a photo", color = textColor, fontSize = 12.sp) }
                    }
                }
            }
        }

        nativeWidgetIds.forEachIndexed { index, widgetId ->
            val provider = appWidgetManager.getAppWidgetInfo(widgetId)
            if (provider != null) {
                val widgetBoundsId = "widget_$widgetId"
                val widgetWidth = nativeWidgetWidths[widgetId] ?: maxOf(provider.minWidth, if (compact) 190 else 220)
                val widgetHeight = nativeWidgetHeights[widgetId] ?: maxOf(provider.minHeight, 140)
                val widgetPos = allObstacles.firstOrNull { it.id == widgetBoundsId }?.rect?.topLeft
                    ?: loadOffset("native_widget_$widgetId", Offset(12f, 190f))
                PinchMovableBox(
                    keyName = "native_widget_${widgetId}_d$currentDesktop",
                    prefs = prefs,
                    initialOffset = widgetPos,
                    defaultWidth = widgetWidth.toFloat(),
                    defaultHeight = widgetHeight.toFloat(),
                    minWidth = maxOf(provider.minWidth, 120).toFloat(),
                    minHeight = maxOf(provider.minHeight, 80).toFloat(),
                    maxScreenWidth = availableWidthPx,
                    maxScreenHeight = availableHeightPx,
                    accent = accent,
                    onMove = { saveOffset("native_widget_$widgetId", it) },
                    canResize = { newW, newH ->
                        GridCollisionManager.canResizeWithoutOverlap(
                            widgetPos, newW, newH, availableWidthPx, availableHeightPx, dockHeight.value, allObstacles, widgetBoundsId
                        )
                    },
                    resolveDrop = { candidate ->
                        GridCollisionManager.resolveNonOverlappingDrop(
                            candidate, widgetWidth.toFloat(), widgetHeight.toFloat(), availableWidthPx, availableHeightPx, dockHeight.value, sidePadding.value, allObstacles, widgetBoundsId
                        ) ?: widgetPos
                    },
                    onSizeChanged = { newW, newH ->
                        nativeWidgetWidths = nativeWidgetWidths + (widgetId to newW)
                        nativeWidgetHeights = nativeWidgetHeights + (widgetId to newH)
                        DesktopWorkspaceManager.saveWidgetSizes(prefs, currentDesktop, nativeWidgetWidths, nativeWidgetHeights)
                    },
                    onRemove = { removeNativeWidget(widgetId) }
                ) { w, h ->
                    AndroidView(
                        factory = { viewContext ->
                            appWidgetHost.createView(viewContext, widgetId, provider).apply {
                                setAppWidget(widgetId, provider)
                                updateAppWidgetSize(null, w.toInt(), h.toInt(), w.toInt(), h.toInt())
                            }
                        },
                        update = { view ->
                            view.updateAppWidgetSize(null, w.toInt(), h.toInt(), w.toInt(), h.toInt())
                        },
                        modifier = Modifier.size(w.dp, h.dp)
                    )
                }
            }
        }



                if (showWidgetProviderPicker) {
            AlertDialog(
                onDismissRequest = { showWidgetProviderPicker = false },
                containerColor = panelColor,
                titleContentColor = textColor,
                textContentColor = textColor,
                title = { Text("Add a device widget", color = textColor) },

                text = {
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableWidgetProviders.forEach { provider ->
                            val preview = remember(provider) {
                                try {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                        provider.loadPreviewImage(context, context.resources.displayMetrics.densityDpi)
                                            ?.toBitmap()
                                            ?.asImageBitmap()
                                    } else null
                                } catch (_: Exception) { null }
                            }
                            val providerIcon = remember(provider) {
                                try {
                                    context.packageManager.getApplicationIcon(provider.provider.packageName)
                                        .toBitmap()
                                        .asImageBitmap()
                                } catch (_: Exception) { null }
                            }
                            Row(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(panelColor.copy(alpha = .55f))
                                    .clickable { addProviderWidget(provider) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (preview != null) {
                                    Image(
                                        preview,
                                        contentDescription = "Preview of ${provider.loadLabel(context.packageManager)}",
                                        modifier = Modifier.width(104.dp).height(76.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                } else if (providerIcon != null) {
                                    Image(
                                        providerIcon,
                                        contentDescription = "Icon for ${provider.loadLabel(context.packageManager)}",
                                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Widgets,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(52.dp).padding(10.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        provider.loadLabel(context.packageManager).toString(),
                                        color = textColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        provider.provider.packageName,
                                        color = textColor.copy(alpha = .65f),
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        "Tap to add",
                                        color = accent,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showWidgetProviderPicker = false }) { Text("Cancel", color = accent) }
                }
            )
        }

        // Panels sit above the desktop but below the taskbar.
        when (openPanel) {
                        DesktopPanel.START -> {
                val density = LocalDensity.current.density
                var pendingStartApp by remember { mutableStateOf<InstalledApp?>(null) }
                var pendingStartOrigin by remember { mutableStateOf(Offset.Zero) }
                StartMenu(
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .padding(bottom = dockHeight + 16.dp)
                        .fillMaxWidth(if (isPortrait) .96f else .62f)
                        .widthIn(max = 560.dp)
                        .heightIn(max = availableHeight * .76f),
                    apps = apps, searchText = searchText, onSearch = { searchText = it },
                    onLaunch = ::launchApp,
                    isDraggingOut = draggingFromStartApp != null,
                    onStartMenuDragStart = { app, rootPos ->
                        pendingStartApp = app
                        pendingStartOrigin = rootPos
                    },
                    onStartMenuDragMove = { delta ->
                        if (draggingFromStartApp == null && pendingStartApp != null) {
                            draggingFromStartApp = pendingStartApp
                            draggingFromStartOffset = pendingStartOrigin
                        }
                        draggingFromStartOffset += delta
                    },
                    onStartMenuDragEnd = {
                        val dropped = draggingFromStartApp
                        if (dropped != null) {
                            val rawDp = Offset(
                                draggingFromStartOffset.x / density - shortcutW / 2f,
                                draggingFromStartOffset.y / density - shortcutH / 2f
                            )
                            val resolved = GridCollisionManager.resolveNonOverlappingDrop(
                                desired = rawDp,
                                itemWidth = shortcutW,
                                itemHeight = shortcutH,
                                screenWidth = availableWidthPx,
                                screenHeight = availableHeightPx,
                                dockHeight = dockHeight.value,
                                sidePadding = sidePadding.value,
                                obstacles = allObstacles,
                                ignoreId = "shortcut_${dropped.packageName}",
                                snapToGrid = snapToGrid
                            ) ?: rawDp
                            saveOffset("shortcut_${dropped.packageName}", resolved)
                            if (dropped.packageName !in desktopPackages) {
                                desktopPackages = desktopPackages + dropped.packageName
                                DesktopWorkspaceManager.saveDesktopApps(prefs, currentDesktop, desktopPackages)
                            }
                            closePanel()
                        }
                        pendingStartApp = null
                        draggingFromStartApp = null
                    },
                    onStartMenuDragCancel = {
                        pendingStartApp = null
                        draggingFromStartApp = null
                    },
                    panelColor = panelColor, textColor = textColor, accent = accent
                )
            }




            DesktopPanel.SETTINGS -> SettingsPanel(
                modifier = Modifier.align(Alignment.Center).padding(12.dp)
                    .fillMaxWidth(if (isPortrait) .96f else .68f)
                    .widthIn(max = 560.dp).heightIn(max = availableHeight * .84f),
                themeIndex = themeIndex, accentIndex = accentIndex,
                welcomeName = welcomeName, photoVisible = photoVisible,
                onTheme = { themeIndex = it; prefs.edit().putInt("theme_index", it).apply() },
                onAccent = { accentIndex = it; prefs.edit().putInt("accent_index", it).apply() },
                onName = { welcomeName = it; prefs.edit().putString("welcome_name", it).apply() },
                onWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                //onLockScreenWallpaper = launchLockScreenPicker,
                onChoosePhoto = { photoPicker.launch(arrayOf("image/*")) },


                onRemoveWallpaper = {
                    wallpaperUri = null
                    DesktopWorkspaceManager.setWallpaperUri(prefs, currentDesktop, null)
                },
                hasWallpaper = wallpaperUri != null,
                snapToGrid = snapToGrid,
                onSnapToGrid = { snapToGrid = it; DesktopWorkspaceManager.setSnapToGrid(prefs, currentDesktop, it) },
                taskbarTransparent = taskbarTransparent, taskbarAccentMode = taskbarAccentMode,
                onTaskbarTransparent = { taskbarTransparent = it; if (it) taskbarAccentMode = false; prefs.edit().putBoolean("taskbar_transparent", it).putBoolean("taskbar_accent_mode", taskbarAccentMode).apply() },
                onTaskbarAccentMode = { taskbarAccentMode = it; if (it) taskbarTransparent = false; prefs.edit().putBoolean("taskbar_accent_mode", it).putBoolean("taskbar_transparent", taskbarTransparent).apply() },
                onClose = ::closePanel,
                onPhoto = { photoVisible = it; DesktopWorkspaceManager.setPhotoVisible(prefs, currentDesktop, it) },
                panelColor = panelColor, textColor = textColor, accent = accent
            )
            DesktopPanel.NOTES -> SimplePanel("Notes", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 420.dp),
                panelColor, textColor, onClose = ::closePanel) {
                OutlinedTextField(noteText, {
                    noteText = it
                    DesktopWorkspaceManager.setNote(prefs, currentDesktop, it)
                }, Modifier.fillMaxWidth(), label = { Text("Your note") }, minLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor,
                        focusedLabelColor = accent, unfocusedLabelColor = textColor.copy(alpha = .75f), cursorColor = accent,
                        focusedBorderColor = accent, unfocusedBorderColor = textColor.copy(alpha = .45f)))
            }
            DesktopPanel.CALENDAR -> SimplePanel("Calendar", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 420.dp),
                panelColor, textColor, onClose = ::closePanel) {
                CalendarContent(now, textColor)
            }
            DesktopPanel.WEATHER -> SimplePanel("Weather", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 420.dp),
                panelColor, textColor, onClose = ::closePanel) {
                OutlinedButton(enabled = !weatherBusy, onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        scope.launch {
                            weatherBusy = true
                            val detectedCity = withContext(Dispatchers.IO) { resolveDeviceCity(context) }
                            if (detectedCity != null) {
                                city = detectedCity
                                weatherText = try { fetchCurrentWeather(detectedCity) } catch (_: Exception) { "Weather unavailable. Check your internet connection." }
                                prefs.edit().putString("weather_city", detectedCity).putString("weather_text", weatherText).apply()
                            } else weatherText = "Couldn't detect your city. Enable device location and try again."
                            weatherBusy = false
                        }
                    } else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }, colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)) {
                    Text("Detect my location")
                }
                OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("City") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor,
                        focusedLabelColor = accent, unfocusedLabelColor = textColor.copy(alpha = .75f), cursorColor = accent,
                        focusedBorderColor = accent, unfocusedBorderColor = textColor.copy(alpha = .45f)))
                Button(enabled = !weatherBusy, onClick = {
                    weatherBusy = true
                    scope.launch {
                        weatherText = try { fetchCurrentWeather(city) } catch (_: Exception) {
                            "Weather unavailable. Check the city name and internet connection."
                        }
                        weatherBusy = false
                        prefs.edit().putString("weather_city", city).putString("weather_text", weatherText).apply()
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) {
                    Text(if (weatherBusy) "Loading…" else "Fetch current weather")
                }
                Text(weatherText, color = textColor)
            }
            DesktopPanel.CALCULATOR -> SimplePanel("Calculator", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 340.dp),
                panelColor, textColor, onClose = ::closePanel) {
                Text(calculatorDisplay, Modifier.fillMaxWidth().padding(12.dp), color = textColor, fontSize = 30.sp, textAlign = TextAlign.End)
                val rows = listOf(listOf("7","8","9","÷"), listOf("4","5","6","×"), listOf("1","2","3","−"), listOf("C","0","=","+"))
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        row.forEach { key ->
                            Button(onClick = {
                                when (key) {
                                    "C" -> { calculatorDisplay = "0"; calculatorFirst = 0.0; calculatorOperator = ""; calculatorFresh = true }
                                    "+", "−", "×", "÷" -> {
                                        calculatorFirst = calculatorDisplay.toDoubleOrNull() ?: 0.0
                                        calculatorOperator = key
                                        calculatorFresh = true
                                    }
                                    "=" -> {
                                        val second = calculatorDisplay.toDoubleOrNull() ?: 0.0
                                        val result = when (calculatorOperator) {
                                            "+" -> calculatorFirst + second
                                            "−" -> calculatorFirst - second
                                            "×" -> calculatorFirst * second
                                            "÷" -> if (second == 0.0) Double.NaN else calculatorFirst / second
                                            else -> second
                                        }
                                        calculatorDisplay = if (result.isFinite()) result.toString().removeSuffix(".0") else "Error"
                                        calculatorFresh = true
                                    }
                                    else -> {
                                        calculatorDisplay = if (calculatorFresh || calculatorDisplay == "0") key else calculatorDisplay + key
                                        calculatorFresh = false
                                    }
                                }
                            }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) { Text(key) }
                        }
                    }
                }
            }
            DesktopPanel.QUICK_SETTINGS -> SimplePanel("Quick settings", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 360.dp),
                panelColor, textColor, onClose = ::closePanel) {
                Text(if (batteryPercent >= 0) "Battery: $batteryPercent%" else "Battery information unavailable", color = textColor)
                Button(onClick = { themeIndex = if (theme.dark) 4 else 1; prefs.edit().putInt("theme_index", themeIndex).apply() }) {
                    Text(if (theme.dark) "Switch to light appearance" else "Switch to dark appearance")
                }
                Button(onClick = { openPanel = DesktopPanel.SETTINGS }) { Text("Personalize desktop") }
            }
            DesktopPanel.STOPWATCH -> SimplePanel("Stopwatch", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 340.dp), panelColor, textColor, onClose = ::closePanel) {
                Text(formatDuration(stopwatchElapsed), color = textColor, fontSize = 34.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { if (stopwatchRunning) stopwatchRunning = false else { stopwatchStartedAt = System.currentTimeMillis() - stopwatchElapsed; stopwatchRunning = true } }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) { Text(if (stopwatchRunning) "Pause" else "Start") }
                    OutlinedButton(onClick = { stopwatchRunning = false; stopwatchElapsed = 0L }, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) { Text("Reset") }
                }
            }
            DesktopPanel.TIMER -> SimplePanel("Timer", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 340.dp), panelColor, textColor, onClose = ::closePanel) {
                Text(formatDuration(timerRemaining), color = textColor, fontSize = 34.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { timerMinutes = (timerMinutes - 1).coerceAtLeast(1); if (!timerRunning) timerRemaining = timerMinutes * 60_000L }, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) { Text("−") }
                    Text("$timerMinutes min", color = textColor)
                    OutlinedButton(onClick = { timerMinutes = (timerMinutes + 1).coerceAtMost(180); if (!timerRunning) timerRemaining = timerMinutes * 60_000L }, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) { Text("+") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { if (timerRunning) timerRunning = false else { if (timerRemaining <= 0L) timerRemaining = timerMinutes * 60_000L; timerRunning = true } }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) { Text(if (timerRunning) "Pause" else "Start") }
                    OutlinedButton(onClick = { timerRunning = false; timerRemaining = timerMinutes * 60_000L }, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) { Text("Reset") }
                }
            }
            DesktopPanel.MUSIC -> SimplePanel("Music player", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 360.dp), panelColor, textColor, onClose = ::closePanel) {
                Text(if (musicUri == null) "Choose an audio file from your device." else "Audio file selected.", color = textColor)
                Button(onClick = { musicPicker.launch(arrayOf("audio/*")) }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) { Text("Choose music") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = musicUri != null, onClick = {
                        try { mediaPlayer?.release(); mediaPlayer = MediaPlayer().apply {
                            setDataSource(context, Uri.parse(musicUri.orEmpty()))
                            setOnPreparedListener { player -> player.start(); musicPlaying = true }
                            setOnCompletionListener { musicPlaying = false }
                            prepareAsync()
                        } }
                        catch (_: Exception) { musicPlaying = false; Toast.makeText(context, "Unable to play this audio file", Toast.LENGTH_SHORT).show() }
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) { Text("Play") }
                    OutlinedButton(onClick = { mediaPlayer?.pause(); musicPlaying = false }, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) { Text("Pause") }
                    OutlinedButton(onClick = { mediaPlayer?.stop(); mediaPlayer?.release(); mediaPlayer = null; musicPlaying = false }, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) { Text("Stop") }
                }
            }
            DesktopPanel.PHOTO -> SimplePanel("Photo frame", Modifier.align(Alignment.Center).padding(12.dp).fillMaxWidth().widthIn(max = 360.dp), panelColor, textColor, onClose = ::closePanel) {
                Button(onClick = { photoPicker.launch(arrayOf("image/*")) }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) { Text("Choose photo from gallery") }
                Text(if (photoUri == null) "No photo selected" else "Photo selected for your desktop frame.", color = textColor)
            }
            null -> Unit
        }
                
        


        // Taskbar shows the six most recently launched apps between Start and the editor.
        val openedApps = openedAppPackages.mapNotNull { packageName -> apps.firstOrNull { it.packageName == packageName } }
        val visibleAppLimit = when {
            availableWidth < 370.dp -> 3
            availableWidth < 600.dp -> 4
            else -> 6
        }
        val taskbarApps = openedApps.takeLast(visibleAppLimit)
        val showRecentAppsLabel = openedApps.isNotEmpty() && availableWidth >= 440.dp
        val taskbarForeground = if (taskbarAccentMode) readableOn(accent) else if (theme.dark) Color.White else Color(0xFF263445)
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 7.dp, vertical = 7.dp)
                .fillMaxWidth(if (availableWidth < 370.dp) .99f else if (isPortrait) .97f else .82f)
                .height(dockHeight),
            shape = RoundedCornerShape(16.dp),
            color = when {
                taskbarTransparent -> if (theme.dark) Color(0x80182437) else Color(0x80F4F7FB)
                taskbarAccentMode -> accent.copy(alpha = .78f)
                else -> if (theme.dark) Color(0xED182437) else Color(0xEAF4F7FB)
            },
            shadowElevation = 12.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .24f))
        ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                WindowsStartButton(onClick = { togglePanel(DesktopPanel.START); searchText = "" })
                Spacer(Modifier.width(6.dp))
                VirtualDesktopPill(currentDesktop, { currentDesktop = it; prefs.edit().putInt("current_desktop", it).apply() }, accent, taskbarForeground)
                Spacer(Modifier.width(8.dp))
                if (showRecentAppsLabel) {

                    Text(
                        "Recent apps",
                        color = taskbarForeground.copy(alpha = .78f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
                taskbarApps.forEach { app ->
                    AppTaskbarButton(
                        app = app,
                        onClick = { launchApp(app) },
                        onRemove = {
                            openedAppPackages = openedAppPackages.filterNot { it == app.packageName }
                            DesktopWorkspaceManager.saveOpenedApps(prefs, currentDesktop, openedAppPackages)
                        },
                        foreground = taskbarForeground,
                        accent = accent
                    )
                }
                Spacer(Modifier.weight(1f))
                if (welcomeName.isNotBlank()) {
                    Text(
                        welcomeName.trim(),
                        color = taskbarForeground,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = if (availableWidth < 370.dp) 48.dp else 82.dp)
                            .padding(end = 5.dp)
                    )
                }
                                 IconButton(onClick = { togglePanel(DesktopPanel.SETTINGS) }, modifier = Modifier.size(43.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Customize desktop", tint = if (theme.dark) Color.White else Color(0xFF263445), modifier = Modifier.size(21.dp))
            }
        }
    }

        val dragGhostApp = draggingFromStartApp
        if (dragGhostApp != null) {
            val density = LocalDensity.current.density
            val ghostX = (draggingFromStartOffset.x / density - shortcutW / 2f).coerceIn(0f, (availableWidthPx - shortcutW).coerceAtLeast(0f))
            val ghostY = (draggingFromStartOffset.y / density - shortcutH / 2f).coerceIn(0f, (availableHeightPx - shortcutH).coerceAtLeast(0f))
            Surface(
                modifier = Modifier.offset(ghostX.dp, ghostY.dp).size(shortcutW.dp, shortcutH.dp),
                shape = RoundedCornerShape(14.dp),
                color = panelColor.copy(alpha = 0.92f),
                shadowElevation = 16.dp,
                border = androidx.compose.foundation.BorderStroke(2.dp, accent)
            ) {
                Column(Modifier.fillMaxSize().padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Image(dragGhostApp.icon, dragGhostApp.name, Modifier.size(40.dp))
                    Text(dragGhostApp.name, color = textColor, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun StartMenu(
    modifier: Modifier, apps: List<InstalledApp>, searchText: String, onSearch: (String) -> Unit,
    onLaunch: (InstalledApp) -> Unit,
    isDraggingOut: Boolean,
    onStartMenuDragStart: (InstalledApp, Offset) -> Unit,
    onStartMenuDragMove: (Offset) -> Unit,
    onStartMenuDragEnd: () -> Unit,
    onStartMenuDragCancel: () -> Unit,
    panelColor: Color, textColor: Color, accent: Color
) {
    Surface(modifier.alpha(if (isDraggingOut) 0f else 1f), shape = RoundedCornerShape(22.dp), color = panelColor, shadowElevation = 20.dp) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Start", color = textColor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedTextField(searchText, onSearch, Modifier.fillMaxWidth(), placeholder = { Text("Search apps", color = textColor.copy(alpha = .7f)) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = textColor) }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor,
                    focusedLabelColor = accent, unfocusedLabelColor = textColor.copy(alpha = .75f), cursorColor = accent,
                    focusedBorderColor = accent, unfocusedBorderColor = textColor.copy(alpha = .45f)))
            Spacer(Modifier.height(10.dp))
            Text("All apps", color = textColor, fontWeight = FontWeight.Bold)
            val filtered = apps.filter { it.name.contains(searchText, true) }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 76.dp),
                modifier = Modifier.weight(1f).heightIn(min = 180.dp, max = 420.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridItems(filtered, key = { it.packageName }) { app ->
                                        val itemContext = LocalContext.current
                    var itemMenuOpen by remember(app.packageName) { mutableStateOf(false) }
                    var itemRootOffset by remember { mutableStateOf(Offset.Zero) }
                    Box(Modifier.onGloballyPositioned { itemRootOffset = it.positionInRoot() }) {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onLaunch(app) }
                                .pointerInput(app.packageName) {
                                    var totalDrag = Offset.Zero
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { localOffset ->
                                            totalDrag = Offset.Zero
                                            itemMenuOpen = true
                                            onStartMenuDragStart(app, itemRootOffset + localOffset)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val wasBelowThreshold = totalDrag.getDistance() <= 14f
                                            totalDrag += dragAmount
                                            if (totalDrag.getDistance() > 14f) {
                                                itemMenuOpen = false
                                                onStartMenuDragMove(if (wasBelowThreshold) totalDrag else dragAmount)
                                            }
                                        },

                                        onDragEnd = { onStartMenuDragEnd() },
                                        onDragCancel = { onStartMenuDragCancel() }
                                    )
                                }.padding(vertical = 8.dp, horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Image(app.icon, app.name, Modifier.size(42.dp))
                            Text(app.name, color = textColor, fontSize = 11.sp, maxLines = 2,
                                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 5.dp))
                        }
                        DropdownMenu(
                            expanded = itemMenuOpen,
                            onDismissRequest = { itemMenuOpen = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            DropdownMenuItem(
                                text = { Text("App info / Uninstall", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    itemMenuOpen = false
                                    openSafeAppInfo(itemContext, app.packageName)
                                },
                                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                            )
                        }
                    }
                }
            }
            if (filtered.isEmpty()) Text("No apps found", color = textColor, modifier = Modifier.padding(12.dp))
            HorizontalDivider(Modifier.padding(top = 8.dp))
            Text("Hold an app for App Info, or drag it onto the desktop to create a shortcut.",
                color = textColor.copy(alpha = .72f), fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
        }
    }
}


@Composable
private fun SettingsPanel(
    modifier: Modifier, themeIndex: Int, accentIndex: Int, welcomeName: String,
    photoVisible: Boolean,
    onTheme: (Int) -> Unit, onAccent: (Int) -> Unit, onName: (String) -> Unit,
    onWallpaper: () -> Unit, 
    onChoosePhoto: () -> Unit, onRemoveWallpaper: () -> Unit, hasWallpaper: Boolean,
    snapToGrid: Boolean, onSnapToGrid: (Boolean) -> Unit,
    //onLockScreenWallpaper: () -> Unit,


    taskbarTransparent: Boolean, taskbarAccentMode: Boolean,
    onTaskbarTransparent: (Boolean) -> Unit, onTaskbarAccentMode: (Boolean) -> Unit,
    onPhoto: (Boolean) -> Unit, onClose: () -> Unit,
    panelColor: Color, textColor: Color, accent: Color
) {
    var selectedSection by remember { mutableStateOf("Taskbar") }
    SimplePanel("Desktop settings", modifier, panelColor, textColor, onClose = onClose) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Taskbar", "Home Screen", "Personalization").forEach { section ->
                FilterChip(
                    selected = selectedSection == section,
                    onClick = { selectedSection = section },
                    label = { Text(section, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
    containerColor = textColor.copy(alpha = .07f),
    labelColor = textColor,
    selectedContainerColor = accent,
    selectedLabelColor = readableOn(accent),
    disabledLabelColor = textColor.copy(alpha = .45f)
)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        when (selectedSection) {
            "Taskbar" -> {
                Text("Taskbar appearance", color = textColor, fontWeight = FontWeight.SemiBold)
                VisibilityRow("Transparent / glass taskbar", taskbarTransparent, onTaskbarTransparent, textColor)
                VisibilityRow("Use accent color", taskbarAccentMode, onTaskbarAccentMode, textColor)
                Text("The taskbar stays clean: only the Windows Start button and this pencil editor remain. Apps and system tools are kept out of the taskbar.",
                    color = textColor.copy(alpha = .78f), fontSize = 11.sp)
            }
            "Home Screen" -> {
                Text("Home screen", color = textColor, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(welcomeName, onName, Modifier.fillMaxWidth(), label = { Text("Welcome name") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor,
                        focusedLabelColor = accent, unfocusedLabelColor = textColor.copy(alpha = .75f), cursorColor = accent,
                        focusedBorderColor = accent, unfocusedBorderColor = textColor.copy(alpha = .45f)))
                VisibilityRow("Snap icons to grid", snapToGrid, onSnapToGrid, textColor)
                Button(onClick = onWallpaper, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = readableOn(accent))) {
                    Icon(Icons.Default.Wallpaper, null); Spacer(Modifier.width(7.dp)); Text("Choose wallpaper")
            }

                /*LockScreenWallpaperButton(
    onLaunchPicker = onLockScreenWallpaper,
    accent = accent,
    contentColor = readableOn(accent)
)*/

                if (hasWallpaper) {
                    OutlinedButton(onClick = onRemoveWallpaper, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) {
                        Icon(Icons.Default.Delete, null); Spacer(Modifier.width(7.dp)); Text("Remove wallpaper")
                    }
                }
                Divider(color = textColor.copy(alpha = .22f))
                Text("Photo Frame", color = textColor, fontWeight = FontWeight.SemiBold)
                Text("Choose a photo for a separate frame on your home screen. This is independent of your wallpaper.",
                    color = textColor.copy(alpha = .78f), fontSize = 11.sp)
                VisibilityRow("Show Photo Frame on home screen", photoVisible, onPhoto, textColor)
                OutlinedButton(onClick = onChoosePhoto, colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)) {
                    Icon(Icons.Default.Photo, null); Spacer(Modifier.width(7.dp)); Text("Choose Photo Frame image")
                }
            }
            "Personalization" -> {
                Text("Themes", color = textColor, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    DesktopThemes.forEachIndexed { index, item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).clickable { onTheme(index) },
                            color = if (themeIndex == index) accent.copy(alpha = .22f) else Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                if (themeIndex == index) 2.dp else 1.dp,
                                if (themeIndex == index) accent else textColor.copy(alpha = .28f)
                            )
                        ) {
                            Text((if (themeIndex == index) "✓  " else "") + item.name,
                                color = textColor, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }
                Text("Accent color", color = textColor, fontWeight = FontWeight.SemiBold)
                Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.horizontalScroll(rememberScrollState())
) {
    AccentChoices.forEachIndexed { index, color ->
        Box(
            Modifier
                .size(29.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, textColor.copy(alpha = .72f), CircleShape)
                .then(if (accentIndex == index) Modifier.border(3.dp, readableOn(color), CircleShape) else Modifier)
                .clickable { onAccent(index) }
        )
    }
}
            }
        }
    }
}

@Composable
private fun VisibilityRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, textColor: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = textColor, modifier = Modifier.weight(1f))
        Switch(checked, onChange)
    }
}

@Composable
private fun SimplePanel(
    title: String, modifier: Modifier, panelColor: Color, textColor: Color,
    onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit
) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = panelColor, shadowElevation = 18.dp) {
        Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close", tint = textColor) }
            }
            content()
        }
    }
}

@Composable
private fun CalendarContent(now: Long, textColor: Color) {
    val date = Date(now)
    Text(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(date), color = textColor, fontSize = 16.sp)
    val month = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
    Text(month, color = textColor, fontWeight = FontWeight.Bold)
    val cal = java.util.Calendar.getInstance().apply { time = date; set(java.util.Calendar.DAY_OF_MONTH, 1) }
    val firstDay = (cal.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
    val days = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    listOf("M","T","W","T","F","S","S").chunked(7).forEach { row ->
        Row(Modifier.fillMaxWidth()) { row.forEach { Text(it, Modifier.weight(1f), color = textColor, textAlign = TextAlign.Center) } }
    }
    val cells = List(firstDay) { 0 } + (1..days).toList()
    cells.chunked(7).forEach { week ->
        Row(Modifier.fillMaxWidth()) {
            week.forEach { day ->
                Box(Modifier.weight(1f).padding(3.dp).aspectRatio(1f).clip(CircleShape)
                    .background(if (day == cal.get(java.util.Calendar.DAY_OF_MONTH)) AccentBlue else Color.Transparent),
                    contentAlignment = Alignment.Center) {
                    if (day != 0) Text("$day", color = if (day == cal.get(java.util.Calendar.DAY_OF_MONTH)) Color.White else textColor, fontSize = 12.sp)
                }
            }
            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun AnalogClockWidget(
    now: Long, textColor: Color, compact: Boolean, panelColor: Color,
    accent: Color, accentMode: Boolean, faceStyle: String
) {
    val clockSize = if (compact) 112.dp else 132.dp
    val faceColor = if (accentMode) accent else panelColor
    val faceText = if (accentMode || textColor == Color.White) Color.White else textColor
    Surface(shape = RoundedCornerShape(18.dp),
        color = faceColor.copy(alpha = if (accentMode) .94f else .88f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .55f))) {
        Column(Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(clockSize)) {
                val c = Offset(size.width / 2, size.height / 2)
                val radius = size.minDimension * .43f
                drawCircle(faceText.copy(alpha = .07f), radius = radius, center = c)
                drawCircle(faceText.copy(alpha = .8f), radius = radius, center = c, style = Stroke(width = 2.dp.toPx()))
                val labels = if (faceStyle == "Roman numerals")
                    listOf("XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI")
                else (listOf("12") + (1..11).map { it.toString() })
                val nativePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = faceText.toArgb()
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = (size.minDimension * .085f)
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                }
                for (i in 0 until 12) {
                    val a = Math.toRadians(i * 30.0 - 90.0)
                    when (faceStyle) {
                        "Roman numerals", "Numbers" -> {
                            val labelRadius = radius * .78f
                            val labelX = c.x + cos(a).toFloat() * labelRadius
                            val labelY = c.y + sin(a).toFloat() * labelRadius + nativePaint.textSize * .34f
                            // Paint uses CENTER alignment, so all labels (including 10, 11 and 12)
                            // must be drawn at the clock position without an extra width offset.
                            drawContext.canvas.nativeCanvas.drawText(labels[i], labelX, labelY, nativePaint)
                        }
                        "Dots" -> {
                            val dotRadius = radius * .86f
                            drawCircle(faceText, 2.4.dp.toPx(), Offset(c.x + cos(a).toFloat()*dotRadius, c.y + sin(a).toFloat()*dotRadius))
                        }
                        else -> {
                            val inner = radius * .84f
                            val outer = radius * .95f
                            drawLine(faceText, Offset(c.x + cos(a).toFloat()*inner, c.y + sin(a).toFloat()*inner),
                                Offset(c.x + cos(a).toFloat()*outer, c.y + sin(a).toFloat()*outer), strokeWidth = 2.dp.toPx())
                        }
                    }
                }
                val cal = java.util.Calendar.getInstance().apply { timeInMillis = now }
                val hour = cal.get(java.util.Calendar.HOUR).toFloat() + cal.get(java.util.Calendar.MINUTE) / 60f
                val minute = cal.get(java.util.Calendar.MINUTE).toFloat() + cal.get(java.util.Calendar.SECOND) / 60f
                val second = cal.get(java.util.Calendar.SECOND).toFloat() + cal.get(java.util.Calendar.MILLISECOND) / 1000f
                fun hand(value: Float, max: Float, length: Float, width: Float, color: Color) {
                    val a = Math.toRadians(value / max * 360.0 - 90.0)
                    drawLine(color, c, Offset(c.x + cos(a).toFloat()*radius*length, c.y + sin(a).toFloat()*radius*length), width, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
                hand(hour, 12f, .48f, 4.dp.toPx(), faceText)
                hand(minute, 60f, .68f, 2.5.dp.toPx(), faceText)
                hand(second, 60f, .76f, 1.2.dp.toPx(), Color(0xFFFF6B6B))
                drawCircle(accent, radius = 4.dp.toPx(), center = c)
            }
            Text(SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(now)), color = faceText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SearchWidget(
    title: String, hint: String, query: String, onQueryChange: (String) -> Unit,
    onSearch: () -> Unit, panelColor: Color, textColor: Color, accent: Color, accentMode: Boolean
) {
    val background = if (accentMode) accent else panelColor
    val foreground = if (accentMode || textColor == Color.White) Color.White else textColor
    Surface(shape = RoundedCornerShape(16.dp), color = background.copy(alpha = .96f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .55f)), shadowElevation = 5.dp) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = foreground, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = query, onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text(hint, fontSize = 11.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = foreground, fontSize = 12.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = foreground, unfocusedTextColor = foreground,
                        focusedBorderColor = accent, unfocusedBorderColor = foreground.copy(alpha = .35f), cursorColor = accent))
                IconButton(onClick = onSearch) { Icon(Icons.Default.Search, contentDescription = "Search", tint = foreground) }
            }
        }
    }
}

@Composable
private fun WidgetCard(
    title: String, modifier: Modifier, onClick: () -> Unit,
    panelColor: Color, textColor: Color, accent: Color, accentMode: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardColor = if (accentMode) accent else panelColor
    val cardText = if (accentMode || textColor == Color.White) Color.White else textColor
    Surface(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(16.dp),
        color = cardColor.copy(alpha = if (accentMode) .94f else .88f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .55f))) {
        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = cardText.copy(alpha = .82f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun MovableWidget(
    keyName: String, initial: Offset, maxX: Float, maxY: Float,
    onMove: (Offset) -> Unit,
    onDragStart: () -> Unit = {},
    onDragEnd: (Offset) -> Unit = {},
    resizable: Boolean = true,
    initialWidth: Float? = null,
    initialHeight: Float? = null,
    onResize: ((Float, Float) -> Unit)? = null,
    onResizeFinished: ((Float, Float) -> Unit)? = null,
    resolvePosition: ((Offset) -> Offset)? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("lava_desktop_prefs", Context.MODE_PRIVATE) }
    var position by remember(keyName) { mutableStateOf(initial) }
    var showResizeHandles by remember(keyName) { mutableStateOf(false) }
    var interactionToken by remember(keyName) { mutableIntStateOf(0) }
    var measuredSize by remember(keyName) { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var savedWidth by remember(keyName) {
        mutableStateOf(initialWidth ?: prefs.getFloat("widget_${keyName}_width", -1f).takeIf { it > 0f })
    }
    var savedHeight by remember(keyName) {
        mutableStateOf(initialHeight ?: prefs.getFloat("widget_${keyName}_height", -1f).takeIf { it > 0f })
    }
    val density = LocalDensity.current.density
    LaunchedEffect(initial) { position = initial }
    LaunchedEffect(showResizeHandles, interactionToken) {
        if (showResizeHandles) {
            delay(2200)
            showResizeHandles = false
        }
    }

    val resizeModifier = if (resizable && savedWidth != null && savedHeight != null) {
        Modifier.size(savedWidth!!.dp, savedHeight!!.dp)
    } else Modifier

    Box(
        Modifier
            .offset(position.x.dp, position.y.dp)
            .then(resizeModifier)
            .onSizeChanged { measuredSize = it }
            .pointerInput(keyName, maxX, maxY) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        if (resizable) {
                            showResizeHandles = true
                            interactionToken++
                        }
                        onDragStart()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        position = Offset(
                            (position.x + dragAmount.x / density).coerceIn(0f, maxX.coerceAtLeast(0f)),
                            (position.y + dragAmount.y / density).coerceIn(0f, maxY.coerceAtLeast(0f))
                        )
                        if (resizable) interactionToken++
                    },
                    onDragEnd = {
                        val resolved = if (position.y <= 76f) position else (resolvePosition?.invoke(position) ?: position)
                        position = resolved
                        onMove(resolved)
                        onDragEnd(resolved)
                    },
                    onDragCancel = {
                        val resolved = resolvePosition?.invoke(position) ?: position
                        position = resolved
                        onMove(resolved)
                        onDragEnd(resolved)
                    }
                )
            }
    ) {
        // Measure the widget's content without the resized bounds, then scale its
        // actual drawing into the saved bounds. This works for both growing and shrinking.
        if (resizable) {
            val hasSavedSize = savedWidth != null && savedHeight != null
            SubcomposeLayout(
                Modifier.then(if (hasSavedSize) Modifier.fillMaxSize() else Modifier)
            ) { constraints ->
                val placeable = subcompose("widget-content", content).first().measure(Constraints())
                val targetWidth = if (hasSavedSize) constraints.maxWidth else placeable.width
                val targetHeight = if (hasSavedSize) constraints.maxHeight else placeable.height
                layout(targetWidth, targetHeight) {
                    placeable.placeWithLayer(0, 0) {
                        scaleX = if (placeable.width > 0) targetWidth.toFloat() / placeable.width else 1f
                        scaleY = if (placeable.height > 0) targetHeight.toFloat() / placeable.height else 1f
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                    }
                }
            }
        } else {
            content()
        }

        if (resizable && showResizeHandles) {
            val baseWidth = savedWidth ?: (measuredSize.width / density).takeIf { it > 0f } ?: 150f
            val baseHeight = savedHeight ?: (measuredSize.height / density).takeIf { it > 0f } ?: 90f

            @Composable
            fun Handle(modifier: Modifier, horizontal: Float, vertical: Float) {
                Box(
                    modifier
                        .size(20.dp)
                        .pointerInput(keyName, horizontal, vertical) {
                            var currentWidth = baseWidth
                            var currentHeight = baseHeight
                            try {
                                detectDragGestures(
                                    onDragEnd = {
                                        showResizeHandles = false
                                        onResizeFinished?.invoke(savedWidth ?: currentWidth, savedHeight ?: currentHeight)
                                        if (onResizeFinished == null) {
                                            prefs.edit()
                                                .putFloat("widget_${keyName}_width", savedWidth ?: currentWidth)
                                                .putFloat("widget_${keyName}_height", savedHeight ?: currentHeight)
                                                .apply()
                                        }
                                    },
                                    onDragCancel = {
                                        showResizeHandles = false
                                        onResizeFinished?.invoke(savedWidth ?: currentWidth, savedHeight ?: currentHeight)
                                        if (onResizeFinished == null) {
                                            prefs.edit()
                                                .putFloat("widget_${keyName}_width", savedWidth ?: currentWidth)
                                                .putFloat("widget_${keyName}_height", savedHeight ?: currentHeight)
                                                .apply()
                                        }
                                    },
                                    onDrag = { change, drag ->
                                        change.consume()
                                        val newWidth = (currentWidth + drag.x / density * horizontal).coerceIn(90f, 420f)
                                        val newHeight = (currentHeight + drag.y / density * vertical).coerceIn(60f, 360f)
                                        val previousWidth = currentWidth
                                        val previousHeight = currentHeight
                                        currentWidth = newWidth
                                        currentHeight = newHeight
                                        savedWidth = newWidth
                                        savedHeight = newHeight
                                        interactionToken++
                                        onResize?.invoke(newWidth, newHeight)
                                        if (horizontal < 0f || vertical < 0f) {
                                            val shiftX = if (horizontal < 0f) previousWidth - newWidth else 0f
                                            val shiftY = if (vertical < 0f) previousHeight - newHeight else 0f
                                            position = Offset(
                                                (position.x + shiftX).coerceIn(0f, maxX.coerceAtLeast(0f)),
                                                (position.y + shiftY).coerceIn(0f, maxY.coerceAtLeast(0f))
                                            )
                                            onMove(position)
                                        }
                                    }
                                )
                            } finally {
                                // Always remove the four resize handles when the finger is lifted.
                                showResizeHandles = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.size(11.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF0878D1)),
                        shadowElevation = 3.dp
                    ) { }
                }
            }

            Handle(Modifier.align(Alignment.TopStart), -1f, -1f)
            Handle(Modifier.align(Alignment.TopEnd), 1f, -1f)
            Handle(Modifier.align(Alignment.BottomStart), -1f, 1f)
            Handle(Modifier.align(Alignment.BottomEnd), 1f, 1f)
        }
    }
}

@Composable
private fun DesktopAppShortcut(app: InstalledApp, compact: Boolean, onClick: () -> Unit) {
    Column(Modifier.width(if (compact) 66.dp else 78.dp)
        .clickable { onClick() }.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(app.icon, app.name, Modifier.size(if (compact) 34.dp else 42.dp))
        Text(app.name, color = Color.White, fontSize = 10.sp, maxLines = 2, textAlign = TextAlign.Center)
    }
}

@Composable
private fun WindowsStartButton(onClick: () -> Unit) {
    Canvas(Modifier.size(43.dp).clickable(onClick = onClick).padding(10.dp)) {
        val gap = size.minDimension * .09f
        val w = (size.width - gap) / 2f
        val h = (size.height - gap) / 2f
        drawRect(Color(0xFFF35325), Offset(0f, 0f), androidx.compose.ui.geometry.Size(w, h))
        drawRect(Color(0xFF81BC06), Offset(w + gap, 0f), androidx.compose.ui.geometry.Size(w, h))
        drawRect(Color(0xFF05A6F0), Offset(0f, h + gap), androidx.compose.ui.geometry.Size(w, h))
        drawRect(Color(0xFFFFBA08), Offset(w + gap, h + gap), androidx.compose.ui.geometry.Size(w, h))
    }
}

private fun formatDuration(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val tenths = (milliseconds.coerceAtLeast(0L) % 1000L) / 100L
    return String.format(Locale.getDefault(), "%02d:%02d.%d", minutes, seconds, tenths)
}

@Composable
private fun TaskbarButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, tint: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(43.dp)) { Icon(icon, description, tint = tint, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun AppTaskbarButton(
    app: InstalledApp,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    foreground: Color,
    accent: Color
) {
    val context = LocalContext.current
    var menuExpanded by remember(app.packageName) { mutableStateOf(false) }
    Box {
        Box(
            Modifier.size(43.dp).pointerInput(app.packageName) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { menuExpanded = true }
                )
            },
            contentAlignment = Alignment.Center
        ) {
            Image(app.icon, app.name, Modifier.size(25.dp))
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            DropdownMenuItem(
                text = { Text("App info / Uninstall", color = MaterialTheme.colorScheme.onSurface) },
                onClick = {
                    menuExpanded = false
                    openSafeAppInfo(context, app.packageName)
                },
                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            )
            DropdownMenuItem(
                text = { Text("Remove from taskbar", color = MaterialTheme.colorScheme.onSurface) },
                onClick = {
                    menuExpanded = false
                    onRemove()
                },
                leadingIcon = { Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            )
        }
    }
}


@Suppress("DEPRECATION")
private fun resolveDeviceCity(context: Context): String? {
    return try {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .firstNotNullOfOrNull { provider ->
                try { manager.getLastKnownLocation(provider) } catch (_: SecurityException) { null }
            } ?: return null
        val geocoder = Geocoder(context, Locale.getDefault())
        val address = geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
        address?.locality ?: address?.subAdminArea ?: address?.adminArea
    } catch (_: Exception) {
        null
    }
}

private suspend fun fetchCurrentWeather(city: String): String = withContext(Dispatchers.IO) {
    val encoded = URLEncoder.encode(city.trim(), "UTF-8")
    val geo = requestJson("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json")
    val result = geo.optJSONArray("results")?.optJSONObject(0)
        ?: throw IllegalArgumentException("City not found")
    val latitude = result.getDouble("latitude")
    val longitude = result.getDouble("longitude")
    val place = result.optString("name", city)
    val forecast = requestJson("https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m")
    val current = forecast.getJSONObject("current")
    val temp = current.optDouble("temperature_2m")
    val feels = current.optDouble("apparent_temperature")
    val humidity = current.optInt("relative_humidity_2m")
    val wind = current.optDouble("wind_speed_10m")
    val code = current.optInt("weather_code")
    val condition = when (code) {
        0 -> "Clear sky"
        1, 2 -> "Mainly clear / partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog"
        in 51..67 -> "Drizzle or rain"
        in 71..77 -> "Snow"
        in 80..82 -> "Rain showers"
        in 95..99 -> "Thunderstorm"
        else -> "Current conditions"
    }
    "$place: ${temp.toInt()}°C, $condition\nFeels like ${feels.toInt()}°C · Humidity $humidity% · Wind ${wind.toInt()} km/h"
}

private fun requestJson(urlString: String): JSONObject {
    val connection = URL(urlString).openConnection() as HttpURLConnection
    connection.connectTimeout = 10000
    connection.readTimeout = 10000
    connection.requestMethod = "GET"
    return try {
        connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
    } finally {
        connection.disconnect()
    }
}

private fun readBatteryPercent(context: Context): Int {
    return try {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra("level", -1) ?: -1
        val scale = intent?.getIntExtra("scale", -1) ?: -1
        if (level >= 0 && scale > 0) (level * 100 / scale) else -1
    } catch (_: Exception) { -1 }
}
