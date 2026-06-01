package com.example.segundapractica.activitys

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.segundapractica.componentes.DashboardCard
import com.example.segundapractica.data.modelos.Tarea
import com.example.segundapractica.data.repository.AgendaRepository
import com.example.segundapractica.ui.theme.Primary
import com.example.segundapractica.ui.theme.PrimaryDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeActivity(
    onNavigateToRegistrarActividad: () -> Unit,
    onNavigateToVerActividades: () -> Unit,
    onNavigateToAdministrarActividades: () -> Unit,
    onNavigateToRegistrarNota: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { AgendaRepository(context) }
    val scope = rememberCoroutineScope()

    var fechaActual by remember { mutableStateOf("") }
    var horaActual by remember { mutableStateOf("") }
    var isOnline by remember { mutableStateOf(true) }
    var mostrarModalHoy by remember { mutableStateOf(false) }
    var tareasHoy by remember { mutableStateOf<List<Tarea>>(emptyList()) }
    var cargandoModal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            fechaActual = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("es", "MX"))
                .format(now).replaceFirstChar { it.uppercase() }
            horaActual = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now)
            isOnline = repository.isOnline()
            delay(1000)
        }
    }

    fun cargarTareasHoy() {
        scope.launch {
            cargandoModal = true
            try {
                tareasHoy = repository.getTareasHoy()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                cargandoModal = false
            }
        }
    }

    if (mostrarModalHoy) {
        Dialog(onDismissRequest = { mostrarModalHoy = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "📅 Actividades de Hoy",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = { mostrarModalHoy = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        fechaActual,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    when {
                        cargandoModal -> Box(
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                        tareasHoy.isEmpty() -> Text(
                            "No tienes actividades programadas para hoy.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tareasHoy.forEach { tarea ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                tarea.tituloTarea,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            if (tarea.horaActividad.isNotBlank()) {
                                                Text(
                                                    "🕐 ${tarea.horaActividad}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        val prioridadColor = when (tarea.prioridadTarea) {
                                            "Alta" -> Color(0xFFE53935)
                                            "Media" -> Color(0xFFFB8C00)
                                            else -> Color(0xFF43A047)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = prioridadColor.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                tarea.prioridadTarea,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = prioridadColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { mostrarModalHoy = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cerrar") }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Agenda Livaiz 1.0",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = fechaActual,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(
                                color = if (isOnline) Color(0xFF4CAF50) else Color(0xFFE53935),
                                shape = CircleShape
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isOnline) "🟢 Online" else "🔴 Offline",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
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
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "🕐 $horaActual",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(64.dp)
                            .clickable {
                                mostrarModalHoy = true
                                cargarTareasHoy()
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.25f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = "Ver actividades de hoy",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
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
                    title = "Agendar Actividad",
                    description = "Programa actividades con fecha, hora, prioridad y voz.",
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
                    title = "Administrar Mis Actividades",
                    description = "Edita o elimina tus actividades registradas.",
                    icon = Icons.Default.ManageAccounts,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    onClick = onNavigateToAdministrarActividades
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
