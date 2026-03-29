package com.example.project_readeck.data

import com.example.project_readeck.data.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadeckNetworkClient @Inject constructor(
    private val prefsRepo: UserPreferencesRepository
) {
    private val mutex = Mutex()
    private var cachedApi: ReadeckApi? = null
    private var cachedUrl = ""
    private var cachedToken = ""

    suspend fun getApi(): ReadeckApi = mutex.withLock {
        val prefs = prefsRepo.userPreferencesFlow.first { it.apiToken.isNotEmpty() }
        val url = prefs.serverUrl.trimEnd('/')
        val token = prefs.apiToken
        if (cachedApi == null || url != cachedUrl || token != cachedToken) {
            cachedUrl = url
            cachedToken = token
            cachedApi = buildApi(url, token)
        }
        cachedApi!!
    }

    private fun buildApi(serverUrl: String, apiToken: String): ReadeckApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Authorization", "Bearer ${apiToken.filter { it.code in 0x21..0x7E }}")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        val base = "${if (serverUrl.isEmpty()) com.example.project_readeck.AppConstants.DEFAULT_SERVER_URL else serverUrl}/"
        return Retrofit.Builder()
            .baseUrl(base)
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReadeckApi::class.java)
    }
}
