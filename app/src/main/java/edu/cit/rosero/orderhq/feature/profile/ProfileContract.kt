package edu.cit.rosero.orderhq

interface ProfileContract {

    interface View {
        fun showProfile(name: String, businessName: String, email: String)
        fun navigateToLanding()
    }

    interface Presenter {
        fun loadProfile()
        fun onLogoutClicked()
        fun detachView()
    }
}