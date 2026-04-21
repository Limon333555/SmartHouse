package com.example.smarthouse.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class RoomIcon(
    val typeId: Int,
    val name: String,
    val icon: ImageVector
)

val roomIcons = listOf(
    RoomIcon(1, "Гостиная", Icons.Default.Living),
    RoomIcon(2, "Кухня", Icons.Default.Kitchen),
    RoomIcon(3, "Ванная", Icons.Default.Bathroom),
    RoomIcon(4, "Кабинет", Icons.Default.Computer),
    RoomIcon(5, "Спальня", Icons.Default.Bed),
    RoomIcon(6, "Детская", Icons.Default.ChildCare),
    RoomIcon(7, "Прихожая", Icons.Default.DoorFront),
    RoomIcon(8, "Коридор", Icons.Default.Router),
    RoomIcon(9, "Балкон", Icons.Default.Deck),
    RoomIcon(10, "Гараж", Icons.Default.Garage)
)
fun getRoomIcon(typeName: String): ImageVector {
    return when (typeName) {
        "Гостиная" -> Icons.Default.Living
        "Кухня" -> Icons.Default.Kitchen
        "Спальня" -> Icons.Default.Bed
        "Ванная" -> Icons.Default.Bathroom
        "Кабинет" -> Icons.Default.Computer
        "Детская" -> Icons.Default.ChildCare
        "Прихожая" -> Icons.Default.DoorFront
        "Коридор" -> Icons.Default.Router
        "Балкон" -> Icons.Default.Deck
        "Гараж" -> Icons.Default.Garage
        else -> Icons.Default.Home
    }
}