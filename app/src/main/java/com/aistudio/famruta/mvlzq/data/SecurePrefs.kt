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
