package edu.cit.rosero.orderhq.core.preferences

import android.content.Context
import android.content.SharedPreferences

/**
 * Singleton that stores only the session state and app-wide settings.
 * All user profile data now lives in the SQLite user_table via DatabaseHelper.
 */
class PreferencesManager private constructor(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "orderhq_prefs"

        // Session keys
        private const val KEY_IS_LOGGED_IN      = "is_logged_in"
        private const val KEY_LOGGED_IN_USER_ID  = "logged_in_user_id"

        // Settings keys
        private const val KEY_CURRENCY_SYMBOL        = "currency_symbol"
        private const val KEY_DATE_FORMAT            = "date_format"
        private const val KEY_NOTIFICATIONS_ENABLED  = "notifications_enabled"
        private const val KEY_DARK_MODE              = "dark_mode_enabled"

        @Volatile
        private var instance: PreferencesManager? = null

        fun getInstance(context: Context): PreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: PreferencesManager(context).also { instance = it }
            }
        }
    }

    // -------------------------------------------------------------------------
    // SESSION
    // -------------------------------------------------------------------------

    /** Marks the user as logged in and stores their database user ID. */
    fun saveLoginSession(userId: Int) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putInt(KEY_LOGGED_IN_USER_ID, userId)
            .apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    /** Returns the logged-in user's database ID, or -1 if not set. */
    fun getLoggedInUserId(): Int = prefs.getInt(KEY_LOGGED_IN_USER_ID, -1)

    /** Clears the session flag without touching settings. */
    fun clearSession() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .remove(KEY_LOGGED_IN_USER_ID)
            .apply()
    }

    /** Wipes ALL SharedPreferences data (session + settings). */
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    // -------------------------------------------------------------------------
    // SETTINGS
    // -------------------------------------------------------------------------

    fun getCurrencySymbol(): String =
        prefs.getString(KEY_CURRENCY_SYMBOL, "₱") ?: "₱"

    fun saveCurrencySymbol(symbol: String) {
        prefs.edit().putString(KEY_CURRENCY_SYMBOL, symbol).apply()
    }

    fun getDateFormat(): String =
        prefs.getString(KEY_DATE_FORMAT, "MMM d, yyyy") ?: "MMM d, yyyy"

    fun saveDateFormat(format: String) {
        prefs.edit().putString(KEY_DATE_FORMAT, format).apply()
    }

    fun isNotificationsEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)

    fun saveNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    fun isDarkModeEnabled(): Boolean =
        prefs.getBoolean(KEY_DARK_MODE, false)

    fun saveDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }
}
