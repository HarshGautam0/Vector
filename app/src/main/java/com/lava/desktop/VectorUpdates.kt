package com.lava.desktop

import android.app.WallpaperManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt


// ============================================================================
// 1. LOCK SCREEN WALLPAPER HELPER (WallpaperManager.FLAG_LOCK)
// ============================================================================

@Composable
fun rememberLockScreenWallpaperLauncher(): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val success = applyLockScreenWallpaperFromUri(context, uri)
                Toast.makeText(
                    context,
                    if (success) "Lock screen wallpaper updated!" else "Blocked by device policy or failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    return { picker.launch("image/*") }
}

@Composable
fun LockScreenWallpaperButton(
    onLaunchPicker: () -> Unit,
    accent: Color,
    contentColor: Color
) {
    Button(
        onClick = onLaunchPicker,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = contentColor)
    ) {
        Icon(Icons.Default.Lock, contentDescription = null)
        Spacer(Modifier.width(7.dp))
        Text("Lock Screen Wallpaper")
    }
}

private suspend fun applyLockScreenWallpaperFromUri(context: Context, uri: Uri): Boolean {
    return withContext(Dispatchers.IO) {
        try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                if (!wallpaperManager.isSetWallpaperAllowed) return@withContext false
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    wallpaperManager.setStream(stream, null, true, WallpaperManager.FLAG_LOCK)
                } ?: return@withContext false
            } else {
                val bitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                } ?: return@withContext false
                wallpaperManager.setBitmap(bitmap)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

// ============================================================================
// 2. ISOLATED DESKTOP 1 & DESKTOP 2 WORKSPACE MANAGER
// ============================================================================

object DesktopWorkspaceManager {

    private fun prefix(desktop: Int): String = if (desktop == 1) "" else "d${desktop}_"

    /** One-time safe migration so existing data stays cleanly in Desktop 1 */
    fun ensureMigrated(prefs: SharedPreferences) {
        if (!prefs.getBoolean("workspace_isolation_v1", false)) {
            prefs.edit().putBoolean("workspace_isolation_v1", true).apply()
        }
    }
        fun getSnapToGrid(prefs: SharedPreferences, desktop: Int): Boolean =
        prefs.getBoolean("${prefix(desktop)}snap_to_grid", true)

    fun setSnapToGrid(prefs: SharedPreferences, desktop: Int, enabled: Boolean) {
        prefs.edit().putBoolean("${prefix(desktop)}snap_to_grid", enabled).apply()
    }


    // --- Desktop Shortcuts ---
    fun getDesktopApps(prefs: SharedPreferences, desktop: Int): Set<String> {
        val key = if (desktop == 1) "desktop_apps" else "desktop_apps_2"
        return prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()
    }

    fun saveDesktopApps(prefs: SharedPreferences, desktop: Int, apps: Set<String>) {
        val key = if (desktop == 1) "desktop_apps" else "desktop_apps_2"
        prefs.edit().putStringSet(key, apps.toSet()).apply()
    }

    // --- Taskbar Recent & Pinned Apps ---
    fun getOpenedApps(prefs: SharedPreferences, desktop: Int): List<String> {
        val key = if (desktop == 1) "opened_app_packages_ordered" else "d2_opened_app_packages_ordered"
        return (prefs.getString(key, null)
            ?.split("|")?.filter { it.isNotBlank() }
            ?: if (desktop == 1) prefs.getStringSet("opened_app_packages", emptySet())?.toList().orEmpty() else emptyList())
            .takeLast(10)
    }

    fun saveOpenedApps(prefs: SharedPreferences, desktop: Int, apps: List<String>) {
        val key = if (desktop == 1) "opened_app_packages_ordered" else "d2_opened_app_packages_ordered"
        prefs.edit().putString(key, apps.takeLast(10).joinToString("|")).apply()
    }

    fun getPinnedApps(prefs: SharedPreferences, desktop: Int): Set<String> {
        return prefs.getStringSet("${prefix(desktop)}pinned_apps", emptySet())?.toSet() ?: emptySet()
    }

    fun savePinnedApps(prefs: SharedPreferences, desktop: Int, apps: Set<String>) {
        prefs.edit().putStringSet("${prefix(desktop)}pinned_apps", apps.toSet()).apply()
    }

    // --- Native Widgets & Sizes ---
    fun getWidgetIds(prefs: SharedPreferences, desktop: Int): List<Int> {
        return prefs.getStringSet("${prefix(desktop)}native_widget_ids", emptySet())
            ?.mapNotNull { it.toIntOrNull() } ?: emptyList()
    }

    fun saveWidgetIds(prefs: SharedPreferences, desktop: Int, ids: List<Int>) {
        prefs.edit().putStringSet("${prefix(desktop)}native_widget_ids", ids.map { it.toString() }.toSet()).apply()
    }

    fun getWidgetWidths(prefs: SharedPreferences, desktop: Int): Map<Int, Int> {
        return prefs.getStringSet("${prefix(desktop)}native_widget_widths", emptySet()).orEmpty().mapNotNull { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) parts[0].toIntOrNull()?.let { id -> id to (parts[1].toIntOrNull() ?: 220) } else null
        }.toMap()
    }

    fun getWidgetHeights(prefs: SharedPreferences, desktop: Int): Map<Int, Int> {
        return prefs.getStringSet("${prefix(desktop)}native_widget_heights", emptySet()).orEmpty().mapNotNull { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) parts[0].toIntOrNull()?.let { id -> id to (parts[1].toIntOrNull() ?: 150) } else null
        }.toMap()
    }

    fun saveWidgetSizes(prefs: SharedPreferences, desktop: Int, widths: Map<Int, Int>, heights: Map<Int, Int>) {
        prefs.edit()
            .putStringSet("${prefix(desktop)}native_widget_widths", widths.map { "${it.key}=${it.value}" }.toSet())
            .putStringSet("${prefix(desktop)}native_widget_heights", heights.map { "${it.key}=${it.value}" }.toSet())
            .apply()
    }

    // --- Photo Frame, Wallpaper & Note ---
    fun getPhotoVisible(prefs: SharedPreferences, desktop: Int): Boolean =
        prefs.getBoolean("${prefix(desktop)}photo_visible", false)

    fun setPhotoVisible(prefs: SharedPreferences, desktop: Int, visible: Boolean) {
        prefs.edit().putBoolean("${prefix(desktop)}photo_visible", visible).apply()
    }

    fun getPhotoUri(prefs: SharedPreferences, desktop: Int): String? =
        prefs.getString("${prefix(desktop)}photo_uri", null)

    fun setPhotoUri(prefs: SharedPreferences, desktop: Int, uri: String?) {
        prefs.edit().putString("${prefix(desktop)}photo_uri", uri).apply()
    }

    fun getWallpaperUri(prefs: SharedPreferences, desktop: Int): String? =
        prefs.getString("${prefix(desktop)}wallpaper_uri", null)

    fun setWallpaperUri(prefs: SharedPreferences, desktop: Int, uri: String?) {
        if (uri == null) prefs.edit().remove("${prefix(desktop)}wallpaper_uri").apply()
        else prefs.edit().putString("${prefix(desktop)}wallpaper_uri", uri).apply()
    }

    fun getNote(prefs: SharedPreferences, desktop: Int): String =
        prefs.getString("${prefix(desktop)}note", "") ?: ""

    fun setNote(prefs: SharedPreferences, desktop: Int, text: String) {
        prefs.edit().putString("${prefix(desktop)}note", text).apply()
    }

    // --- Scoped Item Offsets ---
    fun loadOffset(prefs: SharedPreferences, desktop: Int, key: String, orientationKey: String, fallback: Offset): Offset {
        val scopedKey = "${prefix(desktop)}$key"
        return Offset(
            prefs.getFloat("${scopedKey}_${orientationKey}_x", fallback.x),
            prefs.getFloat("${scopedKey}_${orientationKey}_y", fallback.y)
        )
    }

    fun saveOffset(prefs: SharedPreferences, desktop: Int, key: String, orientationKey: String, value: Offset) {
        val scopedKey = "${prefix(desktop)}$key"
        prefs.edit()
            .putFloat("${scopedKey}_${orientationKey}_x", value.x)
            .putFloat("${scopedKey}_${orientationKey}_y", value.y)
            .apply()
    }

    fun hasSavedOffset(prefs: SharedPreferences, desktop: Int, key: String, orientationKey: String): Boolean {
        val scopedKey = "${prefix(desktop)}$key"
        return prefs.contains("${scopedKey}_${orientationKey}_x") && prefs.contains("${scopedKey}_${orientationKey}_y")
    }

    fun clearShortcutOffsets(prefs: SharedPreferences, desktop: Int, packageName: String) {
        val scopedKey = "${prefix(desktop)}shortcut_$packageName"
        prefs.edit()
            .remove("${scopedKey}_portrait_x")
            .remove("${scopedKey}_portrait_y")
            .remove("${scopedKey}_landscape_x")
            .remove("${scopedKey}_landscape_y")
            .apply()
    }
}

