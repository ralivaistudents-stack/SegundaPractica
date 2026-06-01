package com.example.segundapractica.activitys

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.segundapractica.data.modelos.Tarea
import com.example.segundapractica.data.repository.AgendaRepository
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdministrarActividadesActivity(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { AgendaRepository(context) }
    val scope = rememberCoroutineScope()

    var tareas by remember { mutableStateOf<List<Tarea>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }
    var tareaAEliminar by remember { mutableStateOf<Tarea?>(null) }
    var tareaAEditar by remember { mutableStateOf<Tarea?>(null) }

    fun cargar() {
        scope.launch {
            cargando = true
            try {
                tareas = repository.getTareas()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) { cargar() }

    // Delete dialog
    if (mostrarDialogoEliminar && tareaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("Eliminar Actividad") },
            text = { Text("¿Deseas eliminar esta actividad?\n\"${tareaAEliminar!!.tituloTarea}\"") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = tareaAEliminar!!.id
                        mostrarDialogoEliminar = false
                        tareaAEliminar = null
                        if (id != null) {
                            scope.launch {
                                try {
                                    repository.eliminarTarea(id)
                                    tareas = tareas.filter { it.id != id }
                                    Toast.makeText(context, "✅ Actividad eliminada", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) { Text("Sí") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminar = false }) { Text("No") }
            }
        )
    }

    // Edit dialog
    if (tareaAEditar != null) {
        EditarTareaDialog(
            tarea = tareaAEditar!!,
            onDismiss = { tareaAEditar = null },
            onGuardar = { tareaEditada ->
                val id = tareaAEditar!!.id
                tareaAEditar = null
                if (id != null) {
                    scope.launch {
                        try {
                            repository.actualizarTarea(id, tareaEditada)
                            cargar()
                            Toast.makeText(context, "✅ Actividad actualizada", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administrar Mis Actividades", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { cargar() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        when {
            cargando -> Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            tareas.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", style = MaterialTheme.typography.displayMedium)
                    Text("Sin actividades", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Agrega actividades desde el menú principal", textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "Total: ${tareas.size} actividad${if (tareas.size != 1) "es" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(tareas, key = { it.id ?: it.tituloTarea }) { tarea ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tarea.tituloTarea, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                if (tarea.fechaActividad.isNotBlank()) {
                                    Text("📅 ${tarea.fechaActividad} ${tarea.horaActividad}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text("${tarea.categoriaTarea} · ${tarea.prioridadTarea}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                IconButton(onClick = { tareaAEditar = tarea }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { tareaAEliminar = tarea; mostrarDialogoEliminar = true }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFE53935))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarTareaDialog(
    tarea: Tarea,
    onDismiss: () -> Unit,
    onGuardar: (Tarea) -> Unit
) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf(tarea.tituloTarea) }
    var descripcion by remember { mutableStateOf(tarea.descripcionTarea) }
    var categoria by remember { mutableStateOf(tarea.categoriaTarea) }
    var prioridad by remember { mutableStateOf(tarea.prioridadTarea) }
    var fecha by remember { mutableStateOf(tarea.fechaActividad) }
    var hora by remember { mutableStateOf(tarea.horaActividad) }
    var expandirCategoria by remember { mutableStateOf(false) }
    var expandirPrioridad by remember { mutableStateOf(false) }

    val cal = remember { Calendar.getInstance() }
    val opcionesCategoria = listOf("Trabajo", "Estudio", "Hogar", "Personal", "Salud", "Otro")
    val opcionesPrioridad = listOf("Alta", "Media", "Baja")

    val datePicker = DatePickerDialog(context, { _, y, m, d ->
        fecha = String.format("%02d/%02d/%04d", d, m + 1, y)
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))

    val timePicker = TimePickerDialog(context, { _, h, m ->
        hora = String.format("%02d:%02d", h, m)
    }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true)

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Editar Actividad", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2, maxLines = 4
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (fecha.isBlank()) "Fecha" else fecha,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha") },
                        trailingIcon = {
                            IconButton(onClick = { datePicker.show() }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null)
                            }
                        },
                        modifier = Modifier.weight(1f).padding(end = 5.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = if (hora.isBlank()) "Hora" else hora,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hora") },
                        trailingIcon = {
                            IconButton(onClick = { timePicker.show() }) {
                                Icon(Icons.Default.AccessTime, contentDescription = null)
                            }
                        },
                        modifier = Modifier.weight(1f).padding(start = 5.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ExposedDropdownMenuBox(expanded = expandirCategoria, onExpandedChange = { expandirCategoria = !expandirCategoria }) {
                    OutlinedTextField(
                        value = categoria, onValueChange = {}, readOnly = true, label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirCategoria) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = expandirCategoria, onDismissRequest = { expandirCategoria = false }) {
                        opcionesCategoria.forEach { op -> DropdownMenuItem(text = { Text(op) }, onClick = { categoria = op; expandirCategoria = false }) }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                ExposedDropdownMenuBox(expanded = expandirPrioridad, onExpandedChange = { expandirPrioridad = !expandirPrioridad }) {
                    OutlinedTextField(
                        value = prioridad, onValueChange = {}, readOnly = true, label = { Text("Prioridad") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirPrioridad) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = expandirPrioridad, onDismissRequest = { expandirPrioridad = false }) {
                        opcionesPrioridad.forEach { op -> DropdownMenuItem(text = { Text(op) }, onClick = { prioridad = op; expandirPrioridad = false }) }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            if (titulo.isBlank()) {
                                Toast.makeText(context, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            onGuardar(tarea.copy(
                                tituloTarea = titulo, descripcionTarea = descripcion,
                                categoriaTarea = categoria, prioridadTarea = prioridad,
                                fechaActividad = fecha, horaActividad = hora
                            ))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Guardar") }
                }
            }
        }
    }
}
