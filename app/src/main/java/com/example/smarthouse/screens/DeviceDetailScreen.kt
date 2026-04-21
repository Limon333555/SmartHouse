package com.example.smarthouse.screens

import androidx.compose.foundation.layout.*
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
import com.example.smarthouse.components.NetworkErrorDialog
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.Device
import com.example.smarthouse.theme.AppPrimaryBlue
import com.example.smarthouse.utils.NetworkUtils
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*
import kotlinx.serialization.encodeToString
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(navController: NavController, deviceId: Int) {
    val context = LocalContext.current
    var device by remember { mutableStateOf<Device?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showNetworkError by remember { mutableStateOf(false) }
    var isActive by remember { mutableStateOf(false) }
    var brightness by remember { mutableStateOf(50f) }
    var temperature by remember { mutableStateOf(22f) }
    var channel by remember { mutableStateOf(1f) }
    var volume by remember { mutableStateOf(30f) }
    var selectedMode by remember { mutableStateOf("Холод") }
    var showTimePicker by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val modes = listOf("Холод", "Тепло", "Вентиляция", "Осушение")

    fun getFloatFromSettings(key: String, default: Float): Float {
        return try {
            val jsonObject = Json.parseToJsonElement(device?.settings ?: "{}").jsonObject
            val element = jsonObject[key]
            element?.jsonPrimitive?.doubleOrNull?.toFloat() ?: default
        } catch (e: Exception) {
            default
        }
    }

    fun getStringFromSettings(key: String, default: String): String {
        return try {
            val jsonObject = Json.parseToJsonElement(device?.settings ?: "{}").jsonObject
            val element = jsonObject[key]
            element?.jsonPrimitive?.content ?: default
        } catch (e: Exception) {
            default
        }
    }

    fun updateSettings(updates: Map<String, Any>) {
        scope.launch {
            try {
                val currentSettings = Json.parseToJsonElement(device?.settings ?: "{}").jsonObject
                val newSettings = currentSettings.toMutableMap()

                updates.forEach { (key, value) ->
                    when (value) {
                        is Int -> newSettings[key] = JsonPrimitive(value)
                        is Float -> newSettings[key] = JsonPrimitive(value)
                        is String -> newSettings[key] = JsonPrimitive(value)
                        is Boolean -> newSettings[key] = JsonPrimitive(value)
                    }
                }

                val newSettingsString = Json.encodeToString(newSettings as JsonObject)

                val updatedDevice = device!!.copy(settings = newSettingsString)
                device = updatedDevice

                val index = AppData.allDevices.indexOfFirst { it.id == device!!.id }
                if (index != -1) {
                    AppData.allDevices[index] = updatedDevice
                }

                if (NetworkUtils.isNetworkAvailable(context)) {
                    AppData.devicesRepository.updateDeviceSettings(device!!.id, newSettingsString)
                }
            } catch (e: Exception) {
            }
        }
    }

    fun loadDevice() {
        scope.launch {
            isLoading = true

            var foundDevice = AppData.allDevices.find { it.id == deviceId }

            if (foundDevice == null && NetworkUtils.isNetworkAvailable(context)) {
                try {
                    val allDevices = AppData.devicesRepository.getDevices(0)
                    foundDevice = allDevices.find { it.id == deviceId }
                } catch (e: Exception) {
                }
            }

            device = foundDevice
            device?.let {
                isActive = it.isActive
                brightness = getFloatFromSettings("brightness", 50f)
                temperature = getFloatFromSettings("temperature", 22f)
                channel = getFloatFromSettings("channel", 1f)
                volume = getFloatFromSettings("volume", 30f)
                selectedMode = getStringFromSettings("mode", "Холод")
            }

            isLoading = false
        }
    }

    LaunchedEffect(deviceId) {
        loadDevice()
    }

    if (isLoading && !showNetworkError) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (device == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Устройство не найдено")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.navigateUp() }) {
                    Text("Назад")
                }
            }
        }
        return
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
            text = device!!.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Состояние",
                style = MaterialTheme.typography.titleLarge
            )
            Switch(
                checked = isActive,
                onCheckedChange = { newState ->
                    isActive = newState
                    scope.launch {
                        if (NetworkUtils.isNetworkAvailable(context)) {
                            AppData.devicesRepository.updateDeviceState(device!!.id, newState)
                        }
                        val index = AppData.allDevices.indexOfFirst { it.id == device!!.id }
                        if (index != -1) {
                            AppData.allDevices[index] = device!!.copy(isActive = newState)
                        }
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AppPrimaryBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.LightGray
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val deviceType = device!!.deviceType

        when {
            deviceType.contains("Лампа", ignoreCase = true) -> {
                Text("Яркость: ${brightness.toInt()}%")
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = brightness,
                    onValueChange = {
                        brightness = it
                        updateSettings(mapOf("brightness" to it))
                    },
                    valueRange = 0f..100f,
                    steps = 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = AppPrimaryBlue,
                        activeTrackColor = AppPrimaryBlue
                    )
                )
            }
            deviceType.contains("Кондиционер", ignoreCase = true) -> {
                Text("Температура: ${temperature.toInt()}°C")
                Slider(
                    value = temperature,
                    onValueChange = {
                        temperature = it
                        updateSettings(mapOf("temperature" to it))
                    },
                    valueRange = 16f..30f,
                    steps = 14,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = AppPrimaryBlue,
                        activeTrackColor = AppPrimaryBlue
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Режим: $selectedMode")
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMode,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppPrimaryBlue,
                            focusedLabelColor = AppPrimaryBlue
                        )
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        modes.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode) },
                                onClick = {
                                    selectedMode = mode
                                    expanded = false
                                    updateSettings(mapOf("mode" to mode))
                                }
                            )
                        }
                    }
                }
            }
            deviceType.contains("Телевизор", ignoreCase = true) -> {
                Text("Канал: ${channel.toInt()}")
                Slider(
                    value = channel,
                    onValueChange = {
                        channel = it
                        updateSettings(mapOf("channel" to it))
                    },
                    valueRange = 1f..999f,
                    steps = 998,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = AppPrimaryBlue,
                        activeTrackColor = AppPrimaryBlue
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Громкость: ${volume.toInt()}")
                Slider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        updateSettings(mapOf("volume" to it))
                    },
                    valueRange = 0f..100f,
                    steps = 20,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = AppPrimaryBlue,
                        activeTrackColor = AppPrimaryBlue
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppPrimaryBlue)
                ) {
                    Text("Установить таймер выключения", color = Color.White)
                }
            }
            else -> {
                Text(
                    text = "Настройки для '${device!!.deviceType}' будут добавлены позже",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showTimePicker) {
        var minutes by remember { mutableStateOf(30f) }
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Выберите время") },
            text = {
                Column {
                    Text("Через ${minutes.toInt()} минут")
                    Slider(
                        value = minutes,
                        onValueChange = { minutes = it },
                        valueRange = 0f..180f,
                        steps = 36,
                        colors = SliderDefaults.colors(
                            thumbColor = AppPrimaryBlue,
                            activeTrackColor = AppPrimaryBlue
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        updateSettings(mapOf("sleepTimer" to minutes.toInt()))
                        showTimePicker = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = AppPrimaryBlue)
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    if (showNetworkError) {
        NetworkErrorDialog(
            onDismiss = { showNetworkError = false },
            onRetry = { loadDevice() }
        )
    }
}