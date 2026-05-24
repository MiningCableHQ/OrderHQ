package edu.cit.rosero.orderhq.feature.settings

import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class SettingsPresenter(
    private val prefs: PreferencesManager
) : SettingsContract.Presenter {

    private var view: SettingsContract.View? = null

    override fun attachView(view: SettingsContract.View) {
        this.view = view
    }

    override fun loadSettings() {
        view?.showCurrentSettings(
            currencySymbol       = prefs.getCurrencySymbol(),
            dateFormat           = prefs.getDateFormat(),
            notificationsEnabled = prefs.isNotificationsEnabled()
        )
        view?.showDarkModeEnabled(prefs.isDarkModeEnabled())
    }

    override fun onCurrencyChanged(symbol: String) {
        prefs.saveCurrencySymbol(symbol)
    }

    override fun onDateFormatChanged(format: String) {
        prefs.saveDateFormat(format)
    }

    override fun onNotificationsToggled(enabled: Boolean) {
        prefs.saveNotificationsEnabled(enabled)
    }

    override fun onDarkModeToggled(enabled: Boolean) {
        prefs.saveDarkModeEnabled(enabled)
    }

    override fun detachView() {
        view = null
    }
}
