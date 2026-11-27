package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apppol.R
import com.example.apppol.ui.viewmodels.MainViewModel

@Composable
fun PantallaInSe(
    viewModel: MainViewModel,
    onNavegarIndex: () -> Unit,
    onNavegarDocenteComplementario: () -> Unit,
    onNavegarRegistro: () -> Unit,
    onNavegarOffline: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val loginExitoso by viewModel.loginExitoso.collectAsState()
    val esDocente by viewModel.esDocente.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val formaCampo = RoundedCornerShape(10.dp)
    val formaBoton = RoundedCornerShape(6.dp)

    LaunchedEffect(Unit) {
        viewModel.cerrarSesion()
    }

    LaunchedEffect(loginExitoso) {
        if (loginExitoso) {
            if (esDocente) onNavegarDocenteComplementario() else onNavegarIndex()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = fondoMarfil
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Cabecera Institucional
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.logo_carabineros),
                    contentDescription = "Escudo Institucional",
                    modifier = Modifier.size(96.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "AULA VIRTUAL POLICIAL",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = verdeInstitucional
                )
                Text(
                    text = "Acceso Institucional Autenticado",
                    fontSize = 13.sp,
                    color = Color(0xFF5A6861)
                )
            }

            // Tarjeta de Credenciales Recta y Elegante
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.dp, bordeSuave)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Credenciales de Ingreso",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E2923)
                    )

                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo institucional") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = verdeInstitucional) },
                        shape = formaCampo,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = verdeInstitucional,
                            unfocusedBorderColor = bordeSuave,
                            focusedLabelColor = verdeInstitucional
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contraseña,
                        onValueChange = { contraseña = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = verdeInstitucional) },
                        trailingIcon = {
                            IconButton(onClick = { claveVisible = !claveVisible }) {
                                Icon(
                                    imageVector = if (claveVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = Color(0xFF5A6861)
                                )
                            }
                        },
                        visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = formaCampo,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = verdeInstitucional,
                            unfocusedBorderColor = bordeSuave,
                            focusedLabelColor = verdeInstitucional
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = verdeInstitucional,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    } else {
                        Button(
                            onClick = {
                                if (correo.isNotBlank() && contraseña.isNotBlank()) {
                                    viewModel.iniciarSesion(correo, contraseña) { error ->
                                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Ingrese su correo y contraseña", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = formaBoton,
                            colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("INGRESAR AL SISTEMA", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }

            // Acciones Secundarias
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNavegarRegistro,
                    shape = formaBoton,
                    border = BorderStroke(1.dp, verdeInstitucional),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("REGISTRAR NUEVA CUENTA", color = verdeInstitucional, fontWeight = FontWeight.SemiBold)
                }

                TextButton(
                    onClick = onNavegarOffline,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color(0xFF4A5851), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Acceder a Biblioteca Offline", color = Color(0xFF4A5851), fontSize = 13.sp)
                }
            }
        }
    }
}