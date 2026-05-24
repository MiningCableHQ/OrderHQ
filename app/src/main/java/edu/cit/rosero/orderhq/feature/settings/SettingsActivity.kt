package edu.cit.rosero.orderhq.feature.settings

import android.app.Activity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.Switch
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp

class SettingsActivity : Activity(), SettingsContract.View {

    private lateinit var presenter: SettingsPresenter

    // Track whether we are programmatically setting radio buttons so we don't
    // fire the change listener during initial load
    private var isInitializing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        presenter = SettingsPresenter(OrderHQApp.instance.preferencesManager)
        presenter.attachView(this)

        // Back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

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

    override fun navigateBack() {
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }
}
