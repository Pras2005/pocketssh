package com.mad.mobileassist.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.mad.mobileassist.domain.AuthMode
import com.mad.mobileassist.domain.HostProfile
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureHostStorage(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadHosts(): List<HostProfile> {
        val payload = prefs.getString(KEY_HOSTS, null) ?: return emptyList()
        return runCatching {
            JSONArray(decrypt(payload)).toHostProfiles()
        }.getOrDefault(emptyList())
    }

    fun upsertHost(host: HostProfile) {
        val current = loadHosts().toMutableList()
        val existingIndex = current.indexOfFirst { it.id == host.id }
        if (existingIndex >= 0) {
            current[existingIndex] = host
        } else {
            current.add(0, host)
        }
        prefs.edit().putString(KEY_HOSTS, encrypt(current.toJson())).apply()
    }

    fun removeHost(hostId: String) {
        val filtered = loadHosts().filterNot { it.id == hostId }
        prefs.edit()
            .putString(KEY_HOSTS, encrypt(filtered.toJson()))
            .remove(secretKey(hostId))
            .apply()
    }

    fun loadSecret(hostId: String): String? {
        val payload = prefs.getString(secretKey(hostId), null) ?: return null
        return runCatching { decrypt(payload) }.getOrNull()
    }

    fun saveSecret(hostId: String, secret: String) {
        prefs.edit().putString(secretKey(hostId), encrypt(secret)).apply()
    }

    fun clearSecret(hostId: String) {
        prefs.edit().remove(secretKey(hostId)).apply()
    }

    fun newHostId(): String = UUID.randomUUID().toString()

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val packed = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, packed, 0, iv.size)
        System.arraycopy(encrypted, 0, packed, iv.size, encrypted.size)
        return Base64.encodeToString(packed, Base64.NO_WRAP)
    }

    private fun decrypt(cipherText: String): String {
        val decoded = Base64.decode(cipherText, Base64.NO_WRAP)
        val iv = decoded.copyOfRange(0, IV_SIZE_BYTES)
        val encrypted = decoded.copyOfRange(IV_SIZE_BYTES, decoded.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(TAG_SIZE_BITS, iv))
        return String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun secretKey(hostId: String): String = "secret_$hostId"

    companion object {
        private const val PREFS_NAME = "pocketssh_secure_store"
        private const val KEY_HOSTS = "hosts"
        private const val KEY_ALIAS = "PocketSshStorageKey"
        private const val ANDROID_KEY_STORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val TAG_SIZE_BITS = 128
        private const val IV_SIZE_BYTES = 12
    }
}

private fun JSONArray.toHostProfiles(): List<HostProfile> {
    return buildList {
        for (index in 0 until length()) {
            val item = getJSONObject(index)
            add(
                HostProfile(
                    id = item.getString("id"),
                    label = item.getString("label"),
                    host = item.getString("host"),
                    port = item.getString("port"),
                    username = item.getString("username"),
                    authMode = AuthMode.valueOf(item.getString("authMode")),
                    fingerprint = item.optString("fingerprint"),
                    accent = item.optLong("accent"),
                    summary = item.optString("summary")
                )
            )
        }
    }
}

private fun List<HostProfile>.toJson(): String {
    val array = JSONArray()
    forEach { host ->
        array.put(
            JSONObject()
                .put("id", host.id)
                .put("label", host.label)
                .put("host", host.host)
                .put("port", host.port)
                .put("username", host.username)
                .put("authMode", host.authMode.name)
                .put("fingerprint", host.fingerprint)
                .put("accent", host.accent)
                .put("summary", host.summary)
        )
    }
    return array.toString()
}
