package com.example.attendance_control_app.util

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import com.example.attendance_control_app.BuildConfig

/**
 * Helper para configurar y obtener el cliente de Supabase
 */
object SupabaseHelper {
    
    // Configuración de Supabase - TODO: Mover a variables de entorno
    private const val SUPABASE_URL = BuildConfig.SUPABASE_URL
    private const val SUPABASE_ANON_KEY = BuildConfig.SUPABASE_ANON_KEY
    
    private var client: SupabaseClient? = null
    
    /**
     * Obtiene el cliente de Supabase (singleton)
     */
    fun getClient(): SupabaseClient {
        if (client == null) {
            client = createSupabaseClient(
                supabaseUrl = SUPABASE_URL,
                supabaseKey = SUPABASE_ANON_KEY
            ) {
                install(Postgrest)
                install(GoTrue)
                install(Storage)
                install(Realtime)
            }
        }
        return client!!
    }
    
    /**
     * Reinicia el cliente (útil para cambios de configuración)
     */
    fun resetClient() {
        client = null
    }
}
