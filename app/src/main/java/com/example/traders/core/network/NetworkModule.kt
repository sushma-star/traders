package com.example.traders.core.network

import android.util.Log
import com.example.traders.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okio.Buffer
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val TAG = "API"
    private const val MAX_LOG_BYTES = 256L * 1024L

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    /** Adds the Supabase headers to every call. */
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request()
            .newBuilder()
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            .addHeader("Accept", "application/json")
            .build()
        chain.proceed(request)
    }

    /** Prints URL, request body and response for every API call (Logcat tag "API"). */
    private val loggingInterceptor = Interceptor { chain ->
        val request = chain.request()
        val requestBody = request.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readUtf8()
        } ?: "<empty>"

        Log.d(TAG, "➡️ ${request.method} ${request.url}")
        Log.d(TAG, "➡️ Request body: $requestBody")

        val start = System.nanoTime()
        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            Log.e(TAG, "❌ ${request.url} failed: ${e.message}", e)
            throw e
        }
        val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)

        Log.d(TAG, "⬅️ ${response.code} ${request.url} (${tookMs}ms)")
        Log.d(TAG, "⬅️ Response: ${response.peekBody(MAX_LOG_BYTES).string()}")
        response
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(
            BuildConfig.SUPABASE_URL.let { url ->
                if (url.endsWith("/")) url else "$url/"
            }
        )
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val api: SupabaseApi = retrofit.create(SupabaseApi::class.java)
}
