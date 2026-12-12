package com.krypton.smartremote

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF050810)
private val Panel = Color(0xFF0D1626)
private val Panel2 = Color(0xFF111F34)
private val Blue = Color(0xFF168BFF)
private val Cyan = Color(0xFF54D8FF)
private val White = Color(0xFFF3F7FF)
private val Muted = Color(0xFF8293AB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Blue,
                onPrimary = White, onBackground = White, onSurface = White
            )) {
                RemoteScreen { label ->
                    Toast.makeText(this, "$label: TV connection is not implemented yet", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
fun RemoteScreen(onAction: (String) -> Unit) {
    var ip by remember { mutableStateOf("192.168.1.197") }
    var keyboardText by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("REMOTE") }

    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .background(Brush.verticalGradient(listOf(Color(0xFF0A1426), Bg, Bg)))
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("KRYPTON", color = White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("SMART  •  REMOTE CONTROL", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(30.dp)).background(Panel2)
                        .border(1.dp, Blue.copy(alpha = .55f), RoundedCornerShape(30.dp)).padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFFB547)))
                        Spacer(Modifier.width(7.dp))
                        Text("OFFLINE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Blue.copy(alpha = .25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("CONNECT YOUR TV", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = ip, onValueChange = { ip = it }, singleLine = true,
                            label = { Text("TV IP ADDRESS") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(13.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Blue, unfocusedBorderColor = Muted.copy(alpha = .35f),
                                focusedLabelColor = Cyan, cursorColor = Cyan
                            )
                        )
                        Spacer(Modifier.width(9.dp))
                        Button(
                            onClick = { onAction("Pair") },
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue),
                            contentPadding = PaddingValues(horizontal = 17.dp, vertical = 17.dp)
                        ) { Text("PAIR", fontWeight = FontWeight.Black, letterSpacing = 1.sp) }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeTab("REMOTE", selectedTab == "REMOTE", Modifier.weight(1f)) { selectedTab = "REMOTE" }
                ModeTab("TOUCHPAD", selectedTab == "TOUCHPAD", Modifier.weight(1f)) { selectedTab = "TOUCHPAD" }
                ModeTab("APPS", selectedTab == "APPS", Modifier.weight(1f)) { selectedTab = "APPS" }
            }

            Spacer(Modifier.height(20.dp))
            when (selectedTab) {
                "REMOTE" -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("CONTROL CENTER", color = White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("IR / NETWORK", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.height(13.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ActionTile("⏻", "POWER", Modifier.weight(1f), true) { onAction("Power") }
                        ActionTile("◖", "MUTE", Modifier.weight(1f)) { onAction("Mute") }
                        ActionTile("▣", "SOURCE", Modifier.weight(1f)) { onAction("Source") }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text("DIRECTIONAL PAD", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                    Spacer(Modifier.height(12.dp))
                    DPad(onAction)
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SmallControl("⌂", "HOME", Modifier.weight(1f)) { onAction("Home") }
                        SmallControl("‹", "BACK", Modifier.weight(1f)) { onAction("Back") }
                        SmallControl("☰", "MENU", Modifier.weight(1f)) { onAction("Menu") }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VerticalControl("＋", "VOL UP", Modifier.weight(1f)) { onAction("Volume up") }
                        VerticalControl("−", "VOL DOWN", Modifier.weight(1f)) { onAction("Volume down") }
                        VerticalControl("▶Ⅱ", "PLAY", Modifier.weight(1f)) { onAction("Play pause") }
                    }
                    Spacer(Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Blue.copy(alpha = .35f))
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("PHONE KEYBOARD", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Tap the box to open your phone keyboard", color = Muted, fontSize = 10.sp)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = keyboardText,
                                onValueChange = { keyboardText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Type text here…") },
                                singleLine = true,
                                shape = RoundedCornerShape(13.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Blue,
                                    unfocusedBorderColor = Muted.copy(alpha = .35f),
                                    focusedLabelColor = Cyan,
                                    cursorColor = Cyan
                                )
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { onAction("Send text: $keyboardText") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Blue)
                            ) { Text("SEND TO TV", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                        }
                    }
                }
                "TOUCHPAD" -> {
                    Text("TOUCH CONTROL", color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.fillMaxWidth().height(270.dp).clip(RoundedCornerShape(28.dp))
                            .background(Panel).border(1.dp, Blue.copy(alpha = .5f), RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("◎", color = Blue, fontSize = 54.sp)
                            Text("TOUCHPAD", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Swipe to navigate", color = Muted, fontSize = 11.sp)
                            Spacer(Modifier.height(15.dp))
                            Button(onClick = { onAction("Touchpad select") }, colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text("SELECT / OK") }
                        }
                    }
                    Text("Touch gestures will be enabled after TV connection is implemented.", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
                else -> {
                    Text("QUICK LAUNCH", color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    listOf("YouTube", "Netflix", "Prime Video", "Google Play", "Settings", "Assistant").chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { app -> ActionTile("▣", app.uppercase(), Modifier.weight(1f)) { onAction("Launch $app") } }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    Text("App launch requires an active supported TV connection.", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("KRYPTON  /  BUILT FOR YOUR SCREEN", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ModeTab(label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (active) Blue.copy(alpha = .18f) else Panel,
        border = BorderStroke(1.dp, if (active) Blue else Panel2)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = if (active) Cyan else Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .7.sp)
        }
    }
}

@Composable
private fun ActionTile(symbol: String, label: String, modifier: Modifier = Modifier, danger: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(18.dp), color = Panel,
        border = BorderStroke(1.dp, if (danger) Color(0xFF315D88) else Blue.copy(alpha = .24f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(symbol, color = if (danger) Color(0xFFFF667A) else Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
        }
    }
}

@Composable
private fun DPad(onAction: (String) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PadButton("▲", Modifier.size(72.dp)) { onAction("Up") }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PadButton("◀", Modifier.size(72.dp)) { onAction("Left") }
            Surface(
                onClick = { onAction("OK") }, modifier = Modifier.size(82.dp),
                shape = CircleShape, color = Blue,
                border = BorderStroke(2.dp, Cyan.copy(alpha = .7f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("OK", color = White, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }
            PadButton("▶", Modifier.size(72.dp)) { onAction("Right") }
        }
        PadButton("▼", Modifier.size(72.dp)) { onAction("Down") }
    }
}

@Composable
private fun PadButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier,
        shape = CircleShape, color = Panel2,
        border = BorderStroke(1.dp, Blue.copy(alpha = .5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = Cyan, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SmallControl(symbol: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(58.dp), shape = RoundedCornerShape(14.dp), color = Panel) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(symbol, color = Cyan, fontSize = 20.sp)
            Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VerticalControl(symbol: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick, modifier = modifier.height(70.dp), shape = RoundedCornerShape(16.dp),
        color = Panel, border = BorderStroke(1.dp, Blue.copy(alpha = .2f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(symbol, color = Cyan, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

