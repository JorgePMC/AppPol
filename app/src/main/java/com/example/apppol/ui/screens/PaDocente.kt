package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import com.example.apppol.R
import com.example.apppol.ui.viewmodels.MainViewModel

@Composable
fun PantallaDocente(
    viewModel: MainViewModel,
    onNavegarConsultas: () -> Unit,
    onNavegarMaterial: () -> Unit,
    onNavegarAsignaturas: () -> Unit,
    onNavegarPerfil: () -> Unit
) {
    val nombreUsuario by viewModel.nombreUsuario.collectAsState()
    val context = LocalContext.current

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val formaRecta = RoundedCornerShape(6.dp)
    val formaCampo = RoundedCornerShape(10.dp)

    var tituloAviso by remember { mutableStateOf("") }
    var mensajeAviso by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = fondoMarfil
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Cabecera Institucional Docente
            Surface(
                shape = formaRecta,
                color = verdeInstitucional,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_carabineros),
                        contentDescription = "Logo",
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GESTIÓN ACADÉMICA DOCENTE",
                            color = Color(0xFFB7D8C7),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nombreUsuario,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Academia de Ciencias Policiales",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onNavegarPerfil) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil", tint = Color.White)
                    }
                }
            }

            Text(
                text = "OPERACIONES ACADÉMICAS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Color(0xFF4A5851)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BotonOpcionDocente(
                    titulo = "Responder\nConsultas",
                    icono = Icons.Default.Email,
                    modifier = Modifier.weight(1f),
                    onClick = onNavegarConsultas
                )
                BotonOpcionDocente(
                    titulo = "Subir Archivo\nAcademico",
                    icono = Icons.Default.PlaylistAddCheck,
                    modifier = Modifier.weight(1f),
                    onClick = onNavegarMaterial
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BotonOpcionDocente(
                    titulo = "Cátedras\na Cargo",
                    icono = Icons.Default.Book,
                    modifier = Modifier.weight(1f),
                    onClick = onNavegarAsignaturas
                )
            }

            // REDACTOR DE COMUNICADO INSTITUCIONAL EN VIVO
            Surface(
                shape = formaRecta,
                color = Color.White,
                border = BorderStroke(1.dp, bordeSuave),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = verdeInstitucional)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Emitir Comunicado Institucional",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = verdeInstitucional
                        )
                    }
                    Text(
                        text = "Este mensaje actualizará inmediatamente la pizarra de inicio de todos los alumnos.",
                        fontSize = 12.sp,
                        color = Color(0xFF5A6861)
                    )

                    OutlinedTextField(
                        value = tituloAviso,
                        onValueChange = { tituloAviso = it },
                        label = { Text("Encabezado (Ej: Suspensión o Evaluación)") },
                        shape = formaCampo,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = mensajeAviso,
                        onValueChange = { mensajeAviso = it },
                        label = { Text("Redacte el comunicado oficial...") },
                        shape = formaCampo,
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (mensajeAviso.isNotBlank()) {
                                viewModel.publicarComunicadoInstitucional(tituloAviso, mensajeAviso) { ok ->
                                    val msg = if (ok) "Comunicado publicado en inicio de alumnos" else "Publicado localmente"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    tituloAviso = ""
                                    mensajeAviso = ""
                                }
                            } else {
                                Toast.makeText(context, "Escriba el contenido del comunicado", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = formaRecta,
                        colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("PUBLICAR EN PIZARRA INSTITUCIONAL", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun BotonOpcionDocente(
    titulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 108.dp),
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCFD8D3))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = Color(0xFF134E34),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = titulo,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF1E2923),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}