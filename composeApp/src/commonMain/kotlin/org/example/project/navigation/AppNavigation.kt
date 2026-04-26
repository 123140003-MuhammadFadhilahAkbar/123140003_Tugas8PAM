package org.example.project.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import org.example.project.components.AppDrawerContent
import org.example.project.platform.NetworkMonitor
import org.example.project.screens.*
import org.example.project.viewmodel.*
import org.koin.compose.koinInject

sealed class BottomNavItem(
    val screen       : Screen,
    val icon         : ImageVector,
    val selectedIcon : ImageVector,
    val label        : String
) {
    object News      : BottomNavItem(Screen.News,      Icons.Default.Newspaper,      Icons.Filled.Newspaper,    "Berita")
    object Notes     : BottomNavItem(Screen.NoteList,  Icons.Default.NoteAlt,        Icons.Filled.NoteAlt,      "Catatan")
    object Favorites : BottomNavItem(Screen.Favorites, Icons.Default.FavoriteBorder, Icons.Filled.Favorite,     "Favorit")
    object Settings  : BottomNavItem(Screen.Settings,  Icons.Default.Settings,       Icons.Filled.Settings,     "Pengaturan")
    object Profile   : BottomNavItem(Screen.Profile,   Icons.Default.Person,         Icons.Filled.Person,       "Profil")
}

