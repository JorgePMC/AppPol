package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConsultas(
    viewModel: MainViewModel,
    onVolver: () -> Unit = {}
) {
    val esDocente by viewModel.esDocente.collectAsState()
    val listaConsultas by viewModel.listaConsultas.collectAsState()
    val context = LocalContext.current

    val verdeInstitucional = Color(0xFF134E34)
    val verdeRespondido = Color(0xFFD4E7D0)
    val beigePendiente = Color(0xFFFFF3CD)
    val formaRecta = RoundedCornerShape(6.dp)

    var asignaturaText by remember { mutableStateOf("") }
    var mensajeText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.cargarMensajes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esDocente) "Panel Docente - Mensajes" else "Mensajería con Docente",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (!esDocente) {
                Text("Enviar mensaje al docente:", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = asignaturaText,
                    onValueChange = { asignaturaText = it },
                    label = { Text("Asignatura / Unidad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = mensajeText,
                    onValueChange = { mensajeText = it },
                    label = { Text("Escriba su mensaje...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (asignaturaText.isNotBlank() && mensajeText.isNotBlank()) {
                            viewModel.enviarMensaje(asignaturaText, mensajeText) { ok ->
                                if (ok) {
                                    asignaturaText = ""
                                    mensajeText = ""
                                    Toast.makeText(context, "Mensaje enviado al servidor", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Error al enviar mensaje", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = formaRecta,
                    colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Enviar Mensaje", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = if (esDocente) "Mensajes recibidos:" else "Historial de mensajes:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listaConsultas) { consulta ->
                    var respuestaInput by remember { mutableStateOf("") }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (consulta.respondido) verdeRespondido else beigePendiente
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (consulta.respondido) "RESPONDIDO" else "PENDIENTE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (consulta.respondido) Color(0xFF2E7D32) else Color(0xFF856404)
                            )
                            Text(text = "De: ${consulta.remitente_nombre}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(text = "Asignatura: ${consulta.asignatura}", fontSize = 13.sp)
                            Text(text = "\"${consulta.pregunta}\"", fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))

                            if (consulta.respondido) {
                                Text(
                                    text = "Respuesta Docente: ${consulta.respuesta}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1B5E20)
                                )
                            } else if (esDocente) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = respuestaInput,
                                    onValueChange = { respuestaInput = it },
                                    label = { Text("Escribir respuesta...") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = {
                                        if (respuestaInput.isNotBlank()) {
                                            viewModel.responderMensaje(consulta.id, respuestaInput) { ok ->
                                                if (ok) Toast.makeText(context, "Respuesta guardada en BD", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    shape = formaRecta,
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Responder", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}