package com.example.smarthouse.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun NetworkErrorDialog(
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Нет подключения к интернету") },
        text = { Text("Проверьте ваше интернет-соединение и попробуйте снова.") },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onRetry()
            }) {
                Text("Повторить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}