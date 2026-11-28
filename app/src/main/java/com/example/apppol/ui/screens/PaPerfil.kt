package com.example.apppol.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apppol.R
import com.example.apppol.ui.components.BarraNavegacionInferior
import com.example.apppol.ui.viewmodels.MainViewModel

@Composable
fun PantallaPe(
    viewModel: MainViewModel,
    onVolverInicio: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val nombreUsuario by viewModel.nombreUsuario.collectAsState()
    val correoUsuario by viewModel.correoUsuario.collectAsState()
    val esDocente by viewModel.esDocente.collectAsState()

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val rojoInstitucional = Color(0xFFB3261E)
    val formaRecta = RoundedCornerShape(6.dp)

    Scaffold(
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
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(modifier = Modifier.height(14.dp))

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
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (esDocente) "DOCENTE INSTITUCIONAL" else "ALUMNO",
                                color = Color(0xFFB7D8C7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nombreUsuario.trim().ifBlank { "ALUMNO" },
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ficha Personal en Plataforma",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Text(
                    text = "DATOS INSTITUCIONALES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF4A5851)
                )

                // Tarjeta de Información con borde sutil y esquinas rectas
                Surface(
                    shape = formaRecta,
                    color = Color.White,
                    border = BorderStroke(1.dp, bordeSuave),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ItemPerfil(
                            etiqueta = "Correo Electrónico",
                            valor = correoUsuario.trim().ifBlank { "No registrado" }
                        )
                        ItemPerfil(
                            etiqueta = "Institución",
                            valor = "Carabineros de Chile"
                        )
                        ItemPerfil(
                            etiqueta = "Estado",
                            valor = "Activo"
                        )
                    }
                }

                // Botón exclusivo para Docente con la estética de Inicio de Sesión
                if (esDocente) {
                    Button(
                        onClick = onVolverInicio,
                        shape = formaRecta,
                        colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "VOLVER AL INICIO",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        viewModel.cerrarSesion()
                        onCerrarSesion()
                    },
                    shape = formaRecta,
                    border = BorderStroke(1.dp, rojoInstitucional),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = rojoInstitucional
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cerrar Sesión",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ItemPerfil(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = Color(0xFF5A6861)
        )
        Text(
            text = valor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1E2923)
        )
    }
}