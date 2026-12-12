package com.krypton.smartremote

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF090A0D)
private val Panel = Color(0xFF17191F)
private val Gold = Color(0xFFD6AE55)
private val White = Color(0xFFF4F1E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Black, surface = Panel, primary = Gold,
                onPrimary = Black, onBackground = White, onSurface = White
            )) {
                RemoteScreen { label ->
                    Toast.makeText(this, "$label: TV protocol integration is not enabled yet", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
fun RemoteScreen(onAction: (String) -> Unit) {
    var ip by remember { mutableStateOf("192.168.1.197") }
    var connected by remember { mutableStateOf(false) }
    var showNumbers by remember { mutableStateOf(true) }
    Surface(Modifier.fillMaxSize(), color = Black) {
        Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("KRYPTON", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("SMART REMOTE", color = White.copy(alpha = .65f), fontSize = 11.sp)
                }
                Text(if (connected) "● CONNECTED" else "● NOT CONNECTED", color = if (connected) Gold else Color.LightGray, fontSize = 11.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = ip, onValueChange = { ip = it }, label = { Text("TV IP address") }, singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Button(onClick = { connected = false; onAction("Pairing is not implemented") }) { Text("PAIR") }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RemoteButton("POWER", Modifier.weight(1f)) { onAction("Power") }
                RemoteButton("MUTE", Modifier.weight(1f)) { onAction("Mute") }
                RemoteButton("SOURCE", Modifier.weight(1f)) { onAction("Source") }
            }
            Spacer(Modifier.height(18.dp))
            Text("NAVIGATION", color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            RemoteButton("▲", Modifier.width(88.dp)) { onAction("Up") }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RemoteButton("◀", Modifier.width(88.dp)) { onAction("Left") }
                RemoteButton("OK", Modifier.size(88.dp)) { onAction("OK") }
                RemoteButton("▶", Modifier.width(88.dp)) { onAction("Right") }
            }
            RemoteButton("▼", Modifier.width(88.dp)) { onAction("Down") }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RemoteButton("HOME", Modifier.weight(1f)) { onAction("Home") }
                RemoteButton("BACK", Modifier.weight(1f)) { onAction("Back") }
                RemoteButton("MENU", Modifier.weight(1f)) { onAction("Menu") }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("NUMBER KEYPAD", color = Gold, fontWeight = FontWeight.Bold)
                TextButton(onClick = { showNumbers = !showNumbers }) { Text(if (showNumbers) "HIDE" else "SHOW") }
            }
            if (showNumbers) {
                for (row in listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("−","0","ENTER"))) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { key -> RemoteButton(key, Modifier.weight(1f)) { onAction("Key $key") } }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RemoteButton("VOL −", Modifier.weight(1f)) { onAction("Volume down") }
                RemoteButton("VOL +", Modifier.weight(1f)) { onAction("Volume up") }
                RemoteButton("PLAY / PAUSE", Modifier.weight(1f)) { onAction("Play pause") }
            }
            Spacer(Modifier.height(10.dp))
            Text("Buttons are UI-only until Android TV secure pairing and command transport are implemented.", color = Color.LightGray, fontSize = 10.sp)
        }
    }
}

@Composable
private fun RemoteButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier.heightIn(min = 46.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = Gold),
        contentPadding = PaddingValues(8.dp)
    ) { Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}
