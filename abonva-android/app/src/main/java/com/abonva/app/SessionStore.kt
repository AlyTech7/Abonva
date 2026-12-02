package com.abonva.app

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SessionStore {
    private const val PREFS = "abonva_session_secure"
    private const val LEGACY_PREFS = "abonva_session"
    private const val KEY_TOKEN = "token"
    private const val KEY_NAME = "display_name"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    private const val KEY_HIDE_AMOUNTS = "hide_amounts"
    private const val KEY_SETUP_BUDGET = "setup_budget_done"
    private const val KEY_SETUP_SUBS = "setup_subs_done"
    private const val KEY_SETUP_ALERTS = "setup_alerts_done"
    private const val KEY_SETUP_DISMISSED = "setup_dismissed"
    private const val KEY_FIRST_RUN_SHOWN = "first_run_dialog_shown"
    private const val PLAIN_PREFS = "abonva_plain"

    private fun plainPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PLAIN_PREFS, Context.MODE_PRIVATE)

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
            .putString(KEY_NAME, legacy.getString(KEY_NAME, "Abonva"))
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
        prefs(context).getString(KEY_NAME, "Abonva") ?: "Abonva"

    fun bearer(context: Context): String? = token(context)?.let { "Bearer $it" }

    fun onboardingDone(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_ONBOARDING_DONE, false)

    fun setOnboardingDone(context: Context) {
        plainPrefs(context).edit()
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()
    }

    fun hideAmounts(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_HIDE_AMOUNTS, false)

    fun setHideAmounts(context: Context, hide: Boolean) {
        plainPrefs(context).edit()
            .putBoolean(KEY_HIDE_AMOUNTS, hide)
            .apply()
    }

    fun setupBudgetDone(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_SETUP_BUDGET, false)

    fun setSetupBudgetDone(context: Context, done: Boolean = true) {
        plainPrefs(context).edit().putBoolean(KEY_SETUP_BUDGET, done).apply()
    }

    fun setupSubsDone(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_SETUP_SUBS, false)

    fun setSetupSubsDone(context: Context, done: Boolean = true) {
        plainPrefs(context).edit().putBoolean(KEY_SETUP_SUBS, done).apply()
    }

    fun setupAlertsDone(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_SETUP_ALERTS, false)

    fun setSetupAlertsDone(context: Context, done: Boolean = true) {
        plainPrefs(context).edit().putBoolean(KEY_SETUP_ALERTS, done).apply()
    }

    fun setupDismissed(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_SETUP_DISMISSED, false)

    fun setSetupDismissed(context: Context) {
        plainPrefs(context).edit().putBoolean(KEY_SETUP_DISMISSED, true).apply()
    }

    fun shouldShowSetupChecklist(context: Context): Boolean {
        if (setupDismissed(context)) return false
        return !setupBudgetDone(context) || !setupSubsDone(context) || !setupAlertsDone(context)
    }

    fun firstRunDialogShown(context: Context): Boolean =
        plainPrefs(context).getBoolean(KEY_FIRST_RUN_SHOWN, false)

    fun setFirstRunDialogShown(context: Context) {
        plainPrefs(context).edit().putBoolean(KEY_FIRST_RUN_SHOWN, true).apply()
    }
}
