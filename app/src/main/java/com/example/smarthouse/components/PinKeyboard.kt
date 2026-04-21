package com.example.smarthouse.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PinKeyboard(
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PinButton("1") { onNumberClick("1") }
            PinButton("2") { onNumberClick("2") }
            PinButton("3") { onNumberClick("3") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PinButton("4") { onNumberClick("4") }
            PinButton("5") { onNumberClick("5") }
            PinButton("6") { onNumberClick("6") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PinButton("7") { onNumberClick("7") }
            PinButton("8") { onNumberClick("8") }
            PinButton("9") { onNumberClick("9") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PinButton("0") { onNumberClick("0") }
            Button(
                onClick = { onDeleteClick() },
                modifier = Modifier.size(80.dp, 70.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = "⌫",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.Black  // ← ЧЁРНЫЙ
                )
            }
        }
    }
}

@Composable
fun PinButton(number: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(80.dp, 70.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.3f)
        )
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.Black  // ← ЧЁРНЫЙ
        )
    }
}