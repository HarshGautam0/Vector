package com.lava.desktop

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ExtraAppItem(val name: String, val packageName: String, val icon: ImageBitmap)

fun openSafeAppInfo(context: Context, packageName: String) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Cannot open App Info", Toast.LENGTH_SHORT).show()
    }
}

fun launchSplitPair(context: Context, pkg1: String, pkg2: String) {
    val i1 = context.packageManager.getLaunchIntentForPackage(pkg1)
    val i2 = context.packageManager.getLaunchIntentForPackage(pkg2)
    if (i1 != null && i2 != null) {
        i1.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        i2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        try {
            context.startActivities(arrayOf(i1, i2))
        } catch (_: Exception) {
            Toast.makeText(context, "Split-screen not supported for these apps", Toast.LENGTH_SHORT).show()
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
fun BoxScope.WindowsSnapOverlay(
    context: Context,
    prefs: SharedPreferences,
    apps: List<ExtraAppItem>,
    preselectedFirstApp: String?,
    onClearPreselectedApp: () -> Unit,
    panelColor: Color,
    textColor: Color,
    accent: Color
) {
    var menuOpen by remember { mutableStateOf(false) }
    var firstApp by remember { mutableStateOf<ExtraAppItem?>(null) }
    var pickingSlot by remember { mutableIntStateOf(0) }

    LaunchedEffect(preselectedFirstApp) {
        if (preselectedFirstApp != null) {
            firstApp = apps.firstOrNull { it.packageName == preselectedFirstApp }
            pickingSlot = 2
        }
    }

    Surface(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(14.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { menuOpen = !menuOpen },
        color = panelColor.copy(alpha = 0.88f),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 6.dp
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.GridView, contentDescription = "Snap Layout", tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Text("Snap", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }

    if (menuOpen) {
        AlertDialog(
            onDismissRequest = { menuOpen = false },
            title = { Text("2-Window Split Screen") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose two apps to open side-by-side:", fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { pickingSlot = 1 }, modifier = Modifier.weight(1f)) {
                            Text(firstApp?.name ?: "1. Left App", maxLines = 1)
                        }
                        Button(
                            onClick = { pickingSlot = 2 },
                            enabled = firstApp != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("2. Right App", maxLines = 1)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { menuOpen = false }) { Text("Close") }
            }
        )
    }

    if (pickingSlot != 0) {
        AlertDialog(
            onDismissRequest = { pickingSlot = 0; onClearPreselectedApp() },
            title = { Text(if (pickingSlot == 1) "Pick Left App" else "Pick Right App") },
            text = {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(apps) { app ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (pickingSlot == 1) {
                                        firstApp = app
                                        pickingSlot = 2
                                    } else {
                                        val left = firstApp
                                        pickingSlot = 0
                                        menuOpen = false
                                        onClearPreselectedApp()
                                        if (left != null) launchSplitPair(context, left.packageName, app.packageName)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(app.icon, app.name, Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(app.name, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingSlot = 0; onClearPreselectedApp() }) { Text("Cancel") }
            }
        )
    }
}
