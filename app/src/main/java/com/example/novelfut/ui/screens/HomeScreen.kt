// HomeScreen.kt
package com.example.novelfut.ui.screens

// Importaciones necesarias para Jetpack Compose y funcionalidades extra como Coil y corrutinas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.novelfut.R
import kotlinx.coroutines.delay

// Data class para representar un patrocinio (aunque no se está usando activamente en este código)
data class Patrocinio(val id: Int, val nombre: String, val bannerUrl: String)

// Data class para representar la información de un partido
data class Partido(
    val id: Int,
    val equipoLocal: String,
    val equipoLocalLogoRes: Int,
    val rival: String,
    val rivalLogoUrl: String,
    val fechaHora: String,
    val jornada: String,
    val estadio: String
)

@Composable
fun HomeScreen() {
    // Lista de URLs de imágenes de patrocinadores
    val patrocinadores = listOf(
        "https://amixnutricion.es/img/banner1.jpg",
        "https://via.placeholder.com/600x120.png?text=Marca+B",
        "https://via.placeholder.com/600x120.png?text=Marca+C"
    )

    // Información del próximo partido
    val proximoPartido = Partido(
        id = 1,
        equipoLocal = "Novelda Unión CF",
        equipoLocalLogoRes = R.drawable.club_logo, // Imagen local del equipo
        rival = "Equipo Rival FC",
        rivalLogoUrl = "https://upload.wikimedia.org/wikipedia/en/thumb/0/0e/Real_Madrid_CF.svg/600px-Real_Madrid_CF.svg.png",
        fechaHora = "Domingo 9 de Junio, 18:00",
        jornada = "Jornada 24",
        estadio = "Estadio Municipal"
    )

    // Scroll vertical para mostrar el contenido
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sección del logo del club
        item {
            Image(
                painter = painterResource(id = R.drawable.club_logo),
                contentDescription = "Logo Novelda Unión CF",
                modifier = Modifier
                    .size(160.dp)
                    .padding(bottom = 16.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Título y carrusel de banners de patrocinadores
        item {
            Text(
                text = "Patrocinios",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            BannerDeslizanteImagenes(patrocinadores) // Llama al componente deslizante
        }

        // Sección del próximo partido
        item {
            Spacer(modifier = Modifier.height(24.dp)) // Espacio entre secciones
            Text(
                text = "Próximo Partido",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            ProximoPartidoCard(proximoPartido) // Muestra la tarjeta del partido
        }
    }
}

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
                        error = painterResource(R.drawable.amix_logo) // Si falla la carga, muestra placeholder
                    ),
                    contentDescription = "Banner patrocinador",
                    modifier = Modifier
                        .width(300.dp)
                        .height(120.dp) // altura fija para que no haya problemas de render
                        .padding(end = 8.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}


@Composable
fun ProximoPartidoCard(partido: Partido) {
    // Tarjeta con información del próximo partido
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F4EA)) // Color de fondo personalizado
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Columna para el equipo local
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = partido.equipoLocal,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = painterResource(id = partido.equipoLocalLogoRes),
                    contentDescription = "Logo equipo local",
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // Columna central con los detalles del partido
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = partido.fechaHora, style = MaterialTheme.typography.bodyMedium)
                Text(text = "vs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(text = partido.jornada, style = MaterialTheme.typography.bodyMedium)
                Text(text = "Estadio: ${partido.estadio}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { /* Acción futura: abrir detalles del partido */ }) {
                    Text("Ver más")
                }
            }

            // Columna para el equipo rival
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = partido.rival,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = rememberAsyncImagePainter(partido.rivalLogoUrl), // Carga logo del rival desde la web
                    contentDescription = "Logo rival",
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
