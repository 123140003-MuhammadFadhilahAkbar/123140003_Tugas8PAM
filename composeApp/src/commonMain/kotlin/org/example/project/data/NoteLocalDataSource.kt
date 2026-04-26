package org.example.project.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import org.example.project.db.NoteEntity
import org.example.project.db.NotesDatabase
import org.example.project.model.Note
import org.example.project.model.NoteColor

class NoteLocalDataSource(database: NotesDatabase) {

    private val q = database.noteQueries

    fun observeAll(): Flow<List<Note>> =
        q.selectAll().asFlow().mapToList(Dispatchers.IO).map { it.map(NoteEntity::toDomain) }

    fun observeByTitle(): Flow<List<Note>> =
        q.selectAllByTitle().asFlow().mapToList(Dispatchers.IO).map { it.map(NoteEntity::toDomain) }

    fun observeOldest(): Flow<List<Note>> =
        q.selectAllOldest().asFlow().mapToList(Dispatchers.IO).map { it.map(NoteEntity::toDomain) }

    fun observeFavorites(): Flow<List<Note>> =
        q.selectFavorites().asFlow().mapToList(Dispatchers.IO).map { it.map(NoteEntity::toDomain) }

    fun search(query: String): Flow<List<Note>> {
        val pattern = "%$query%"
        return q.search(pattern, pattern).asFlow().mapToList(Dispatchers.IO)
            .map { it.map(NoteEntity::toDomain) }
    }

    suspend fun getById(id: Long): Note? =
        withContext(Dispatchers.IO) {
            q.selectById(id).executeAsOneOrNull()?.toDomain()
        }

    suspend fun insert(title: String, content: String, color: NoteColor) {
        val now = Clock.System.now().toEpochMilliseconds()
        withContext(Dispatchers.IO) {
            q.insert(
                title       = title.trim(),
                content     = content.trim(),
                is_favorite = 0L,
                color_name  = color.name,
                created_at  = now,
                updated_at  = now
            )
        }
    }

    suspend fun insertFromRemote(
        id         : Long,
        title      : String,
        content    : String,
        isFavorite : Long,
        colorName  : String,
        createdAt  : Long,
        updatedAt  : Long
    ) {
        withContext(Dispatchers.IO) {
            val existing = q.selectById(id).executeAsOneOrNull()
            if (existing == null) {
                q.insert(
                    title       = title,
                    content     = content,
                    is_favorite = isFavorite,
                    color_name  = colorName,
                    created_at  = createdAt,
                    updated_at  = updatedAt
                )
            }
        }
    }

    suspend fun update(id: Long, title: String, content: String, color: NoteColor) {
        val now = Clock.System.now().toEpochMilliseconds()
        withContext(Dispatchers.IO) {
            q.update(
                title      = title.trim(),
                content    = content.trim(),
                color_name = color.name,
                updated_at = now,
                id         = id
            )
        }
    }

    suspend fun toggleFavorite(id: Long) =
        withContext(Dispatchers.IO) { q.toggleFavorite(id) }

    suspend fun delete(id: Long) =
        withContext(Dispatchers.IO) { q.delete(id) }
}

private fun NoteEntity.toDomain() = Note(
    id         = id.toInt(),
    title      = title,
    content    = content,
    isFavorite = is_favorite != 0L,
    color      = try { NoteColor.valueOf(color_name) } catch (_: Exception) { NoteColor.DEFAULT },
    timestamp  = updated_at
)
