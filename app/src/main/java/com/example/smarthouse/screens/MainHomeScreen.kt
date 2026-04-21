package com.example.smarthouse.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.components.DeviceCard
import com.example.smarthouse.components.NetworkErrorDialog
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.Device
import com.example.smarthouse.data.Room
import com.example.smarthouse.data.SupabaseClient
import com.example.smarthouse.theme.AppPrimaryBlue
import com.example.smarthouse.utils.NetworkUtils
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun MainHomeScreen(navController: NavController) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Комнаты", "Устройства", "Пользователи")
    var isLoading by remember { mutableStateOf(true) }
    var showNetworkError by remember { mutableStateOf(false) }
    var rooms by remember { mutableStateOf(listOf<Room>()) }
    var devices by remember { mutableStateOf(listOf<Device>()) }
    var userAddress by remember { mutableStateOf("") }
    var refreshTrigger by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    val cachedRooms = remember { AppData.allRooms.toList() }
    val cachedDevices = remember { AppData.allDevices.toList() }

    fun loadAddress() {
        scope.launch {
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            if (userId != null) {
                val addressData = AppData.addressRepository.getAddressByUserId(userId)
                if (addressData != null) {
                    userAddress = addressData["full_address"] ?: ""
                    AppData.currentUser.address = userAddress
                } else {
                    userAddress = ""
                }
            }
        }
    }

    fun loadData() {
        scope.launch {
            isLoading = true
            if (!NetworkUtils.isNetworkAvailable(context)) {
                showNetworkError = true
                rooms = cachedRooms
                devices = cachedDevices
                isLoading = false
                return@launch
            }

            loadAddress()

            try {
                val loadedRooms = AppData.roomsRepository.getRooms(1)
                rooms = if (loadedRooms.isEmpty()) {
                    listOf(
                        Room(1, "Гостиная", 1, "Гостиная", "living_room"),
                        Room(2, "Кухня", 2, "Кухня", "kitchen"),
                        Room(3, "Спальня", 5, "Спальня", "bedroom")
                    )
                } else {
                    loadedRooms
                }
                AppData.allRooms.clear()
                AppData.allRooms.addAll(rooms)

                val allDevices = mutableListOf<Device>()
                for (room in rooms) {
                    val roomDevices = AppData.devicesRepository.getDevices(room.id)
                    allDevices.addAll(roomDevices)
                }
                devices = allDevices
                AppData.allDevices.clear()
                AppData.allDevices.addAll(devices)
            } catch (e: Exception) {
                rooms = cachedRooms
                devices = cachedDevices
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    LaunchedEffect(refreshTrigger) {
        loadAddress()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Black,
            contentColor = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Мой дом",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = if (userAddress.isNotEmpty()) userAddress else "Адрес не добавлен",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                IconButton(onClick = {
                    navController.navigate("profile")
                    refreshTrigger++
                }) {
                    Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = Color.White)
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = AppPrimaryBlue
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) AppPrimaryBlue else Color.Gray
                        )
                    }
                )
            }
        }

        if (isLoading && !showNetworkError) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when (selectedTab) {
                0 -> RoomsTab(rooms, navController)
                1 -> DevicesTab(devices, navController, scope)
                2 -> UsersTab(navController)
            }
        }
    }

    if (showNetworkError) {
        NetworkErrorDialog(
            onDismiss = { showNetworkError = false },
            onRetry = { loadData() }
        )
    }
}

@Composable
fun RoomsTab(rooms: List<Room>, navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rooms) { room ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = AppPrimaryBlue,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { navController.navigate("room_devices/${room.id}") },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = AppPrimaryBlue,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = room.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = AppPrimaryBlue
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { navController.navigate("add_room") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = AppPrimaryBlue
        ) {
            Icon(Icons.Default.Add, contentDescription = "Добавить комнату", tint = Color.White)
        }
    }
}

@Composable
fun DevicesTab(devices: List<Device>, navController: NavController, scope: kotlinx.coroutines.CoroutineScope) {
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(devices, key = { it.id }) { device ->
                DeviceCard(
                    device = device,
                    onToggle = { newState ->
                        scope.launch {
                            if (NetworkUtils.isNetworkAvailable(context)) {
                                AppData.devicesRepository.updateDeviceState(device.id, newState)
                            }
                            val index = AppData.allDevices.indexOfFirst { it.id == device.id }
                            if (index != -1) {
                                AppData.allDevices[index] = device.copy(isActive = newState)
                            }
                        }
                    },
                    onClick = {
                        navController.navigate("device_detail/${device.id}")
                    }
                )
            }
        }
        FloatingActionButton(
            onClick = { navController.navigate("add_device") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = AppPrimaryBlue
        ) {
            Icon(Icons.Default.Add, contentDescription = "Добавить устройство", tint = Color.White)
        }
    }
}

@Composable
fun UsersTab(navController: NavController) {
    var houseUsers by remember { mutableStateOf(listOf<Map<String, String>>()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isLoading = true
        val users = AppData.houseUserRepository.getHouseUsers()
        houseUsers = users
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (houseUsers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет пользователей в доме")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(houseUsers) { user ->
                    val userName = user["username"] ?: user["email"] ?: ""
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = AppPrimaryBlue,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { navController.navigate("users") },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = MaterialTheme.shapes.small,
                                    color = AppPrimaryBlue.copy(alpha = 0.2f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            userName.take(1).uppercase(),
                                            color = AppPrimaryBlue,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = userName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AppPrimaryBlue
                                )
                            }
                            Icon(Icons.Default.Settings, contentDescription = null, tint = AppPrimaryBlue)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { navController.navigate("users") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = AppPrimaryBlue
        ) {
            Icon(Icons.Default.Add, contentDescription = "Добавить пользователя", tint = Color.White)
        }
    }
}