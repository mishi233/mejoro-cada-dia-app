package com.mejorocadadia

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.mejorocadadia.ui.navigation.MejoroNavHost
import com.mejorocadadia.ui.theme.MejoroCadaDiaTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity principal de la aplicación.
 * 
 * Usa Jetpack Compose para la UI y Navigation Compose para la navegación.
 * También se encarga de solicitar el permiso de notificaciones en Android 13+.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // El permiso fue otorgado o denegado
        // Las notificaciones se programan de todas formas en MejoroCadaDiaApp
        // pero solo se mostrarán si el permiso está otorgado
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Solicitar permiso de notificaciones en Android 13+
        requestNotificationPermission()
        
        setContent {
            MejoroCadaDiaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    MejoroNavHost()
                }
            }
        }
    }

    /**
     * Solicita el permiso de notificaciones en Android 13 (API 33) o superior.
     */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permiso ya otorgado
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // El usuario ya denegó el permiso antes, pero no marcó "No preguntar de nuevo"
                    // Podríamos mostrar un diálogo explicando por qué necesitamos el permiso
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    // Solicitar permiso
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
}

