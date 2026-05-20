package com.example.novelfut.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun VideosScreen() {
    val videoList = listOf(
        VideoData("Entrevista completa post Novelda Unión “B”", "https://youtu.be/j2Y98SLIPaM"),
        VideoData("Entrevista | Ruano, jugador Novelda Unión CF", "https://youtu.be/TAxC4U2n-rc?si=kc20cZFcpgDkCclW"),
        VideoData("Resumen LA NOSTRACOPA", "https://youtu.be/z3HABsIOP2Q?si=lfp1tzb7r9NSKGCv"),
        VideoData("Presentación Staff Técnico Novelda Unión CF", "https://youtu.be/fVSvDJM5tZg?si=VGBAVPJqE8qw9W8e"),
    )

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(videoList) { video ->
            VideoListItem(video) {
                openYouTubeLink(context, video.url)
            }
            Divider()
        }
    }
}

@Composable
fun VideoListItem(video: VideoData, onClick: () -> Unit) {
    val thumbnailUrl = getYouTubeThumbnailUrl(video.url)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Text(text = video.title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = "Miniatura de video",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )
    }
}

fun getYouTubeThumbnailUrl(url: String): String {
    val videoId = when {
        url.contains("youtu.be/") -> url.substringAfter("youtu.be/").substringBefore("?")
        url.contains("youtube.com/watch?v=") -> url.substringAfter("v=").substringBefore("&")
        else -> ""
    }
    return "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
}

fun openYouTubeLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}
