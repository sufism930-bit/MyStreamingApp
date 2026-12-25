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
    var status by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ApiKeyManager.getTmdbKey(context).collect { apiKey = it }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("TMDB Enrichment", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it; status = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("TMDB API Key") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                checking = true
                status = ""
                scope.launch {
                    val trimmedKey = apiKey.trim()
                    val result = ApiValidator.validate { TmdbApi.service.getPopularMovies(trimmedKey) }
                    when (result) {
                        is ValidationResult.Valid -> {
                            ApiKeyManager.saveTmdbKey(context, trimmedKey)
                            status = "✅ Valid key — saved successfully"
                        }
                        is ValidationResult.Invalid -> {
                            status = "❌ ${result.reason}"
                        }
                    }
                    checking = false
                }
            },
            enabled = !checking
        ) {
            Text(if (checking) "Checking..." else "Verify & Save")
        }
        if (checking) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        if (status.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(status)
        }
    }
}
