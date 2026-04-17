package com.example.myapplication


import android.util.Log
import android.view.Window
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {
    var movies by mutableStateOf<List<MovieList>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var currentPage = 1
        private set
    var isLoadingMore by mutableStateOf(false)
        private set
    var cast by mutableStateOf<List<Cast>>(emptyList())
        private set
    var director by mutableStateOf("")
        private set
    var actorDetail by mutableStateOf<ActorData?>(null)
        private set
    var trendingList by mutableStateOf<List<MovieList>>(emptyList())
        private set
    var trendingTimeWindow by mutableStateOf("day")
        private set
    var isTrendingLoading by mutableStateOf(true)

    enum class Category(val displayName: String) {
        POPULAR_MOVIES("Popular Movies"),
        TOP_RATED_MOVIES("Top Rated Movies"),
        POPULAR_TV("Popular TV Shows")
    }

    private val repository = ApiService()
    private val apikey = BuildConfig.APIKEY

    var currentCategory by mutableStateOf(Category.POPULAR_MOVIES)
        private set

    fun loadCategory(category: Category, isRefresh: Boolean = true) {
        currentCategory = category
        searchQuery = ""

        if (isRefresh) {
            currentPage = 1
            isLoadingMore = true
        } else {
            isLoadingMore = true
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = when (category) {
                    Category.POPULAR_MOVIES -> repository.getPopularMovies(apikey, currentPage)
                    Category.TOP_RATED_MOVIES -> repository.getTopRatedMovies(apikey, currentPage)
                    Category.POPULAR_TV -> repository.getPopularTvShows(apikey, currentPage)
                }
                movies = response.results
            } catch (e: Exception) {
                errorMessage = "Gagal memuat kategori ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }


    fun updateSearchQuery(query: String) {
        searchQuery = query

    }

    fun searchMovies() {
        if (searchQuery.isBlank()) {
            loadCategory(currentCategory)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repository.searchMovies(apikey, searchQuery)
                movies = response.results
            } catch (e: Exception) {
                errorMessage = "Gagal mencari data: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun goToPage(page: Int) {
        if (page < 1 || page == currentPage || isLoading) return
        currentPage = page
        loadCurrentPage()
    }

    fun loadCurrentPage() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = when (currentCategory) {
                    Category.POPULAR_MOVIES -> repository.getPopularMovies(apikey, currentPage)
                    Category.TOP_RATED_MOVIES -> repository.getTopRatedMovies(apikey, currentPage)
                    Category.POPULAR_TV -> repository.getPopularTvShows(apikey, currentPage)
                }
                movies = response.results
            } catch (e: Exception) {
                errorMessage = "Gagal memuat kategori ${e.localizedMessage}"
            } finally {
                isLoading = false
            }

        }
    }

    fun getDetails(id: Int, isTvShow: Boolean) {
        viewModelScope.launch {
            isLoading = true
            try {
                val credit = if (isTvShow) {
                    repository.getCreditTv(id, apikey)
                } else {
                    repository.getCreditMovies(id, apikey)
                }
                cast = credit.cast.take(10)

                director = if (isTvShow) {
                    credit.crew.find { it.job == "Executive Producer" }?.name ?: "N/A"
                } else {
                    credit.crew.find { it.job == "Director" }?.name ?: "Unknown"
                }

            } catch (e: Exception) {
                errorMessage = e.localizedMessage
            } finally {
                isLoading = false
            }
        }
    }
    fun getActorProfile(personId: Int){
        viewModelScope.launch {
            try {
                actorDetail = null
                val result = repository.getActorBiodata(personId = personId, apikey = apikey)
                actorDetail = result
            } catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun getTrending(timeWindow: String){
        viewModelScope.launch {
            try {
                isTrendingLoading = true
                trendingTimeWindow = timeWindow
                trendingList = emptyList()

                val response = repository.fetchTrending(timeWindow = timeWindow,apikey=apikey)

                trendingList = response.results

            } catch (e: Exception){
                e.printStackTrace()
            } finally {
                isTrendingLoading = false
            }
        }
    }
}

class LoginViewModel : ViewModel() {
    var inputUsername by mutableStateOf("")
        private set
    var inputPassword by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateUsername(newText: String) {
        inputUsername = newText
    }

    fun updatePassword(newText: String) {
        inputPassword = newText
    }

    fun performLogin(onSuccess: (Account) -> Unit) {
        if (inputUsername.isBlank() || inputPassword.isNullOrBlank()) {
            errorMessage = "Username dan Password tidak boleh kosong!"
            return
        }
        val matchedAccount = dummyAccount.find { account ->
            account.username == inputUsername && account.pin == inputPassword
        }
        if (matchedAccount != null) {
            errorMessage = null
            onSuccess(matchedAccount)
        } else {
            errorMessage = "Username atau Password salah!"
        }

    }
}

class ProfileViewModel : ViewModel() {
    var inputUsername by mutableStateOf("")
        private set
    var inputPassword by mutableStateOf("")
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun updateInputUsername(newText: String){inputUsername = newText}
    fun updateInputPassword(newText: String){inputPassword = newText}

    fun setInitialData(currentUsername: String){
        if (inputUsername.isEmpty()){
            val account = dummyAccount.find {it.username == currentUsername}
            if (account != null){
                inputUsername = account.username
                inputPassword = account.pin
            }
        }
    }

    fun SaveChanges(oldUsername: String, onSuccess: (Account) -> Unit){
        if(inputUsername.isBlank() || inputPassword.isBlank()){
            message = "Username dan Password tidak boleh kosong"
            return
        }

        val index = dummyAccount.indexOfFirst { it.username == oldUsername }

        if (index != -1){
            val updateAccount = dummyAccount[index].copy(
                username = inputUsername,
                pin = inputPassword
            )

            dummyAccount[index] = updateAccount

            message = "Perubahan berhasil disimpan"

            onSuccess(updateAccount)
        } else {
            message = "Gagal menyimpan perubahan"
        }
    }
}