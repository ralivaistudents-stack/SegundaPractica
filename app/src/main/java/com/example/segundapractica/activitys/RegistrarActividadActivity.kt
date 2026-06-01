package com.example.segundapractica.activitys

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.segundapractica.data.modelos.Tarea
import com.example.segundapractica.data.repository.AgendaRepository
import com.example.segundapractica.notifications.NotificationHelper
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarActividadActivity(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { AgendaRepository(context) }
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
    var escuchando by remember { mutableStateOf(false) }

    val calendarSeleccionado = remember { Calendar.getInstance() }
    val opcionesCategoria = listOf("Trabajo", "Estudio", "Hogar", "Personal", "Salud", "Otro")
    val opcionesPrioridad = listOf("Alta", "Media", "Baja")

    // Voice recognition
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            escuchando = true
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("es", "MX").toString())
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Dicta tu actividad...")
            }
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle) {
                    val res = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!res.isNullOrEmpty()) {
                        titulo = res[0]
                    }
                    escuchando = false
                }
                override fun onError(error: Int) { escuchando = false }
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            speechRecognizer.startListening(intent)
        } else {
            Toast.makeText(context, "Permiso de micrófono requerido", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose { speechRecognizer.destroy() }
    }

    fun iniciarEscucha() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            escuchando = true
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("es", "MX").toString())
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle) {
                    val res = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!res.isNullOrEmpty()) titulo = res[0]
                    escuchando = false
                }
                override fun onError(error: Int) { escuchando = false }
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            speechRecognizer.startListening(intent)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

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
            horaSeleccionada = String.format("%02d:%02d", hourOfDay, minute)
        },
        calendarSeleccionado.get(Calendar.HOUR_OF_DAY),
        calendarSeleccionado.get(Calendar.MINUTE),
        true
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agendar Actividad", fontWeight = FontWeight.Bold) },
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título de la actividad *") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                IconButton(
                    onClick = { iniciarEscucha() },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.CenterVertically)
                ) {
                    Icon(
                        if (escuchando) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Voz",
                        tint = if (escuchando) Color(0xFFE53935) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            if (escuchando) {
                Text("🎤 Escuchando...", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE53935))
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3, maxLines = 5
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

            Spacer(modifier = Modifier.height(12.dp))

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

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (titulo.isBlank()) {
                        Toast.makeText(context, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    cargando = true
                    val tarea = Tarea(
                        tituloTarea = titulo, descripcionTarea = descripcion,
                        categoriaTarea = categoria, prioridadTarea = prioridad,
                        fechaActividad = fechaSeleccionada, horaActividad = horaSeleccionada
                    )
                    scope.launch {
                        try {
                            repository.crearTarea(tarea)
                            if (fechaSeleccionada.isNotBlank() && horaSeleccionada.isNotBlank()) {
                                val tareaIdTemp = System.currentTimeMillis().toString()
                                NotificationHelper.programarNotificacionesActividad(
                                    context, tareaIdTemp, titulo, calendarSeleccionado.timeInMillis
                                )
                                Toast.makeText(context, "✅ Actividad guardada con notificaciones", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "✅ Actividad guardada", Toast.LENGTH_SHORT).show()
                            }
                            titulo = ""; descripcion = ""; categoria = "Personal"
                            prioridad = "Media"; fechaSeleccionada = ""; horaSeleccionada = ""
                            onNavigateBack()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            cargando = false
                        }
                    }
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (cargando) "Guardando..." else "💾 Guardar Actividad", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Cancelar")
            }
        }
    }
}
