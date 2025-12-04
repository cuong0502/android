package com.example.dictionaryapp.data

data class TranslateResponse(
    val responseData: ResponseData
)

data class ResponseData(
    val translatedText: String
)
