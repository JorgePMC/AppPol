package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apppol.ui.viewmodels.MainViewModel

data class PreguntaEval(
    val enunciado: String,
    val opciones: List<String>,
    val indiceCorrecto: Int
)

data class EvaluacionRamo(
    val id: Int,
    val ramo: String,
    val titulo: String,
    val duracion: String,
    val preguntas: List<PreguntaEval>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEvaluaciones(
    viewModel: MainViewModel,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val verdePrincipal = Color(0xFF1B6717)
    val ramosAprobados by viewModel.ramosEvaluados.collectAsState()
    var evaluacionActiva by remember { mutableStateOf<EvaluacionRamo?>(null) }
    val respuestasSeleccionadas = remember { mutableStateMapOf<Int, Int>() }

    val evaluacionesDisponibles = listOf(
        EvaluacionRamo(
            id = 1,
            ramo = "Procedimientos Policiales II",
            titulo = "Control de Identidad y Detención en Flagrancia",
            duracion = "15 min",
            preguntas = listOf(
                PreguntaEval(
                    "¿Cuál es el plazo máximo legal para realizar un control de identidad preventivo según la Ley 20.931?",
                    listOf("1 hora", "4 horas", "8 horas"),
                    0
                ),
                PreguntaEval(
                    "Ante una detención por flagrancia, ¿qué derecho debe informarse inmediatamente al imputado?",
                    listOf("Derecho a guardar silencio y contar con un abogado", "Solo el motivo de traslado", "Ninguno hasta llegar a fiscalía"),
                    0
                ),
                PreguntaEval(
                    "¿Qué documento debe levantarse al incautar evidencia en el sitio del suceso?",
                    listOf("Acta de Cadena de Custodia", "Boleta de citación simple", "Informe administrativo interno"),
                    0
                )
            )
        ),
        EvaluacionRamo(
            id = 2,
            ramo = "Derechos Humanos y Uso de la Fuerza",
            titulo = "Principios Básicos sobre el Empleo de la Fuerza",
            duracion = "10 min",
            preguntas = listOf(
                PreguntaEval(
                    "¿Cuáles son los tres principios rectores del uso de la fuerza policial?",
                    listOf("Legalidad, Necesidad y Proporcionalidad", "Rapidez, Contundencia y Reserva", "Jerarquía, Antigüedad y Mando"),
                    0
                ),
                PreguntaEval(
                    "¿En qué nivel del modelo de uso diferenciado de la fuerza se ubica la verbalización?",
                    listOf("Nivel preventivo / disuasivo antes del contacto físico", "Último recurso letal", "Solo en recintos cerrados"),
                    0
                )
            )
        ),
        EvaluacionRamo(
            id = 3,
            ramo = "Derecho Penal y Procesal",
            titulo = "Primeras Diligencias y Ministerio Público",
            duracion = "12 min",
            preguntas = listOf(
                PreguntaEval(
                    "¿Qué institución dirige de forma exclusiva la investigación de los hechos constitutivos de delito?",
                    listOf("Ministerio Público (Fiscalía)", "Defensoría Penal Pública", "Contraloría General"),
                    0
                ),
                PreguntaEval(
                    "¿Cuánto tiempo tiene la policía para poner a un detenido por flagrancia a disposición del juez de garantía?",
                    listOf("Máximo 24 horas", "Máximo 72 horas", "7 días hábiles"),
                    0
                )
            )
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(evaluacionActiva?.ramo ?: "Evaluaciones en Línea", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (evaluacionActiva != null) {
                            evaluacionActiva = null
                            respuestasSeleccionadas.clear()
                        } else {
                            onVolver()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val eval = evaluacionActiva
            if (eval == null) {
                Text(
                    text = "Selecciona una evaluación para rendirla y actualizar tu avance académico:",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                evaluacionesDisponibles.forEach { item ->
                    val notaAprobada = ramosAprobados[item.ramo]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notaAprobada != null) Color(0xFFE8F5E9) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.ramo,
                                    fontWeight = FontWeight.Bold,
                                    color = verdePrincipal,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (notaAprobada != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = verdePrincipal, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Nota $notaAprobada", fontWeight = FontWeight.Bold, color = verdePrincipal, fontSize = 13.sp)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = item.titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = "Duración estimada: ${item.duracion} • ${item.preguntas.size} preguntas", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    respuestasSeleccionadas.clear()
                                    evaluacionActiva = item
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = verdePrincipal),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (notaAprobada != null) "Volver a Rendir Evaluación" else "Iniciar Evaluación")
                            }
                        }
                    }
                }
            } else {
                eval.preguntas.forEachIndexed { idxPregunta, pregunta ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${idxPregunta + 1}. ${pregunta.enunciado}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            pregunta.opciones.forEachIndexed { idxOpcion, textoOpcion ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RadioButton(
                                        selected = respuestasSeleccionadas[idxPregunta] == idxOpcion,
                                        onClick = { respuestasSeleccionadas[idxPregunta] = idxOpcion },
                                        colors = RadioButtonDefaults.colors(selectedColor = verdePrincipal)
                                    )
                                    Text(text = textoOpcion, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (respuestasSeleccionadas.size < eval.preguntas.size) {
                            Toast.makeText(context, "Responde todas las preguntas antes de enviar", Toast.LENGTH_SHORT).show()
                        } else {
                            var correctas = 0
                            eval.preguntas.forEachIndexed { i, p ->
                                if (respuestasSeleccionadas[i] == p.indiceCorrecto) correctas++
                            }
                            val porcentaje = (correctas.toFloat() / eval.preguntas.size.toFloat())
                            val notaChilena = String.format("%.1f", 1.0f + (porcentaje * 6.0f))
                            viewModel.registrarEvaluacionCompletada(eval.ramo, notaChilena, porcentaje)
                            Toast.makeText(context, "Evaluación enviada. Nota obtenida: $notaChilena", Toast.LENGTH_LONG).show()
                            evaluacionActiva = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = verdePrincipal),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Finalizar y Enviar Evaluación", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
