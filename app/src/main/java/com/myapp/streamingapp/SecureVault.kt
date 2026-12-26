package com.myapp.streamingapp

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

object SecureVault {
    private const val PREFS = "smflix_secure_vault"
    private const val KEY_ALIAS = "smflix_vault_aes_gcm_v1"
    private const val PIN_KEY = "app_pin_verifier"
    private const val PBKDF2_ITERATIONS = 180_000
    private const val PIN_LOCK_UNTIL = "pin_lock_until"
    private const val PIN_FAILURES = "pin_failures"
    private val allowedSecrets = setOf("tmdb", "mdblist")

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    private fun encryptionKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val packed = ByteBuffer.allocate(cipher.iv.size + encrypted.size).put(cipher.iv).put(encrypted).array()
        return Base64.encodeToString(packed, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String? = runCatching {
        val packed = Base64.decode(value, Base64.NO_WRAP)
        require(packed.size > 12)
        val iv = packed.copyOfRange(0, 12)
        val encrypted = packed.copyOfRange(12, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, encryptionKey(), GCMParameterSpec(128, iv))
        String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }.getOrNull()

    @Synchronized
    fun getSecret(context: Context, name: String): String {
        if (name !in allowedSecrets) return ""
        return prefs(context).getString("secret_$name", null)?.let(::decrypt).orEmpty()
    }

    @Synchronized
    fun setSecret(context: Context, name: String, value: String): Boolean {
        if (name !in allowedSecrets) return false
        return runCatching {
            val editor = prefs(context).edit()
            if (value.isBlank()) editor.remove("secret_$name")
            else editor.putString("secret_$name", encrypt(value.trim()))
            editor.commit()
        }.getOrDefault(false)
    }

    private fun derivePin(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    @Synchronized
    fun hasAppPin(context: Context): Boolean = prefs(context).contains(PIN_KEY)

    @Synchronized
    fun setAppPin(context: Context, pin: String): Boolean {
        if (!pin.matches(Regex("\\d{4}"))) return false
        return runCatching {
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val payload = Base64.encodeToString(salt, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(derivePin(pin, salt), Base64.NO_WRAP)
            prefs(context).edit().putString(PIN_KEY, encrypt(payload))
                .remove(PIN_FAILURES).remove(PIN_LOCK_UNTIL).commit()
        }.getOrDefault(false)
    }

    @Synchronized
    fun verifyAppPin(context: Context, pin: String): Boolean {
        val store = prefs(context)
        if (store.getLong(PIN_LOCK_UNTIL, 0L) > System.currentTimeMillis()) return false
        val payload = store.getString(PIN_KEY, null)?.let(::decrypt) ?: return false
        val parts = payload.split(":")
        if (parts.size != 2) return false
        val valid = runCatching {
            MessageDigest.isEqual(
                Base64.decode(parts[1], Base64.NO_WRAP),
                derivePin(pin, Base64.decode(parts[0], Base64.NO_WRAP))
            )
        }.getOrDefault(false)
        if (valid) {
            store.edit().remove(PIN_FAILURES).remove(PIN_LOCK_UNTIL).apply()
        } else {
            val failures = store.getInt(PIN_FAILURES, 0) + 1
            val delay = when { failures >= 10 -> 300_000L; failures >= 5 -> 30_000L; else -> 0L }
            store.edit().putInt(PIN_FAILURES, failures)
                .putLong(PIN_LOCK_UNTIL, if (delay > 0) System.currentTimeMillis() + delay else 0L).apply()
        }
        return valid
    }

    @Synchronized
    fun clearAppPin(context: Context, currentPin: String): Boolean {
        if (!verifyAppPin(context, currentPin)) return false
        return prefs(context).edit().remove(PIN_KEY).remove(PIN_FAILURES).remove(PIN_LOCK_UNTIL).commit()
    }
}
