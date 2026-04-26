package org.example.project.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import org.example.project.model.Note
import org.example.project.model.NoteColor
import org.example.project.network.NoteRemoteDataSource
import org.example.project.network.toDomain

class OfflineFirstNoteRepository(
    private val localDataSource  : NoteLocalDataSource,
    private val remoteDataSource : NoteRemoteDataSource,
    private val scope            : CoroutineScope = CoroutineScope(Dispatchers.Default)
) {

    fun getAllNotes(): Flow<List<Note>> =
        localDataSource.observeAll()
            .onStart {
                scope.launch { syncFromRemote() }
            }

    fun getAllByTitle(): Flow<List<Note>>   = localDataSource.observeByTitle()
    fun getAllOldest(): Flow<List<Note>>    = localDataSource.observeOldest()
    fun getFavorites(): Flow<List<Note>>   = localDataSource.observeFavorites()
    fun search(query: String): Flow<List<Note>> = localDataSource.search(query)

    suspend fun getById(id: Long): Note?   = localDataSource.getById(id)

    suspend fun insert(title: String, content: String, color: NoteColor) {
        localDataSource.insert(title, content, color)
        scope.launch {
            val note = localDataSource.observeAll().let {
            }
            syncFromRemote()
        }
    }

    suspend fun update(id: Long, title: String, content: String, color: NoteColor) {
        localDataSource.update(id, title, content, color)
        scope.launch {
            val note = localDataSource.getById(id) ?: return@launch
            remoteDataSource.update(note).onFailure {
                // Gagal sync — data lokal tetap aman
                println("Sync update gagal: ${it.message}")
            }
        }
    }

    suspend fun toggleFavorite(id: Long) {
        localDataSource.toggleFavorite(id)
        scope.launch {
            val note = localDataSource.getById(id) ?: return@launch
            remoteDataSource.update(note).onFailure {
                println("Sync toggle favorit gagal: ${it.message}")
            }
        }
    }

    suspend fun delete(id: Long) {
        localDataSource.delete(id)
        scope.launch {
            remoteDataSource.delete(id.toInt()).onFailure {
                println("Sync delete gagal: ${it.message}")
            }
        }
    }

    suspend fun syncFromRemote() {
        remoteDataSource.fetchAll()
            .onSuccess { remoteDtos ->
                remoteDtos.forEach { dto ->
                    val existing = dto.id?.let { localDataSource.getById(it) }
                    if (existing == null && dto.id != null) {
                        localDataSource.insertFromRemote(
                            id         = dto.id,
                            title      = dto.title,
                            content    = dto.content,
                            isFavorite = if (dto.isFavorite) 1L else 0L,
                            colorName  = dto.colorName,
                            createdAt  = dto.createdAt,
                            updatedAt  = dto.updatedAt
                        )
                    }
                }
            }
            .onFailure {
                println("Sync dari server gagal (offline?): ${it.message}")
            }
    }
}
