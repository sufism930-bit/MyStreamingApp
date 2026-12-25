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
