package com.example.smarthouse.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {

    private const val SUPABASE_URL = "https://kdxgmlydfnfwuveqxcvd.supabase.co"
    private const val SUPABASE_ANON_KEY = "sb_publishable_ntHcNnjXG2kZDEivfXInGw_J0agZkYQ"

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_ANON_KEY
        ) {
            install(Auth)
            install(Postgrest)
        }
    }
}