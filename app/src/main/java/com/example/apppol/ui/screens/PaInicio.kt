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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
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
import com.example.apppol.R
import com.example.apppol.ui.components.BarraNavegacionInferior
import com.example.apppol.ui.viewmodels.MainViewModel

@Composable
fun PantallaIn(
    viewModel: MainViewModel,
    onNavegarProgreso: () -> Unit = {},
    onNavegarAsignaturas: () -> Unit = {},
    onNavegarConsultas: () -> Unit = {},
    onNavegarEvaluaciones: () -> Unit = {}
) {
    val nombreUsuario by viewModel.nombreUsuario.collectAsState()
    val comunicadoTitulo by viewModel.comunicadoTitulo.collectAsState()
    val comunicadoCuerpo by viewModel.comunicadoCuerpo.collectAsState()
    val comunicadoAutor by viewModel.comunicadoAutor.collectAsState()
    val context = LocalContext.current

    var enterado by remember(comunicadoCuerpo) { mutableStateOf(false) }

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val formaRecta = RoundedCornerShape(6.dp)

    LaunchedEffect(Unit) {
        viewModel.cargarMensajes()
    }

    Scaffold(
        bottomBar = {
            BarraNavegacionInferior(viewModel = viewModel)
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
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                // Cabecera Institucional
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
                        Column {
                            Text(
                                text = "FUNCIONARIO EN FORMACIÓN",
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
                                text = "Plataforma Académica Institucional",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // PIZARRA INTERACTIVA DE COMUNICADO INSTITUCIONAL
                Surface(
                    shape = formaRecta,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, verdeInstitucional),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = verdeInstitucional,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = comunicadoTitulo.trim(),
                                    fontWeight = FontWeight.Bold,
                                    color = verdeInstitucional,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Por: ${comunicadoAutor.trim()}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF5A6861)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = comunicadoCuerpo,
                            fontSize = 13.sp,
                            color = Color(0xFF1E2923)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    enterado = true
                                    Toast.makeText(context, "Acuse de recibo registrado", Toast.LENGTH_SHORT).show()
                                },
                                enabled = !enterado,
                                shape = formaRecta,
                                border = BorderStroke(1.dp, verdeInstitucional),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = verdeInstitucional,
                                    disabledContainerColor = verdeInstitucional,
                                    disabledContentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Text(
                                    text = if (enterado) "¡ENTERADO!" else "Marcar Enterado",
                                    fontSize = 11.sp,
                                    fontWeight = if (enterado) FontWeight.Bold else FontWeight.SemiBold,
                                    letterSpacing = if (enterado) 0.5.sp else 0.sp
                                )
                            }

                            TextButton(
                                onClick = onNavegarConsultas,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Consultar al Docente",
                                    fontSize = 11.sp,
                                    color = verdeInstitucional,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "MÓDULOS DE ESTUDIO",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF4A5851)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BotonAccesoRapido(
                        titulo = "Avance Académico",
                        icono = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f),
                        onClick = onNavegarProgreso
                    )
                    BotonAccesoRapido(
                        titulo = "Asignaturas",
                        icono = Icons.Default.Book,
                        modifier = Modifier.weight(1f),
                        onClick = onNavegarAsignaturas
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BotonAccesoRapido(
                        titulo = "Consultas Docente",
                        icono = Icons.Default.Email,
                        modifier = Modifier.weight(1f),
                        onClick = onNavegarConsultas
                    )
                    BotonAccesoRapido(
                        titulo = "Evaluaciones",
                        icono = Icons.Default.Star,
                        modifier = Modifier.weight(1f),
                        onClick = onNavegarEvaluaciones
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun BotonAccesoRapido(
    titulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(84.dp),
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCFD8D3))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icono, contentDescription = null, tint = Color(0xFF134E34), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = titulo, fontSize = 12.sp, color = Color(0xFF1E2923), fontWeight = FontWeight.SemiBold)
        }
    }
}