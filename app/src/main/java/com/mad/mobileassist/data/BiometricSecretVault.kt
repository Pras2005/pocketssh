package com.mad.mobileassist.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class BiometricSecretVault(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasSecret(hostId: String): Boolean = prefs.contains(secretKey(hostId))

    suspend fun saveSecret(hostId: String, secret: String, activity: FragmentActivity) {
        val cipher = createCipher(Cipher.ENCRYPT_MODE)
        val authorized = authenticateCipher(activity, cipher, "Confirm to store this SSH secret securely.")
        val encrypted = authorized.doFinal(secret.toByteArray(StandardCharsets.UTF_8))
        val payload = ByteArray(IV_SIZE_BYTES + encrypted.size)
        System.arraycopy(authorized.iv, 0, payload, 0, IV_SIZE_BYTES)
        System.arraycopy(encrypted, 0, payload, IV_SIZE_BYTES, encrypted.size)
        prefs.edit().putString(secretKey(hostId), Base64.encodeToString(payload, Base64.NO_WRAP)).apply()
    }

    suspend fun unlockSecret(hostId: String, activity: FragmentActivity): String {
        val payload = prefs.getString(secretKey(hostId), null)
            ?: throw IllegalStateException("No saved secret is available for this host.")
        val decoded = Base64.decode(payload, Base64.NO_WRAP)
        val iv = decoded.copyOfRange(0, IV_SIZE_BYTES)
        val encrypted = decoded.copyOfRange(IV_SIZE_BYTES, decoded.size)
        val cipher = createCipher(Cipher.DECRYPT_MODE, iv)
        val authorized = authenticateCipher(activity, cipher, "Authenticate to release the saved SSH secret.")
        return String(authorized.doFinal(encrypted), StandardCharsets.UTF_8)
    }

    fun clearSecret(hostId: String) {
        prefs.edit().remove(secretKey(hostId)).apply()
    }

    fun canAuthenticate(): Boolean {
        val result = BiometricManager.from(appContext).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun createCipher(mode: Int, iv: ByteArray? = null): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        if (mode == Cipher.ENCRYPT_MODE) {
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        } else {
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(TAG_SIZE_BITS, iv))
        }
        return cipher
    }

    private suspend fun authenticateCipher(
        activity: FragmentActivity,
        cipher: Cipher,
        subtitle: String
    ): Cipher = suspendCancellableCoroutine { continuation ->
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val authorizedCipher = result.cryptoObject?.cipher
                    if (authorizedCipher == null) {
                        continuation.resumeWithException(IllegalStateException("Biometric authentication returned no crypto object."))
                        return
                    }
                    continuation.resume(authorizedCipher)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    continuation.resumeWithException(IllegalStateException(errString.toString()))
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("PocketSSH Secret Unlock")
            .setSubtitle(subtitle)
            .setNegativeButtonText("Cancel")
            .build()
        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
        } else {
            @Suppress("DEPRECATION")
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }
        keyGenerator.init(builder.build())
        return keyGenerator.generateKey()
    }

    private fun secretKey(hostId: String): String = "bio_secret_$hostId"

    companion object {
        private const val PREFS_NAME = "pocketssh_biometric_secrets"
        private const val KEY_ALIAS = "PocketSshBiometricSecretKey"
        private const val ANDROID_KEY_STORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val TAG_SIZE_BITS = 128
        private const val IV_SIZE_BYTES = 12
    }
}
