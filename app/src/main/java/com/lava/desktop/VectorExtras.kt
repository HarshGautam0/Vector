package com.lava.desktop

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExtraAppItem(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap
)

enum class SnapPaneTool(val label: String) {
    SEARCH("Web Search"),
    NOTES("Notes"),
    CALCULATOR("Calculator"),
    CALENDAR("Calendar"),
    TIMER("Focus Timer")
}

/**
 * Launches two Android apps side-by-side in split-screen using standard Android flags.
 * 100% MDM-safe: requires zero extra permissions in AndroidManifest.xml.
 */
fun launchTwoAppsSplitScreen(context: Context, firstPackage: String, secondPackage: String) {
    val firstIntent = context.packageManager.getLaunchIntentForPackage(firstPackage)
    val secondIntent = context.packageManager.getLaunchIntentForPackage(secondPackage)

    if (firstIntent != null && secondIntent != null) {
        firstIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        secondIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK
        )
        try {
            context.startActivities(arrayOf(firstIntent, secondIntent))
        } catch (_: Exception) {
            Toast.makeText(context, "Split-screen is not supported by one of these apps", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "Unable to launch selected apps", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Opens Android's standard App Info screen so the user can view details or uninstall safely.
 */
fun openSafeAppInfo(context: Context, packageName: String) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "App info is restricted on this device", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Compact [ 1 | 2 ] Virtual Desktop Switcher for the taskbar.
 */
@Composable
fun VirtualDesktopPill(
    currentDesktop: Int,
    onSwitchDesktop: (Int) -> Unit,
    accent: Color,
    foreground: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(foreground.copy(alpha = 0.12f))
            .border(1.dp, foreground.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(1, 2).forEach { desktopNum ->
            val selected = currentDesktop == desktopNum
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) accent else Color.Transparent)
                    .clickable { onSwitchDesktop(desktopNum) }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$desktopNum",
                    color = if (selected) Color.White else foreground,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Upper-right Windows 11-style Snap Layout button (2-App Split + 4-Window Workspace Grid)
 * and its interactive popups.
 */
@Composable
fun WindowsSnapOverlay(
    context: Context,
    prefs: SharedPreferences,
    apps: List<ExtraAppItem>,
    preselectedFirstApp: String?,
    onClearPreselectedApp: () -> Unit,
    panelColor: Color,
    textColor: Color,
    accent: Color
) {
    var snapMenuOpen by remember { mutableStateOf(false) }
    var twoWindowPickerOpen by remember { mutableStateOf(false) }
    var fourWindowGridOpen by remember { mutableStateOf(false) }

    var leftAppPkg by remember { mutableStateOf<String?>(null) }
    var rightAppPkg by remember { mutableStateOf<String?>(null) }
    var pickingSlot by remember { mutableIntStateOf(0) } // 1 = left, 2 = right

    LaunchedEffect(preselectedFirstApp) {
        if (!preselectedFirstApp.isNullOrBlank()) {
            leftAppPkg = preselectedFirstApp
            rightAppPkg = null
            pickingSlot = 2
            twoWindowPickerOpen = true
            onClearPreselectedApp()
        }
    }

    Box(Modifier.fillMaxSize()) {
        // Upper-right Snap Layout trigger button
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { snapMenuOpen = !snapMenuOpen },
            shape = RoundedCornerShape(12.dp),
            color = panelColor.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.Dashboard, contentDescription = "Snap Layouts", tint = accent, modifier = Modifier.size(18.dp))
                Text("Snap", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Windows 11-style Snap Layout Chooser Card
        if (snapMenuOpen) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 52.dp, end = 12.dp)
                    .width(260.dp),
                shape = RoundedCornerShape(16.dp),
                color = panelColor,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                shadowElevation = 14.dp
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Snap Layouts", color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = textColor,
                            modifier = Modifier.size(18.dp).clickable { snapMenuOpen = false }
                        )
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Option 1: 2-Window Split (Real Apps)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(textColor.copy(alpha = 0.06f))
                                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable {
                                    snapMenuOpen = false
                                    leftAppPkg = null
                                    rightAppPkg = null
                                    pickingSlot = 1
                                    twoWindowPickerOpen = true
                                }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(Modifier.fillMaxWidth().height(42.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(accent.copy(alpha = 0.75f)))
                                Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(accent.copy(alpha = 0.45f)))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("2 Apps Split", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }

                        // Option 2: 4-Window Workspace Grid
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(textColor.copy(alpha = 0.06f))
                                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable {
                                    snapMenuOpen = false
                                    fourWindowGridOpen = true
                                }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(Modifier.fillMaxWidth().height(42.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.75f)))
                                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.45f)))
                                }
                                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.45f)))
                                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.75f)))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("4-Pane Grid", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // 2-App Split Picker Dialog
        if (twoWindowPickerOpen) {
            val leftApp = apps.firstOrNull { it.packageName == leftAppPkg }
            val rightApp = apps.firstOrNull { it.packageName == rightAppPkg }
            var filter by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { twoWindowPickerOpen = false },
                title = { Text("2-Window App Split") },
                text = {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { pickingSlot = 1 },
                                color = if (pickingSlot == 1) accent.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.12f),
                                border = BorderStroke(if (pickingSlot == 1) 2.dp else 1.dp, accent),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Left Window", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    if (leftApp != null) {
                                        Image(leftApp.icon, leftApp.name, Modifier.size(28.dp))
                                        Text(leftApp.name, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    } else {
                                        Text("Tap to pick", fontSize = 11.sp)
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { pickingSlot = 2 },
                                color = if (pickingSlot == 2) accent.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.12f),
                                border = BorderStroke(if (pickingSlot == 2) 2.dp else 1.dp, accent),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Right Window", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    if (rightApp != null) {
                                        Image(rightApp.icon, rightApp.name, Modifier.size(28.dp))
                                        Text(rightApp.name, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    } else {
                                        Text("Tap to pick", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = filter,
                            onValueChange = { filter = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Filter apps for ${if (pickingSlot == 1) "Left" else "Right"} window") }
                        )

                        val filteredApps = apps.filter { it.name.contains(filter, ignoreCase = true) }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 72.dp),
                            modifier = Modifier.fillMaxWidth().height(210.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (pickingSlot == 1) {
                                                leftAppPkg = app.packageName
                                                if (rightAppPkg == null) pickingSlot = 2
                                            } else {
                                                rightAppPkg = app.packageName
                                                if (leftAppPkg == null) pickingSlot = 1
                                            }
                                        }
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(app.icon, app.name, Modifier.size(34.dp))
                                    Text(app.name, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = leftAppPkg != null && rightAppPkg != null,
                        onClick = {
                            val l = leftAppPkg
                            val r = rightAppPkg
                            twoWindowPickerOpen = false
                            if (l != null && r != null) {
                                launchTwoAppsSplitScreen(context, l, r)
                            }
                        }
                    ) {
                        Text("Launch Split")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { twoWindowPickerOpen = false }) { Text("Cancel") }
                }
            )
        }

        // 4-Window Interactive Workspace Grid
        if (fourWindowGridOpen) {
            FourPaneWorkspaceOverlay(
                context = context,
                prefs = prefs,
                panelColor = panelColor,
                textColor = textColor,
                accent = accent,
                onClose = { fourWindowGridOpen = false }
            )
        }
    }
}

