package com.watchly.tv.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class TokenStore(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences("watchly_secure_session", Context.MODE_PRIVATE)

    private val keyAlias = "watchly_session_key"

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )

        return keyGenerator.generateKey()
    }

    private fun saveEncrypted(key: String, token: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))

        preferences.edit()
            .putString("${key}_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("${key}_data", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    private fun getEncrypted(key: String): String? {
        return try {
            val ivString = preferences.getString("${key}_iv", null)
                ?: return null
            val dataString = preferences.getString("${key}_data", null)
                ?: return null

            val iv = Base64.decode(ivString, Base64.NO_WRAP)
            val encrypted = Base64.decode(dataString, Base64.NO_WRAP)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                getSecretKey(),
                GCMParameterSpec(128, iv)
            )

            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (e: Exception) {
            clearEncrypted(key)
            null
        }
    }

    private fun clearEncrypted(key: String) {
        preferences.edit()
            .remove("${key}_iv")
            .remove("${key}_data")
            .apply()
    }

    // Account JWT
    fun saveToken(token: String) = saveEncrypted("account_token", token)

    fun getToken(): String? = getEncrypted("account_token")

    fun clearToken() = clearEncrypted("account_token")

    // Selected profile JWT
    fun saveProfileToken(token: String) = saveEncrypted("profile_token", token)

    fun getProfileToken(): String? = getEncrypted("profile_token")

    fun clearProfileToken() = clearEncrypted("profile_token")

    fun clearAllTokens() {
        clearToken()
        clearProfileToken()
    }
}
