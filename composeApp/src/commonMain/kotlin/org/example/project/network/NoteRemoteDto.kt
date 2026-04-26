package org.example.project.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.example.project.model.Note
import org.example.project.model.NoteColor

@Serializable
data class NoteRemoteDto(
    val id          : Long?   = null,
    val title       : String,
    val content     : String,

    @SerialName("is_favorite")
    val isFavorite  : Boolean = false,

    @SerialName("color_name")
    val colorName   : String  = "DEFAULT",

    @SerialName("created_at")
    val createdAt   : Long,

    @SerialName("updated_at")
    val updatedAt   : Long
)

fun NoteRemoteDto.toDomain() = Note(
    id         = id?.toInt() ?: 0,
    title      = title,
    content    = content,
    isFavorite = isFavorite,
    color      = try { NoteColor.valueOf(colorName) } catch (_: Exception) { NoteColor.DEFAULT },
    timestamp  = updatedAt
)
fun Note.toDto() = NoteRemoteDto(
    id         = if (id == 0) null else id.toLong(),
    title      = title,
    content    = content,
    isFavorite = isFavorite,
    colorName  = color.name,
    createdAt  = timestamp,
    updatedAt  = timestamp
)
