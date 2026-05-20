// Paquete que agrupa los componentes de navegación y pantallas reutilizables
package com.example.novelfut.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.material3.AssistChipDefaults.assistChipColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.novelfut.R
import com.example.novelfut.ui.screens.Jugador
import com.google.firebase.Firebase
import kotlinx.coroutines.delay
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.ktx.toObject

// Objeto central que define pantallas reutilizables y componentes de navegación
object NavigationGraph {

    // Pantalla de inicio: muestra logo, sección de patrocinios y mensaje de bienvenida
    @Composable
    fun HomeScreen() {
        // Lista de URLs de banners patrocinadores
        val patrocinadores = listOf(
            "https://amixnutricion.es/img/banner1.jpg",
            "https://via.placeholder.com/600x120.png?text=Marca+B",
            "https://via.placeholder.com/600x120.png?text=Marca+C"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()    // Ocupa toda la pantalla
                .padding(16.dp)   // Margen interior uniforme
        ) {
            // Logo centrado en la parte superior
            Image(
                painter = painterResource(id = R.drawable.club_logo),
                contentDescription = "Logo club",
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Título de la sección de patrocinios
            Text(
                text = "Patrocinios",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Composable reutilizable: carrusel de imágenes
            BannerDeslizanteImagenes(patrocinadores)

            Spacer(modifier = Modifier.height(24.dp))

            // Mensaje de bienvenida
            Text(
                text = "Bienvenido a NovelFut",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }

    // Carrusel de banners que se desplaza automáticamente en horizontal
    @Composable
    fun BannerDeslizanteImagenes(banners: List<String>) {
        val scrollState = rememberScrollState()

        LaunchedEffect(Unit) {
            while (true) {
                scrollState.animateScrollTo(scrollState.value + 8)
                delay(25)
                if (scrollState.value >= scrollState.maxValue - 300) {
                    scrollState.scrollTo(0)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) {
                banners.forEach { url ->
                    Image(
                        painter = rememberAsyncImagePainter(
                            model = url,
                            placeholder = painterResource(R.drawable.amix_logo),
                            error = painterResource(R.drawable.amix_logo)
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .width(300.dp)
                            .height(120.dp)
                            .padding(end = 8.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }


    // Pantalla de noticias con filtro de categorías mediante chips
    @Composable
    fun NewsScreen() {
        // Estado de categoría seleccionada
        var selectedCategory by remember { mutableStateOf("Todo") }
        val categories = listOf(
            "Todo", "Primer equipo", "Club", "Femenino",
            "Cantera", "Fundacion", "Novelderos", "Social", "Ruedas de prensa"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .background(Color.White)
        ) {
            // Fila horizontal con chips para filtrar
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    AssistChip(
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = assistChipColors(
                            containerColor = if (selectedCategory == category) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            labelColor = if (selectedCategory == category) Color.White else Color.Black
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            // Mostrar categoría activa
            Text(
                text = "Últimas noticias: $selectedCategory",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(8.dp)
            )
        }
    }

    // Pantalla de resultados que reutiliza ScreenTemplate
    @Composable
    fun ResultsScreen() {
        ScreenTemplate(
            title = "Resultados",
            description = "Resultados recientes del equipo",
            imageRes = 0 // sin imagen principal
        )
    }

    // Pantalla de jugadores en grid

    @Composable
    fun PlayersScreen() {
        val jugadores = remember { mutableStateListOf<Jugador>() }
        var error by remember { mutableStateOf<String?>(null) }
        var loading by remember { mutableStateOf(true) }

        // Leer datos desde Firestore
        LaunchedEffect(Unit) {
            val db = Firebase.firestore
            db.collection("jugadores")
                .get()
                .addOnSuccessListener { result ->
                    jugadores.clear()
                    for (doc in result) {
                        val id = doc.getString("id")?.toInt() ?: 0
                        val dorsal = doc.getString("dorsal")?.toInt() ?: 0
                        val nombre = doc.getString("nombre") ?: ""
                        val posicion = doc.getString("posicion") ?: ""
                        val fotoUrl = doc.getString("fotoUrl") ?: ""

                        jugadores.add(Jugador(id, dorsal, nombre, posicion, fotoUrl))
                    }
                    loading = false
                }
                .addOnFailureListener { e ->
                    error = e.message
                    loading = false
                }
        }

        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Error: $error", color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(jugadores) { jugador ->
                    JugadorCard(jugador)
                }
            }
        }
    }

    // Tarjeta individual de jugador con foto, dorsal y nombre
    @Composable
    fun JugadorCard(jugador: Jugador) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dorsal en esquina superior
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "#${jugador.dorsal}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // Imagen de perfil del jugador
                Image(
                    painter = rememberAsyncImagePainter(jugador.fotoUrl),
                    contentDescription = jugador.nombre,
                    modifier = Modifier.size(120.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = jugador.posicion,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                )
                Text(
                    text = jugador.nombre,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    // Plantilla genérica para pantallas simples con título y descripción
    @Composable
    private fun ScreenTemplate(title: String, description: String, imageRes: Int) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (imageRes != 0) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "$title Image",
                    modifier = Modifier.size(150.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
