package com.example.apppol.ui.navegation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.apppol.ui.screens.*
import com.example.apppol.ui.viewmodels.MainViewModel
import com.example.apppol.ui.viewmodels.NavigationEvent
import kotlinx.coroutines.flow.collectLatest
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AppNavigation(viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val navController = rememberNavController()
    val loginExitoso by viewModel.loginExitoso.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    LaunchedEffect(rutaActual) {
        when (rutaActual) {
            ScreenIn.Inicio.route -> viewModel.sincronizarPantallaActual(ScreenIn.Inicio)
            ScreenIn.Materias.route -> viewModel.sincronizarPantallaActual(ScreenIn.Materias)
            ScreenIn.Material.route -> viewModel.sincronizarPantallaActual(ScreenIn.Material)
            ScreenIn.Perfil.route -> viewModel.sincronizarPantallaActual(ScreenIn.Perfil)
        }
    }

    LaunchedEffect(key1 = Unit) {
        viewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    if (loginExitoso) {
                        navController.navigate(route = event.route.route) {
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate("pantallaInSe") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = "pantallaInSe") {
        composable(
            route = "pantallaInSe",
            enterTransition = { fadeIn(animationSpec = tween(800)) },
            exitTransition = { fadeOut(animationSpec = tween(800)) }
        ) {
            PantallaInSe(
                viewModel = viewModel,
                onNavegarIndex = {
                    navController.navigate(ScreenIn.Inicio.route) {
                        popUpTo("pantallaInSe") { inclusive = true }
                    }
                },
                onNavegarDocenteComplementario = {
                    navController.navigate("pantallaDocente") {
                        popUpTo("pantallaInSe") { inclusive = true }
                    }
                },
                onNavegarRegistro = { navController.navigate("pantallaRe") },
                onNavegarOffline = { navController.navigate("pantallaOffline") }
            )
        }

        composable(route = "pantallaOffline") {
            PantallaMaCo(
                viewModel = viewModel,
                soloOffline = true,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(route = "pantallaDocente") {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaDocente(
                    viewModel = viewModel,
                    onNavegarConsultas = { navController.navigate("pantallaConsultas") },
                    onNavegarMaterial = { navController.navigate(ScreenIn.Material.route) },
                    onNavegarAsignaturas = { navController.navigate(ScreenIn.Materias.route) },
                    onNavegarPerfil = { navController.navigate(ScreenIn.Perfil.route) }
                )
            }
        }

        composable(route = "pantallaRe") {
            PantallaRe(
                viewModel = viewModel,
                onNavReEx = { navController.navigate("PantallaReEx") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(route = "PantallaReEx") {
            PantallaReEx(
                onNavIndex = {
                    navController.navigate("pantallaInSe") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(route = ScreenIn.Inicio.route) {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaIn(
                    viewModel = viewModel,
                    onNavegarProgreso = { navController.navigate("pantallaProgreso") },
                    onNavegarAsignaturas = { viewModel.navigateTo(ScreenIn.Materias) },
                    onNavegarConsultas = { navController.navigate("pantallaConsultas") },
                    onNavegarEvaluaciones = { navController.navigate("pantallaEvaluaciones") }
                )
            }
        }

        composable(route = "pantallaEvaluaciones") {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaEvaluaciones(
                    viewModel = viewModel,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(route = "pantallaProgreso") {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaProgreso(
                    viewModel = viewModel,
                    onNavegarConsultas = { navController.navigate("pantallaConsultas") },
                    onNavegarAsignaturas = { navController.navigate(ScreenIn.Materias.route) },
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(route = ScreenIn.Materias.route) {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaMa(
                    viewModel = viewModel,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(route = ScreenIn.Material.route) {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaMaCo(
                    viewModel = viewModel,
                    soloOffline = false,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(route = ScreenIn.Perfil.route) {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaPe(
                    viewModel = viewModel,
                    onVolverInicio = { navController.popBackStack() },
                    onCerrarSesion = {
                        navController.navigate("pantallaInSe") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(route = "pantallaConsultas") {
            if (!loginExitoso) {
                LaunchedEffect(Unit) { navController.navigate("pantallaInSe") }
            } else {
                PantallaConsultas(
                    viewModel = viewModel,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}