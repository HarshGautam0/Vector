package com.lava.desktop

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLEncoder

data class ExtraAppItem(val name: String, val packageName: String, val icon: ImageBitmap)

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
fun BoxScope.WindowsSnapOverlay(
    context: Context,
    apps: List<ExtraAppItem>,
    panelColor: Color,
    textColor: Color,
    accent: Color
) {
    var pickerOpen by remember { mutableStateOf(false) }
    // 0 = Off, 2 = 2-Window Split, 4 = 4-Window Grid
    var gridMode by remember { mutableIntStateOf(0) }
    var paneTools by remember { mutableStateOf(listOf("Web Search", "Notes", "Calculator", "Quick Apps")) }

    // Top-Right Windows Snap Button
    Surface(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(14.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                if (gridMode != 0) gridMode = 0 else pickerOpen = !pickerOpen
            },
        color = if (gridMode != 0) accent else panelColor.copy(alpha = 0.90f),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 6.dp
    ) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (gridMode != 0) Icons.Default.Close else Icons.Default.GridView,
                contentDescription = "Snap Layout",
                tint = if (gridMode != 0) Color.White else accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = if (gridMode != 0) "Exit Grid" else "Snap",
                color = if (gridMode != 0) Color.White else textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    // Windows 11-Style Layout Chooser Popup
    if (pickerOpen) {
        AlertDialog(
            onDismissRequest = { pickerOpen = false },
            title = { Text("Choose Snap Layout") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    // 2-Window Diagram
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(2.dp, accent, RoundedCornerShape(12.dp))
                            .clickable { pickerOpen = false; gridMode = 2 }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(Modifier.height(48.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.weight(1f).fillMaxHeight().background(accent.copy(alpha = 0.3f), RoundedCornerShape(4.dp)))
                            Box(Modifier.weight(1f).fillMaxHeight().background(accent.copy(alpha = 0.3f), RoundedCornerShape(4.dp)))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("2 Windows", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // 4-Window Diagram
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(2.dp, accent, RoundedCornerShape(12.dp))
                            .clickable { pickerOpen = false; gridMode = 4 }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(Modifier.height(48.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.weight(1f).fillMaxHeight().background(accent.copy(alpha = 0.3f), RoundedCornerShape(4.dp)))
                                Box(Modifier.weight(1f).fillMaxHeight().background(accent.copy(alpha = 0.3f), RoundedCornerShape(4.dp)))
                            }
                            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.weight(1f).fillMaxHeight().background(accent.copy(alpha = 0.3f), RoundedCornerShape(4.dp)))
                                Box(Modifier.weight(1f).fillMaxHeight().background(accent.copy(alpha = 0.3f), RoundedCornerShape(4.dp)))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("4 Windows", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerOpen = false }) { Text("Cancel") }
            }
        )
    }

    // Active 2-Window or 4-Window Multi-Pane Workspace
    if (gridMode == 2 || gridMode == 4) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 76.dp, start = 10.dp, end = 10.dp),
            color = Color.Transparent
        ) {
            if (gridMode == 2) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorkspacePane(0, paneTools[0], { newTool -> paneTools = paneTools.toMutableList().also { it[0] = newTool } }, context, apps, panelColor, textColor, accent, Modifier.weight(1f).fillMaxHeight())
                    WorkspacePane(1, paneTools[1], { newTool -> paneTools = paneTools.toMutableList().also { it[1] = newTool } }, context, apps, panelColor, textColor, accent, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WorkspacePane(0, paneTools[0], { newTool -> paneTools = paneTools.toMutableList().also { it[0] = newTool } }, context, apps, panelColor, textColor, accent, Modifier.weight(1f).fillMaxHeight())
                        WorkspacePane(1, paneTools[1], { newTool -> paneTools = paneTools.toMutableList().also { it[1] = newTool } }, context, apps, panelColor, textColor, accent, Modifier.weight(1f).fillMaxHeight())
                    }
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WorkspacePane(2, paneTools[2], { newTool -> paneTools = paneTools.toMutableList().also { it[2] = newTool } }, context, apps, panelColor, textColor, accent, Modifier.weight(1f).fillMaxHeight())
                        WorkspacePane(3, paneTools[3], { newTool -> paneTools = paneTools.toMutableList().also { it[3] = newTool } }, context, apps, panelColor, textColor, accent, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspacePane(
    index: Int,
    selectedTool: String,
    onSelectTool: (String) -> Unit,
    context: Context,
    apps: List<ExtraAppItem>,
    panelColor: Color,
    textColor: Color,
    accent: Color,
    modifier: Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val tools = listOf("Web Search", "Notes", "Calculator", "Quick Apps")

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = panelColor.copy(alpha = 0.94f),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, accent.copy(alpha = 0.6f)),
        shadowElevation = 6.dp
    ) {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                    .clickable { menuExpanded = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Window ${index + 1}: $selectedTool", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch tool", tint = textColor, modifier = Modifier.size(18.dp))
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    tools.forEach { tool ->
                        DropdownMenuItem(text = { Text(tool) }, onClick = { menuExpanded = false; onSelectTool(tool) })
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            when (selectedTool) {
                "Notes" -> {
                    var paneNote by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = paneNote,
                        onValueChange = { paneNote = it },
                        modifier = Modifier.fillMaxSize(),
                        placeholder = { Text("Type notes here...", fontSize = 11.sp) }
                    )
                }
                "Calculator" -> {
                    var expr by remember { mutableStateOf("") }
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Text(expr.ifEmpty { "0" }, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                        listOf(listOf("7","8","9","/"), listOf("4","5","6","*"), listOf("1","2","3","-"), listOf("C","0","=","+")).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEach { btn ->
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .background(accent.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .clickable {
                                                when (btn) {
                                                    "C" -> expr = ""
                                                    "=" -> expr = evalSimpleMath(expr)
                                                    else -> expr += btn
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(btn, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                "Quick Apps" -> {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        apps.take(12).forEach { app ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                                            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            runCatching { context.startActivity(it) }
                                        }
                                    }
                                    .padding(vertical = 4.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.name, color = textColor, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
                else -> {
                    var query by remember { mutableStateOf("") }
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Search Google...", fontSize = 11.sp) }
                        )
                        Button(
                            onClick = {
                                if (query.isNotBlank()) {
                                    val url = "https://google.com" + URLEncoder.encode(query.trim(), "UTF-8")
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Text("Search", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun evalSimpleMath(input: String): String {
    return try {
        val clean = input.replace(" ", "")
        val ops = listOf("+", "-", "*", "/")
        val op = ops.firstOrNull { clean.indexOf(it) > 0 } ?: return clean
        val idx = clean.indexOf(op)
        val a = clean.substring(0, idx).toDouble()
        val b = clean.substring(idx + 1).toDouble()
        val res = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else return "Error"
            else -> return clean
        }
        res.toString().removeSuffix(".0")
    } catch (_: Exception) {
        "Error"
    }
}
