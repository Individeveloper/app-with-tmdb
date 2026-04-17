package com.example.myapplication

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import okhttp3.Dispatcher
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.IOException


data class MovieResponse(val results: List<MovieList>)
data class MovieList(
    val id: Int,
    val title: String?,
    val name: String?,
    val overview: String,
    @SerializedName("poster_path")
    val posterPath: String?
) {
    val displayTitle: String
        get() = title ?: name ?: "Judul tidak diketahui"
}

data class ActorData(
    val id: Int,
    val name: String,
    val biography: String,
    val birthday: String?,
    @SerializedName("place_of_birth")
    val placeOfBirth: String?,
    @SerializedName("profile_path")
    val profilePath: String?
)

data class Crew(val name: String, val job: String)
data class Cast(
    val id: Int, val name: String, val character: String, @SerializedName("profile_path")
    val profilePath: String?
)

data class CreditResponse(val cast: List<Cast>, val crew: List<Crew>)
data class Account(val username: String, val pin: String, val name: String)

val dummyAccount = mutableListOf(
    Account("MRBeast", "1234", "Dicky Johnson"),
    Account("NecroSin", "halo", "Muhammad Yasin")
)

data class TrendingItems(
    val id: Int,
    @SerializedName("media_type")
    val mediaType: String,
    @SerializedName("poster_path")
    val posterPath: String? =null,
    val title: String? = null,
    val name: String? = null

) {
    val displayTitle: String
        get() = title?: name?: "Unknown"
}

data class TrendingResult(
    val results: List<TrendingItems>
)

class ApiService {
    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun searchMovies(apikey: String, query: String): MovieResponse {
        return withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/search/movie?api_key=$apikey&query=$query"
            val request = Request.Builder().url(url).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("https error: ${response.code}")
                }
                val responseBody = response.body?.string() ?: throw IOException("body null")
                gson.fromJson(responseBody, MovieResponse::class.java)
            }
        }
    }

    suspend fun getPopularMovies(apikey: String, page: Int): MovieResponse {
        return withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/movie/popular?api_key=$apikey&page=$page"

            val request = Request.Builder().url(url).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Error ${response.code}")
                }

                val responseBody = response.body?.string()
                    ?: throw IOException("Response body null")

                gson.fromJson(responseBody, MovieResponse::class.java)
            }

        }
    }

    suspend fun getTopRatedMovies(apikey: String, page: Int): MovieResponse {
        return withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/movie/top_rated?api_key=$apikey&page=$page"
            val request = Request.Builder().url(url).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("https error: ${response.code}")
                }
                val responseBody = response.body?.string() ?: throw IOException("body null")
                gson.fromJson(responseBody, MovieResponse::class.java)
            }
        }
    }

    suspend fun getPopularTvShows(apikey: String, page: Int): MovieResponse {
        return withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/tv/popular?api_key=$apikey&page=$page"
            val request = Request.Builder().url(url).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("https error: ${response.code}")
                }
                val responseBody = response.body?.string() ?: throw IOException("body null")
                gson.fromJson(responseBody, MovieResponse::class.java)
            }
        }
    }

    private suspend fun fetchCredit(url: String): CreditResponse {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("gagal mengambil data")
                gson.fromJson(response.body?.string(), CreditResponse::class.java)
            }
        }
    }

    suspend fun getCreditMovies(movieId: Int, apikey: String): CreditResponse {
        val url = "https://api.themoviedb.org/3/movie/$movieId/credits?api_key=$apikey"
        return fetchCredit(url)
    }

    suspend fun getCreditTv(TvId: Int, apikey: String): CreditResponse {
        val url = "https://api.themoviedb.org/3/tv/$TvId/credits?api_key=$apikey"
        return fetchCredit(url)
    }

    suspend fun getActorBiodata(personId: Int, apikey: String): ActorData {
        return withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/person/$personId?api_key=$apikey"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("gagal mengambil data")
                gson.fromJson(response.body?.string(), ActorData::class.java)
            }
        }
    }

    suspend fun fetchTrending(timeWindow: String = "day", apikey: String) : MovieResponse{
        return withContext(Dispatchers.IO) {
            val url = "https://api.themoviedb.org/3/trending/all/$timeWindow?api_key=$apikey"
            val request = Request.Builder().url(url).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("https error: ${response.code}")
                }
                val responseBody = response.body?.string() ?: throw IOException("body null")
                gson.fromJson(responseBody, MovieResponse::class.java)
            }
        }
    }

}