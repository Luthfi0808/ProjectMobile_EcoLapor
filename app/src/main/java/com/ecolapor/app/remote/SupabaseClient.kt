package com.ecolapor.app.remote

import com.ecolapor.app.BuildConfig
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    private const val SUPABASE_URL = "https://rmgqejlsqostmocjcgaq.supabase.co/rest/v1/"
    private const val SUPABASE_KEY = "sb_publishable_iAjKPrsjEXvaC1IpvYErQA_EmxvRaL-"

    // Setiap request otomatis diberi header autentikasi Supabase
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("apikey", SUPABASE_KEY)
            // Publishable key bukan JWT. Authorization hanya untuk JWT Supabase Auth.
            .build()
        chain.proceed(request)
    }

    // Log metode, URL, dan status HTTP saat debug, tanpa isi laporan atau API key.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        redactHeader("apikey")
        redactHeader("Authorization")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    val api: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(SUPABASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}