@Composable
private fun FourPaneWorkspaceOverlay(
    context: Context,
    prefs: SharedPreferences,
    panelColor: Color,
    textColor: Color,
    accent: Color,
    onClose: () -> Unit
) {
    var pane1 by remember { mutableStateOf(SnapPaneTool.SEARCH) }
    var pane2 by remember { mutableStateOf(SnapPaneTool.NOTES) }
    var pane3 by remember { mutableStateOf(SnapPaneTool.CALCULATOR) }
    var pane4 by remember { mutableStateOf(SnapPaneTool.TIMER) }

    Surface(
        modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
        color = Color.Black.copy(alpha = 0.45f)
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("4-Window Workspace", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Exit Grid", fontSize = 12.sp)
                }
            }

            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkspacePaneCard(Modifier.weight(1f).fillMaxHeight(), pane1, { pane1 = it }, context, prefs, panelColor, textColor, accent)
                WorkspacePaneCard(Modifier.weight(1f).fillMaxHeight(), pane2, { pane2 = it }, context, prefs, panelColor, textColor, accent)
            }
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkspacePaneCard(Modifier.weight(1f).fillMaxHeight(), pane3, { pane3 = it }, context, prefs, panelColor, textColor, accent)
                WorkspacePaneCard(Modifier.weight(1f).fillMaxHeight(), pane4, { pane4 = it }, context, prefs, panelColor, textColor, accent)
            }
        }
    }
}

