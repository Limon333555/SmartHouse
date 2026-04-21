package com.example.smarthouse.data

import android.util.Log
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AddressRepository {
    private val supabase = SupabaseClient.client
    private val tag = "AddressRepo"

    // Сохранить адрес
    suspend fun saveAddress(userId: String, fullAddress: String, city: String, street: String, houseNumber: String, apartment: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                supabase.from("addresses").insert(
                    buildJsonObject {
                        put("user_id", userId)
                        put("full_address", fullAddress)
                        put("city", city)
                        put("street", street)
                        put("house_number", houseNumber)
                        put("apartment", apartment)
                    }
                )
                Log.d(tag, "Адрес сохранен: $fullAddress")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка сохранения адреса: ${e.message}")
                Result.failure(e)
            }
        }
    }

    // Получить адрес пользователя
    suspend fun getAddressByUserId(userId: String): Map<String, String>? {
        return withContext(Dispatchers.IO) {
            try {
                val response = supabase.from("addresses")
                    .select {
                        filter { eq("user_id", userId) }
                    }
                    .decodeList<Map<String, String>>()
                    .firstOrNull()

                Log.d(tag, "Адрес загружен: $response")
                response
            } catch (e: Exception) {
                Log.e(tag, "Ошибка загрузки адреса: ${e.message}")
                null
            }
        }
    }
}