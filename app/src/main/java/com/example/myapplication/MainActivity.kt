package com.example.myapplication

import android.R
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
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
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.SemanticsProperties.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.example.myapplication.ui.theme.MyApplicationTheme
import io.ktor.http.ContentType
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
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
                                        contentDescription = "Ikon Cari"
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
                                                contentDescription = "Hapus Teks"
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
                                    cursorColor = Color.White,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                                    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                                    focusedTrailingIconColor = Color.White,
                                    unfocusedTrailingIconColor = Color.White,
                                    focusedLeadingIconColor = Color.White,
                                    unfocusedLeadingIconColor = Color.White,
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
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0xFF3852B4),
                            titleContentColor = Color.White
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
                                color = Color.White
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0xFF3852B4)
                        ),
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Open",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(Icons.Default.Search, "search", tint = Color.White)
                            }
                        }
                    )
                }

            },
            bottomBar = {
                BottomAppBar() {
                    NavigationBar(
                    ) {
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
                    .fillMaxSize()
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
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$username@gmail.com",
                style = MaterialTheme.typography.bodyMedium

            )

        }
        Spacer(modifier = Modifier.height(12.dp))

        NavigationDrawerItem(
            label = { Text("Profil Saya") },
            selected = false,
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        NavigationDrawerItem(
            label = { Text("Keluar", color = MaterialTheme.colorScheme.error) },
            selected = false,
            onClick = onLogoutClick,
            icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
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
            .clickable { onItemClick(movie.id) },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF5E7AC4),
            contentColor = Color.White
        )
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${movie.posterPath}",
                contentDescription = null,
                modifier = Modifier
                    .width(100.dp)
                    .height(150.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = movie.displayTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.overview,
                    maxLines = 3,
                    style = MaterialTheme.typography.bodyMedium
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
    if (movie == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Film tidak ditemukan")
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
                .height(600.dp)
        ) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${movie.posterPath}",
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit
            )

            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.Black,
                    modifier = Modifier
                        .background(Color(0xFFF08D39), CircleShape)
                        .padding(8.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = movie.displayTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Text(
                text = "Director ${viewModel.director}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Overview",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = movie.overview,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            CastSection(viewModel.cast.take(10), onActorClick = onActorClick)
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Selamat Datang",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = viewModel.inputUsername,
            onValueChange = { viewModel.updateUsername(it) },
            label = { Text("Username") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = androidx.compose.ui.text.input.ImeAction.Done
            )
        )
        OutlinedTextField(
            value = viewModel.inputPassword ?: "",
            onValueChange = { viewModel.updatePassword(it) },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = androidx.compose.ui.text.input.ImeAction.Done
            )
        )

        if (viewModel.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = viewModel.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                viewModel.performLogin(
                    onSuccess = { matchedAccount ->
                        onLoginSuccess(matchedAccount)
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Masuk", fontSize = 16.sp)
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
        Text("Edit Profil", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = viewModel.inputUsername,
            onValueChange = { viewModel.updateInputUsername(it) },
            label = { Text("Username Baru") },
            leadingIcon = { Icon(Icons.Default.Person, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = viewModel.inputPassword,
            onValueChange = { viewModel.updateInputPassword(it) },
            label = { Text("Password Baru") },
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        if (viewModel.message != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = viewModel.message!!,
                color = if (viewModel.message!!.contains("berhasil")) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                viewModel.SaveChanges(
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
            Text("Simpan")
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBackClick,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        modifier = Modifier
                            .background(Color(0xFF08D39), CircleShape)
                            .padding(8.dp),
                        tint = Color.Black
                    )
                }
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w500${actor.profilePath}",
                    contentDescription = actor.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .align(Alignment.CenterHorizontally)
                )
            }


            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = actor.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Birth: ${actor.birthday ?: "Unknown"}",
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = "Biography",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (actor.biography.isNullOrBlank()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                ) {
                    Text(
                        text = "Biography not found",
                        style = MaterialTheme.typography.bodyLarge
                    )

                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Text(
                        text = actor.biography,
                        style = MaterialTheme.typography.bodyLarge
                    )

                }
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
            .background(Color.Transparent)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(if (selectedWindow == "day") Color(0xFF3852B4) else Color.Transparent)
                .clickable { onWindowSelected("day") }
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Today",
                color = if (selectedWindow == "day") Color.White else Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(if (selectedWindow == "week") Color(0xFF3852B4) else Color.Transparent)
                .clickable { onWindowSelected("week") }
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "This Week",
                color = if (selectedWindow == "week") Color.White else Color.Gray,
                fontWeight = FontWeight.Bold
            )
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
                color = Color(0xFFF08D39)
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

@Preview(showBackground = true)
@Composable
fun GreetingPrev() {
    MyApplicationTheme {

    }
}