@Composable
private fun WorkspacePaneCard(
    modifier: Modifier,
    tool: SnapPaneTool,
    onSelectTool: (SnapPaneTool) -> Unit,
    context: Context,
    prefs: SharedPreferences,
    panelColor: Color,
    textColor: Color,
    accent: Color
) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = panelColor.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shadowElevation = 6.dp
    ) {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .clickable { menuOpen = true }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tool.label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        SnapPaneTool.entries.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text(entry.label) },
                                onClick = {
                                    onSelectTool(entry)
                                    menuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = textColor.copy(alpha = 0.15f))
            Spacer(Modifier.height(6.dp))

            when (tool) {
                SnapPaneTool.SEARCH -> {
                    var q by remember { mutableStateOf("") }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = q,
                            onValueChange = { q = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Search Google...", fontSize = 11.sp) }
                        )
                        Button(
                            onClick = {
                                if (q.isNotBlank()) {
                                    val url = "https://www.google.com/search?q=" + URLEncoder.encode(q.trim(), "UTF-8")
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "No browser found", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Text("Open Search", fontSize = 11.sp)
                        }
                    }
                }

                SnapPaneTool.NOTES -> {
                    var note by remember { mutableStateOf(prefs.getString("note", "") ?: "") }
                    OutlinedTextField(
                        value = note,
                        onValueChange = {
                            note = it
                            prefs.edit().putString("note", it).apply()
                        },
                        modifier = Modifier.fillMaxSize(),
                        placeholder = { Text("Quick notes...", fontSize = 11.sp) }
                    )
                }

                SnapPaneTool.CALCULATOR -> {
                    var expr by remember { mutableStateOf("") }
                    var ans by remember { mutableStateOf("0") }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ans, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                        OutlinedTextField(
                            value = expr,
                            onValueChange = {
                                expr = it
                                ans = evalSimpleMath(it)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("e.g. 24*15+10", fontSize = 11.sp) }
                        )
                    }
                }

                SnapPaneTool.CALENDAR -> {
                    val today = remember { SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault()).format(Date()) }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(today, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }

                SnapPaneTool.TIMER -> {
                    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
                    var running by remember { mutableStateOf(false) }
                    LaunchedEffect(running) {
                        while (running && secondsLeft > 0) {
                            kotlinx.coroutines.delay(1000L)
                            secondsLeft--
                        }
                        if (secondsLeft == 0) running = false
                    }
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val m = secondsLeft / 60
                        val s = secondsLeft % 60
                        Text(String.format(Locale.getDefault(), "%02d:%02d", m, s), color = textColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                                Text(if (running) "Pause" else "Start", fontSize = 11.sp)
                            }
                            OutlinedButton(onClick = { running = false; secondsLeft = 25 * 60 }) {
                                Text("Reset", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun evalSimpleMath(input: String): String {
    val clean = input.replace(" ", "")
    if (clean.isEmpty()) return "0"
    return try {
        val tokens = Regex("(?<=[+\-*/])|(?=[+\-*/])").split(clean).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return "0"
        var acc = tokens[0].toDouble()
        var i = 1
        while (i + 1 < tokens.size) {
            val op = tokens[i]
            val num = tokens[i + 1].toDouble()
            acc = when (op) {
                "+" -> acc + num
                "-" -> acc - num
                "*" -> acc * num
                "/" -> if (num == 0.0) return "Error" else acc / num
                else -> return "..."
            }
            i += 2
        }
        acc.toString().removeSuffix(".0")
    } catch (_: Exception) {
        "..."
    }
}