// ============================================================================
// 3. STRICT ZERO-OVERLAP GRID COLLISION MANAGER
// ============================================================================

data class DesktopBounds(
    val id: String,
    val rect: Rect
)

object GridCollisionManager {

    private const val GAP_DP = 10f

    fun hasCollision(candidate: Rect, obstacles: List<DesktopBounds>, ignoreId: String? = null): Boolean {
        val buffered = candidate.inflate(GAP_DP / 2f)
        return obstacles.any { obstacle ->
            obstacle.id != ignoreId && buffered.overlaps(obstacle.rect.inflate(GAP_DP / 2f))
        }
    }

    /** Snaps any raw pixel offset cleanly to the nearest grid cell coordinate */
    fun snapToGrid(
        raw: Offset,
        cellWidth: Float,
        cellHeight: Float,
        sidePadding: Float,
        topMargin: Float = 84f
    ): Offset {
        val col = ((raw.x - sidePadding) / cellWidth).roundToInt().coerceAtLeast(0)
        val row = ((raw.y - topMargin) / cellHeight).roundToInt().coerceAtLeast(0)
        return Offset(
            sidePadding + col * cellWidth,
            topMargin + row * cellHeight
        )
    }

    fun findFirstEmptyPosition(
        itemWidth: Float,
        itemHeight: Float,
        screenWidth: Float,
        screenHeight: Float,
        dockHeight: Float,
        sidePadding: Float,
        obstacles: List<DesktopBounds>,
        ignoreId: String? = null,
        snapToGrid: Boolean = false,
        cellWidth: Float = 96f,
        cellHeight: Float = 108f
    ): Offset? {
        val startX = sidePadding.coerceAtLeast(10f)
        val startY = 84f
        val maxX = (screenWidth - itemWidth - sidePadding).coerceAtLeast(startX)
        val maxY = (screenHeight - dockHeight - itemHeight - 16f).coerceAtLeast(startY)
        val stepX = if (snapToGrid) cellWidth else 24f
        val stepY = if (snapToGrid) cellHeight else 24f

        var y = startY
        while (y <= maxY) {
            var x = startX
            while (x <= maxX) {
                val candidateRect = Rect(x, y, x + itemWidth, y + itemHeight)
                if (!hasCollision(candidateRect, obstacles, ignoreId)) {
                    return Offset(x, y)
                }
                x += stepX
            }
            y += stepY
        }
        return null
    }

