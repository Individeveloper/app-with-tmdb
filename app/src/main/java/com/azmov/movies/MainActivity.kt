package com.azmov.movies

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.azmov.movies.R
import com.azmov.movies.ui.theme.MoviesTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoviesTheme {
                appNavigation()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    name: String,
    username: String,
    onNavigateToProfile: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val navController = rememberNavController()
    val movieViewModel: MovieViewModel = viewModel()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var isSearchActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    var selectedBottomBar by remember { mutableStateOf(0) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AccountDrawerSheet(
                name = name,
                username = username,
                onProfileClick = onNavigateToProfile,
                onLogoutClick = onLogoutClick
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (isSearchActive) {
                    TopAppBar(
                        title = {
                            TextField(
                                value = movieViewModel.searchQuery,
                                onValueChange = { newValue ->
                                    movieViewModel.updateSearchQuery(newValue)
                                    if (newValue.isEmpty()) movieViewModel.loadCategory(
                                        movieViewModel.currentCategory
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .focusRequester(focusRequester),
                                placeholder = { Text("Search...") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search Icon"
                                    )
                                },
                                trailingIcon = {
                                    if (movieViewModel.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = {
                                            movieViewModel.updateSearchQuery("")
                                            movieViewModel.loadCategory(movieViewModel.currentCategory)
                                            focusManager.clearFocus()
                                        }) {
                                            Icon(
                                                Icons.Default.Clear,
                                                contentDescription = "Clear Text"
                                            )
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(
                                    imeAction = androidx.compose.ui.text.input.ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        movieViewModel.searchMovies()
                                        focusManager.clearFocus()
                                    }
                                ),
                                singleLine = true,
                                shape = MaterialTheme.shapes.large,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    cursorColor = MaterialTheme.colorScheme.onPrimary,
                                    focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                    focusedPlaceholderColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                                    focusedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
                                    unfocusedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
                                    focusedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                                    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                                )
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                isSearchActive = false
                                movieViewModel.updateSearchQuery("")
                                movieViewModel.loadCategory(movieViewModel.currentCategory)
                            }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary
                        )

                    )
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                    }

                } else {
                    TopAppBar(
                        title = {
                            Text(
                                "TMDB Data",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Open",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(Icons.Default.Search, "search", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    )
                }

            },
            bottomBar = {
                BottomAppBar {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedBottomBar == 0,
                            onClick = {
                                selectedBottomBar = 0
                                movieViewModel.loadCategory(MovieViewModel.Category.POPULAR_MOVIES)
                            },
                            label = { Text("Movies") },
                            icon = { Icon(Icons.Default.Movie, contentDescription = null) },
                        )
                        NavigationBarItem(
                            selected = selectedBottomBar == 1,
                            onClick = {
                                selectedBottomBar = 1
                                movieViewModel.loadCategory(MovieViewModel.Category.POPULAR_TV)
                            },
                            label = { Text("TV Shows") },
                            icon = { Icon(Icons.Default.Tv, contentDescription = null) }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Surface(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                NavHost(navController = navController, startDestination = "list_screen") {
                    composable("list_screen") {
                        MovieListScreen(
                            viewModel = movieViewModel,
                            onMovieClick = { movieId ->
                                navController.navigate("detail_screen/$movieId")
                            }
                        )
                    }

                    composable("detail_screen/{movieId}") { backStackEntry ->
                        val movieIdString = backStackEntry.arguments?.getString("movieId")
                        val movieId = movieIdString?.toIntOrNull()

                        if (movieId != null) {
                            DetailMovie(
                                movieId = movieId,
                                viewModel = movieViewModel,
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onActorClick = { personId ->
                                    navController.navigate("actor_profile/${personId}")
                                }
                            )
                        }
                    }

                    composable("actor_profile/{personId}") { backStackEntry ->
                        val idString = backStackEntry.arguments?.getString("personId")
                        val id = idString?.toIntOrNull()
                        val movieViewModel: MovieViewModel = viewModel()

                        if (id != null) {
                            ActorBiodata(
                                personId = id,
                                viewModel = movieViewModel,
                                onBackClick = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun appNavigation() {
    val rootNavController = rememberNavController()
    NavHost(navController = rootNavController, startDestination = "main_screen/guest/user") {
        composable("login") {
            loginScreen(
                onLoginSuccess = { account ->

                    val safeName = Uri.encode(account.name)
                    val safeUsername = Uri.encode(account.username)
                    rootNavController.navigate("main_screen/${safeName}/${safeUsername}") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("main_screen/{name}/{username}") { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: "User"
            val username = backStackEntry.arguments?.getString("username") ?: "Unknown"

            MainScreen(
                name = name,
                username = username,
                onNavigateToProfile = { rootNavController.navigate("profile_screen/$username") },
                onLogoutClick = {
                    rootNavController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                })
        }
        composable("profile_screen/{currentUsername}") { backStackEntry ->
            val currentUsername = backStackEntry.arguments?.getString("currentUsername")

            ProfileScreen(
                currentUsername = currentUsername ?: "",
                onProfileUpdate = { updatedAccount ->
                    rootNavController.navigate("main_screen/${updatedAccount.name}/${updatedAccount.username}") {
                        popUpTo("main_screen") { inclusive = true }
                    }
                },
                onBackClick = {
                    rootNavController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun AccountDrawerSheet(
    name: String,
    username: String,
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val initials = name.split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .joinToString("")
        .take(2)
        .uppercase()

    ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "@$username",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
            )

        }
        Spacer(modifier = Modifier.height(12.dp))

        NavigationDrawerItem(
            label = { Text("My Profile") },
            selected = false,
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        NavigationDrawerItem(
            label = { Text("Logout", color = MaterialTheme.colorScheme.error) },
            selected = false,
            onClick = onLogoutClick,
            icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}

@Composable
fun MovieListScreen(viewModel: MovieViewModel = viewModel(), onMovieClick: (Int) -> Unit) {
    LaunchedEffect(Unit) {
        if (viewModel.movies.isEmpty()) {
            viewModel.loadCategory(viewModel.currentCategory)
        }

    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f), contentAlignment = Alignment.Center
        ) {
            when {
                viewModel.isLoading -> CircularProgressIndicator()
                viewModel.errorMessage != null -> Text(
                    text = viewModel.errorMessage ?: "Error",
                    color = MaterialTheme.colorScheme.error
                )

                viewModel.movies.isEmpty() -> Text("Not Found")

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item {
                            TrendingSection(
                                viewModel = viewModel,
                                onItemClick = { id ->
                                    onMovieClick(id)
                                }
                            )
                        }

                        item {
                            HorizontalDivider(modifier = Modifier.height(16.dp), thickness = 2.dp)
                        }


                        items(viewModel.movies) { movie ->
                            MovieItem(movie, onMovieClick)
                        }
                        if (viewModel.searchQuery.isEmpty()) {
                            item {
                                PaginationBar(
                                    viewModel.currentPage,
                                    { page -> viewModel.goToPage(page) })
                            }
                        }
                    }

                }
            }
        }

    }
}

@Composable
fun MovieItem(movie: MovieList, onItemClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            // Menghapus clickable di modifier card langsung, pindahkan ke properti onClick Card agar ada efek ripple M3
            .padding(horizontal = 4.dp, vertical = 4.dp),
        onClick = { onItemClick(movie.id) },
        shape = RoundedCornerShape(16.dp), // Sudut lebih modern
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow, // Warna surface M3 yang lebih lembut
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${movie.posterPath}",
                contentDescription = movie.displayTitle,
                modifier = Modifier
                    .width(110.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)), // Gambar membulat di sisi kiri saja
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .weight(1f) // Memastikan kolom mengambil sisa ruang
            ) {
                Text(
                    text = movie.displayTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.overview,
                    maxLines = 3,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, // Warna teks lebih redup untuk hierarki
                    overflow = TextOverflow.Ellipsis // Tambahkan titik-titik jika kepanjangan
                )
            }
        }
    }
}

@Composable
fun DetailMovie(
    movieId: Int,
    viewModel: MovieViewModel,
    onBackClick: () -> Unit,
    onActorClick: (Int) -> Unit
) {
    val isTvShow = viewModel.currentCategory == MovieViewModel.Category.POPULAR_TV
    viewModel.getDetails(movieId, isTvShow)

    val movie = viewModel.movies.find { it.id == movieId }

    // Mengambil tinggi layar perangkat
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    if (movie == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(screenHeight * 0.55f) // Mengambil 55% dari tinggi layar (Lebih responsif)
        ) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w780${movie.posterPath}", // Resolusi sedikit lebih besar untuk hero image
                contentDescription = "Poster ${movie.displayTitle}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Gradien yang lebih halus (menggunakan 3 titik warna)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.4f),
                                MaterialTheme.colorScheme.background
                            ),
                            startY = 100f
                        )
                    )
            )

            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .offset(y = (-40).dp) // Tarik sedikit lebih ke atas
        ) {
            Text(
                text = movie.displayTitle,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Director: ${viewModel.director}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            Text(
                text = "Overview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = movie.overview,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 26.sp, // Jarak antar baris diperlebar agar mudah dibaca
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))
            CastSection(viewModel.cast.take(10), onActorClick = onActorClick)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PaginationBar(currentPage: Int, onPageSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = { onPageSelect(currentPage - 1) },
            enabled = currentPage > 1
        ) {
            Text("Prev")
        }

        for (page in (currentPage..currentPage + 2)) {
            Button(
                onClick = { onPageSelect(page) },
                modifier = Modifier.padding(horizontal = 4.dp),
                colors = if (page == currentPage) {
                    ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
                } else {
                    ButtonDefaults.buttonColors(MaterialTheme.colorScheme.secondary)
                }
            ) {
                Text(page.toString())
            }
        }

        TextButton(onClick = { onPageSelect(currentPage + 1) }) {
            Text("Next")
        }
    }
}

@Composable
fun CastSection(castList: List<Cast>, onActorClick: (Int) -> Unit) {
    Text(
        text = "Actor & Actrees",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(bottom = 16.dp)
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(castList) { actor ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onActorClick(actor.id) }) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w185${actor.profilePath}",
                    contentDescription = actor.name,
                    modifier = Modifier
                        .size(85.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = actor.name,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(90.dp),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun loginScreen(viewModel: LoginViewModel = viewModel(), onLoginSuccess: (Account) -> Unit) {
    // State untuk melihat/menyembunyikan password
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Mengganti solid color dengan gradien yang lembut
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp), // Elevasi ditinggikan sedikit
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = "Logo",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Sign in to continue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = viewModel.inputUsername,
                    onValueChange = { viewModel.updateUsername(it) },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = viewModel.inputPassword ?: "",
                    onValueChange = { viewModel.updatePassword(it) },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = "Toggle password visibility")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                if (viewModel.errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = viewModel.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { viewModel.performLogin(onSuccess = { onLoginSuccess(it) }) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    currentUsername: String,
    viewModel: ProfileViewModel = viewModel(),
    onProfileUpdate: (Account) -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(currentUsername) {
        viewModel.setInitialData(currentUsername)
    }

    IconButton(
        onClick = onBackClick,
        modifier = Modifier
            .padding(vertical = 32.dp, horizontal = 16.dp)

    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(32.dp))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Edit Profile", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = viewModel.inputUsername,
            onValueChange = { viewModel.updateInputUsername(it) },
            label = { Text("New Username") },
            leadingIcon = { Icon(Icons.Default.Person, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = viewModel.inputPassword,
            onValueChange = { viewModel.updateInputPassword(it) },
            label = { Text("New Password") },
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        if (viewModel.message != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = viewModel.message!!,
                color = if (viewModel.message!!.contains("successful")) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                viewModel.saveChanges(
                    oldUsername = currentUsername,
                    onSuccess = { updatedAccount ->
                        onProfileUpdate(updatedAccount)
                    }
                )
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Save")
        }
    }
}

@Composable
fun ActorBiodata(personId: Int, viewModel: MovieViewModel, onBackClick: () -> Unit) {
    LaunchedEffect(personId) {
        viewModel.getActorProfile(personId)
    }
    val actor = viewModel.actorDetail

    if (actor != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Bagian TopBar kustom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w500${actor.profilePath}",
                    contentDescription = actor.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape) // Mengubah foto aktor menjadi bulat
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = actor.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Born: ${actor.birthday ?: "Unknown"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
                )
            }

            // Bagian Biografi
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "Biography",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (actor.biography.isNullOrBlank()) {
                    Text(
                        text = "We don't have a biography for ${actor.name}.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = actor.biography,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun TrendingToggle(selectedWindow: String, onWindowSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) // Latar belakang abu-abu transparan untuk wadah
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val dayBgColor by animateColorAsState(
            targetValue = if (selectedWindow == "day") MaterialTheme.colorScheme.primary else Color.Transparent,
            animationSpec = tween(300)
        )
        val dayTextColor by animateColorAsState(
            targetValue = if (selectedWindow == "day") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = tween(300)
        )

        val weekBgColor by animateColorAsState(
            targetValue = if (selectedWindow == "week") MaterialTheme.colorScheme.primary else Color.Transparent,
            animationSpec = tween(300)
        )
        val weekTextColor by animateColorAsState(
            targetValue = if (selectedWindow == "week") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = tween(300)
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(dayBgColor)
                .clickable { onWindowSelected("day") }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(text = "Today", color = dayTextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(weekBgColor)
                .clickable { onWindowSelected("week") }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(text = "This Week", color = weekTextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun TrendingSection(viewModel: MovieViewModel, onItemClick: (Int) -> Unit) {
    LaunchedEffect(Unit) {
        if (viewModel.trendingList.isEmpty()) {
            viewModel.getTrending("day")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Trending",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            TrendingToggle(
                selectedWindow = viewModel.trendingTimeWindow,
                onWindowSelected = { selectedTab ->
                    viewModel.getTrending(selectedTab)
                }
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))

    if (viewModel.isTrendingLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(viewModel.trendingList) { item ->
                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable { onItemClick(item.id) }
                ) {
                    AsyncImage(
                        model = "https://image.tmdb.org/t/p/w200${item.posterPath}",
                        contentDescription = item.displayTitle,
                        modifier = Modifier
                            .height(180.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.displayTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2
                    )
                }
            }
        }
    }

}

