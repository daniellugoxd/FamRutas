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
