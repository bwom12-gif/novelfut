package com.example.novelfut.ui.screens

// Importaciones necesarias para UI en Jetpack Compose
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

// Composable principal de la pantalla "Más"
@Composable
fun MoreScreen() {
    // Variable de estado para controlar qué pantalla mostrar dentro de "Más"
    var currentScreen by remember { mutableStateOf("menu") }

    // Variables de estado para los campos de login
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Lista de opciones del menú "Más"
    val menuOptions = listOf(
        "Iniciar sesión",
        "Noticias",
        "Calendario",
        "Agenda",
        "Clasificación",
        "Videos",
        "Galerías",
        "Plantilla",
        "Estadio",
        "Tienda",
        "Portal abonados",
        "Entradas",
        "Notificaciones",
        "Información legal"
    )

    // Estructura condicional para mostrar contenido según la pantalla actual
    when (currentScreen) {
        "menu" -> {
            // Lista vertical con todas las opciones del menú
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cada opción del menú es un ítem clickable
                items(menuOptions) { option ->
                    Text(
                        text = option,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { currentScreen = option } // Cambia la pantalla actual al hacer clic
                            .padding(12.dp)
                    )
                    Divider() // Línea divisoria entre ítems
                }
            }
        }

        "Iniciar sesión" -> {
            // Pantalla de inicio de sesión
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título
                Text("Iniciar sesión", style = MaterialTheme.typography.headlineMedium)

                Spacer(modifier = Modifier.height(24.dp))

                // Campo de texto para el correo electrónico
                OutlinedTextField(
                    value = loginEmail,
                    onValueChange = { loginEmail = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo de texto para la contraseña (oculta)
                OutlinedTextField(
                    value = loginPassword,
                    onValueChange = { loginPassword = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Botón para iniciar sesión
                Button(
                    onClick = {
                        // Aquí deberías poner la lógica real de autenticación
                        currentScreen = "menu" // Vuelve al menú tras "iniciar sesión"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Entrar")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Opción para volver al menú principal
                Text(
                    text = "Volver al menú",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { currentScreen = "menu" }
                )
            }
        }

        else -> {
            // Pantalla temporal para las opciones aún no implementadas
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Muestra el nombre de la opción seleccionada
                Text(currentScreen, style = MaterialTheme.typography.headlineMedium)

                Spacer(modifier = Modifier.height(20.dp))

                // Mensaje placeholder para el contenido
                Text(
                    "Contenido para $currentScreen próximamente",
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Botón textual para volver al menú principal
                Text(
                    text = "Volver al menú",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { currentScreen = "menu" }
                )
            }
        }
    }
}
