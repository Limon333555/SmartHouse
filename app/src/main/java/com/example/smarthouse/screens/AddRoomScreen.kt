package com.example.smarthouse.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.smarthouse.utils.roomIcons
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.Room
import com.example.smarthouse.theme.AppPrimaryBlue
import com.example.smarthouse.utils.NetworkUtils
import kotlinx.coroutines.launch

@Composable
fun AddRoomScreen(navController: NavController) {
    val context = LocalContext.current
    var roomName by remember { mutableStateOf("") }
    var selectedTypeIndex by remember { mutableStateOf(0) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showNetworkError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun saveRoom() {
        scope.launch {
            if (!NetworkUtils.isNetworkAvailable(context)) {
                showNetworkError = true
                return@launch
            }

            isLoading = true
            val selectedRoom = roomIcons[selectedTypeIndex]
            val newRoom = Room(
                id = AppData.allRooms.size + 1,
                name = roomName,
                typeId = selectedRoom.typeId,
                typeName = selectedRoom.name,
                icon = "room_icon"
            )


            try {

                val result = AppData.roomsRepository.addRoom(newRoom, 1)
                if (result.isSuccess) {
                    AppData.allRooms.clear()
                    val updatedRooms = AppData.roomsRepository.getRooms(1)
                    AppData.allRooms.addAll(updatedRooms)
                    navController.navigate("main_home")

                } else {
                    showError = true
                    errorMessage = "Ошибка сохранения в Supabase"
                }
            } catch (e: Exception) {
                Log.e("AddRoomScreen", "Ошибка: ${e.message}")
                showError = true
                errorMessage = e.message ?: "Ошибка сохранения"
            }
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        IconButton(
            onClick = { navController.navigateUp() }
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Добавление комнаты",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = roomName,
            onValueChange = { roomName = it },
            label = { Text("Название комнаты") },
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
            text = "Выберите тип комнаты",
            style = MaterialTheme.typography.titleMedium,
            color = AppPrimaryBlue
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(250.dp)
        ) {
            items(roomIcons) { roomIcon ->
                val isSelected = selectedTypeIndex == roomIcon.typeId - 1
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTypeIndex = roomIcon.typeId - 1 },
                    label = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Icon(
                                imageVector = roomIcon.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else AppPrimaryBlue,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = roomIcon.name,
                                style = MaterialTheme.typography.labelMedium,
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
                    roomName.isBlank() -> {
                        showError = true
                        errorMessage = "Введите название комнаты"
                    }
                    else -> {
                        saveRoom()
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
                TextButton(onClick = { showError = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showNetworkError) {
        NetworkErrorDialog(
            onDismiss = { showNetworkError = false },
            onRetry = { saveRoom() }
        )
    }
}