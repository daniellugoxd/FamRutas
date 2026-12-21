package com.aistudio.famruta.mvlzq.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.famruta.mvlzq.data.ChatMessage
import com.aistudio.famruta.mvlzq.data.MemberLocation
import com.aistudio.famruta.mvlzq.ui.theme.AppThemeMode
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun StatusPill(isOnline: Boolean, vpnActive: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            )
            Text(
                text = if (isOnline) "En linea" else "Offline",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (vpnActive) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "VPN activa",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun MapScreen(
    members: List<MemberLocation>,
    isOnline: Boolean,
    vpnActive: Boolean,
    onSosClick: () -> Unit
) {
    val startPos = members.firstOrNull()?.let { LatLng(it.lat, it.lng) } ?: LatLng(6.265, -75.335)
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startPos, 13f)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(modifier = Modifier.fillMaxSize(), cameraPositionState = cameraState) {
            members.forEach { m ->
                Marker(
                    state = MarkerState(position = LatLng(m.lat, m.lng)),
                    title = "${m.name} (${m.batteryPct}%)",
                    snippet = "${m.speedKmh.toInt()} km/h"
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("FamRuta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            StatusPill(isOnline, vpnActive)
        }
        Button(
            onClick = onSosClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = CircleShape,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 84.dp, end = 16.dp).size(56.dp),
            contentPadding = PaddingValues(0.dp)
        ) { Text("SOS", fontWeight = FontWeight.Bold, color = Color.White) }
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = 260.dp),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
        ) {
            LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(members, key = { it.userId }) { m ->
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${m.name} • ${m.speedKmh.toInt()} km/h")
                            Text("${m.batteryPct}%", color = if (m.batteryPct <= 20) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(messages: List<ChatMessage>, onSend: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(16.dp)) {
        Text("Chat familiar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { msg ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(msg.senderName, fontWeight = FontWeight.Bold)
                        Text(msg.text)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), singleLine = true)
            FilledIconButton(onClick = { if (draft.isNotBlank()) { onSend(draft.trim()); draft = "" } }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
            }
        }
    }
}

@Composable
fun GroupsScreen(groupName: String, inviteCode: String, memberCount: Int, onCreateOrJoin: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Grupos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(16.dp)) {
                Text(groupName, fontWeight = FontWeight.Bold)
                Text("Codigo: $inviteCode • $memberCount miembros")
            }
        }
        Button(onClick = onCreateOrJoin, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.GroupAdd, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Crear o unirse con codigo")
        }
    }
}

@Composable
fun SettingsScreen(
    currentTheme: AppThemeMode,
    gpsIntervalSec: Int,
    autoVpn: Boolean,
    onThemeChange: (AppThemeMode) -> Unit,
    onGpsIntervalChange: (Int) -> Unit,
    onAutoVpnChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Ajustes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(selected = mode == currentTheme, onClick = { onThemeChange(mode) }, label = { Text(mode.name) })
            }
        }
        Text("GPS cada $gpsIntervalSec s")
        Slider(value = gpsIntervalSec.toFloat(), onValueChange = { onGpsIntervalChange(it.toInt().coerceIn(10, 120)) }, valueRange = 10f..120f)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("VPN automatica / Offline")
            Switch(checked = autoVpn, onCheckedChange = onAutoVpnChange)
        }
    }
}
