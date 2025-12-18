package com.example.kurankursapp.data.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom

object DbPassphraseProvider {
    private const val PREFS_NAME = "db_passphrase_prefs"
    private const val KEY_PASSPHRASE_B64 = "db_passphrase_b64"

    fun getOrCreatePassphraseString(context: Context): String {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        val prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        val existing = prefs.getString(KEY_PASSPHRASE_B64, null)
        if (!existing.isNullOrBlank()) return existing

        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        val created = Base64.encodeToString(randomBytes, Base64.NO_WRAP)

        prefs.edit().putString(KEY_PASSPHRASE_B64, created).apply()
        return created
    }
}
