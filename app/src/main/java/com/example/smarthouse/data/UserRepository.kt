package com.example.smarthouse.data

import android.util.Log
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class UserRepository {
    private val supabase = SupabaseClient.client

    // Сохранить пользователя после регистрации
    suspend fun saveUser(userId: String, email: String, username: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("UserRepo", "=== СОХРАНЕНИЕ В USERS ===")
                Log.d("UserRepo", "userId: $userId")
                Log.d("UserRepo", "email: $email")
                Log.d("UserRepo", "username: $username")

                val result = supabase.from("users").insert(
                    buildJsonObject {
                        put("id", userId)
                        put("email", email)
                        put("username", username)
                    }
                )

                Log.d("UserRepo", "Результат: $result")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("UserRepo", "Ошибка: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    // Получить всех пользователей
    suspend fun getAllUsers(): List<Map<String, String>> {
        return withContext(Dispatchers.IO) {
            try {
                supabase.from("users")
                    .select()
                    .decodeList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}