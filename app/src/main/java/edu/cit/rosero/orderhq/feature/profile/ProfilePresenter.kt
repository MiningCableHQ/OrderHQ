package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class ProfilePresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : ProfileContract.Presenter {

    private var view: ProfileContract.View? = null

    override fun attachView(view: ProfileContract.View) {
        this.view = view
    }

    override fun loadProfile() {
        val userId = prefs.getLoggedInUserId()
        val user = database.getUserById(userId)
        if (user != null) {
            view?.showProfile(
                name         = "${user.firstName} ${user.lastName}",
                businessName = user.businessName,
                email        = user.email
            )
        }
    }

    override fun onLogoutClicked() {
        prefs.clearSession()
        view?.navigateToLanding()
    }

    override fun onEditProfileClicked() {
        view?.navigateToEditProfile()
    }

    override fun onSettingsClicked() {
        view?.navigateToSettings()
    }

    override fun detachView() {
        view = null
    }
}
