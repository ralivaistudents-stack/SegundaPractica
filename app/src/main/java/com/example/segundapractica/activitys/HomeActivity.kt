package com.example.segundapractica.activitys

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.segundapractica.componentes.DashboardCard
import com.example.segundapractica.ui.theme.Primary
import com.example.segundapractica.ui.theme.PrimaryDark
import com.example.segundapractica.ui.theme.Tertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeActivity(
    onNavigateToRegistrarActividad: () -> Unit,
    onNavigateToVerActividades: () -> Unit,
    onNavigateToEliminarActividad: () -> Unit,
    onNavigateToRegistrarNota: () -> Unit,
    onNavigateToListaActividades: () -> Unit
) {
    val fechaActual = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("es", "MX")).format(Date())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Agenda Personal", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(
                            text = fechaActual.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(colors = listOf(PrimaryDark, Primary))
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Hola! 👋",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "¿Qué tienes planeado hoy?",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        )
                    }
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📅", fontSize = 28.sp)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Acciones rápidas",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                DashboardCard(
                    title = "Agregar Actividad",
                    description = "Programa actividades con fecha, hora y prioridad.",
                    icon = Icons.Default.Add,
                    iconTint = Primary,
                    onClick = onNavigateToRegistrarActividad
                )

                DashboardCard(
                    title = "Ver Actividades",
                    description = "Consulta todas tus actividades agendadas.",
                    icon = Icons.Default.CheckCircle,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    onClick = onNavigateToVerActividades
                )

                DashboardCard(
                    title = "Lista de Actividades",
                    description = "Vista completa de todas tus actividades.",
                    icon = Icons.Default.List,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    onClick = onNavigateToListaActividades
                )

                DashboardCard(
                    title = "Eliminar Actividades",
                    description = "Limpia tu agenda de actividades pasadas.",
                    icon = Icons.Default.Delete,
                    iconTint = Tertiary,
                    onClick = onNavigateToEliminarActividad
                )

                DashboardCard(
                    title = "Registrar Nota",
                    description = "Guarda ideas y recordatorios importantes.",
                    icon = Icons.Default.Edit,
                    iconTint = Color(0xFF00897B),
                    onClick = onNavigateToRegistrarNota
                )
            }
        }
    }
}
