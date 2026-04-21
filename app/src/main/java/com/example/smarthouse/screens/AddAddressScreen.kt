package com.example.smarthouse.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun AddAddressScreen(navController: NavController) {
    var city by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var houseNumber by remember { mutableStateOf("") }
    var apartment by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Добавление адреса",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Город") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = street,
            onValueChange = { street = it },
            label = { Text("Улица") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = houseNumber,
                onValueChange = { houseNumber = it },
                label = { Text("Дом") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = apartment,
                onValueChange = { apartment = it },
                label = { Text("Квартира (необязательно)") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                when {
                    city.isBlank() -> {
                        showError = true
                        errorMessage = "Введите город"
                    }
                    street.isBlank() -> {
                        showError = true
                        errorMessage = "Введите улицу"
                    }
                    houseNumber.isBlank() -> {
                        showError = true
                        errorMessage = "Введите номер дома"
                    }
                    !houseNumber.all { it.isDigit() } -> {
                        showError = true
                        errorMessage = "Номер дома должен содержать только цифры"
                    }
                    else -> {
                        isLoading = true
                        scope.launch {
                            val fullAddress = "г. $city, ул. $street, д. $houseNumber" +
                                    if (apartment.isNotBlank()) ", кв. $apartment" else ""

                            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
                            if (userId != null) {
                                val result = AppData.addressRepository.saveAddress(
                                    userId = userId,
                                    fullAddress = fullAddress,
                                    city = city,
                                    street = street,
                                    houseNumber = houseNumber,
                                    apartment = apartment
                                )

                                if (result.isSuccess) {
                                    AppData.currentUser.address = fullAddress
                                    navController.navigate("main_home")
                                } else {
                                    showError = true
                                    errorMessage = "Ошибка сохранения адреса"
                                }
                            } else {
                                showError = true
                                errorMessage = "Пользователь не найден"
                            }
                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text("Сохранить")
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
}