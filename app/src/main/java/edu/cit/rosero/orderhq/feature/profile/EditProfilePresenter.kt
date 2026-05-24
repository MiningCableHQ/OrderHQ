package edu.cit.rosero.orderhq.feature.profile

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class EditProfilePresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : EditProfileContract.Presenter {

    private var view: EditProfileContract.View? = null

    override fun attachView(view: EditProfileContract.View) {
        this.view = view
    }

    override fun loadCurrentUser() {
        val userId = prefs.getLoggedInUserId()
        val user = database.getUserById(userId)
        if (user != null) {
            view?.populateFields(
                firstName    = user.firstName,
                lastName     = user.lastName,
                email        = user.email,
                mobileNumber = user.mobileNumber,
                businessName = user.businessName
            )
        }
    }

    override fun onSaveClicked(
        firstName: String,
        lastName: String,
        mobileNumber: String,
        businessName: String,
        password: String,
        confirmPassword: String
    ) {
        // Validate required fields
        if (firstName.isBlank()) { view?.showError("First name is required"); return }
        if (lastName.isBlank())  { view?.showError("Last name is required");  return }
        if (mobileNumber.isBlank()) { view?.showError("Mobile number is required"); return }
        if (businessName.isBlank()) { view?.showError("Business name is required"); return }

        // Password change is optional; if provided, both fields must match
        if (password.isNotEmpty() && password != confirmPassword) {
            view?.showError("Passwords do not match")
            return
        }

        val userId = prefs.getLoggedInUserId()
        val currentUser = database.getUserById(userId) ?: run {
            view?.showError("User not found. Please log in again.")
            return
        }

        // Keep existing password if the user left the field blank
        val finalPassword = if (password.isNotEmpty()) password else currentUser.password

        val success = database.updateUser(
            userId, firstName, lastName, mobileNumber, businessName, finalPassword
        )

        if (success) {
            view?.showSaveSuccess()
            view?.navigateBack()
        } else {
            view?.showError("Failed to save changes. Please try again.")
        }
    }

    override fun detachView() {
        view = null
    }
}
