package com.example.segundapractica

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.segundapractica.activitys.EliminarActividadActivity
import com.example.segundapractica.activitys.HomeActivity
import com.example.segundapractica.activitys.ListaActividadesActivity
import com.example.segundapractica.activitys.LoginActivity
import com.example.segundapractica.activitys.RegistrarActividadActivity
import com.example.segundapractica.activitys.RegistrarNotaActivity
import com.example.segundapractica.activitys.VerActividadesActivity
import com.example.segundapractica.notifications.NotificationHelper
import com.example.segundapractica.ui.theme.SegundaPracticaTheme

class MainActivity : FragmentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.crearCanalNotificacion(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            SegundaPracticaTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginActivity(
                                onAutenticacionExitosa = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("home") {
                            HomeActivity(
                                onNavigateToRegistrarActividad = { navController.navigate("registrar_actividad") },
                                onNavigateToVerActividades = { navController.navigate("ver_actividades") },
                                onNavigateToEliminarActividad = { navController.navigate("eliminar_actividad") },
                                onNavigateToRegistrarNota = { navController.navigate("registrar_nota") },
                                onNavigateToListaActividades = { navController.navigate("lista_actividades") }
                            )
                        }
                        composable("registrar_actividad") {
                            RegistrarActividadActivity(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("ver_actividades") {
                            VerActividadesActivity(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("eliminar_actividad") {
                            EliminarActividadActivity(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("registrar_nota") {
                            RegistrarNotaActivity(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("lista_actividades") {
                            ListaActividadesActivity(onNavigateBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
