#!/data/data/com.termux/files/usr/bin/bash
set -e

PKG_DIR="app/src/main/java/com/aistudio/famruta/mvlzq"

cat << 'EOF' > "$PKG_DIR/ui/theme/Theme.kt"
package com.aistudio.famruta.mvlzq.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode {
    OSCURO_CIAN,
    CLARO,
    AMOLED,
    CIAN
}

object FamRutaColors {
    val CarbonBg = Color(0xFF0D151D)
    val CardSurface = Color(0xFF13202C)
    val CyanPrimary = Color(0xFF00E5C3)
    val AlertRed = Color(0xFFFF5A5F)
    val AmoledBg = Color(0xFF000000)
}

private val OscuroCianScheme = darkColorScheme(
    primary = FamRutaColors.CyanPrimary,
    background = FamRutaColors.CarbonBg,
    surface = FamRutaColors.CardSurface,
    error = FamRutaColors.AlertRed,
    onPrimary = Color(0xFF00201B),
    onBackground = Color(0xFFEAF6F5),
    onSurface = Color(0xFFEAF6F5)
)

private val AmoledScheme = darkColorScheme(
    primary = FamRutaColors.CyanPrimary,
    background = FamRutaColors.AmoledBg,
    surface = Color(0xFF0B1218),
    error = FamRutaColors.AlertRed,
    onPrimary = Color(0xFF00201B),
    onBackground = Color(0xFFFFFFFF),
    onSurface = Color(0xFFEAF6F5)
)

private val CianScheme = darkColorScheme(
    primary = Color(0xFF5CF6E2),
    background = Color(0xFF082229),
    surface = Color(0xFF0E333D),
    error = FamRutaColors.AlertRed,
    onPrimary = Color(0xFF002226),
    onBackground = Color(0xFFE6FFFC),
    onSurface = Color(0xFFE6FFFC)
)

private val ClaroScheme = lightColorScheme(
    primary = Color(0xFF00897B),
    background = Color(0xFFF3F8F8),
    surface = Color(0xFFFFFFFF),
    error = FamRutaColors.AlertRed,
    onPrimary = Color.White,
    onBackground = Color(0xFF0D151D),
    onSurface = Color(0xFF0D151D)
)

@Composable
fun FamRutaTheme(
    mode: AppThemeMode = AppThemeMode.OSCURO_CIAN,
    content: @Composable () -> Unit
) {
    val scheme: ColorScheme = when (mode) {
        AppThemeMode.OSCURO_CIAN -> OscuroCianScheme
        AppThemeMode.CLARO -> ClaroScheme
        AppThemeMode.AMOLED -> AmoledScheme
        AppThemeMode.CIAN -> CianScheme
    }

    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
EOF

cat << 'EOF' > "$PKG_DIR/data/Models.kt"
package com.aistudio.famruta.mvlzq.data

data class MemberLocation(
    val userId: String = "",
    val name: String = "",
    val photoUrl: String = "",
    val ringColorHex: String = "#00E5C3",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val speedKmh: Float = 0f,
    val batteryPct: Int = 100,
    val isCharging: Boolean = false,
    val statusText: String = "En línea",
    val updatedAt: Long = 0L
)

data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val type: String = "text", // "text" | "location"
    val lat: Double? = null,
    val lng: Double? = null,
    val timestamp: Long = 0L
)
EOF

cat << 'EOF' > "$PKG_DIR/data/SecurePrefs.kt"
package com.aistudio.famruta.mvlzq.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurePrefs(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "famruta_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun setAutoVpnEnabled(enabled: Boolean) = prefs.edit().putBoolean("auto_vpn", enabled).apply()
    fun isAutoVpnEnabled(): Boolean = prefs.getBoolean("auto_vpn", true)

    fun setGpsIntervalSec(seconds: Int) = prefs.edit().putInt("gps_interval_sec", seconds).apply()
    fun getGpsIntervalSec(): Int = prefs.getInt("gps_interval_sec", 30)

    fun setThemeMode(modeName: String) = prefs.edit().putString("theme_mode", modeName).apply()
    fun getThemeMode(): String = prefs.getString("theme_mode", "OSCURO_CIAN") ?: "OSCURO_CIAN"
}
EOF

cat << 'EOF' > "$PKG_DIR/service/LocationTrackingService.kt"
package com.aistudio.famruta.mvlzq.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LocationTrackingService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        startForeground(CHANNEL_ID, buildNotification())
        startLocationUpdates()
    }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 30_000L)
            .setMinUpdateIntervalMillis(15_000L)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val speedKmh = loc.speed * 3.6f
                val (batteryPct, isCharging) = readBatteryState(this@LocationTrackingService)
                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

                val payload = mapOf(
                    "lat" to loc.latitude,
                    "lng" to loc.longitude,
                    "speedKmh" to speedKmh,
                    "batteryPct" to batteryPct,
                    "isCharging" to isCharging,
                    "updatedAt" to System.currentTimeMillis()
                )

                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .set(payload, com.google.firebase.firestore.SetOptions.merge())
            }
        }

        try {
            fusedClient.requestLocationUpdates(request, locationCallback!!, Looper.getMainLooper())
        } catch (_: SecurityException) {
            stopSelf()
        }
    }

    private fun readBatteryState(context: Context): Pair<Int, Boolean> {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return pct to charging
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID.toString(),
            "Rastreo familiar FamRuta",
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)

        return NotificationCompat.Builder(this, CHANNEL_ID.toString())
            .setContentTitle("FamRuta activo")
            .setContentText("Compartiendo ubicación, velocidad y batería")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        locationCallback?.let { fusedClient.removeLocationUpdates(it) }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = 1042
    }
}
EOF

cat << 'EOF' > "$PKG_DIR/service/FamRutaVpnService.kt"
package com.aistudio.famruta.mvlzq.service

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class FamRutaVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTunnel()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> startTunnel()
        }
        return START_STICKY
    }

    private fun startTunnel() {
        if (vpnInterface != null) return
        // Esqueleto inicial de interfaz: integra aquí tu cliente WireGuard o endpoints del túnel
        vpnInterface = Builder()
            .setSession("FamRuta VPN")
            .addAddress("10.66.0.2", 32)
            .addDnsServer("1.1.1.1")
            .setMtu(1280)
            .establish()
    }

    private fun stopTunnel() {
        vpnInterface?.close()
        vpnInterface = null
    }

    override fun onDestroy() {
        stopTunnel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.aistudio.famruta.mvlzq.VPN_STOP"
    }
}
EOF

echo "Núcleo FamRuta 2.0 creado."
