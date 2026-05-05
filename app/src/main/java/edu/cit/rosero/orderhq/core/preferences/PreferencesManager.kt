package edu.cit.rosero.orderhq.core.preferences

import android.content.Context
import android.content.SharedPreferences

/**
 * Singleton utility class that handles all SharedPreferences operations
 * for user session and profile data.
 *
 * Usage: PreferencesManager.getInstance(context).someMethod()
 */
class PreferencesManager private constructor(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME      = "orderhq_prefs"

        // Keys
        private const val KEY_IS_LOGGED_IN    = "is_logged_in"
        private const val KEY_FIRST_NAME      = "first_name"
        private const val KEY_LAST_NAME       = "last_name"
        private const val KEY_EMAIL           = "email"
        private const val KEY_MOBILE_NUMBER   = "mobile_number"
        private const val KEY_BUSINESS_NAME   = "business_name"

        @Volatile
        private var instance: PreferencesManager? = null

        fun getInstance(context: Context): PreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: PreferencesManager(context).also { instance = it }
            }
        }
    }

    // -------------------------------------------------------------------------
    // SAVE — called on successful registration AND login
    // -------------------------------------------------------------------------

    /**
     * Saves the full user profile to SharedPreferences.
     * Call this when a user registers so their data is available for login.
     */
    fun saveUserProfile(
        firstName: String,
        lastName: String,
        email: String,
        mobileNumber: String,
        businessName: String,
        password: String          // stored only for credential validation
    ) {
        prefs.edit()
            .putString(KEY_FIRST_NAME,    firstName)
            .putString(KEY_LAST_NAME,     lastName)
            .putString(KEY_EMAIL,         email)
            .putString(KEY_MOBILE_NUMBER, mobileNumber)
            .putString(KEY_BUSINESS_NAME, businessName)
            .putString("password",        password)
            .apply()              // apply() is async and non-blocking
    }

    /**
     * Marks the user as logged in and records the active session email.
     * Call this on successful login.
     */
    fun saveLoginSession(email: String) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    // -------------------------------------------------------------------------
    // RETRIEVE — called anywhere user data needs to be displayed
    // -------------------------------------------------------------------------

    fun isLoggedIn(): Boolean    = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    fun getFirstName(): String   = prefs.getString(KEY_FIRST_NAME,    "") ?: ""
    fun getLastName(): String    = prefs.getString(KEY_LAST_NAME,     "") ?: ""
    fun getEmail(): String       = prefs.getString(KEY_EMAIL,         "") ?: ""
    fun getMobileNumber(): String= prefs.getString(KEY_MOBILE_NUMBER, "") ?: ""
    fun getBusinessName(): String= prefs.getString(KEY_BUSINESS_NAME, "") ?: ""

    /**
     * Validates login credentials against the stored values.
     * Returns true only if both email AND password match exactly.
     */
    fun validateCredentials(email: String, password: String): Boolean {
        val storedEmail    = prefs.getString(KEY_EMAIL,    null)
        val storedPassword = prefs.getString("password",  null)
        return email == storedEmail && password == storedPassword
    }

    /**
     * Checks whether an email is already registered (for duplicate check on register).
     */
    fun emailExists(email: String): Boolean {
        val storedEmail = prefs.getString(KEY_EMAIL, null)
        return email.equals(storedEmail, ignoreCase = true)
    }

    // -------------------------------------------------------------------------
    // UPDATE — called when user edits their profile
    // -------------------------------------------------------------------------

    /**
     * Updates only the display name fields. Other fields remain unchanged.
     * This demonstrates a targeted SharedPreferences update (not a full rewrite).
     */
    fun updateDisplayName(firstName: String, lastName: String) {
        prefs.edit()
            .putString(KEY_FIRST_NAME, firstName)
            .putString(KEY_LAST_NAME,  lastName)
            .apply()
    }

    /**
     * Updates a single arbitrary string value by key.
     * Useful for granular field edits from a settings screen.
     */
    fun updateField(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    // -------------------------------------------------------------------------
    // CLEAR — called on logout
    // -------------------------------------------------------------------------

    /**
     * Clears only the session flag without erasing the stored profile.
     * The user's registration data is retained; only the login state is reset.
     */
    fun clearSession() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .apply()
    }

    /**
     * Wipes ALL SharedPreferences data completely.
     * Use this if you want logout to fully erase the user (e.g., multi-user support).
     */
    fun clearAll() {
        prefs.edit().clear().apply()
    }
}