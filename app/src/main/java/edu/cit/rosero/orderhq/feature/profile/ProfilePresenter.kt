package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class ProfilePresenter(
    private val prefs: PreferencesManager
) : ProfileContract.Presenter {

    private var view: ProfileContract.View? = null

    fun attachView(view: ProfileContract.View) {
        this.view = view
    }

    override fun loadProfile() {
        view?.showProfile(
            name         = prefs.getFirstName(),
            businessName = prefs.getBusinessName(),
            email        = prefs.getEmail()
        )
    }

    override fun onLogoutClicked() {
        prefs.clearSession()
        view?.navigateToLanding()
    }

    override fun detachView() {
        view = null
    }
}