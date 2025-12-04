package com.example.dictionaryapp.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TranslateService {
    val api: TranslateApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.mymemory.translated.net/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TranslateApi::class.java)
    }
    val pronounceApi: PronounceApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PronounceApi::class.java)
    }
}
