package edu.cit.rosero.orderhq.feature.settings

interface SettingsContract {

    interface View {
        fun showCurrentSettings(
            currencySymbol: String,
            dateFormat: String,
            notificationsEnabled: Boolean
        )
        fun showDarkModeEnabled(enabled: Boolean)
        fun navigateBack()
    }

    interface Presenter {
        fun attachView(view: View)
        fun loadSettings()
        fun onCurrencyChanged(symbol: String)
        fun onDateFormatChanged(format: String)
        fun onNotificationsToggled(enabled: Boolean)
        fun onDarkModeToggled(enabled: Boolean)
        fun detachView()
    }
}
