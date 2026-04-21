package com.example.smarthouse.data

import android.util.Log
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive


class HouseUserRepository {
    private val supabase = SupabaseClient.client
    private val tag = "HouseUserRepo"

    // Получить всех пользователей дома
    suspend fun getHouseUsers(): List<Map<String, String>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = supabase.from("house_users")
                    .select()
                    .decodeList<JsonObject>()
                println("Найдено записей: ${response.size}")
                Log.d(tag, "Найдено записей в house_users: ${response.size}")

                val result = mutableListOf<Map<String, String>>()
                for (houseUser in response) {
                    val userId = houseUser["user_id"]?.jsonPrimitive?.content
                    if (userId == null) continue

                    val userResponse = supabase.from("users")
                        .select {
                            filter { eq("id", userId) }
                        }
                        .decodeList<JsonObject>()
                        .firstOrNull()

                    if (userResponse != null) {
                        val email = userResponse["email"]?.jsonPrimitive?.content ?: ""
                        val username = userResponse["username"]?.jsonPrimitive?.content ?: ""
                        val role = houseUser["role"]?.jsonPrimitive?.content ?: "member"

                        result.add(mapOf(
                            "email" to email,
                            "username" to username,
                            "role" to role
                        ))
                        Log.d(tag, "Добавлен пользователь: $email")
                    }
                }

                Log.d(tag, "Загружено пользователей дома: ${result.size}")
                result
            } catch (e: Exception) {
                Log.e(tag, "Ошибка загрузки: ${e.message}", e)
                emptyList()
            }
        }
    }

    // Добавить пользователя в дом по user_id (без поиска)
    suspend fun addHouseUser(userId: String, email: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(tag, "Добавляем пользователя в дом: $email (ID: $userId)")

                supabase.from("house_users").insert(
                    buildJsonObject {
                        put("user_id", userId)
                        put("role", "member")
                    }
                )
                Log.d(tag, "Пользователь $email добавлен в дом")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка добавления: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    // Удалить пользователя из дома
    suspend fun deleteHouseUser(email: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val userResponse = supabase.from("users")
                    .select {
                        filter { eq("email", email) }
                    }
                    .decodeList<JsonObject>()
                    .firstOrNull()

                if (userResponse == null) {
                    return@withContext Result.failure(Exception("Пользователь не найден"))
                }

                val userId = userResponse["id"]?.jsonPrimitive?.content
                if (userId == null) {
                    return@withContext Result.failure(Exception("ID пользователя не найден"))
                }

                supabase.from("house_users")
                    .delete {
                        filter { eq("user_id", userId) }
                    }
                Log.d(tag, "Пользователь $email удален из дома")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка удаления: ${e.message}", e)
                Result.failure(e)
            }
        }
    }
}