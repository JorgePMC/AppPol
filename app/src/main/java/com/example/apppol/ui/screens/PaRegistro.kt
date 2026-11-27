package com.example.apppol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apppol.ui.viewmodels.MainViewModel

@Composable
fun PantallaRe(
    viewModel: MainViewModel,
    onNavReEx: () -> Unit,
    onVolver: () -> Unit
) {
    var rut by remember { mutableStateOf("") }
    var nombreCompleto by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var unidadReparticion by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("ESTUDIANTE") }

    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    val verdeInstitucional = Color(0xFF134E34)
    val fondoMarfil = Color(0xFFF6F8F7)
    val bordeSuave = Color(0xFFCFD8D3)
    val formaCampo = RoundedCornerShape(10.dp)
    val formaBoton = RoundedCornerShape(6.dp)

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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "REGISTRO DE USUARIO",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = verdeInstitucional
            )
            Text(
                text = "Complete sus datos institucionales",
                fontSize = 13.sp,
                color = Color(0xFF5A6861)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // SELECTOR SEGMENTADO SIMÉTRICO (ESTUDIANTE vs DOCENTE)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = formaBoton,
                color = Color.White,
                border = BorderStroke(1.dp, bordeSuave)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val opciones = listOf(
                        Triple("ESTUDIANTE", "Alumno / Funcionario", Icons.Default.Person),
                        Triple("DOCENTE", "Docente / Instructor", Icons.Default.School)
                    )
                    opciones.forEach { (valor, etiqueta, icono) ->
                        val activo = rolSeleccionado == valor
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (activo) verdeInstitucional else Color.Transparent)
                                .clickable { rolSeleccionado = valor },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icono,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (activo) Color.White else Color(0xFF4A5851)
                                )
                                Text(
                                    text = etiqueta,
                                    fontSize = 12.sp,
                                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                                    color = if (activo) Color.White else Color(0xFF4A5851)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Formulario en tarjeta estructurada
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.dp, bordeSuave)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = rut,
                        onValueChange = { rut = it },
                        label = { Text("RUT (Ej: 12.345.678-9)") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = verdeInstitucional) },
                        shape = formaCampo,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nombreCompleto,
                        onValueChange = { nombreCompleto = it },
                        label = { Text("Grado y Nombre Completo") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = verdeInstitucional) },
                        shape = formaCampo,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo Institucional") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = verdeInstitucional) },
                        shape = formaCampo,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contraseña,
                        onValueChange = { contraseña = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = verdeInstitucional) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = formaCampo,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = unidadReparticion,
                        onValueChange = { unidadReparticion = it },
                        label = { Text("Escuela / Repartición") },
                        shape = formaCampo,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator(color = verdeInstitucional)
            } else {
                Button(
                    onClick = {
                        if (nombreCompleto.isNotBlank() && correo.isNotBlank() && contraseña.isNotBlank()) {
                            viewModel.registrarUsuario(
                                nombre = nombreCompleto,
                                correo = correo,
                                clave = contraseña,
                                rol = rolSeleccionado,
                                onExito = {
                                    Toast.makeText(context, "Cuenta creada como $rolSeleccionado", Toast.LENGTH_SHORT).show()
                                    onNavReEx()
                                },
                                onError = { msgError ->
                                    Toast.makeText(context, msgError, Toast.LENGTH_LONG).show()
                                }
                            )
                        } else {
                            Toast.makeText(context, "Complete nombre, correo y contraseña", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = formaBoton,
                    colors = ButtonDefaults.buttonColors(containerColor = verdeInstitucional),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("CONFIRMAR REGISTRO", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onVolver,
                shape = formaBoton,
                border = BorderStroke(1.dp, bordeSuave),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("VOLVER AL INICIO", color = Color(0xFF4A5851))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}