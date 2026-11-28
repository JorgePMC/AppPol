package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.ArrowBack
import com.example.apppol.ui.components.BarraNavegacionInferior
import com.example.apppol.ui.viewmodels.MainViewModel

data class CatalogoRamo(
    val nombre: String,
    val codigo: String,
    val creditos: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProgreso(
    viewModel: MainViewModel,
    onNavegarConsultas: () -> Unit = {},
    onNavegarAsignaturas: () -> Unit = {},
    onVolver: () -> Unit = {}
) {
    val context = LocalContext.current
    val nombreUsuario by viewModel.nombreUsuario.collectAsState()
    val progreso by viewModel.progreso.collectAsState()
    val materiales by viewModel.listaMateriales.collectAsState()
    val ramosEvaluados by viewModel.ramosEvaluados.collectAsState()
    val ramosInscritos by viewModel.ramosInscritos.collectAsState()

    val verdePrincipal = Color(0xFF1B6717)
    val verdeClaro = Color(0xFFC8E6C9)

    LaunchedEffect(Unit) {
        viewModel.cargarProgreso()
        viewModel.cargarMateriales()
    }

    val catalogoCompleto = listOf(
        CatalogoRamo("Procedimientos Policiales II", "POL-202", 6),
        CatalogoRamo("Derechos Humanos y Uso de la Fuerza", "DDHH-104", 5),
        CatalogoRamo("Derecho Penal y Procesal", "DER-201", 6),
        CatalogoRamo("Tránsito y Seguridad Vial", "TRA-301", 4),
        CatalogoRamo("Investigación Criminalística Básica", "CRIM-305", 5)
    )

    val listaInscritos = catalogoCompleto.filter { ramosInscritos.contains(it.nombre) }
    val listaPorInscribir = catalogoCompleto.filter { !ramosInscritos.contains(it.nombre) }

    // Cálculo real combinado: materiales completados en servidor + evaluaciones rendidas
    val totalActividades = (progreso.total + listaInscritos.size).coerceAtLeast(1)
    val actividadesCompletadas = progreso.completados + ramosEvaluados.size
    val porcentajeReal = (actividadesCompletadas.toFloat() / totalActividades.toFloat()).coerceIn(0f, 1f)
    val porcentajeEntero = (porcentajeReal * 100).toInt()
    val restantes = (totalActividades - actividadesCompletadas).coerceAtLeast(0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Avance Académico", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            BarraNavegacionInferior(viewModel = viewModel)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = verdePrincipal
                )
                Column {
                    Text(text = "¡Hola,", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = nombreUsuario,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                color = verdeClaro,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Sincronizado con Servidor (JWT)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            Text(text = "Progreso general de estudio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                            CircularProgressIndicator(
                                progress = { porcentajeReal },
                                modifier = Modifier.fillMaxSize(),
                                color = verdePrincipal,
                                strokeWidth = 10.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "$porcentajeEntero%", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text(text = "completado", fontSize = 11.sp)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).background(verdePrincipal))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "${progreso.completados}/${progreso.total} materiales", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).background(Color(0xFF2E7D32)))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "${ramosEvaluados.size}/${listaInscritos.size} evaluaciones", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).background(Color.Gray))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "$restantes pendientes", fontSize = 13.sp)
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { porcentajeReal },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = verdePrincipal
                    )
                }
            }

            // --- SECCIÓN RAMOS INSCRITOS CON AVANCE INDIVIDUAL ---
            Text(
                text = "Ramos Inscritos (${listaInscritos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            listaInscritos.forEach { ramo ->
                val matDelRamo = materiales.filter { it.ramo.equals(ramo.nombre, ignoreCase = true) }
                val matVistosRamo = matDelRamo.count { progreso.idsCompletados.contains(it.id) }
                val notaRamo = ramosEvaluados[ramo.nombre]

                val avanceRamo = when {
                    notaRamo != null && (matDelRamo.isEmpty() || matVistosRamo == matDelRamo.size) -> 1.0f
                    notaRamo != null -> 0.5f + (0.5f * (matVistosRamo.toFloat() / matDelRamo.size))
                    matDelRamo.isNotEmpty() -> 0.5f * (matVistosRamo.toFloat() / matDelRamo.size)
                    else -> 0.0f
                }
                val pctRamo = (avanceRamo * 100).toInt()

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = ramo.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "Código: ${ramo.codigo} • ${ramo.creditos} créditos", fontSize = 12.sp, color = Color.Gray)
                            }
                            if (pctRamo == 100) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = verdePrincipal)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Avance: $pctRamo%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = verdePrincipal
                            )
                            Text(
                                text = if (notaRamo != null) "Evaluación: Nota $notaRamo" else "Evaluación: Pendiente",
                                fontSize = 12.sp,
                                color = if (notaRamo != null) verdePrincipal else Color.DarkGray
                            )
                        }

                        LinearProgressIndicator(
                            progress = { avanceRamo },
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            color = verdePrincipal
                        )
                    }
                }
            }

            // --- SECCIÓN RAMOS DISPONIBLES POR INSCRIBIR ---
            if (listaPorInscribir.isNotEmpty()) {
                Text(
                    text = "Asignaturas Disponibles por Inscribir",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                listaPorInscribir.forEach { ramoNuevo ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = ramoNuevo.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(text = "${ramoNuevo.codigo} • ${ramoNuevo.creditos} créditos", fontSize = 12.sp, color = Color.Gray)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.inscribirRamo(ramoNuevo.nombre)
                                    Toast.makeText(context, "Ramo ${ramoNuevo.nombre} inscrito", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = verdePrincipal)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Inscribir", color = verdePrincipal, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}