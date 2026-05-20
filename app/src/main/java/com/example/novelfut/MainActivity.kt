package com.example.novelfut

// Importaciones esenciales de Android y Jetpack Compose
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.novelfut.ui.navigation.NavigationGraph
import com.example.novelfut.ui.screens.HomeScreen
import com.example.novelfut.ui.screens.MoreScreen
import com.example.novelfut.ui.screens.VideosScreen
import com.example.novelfut.ui.theme.NovelFutTheme

// Importaciones para la navegación animada
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import androidx.compose.animation.*
import androidx.compose.animation.core.tween

// Actividad principal de la aplicación
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Se establece el contenido usando Jetpack Compose con el tema personalizado
        setContent {
            NovelFutTheme {
                NovelFutApp() // Llama al composable principal de la app
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NovelFutApp() {
    // Controlador de navegación animado
    val navController = rememberAnimatedNavController()

    // Lista de rutas (identificadores) de cada pantalla
    val items = listOf("news", "videos", "home", "players", "more")

    // Etiquetas de cada ítem de la barra de navegación inferior
    val labels = listOf("Noticias", "Videos", "Inicio", "Jugadores", "Más")

    // Iconos para cada ítem del menú
    val icons = listOf(
        Icons.Default.Menu,       // Noticias
        Icons.Default.PlayArrow,  // Videos
        Icons.Default.Home,       // Inicio
        Icons.Default.Person,     // Jugadores
        Icons.Default.MoreVert    // Más
    )

    // Se obtiene la ruta actual desde el stack de navegación
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    // Scaffold con TopBar y BottomBar
    Scaffold(
        topBar = {
            // AppBar superior con título dinámico según la pantalla actual
            CenterAlignedTopAppBar(
                title = {
                    if (currentRoute != "news") { // La pantalla de noticias no muestra título
                        Text(
                            text = when (currentRoute) {
                                "home" -> "Inicio"
                                "news" -> ""
                                "videos" -> "Videos"
                                "players" -> "Jugadores"
                                "more" -> "Más"
                                else -> "NovelFut"
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            // Barra de navegación inferior
            NavigationBar(
                containerColor = Color(0xFF556B2F) // Fondo verde oliva
            ) {
                // Se crea un ítem por cada pantalla
                items.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen, // Se marca el ítem activo
                        onClick = {
                            // Navegación con opciones para mantener el estado
                            navController.navigate(screen) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icons[index], contentDescription = labels[index]) },
                        label = { Text(labels[index]) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF8FBC8F),    // Verde más claro para ítem seleccionado
                            unselectedIconColor = Color.White,
                            selectedTextColor = Color(0xFF8FBC8F),
                            unselectedTextColor = Color.White,
                            indicatorColor = Color.Transparent // Sin indicador visual
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        // Contenedor principal que respeta el padding del Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Navegación animada entre pantallas
            AnimatedNavHost(
                navController = navController,
                startDestination = "home", // Pantalla inicial
                // Transiciones de entrada/salida
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { 300 }, // Desde la derecha
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                exitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { -300 }, // Hacia la izquierda
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -300 }, // Desde la izquierda (al retroceder)
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { 300 }, // Hacia la derecha (al retroceder)
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                }
            ) {
                // Definición de cada ruta/pantalla
                composable("home") { HomeScreen() }
                composable("news") { NavigationGraph.NewsScreen() }
                composable("videos") { VideosScreen() }
                composable("players") { NavigationGraph.PlayersScreen() }
                composable("more") { MoreScreen() }

            }
        }
    }
}
