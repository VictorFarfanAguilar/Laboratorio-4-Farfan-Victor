package com.example.laboratorio4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.laboratorio4.data.local.AppDatabase
import com.example.laboratorio4.data.repository.GpsRepository
import com.example.laboratorio4.data.session.SessionManager
import com.example.laboratorio4.ui.navigation.AppNavigation
import com.example.laboratorio4.ui.theme.AppTheme
import com.example.laboratorio4.ui.viewmodel.GpsViewModel
import com.example.laboratorio4.ui.viewmodel.SessionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicialización manual de la capa de datos locales
        val database = AppDatabase.getDatabase(applicationContext)
        val gpsRepository = GpsRepository(database.gpsGoogleDao(), database.gpsSensorsDao())
        val sessionManager = SessionManager(applicationContext)

        // 2. Instanciación de los ViewModels inyectando sus dependencias
        val gpsViewModel = GpsViewModel(gpsRepository)
        val sessionViewModel = SessionViewModel(sessionManager)

        setContent {
            // 3. Recolección reactiva de la preferencia del Modo Oscuro de DataStore
            val isDarkModePref by sessionViewModel.isDarkMode.collectAsStateWithLifecycle()

            // Si es null (por defecto), sigue el estado del sistema operativo; si no, fuerza la preferencia
            val usarModoOscuro = isDarkModePref ?: isSystemInDarkTheme()

            // 4. Inyección del estado dinámico al tema de Material Design 3
            AppTheme(darkTheme = usarModoOscuro, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        gpsViewModel = gpsViewModel,
                        sessionViewModel = sessionViewModel
                    )
                }
            }
        }
    }
}