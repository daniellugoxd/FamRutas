package com.aistudio.famruta.mvlzq

import android.content.Intent
import android.net.VpnService
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.aistudio.famruta.mvlzq.data.ChatMessage
import com.aistudio.famruta.mvlzq.data.MemberLocation
import com.aistudio.famruta.mvlzq.data.SecurePrefs
import com.aistudio.famruta.mvlzq.service.FamRutaVpnService
import com.aistudio.famruta.mvlzq.service.LocationTrackingService
import com.aistudio.famruta.mvlzq.ui.screens.*
import com.aistudio.famruta.mvlzq.ui.theme.AppThemeMode
import com.aistudio.famruta.mvlzq.ui.theme.FamRutaTheme

class MainActivity : ComponentActivity() {
    private lateinit var securePrefs: SecurePrefs
    private var vpnActiveState by mutableStateOf(false)

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            startService(Intent(this, FamRutaVpnService::class.java))
            vpnActiveState = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        securePrefs = SecurePrefs(this)
        val hasLoc = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasLoc) {
            startForegroundService(Intent(this, LocationTrackingService::class.java))
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
        }

        setContent {
            val initialTheme = runCatching { AppThemeMode.valueOf(securePrefs.getThemeMode()) }
                .getOrDefault(AppThemeMode.OSCURO_CIAN)
            var themeMode by remember { mutableStateOf(initialTheme) }
            var gpsInterval by remember { mutableIntStateOf(securePrefs.getGpsIntervalSec()) }
            var autoVpn by remember { mutableStateOf(securePrefs.isAutoVpnEnabled()) }
            var selectedTab by remember { mutableIntStateOf(0) }

            val members = remember {
                listOf(
                    MemberLocation("1", "Papa", "", "#00E5C3", 6.265, -75.335, 45f, 92, true, "En ruta"),
                    MemberLocation("2", "Mama", "", "#00E5C3", 6.271, -75.342, 0f, 84, false, "En casa"),
                    MemberLocation("3", "Sofia", "", "#FF5A5F", 6.258, -75.329, 12f, 18, false, "Bateria baja")
                )
            }
            val messages = remember {
                mutableStateListOf(ChatMessage("m1", "1", "Papa", "Ruta activa.", "text", timestamp = 1L))
            }

            FamRutaTheme(mode = themeMode) {
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Map, null) }, label = { Text("Mapa") })
                            NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.Message, null) }, label = { Text("Chat") })
                            NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.Groups, null) }, label = { Text("Grupos") })
                            NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Ajustes") })
                        }
                    }
                ) { inner ->
                    Box(Modifier.padding(inner)) {
                        when (selectedTab) {
                            0 -> MapScreen(members, true, vpnActiveState) {
                                messages.add(ChatMessage("sos_${System.currentTimeMillis()}", "1", "Papa", "ALERTA SOS", "location"))
                                selectedTab = 1
                            }
                            1 -> ChatScreen(messages) { txt ->
                                messages.add(ChatMessage("msg_${System.currentTimeMillis()}", "1", "Papa", txt))
                            }
                            2 -> GroupsScreen("Familia Lugo", "FAM-8492", members.size) {}
                            3 -> SettingsScreen(themeMode, gpsInterval, autoVpn,
                                onThemeChange = { themeMode = it; securePrefs.setThemeMode(it.name) },
                                onGpsIntervalChange = { gpsInterval = it; securePrefs.setGpsIntervalSec(it) },
                                onAutoVpnChange = { enabled ->
                                    autoVpn = enabled
                                    securePrefs.setAutoVpnEnabled(enabled)
                                    if (enabled) {
                                        val prep = VpnService.prepare(this@MainActivity)
                                        if (prep != null) vpnPermissionLauncher.launch(prep)
                                        else { startService(Intent(this@MainActivity, FamRutaVpnService::class.java)); vpnActiveState = true }
                                    } else {
                                        startService(Intent(this@MainActivity, FamRutaVpnService::class.java).apply { action = FamRutaVpnService.ACTION_STOP })
                                        vpnActiveState = false
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
