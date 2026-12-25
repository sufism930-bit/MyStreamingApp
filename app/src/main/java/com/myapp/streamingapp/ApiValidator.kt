package com.myapp.streamingapp

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val reason: String) : ValidationResult()
}

object ApiValidator {
    suspend fun validate(testCall: suspend () -> Unit): ValidationResult {
        return try {
            testCall()
            ValidationResult.Valid
        } catch (e: retrofit2.HttpException) {
            when (e.code()) {
                401, 403 -> ValidationResult.Invalid("Invalid API key")
                404 -> ValidationResult.Invalid("Service not found — check key format")
                429 -> ValidationResult.Invalid("Too many requests — try again later")
                in 500..599 -> ValidationResult.Invalid("Server error — try again later")
                else -> ValidationResult.Invalid("Error code ${e.code()}")
            }
        } catch (e: java.net.UnknownHostException) {
            ValidationResult.Invalid("No internet connection")
        } catch (e: Exception) {
            ValidationResult.Invalid("Something went wrong: ${e.message ?: "unknown error"}")
        }
    }
}
