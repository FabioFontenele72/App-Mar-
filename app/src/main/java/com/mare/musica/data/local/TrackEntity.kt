package com.mare.musica.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** DDL: Room gera o CREATE TABLE tracks(...) a partir desta classe. */
@Entity(tableName = "tracks", indices = [Index(value = ["title", "artist"], unique = true)])
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val durationSec: Int,
    val genre: String,
    val favorite: Boolean = false
)
