package org.example.project.viewmodel

// ================================================================
// NoteViewModel.kt — VERSI UPDATE dengan OfflineFirstNoteRepository
// Lokasi: src/commonMain/kotlin/org/example/project/viewmodel/
//
// Gantikan NoteViewModel.kt yang lama dengan file ini.
// Perubahan: menggunakan OfflineFirstNoteRepository sebagai pengganti
// NoteLocalDataSource langsung — semua operasi otomatis sync ke Supabase.
// ================================================================

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.example.project.data.NoteLocalDataSource
import org.example.project.data.OfflineFirstNoteRepository
import org.example.project.data.SettingsManager
import org.example.project.data.SortOrder
import org.example.project.model.Note
import org.example.project.model.NoteColor
import org.example.project.network.NoteRemoteDataSource
import org.example.project.network.createSupabaseHttpClient

// ── UI State ──────────────────────────────────────────────────────
sealed class NotesUiState {
    object Loading                              : NotesUiState()
    object Empty                                : NotesUiState()
    data class Content(val notes: List<Note>)   : NotesUiState()
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class NoteViewModel(
    private val localDataSource  : NoteLocalDataSource,
    private val settingsManager  : SettingsManager
) : ViewModel() {

    // ── Repository offline-first dengan Supabase ──────────────────
    private val repository = OfflineFirstNoteRepository(
        localDataSource  = localDataSource,
        remoteDataSource = NoteRemoteDataSource(createSupabaseHttpClient()),
        scope            = viewModelScope
    )

    // ── Search query ──────────────────────────────────────────────
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // ── Sort order dari Settings ──────────────────────────────────
    val sortOrder: StateFlow<SortOrder> = settingsManager.sortOrderFlow
        .map { name -> SortOrder.entries.firstOrNull { it.name == name } ?: SortOrder.DATE_DESC }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SortOrder.DATE_DESC)

    // ── Notes UI State reaktif ────────────────────────────────────
    val notesUiState: StateFlow<NotesUiState> =
        combine(_searchQuery.debounce(300), sortOrder) { q, s -> Pair(q, s) }
            .flatMapLatest { (query, sort) ->
                val flow: Flow<List<Note>> = when {
                    query.isNotBlank()         -> repository.search(query)
                    sort == SortOrder.TITLE_AZ -> repository.getAllByTitle()
                    sort == SortOrder.DATE_ASC -> repository.getAllOldest()
                    else                       -> repository.getAllNotes()
                }
                flow.map { notes ->
                    if (notes.isEmpty()) NotesUiState.Empty
                    else NotesUiState.Content(notes)
                }
            }
            .onStart { emit(NotesUiState.Loading) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotesUiState.Loading)

    // ── Favorit UI State ──────────────────────────────────────────
    val favoritesUiState: StateFlow<NotesUiState> = repository.getFavorites()
        .map { notes ->
            if (notes.isEmpty()) NotesUiState.Empty else NotesUiState.Content(notes)
        }
        .onStart { emit(NotesUiState.Loading) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotesUiState.Loading)

    // ── Sync status ───────────────────────────────────────────────
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    // ── Catatan yang sedang dibuka ────────────────────────────────
    private val _selectedNote = MutableStateFlow<Note?>(null)
    val selectedNote: StateFlow<Note?> = _selectedNote.asStateFlow()

    // ── CRUD + Sync ───────────────────────────────────────────────

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun clearSearch()                 { _searchQuery.value = "" }

    fun addNote(title: String, content: String, color: NoteColor) {
        viewModelScope.launch {
            repository.insert(title, content, color)
        }
    }

    fun updateNote(id: Int, title: String, content: String, color: NoteColor) {
        viewModelScope.launch {
            repository.update(id.toLong(), title, content, color)
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.delete(id.toLong())
        }
    }

    fun toggleFavorite(id: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(id.toLong())
        }
    }

    fun loadNoteById(id: Int) {
        viewModelScope.launch {
            _selectedNote.value = repository.getById(id.toLong())
        }
    }

    // ── Manual sync dari Supabase ─────────────────────────────────
    fun syncFromRemote() {
        viewModelScope.launch {
            _isSyncing.value = true
            repository.syncFromRemote()
            _isSyncing.value = false
        }
    }

    fun getNoteById(id: Int): Note? =
        _selectedNote.value?.takeIf { it.id == id }
            ?: (notesUiState.value as? NotesUiState.Content)?.notes?.find { it.id == id }
            ?: (favoritesUiState.value as? NotesUiState.Content)?.notes?.find { it.id == id }
}
