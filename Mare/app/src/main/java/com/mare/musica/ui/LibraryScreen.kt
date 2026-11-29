package com.mare.musica.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mare.musica.data.local.TrackEntity
import com.mare.musica.domain.TrackValidator

@Composable
fun TrackRow(t: TrackEntity, onFavorite: () -> Unit, trailing: @Composable () -> Unit = {}) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        headlineContent = { Text(t.title, maxLines = 1) },
        supportingContent = { Text("${t.artist} · ${t.genre} · ${TrackValidator.format(t.durationSec)}", maxLines = 1) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onFavorite) { Text(if (t.favorite) "♥" else "♡") }
                trailing()
            }
        }
    )
}

@Composable
fun LibraryScreen(tracks: List<TrackEntity>, onFavorite: (Long) -> Unit, onDelete: (Long) -> Unit) {
    if (tracks.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text("Sua biblioteca está vazia. Toque em + para adicionar uma música ou use a aba Buscar.")
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(tracks, key = { it.id }) { t ->
            TrackRow(t, onFavorite = { onFavorite(t.id) }) {
                TextButton(onClick = { onDelete(t.id) }) { Text("✕") }
            }
        }
    }
}

@Composable
fun AddTrackDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> TrackValidator.Result) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(TrackValidator.Result()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova música") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título") }, singleLine = true,
                    isError = result.titleError != null, supportingText = { result.titleError?.let { Text(it) } })
                OutlinedTextField(artist, { artist = it }, label = { Text("Artista") }, singleLine = true,
                    isError = result.artistError != null, supportingText = { result.artistError?.let { Text(it) } })
                OutlinedTextField(duration, { duration = it }, label = { Text("Duração (mm:ss)") }, singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = result.durationError != null, supportingText = { result.durationError?.let { Text(it) } })
            }
        },
        confirmButton = { TextButton(onClick = { result = onSave(title, artist, duration) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
