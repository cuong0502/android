package com.example.dictionaryapp.data

import retrofit2.http.GET
import retrofit2.http.Query

interface TranslateApi {
    @GET("get")
    suspend fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String // Ví dụ: "en|vi" hoặc "vi|en"
    ): TranslateResponse
}
