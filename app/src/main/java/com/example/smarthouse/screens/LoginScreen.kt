package com.example.smarthouse.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.R
import com.example.smarthouse.data.AppData
import com.example.smarthouse.theme.LoginButtonColor
import com.example.smarthouse.theme.RegisterButtonColor
import com.example.smarthouse.theme.WhiteText
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Image(
            painter = painterResource(id = R.drawable.back),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier.size(150.dp, 150.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = Color.White.copy(alpha = 0.3f)
            ) {
                BasicTextField(
                    value = email,
                    onValueChange = { email = it.lowercase() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    decorationBox = { innerTextField ->
                        if (email.isEmpty()) {
                            Text("Электронная почта", color = Color.White.copy(alpha = 0.7f))
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = Color.White.copy(alpha = 0.3f)
            ) {
                BasicTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    decorationBox = { innerTextField ->
                        if (password.isEmpty()) {
                            Text("Пароль", color = Color.White.copy(alpha = 0.7f))
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    when {
                        email.isBlank() -> {
                            showError = true
                            errorMessage = "Введите email"
                        }
                        password.isBlank() -> {
                            showError = true
                            errorMessage = "Введите пароль"
                        }
                        !isValidEmail(email) -> {
                            showError = true
                            errorMessage = "Неверный формат email"
                        }
                        else -> {
                            isLoading = true
                            scope.launch {
                                val result = AppData.authRepository.login(email, password)
                                isLoading = false
                                result.onSuccess { user ->
                                    AppData.currentUser = user
                                    navController.navigate("pin_enter")
                                }.onFailure { error ->
                                    showError = true
                                    errorMessage = error.message ?: "Ошибка входа"
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LoginButtonColor),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("Войти", color = WhiteText, style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("register") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RegisterButtonColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Регистрация", color = WhiteText, style = MaterialTheme.typography.titleMedium)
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

private fun isValidEmail(email: String): Boolean {
    val pattern = Regex("^[a-z0-9]+@[a-z0-9]+\\.[a-z]{2,}$")
    return pattern.matches(email)
}