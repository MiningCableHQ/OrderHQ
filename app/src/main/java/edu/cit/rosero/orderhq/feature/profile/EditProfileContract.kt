package edu.cit.rosero.orderhq.feature.profile

interface EditProfileContract {

    interface View {
        fun populateFields(
            firstName: String,
            lastName: String,
            email: String,
            mobileNumber: String,
            businessName: String
        )
        fun showSaveSuccess()
        fun showError(message: String)
        fun navigateBack()
    }

    interface Presenter {
        fun attachView(view: View)
        fun loadCurrentUser()
        fun onSaveClicked(
            firstName: String,
            lastName: String,
            mobileNumber: String,
            businessName: String,
            password: String,
            confirmPassword: String
        )
        fun detachView()
    }
}
