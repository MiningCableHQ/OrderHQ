package edu.cit.rosero.orderhq

interface ProfileContract {

    interface View {
        fun showProfile(name: String, businessName: String, email: String)
        fun navigateToLanding()
        fun navigateToEditProfile()
        fun navigateToSettings()
    }

    interface Presenter {
        fun attachView(view: View)
        fun loadProfile()
        fun onLogoutClicked()
        fun onEditProfileClicked()
        fun onSettingsClicked()
        fun detachView()
    }
}
