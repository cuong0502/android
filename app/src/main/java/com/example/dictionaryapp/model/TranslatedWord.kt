package com.example.dictionaryapp.model

import kotlinx.serialization.Serializable

@Serializable
data class TranslatedWord(
    val original: String,
    val translated: String,
    val ipa: String? = null, // IPA sẽ hiển thị nếu có
    val isFavorite: Boolean = false
)
