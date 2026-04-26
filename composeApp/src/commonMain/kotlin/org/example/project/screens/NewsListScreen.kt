package org.example.project.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.example.project.model.Article
import org.example.project.model.UiState
import org.example.project.viewmodel.NewsViewModel
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsListScreen(
    viewModel      : NewsViewModel,
    onArticleClick : (String) -> Unit,
    onMenuClick    : () -> Unit = {}
) {
    val uiState       by viewModel.uiState.collectAsState()
    val isRefreshing  by viewModel.isRefreshing.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()

    // searchQuery & selectedCategory adalah mutableStateOf di ViewModel
    val searchQuery      = viewModel.searchQuery
    val selectedCategory = viewModel.selectedCategory

    var isSearchActive by remember { mutableStateOf(false) }

    val categories = listOf(
        "Top Headlines","technology","business",
        "health","science","sports","entertainment"
    )

    fun categoryLabel(cat: String) = when (cat) {
        "Top Headlines" -> "Top"
        "technology"    -> "Teknologi"
        "business"      -> "Bisnis"
        "health"        -> "Kesehatan"
        "science"       -> "Sains"
        "sports"        -> "Olahraga"
        "entertainment" -> "Hiburan"
        else            -> cat
    }

    Scaffold(
        topBar = {
            if (isSearchActive) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearchActive = false
                            viewModel.onSearchQueryChange("")
                        }) { Icon(Icons.Default.ArrowBack, "Kembali") }
                    },
                    title = {
                        TextField(
                            value         = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            placeholder   = { Text("Cari berita...") },
                            singleLine    = true,
                            colors        = TextFieldDefaults.colors(
                                focusedContainerColor   = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor   = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    },
                    actions = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, "Hapus")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            } else {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onMenuClick) {
                            Icon(Icons.Default.Menu, "Menu",
                                tint = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                    title = {
                        Column {
                            Text("Berita Terkini", fontWeight = FontWeight.Bold)
                            Text(
                                categoryLabel(selectedCategory),
                                fontSize = 12.sp,
                                color    = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, "Cari",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { viewModel.refresh() }) {
                            Icon(Icons.Default.Refresh, "Refresh",
                                tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            if (isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color    = MaterialTheme.colorScheme.primary
                )
            }

            LazyRow(
                contentPadding        = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick  = { viewModel.onCategorySelected(cat) },
                        label    = { Text(categoryLabel(cat), fontSize = 12.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor     = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            when (val state = uiState) {
                is UiState.Loading -> LoadingState()

                is UiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📡", fontSize = 60.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                state.message,
                                color      = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                            if (state.canRetry) {
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { viewModel.refresh() }) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyState()
                    } else {
                        LazyColumn(
                            contentPadding      = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.data, key = { it.url ?: it.title }) { article ->
                                ArticleCard(
                                    article      = article,
                                    isBookmarked = bookmarkedIds.contains(article.id),
                                    onClick      = { onArticleClick(article.id) },
                                    onBookmark   = { viewModel.toggleBookmark(article.id) }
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

@Composable
fun ArticleCard(
    article      : Article,
    isBookmarked : Boolean = false,
    onClick      : () -> Unit,
    onBookmark   : () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth().clickable { onClick() },
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            article.urlToImage?.let { imgUrl ->
                AsyncImage(
                    model              = imgUrl,
                    contentDescription = article.title,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(10.dp))
            }
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                Text(
                    text       = article.title,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 14.sp,
                    maxLines   = 2,
                    overflow   = TextOverflow.Ellipsis,
                    color      = MaterialTheme.colorScheme.onSurface,
                    modifier   = Modifier.weight(1f)
                )
                IconButton(onClick = onBookmark, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector        = if (isBookmarked) Icons.Filled.Bookmark
                                             else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint               = if (isBookmarked) MaterialTheme.colorScheme.primary
                                             else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier           = Modifier.size(18.dp)
                    )
                }
            }
            article.source?.name?.let { src ->
                Text(src, fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium)
            }
            article.description?.let { desc ->
                Spacer(Modifier.height(4.dp))
                Text(desc, fontSize = 12.sp, maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
