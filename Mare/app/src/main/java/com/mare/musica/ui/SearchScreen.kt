package com.mare.musica.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mare.musica.data.local.TrackEntity

@Composable
fun SearchScreen(
    state: SearchState,
    library: List<TrackEntity>,
    onSearch: (String) -> Unit,
    onSave: (TrackEntity) -> Unit
) {
    var term by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = term, onValueChange = { term = it },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            label = { Text("Música ou artista") }, singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(term) })
        )
        Button(onClick = { onSearch(term) }, modifier = Modifier.padding(vertical = 8.dp)) { Text("Buscar") }

        when (state) {
            SearchState.Idle -> Text("Pesquise para encontrar músicas e salvar na sua biblioteca.")
            SearchState.Loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            SearchState.Empty -> Text("Nenhum resultado. Tente outro nome.")
            is SearchState.Error -> Column {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { onSearch(term) }) { Text("Tentar de novo") }
            }
            is SearchState.Success -> LazyColumn {
                items(state.items) { t ->
                    val saved = library.any { it.title == t.title && it.artist == t.artist }
                    TrackRow(t, onFavorite = {}) {
                        TextButton(onClick = { onSave(t) }, enabled = !saved) { Text(if (saved) "Salva" else "Salvar") }
                    }
                }
            }
        }
    }
}
