package com.krypton.smartremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.krypton.smartremote.PairingStage
import com.krypton.smartremote.data.DiscoveredTv
import com.krypton.smartremote.data.TvSettings

private val NeonBlue = Color(0xFF28A8FF)
private val Panel = Color(0xFF0B1422)

@Composable
fun SettingsScreen(
    settings: TvSettings,
    canCancel: Boolean,
    scanning: Boolean,
    scanCompleted: Boolean,
    discovered: List<DiscoveredTv>,
    pairing: PairingStage,
    onScan: () -> Unit,
    onPair: (host: String, name: String) -> Unit,
    onSubmitCode: (String) -> Unit,
    onCancelPairing: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var host by remember(settings.host) { mutableStateOf(settings.host) }
    var name by remember(settings.name) { mutableStateOf(settings.name) }
    var code by remember { mutableStateOf("") }
    var showManualIp by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (settings.host.isBlank()) onScan() }

    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFF050A12))
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text("KRYPTON", color = NeonBlue, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(if (pairing == PairingStage.Idle) "ADD DEVICE" else "SECURE PAIRING",
            color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
        Text(if (pairing == PairingStage.Idle) "Connect your TV to unlock the remote experience."
            else "Complete the one-time verification shown on your TV.",
            color = Color(0xFF91A4BA), style = MaterialTheme.typography.bodyMedium)

        if (pairing == PairingStage.AwaitingCode || pairing == PairingStage.Completing) {
            PairingCodeStep(code, { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(6) },
                pairing == PairingStage.Completing, { onSubmitCode(code) }, { code = ""; onCancelPairing() })
            return@Column
        }

        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Panel)
                .border(1.dp, Color(0xFF17324D), RoundedCornerShape(24.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF102A43)),
                    contentAlignment = Alignment.Center) {
                    androidx.compose.material3.Icon(Icons.Rounded.Wifi, null, tint = NeonBlue)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("NEARBY DEVICES", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Phone and TV must use the same Wi-Fi", color = Color(0xFF91A4BA), style = MaterialTheme.typography.labelSmall)
                }
            }
            PillButton(if (scanning) "SCANNING YOUR NETWORK…" else "SCAN FOR DEVICES",
                { if (!scanning) onScan() }, Modifier.fillMaxWidth(), NeonBlue, Color(0xFF03101D))
            if (scanning) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = NeonBlue, strokeWidth = 2.dp)
                    Text("Searching for Android / Google TV devices…", color = Color(0xFF91A4BA), style = MaterialTheme.typography.labelSmall)
                }
            }
            if (discovered.isNotEmpty()) {
                Text("FOUND " + discovered.size + " DEVICE" + if (discovered.size == 1) "" else "S",
                    color = NeonBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                discovered.forEach { tv ->
                    DeviceCard(tv, host == tv.host) { host = tv.host; name = tv.label }
                }
                PillButton(if (pairing == PairingStage.Requesting) "CONNECTING…" else "CONNECT SELECTED TV",
                    { if (host.isNotBlank() && pairing == PairingStage.Idle) onPair(host, name) },
                    Modifier.fillMaxWidth(), Color(0xFF123B60), Color.White)
            } else if (scanCompleted && !scanning) {
                Text("No compatible TV found. Check the Wi-Fi connection and try again.",
                    color = Color(0xFFFFB86B), style = MaterialTheme.typography.bodySmall)
            }
        }

        Text("FIRST-TIME SECURITY", color = Color(0xFF91A4BA), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Text("Your TV may show a one-time pairing code. KRYPTON saves the secure pairing on this phone, so you normally won't need the code again.",
            color = Color(0xFF91A4BA), style = MaterialTheme.typography.bodySmall)

        Text(if (showManualIp) "HIDE MANUAL IP" else "CAN'T FIND YOUR TV?  •  MANUAL IP",
            color = NeonBlue, style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.clickable { showManualIp = !showManualIp })
        if (showManualIp) {
            OutlinedTextField(host, { host = it }, label = { Text("TV IP address") },
                placeholder = { Text("192.168.1.50") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), modifier = Modifier.fillMaxWidth())
            PillButton("PAIR USING IP", { if (host.isNotBlank()) onPair(host, name.ifBlank { "Android / Google TV" }) },
                Modifier.fillMaxWidth(), Color(0xFF123B60), Color.White)
        }
        if (canCancel) PillButton("BACK TO REMOTE", onCancel, Modifier.fillMaxWidth())
    }
}

@Composable
private fun DeviceCard(tv: DiscoveredTv, selected: Boolean, onClick: () -> Unit) {
    val borderColor = if (selected) NeonBlue else Color(0xFF1A2B40)
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF101E30))
            .border(1.dp, borderColor, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF142E49)),
            contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(Icons.Rounded.Tv, null, tint = NeonBlue)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(tv.label, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(tv.host, color = Color(0xFF91A4BA), style = MaterialTheme.typography.labelSmall)
        }
        Text(if (selected) "SELECTED" else "SELECT",
            color = if (selected) NeonBlue else Color(0xFF91A4BA),
            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PairingCodeStep(code: String, onCodeChange: (String) -> Unit, submitting: Boolean,
    onSubmit: () -> Unit, onCancel: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Panel)
            .border(1.dp, Color(0xFF17324D), RoundedCornerShape(24.dp)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("TV VERIFICATION", color = NeonBlue, fontWeight = FontWeight.Bold)
        Text("Enter the code currently displayed on your TV. This is only needed for the first secure pairing.",
            color = Color(0xFFB3C2D3))
        OutlinedTextField(code, onCodeChange, label = { Text("Pairing code") }, placeholder = { Text("A1B2C3") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii,
                capitalization = KeyboardCapitalization.Characters), modifier = Modifier.fillMaxWidth())
        PillButton(if (submitting) "SECURING CONNECTION…" else "VERIFY & CONNECT",
            { if (!submitting && code.length == 6) onSubmit() }, Modifier.fillMaxWidth(), NeonBlue, Color(0xFF03101D))
        PillButton("CANCEL", onCancel, Modifier.fillMaxWidth())
    }
}
