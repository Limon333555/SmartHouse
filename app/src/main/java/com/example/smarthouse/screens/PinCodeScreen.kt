package com.example.smarthouse.screens

import android.content.Context.MODE_PRIVATE
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smarthouse.R
import com.example.smarthouse.components.PinKeyboard
import com.example.smarthouse.theme.RegisterButtonColor
import com.example.smarthouse.theme.WhiteText

@Composable
fun PinCodeScreen(navController: NavController, isCreation: Boolean) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("smart_house", MODE_PRIVATE)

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
                modifier = Modifier.size(120.dp, 120.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
                color = Color.White.copy(alpha = 0.2f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isCreation) "Создание PIN-кода" else "Введите PIN-код",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Точки-индикаторы - БЕЛЫЕ
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        repeat(4) { index ->
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index < pin.length)
                                            Color.White      // ← БЕЛЫЙ
                                        else
                                            Color.White.copy(alpha = 0.3f)  // ← БЕЛЫЙ ПОЛУПРОЗРАЧНЫЙ
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    if (error) {
                        Text(
                            text = "Неверный PIN-код",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    PinKeyboard(
                        onNumberClick = { number ->
                            if (pin.length < 4) {
                                pin += number
                                error = false
                            }
                        },
                        onDeleteClick = {
                            if (pin.isNotEmpty()) {
                                pin = pin.dropLast(1)
                                error = false
                            }
                        }
                    )
                }
            }

            if (!isCreation) {
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        prefs.edit().clear().apply()
                        navController.navigate("login") {
                            popUpTo("main_home") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RegisterButtonColor
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Выйти", color = WhiteText)
                }
            }
        }
    }

    LaunchedEffect(pin) {
        if (pin.length == 4) {
            if (isCreation) {
                prefs.edit().putString("user_pin", pin).apply()
                navController.navigate("add_address")
            } else {
                val savedPin = prefs.getString("user_pin", "1234")
                if (pin == savedPin) {
                    navController.navigate("main_home")
                } else {
                    error = true
                    pin = ""
                }
            }
        }
    }
}