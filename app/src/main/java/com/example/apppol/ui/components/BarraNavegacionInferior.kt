package com.example.apppol.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.example.apppol.ui.navegation.ScreenIn
import com.example.apppol.ui.theme.Boton
import com.example.apppol.ui.theme.Principal
import com.example.apppol.ui.theme.PrincipalOn
import com.example.apppol.ui.viewmodels.MainViewModel

@Composable
fun BarraNavegacionInferior(viewModel: MainViewModel) {
    val items = listOf(ScreenIn.Inicio, ScreenIn.Materias, ScreenIn.Material, ScreenIn.Perfil)
    val pantallaActual by viewModel.pantallaActual.collectAsState()

    NavigationBar(
        containerColor = Color.White,
        contentColor = Boton
    ) {
        items.forEach { screen ->
            val estaSeleccionado = pantallaActual.route == screen.route

            NavigationBarItem(
                selected = estaSeleccionado,
                onClick = {
                    if (!estaSeleccionado) {
                        viewModel.navigateTo(screen)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Boton,
                    selectedTextColor = Boton,
                    indicatorColor = PrincipalOn.copy(alpha = 0.25f),
                    unselectedIconColor = Principal.copy(alpha = 0.65f),
                    unselectedTextColor = Principal.copy(alpha = 0.65f)
                ),
                label = {
                    Text(
                        when (screen) {
                            ScreenIn.Inicio -> "Inicio"
                            ScreenIn.Materias -> "Materias"
                            ScreenIn.Material -> "Material"
                            ScreenIn.Perfil -> "Perfil"
                            else -> ""
                        }
                    )
                },
                icon = {
                    Icon(
                        imageVector = when (screen) {
                            ScreenIn.Inicio -> Icons.Default.Home
                            ScreenIn.Materias -> Icons.Default.List
                            ScreenIn.Material -> Icons.Default.Star
                            ScreenIn.Perfil -> Icons.Default.Person
                            else -> Icons.Default.Home
                        },
                        contentDescription = screen.route
                    )
                }
            )
        }
    }
}