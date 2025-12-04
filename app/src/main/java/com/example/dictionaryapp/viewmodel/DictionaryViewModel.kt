package com.example.dictionaryapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dictionaryapp.data.DictionaryPreferences
import com.example.dictionaryapp.data.TranslateService
import com.example.dictionaryapp.model.TranslatedWord
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DictionaryUiState(
    val query: String = "",
    val translatedText: String? = null,
    val ipa: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEnglishToVietnamese: Boolean = true,
    val history: List<TranslatedWord> = emptyList(),
    val favorites: Set<String> = emptySet()
)

class DictionaryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DictionaryUiState())
    val uiState: StateFlow<DictionaryUiState> = _uiState

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun toggleLanguageDirection() {
        _uiState.update {
            it.copy(isEnglishToVietnamese = !it.isEnglishToVietnamese)
        }
    }

    fun translate(context: Context) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    translatedText = null,
                    ipa = null
                )
            }

            try {
                val text = _uiState.value.query.trim()
                val source = if (_uiState.value.isEnglishToVietnamese) "en" else "vi"
                val target = if (_uiState.value.isEnglishToVietnamese) "vi" else "en"
                val langPair = "$source|$target"

                // Dịch từ
                val response = TranslateService.api.translate(text, langPair)
                val translated = response.responseData.translatedText

                // Lấy IPA: nếu là từ tiếng Anh ban đầu (en→vi) thì lấy IPA của từ gốc
                // nếu là vi→en thì lấy IPA của từ đã dịch
                val ipaTargetWord = if (target == "en") translated else text

                val ipa = try {
                    val entries = TranslateService.pronounceApi.getEntry(ipaTargetWord)
                    val first = entries.firstOrNull()
                    first?.phonetic ?: first?.phonetics?.firstOrNull { it.text != null }?.text
                } catch (e: Exception) {
                    null
                }

                val word = TranslatedWord(original = text, translated = translated, ipa = ipa)
                DictionaryPreferences.saveWord(context, word)

                _uiState.update {
                    it.copy(
                        translatedText = translated,
                        ipa = ipa,
                        isLoading = false
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message ?: "Lỗi không xác định",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun loadHistoryAndFavorites(context: Context) {
        viewModelScope.launch {
            DictionaryPreferences.getHistory(context).collect {
                _uiState.update { state -> state.copy(history = it) }
            }
        }
        viewModelScope.launch {
            DictionaryPreferences.getFavorites(context).collect {
                _uiState.update { state -> state.copy(favorites = it) }
            }
        }
    }

    fun toggleFavorite(context: Context, word: String) {
        viewModelScope.launch {
            DictionaryPreferences.toggleFavorite(context, word)
        }
    }

    fun deleteWordFromHistory(context: Context, original: String) {
        viewModelScope.launch {
            DictionaryPreferences.removeWord(context, original)
        }
    }

    fun clearHistory(context: Context) {
        viewModelScope.launch {
            DictionaryPreferences.clearAll(context)
        }
    }
}
