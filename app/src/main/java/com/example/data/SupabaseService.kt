package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface SupabaseService {

    @GET("rest/v1/channels")
    suspend fun getChannels(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*"
    ): List<SupabaseChannel>

    @POST("rest/v1/channels")
    @Headers("Content-Type: application/json", "Prefer: return=representation")
    suspend fun insertChannel(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body channel: SupabaseChannel
    ): List<SupabaseChannel>
}

object SupabaseClient {
    private const val BASE_URL = "https://sdlqyvbrpsgslfobuaxv.supabase.co/"
    private const val API_KEY = "sb_publishable_4jKqhgffut-oPmzry9JVXg_Bre2zwB_"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: SupabaseService = retrofit.create(SupabaseService::class.java)

    fun getApiKey(): String = API_KEY
    fun getAuthHeader(): String = "Bearer $API_KEY"
}
