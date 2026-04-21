package com.example.smarthouse.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

fun getDeviceIcon(deviceType: String): ImageVector {
    return when (deviceType) {
        "Лампа" -> Icons.Default.Lightbulb
        "Кондиционер" -> Icons.Default.AcUnit
        "Телевизор" -> Icons.Default.Tv
        "Обогреватель" -> Icons.Default.Whatshot
        "Вентилятор" -> Icons.Default.Air
        "Шторы" -> Icons.Default.Curtains
        "Розетка" -> Icons.Default.Power
        "Дверь" -> Icons.Default.DoorFront
        else -> Icons.Default.DeviceHub
    }
}