    fun resolveNonOverlappingDrop(
        desired: Offset,
        itemWidth: Float,
        itemHeight: Float,
        screenWidth: Float,
        screenHeight: Float,
        dockHeight: Float,
        sidePadding: Float,
        obstacles: List<DesktopBounds>,
        ignoreId: String,
        snapToGrid: Boolean = false,
        cellWidth: Float = 96f,
        cellHeight: Float = 108f
    ): Offset? {
        val target = if (snapToGrid) snapToGrid(desired, cellWidth, cellHeight, sidePadding) else desired
        val clampedX = target.x.coerceIn(sidePadding, (screenWidth - itemWidth - sidePadding).coerceAtLeast(sidePadding))
        val clampedY = target.y.coerceIn(80f, (screenHeight - dockHeight - itemHeight - 12f).coerceAtLeast(80f))
        val desiredRect = Rect(clampedX, clampedY, clampedX + itemWidth, clampedY + itemHeight)

        if (!hasCollision(desiredRect, obstacles, ignoreId)) {
            return Offset(clampedX, clampedY)
        }

        val startX = sidePadding.coerceAtLeast(10f)
        val startY = 84f
        val maxX = (screenWidth - itemWidth - sidePadding).coerceAtLeast(startX)
        val maxY = (screenHeight - dockHeight - itemHeight - 16f).coerceAtLeast(startY)
        val stepX = if (snapToGrid) cellWidth else 24f
        val stepY = if (snapToGrid) cellHeight else 24f

        var bestOffset: Offset? = null
        var bestDistSq = Float.MAX_VALUE

        var y = startY
        while (y <= maxY) {
            var x = startX
            while (x <= maxX) {
                val rect = Rect(x, y, x + itemWidth, y + itemHeight)
                if (!hasCollision(rect, obstacles, ignoreId)) {
                    val dx = x - clampedX
                    val dy = y - clampedY
                    val distSq = dx * dx + dy * dy
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq
                        bestOffset = Offset(x, y)
                    }
                }
                x += stepX
            }
            y += stepY
        }
        return bestOffset
    }

    fun canResizeWithoutOverlap(
        currentPos: Offset,
        newWidth: Float,
        newHeight: Float,
        screenWidth: Float,
        screenHeight: Float,
        dockHeight: Float,
        obstacles: List<DesktopBounds>,
        ignoreId: String
    ): Boolean {
        if (currentPos.x + newWidth > screenWidth - 8f) return false
        if (currentPos.y + newHeight > screenHeight - dockHeight - 10f) return false
        val candidate = Rect(currentPos.x, currentPos.y, currentPos.x + newWidth, currentPos.y + newHeight)
        return !hasCollision(candidate, obstacles, ignoreId)
    }
}
