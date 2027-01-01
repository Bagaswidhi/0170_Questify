package com.gas.questify.repositori

import android.app.Application
import android.content.Context
import com.gas.questify.BuildConfig
import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.ErrorResponse
import com.gas.questify.modeldata.RefreshTokenRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val tokenManager: TokenManager
    val repositoryAuth: RepositoryAuth
    val repositoryUser: RepositoryUser
    val repositoryModul: RepositoryModul
    val repositoryChallenge: RepositoryChallenge
    val repositoryAnalitik: RepositoryAnalitik
}

class DefaultContainerApp(private val context: Context) : ContainerApp {

    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        coerceInputValues = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // Level.BASIC menjaga Logcat tetap ringan saat unggah/unduh PDF biner
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    // Retrofit khusus untuk /api/auth/refresh tanpa AuthInterceptor/Authenticator
    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val refreshApiService: ServiceApiQuestify by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(refreshClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ServiceApiQuestify::class.java)
    }

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath

        // Endpoint publik tidak perlu header Authorization
        if (path.endsWith("/api/auth/login") || path.endsWith("/api/auth/refresh")) {
            return@Interceptor chain.proceed(original)
        }

        val token = tokenManager.readAccessToken()
        val requestBuilder = original.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    private val tokenAuthenticator = TokenAuthenticator(
        tokenManager = tokenManager,
        refreshApiService = refreshApiService
    )

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val serviceApi: ServiceApiQuestify by lazy {
        retrofit.create(ServiceApiQuestify::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApi, tokenManager, json)
    }

    override val repositoryUser: RepositoryUser by lazy {
        JaringanRepositoryUser(serviceApi, json)
    }

    override val repositoryModul: RepositoryModul by lazy {
        JaringanRepositoryModul(serviceApi, context, json)
    }

    override val repositoryChallenge: RepositoryChallenge by lazy {
        JaringanRepositoryChallenge(serviceApi, json)
    }

    override val repositoryAnalitik: RepositoryAnalitik by lazy {
        JaringanRepositoryAnalitik(serviceApi, json)
    }
}

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiService: ServiceApiQuestify
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/api/auth/login") || path.endsWith("/api/auth/refresh")) {
            return null
        }

        // Batasi percobaan ulang agar tidak terjadi infinite loop saat 401
        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(this) {
            val currentToken = tokenManager.readAccessToken()
            val failedHeader = response.request.header("Authorization")

            // Jika request lain sudah memperbarui token lebih dulu, langsung gunakan token baru
            if (!currentToken.isNullOrBlank() && failedHeader != "Bearer $currentToken") {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = tokenManager.readRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.clearSession() }
                return null
            }

            return try {
                val refreshResponse = refreshApiService
                    .refreshToken(RefreshTokenRequest(refreshToken))
                    .execute()

                val statusCode = refreshResponse.code()
                val refreshData = refreshResponse.body()?.data
                val newAccessToken = refreshData?.accessToken
                val newRefreshToken = refreshData?.refreshToken

                when {
                    refreshResponse.isSuccessful &&
                            !newAccessToken.isNullOrBlank() &&
                            !newRefreshToken.isNullOrBlank() -> {
                        // Simpan pasangan accessToken & refreshToken baru hasil rotasi DB
                        runBlocking {
                            tokenManager.updateTokens(newAccessToken, newRefreshToken)
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    }
                    statusCode == 400 || statusCode == 401 || statusCode == 403 -> {
                        // Refresh Token ditolak, kedaluwarsa, atau tidak valid -> force logout
                        refreshResponse.errorBody()?.close()
                        runBlocking { tokenManager.clearSession() }
                        null
                    }
                    statusCode in 500..599 || statusCode == 408 || statusCode == 429 -> {
                        // Error server sementara / rate limit -> pertahankan sesi agar data luring tetap bisa diakses
                        refreshResponse.errorBody()?.close()
                        null
                    }
                    else -> {
                        // Respons non-otentikasi lain (mis. 2xx tidak lengkap) -> jangan paksa logout
                        refreshResponse.errorBody()?.close()
                        null
                    }
                }
            } catch (_: Exception) {
                // Jangan hapus sesi saat gangguan jaringan sementara agar PDF luring tetap bisa dibaca
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}

/**
 * Helper terpusat untuk menerjemahkan error jaringan dan JSON ErrorResponse Express.
 */
fun parseApiError(throwable: Throwable, json: Json): String {
    return when (throwable) {
        is HttpException -> {
            val rawBody = try {
                throwable.response()?.errorBody()?.use { it.string() }
            } catch (_: Exception) {
                null
            }
            val parsedMessage = try {
                if (!rawBody.isNullOrBlank()) {
                    json.decodeFromString(ErrorResponse.serializer(), rawBody).message
                } else {
                    ""
                }
            } catch (_: Exception) {
                ""
            }
            parsedMessage.ifBlank { "Terjadi kesalahan server (HTTP ${throwable.code()})." }
        }
        is SocketTimeoutException -> "Waktu koneksi ke server habis. Silakan coba kembali."
        is UnknownHostException, is ConnectException ->
            "Tidak dapat terhubung ke server. Periksa koneksi jaringan Anda."
        else -> throwable.message?.takeIf { it.isNotBlank() }
            ?: "Terjadi kesalahan yang tidak diketahui."
    }
}

/**
 * Helper terpusat untuk menjalankan panggilan API sambil meneruskan CancellationException
 * (cooperative cancellation) dan menerjemahkan error jaringan/HTTP menjadi pesan ramah pengguna.
 */
suspend fun <T> safeApiCall(
    json: Json,
    block: suspend () -> T
): T {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw Exception(parseApiError(e, json), e)
    }
}

class QuestifyApplication : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
