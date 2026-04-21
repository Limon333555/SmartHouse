package com.example.smarthouse.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Room(
    val id: Int = 0,
    val name: String = "",
    @SerialName("type_id")
    val typeId: Int = 1,
    @SerialName("type_name")
    val typeName: String = "",
    val icon: String = ""
)

@Serializable
data class Device(
    val id: Int = 0,
    val name: String = "",
    @SerialName("room_id")
    val roomId: Int = 0,
    @SerialName("device_type")
    val deviceType: String = "",
    @SerialName("is_active")
    val isActive: Boolean = false,
    val settings: String = "{}"
)

@Serializable
data class HouseUser(
    val id: Int = 0,
    @SerialName("user_id")
    val userId: String,
    val email: String,
    val username: String = "",
    val role: String = "member"
)