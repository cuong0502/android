package com.example.dictionaryapp.ui.theme

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dictionaryapp.R
import com.example.dictionaryapp.util.TextToSpeechHelper
import com.example.dictionaryapp.viewmodel.DictionaryViewModel

fun isEnglishWord(word: String): Boolean {
    return word.matches(Regex("^[a-zA-Z\\s'-]+$"))
}


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DictionaryScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: DictionaryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadHistoryAndFavorites(context)
    }

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1024f / 107f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {

                // Card 1: Chuyển hướng + Dark mode
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (state.isEnglishToVietnamese) "Anh → Việt" else "Việt → Anh",
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = "Chuyển chế độ sáng/tối"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.query,
                    onValueChange = { viewModel.onQueryChange(it) },
                    label = {
                        Text(if (state.isEnglishToVietnamese) "Nhập từ tiếng Anh" else "Nhập từ tiếng Việt")
                    },
                    modifier = Modifier.fillMaxWidth(),
//                    colors = OutlinedTextFieldDefaults.colors(
//                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
//                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
//                    )

                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { viewModel.toggleLanguageDirection() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5271FF))
                    ) {
                        Text("Đổi chiều dịch")
                    }
                    Button(
                        onClick = { viewModel.translate(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5271FF))
                    ) {
                        Text("Dịch")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Card 2: Hiển thị từ - IPA - nghĩa
                if (state.isLoading) {
                    CircularProgressIndicator()
                } else if (state.translatedText != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            if (state.isEnglishToVietnamese) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(state.query, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = {
                                        TextToSpeechHelper.speak(context, state.query)
                                    }) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Phát âm")
                                    }
                                }
                                state.ipa?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("→ ${state.translatedText}", style = MaterialTheme.typography.bodyLarge)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(state.translatedText ?: "", style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = {
                                        TextToSpeechHelper.speak(context, state.translatedText ?: "")
                                    }) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Phát âm")
                                    }
                                }
                                state.ipa?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                } else if (state.error != null) {
                    Text("Lỗi: ${state.error}", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Card 3: Lịch sử
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Lịch sử:", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = {
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Xóa tất cả")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn {
                            items(state.history) { word ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${word.original} → ${word.translated}")
                                        word.ipa?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }

                                    val englishWord = when {
                                        isEnglishWord(word.original) -> word.original
                                        isEnglishWord(word.translated) -> word.translated
                                        else -> null
                                    }

                                    if (englishWord != null) {
                                        IconButton(onClick = {
                                            TextToSpeechHelper.speak(context, englishWord)
                                        }) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Phát âm")
                                        }
                                    }

                                    val isFavorite = state.favorites.contains(word.original)

                                    IconButton(onClick = {
                                        viewModel.toggleFavorite(context, word.original)
                                    }) {
                                        Icon(
                                            imageVector = if (isFavorite)
                                                Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Yêu thích"
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            if (!isFavorite) {
                                                viewModel.deleteWordFromHistory(context, word.original)
                                            }
                                        },
                                        enabled = !isFavorite
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Xóa",
                                            tint = if (isFavorite) Color.Gray else LocalContentColor.current
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        title = { Text("Xác nhận xóa") },
                        text = { Text("Bạn có chắc chắn muốn xóa toàn bộ lịch sử không?") },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.clearHistory(context)
                                showDialog = false
                            }) {
                                Text("Xóa")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showDialog = false
                            }) {
                                Text("Hủy")
                            }
                        }
                    )
                }
            }
        }
    }
}
