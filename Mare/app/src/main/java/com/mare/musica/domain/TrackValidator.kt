package com.mare.musica.domain

/** Regras de validação em Kotlin puro: sem Android, fácil de testar. */
object TrackValidator {
    data class Result(
        val titleError: String? = null,
        val artistError: String? = null,
        val durationError: String? = null,
        val durationSec: Int = 0
    ) {
        val ok get() = titleError == null && artistError == null && durationError == null
    }

    private val durationRegex = Regex("^(\\d{1,2}):([0-5]\\d)$")

    fun validate(title: String, artist: String, duration: String): Result {
        val match = durationRegex.matchEntire(duration.trim())
        val seconds = match?.let { it.groupValues[1].toInt() * 60 + it.groupValues[2].toInt() } ?: 0
        return Result(
            titleError = if (title.isBlank()) "Informe o título da música." else null,
            artistError = if (artist.isBlank()) "Informe o nome do artista." else null,
            durationError = when {
                match == null -> "Use o formato mm:ss, por exemplo 3:45."
                seconds == 0 -> "A duração deve ser maior que 0:00."
                else -> null
            },
            durationSec = seconds
        )
    }

    fun format(sec: Int) = "%d:%02d".format(sec / 60, sec % 60)
}
