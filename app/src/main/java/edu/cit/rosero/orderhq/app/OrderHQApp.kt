package edu.cit.rosero.orderhq.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class OrderHQApp : Application() {

    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager.getInstance(this)
    }

    val database: DatabaseHelper by lazy {
        DatabaseHelper(this)
    }

    companion object {
        lateinit var instance: OrderHQApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Apply saved dark mode preference before any activity starts
        val prefs = PreferencesManager.getInstance(this)
        AppCompatDelegate.setDefaultNightMode(
            if (prefs.isDarkModeEnabled()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}