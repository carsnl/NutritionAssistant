package com.fit2081.lai_32238436_nutritrack.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface APIService {
    @GET("{fruit}")
    suspend fun getFruit(@Path("fruit") fruit: String): Response<ResponseModel>

    companion object {
        var BASE_URL = "https://www.fruityvice.com/api/fruit/"

        fun create(): APIService {
            val retrofit = Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(BASE_URL)
                .build()
            return retrofit.create(APIService::class.java)
        }
    }
}