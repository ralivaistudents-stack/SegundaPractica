package com.example.segundapractica.activitys

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.segundapractica.config.RetrofitInstance
import com.example.segundapractica.data.modelos.Tarea
import com.example.segundapractica.notifications.NotificationHelper
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarActividadActivity(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Personal") }
    var prioridad by remember { mutableStateOf("Media") }
    var fechaSeleccionada by remember { mutableStateOf("") }
    var horaSeleccionada by remember { mutableStateOf("") }
    var expandirCategoria by remember { mutableStateOf(false) }
    var expandirPrioridad by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }

    val calendarSeleccionado = remember { Calendar.getInstance() }
    val opcionesCategoria = listOf("Trabajo", "Estudio", "Hogar", "Personal", "Salud", "Otro")
    val opcionesPrioridad = listOf("Alta", "Media", "Baja")

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendarSeleccionado.set(year, month, dayOfMonth)
            fechaSeleccionada = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
        },
        calendarSeleccionado.get(Calendar.YEAR),
        calendarSeleccionado.get(Calendar.MONTH),
        calendarSeleccionado.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            calendarSeleccionado.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendarSeleccionado.set(Calendar.MINUTE, minute)
            calendarSeleccionado.set(Calendar.SECOND, 0)
            horaSeleccionada = String.format("%02d:%02d", hourOfDay, minute)
        },
        calendarSeleccionado.get(Calendar.HOUR_OF_DAY),
        calendarSeleccionado.get(Calendar.MINUTE),
        true
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Actividad", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título de la actividad *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (fechaSeleccionada.isBlank()) "Seleccionar fecha" else fechaSeleccionada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fecha") },
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Fecha", modifier = Modifier.size(20.dp))
                        }
                    },
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = if (horaSeleccionada.isBlank()) "Hora" else horaSeleccionada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hora") },
                    trailingIcon = {
                        IconButton(onClick = { timePickerDialog.show() }) {
                            Icon(Icons.Default.AccessTime, contentDescription = "Hora", modifier = Modifier.size(20.dp))
                        }
                    },
                    modifier = Modifier.weight(1f).padding(start = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expandirCategoria,
                onExpandedChange = { expandirCategoria = !expandirCategoria }
            ) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirCategoria) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandirCategoria,
                    onDismissRequest = { expandirCategoria = false }
                ) {
                    opcionesCategoria.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = { categoria = opcion; expandirCategoria = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expandirPrioridad,
                onExpandedChange = { expandirPrioridad = !expandirPrioridad }
            ) {
                OutlinedTextField(
                    value = prioridad,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Prioridad") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirPrioridad) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandirPrioridad,
                    onDismissRequest = { expandirPrioridad = false }
                ) {
                    opcionesPrioridad.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = { prioridad = opcion; expandirPrioridad = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (titulo.isBlank()) {
                        Toast.makeText(context, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    cargando = true
                    val tarea = Tarea(
                        tituloTarea = titulo,
                        descripcionTarea = descripcion,
                        categoriaTarea = categoria,
                        prioridadTarea = prioridad,
                        fechaActividad = fechaSeleccionada,
                        horaActividad = horaSeleccionada
                    )
                    scope.launch {
                        try {
                            val response = RetrofitInstance.apiService.crearTarea(tarea)
                            if (response.isSuccessful) {
                                if (fechaSeleccionada.isNotBlank() && horaSeleccionada.isNotBlank()) {
                                    val tareaIdTemp = System.currentTimeMillis().toString()
                                    NotificationHelper.programarNotificacionesActividad(
                                        context, tareaIdTemp, titulo, calendarSeleccionado.timeInMillis
                                    )
                                    Toast.makeText(context, "✅ Actividad guardada con notificaciones programadas", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "✅ Actividad guardada exitosamente", Toast.LENGTH_SHORT).show()
                                }
                                titulo = ""; descripcion = ""; categoria = "Personal"
                                prioridad = "Media"; fechaSeleccionada = ""; horaSeleccionada = ""
                                onNavigateBack()
                            } else {
                                Toast.makeText(context, "Error al guardar: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            cargando = false
                        }
                    }
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (cargando) "Guardando..." else "💾 Guardar Actividad",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Cancelar")
            }
        }
    }
}
