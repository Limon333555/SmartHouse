package com.example.smarthouse.data

import com.example.smarthouse.screens.UserProfile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    private val supabase = SupabaseClient.client

    suspend fun login(email: String, password: String): Result<UserProfile> {
        return withContext(Dispatchers.IO) {
            try {
                supabase.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                val user = supabase.auth.currentUserOrNull()
                val address = getAddressByUserId(user?.id ?: "")
                Result.success(UserProfile(
                    username = user?.userMetadata?.get("username")?.toString() ?: "",
                    email = email,
                    address = address,
                    password = password
                ))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    private suspend fun getAddressByUserId(userId: String): String {
        return try {
            val response = supabase.from("addresses")
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<Map<String, String>>()
            response.firstOrNull()?.get("address") ?: "Адрес не добавлен"
        } catch (e: Exception) {
            "Адрес не добавлен"
        }
    }
    suspend fun register(username: String, email: String, password: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                supabase.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                    // Используем buildJsonObject вместо Map
                    this.data = buildJsonObject {
                        put("username", username)
                    }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun logout() {
        supabase.auth.signOut()
    }

    suspend fun getCurrentUser(): UserProfile? {
        val user = supabase.auth.currentUserOrNull()
        return user?.let {
            UserProfile(
                username = it.userMetadata?.get("username")?.toString() ?: "",
                email = it.email ?: "",
                address = "",
                password = ""
            )
        }
    }

}