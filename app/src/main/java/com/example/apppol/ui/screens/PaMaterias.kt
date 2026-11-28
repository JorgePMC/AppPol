package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apppol.ui.components.BarraNavegacionInferior
import com.example.apppol.ui.viewmodels.MainViewModel

data class MateriaItem(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val docente: String,
    val secciones: String,
    val unidades: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMa(
    viewModel: MainViewModel,
    onVolver: () -> Unit = {}
) {
    val esDocente by viewModel.esDocente.collectAsState()
    val materiales by viewModel.listaMateriales.collectAsState()
    val progreso by viewModel.progreso.collectAsState()
    val context = LocalContext.current

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val formaRecta = RoundedCornerShape(6.dp)

    LaunchedEffect(Unit) {
        viewModel.cargarMateriales()
        if (!esDocente) viewModel.cargarProgreso()
    }

    val listaMaterias = listOf(
        MateriaItem(1, "DER-201", "Derecho Penal y Procesal", "Capitán R. Morales", "Sección 001D", listOf("Unidad 1: Marco Constitucional", "Unidad 2: Código Procesal Penal")),
        MateriaItem(2, "POL-202", "Procedimientos Policiales II", "Capitán J. Martínez", "Sección 001D", listOf("Unidad 1: Control Preventivo de Identidad", "Unidad 2: Procedimiento de Detención")),
        MateriaItem(3, "DDHH-104", "Derechos Humanos y Uso de la Fuerza", "Mayor A. Soto", "Sección 001D", listOf("Unidad 1: Uso Gradual de la Fuerza", "Unidad 2: Protocolos de Intervención")),
        MateriaItem(4, "ADM-301", "Admin. y Gestión en Seguridad Pública", "Capitán P. Rodríguez", "Sección 003D", listOf("Unidad 1: Planificación Operativa", "Unidad 2: Logística Institucional"))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esDocente) "Cátedras a Cargo" else "Aula de Asignaturas",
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
            if (!esDocente) {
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
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Seleccione una cátedra para estudiar sus unidades y apuntes",
                    fontSize = 12.sp,
                    color = Color(0xFF5A6861)
                )

                listaMaterias.forEach { materia ->
                    var expandido by remember { mutableStateOf(materia.id == 2) }
                    val materialesDelRamo = materiales.filter {
                        it.ramo.orEmpty().contains(materia.nombre.take(12), ignoreCase = true)
                    }

                    Surface(
                        shape = formaRecta,
                        color = Color.White,
                        border = BorderStroke(1.dp, if (expandido) verdeInstitucional else bordeSuave),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandido = !expandido }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${materia.codigo} • ${materia.secciones}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = verdeInstitucional
                                    )
                                    Text(
                                        text = materia.nombre,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF1E2923)
                                    )
                                    Text(
                                        text = "Instructor: ${materia.docente}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF5A6861)
                                    )
                                }
                                Icon(
                                    imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = verdeInstitucional
                                )
                            }

                            AnimatedVisibility(visible = expandido) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = bordeSuave)

                                    Text(
                                        text = "PROGRAMA TEMÁTICO",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = verdeInstitucional
                                    )
                                    materia.unidades.forEach { unidad ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(verdeInstitucional)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = unidad, fontSize = 13.sp, color = Color(0xFF2B3831))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "MATERIAL DE ESTUDIO ASOCIADO (${materialesDelRamo.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = verdeInstitucional
                                    )

                                    if (materialesDelRamo.isEmpty()) {
                                        Surface(
                                            shape = formaRecta,
                                            color = fondoMarfil,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Aún no hay documentos subidos específicamente a esta cátedra. Revise el Repositorio General.",
                                                fontSize = 12.sp,
                                                color = Color(0xFF5A6861),
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    } else {
                                        materialesDelRamo.forEach { mat ->
                                            val visto = progreso.idsCompletados.contains(mat.id)
                                            Surface(
                                                shape = formaRecta,
                                                color = fondoMarfil,
                                                border = BorderStroke(1.dp, bordeSuave),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text(text = mat.titulo.orEmpty(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text(text = mat.descripcion.orEmpty(), fontSize = 12.sp, color = Color(0xFF4A5851))
                                                    if (!esDocente) {
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                            OutlinedButton(
                                                                onClick = {
                                                                    Toast.makeText(context, "Descargando...", Toast.LENGTH_SHORT).show()
                                                                    viewModel.descargarMaterialOffline(context, mat) { descargado ->
                                                                        if (descargado != null) {
                                                                            Toast.makeText(context, "Guardado en Descargas y Biblioteca Offline", Toast.LENGTH_SHORT).show()
                                                                            abrirArchivoLocal(context, descargado.rutaLocal)
                                                                        } else {
                                                                            Toast.makeText(context, "Archivo antiguo sin adjunto; sube uno nuevo.", Toast.LENGTH_LONG).show()
                                                                        }
                                                                    }
                                                                },
                                                                shape = formaRecta,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp), tint = verdeInstitucional)
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("Descargar", fontSize = 11.sp, color = verdeInstitucional)
                                                            }
                                                            Button(
                                                                onClick = {
                                                                    viewModel.marcarMaterialCompletado(mat.id) {
                                                                        Toast.makeText(context, "Unidad estudiada", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                },
                                                                enabled = !visto,
                                                                shape = formaRecta,
                                                                colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text(if (visto) "Estudiado" else "Marcar Visto", fontSize = 11.sp)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (esDocente) {
                                        OutlinedButton(
                                            onClick = {
                                                Toast.makeText(context, "Nómina de ${materia.secciones} verificada (32 alumnos activos)", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = formaRecta,
                                            border = BorderStroke(1.dp, verdeInstitucional),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(16.dp), tint = verdeInstitucional)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Consultar Nómina de Alumnos", color = verdeInstitucional, fontSize = 12.sp)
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