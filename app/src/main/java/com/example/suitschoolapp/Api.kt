package com.example.suitschoolapp

import com.google.gson.annotations.SerializedName
import java.io.IOException
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val API_KEY = "reqres_89d48d9ba1a646b280575ac1dac3543d"

data class UserDto(
    val id: Int,
    val email: String?,
    @SerializedName("first_name") val firstName: String?,
    @SerializedName("last_name") val lastName: String?,
    val avatar: String?
)

data class UserResponse(
    val data: List<UserDto>?,
    @SerializedName("total_pages") val totalPages: Int
)

interface ApiService {
    @GET("api/users")
    suspend fun users(@Query("page") page: Int, @Query("per_page") perPage: Int): UserResponse
}

object Network {
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("x-api-key", API_KEY)
                    .build()
            )
        }
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl("https://reqres.in/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}

data class User(
    val id: Int,
    val email: String,
    val firstName: String,
    val lastName: String,
    val avatar: String
)

data class UserPage(val users: List<User>, val totalPages: Int)

class UserRepository(private val api: ApiService = Network.api) {
    suspend fun getUsers(page: Int): UserPage {
        val res = api.users(page, PAGE_SIZE)
        val users = res.data.orEmpty().map {
            User(it.id, it.email.orEmpty(), it.firstName.orEmpty(),
                it.lastName.orEmpty(), it.avatar.orEmpty())
        }
        return UserPage(users, res.totalPages)
    }

    private companion object { const val PAGE_SIZE = 10 }
}

fun Throwable.toMessage(): String = when (this) {
    is IOException -> "Tidak ada koneksi internet"
    is HttpException -> when (code()) {
        401, 403 -> "API key tidak valid"
        429 -> "Batas request tercapai"
        else -> "Server error (${code()})"
    }
    else -> "Terjadi kesalahan"
}