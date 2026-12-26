package com.lava.desktop

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

fun openSafeAppInfo(context: Context, packageName: String) {
    val primary = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(primary)
    } catch (_: Exception) {
        try {
            val fallback = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        } catch (_: Exception) {
            Toast.makeText(context, "App Settings blocked by device policy", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun VirtualDesktopPill(currentDesktop: Int, onSwitch: (Int) -> Unit, accent: Color, foreground: Color) {
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(foreground.copy(alpha = 0.12f))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(1, 2).forEach { num ->
            val selected = currentDesktop == num
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) accent else Color.Transparent)
                    .clickable { onSwitch(num) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$num",
                    color = if (selected) Color.White else foreground,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PinchMovableBox(
    keyName: String,
    prefs: SharedPreferences,
    initialOffset: Offset,
    defaultWidth: Float,
    defaultHeight: Float,
    minWidth: Float = 100f,
    minHeight: Float = 80f,
    maxScreenWidth: Float,
    maxScreenHeight: Float,
    accent: Color,
    onMove: (Offset) -> Unit,
    onSizeChanged: ((Int, Int) -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    canResize: ((newW: Float, newH: Float) -> Boolean)? = null,
    resolveDrop: ((Offset) -> Offset)? = null,
    content: @Composable (widthDp: Float, heightDp: Float) -> Unit
) {
    val density = LocalDensity.current.density
    var position by remember(keyName) { mutableStateOf(initialOffset) }
    var widthDp by remember(keyName) {
        mutableFloatStateOf(prefs.getFloat("pinch_w_$keyName", defaultWidth).coerceIn(minWidth, maxScreenWidth.coerceAtLeast(minWidth)))
    }
    var heightDp by remember(keyName) {
        mutableFloatStateOf(prefs.getFloat("pinch_h_$keyName", defaultHeight).coerceIn(minHeight, maxScreenHeight.coerceAtLeast(minHeight)))
    }
    var isPinching by remember(keyName) { mutableStateOf(false) }
    var showControls by remember(keyName) { mutableStateOf(false) }
    var controlTimerToken by remember(keyName) { mutableIntStateOf(0) }

    LaunchedEffect(initialOffset) { position = initialOffset }
    LaunchedEffect(showControls, controlTimerToken) {
        if (showControls) {
            delay(3000)
            showControls = false
            isPinching = false
        }
    }

    Box(
        Modifier
            .offset(position.x.dp, position.y.dp)
            .size(widthDp.dp, heightDp.dp)
            .then(
                if (isPinching || showControls) Modifier.border(2.dp, accent, RoundedCornerShape(14.dp))
                else Modifier
            )
            // Intercepts 2-finger pinch BEFORE native AndroidView widgets can click/open
            .pointerInput(keyName, maxScreenWidth, maxScreenHeight) {
                awaitEachGesture {
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2) {
                            val zoom = event.calculateZoom()
                            if (zoom != 1f) {
                                isPinching = true
                                showControls = true
                                controlTimerToken++
                                val newW = (widthDp * zoom).coerceIn(minWidth, (maxScreenWidth - 16f).coerceAtLeast(minWidth))
                                val newH = (heightDp * zoom).coerceIn(minHeight, (maxScreenHeight - 80f).coerceAtLeast(minHeight))
                                if (canResize == null || canResize(newW, newH)) {
                                    widthDp = newW
                                    heightDp = newH
                                    prefs.edit()
                                        .putFloat("pinch_w_$keyName", newW)
                                        .putFloat("pinch_h_$keyName", newH)
                                        .apply()
                                    onSizeChanged?.invoke(newW.toInt(), newH.toInt())
                                }
                            }
                            event.changes.forEach { it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(keyName, maxScreenWidth, maxScreenHeight) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        isPinching = false
                        showControls = true
                        controlTimerToken++
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val maxX = (maxScreenWidth - widthDp).coerceAtLeast(0f)
                        val maxY = (maxScreenHeight - heightDp).coerceAtLeast(0f)
                        position = Offset(
                            (position.x + dragAmount.x / density).coerceIn(0f, maxX),
                            (position.y + dragAmount.y / density).coerceIn(0f, maxY)
                        )
                        controlTimerToken++
                    },
                    onDragEnd = {
                        isPinching = false
                        val finalPos = resolveDrop?.invoke(position) ?: position
                        position = finalPos
                        onMove(finalPos)
                    },
                    onDragCancel = {
                        isPinching = false
                        val finalPos = resolveDrop?.invoke(position) ?: position
                        position = finalPos
                        onMove(finalPos)
                    }
                )
            }
    ) {
        content(widthDp, heightDp)

        if (isPinching) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
                color = Color(0xCC182437),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${widthDp.toInt()} × ${heightDp.toInt()}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        if (showControls && onRemove != null) {
            IconButton(
                onClick = {
                    showControls = false
                    onRemove()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(30.dp)
                    .background(Color(0xFFE53935), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
