package com.example.novelfut.ui.screens

// Importaciones necesarias para Composables, diseño, y estado
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Composable principal que representa la pantalla de noticias
@Composable
fun NewsScreen() {
    // Variable de estado para almacenar la categoría actualmente seleccionada
    var selectedCategory by remember { mutableStateOf("Todo") }

    // Lista de categorías disponibles para filtrar noticias
    val categories = listOf(
        "Todo", "Primer equipo", "Club", "Femenino",
        "Cantera", "Fundacion", "Novelderos", "Social", "Ruedas de prensa"
    )

    // Estructura de diseño vertical
    Column(
        modifier = Modifier
            .fillMaxSize()              // Ocupa todo el alto disponible
            .padding(top = 8.dp)        // Espaciado superior
    ) {
        // Fila horizontal con chips de filtro
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()         // Ocupa todo el ancho
                .padding(horizontal = 16.dp),  // Padding lateral
            horizontalArrangement = Arrangement.spacedBy(8.dp)  // Espacio entre chips
        ) {
            // Itera sobre cada categoría y genera un chip de filtro
            items(categories) { category ->
                FilterChip(
                    selected = (category == selectedCategory), // Se marca si está seleccionada
                    onClick = { selectedCategory = category }, // Al hacer clic, se actualiza la categoría
                    label = { Text(category) }                // Texto mostrado en el chip
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))  // Espacio entre los chips y el texto

        // Texto que indica la categoría de noticias seleccionada
        Text(
            text = "Últimas noticias: $selectedCategory",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
