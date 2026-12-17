package com.example.apppol.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.apppol.ui.components.BarraNavegacionInferior
import com.example.apppol.ui.viewmodels.MainViewModel
import java.io.File

fun abrirArchivoLocal(context: Context, rutaLocal: String) {
    try {
        val archivo = File(rutaLocal)
        val extension = archivo.extension.lowercase()
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "*/*"
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", archivo)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(Intent.createChooser(intent, "Abrir archivo con..."))
    } catch (e: Exception) {
        Toast.makeText(context, "Guardado en Descargas/AulaPolicial (${File(rutaLocal).name})", Toast.LENGTH_LONG).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMaCo(
    viewModel: MainViewModel,
    soloOffline: Boolean = false,
    onVolver: () -> Unit = {}
) {
    val esDocente by viewModel.esDocente.collectAsState()
    val listaMateriales by viewModel.listaMateriales.collectAsState()
    val materialesOffline by viewModel.materialesOffline.collectAsState()
    val progreso by viewModel.progreso.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val formaRecta = RoundedCornerShape(6.dp)
    val formaCampo = RoundedCornerShape(10.dp)

    var tabSeleccionada by remember { mutableStateOf(if (soloOffline) 1 else 0) }
    var nuevoTitulo by remember { mutableStateOf("") }
    var nuevaUnidad by remember { mutableStateOf("") }
    var nuevoRamo by remember { mutableStateOf("Procedimientos Policiales II") }
    var ramoExpandido by remember { mutableStateOf(false) }
    val ramosDisponibles = listOf(
        "Procedimientos Policiales II",
        "Derechos Humanos y Uso de la Fuerza",
        "Derecho Penal y Procesal",
        "Admin. y Gestión en Seguridad Pública"
    )
    var nuevaDescripcion by remember { mutableStateOf("") }
    var archivoSeleccionadoNombre by remember { mutableStateOf("") }
    var archivoSeleccionadoUri by remember { mutableStateOf<Uri?>(null) }

    val selectorArchivoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            archivoSeleccionadoUri = uri
            var nombre = "documento_academico.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    nombre = cursor.getString(nameIndex)
                }
            }
            archivoSeleccionadoNombre = nombre
            if (nuevoTitulo.isBlank()) {
                nuevoTitulo = nombre.substringBeforeLast(".")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cargarMaterialesOffline(context)
        if (!soloOffline) {
            viewModel.cargarMateriales()
            if (!esDocente) viewModel.cargarProgreso()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            soloOffline -> "Biblioteca Offline"
                            esDocente -> "Gestión de Material Académico"
                            else -> "Repositorio de Estudio"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            if (!esDocente && !soloOffline) {
                BarraNavegacionInferior(viewModel = viewModel)
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = fondoMarfil
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (!esDocente && !soloOffline) {
                    TabRow(
                        selectedTabIndex = tabSeleccionada,
                        containerColor = Color.White,
                        contentColor = verdeInstitucional,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Tab(selected = tabSeleccionada == 0, onClick = { tabSeleccionada = 0 }, text = { Text("En Línea (${listaMateriales.size})") })
                        Tab(selected = tabSeleccionada == 1, onClick = { tabSeleccionada = 1 }, text = { Text("Descargados (${materialesOffline.size})") })
                    }
                }

                // FORMULARIO DOCENTE CON SUBIDA MULTIPART DIRECTA A DJANGO
                if (esDocente && !soloOffline) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        shape = formaRecta,
                        color = Color.White,
                        border = BorderStroke(1.dp, bordeSuave)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Publicar Documento en Unidad", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = verdeInstitucional)

                            OutlinedTextField(
                                value = nuevoTitulo,
                                onValueChange = { nuevoTitulo = it },
                                label = { Text("Título del documento") },
                                shape = formaCampo,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = nuevaUnidad,
                                    onValueChange = { nuevaUnidad = it },
                                    label = { Text("Unidad (Ej: Unidad 1)") },
                                    shape = formaCampo,
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                ExposedDropdownMenuBox(
                                    expanded = ramoExpandido,
                                    onExpandedChange = { ramoExpandido = !ramoExpandido },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = nuevoRamo,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Asignatura") },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = ramoExpandido)
                                        },
                                        shape = formaCampo,
                                        singleLine = true,
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = ramoExpandido,
                                        onDismissRequest = { ramoExpandido = false }
                                    ) {
                                        ramosDisponibles.forEach { opcion ->
                                            DropdownMenuItem(
                                                text = { Text(opcion, fontSize = 13.sp) },
                                                onClick = {
                                                    nuevoRamo = opcion
                                                    ramoExpandido = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = nuevaDescripcion,
                                onValueChange = { nuevaDescripcion = it },
                                label = { Text("Descripción breve del contenido") },
                                shape = formaCampo,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedButton(
                                onClick = {
                                    selectorArchivoLauncher.launch(arrayOf("*/*"))
                                },
                                shape = formaRecta,
                                border = BorderStroke(1.dp, verdeInstitucional),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, tint = verdeInstitucional, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (archivoSeleccionadoNombre.isNotBlank()) "Archivo: $archivoSeleccionadoNombre" else "Seleccionar Archivo del Dispositivo (PDF, Foto, etc.)",
                                    color = verdeInstitucional,
                                    fontSize = 12.sp
                                )
                            }

                            if (isLoading) {
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = verdeInstitucional, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Subiendo archivo al servidor...", fontSize = 12.sp, color = verdeInstitucional)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (nuevoTitulo.isNotBlank() && nuevaUnidad.isNotBlank() && archivoSeleccionadoUri != null) {
                                            viewModel.subirMaterialConArchivo(
                                                context = context,
                                                uriArchivo = archivoSeleccionadoUri,
                                                titulo = nuevoTitulo,
                                                unidad = nuevaUnidad,
                                                ramo = nuevoRamo,
                                                descripcion = nuevaDescripcion.ifBlank { "Material oficial de cátedra" }
                                            ) { exito, mensaje ->
                                                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                                if (exito) {
                                                    nuevoTitulo = ""
                                                    nuevaUnidad = ""
                                                    nuevaDescripcion = ""
                                                    archivoSeleccionadoNombre = ""
                                                    archivoSeleccionadoUri = null
                                                }
                                            }
                                        } else {
                                            Toast.makeText(context, "Completa Título, Unidad y selecciona un archivo", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = formaRecta,
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SUBIR MATERIAL A LA PLATAFORMA", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // LISTA EN LÍNEA
                if (tabSeleccionada == 0 && !soloOffline) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listaMateriales) { material ->
                            val yaCompletado = progreso.idsCompletados.contains(material.id)

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = formaRecta,
                                color = Color.White,
                                border = BorderStroke(1.dp, bordeSuave)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "${material.unidad.orEmpty().uppercase()} • ${material.ramo.orEmpty()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = verdeInstitucional
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = material.titulo.orEmpty(),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E2923)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = material.descripcion.orEmpty(), fontSize = 13.sp, color = Color(0xFF4A5851))

                                    if (!esDocente) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    Toast.makeText(context, "Descargando archivo...", Toast.LENGTH_SHORT).show()
                                                    viewModel.descargarMaterialOffline(context, material) { descargado ->
                                                        if (descargado != null) {
                                                            Toast.makeText(context, "Descargado en el teléfono y Biblioteca Offline", Toast.LENGTH_SHORT).show()
                                                            abrirArchivoLocal(context, descargado.rutaLocal)
                                                        } else {
                                                            Toast.makeText(context, "Este archivo antiguo no tiene adjunto; sube uno nuevo.", Toast.LENGTH_LONG).show()
                                                        }
                                                    }
                                                },
                                                shape = formaRecta,
                                                border = BorderStroke(1.dp, verdeInstitucional),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = verdeInstitucional)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Descargar", fontSize = 12.sp, color = verdeInstitucional)
                                            }

                                            Button(
                                                onClick = {
                                                    viewModel.marcarMaterialCompletado(material.id) { ok ->
                                                        if (ok) Toast.makeText(context, "Avance registrado", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                enabled = !yaCompletado,
                                                shape = formaRecta,
                                                colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (yaCompletado) "Estudiado" else "Completar", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // LISTA OFFLINE
                    if (materialesOffline.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(44.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No hay documentos descargados.", color = Color.Gray, fontSize = 13.sp)
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(materialesOffline) { item ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = formaRecta,
                                    color = Color.White,
                                    border = BorderStroke(1.dp, verdeInstitucional)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(text = "${item.unidad.uppercase()} • DISPONIBLE OFFLINE", fontSize = 11.sp, color = verdeInstitucional, fontWeight = FontWeight.Bold)
                                        Text(text = item.titulo, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text(text = item.descripcion, fontSize = 13.sp, color = Color(0xFF4A5851))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { abrirArchivoLocal(context, item.rutaLocal) },
                                            shape = formaRecta,
                                            colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Abrir Archivo", fontSize = 12.sp)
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
}