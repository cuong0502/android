package com.example.dictionaryapp.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path

data class Phonetic(
    @SerializedName("text") val text: String?,
    @SerializedName("audio") val audio: String?
)

data class DefinitionResponse(
    @SerializedName("word") val word: String,
    @SerializedName("phonetic") val phonetic: String?,
    @SerializedName("phonetics") val phonetics: List<Phonetic>
)

interface PronounceApi {
    @GET("entries/en/{word}")
    suspend fun getEntry(@Path("word") word: String): List<DefinitionResponse>
}