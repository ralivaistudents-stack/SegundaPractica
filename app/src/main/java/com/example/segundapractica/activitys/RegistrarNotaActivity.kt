package com.example.segundapractica.activitys

import android.Manifest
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
import androidx.core.content.ContextCompat
import com.example.segundapractica.data.modelos.Nota
import com.example.segundapractica.data.repository.AgendaRepository
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarNotaActivity(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { AgendaRepository(context) }
    val scope = rememberCoroutineScope()

    var tabSeleccionado by remember { mutableIntStateOf(0) }
    val tabs = listOf("Nueva Nota", "Mis Notas")

    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("General") }
    var expandirCategoria by remember { mutableStateOf(false) }
    var cargandoGuardar by remember { mutableStateOf(false) }
    var escuchandoTitulo by remember { mutableStateOf(false) }
    var escuchandoContenido by remember { mutableStateOf(false) }

    var notas by remember { mutableStateOf<List<Nota>>(emptyList()) }
    var cargandoNotas by remember { mutableStateOf(false) }
    var notaAEditar by remember { mutableStateOf<Nota?>(null) }

    val opcionesCategoria = listOf("General", "Importante", "Recordatorio", "Idea", "Otro")

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    DisposableEffect(Unit) { onDispose { speechRecognizer.destroy() } }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun iniciarVoz(onResult: (String) -> Unit, onEscuchando: (Boolean) -> Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        onEscuchando(true)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("es", "MX").toString())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle) {
                val res = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!res.isNullOrEmpty()) onResult(res[0])
                onEscuchando(false)
            }
            override fun onError(error: Int) { onEscuchando(false) }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer.startListening(intent)
    }

    fun cargarNotas() {
        scope.launch {
            cargandoNotas = true
            try {
                notas = repository.getNotas()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                cargandoNotas = false
            }
        }
    }

    LaunchedEffect(tabSeleccionado) { if (tabSeleccionado == 1) cargarNotas() }

    // Edit dialog
    if (notaAEditar != null) {
        EditarNotaDialog(
            nota = notaAEditar!!,
            onDismiss = { notaAEditar = null },
            onGuardar = { notaEditada ->
                val id = notaAEditar!!.id
                notaAEditar = null
                if (id != null) {
                    scope.launch {
                        try {
                            repository.actualizarNota(id, notaEditada)
                            cargarNotas()
                            Toast.makeText(context, "✅ Nota actualizada", Toast.LENGTH_SHORT).show()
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
                title = { Text("Notas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    if (tabSeleccionado == 1) {
                        IconButton(onClick = { cargarNotas() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            TabRow(selectedTabIndex = tabSeleccionado) {
                tabs.forEachIndexed { index, label ->
                    Tab(selected = tabSeleccionado == index, onClick = { tabSeleccionado = index }, text = { Text(label) })
                }
            }

            when (tabSeleccionado) {
                0 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = { titulo = it },
                            label = { Text("Título de la nota *") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Note, contentDescription = null) }
                        )
                        IconButton(
                            onClick = { iniciarVoz(onResult = { titulo = it }, onEscuchando = { escuchandoTitulo = it }) },
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                if (escuchandoTitulo) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Voz título",
                                tint = if (escuchandoTitulo) Color(0xFFE53935) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (escuchandoTitulo) Text("🎤 Escuchando título...", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE53935))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contenido,
                            onValueChange = { contenido = it },
                            label = { Text("Contenido de la nota") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 4, maxLines = 8
                        )
                        IconButton(
                            onClick = { iniciarVoz(onResult = { contenido = it }, onEscuchando = { escuchandoContenido = it }) },
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                if (escuchandoContenido) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Voz contenido",
                                tint = if (escuchandoContenido) Color(0xFFE53935) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (escuchandoContenido) Text("🎤 Escuchando contenido...", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE53935))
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
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            if (titulo.isBlank()) {
                                Toast.makeText(context, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            cargandoGuardar = true
                            scope.launch {
                                try {
                                    repository.crearNota(Nota(tituloNota = titulo, contenidoNota = contenido, categoriaNota = categoria))
                                    Toast.makeText(context, "✅ Nota guardada", Toast.LENGTH_SHORT).show()
                                    titulo = ""; contenido = ""; categoria = "General"
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    cargandoGuardar = false
                                }
                            }
                        },
                        enabled = !cargandoGuardar,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (cargandoGuardar) "Guardando..." else "💾 Guardar Nota", fontWeight = FontWeight.Bold) }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) { Text("Cancelar") }
                }

                1 -> when {
                    cargandoNotas -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    notas.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📝", style = MaterialTheme.typography.displayMedium)
                            Text("No hay notas guardadas", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        }
                    }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notas, key = { it.id ?: it.tituloNota }) { nota ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(nota.tituloNota, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        if (nota.contenidoNota.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(nota.contenidoNota, style = MaterialTheme.typography.bodySmall, maxLines = 3, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("📂 ${nota.categoriaNota}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { notaAEditar = nota }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                                    }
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
fun EditarNotaDialog(nota: Nota, onDismiss: () -> Unit, onGuardar: (Nota) -> Unit) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf(nota.tituloNota) }
    var contenido by remember { mutableStateOf(nota.contenidoNota) }
    var categoria by remember { mutableStateOf(nota.categoriaNota) }
    var expandirCategoria by remember { mutableStateOf(false) }
    val opcionesCategoria = listOf("General", "Importante", "Recordatorio", "Idea", "Otro")

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
                Text("Editar Nota", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = titulo, onValueChange = { titulo = it }, label = { Text("Título *") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = contenido, onValueChange = { contenido = it }, label = { Text("Contenido") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 3, maxLines = 6
                )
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
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (titulo.isBlank()) {
                                Toast.makeText(context, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            onGuardar(nota.copy(tituloNota = titulo, contenidoNota = contenido, categoriaNota = categoria))
                        },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)
                    ) { Text("Guardar") }
                }
            }
        }
    }
}
