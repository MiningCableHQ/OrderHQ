package edu.cit.rosero.orderhq.feature.settings

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.feature.auth.MainActivity

class SettingsActivity : AppCompatActivity(), SettingsContract.View {

    private lateinit var presenter: SettingsPresenter
    private lateinit var swDarkMode: Switch

    // Track whether we are programmatically setting radio buttons / switches so we don't
    // fire the change listeners during initial load
    private var isInitializing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        presenter = SettingsPresenter(OrderHQApp.instance.preferencesManager)
        presenter.attachView(this)

        // Back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // Dark Mode Switch
        swDarkMode = findViewById(R.id.swDarkMode)
        swDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (isInitializing) return@setOnCheckedChangeListener
            presenter.onDarkModeToggled(isChecked)
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
            // Restart the whole app so every activity picks up the new theme
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }

        // Currency RadioGroup
        val rgCurrency = findViewById<RadioGroup>(R.id.rgCurrency)
        rgCurrency.setOnCheckedChangeListener { _, checkedId ->
            if (isInitializing) return@setOnCheckedChangeListener
            val symbol = when (checkedId) {
                R.id.rbPeso   -> "₱"
                R.id.rbDollar -> "$"
                R.id.rbEuro   -> "€"
                else           -> "₱"
            }
            presenter.onCurrencyChanged(symbol)
        }

        // Date Format RadioGroup
        val rgDate = findViewById<RadioGroup>(R.id.rgDateFormat)
        rgDate.setOnCheckedChangeListener { _, checkedId ->
            if (isInitializing) return@setOnCheckedChangeListener
            val fmt = when (checkedId) {
                R.id.rbDateMMMdy    -> "MMM d, yyyy"
                R.id.rbDateddMMyyyy -> "dd/MM/yyyy"
                R.id.rbDateMMddyyyy -> "MM/dd/yyyy"
                else                -> "MMM d, yyyy"
            }
            presenter.onDateFormatChanged(fmt)
        }

        // Notifications Switch
        val swNotifications = findViewById<Switch>(R.id.swNotifications)
        swNotifications.setOnCheckedChangeListener { _, isChecked ->
            if (isInitializing) return@setOnCheckedChangeListener
            presenter.onNotificationsToggled(isChecked)
        }

        presenter.loadSettings()
    }

    override fun showCurrentSettings(
        currencySymbol: String,
        dateFormat: String,
        notificationsEnabled: Boolean
    ) {
        isInitializing = true

        // Pre-select currency
        val currencyId = when (currencySymbol) {
            "$" -> R.id.rbDollar
            "€" -> R.id.rbEuro
            else -> R.id.rbPeso
        }
        findViewById<RadioGroup>(R.id.rgCurrency).check(currencyId)

        // Pre-select date format
        val dateId = when (dateFormat) {
            "dd/MM/yyyy" -> R.id.rbDateddMMyyyy
            "MM/dd/yyyy" -> R.id.rbDateMMddyyyy
            else         -> R.id.rbDateMMMdy
        }
        findViewById<RadioGroup>(R.id.rgDateFormat).check(dateId)

        // Set notifications toggle
        findViewById<Switch>(R.id.swNotifications).isChecked = notificationsEnabled

        isInitializing = false
    }

    override fun showDarkModeEnabled(enabled: Boolean) {
        isInitializing = true
        swDarkMode.isChecked = enabled
        isInitializing = false
    }

    override fun navigateBack() {
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }
}
