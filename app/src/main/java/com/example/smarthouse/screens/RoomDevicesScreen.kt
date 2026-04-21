package com.example.smarthouse.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.components.DeviceCard
import com.example.smarthouse.components.NetworkErrorDialog
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.Device
import com.example.smarthouse.theme.AppPrimaryBlue
import com.example.smarthouse.utils.NetworkUtils
import kotlinx.coroutines.launch

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun RoomDevicesScreen(navController: NavController, roomId: Int) {
    val context = LocalContext.current
    var roomName by remember { mutableStateOf("Комната") }
    var devices by remember { mutableStateOf(listOf<Device>()) }
    var isLoading by remember { mutableStateOf(true) }
    var showNetworkError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun loadData() {
        scope.launch {
            isLoading = true

            if (!NetworkUtils.isNetworkAvailable(context)) {
                showNetworkError = true
                devices = AppData.allDevices.filter { it.roomId == roomId }
                isLoading = false
                return@launch
            }

            try {
                val rooms = AppData.roomsRepository.getRooms(1)
                roomName = rooms.find { it.id == roomId }?.name ?: "Комната"
                devices = AppData.devicesRepository.getDevices(roomId)
            } catch (e: Exception) {
                devices = AppData.allDevices.filter { it.roomId == roomId }
            }
            isLoading = false
        }
    }

    LaunchedEffect(roomId) {
        loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        IconButton(onClick = { navController.navigateUp() }) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = roomName,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading && !showNetworkError) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (devices.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("В этой комнате нет устройств")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(devices) { device ->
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
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("add_device") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AppPrimaryBlue),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Добавить устройство", color = Color.White)
        }
    }

    if (showNetworkError) {
        NetworkErrorDialog(
            onDismiss = { showNetworkError = false },
            onRetry = { loadData() }
        )
    }
}