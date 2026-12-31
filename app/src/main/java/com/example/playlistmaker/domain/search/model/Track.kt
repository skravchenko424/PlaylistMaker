package com.example.playlistmaker.domain.search.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Locale

@Parcelize
data class Track(
    val trackId: String, // Уникальный идентификатор трека в iTunes Store
    val trackName: String, // Название композиции
    val artistName: String, // Имя исполнителя
    val trackTime: String, // Продолжительность трека
    val artworkUrl100: String, // Ссылка на миниатюру обложки
    val artworkUrl512: String, // Ссылка на крупное изображение обложки
    val collectionName: String? = null, // Название альбома
    val releaseDate: String? = null, // Дата релиза (в формате ISO 8601)
    val primaryGenreName: String? = null, // Жанр трека
    val country: String? = null, // Страна исполнителя
    val previewUrl: String? = null, // Ссылка на отрывок трека
    var isFavorite: Boolean = false // Добавлен ли трек в избранное
) : Parcelable {

    val year: String? = parseYear(releaseDate)

    companion object {
        private val INPUT_DATE_FORMAT =
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        private val OUTPUT_YEAR_FORMAT = SimpleDateFormat("yyyy", Locale.getDefault())
        const val TRACK_EXTRA_NAME = "track"

        private fun parseYear(releaseDate: String?): String? {
            return try {
                val date = INPUT_DATE_FORMAT.parse(releaseDate ?: return null)
                OUTPUT_YEAR_FORMAT.format(date ?: return null)
            } catch (e: Exception) {
                null
            }
        }
    }
}