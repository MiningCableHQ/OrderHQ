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
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.clearError
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.app.showToast

class RegisterActivity : AppCompatActivity() {

    private var isPasswordVisible = false

    private val db    by lazy { OrderHQApp.instance.database }
    private val prefs by lazy { OrderHQApp.instance.preferencesManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val btnBack          = findViewById<ImageButton>(R.id.btnBack)
        val btnShowPassword  = findViewById<ImageButton>(R.id.btnShowPassword)
        val btnRegister      = findViewById<Button>(R.id.btnRegister)
        val btnSignin        = findViewById<Button>(R.id.btnSignin)
        val enterFirstName   = findViewById<EditText>(R.id.enterFirstName)
        val enterLastName    = findViewById<EditText>(R.id.enterLastName)
        val enterEmail       = findViewById<EditText>(R.id.enterEmailAddress)
        val enterMobile      = findViewById<EditText>(R.id.enterMobileNumber)
        val enterBusiness    = findViewById<EditText>(R.id.enterBusinessName)
        val enterPassword    = findViewById<EditText>(R.id.enterPassword)

        enterPassword.setHintTextColor(Color.parseColor("#80A0A0A0"))
        enterPassword.typeface = Typeface.create("sans-serif", Typeface.BOLD)

        btnBack.setOnClickListener     { navigateTo<MainActivity>() }
        btnSignin.setOnClickListener   { navigateTo<LoginActivity>() }
        btnShowPassword.setOnClickListener {
            togglePasswordVisibility(enterPassword, btnShowPassword)
        }

        btnRegister.setOnClickListener {
            var isValid = true
            if (!isValidName(enterFirstName, enterLastName))    isValid = false
            if (!isValidEmail(enterEmail))                      isValid = false
            if (!isValidMobileNumber(enterMobile))              isValid = false
            if (!isValidBusinessName(enterBusiness))            isValid = false
            if (!isValidPassword(enterPassword))                isValid = false
            if (isValid) performRegister(
                enterFirstName, enterLastName, enterEmail,
                enterMobile, enterBusiness, enterPassword
            )
        }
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

    private fun performRegister(
        firstName: EditText, lastName: EditText, email: EditText,
        mobile: EditText, business: EditText, password: EditText
    ) {
        val userId = db.registerUser(
            firstName.text.toString().trim(),
            lastName.text.toString().trim(),
            email.text.toString().trim(),
            mobile.text.toString().trim(),
            business.text.toString().trim(),
            password.text.toString().trim()
        )
        if (userId != -1L) {
            showToast("Register successful!")
            navigateTo<LoginActivity>()
            finish()
        } else {
            showToast("Registration failed. Please try again.")
        }
    }

    // ── Validation helpers ───────────────────────────────────────────────────

    private fun isValidName(first: EditText, last: EditText): Boolean {
        var valid = true
        if (first.text.isBlank()) { first.setError("First name is required"); valid = false }
        else first.clearError()
        if (last.text.isBlank())  { last.setError("Last name is required");   valid = false }
        else last.clearError()
        return valid
    }

    private fun isValidEmail(field: EditText): Boolean {
        val value = field.text.toString().trim()
        return when {
            value.isEmpty() -> { field.setError("Email address is required"); false }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches() -> {
                field.setError("Invalid email address"); false
            }
            db.emailExists(value) -> {
                field.setError("Email already exists")
                showToast("Email already exists")
                false
            }
            else -> { field.clearError(); true }
        }
    }

    private fun isValidMobileNumber(field: EditText): Boolean {
        val value = field.text.toString().trim()
        return if (!android.util.Patterns.PHONE.matcher(value).matches()) {
            field.setError("Invalid phone number"); false
        } else { field.clearError(); true }
    }

    private fun isValidBusinessName(field: EditText): Boolean {
        return if (field.text.isBlank()) {
            field.setError("Business name is required"); false
        } else { field.clearError(); true }
    }

    private fun isValidPassword(field: EditText): Boolean {
        return if (field.text.isBlank()) {
            field.setError("Password is required"); false
        } else { field.clearError(); true }
    }
}