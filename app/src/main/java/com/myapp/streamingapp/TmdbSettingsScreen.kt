package com.myapp.streamingapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun TmdbSettingsScreen() {
    val context = LocalContext.current
        val scope = rememberCoroutineScope()
            var apiKey by remember { mutableStateOf("") }
                var saved by remember { mutableStateOf(false) }

                    LaunchedEffect(Unit) {
                            ApiKeyManager.getTmdbKey(context).collect { apiKey = it }
                                }

                                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                            Text("TMDB Enrichment", style = MaterialTheme.typography.headlineSmall)
                                                    Spacer(modifier = Modifier.height(16.dp))
                                                            OutlinedTextField(
                                                                        value = apiKey,
                                                                                    onValueChange = { apiKey = it; saved = false },
                                                                                                modifier = Modifier.fillMaxWidth(),
                                                                                                            label = { Text("TMDB API Key") }
                                                                                                                    )
                                                                                                                            Spacer(modifier = Modifier.height(8.dp))
                                                                                                                                    Button(onClick = {
                                                                                                                                                scope.launch {
                                                                                                                                                                ApiKeyManager.saveTmdbKey(context, apiKey)
                                                                                                                                                                                saved = true
                                                                                                                                                                                            }
                                                                                                                                                                                                    }) {
                                                                                                                                                                                                                Text("Save")
                                                                                                                                                                                                                        }
                                                                                                                                                                                                                                if (saved) {
                                                                                                                                                                                                                                            Spacer(modifier = Modifier.height(8.dp))
                                                                                                                                                                                                                                                        Text("✅ Saved successfully")
                                                                                                                                                                                                                                                                }
                                                                                                                                                                                                                                                                    }
                                                                                                                                                                                                                                                                    }