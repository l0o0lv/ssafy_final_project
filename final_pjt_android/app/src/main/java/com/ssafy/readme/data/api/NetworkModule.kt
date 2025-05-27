package com.ssafy.readme.data.api

import com.google.gson.GsonBuilder
import com.ssafy.readme.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    //TODO ssafy 컴퓨터에서 localproperties 설정하고 주석 지우기
//    private const val BASE_URL = "http://13.124.54.45:8080/"
    private const val BASE_URL = BuildConfig.BASE_URL

    // Gson 설정
    private val gson = GsonBuilder()
        .setLenient()
        .create()

    // 로깅 인터셉터
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }



    // 공통 헤더 인터셉터
    private val headerInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val newRequest = originalRequest.newBuilder()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .build()
        chain.proceed(newRequest)
    }

    // OkHttpClient 설정
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(headerInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Retrofit 인스턴스
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    // ApiService 인스턴스
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}

// 네트워크 결과 래퍼 클래스
sealed class NetworkResult<T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error<T>(val message: String, val code: Int? = null) : NetworkResult<T>()
    data class Loading<T>(val isLoading: Boolean = true) : NetworkResult<T>()
}

// 안전한 API 호출 헬퍼 함수
suspend inline fun <T> safeApiCall(
    crossinline apiCall: suspend () -> retrofit2.Response<ApiResponse<T>>
): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                NetworkResult.Success(body.data)
            } else {
                NetworkResult.Error(body?.error ?: "Unknown error occurred")
            }
        } else {
            NetworkResult.Error("HTTP ${response.code()}: ${response.message()}", response.code())
        }
    } catch (e: Exception) {
        NetworkResult.Error(e.message ?: "Network error occurred")
    }
}