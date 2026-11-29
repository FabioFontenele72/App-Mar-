package com.mare.musica.data

import com.mare.musica.data.local.TrackDao
import com.mare.musica.data.local.TrackEntity
import com.mare.musica.data.remote.ItunesApi
import kotlinx.coroutines.flow.Flow

/** Única porta de entrada para dados: a interface não sabe se vêm do SQLite ou da rede. */
class TrackRepository(private val dao: TrackDao, private val api: ItunesApi) {
    val tracks: Flow<List<TrackEntity>> = dao.observeAll()

    suspend fun search(term: String): List<TrackEntity> =
        api.search(term).results.mapNotNull {
            val title = it.trackName ?: return@mapNotNull null
            val artist = it.artistName ?: return@mapNotNull null
            TrackEntity(
                title = title,
                artist = artist,
                durationSec = ((it.trackTimeMillis ?: 0L) / 1000).toInt(),
                genre = it.primaryGenreName ?: "Outros"
            )
        }

    suspend fun add(track: TrackEntity): Boolean = dao.insert(track) != -1L
    suspend fun toggleFavorite(id: Long) = dao.toggleFavorite(id)
    suspend fun delete(id: Long) = dao.delete(id)
}
