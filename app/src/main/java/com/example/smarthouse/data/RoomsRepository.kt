package com.example.smarthouse.data

import android.util.Log
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class RoomsRepository {

    private val supabase = SupabaseClient.client
    private val tag = "RoomsRepository"

    suspend fun getRooms(addressId: Int): List<Room> {
        return withContext(Dispatchers.IO) {
            try {
                val response = supabase.from("rooms")
                    .select {
                        //filter { eq("address_id", addressId) }
                    }
                    .decodeList<Room>()
                Log.d(tag, "Загружено комнат: ${response.size}")
                response
            } catch (e: Exception) {
                Log.e(tag, "Ошибка загрузки: ${e.message}", e)
                emptyList()
            }
        }
    }

    suspend fun addRoom(room: Room, addressId: Int): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {


                val jsonData = buildJsonObject {
                    put("name", room.name)
                    put("type_id", room.typeId)
                    put("type_name", room.typeName)
                    put("icon", room.icon)
                    //put("address_id", addressId)
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}