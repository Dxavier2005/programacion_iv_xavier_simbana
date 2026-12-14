
package com.ute.sacramentos.ui

// ui/Paso03_Navigation.kt

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import com.ute.sacramentos.viewmodel.EstudiantesViewModelPaso2

// ---------------------------------------------------------
// DEFINICIÓN DE RUTAS
// ---------------------------------------------------------

sealed class Ruta(val path: String) {

    // Pantalla principal: lista de estudiantes
    object Estudiantes : Ruta("estudiantes")

    // Pantalla de detalle de un estudiante
    object Detalle : Ruta("estudiantes/{id}") {

        fun conId(id: Int) = "estudiantes/$id"
    }

    // Pantalla de cursos de catequesis
    object Cursos : Ruta("cursos")

    // Pantalla de perfil
    object Perfil : Ruta("perfil")
}

// ---------------------------------------------------------
// MODELO DE LOS ELEMENTOS DE NAVEGACIÓN
// ---------------------------------------------------------

data class ItemNav(
    val ruta: Ruta,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

// ---------------------------------------------------------
// PANTALLA PRINCIPAL DE NAVEGACIÓN
// ---------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso03_NavigationScreen() {

    // Controlador de navegación
    val navController = rememberNavController()

    // Detectar la ruta actual
    val backStackEntry by
        navController.currentBackStackEntryAsState()

    val rutaActual = backStackEntry?.destination?.route

    // Elementos de la barra inferior
    val itemsNav = listOf(

        ItemNav(
            Ruta.Estudiantes,
            "Estudiantes",
            Icons.Filled.People,
            Icons.Outlined.People
        ),

        ItemNav(
            Ruta.Cursos,
            "Cursos",
            Icons.Filled.School,
            Icons.Outlined.School
        ),

        ItemNav(
            Ruta.Perfil,
            "Perfil",
            Icons.Filled.AccountCircle,
            Icons.Outlined.AccountCircle
        )
    )

    // Pantallas principales
    val rutasConBar = listOf(
        Ruta.Estudiantes.path,
        Ruta.Cursos.path,
        Ruta.Perfil.path
    )

    Scaffold(

        // BARRA SUPERIOR
        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text = when (rutaActual) {

                            Ruta.Estudiantes.path ->
                                "Control de Catequesis"

                            Ruta.Cursos.path ->
                                "Cursos de Sacramentos"

                            Ruta.Perfil.path ->
                                "Perfil"

                            else ->
                                "Detalle del Estudiante"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },

                // Botón para regresar
                navigationIcon = {

                    if (rutaActual !in rutasConBar) {

                        IconButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {

                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer,

                    titleContentColor =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },

        // BARRA DE NAVEGACIÓN INFERIOR
        bottomBar = {

            if (rutaActual in rutasConBar) {

                NavigationBar {

                    itemsNav.forEach { item ->

                        val seleccionado =
                            rutaActual == item.ruta.path

                        NavigationBarItem(

                            selected = seleccionado,

                            onClick = {

                                navController.navigate(item.ruta.path) {

                                    popUpTo(
                                        navController.graph.startDestinationId
                                    ) {
                                        saveState = true
                                    }

                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },

                            icon = {

                                Icon(
                                    imageVector = if (seleccionado)
                                        item.iconoActivo
                                    else
                                        item.iconoInactivo,

                                    contentDescription = item.etiqueta
                                )
                            },

                            label = {
                                Text(item.etiqueta)
                            }
                        )
                    }
                }
            }
        }

    ) { paddingValues ->

        // -------------------------------------------------
        // GRAFO DE NAVEGACIÓN
        // -------------------------------------------------

        NavHost(

            navController = navController,

            startDestination = Ruta.Estudiantes.path,

            modifier = Modifier.padding(paddingValues)

        ) {

            // ---------------------------------------------
            // RUTA 1: ESTUDIANTES
            // ---------------------------------------------

            composable(Ruta.Estudiantes.path) {

                val vm: EstudiantesViewModelPaso2 = viewModel()

                val uiState by
                    vm.uiState.collectAsStateWithLifecycle()

                val busqueda by
                    vm.busqueda.collectAsStateWithLifecycle()

                ListaEstudiantesContent(

                    uiState = uiState,

                    busqueda = busqueda,

                    onBusqueda = {
                        vm.actualizarBusqueda(it)
                    },

                    onRecargar = {
                        vm.recargar()
                    },

                    onVerDetalle = { id ->

                        navController.navigate(
                            Ruta.Detalle.conId(id)
                        )
                    }
                )
            }

            // ---------------------------------------------
            // RUTA 2: DETALLE DEL ESTUDIANTE
            // ---------------------------------------------

            composable(

                route = Ruta.Detalle.path,

                arguments = listOf(

                    navArgument("id") {
                        type = NavType.IntType
                    }
                )

            ) { backStackEntry ->

                val id = backStackEntry.arguments
                    ?.getInt("id")
                    ?: return@composable

                DetalleEstudianteScreen(

                    estudianteId = id,

                    onVolver = {
                        navController.popBackStack()
                    }
                )
            }

            // ---------------------------------------------
            // RUTA 3: CURSOS DE SACRAMENTOS
            // ---------------------------------------------

            composable(Ruta.Cursos.path) {

                PantallaCursos()
            }

            // ---------------------------------------------
            // RUTA 4: PERFIL
            // ---------------------------------------------

            composable(Ruta.Perfil.path) {

                PantallaPerfilSimple()
            }
        }
    }
}

// ---------------------------------------------------------
// VISTA PREVIA
// ---------------------------------------------------------

@Preview(showBackground = true)
@Composable
fun Paso03_Preview() {

    MaterialTheme {

        Paso03_NavigationScreen()
    }
}
