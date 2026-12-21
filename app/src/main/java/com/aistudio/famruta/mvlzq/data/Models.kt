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
