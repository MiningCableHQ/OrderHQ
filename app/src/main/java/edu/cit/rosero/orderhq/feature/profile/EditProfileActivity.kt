package edu.cit.rosero.orderhq.feature.profile

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast

class EditProfileActivity : AppCompatActivity(), EditProfileContract.View {

    private lateinit var presenter: EditProfilePresenter

    private lateinit var etFirstName: EditText
    private lateinit var etLastName: EditText
    private lateinit var tvEmail: TextView        // read-only display
    private lateinit var etMobile: EditText
    private lateinit var etBusiness: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        etFirstName       = findViewById(R.id.etEditFirstName)
        etLastName        = findViewById(R.id.etEditLastName)
        tvEmail           = findViewById(R.id.tvEditEmail)
        etMobile          = findViewById(R.id.etEditMobile)
        etBusiness        = findViewById(R.id.etEditBusiness)
        etPassword        = findViewById(R.id.etEditPassword)
        etConfirmPassword = findViewById(R.id.etEditConfirmPassword)

        presenter = EditProfilePresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)

        // Back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // Password visibility toggle
        findViewById<ImageButton>(R.id.btnShowPassword).setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                (it as ImageButton).setImageResource(R.drawable.show_password)
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                (it as ImageButton).setImageResource(R.drawable.hide_password)
            }
            etPassword.setSelection(etPassword.text.length)
        }

        // Confirm password visibility toggle
        findViewById<ImageButton>(R.id.btnShowConfirmPassword).setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                etConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                (it as ImageButton).setImageResource(R.drawable.show_password)
            } else {
                etConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                (it as ImageButton).setImageResource(R.drawable.hide_password)
            }
            etConfirmPassword.setSelection(etConfirmPassword.text.length)
        }

        // Save button
        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            presenter.onSaveClicked(
                firstName       = etFirstName.text.toString().trim(),
                lastName        = etLastName.text.toString().trim(),
                mobileNumber    = etMobile.text.toString().trim(),
                businessName    = etBusiness.text.toString().trim(),
                password        = etPassword.text.toString().trim(),
                confirmPassword = etConfirmPassword.text.toString().trim()
            )
        }

        presenter.loadCurrentUser()
    }

    // ── EditProfileContract.View ─────────────────────────────────────────────

    override fun populateFields(
        firstName: String,
        lastName: String,
        email: String,
        mobileNumber: String,
        businessName: String
    ) {
        etFirstName.setText(firstName)
        etLastName.setText(lastName)
        tvEmail.text = email
        etMobile.setText(mobileNumber)
        etBusiness.setText(businessName)
    }

    override fun showSaveSuccess() {
        showToast("Profile updated successfully!")
    }

    override fun showError(message: String) {
        showToast(message)
    }

    override fun navigateBack() {
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }
}
