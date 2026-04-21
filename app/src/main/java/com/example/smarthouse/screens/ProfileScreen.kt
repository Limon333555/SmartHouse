package com.example.smarthouse.screens

import com.example.smarthouse.utils.NetworkUtils
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.smarthouse.data.AppData
import com.example.smarthouse.data.SupabaseClient
import com.example.smarthouse.theme.AppPrimaryBlue
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    var username by remember { mutableStateOf(AppData.currentUser.username) }
    var email by remember { mutableStateOf(AppData.currentUser.email) }
    var address by remember { mutableStateOf(AppData.currentUser.address) }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            isLoading = true
            AppData.currentUser.avatarUri = it.toString()
            isLoading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            galleryLauncher.launch("image/*")
        } else {
            showError = true
            errorMessage = "Нет разрешения на доступ к галерее"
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
            text = "Личный кабинет",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.CenterHorizontally)
                .clip(MaterialTheme.shapes.medium)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = AppPrimaryBlue.copy(alpha = 0.2f),
                onClick = {
                    when {
                        ContextCompat.checkSelfPermission(
                            context, Manifest.permission.READ_MEDIA_IMAGES
                        ) == PackageManager.PERMISSION_GRANTED -> {
                            galleryLauncher.launch("image/*")
                        }
                        else -> {
                            permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                        }
                    }
                }
            ) {
                if (isLoading) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(40.dp))
                    }
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = username.take(1).uppercase().ifEmpty { "А" },
                            style = MaterialTheme.typography.displayMedium,
                            color = AppPrimaryBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = {
                when {
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.READ_MEDIA_IMAGES
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        galleryLauncher.launch("image/*")
                    }
                    else -> {
                        permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                    }
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Изменить фото", color = AppPrimaryBlue)
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Имя пользователя") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppPrimaryBlue,
                unfocusedBorderColor = AppPrimaryBlue.copy(alpha = 0.5f),
                focusedLabelColor = AppPrimaryBlue,
                cursorColor = AppPrimaryBlue
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Электронная почта") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppPrimaryBlue,
                unfocusedBorderColor = AppPrimaryBlue.copy(alpha = 0.5f),
                focusedLabelColor = AppPrimaryBlue,
                cursorColor = AppPrimaryBlue
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Адрес дома") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppPrimaryBlue,
                unfocusedBorderColor = AppPrimaryBlue.copy(alpha = 0.5f),
                focusedLabelColor = AppPrimaryBlue,
                cursorColor = AppPrimaryBlue
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Новый пароль (не менее 8 символов)") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppPrimaryBlue,
                unfocusedBorderColor = AppPrimaryBlue.copy(alpha = 0.5f),
                focusedLabelColor = AppPrimaryBlue,
                cursorColor = AppPrimaryBlue
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    when {
                        username.isBlank() -> {
                            showError = true
                            errorMessage = "Введите имя пользователя"
                        }
                        email.isBlank() -> {
                            showError = true
                            errorMessage = "Введите email"
                        }
                        !email.matches(Regex("^[a-z0-9]+@[a-z0-9]+\\.[a-z]{2,}$")) -> {
                            showError = true
                            errorMessage = "Неверный формат email"
                        }
                        address.isBlank() -> {
                            showError = true
                            errorMessage = "Введите адрес"
                        }
                        password.isNotBlank() && password.length < 8 -> {
                            showError = true
                            errorMessage = "Пароль должен быть не менее 8 символов"
                        }
                        else -> {
                            scope.launch {
                                val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
                                if (userId != null) {
                                    AppData.addressRepository.saveAddress(
                                        userId = userId,
                                        fullAddress = address,
                                        city = "",
                                        street = "",
                                        houseNumber = "",
                                        apartment = ""
                                    )
                                }
                                AppData.currentUser.username = username
                                AppData.currentUser.email = email
                                AppData.currentUser.address = address
                                if (password.isNotBlank()) {
                                    AppData.currentUser.password = password
                                }
                                navController.navigate("main_home")
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AppPrimaryBlue)
            ) {
                Text("Сохранить", color = Color.White)
            }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        if (NetworkUtils.isNetworkAvailable(context)) {
                            AppData.authRepository.logout()
                        }
                        navController.navigate("login") {
                            popUpTo("main_home") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFF44336)
                )
            ) {
                Text("Выйти")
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
}