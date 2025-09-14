package com.example.attendance_control_app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.attendance_control_app.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest

val supabase = createSupabaseClient(
    supabaseUrl = "https://wrbolyhfgxmkpajwvnak.supabase.co",
    supabaseKey = "sb_publishable_q4AHLP-OadkZJnkVKnywYw_MwbFG9q8"
) {
    install(Postgrest)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // A surface container using the 'background' color from the theme
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                MostrarUsuarios()
            }
        }
    }
}

@Composable
fun MostrarUsuarios() {
    val usuarios = remember { mutableStateListOf<Usuario>() }

    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) {
                val results = supabase.postgrest["usuario"].select().decodeList<Usuario>()
                withContext(Dispatchers.Main) {
                    usuarios.addAll(results)
                }
            }
        } catch (e: Exception) {
            Log.e("SupabaseError", "Error al obtener usuarios: ${e.message}")
            e.printStackTrace()
        }
    }

    LazyColumn {
        items(usuarios) { usuario ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(text = "ID: ${usuario.id}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Nombre: ${usuario.nombre} ${usuario.apellido}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Correo: ${usuario.correo ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Teléfono: ${usuario.telefono ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Descripción: ${usuario.descripcion ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
