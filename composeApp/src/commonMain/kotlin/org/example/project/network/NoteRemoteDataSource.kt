package org.example.project.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import org.example.project.model.Note

class NoteRemoteDataSource(private val client: HttpClient) {

    private val baseUrl = "${SupabaseConfig.SUPABASE_URL}/rest/v1/${SupabaseConfig.TABLE_NOTES}"
    private val apiKey  = SupabaseConfig.SUPABASE_KEY
    private fun HttpRequestBuilder.supabaseHeaders() {
        header("apikey", apiKey)
        header("Authorization", "Bearer $apiKey")
        header("Content-Type", "application/json")
        header("Prefer", "return=representation")
    }
    suspend fun fetchAll(): Result<List<NoteRemoteDto>> = runCatching {
        client.get("$baseUrl?select=*&order=updated_at.desc") {
            supabaseHeaders()
        }.body<List<NoteRemoteDto>>()
    }
    suspend fun insert(note: Note): Result<NoteRemoteDto> = runCatching {
        client.post(baseUrl) {
            supabaseHeaders()
            setBody(note.toDto().copy(id = null))
        }.body<List<NoteRemoteDto>>().first()
    }
    suspend fun update(note: Note): Result<NoteRemoteDto> = runCatching {
        client.patch("$baseUrl?id=eq.${note.id}") {
            supabaseHeaders()
            setBody(note.toDto())
        }.body<List<NoteRemoteDto>>().first()
    }
    suspend fun delete(id: Int): Result<Unit> = runCatching {
        client.delete("$baseUrl?id=eq.$id") {
            supabaseHeaders()
        }
        Unit
    }
}