@Composable
fun AppNavigation() {
    val noteViewModel     : NoteViewModel     = koinInject()
    val newsViewModel     : NewsViewModel     = koinInject()
    val settingsViewModel : SettingsViewModel = koinInject()
    val profileViewModel  : ProfileViewModel  = koinInject()
    val networkMonitor    : NetworkMonitor    = koinInject()

    val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

    AnimatedContent(
        targetState    = isDarkMode,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label          = "theme_transition"
    ) { isDark ->
        MaterialTheme(
            colorScheme = if (isDark) buildDarkColorScheme() else buildLightColorScheme()
        ) {
            val navController = rememberNavController()
            val drawerState   = rememberDrawerState(DrawerValue.Closed)
            val scope         = rememberCoroutineScope()
            val navBackStack  by navController.currentBackStackEntryAsState()
            val currentRoute  = navBackStack?.destination?.route

            val primaryRoutes = listOf(
                Screen.News.route, Screen.NoteList.route,
                Screen.Favorites.route, Screen.Settings.route, Screen.Profile.route
            )

            ModalNavigationDrawer(
                drawerState     = drawerState,
                gesturesEnabled = currentRoute in primaryRoutes,
                drawerContent   = {
                    AppDrawerContent(
                        currentRoute  = currentRoute,
                        onNavigate    = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        onCloseDrawer = { scope.launch { drawerState.close() } }
                    )
                }
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar      = { AppBottomNavBar(navController) }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (currentRoute in primaryRoutes) {
                            NetworkStatusIndicator(
                                connectivityFlow = networkMonitor.observeConnectivity()
                            )
                        }

                        NavHost(
                            navController    = navController,
                            startDestination = Screen.News.route,
                            modifier         = Modifier.weight(1f)
                        ) {
                            composable(Screen.News.route) {
                                NewsListScreen(
                                    viewModel      = newsViewModel,
                                    onArticleClick = { id ->
                                        navController.navigate(Screen.ArticleDetail.createRoute(id))
                                    },
                                    onMenuClick = { scope.launch { drawerState.open() } }
                                )
                            }
                            composable(
                                route     = Screen.ArticleDetail.route,
                                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                            ) { back ->
                                val articleId = back.arguments?.getString("articleId") ?: return@composable
                                ArticleDetailScreen(
                                    articleId = articleId,
                                    viewModel = newsViewModel,
                                    onBack    = { navController.popBackStack() }
                                )
                            }
                            composable(Screen.NoteList.route) {
                                NoteListScreen(
                                    viewModel   = noteViewModel,
                                    onNoteClick = { id -> navController.navigate(Screen.NoteDetail.createRoute(id)) },
                                    onAddClick  = { navController.navigate(Screen.AddNote.route) },
                                    onMenuClick = { scope.launch { drawerState.open() } }
                                )
                            }
                            composable(Screen.Favorites.route) {
                                CombinedFavoritesScreen(
                                    noteViewModel  = noteViewModel,
                                    newsViewModel  = newsViewModel,
                                    onNoteClick    = { id -> navController.navigate(Screen.NoteDetail.createRoute(id)) },
                                    onArticleClick = { id -> navController.navigate(Screen.ArticleDetail.createRoute(id)) },
                                    onMenuClick    = { scope.launch { drawerState.open() } }
                                )
                            }
                            composable(Screen.Settings.route) {
                                SettingsScreen(
                                    viewModel   = settingsViewModel,
                                    onMenuClick = { scope.launch { drawerState.open() } }
                                )
                            }
                            composable(Screen.Profile.route) {
                                ProfileScreenWrapper(
                                    viewModel   = profileViewModel,
                                    onMenuClick = { scope.launch { drawerState.open() } }
                                )
                            }
                            composable(
                                route     = Screen.NoteDetail.route,
                                arguments = listOf(navArgument("noteId") { type = NavType.IntType })
                            ) { back ->
                                val noteId = back.arguments?.getInt("noteId") ?: return@composable
                                LaunchedEffect(noteId) { noteViewModel.loadNoteById(noteId) }
                                NoteDetailScreen(
                                    noteId    = noteId,
                                    viewModel = noteViewModel,
                                    onBack    = { navController.popBackStack() },
                                    onEdit    = { id -> navController.navigate(Screen.EditNote.createRoute(id)) }
                                )
                            }
                            composable(Screen.AddNote.route) {
                                AddNoteScreen(
                                    viewModel = noteViewModel,
                                    onBack    = { navController.popBackStack() },
                                    onSaved   = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route     = Screen.EditNote.route,
                                arguments = listOf(navArgument("noteId") { type = NavType.IntType })
                            ) { back ->
                                val noteId = back.arguments?.getInt("noteId") ?: return@composable
                                EditNoteScreen(
                                    noteId    = noteId,
                                    viewModel = noteViewModel,
                                    onBack    = { navController.popBackStack() },
                                    onSaved   = {
                                        navController.popBackStack(Screen.NoteList.route, false)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomNavBar(navController: NavController) {
    val items = listOf(
        BottomNavItem.News, BottomNavItem.Notes, BottomNavItem.Favorites,
        BottomNavItem.Settings, BottomNavItem.Profile
    )
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute  = navBackStack?.destination?.route
    if (currentRoute !in items.map { it.screen.route }) return

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
        items.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick  = {
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true; restoreState = true
                    }
                },
                icon   = { Icon(if (selected) item.selectedIcon else item.icon, item.label) },
                label  = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = MaterialTheme.colorScheme.primary,
                    selectedTextColor   = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor      = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

private val PrimaryBlue    = Color(0xFF1A73E8)
private val AccentCyan     = Color(0xFF00BCD4)
private val SurfaceLight   = Color(0xFFF8FAFF)
private val TextPrimary    = Color(0xFF1C1C2E)
private val TextSecondary  = Color(0xFF6B7280)
private val DarkBackground = Color(0xFF0F1117)
private val DarkSurface    = Color(0xFF1A1D26)
private val DarkSurfaceVar = Color(0xFF252836)
private val DarkOnSurface  = Color(0xFFE8EAF0)
private val DarkOnSurfVar  = Color(0xFF9EA3B0)
private val DarkPrimary    = Color(0xFF7AB3F5)
private val DarkOutline    = Color(0xFF2E3347)

fun buildLightColorScheme() = lightColorScheme(
    primary = PrimaryBlue, secondary = AccentCyan, background = SurfaceLight,
    surface = Color(0xFFFFFFFF), surfaceVariant = SurfaceLight,
    onPrimary = Color.White, onBackground = TextPrimary, onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary, error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    outline = Color(0xFFE0E4F0), primaryContainer = Color(0xFFD3E4FF)
)

fun buildDarkColorScheme() = darkColorScheme(
    primary = DarkPrimary, secondary = AccentCyan, background = DarkBackground,
    surface = DarkSurface, surfaceVariant = DarkSurfaceVar,
    onPrimary = Color(0xFF003060), onBackground = DarkOnSurface, onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfVar, error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    outline = DarkOutline, primaryContainer = Color(0xFF004496)
)