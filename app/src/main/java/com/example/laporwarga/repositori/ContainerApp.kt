package com.example.laporwarga.repositori

import android.app.Application
import android.content.Context
import com.example.laporwarga.apiservice.ServiceApiLaporWarga
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val repositoryLaporWarga: RepositoryLaporWarga
    val sessionManager: SessionManager
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // Alamat backend lokal untuk Android Emulator (10.0.2.2 mengarah ke localhost host)
    private val baseUrl = "http://10.0.2.2:3000/api/"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        coerceInputValues = true
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(context.applicationContext)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Klien khusus pembaruan refresh token tanpa authenticator agar tidak terjadi rekursi
    private val refreshHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val refreshRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(refreshHttpClient)
            .build()
    }

    private val refreshApiService: ServiceApiLaporWarga by lazy {
        refreshRetrofit.create(ServiceApiLaporWarga::class.java)
    }

    private val mainHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionManager))
            .authenticator(TokenAuthenticator(sessionManager) { refreshApiService })
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(mainHttpClient)
            .build()
    }

    private val serviceApi: ServiceApiLaporWarga by lazy {
        retrofit.create(ServiceApiLaporWarga::class.java)
    }

    override val repositoryLaporWarga: RepositoryLaporWarga by lazy {
        JaringanRepositoryLaporWarga(serviceApi, sessionManager, jsonConfig)
    }
}

class AplikasiLaporWarga : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
