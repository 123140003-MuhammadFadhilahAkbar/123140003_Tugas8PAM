package org.example.project.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.UiState
import org.example.project.viewmodel.NotesUiState
import org.example.project.viewmodel.NewsViewModel
import org.example.project.viewmodel.NoteViewModel
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CombinedFavoritesScreen(
    noteViewModel  : NoteViewModel,
    newsViewModel  : NewsViewModel,
    onNoteClick    : (Int) -> Unit,
    onArticleClick : (String) -> Unit,
    onMenuClick    : () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val notesFavState  by noteViewModel.favoritesUiState.collectAsState()
    val uiState        by newsViewModel.uiState.collectAsState()
    val bookmarkedIds  by newsViewModel.bookmarkedIds.collectAsState()

    val noteCount = (notesFavState as? NotesUiState.Content)?.notes?.size ?: 0

    val bookmarkedArticles by newsViewModel.bookmarkedArticles.collectAsState()
    val newsCount  = bookmarkedIds.size
    val totalCount = noteCount + newsCount

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, "Menu",
                            tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                title = {
                    Column {
                        Text("Favorit", fontWeight = FontWeight.Bold)
                        Text(
                            "$totalCount item tersimpan",
                            fontSize = 12.sp,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor   = MaterialTheme.colorScheme.surface,
                contentColor     = MaterialTheme.colorScheme.primary
            ) {
                listOf("📝 Catatan" to noteCount, "📰 Berita" to newsCount)
                    .forEachIndexed { index, (title, count) ->
                        Tab(
                            selected = selectedTab == index,
                            onClick  = { selectedTab = index },
                            text = {
                                Row(
                                    verticalAlignment     = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        title,
                                        fontWeight = if (selectedTab == index)
                                            FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (count > 0) {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                            Text("$count",
                                                color = MaterialTheme.colorScheme.onPrimary)
                                        }
                                    }
                                }
                            }
                        )
                    }
            }

            when (selectedTab) {

                0 -> {
                    when (val state = notesFavState) {
                        is NotesUiState.Loading -> LoadingState()
                        is NotesUiState.Empty   -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.Favorite, null,
                                        tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.35f),
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Text("Belum ada catatan favorit",
                                        fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Tekan ❤ pada catatan untuk menambahkannya",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp)
                                }
                            }
                        }
                        is NotesUiState.Content -> {
                            LazyColumn(
                                contentPadding      = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.notes, key = { it.id }) { note ->
                                    NoteCard(
                                        note            = note,
                                        onClick         = { onNoteClick(note.id) },
                                        onFavoriteClick = { noteViewModel.toggleFavorite(note.id) }
                                    )
                                }
                                item { Spacer(Modifier.height(80.dp)) }
                            }
                        }
                    }
                }

                1 -> {
                    if (bookmarkedArticles.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Bookmark, null,
                                    tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.35f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text("Belum ada berita tersimpan",
                                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Spacer(Modifier.height(6.dp))
                                Text("Tekan 🔖 pada berita untuk menyimpannya",
                                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding      = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(bookmarkedArticles, key = { it.url ?: it.title }) { article ->
                                ArticleCard(
                                    article      = article,
                                    isBookmarked = true,
                                    onClick      = { onArticleClick(article.id) },
                                    onBookmark   = { newsViewModel.toggleBookmark(article.id) }
                                )
                            }
                            item { Spacer(Modifier.height(80.dp)) }
                        }
                    }
                }
            }
        }
    }
}
