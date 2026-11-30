package com.sakib.mymoviehouse.data.remote

import com.sakib.mymoviehouse.data.model.HomeResponse
import com.sakib.mymoviehouse.data.model.StreamsResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

/** Retrofit interface for the user's Stremio-addon backend. */
interface StremioApi {

    /** GET home: first few catalogs + first items in one response. */
    @GET("api/home")
    suspend fun getHome(): HomeResponse

    /** GET streams for a title. type=movie|series; id=Stremio id (e.g. tt123 or tt123:S:E). */
    @GET("api/streams/{type}/{id}")
    suspend fun getStreams(@Path("type") type: String, @Path("id") id: String): StreamsResponse

    /** Absolute-URL GET (e.g. proxied or provider stream endpoint). */
    @GET
    suspend fun getAbsolute(@Url url: String): StreamsResponse

    companion object {
        /** Placeholder; change to your actual backend (VPS). */
        const val BASE_URL = "http://192.168.0.100:3001/"

        fun create(baseUrl: String = BASE_URL): StremioApi {
            val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            val client = OkHttpClient.Builder().addInterceptor(logging).build()
            return Retrofit.Builder()
                .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(StremioApi::class.java)
        }
    }
}
