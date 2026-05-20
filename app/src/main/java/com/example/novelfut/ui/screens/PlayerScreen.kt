package com.example.novelfut.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.ktx.toObject

data class Jugador(
    val id: Int = 0,
    val dorsal: Int = 0,
    val nombre: String = "",
    val posicion: String = "",
    val fotoUrl: String = "",
    val goles: Int = 0
)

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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            ) {
                Text(
                    text = "#${jugador.dorsal}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.align(Alignment.TopStart)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Image(
                painter = rememberAsyncImagePainter(jugador.fotoUrl),
                contentDescription = jugador.nombre,
                modifier = Modifier
                    .size(120.dp)
                    .fillMaxWidth(),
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
