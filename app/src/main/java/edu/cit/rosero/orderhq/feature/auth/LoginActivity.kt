package edu.cit.rosero.orderhq.feature.auth

import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import edu.cit.rosero.orderhq.navigation.NavigationActivity
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.clearError
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.app.showLongToast
import edu.cit.rosero.orderhq.app.showToast
import edu.cit.rosero.orderhq.core.model.User

class LoginActivity : AppCompatActivity() {

    private var isPasswordVisible = false

    private val db    by lazy { OrderHQApp.instance.database }
    private val prefs by lazy { OrderHQApp.instance.preferencesManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btnBack        = findViewById<ImageButton>(R.id.btnBack)
        val enterEmail     = findViewById<EditText>(R.id.enterEmail)
        val enterPassword  = findViewById<EditText>(R.id.enterPassword)
        val btnShowPassword     = findViewById<ImageButton>(R.id.btnShowPassword)
        val btnLogin       = findViewById<Button>(R.id.btnLogin)
        val btnRegister    = findViewById<Button>(R.id.btnRegister)

        enterPassword.setHintTextColor(Color.parseColor("#80A0A0A0"))
        enterPassword.typeface = Typeface.create("sans-serif", Typeface.BOLD)

        btnBack.setOnClickListener {
            showLongToast("Sign in or Register an account!")
            navigateTo<MainActivity>()
        }

        btnShowPassword.setOnClickListener {
            togglePasswordVisibility(enterPassword, btnShowPassword)
        }

        btnLogin.setOnClickListener {
            validateAndLogin(enterEmail, enterPassword)
        }

        btnRegister.setOnClickListener {
            showLongToast("Register an account!")
            navigateTo<RegisterActivity>()
        }

        enterEmail.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) enterEmail.clearError() }
        enterPassword.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) enterPassword.clearError() }
    }

    private fun togglePasswordVisibility(editText: EditText, button: ImageButton) {
        if (isPasswordVisible) {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            button.setImageResource(R.drawable.hide_password)
            isPasswordVisible = false
        } else {
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            button.setImageResource(R.drawable.show_password)
            isPasswordVisible = true
        }
        editText.setSelection(editText.text.length)
    }

    private fun validateAndLogin(emailField: EditText, passwordField: EditText) {
        val email    = emailField.text.toString().trim()
        val password = passwordField.text.toString().trim()
        var isValid  = true
        var user: User? = null

        when {
            email.isEmpty() -> { emailField.setError("Email address is required"); isValid = false }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                emailField.setError("Invalid email address"); isValid = false
            }
            else -> emailField.clearError()
        }

        if (isValid) {
            when {
                password.isEmpty() -> { passwordField.setError("Password is required"); isValid = false }
                else -> {
                    user = db.getUserByEmailAndPassword(email, password)
                    if (user == null) {
                        emailField.setError("Incorrect email or password")
                        passwordField.setError("Incorrect email or password")
                        showToast("Incorrect email or password")
                        isValid = false
                    } else {
                        passwordField.clearError()
                    }
                }
            }
        }

        if (isValid && user != null) performLogin(user)
    }

    private fun performLogin(user: User) {
        prefs.saveLoginSession(user.id)
        showToast("Login successful!")
        navigateTo<NavigationActivity> {
            putExtra("USER_ID",       user.id)
            putExtra("FIRST_NAME",    user.firstName)
            putExtra("BUSINESS_NAME", user.businessName)
            putExtra("EMAIL",         user.email)
        }
        setResult(RESULT_OK)
        finish()
    }
}