package com.example.attendance_control_app.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://wrbolyhfgxmkpajwvnak.supabase.co",
        supabaseKey = "sb_publishable_q4AHLP-OadkZJnkVKnywYw_MwbFG9q8"
    ) {
        install(Postgrest)
    }
}
