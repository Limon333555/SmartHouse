package com.example.smarthouse.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.components.NetworkErrorDialog
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.Device
import com.example.smarthouse.data.Room
import com.example.smarthouse.theme.AppPrimaryBlue
import com.example.smarthouse.utils.NetworkUtils
import kotlinx.coroutines.launch
import android.util.Log

data class DeviceTypeIcon(
    val name: String,
    val icon: ImageVector
)

val deviceTypesWithIcons = listOf(
    DeviceTypeIcon("Лампа", Icons.Default.Lightbulb),
    DeviceTypeIcon("Кондиционер", Icons.Default.AcUnit),
    DeviceTypeIcon("Телевизор", Icons.Default.Tv),
)

@Composable
fun AddDeviceScreen(navController: NavController) {
    val context = LocalContext.current
    var deviceName by remember { mutableStateOf("") }
    var selectedRoomIndex by remember { mutableStateOf(0) }
    var selectedDeviceTypeIndex by remember { mutableStateOf(0) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showNetworkError by remember { mutableStateOf(false) }
    var rooms by remember { mutableStateOf(listOf<Room>()) }
    var isLoadingRooms by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            if (NetworkUtils.isNetworkAvailable(context)) {
                rooms = AppData.roomsRepository.getRooms(1)
            }
            isLoadingRooms = false
        }
    }

    fun saveDevice() {
        scope.launch {
            if (!NetworkUtils.isNetworkAvailable(context)) {
                showNetworkError = true
                return@launch
            }

            isLoading = true
            val selectedType = deviceTypesWithIcons[selectedDeviceTypeIndex]
            val deviceTypeValue = selectedType.name.trim()
            Log.d("AddDeviceScreen", "Сохраняем устройство типа: '${selectedType.name}'")

            val newDevice = Device(
                id = 0,
                name = deviceName,
                roomId = rooms[selectedRoomIndex].id,
                deviceType = deviceTypeValue,
                isActive = false,
                settings = "{}"
            )

            val result = AppData.devicesRepository.addDevice(newDevice)
            isLoading = false

            result.onSuccess {
                Log.d("AddDeviceScreen", "Устройство успешно сохранено")
                // Обновляем кэш
                val updatedDevices = AppData.devicesRepository.getDevices(rooms[selectedRoomIndex].id)
                AppData.allDevices.clear()
                AppData.allDevices.addAll(updatedDevices)
                navController.navigate("main_home")
            }.onFailure { error ->
                Log.e("AddDeviceScreen", "Ошибка: ${error.message}")
                showError = true
                errorMessage = error.message ?: "Ошибка сохранения"
            }
        }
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
            text = "Добавление устройства",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = deviceName,
            onValueChange = { deviceName = it },
            label = { Text("Название устройства") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppPrimaryBlue,
                unfocusedBorderColor = AppPrimaryBlue.copy(alpha = 0.5f),
                focusedLabelColor = AppPrimaryBlue,
                cursorColor = AppPrimaryBlue
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Выберите комнату",
            style = MaterialTheme.typography.titleMedium,
            color = AppPrimaryBlue
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoadingRooms) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (rooms.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AppPrimaryBlue.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "⚠️ Сначала создайте комнату на вкладке 'Комнаты'",
                    modifier = Modifier.padding(16.dp),
                    color = AppPrimaryBlue
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(120.dp)
            ) {
                items(rooms) { room ->
                    val isSelected = rooms[selectedRoomIndex].id == room.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedRoomIndex = rooms.indexOf(room) },
                        label = { Text(room.name) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppPrimaryBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = AppPrimaryBlue
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = AppPrimaryBlue,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Тип устройства",
            style = MaterialTheme.typography.titleMedium,
            color = AppPrimaryBlue
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(200.dp)
        ) {
            items(deviceTypesWithIcons) { deviceType ->
                val index = deviceTypesWithIcons.indexOf(deviceType)
                val isSelected = selectedDeviceTypeIndex == index
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedDeviceTypeIndex = index },
                    label = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Icon(
                                imageVector = deviceType.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else AppPrimaryBlue,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = deviceType.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else AppPrimaryBlue
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AppPrimaryBlue,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = AppPrimaryBlue
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = AppPrimaryBlue,
                        enabled = true,
                        selected = isSelected
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                when {
                    deviceName.isBlank() -> {
                        showError = true
                        errorMessage = "Введите название устройства"
                    }
                    rooms.isEmpty() -> {
                        showError = true
                        errorMessage = "Сначала создайте комнату"
                    }
                    else -> {
                        saveDevice()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AppPrimaryBlue),
            shape = RoundedCornerShape(16.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
            } else {
                Text("Сохранить", color = Color.White)
            }
        }
    }

    if (showError) {
        AlertDialog(
            onDismissRequest = { showError = false },
            title = { Text("Ошибка") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showError = false }) { Text("OK") }
            }
        )
    }

    if (showNetworkError) {
        NetworkErrorDialog(
            onDismiss = { showNetworkError = false },
            onRetry = { saveDevice() }
        )
    }
}