package com.example.traders.core.network
import com.example.traders.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.Interceptor

object NetworkModule{
    private val json =Json{
        ignoreUnknownKeys=  true
        isLenient=true
    }
    private val client = OkHttpClient.Builder()

        .addInterceptor(
            Interceptor { chain ->

                val request = chain.request()
                    .newBuilder()
                    .addHeader(
                        "apikey",
                        BuildConfig.SUPABASE_ANON_KEY
                    )
                    .addHeader(
                        "Authorization",
                        "Bearer ${BuildConfig.SUPABASE_ANON_KEY}"
                    )
                    .addHeader(
                        "Accept",
                        "application/json"
                    )
                    .build()

                chain.proceed(request)
            }
        )
        .build()
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.SUPABASE_URL)
        .client(client)
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()
            )
        )
        .build()
    val api: SuperbaseApi=retrofit.create(SuperbaseApi::class.java)


}