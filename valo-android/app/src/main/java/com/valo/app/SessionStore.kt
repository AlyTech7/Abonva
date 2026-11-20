package com.valo.app

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SessionStore {
    private const val PREFS = "valo_session_secure"
    private const val LEGACY_PREFS = "valo_session"
    private const val KEY_TOKEN = "token"
    private const val KEY_NAME = "display_name"

    private fun prefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        val secure = EncryptedSharedPreferences.create(
            context,
            PREFS,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
        migrateLegacy(context, secure)
        return secure
    }

    private fun migrateLegacy(context: Context, secure: SharedPreferences) {
        if (secure.contains(KEY_TOKEN)) return
        val legacy = context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
        val token = legacy.getString(KEY_TOKEN, null) ?: return
        secure.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_NAME, legacy.getString(KEY_NAME, "VALO"))
            .apply()
        legacy.edit().clear().apply()
    }

    fun save(context: Context, token: String, displayName: String) {
        prefs(context).edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_NAME, displayName)
            .apply()
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
        context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun token(context: Context): String? =
        prefs(context).getString(KEY_TOKEN, null)

    fun displayName(context: Context): String =
        prefs(context).getString(KEY_NAME, "VALO") ?: "VALO"

    fun bearer(context: Context): String? = token(context)?.let { "Bearer $it" }
}
