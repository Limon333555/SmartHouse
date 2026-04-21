package com.example.smarthouse.data

import android.util.Log
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class DevicesRepository {

    private val supabase = SupabaseClient.client
    private val tag = "DevicesRepository"

    suspend fun getDevices(roomId: Int): List<Device> {
        return withContext(Dispatchers.IO) {
            try {
                val query = supabase.postgrest["devices"].select()

                val response = if (roomId > 0) {
                    supabase.postgrest["devices"]
                        .select {
                            filter { eq("room_id", roomId) }
                        }
                        .decodeList<Device>()
                } else {
                    supabase.postgrest["devices"]
                        .select()
                        .decodeList<Device>()
                }

                Log.d(tag, "Загружено устройств: ${response.size} для roomId=$roomId")
                response.forEach { device ->
                    Log.d(tag, "  - ${device.name} (${device.deviceType})")
                }
                response
            } catch (e: Exception) {
                Log.e(tag, "Ошибка загрузки: ${e.message}", e)
                emptyList()
            }
        }
    }

    suspend fun addDevice(device: Device): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(tag, "Добавление устройства: ${device.name}, тип: ${device.deviceType}")
                supabase.from("devices").insert(
                    buildJsonObject {
                        put("name", device.name)
                        put("room_id", device.roomId)
                        put("device_type", device.deviceType)
                        put("is_active", device.isActive)
                        put("settings", device.settings)
                    }
                )
                Log.d(tag, "Устройство успешно добавлено")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка добавления: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    suspend fun updateDeviceState(deviceId: Int, isActive: Boolean): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                supabase.postgrest["devices"]
                    .update(
                        buildJsonObject {
                            put("is_active", isActive)
                        }
                    ) {
                        filter { eq("id", deviceId) }
                    }
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка обновления состояния: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    suspend fun updateDeviceSettings(deviceId: Int, settings: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                supabase.from("devices")
                    .update(
                        buildJsonObject {
                            put("settings", settings)
                        }
                    ) {
                        filter { eq("id", deviceId) }
                    }
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка обновления настроек: ${e.message}", e)
                Result.failure(e)
            }
        }
    }
}