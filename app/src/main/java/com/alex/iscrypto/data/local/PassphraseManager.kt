package com.alex.iscrypto.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import java.security.SecureRandom
import android.util.Base64
import androidx.core.content.edit

class PassphraseManager(context: Context) {

    companion object {
        private const val PREFS_FILE = "crypto_db_prefs"
        private const val KEY_PASSPHRASE = "db_passphrase"
        private const val PASSPHRASE_LENGTH = 32
    }

    private val prefs = EncryptedSharedPreferences.create(
        PREFS_FILE,
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun getOrCreatePassphrase(): ByteArray {
        val existing = prefs.getString(KEY_PASSPHRASE, null)
        if (existing != null) {
            return Base64.decode(existing, Base64.DEFAULT)
        }
        val newPassphrase = ByteArray(PASSPHRASE_LENGTH).also {
            SecureRandom().nextBytes(it)
        }
        prefs.edit {
            putString(KEY_PASSPHRASE, Base64.encodeToString(newPassphrase, Base64.DEFAULT))
        }
        return newPassphrase
    }
}