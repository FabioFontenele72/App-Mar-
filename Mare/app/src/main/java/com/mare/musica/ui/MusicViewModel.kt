package com.mare.musica.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mare.musica.data.TrackRepository
import com.mare.musica.data.local.TrackEntity
import com.mare.musica.domain.TrackValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data object Empty : SearchState
    data class Success(val items: List<TrackEntity>) : SearchState
    data class Error(val message: String) : SearchState
}

class MusicViewModel(private val repo: TrackRepository) : ViewModel() {
    val library: StateFlow<List<TrackEntity>> =
        repo.tracks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _search = MutableStateFlow<SearchState>(SearchState.Idle)
    val search = _search.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    fun clearMessage() { _message.value = null }

    /** Busca na API em segundo plano; a tela só observa o estado. */
    fun search(term: String) {
        val t = term.trim()
        if (t.isEmpty()) {
            _search.value = SearchState.Error("Digite o nome de uma música ou artista.")
            return
        }
        viewModelScope.launch {
            _search.value = SearchState.Loading
            _search.value = try {
                val items = repo.search(t)
                if (items.isEmpty()) SearchState.Empty else SearchState.Success(items)
            } catch (e: IOException) {
                SearchState.Error("Sem conexão com a internet. Verifique a rede e tente de novo.")
            } catch (e: Exception) {
                SearchState.Error("Não foi possível buscar agora. Tente novamente em instantes.")
            }
        }
    }

    fun addManual(title: String, artist: String, duration: String): TrackValidator.Result {
        val r = TrackValidator.validate(title, artist, duration)
        if (r.ok) save(TrackEntity(title = title.trim(), artist = artist.trim(), durationSec = r.durationSec, genre = "Manual"))
        return r
    }

    fun save(track: TrackEntity) {
        viewModelScope.launch {
            _message.value = if (repo.add(track)) "“${track.title}” salva na biblioteca."
            else "Essa música já está na biblioteca."
        }
    }

    fun toggleFavorite(id: Long) { viewModelScope.launch { repo.toggleFavorite(id) } }
    fun delete(id: Long) { viewModelScope.launch { repo.delete(id) } }
}
