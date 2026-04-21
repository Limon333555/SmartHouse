package com.example.smarthouse.data

import androidx.compose.runtime.mutableStateListOf
import com.example.smarthouse.screens.UserProfile

object AppData {
    val allDevices = mutableStateListOf<Device>()
    val allRooms = mutableStateListOf<Room>()
    val houseUsers = mutableStateListOf<String>()
    var currentUser = UserProfile()

    val authRepository: AuthRepository by lazy { AuthRepository() }
    val roomsRepository: RoomsRepository by lazy { RoomsRepository() }
    val devicesRepository: DevicesRepository by lazy { DevicesRepository() }
    val addressRepository = AddressRepository()
    val userRepository = UserRepository()           // ← Добавить
    val houseUserRepository = HouseUserRepository()
}