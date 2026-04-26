package org.example.project.navigation

sealed class Screen(val route: String) {

    object News      : Screen("news")
    object NoteList  : Screen("note_list")
    object Favorites : Screen("favorites")
    object Settings  : Screen("settings")
    object Profile   : Screen("profile")

    object ArticleDetail : Screen("article_detail/{articleId}") {
        fun createRoute(articleId: String) = "article_detail/$articleId"
    }

    // ── Notes screens ────────────────────────────────────────────
    object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Int) = "note_detail/$noteId"
    }
    object AddNote  : Screen("add_note")
    object EditNote : Screen("edit_note/{noteId}") {
        fun createRoute(noteId: Int) = "edit_note/$noteId"
    }
}
