package com.example.smarthouse.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@Composable
fun UsersScreen(navController: NavController) {
    var showAddDialog by remember { mutableStateOf(false) }
    var houseUsers by remember { mutableStateOf(listOf<Map<String, String>>()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    // Загружаем пользователей при открытии экрана
    LaunchedEffect(Unit) {
        isLoading = true
        val users = AppData.houseUserRepository.getHouseUsers()
        houseUsers = users
        isLoading = false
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
            text = "Пользователи дома",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (houseUsers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет пользователей в доме")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(houseUsers) { user ->
                    val userName = user["username"] ?: user["email"] ?: ""
                    val userEmail = user["email"] ?: ""

                    Card(modifier = Modifier.fillMaxWidth()) {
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
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(userName.take(1).uppercase())
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(userName, style = MaterialTheme.typography.titleMedium)
                                    Text(userEmail, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        AppData.houseUserRepository.deleteHouseUser(userEmail)
                                        // Обновляем список после удаления
                                        val updated = AppData.houseUserRepository.getHouseUsers()
                                        houseUsers = updated
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Добавить пользователя")
        }
    }

    if (showAddDialog) {
        AddUserDialogWindow(
            onDismiss = { showAddDialog = false },
            onAdd = { email, username, password ->
                scope.launch {
                    val registerResult = AppData.authRepository.register(username, email, password)

                    registerResult.onSuccess {
                        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
                        if (userId != null) {
                            val saveResult = AppData.userRepository.saveUser(userId, email, username)
                            if (saveResult.isSuccess) {
                                delay(500)
                                AppData.houseUserRepository.addHouseUser(userId, email)
                                // Обновляем список после добавления
                                val updated = AppData.houseUserRepository.getHouseUsers()
                                houseUsers = updated
                                showAddDialog = false
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun AddUserDialogWindow(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавление пользователя") },
        text = {
            Column {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Имя пользователя") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && username.isEmpty()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.lowercase() },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && email.isNotEmpty() && !isEmailValid(email)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Пароль (минимум 6 символов)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && password.isNotEmpty() && password.length < 6
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Подтвердите пароль") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && confirmPassword != password
                )
                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        username.isEmpty() -> {
                            showError = true
                            errorMessage = "Введите имя пользователя"
                        }
                        !isEmailValid(email) -> {
                            showError = true
                            errorMessage = "Введите корректный email"
                        }
                        password.length < 6 -> {
                            showError = true
                            errorMessage = "Пароль должен быть не менее 6 символов"
                        }
                        password != confirmPassword -> {
                            showError = true
                            errorMessage = "Пароли не совпадают"
                        }
                        else -> {
                            onAdd(email, username, password)
                        }
                    }
                }
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

private fun isEmailValid(email: String): Boolean {
    if (email.isEmpty()) return false
    val pattern = Regex("^[a-z0-9]+@[a-z0-9]+\\.[a-z]{2,}$")
    return pattern.matches(email)
}