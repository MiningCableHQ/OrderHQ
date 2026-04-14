package edu.cit.rosero.orderhq

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast

class LoginActivity : Activity(){

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val ohqDB = DatabaseHelper(this)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val enterEmail = findViewById<EditText>(R.id.enterEmail)
        val enterPassword = findViewById<EditText>(R.id.enterPassword)
        val btnShowPassword = findViewById<ImageButton>(R.id.btnShowPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)


        btnBack.setOnClickListener {
            Toast.makeText(this, "Sign in or Register an account!", Toast.LENGTH_LONG).show()
            val Intent = Intent(this, MainActivity::class.java)
            startActivity(Intent)
        }

        enterPassword.setHintTextColor(Color.parseColor("#80A0A0A0"))
        enterPassword.typeface = Typeface.create("sans-serif", Typeface.BOLD)

        btnShowPassword.setOnClickListener{
            togglePasswordVisibility(enterPassword, btnShowPassword)
        }

        btnLogin.setOnClickListener {
            validateAndLogin(enterEmail, enterPassword, ohqDB)
        }

        btnRegister.setOnClickListener {
            Toast.makeText(this, "Register an account!", Toast.LENGTH_LONG).show()
            val Intent = Intent(this, RegisterActivity::class.java)
            startActivity(Intent)
        }

        enterEmail.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                resetFieldError(enterEmail)
            }
        }
        enterPassword.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                resetFieldError(enterPassword)
            }
        }
    }

    private fun togglePasswordVisibility(editText: EditText, button: ImageButton){
        if(isPasswordVisible){
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            button.setImageResource(R.drawable.hide_password)
            isPasswordVisible = false
        }else{
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            button.setImageResource(R.drawable.show_password)
            isPasswordVisible = true
        }

        editText.setSelection(editText.text.length)
    }

    private fun validateAndLogin(emailField: EditText, passwordField: EditText, db: DatabaseHelper) {
        val email = emailField.text.toString().trim()
        val password = passwordField.text.toString().trim()

        var isValid = true

        // Validate email
        if (email.isEmpty()) {
            setFieldError(emailField, "Email address is required")
            isValid = false
        } else if (!isValidEmail(email)) {
            setFieldError(emailField, "Invalid email address")
            isValid = false
        } else {
            resetFieldError(emailField)
        }

        // Validate password
        if (password.isEmpty()) {
            setFieldError(passwordField, "Password is required")
            isValid = false
        } else if(!validatePassword(email, password, db)){
            setFieldError(emailField, "Incorrect email or password")
            setFieldError(passwordField, "Incorrect email or password")
            Toast.makeText(this, "Incorrect email or password", Toast.LENGTH_SHORT).show()
            isValid = false
        } else {
            resetFieldError(passwordField)
        }

        // If all validations pass, proceed with login
        if (isValid) performLogin(email)
    }

    private fun setFieldError(editText: EditText, errorMessage: String) {
        editText.error = errorMessage
        editText.setBackgroundResource(R.drawable.edittext_outline_error)
    }

    private fun resetFieldError(editText: EditText) {
        editText.error = null
        editText.setBackgroundResource(R.drawable.edittext_outline)
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun validatePassword(email : String, password : String, db : DatabaseHelper): Boolean{
        return db.validateEmailAndPassword(email, password)
    }

    private fun performLogin(email: String) {
        val db = DatabaseHelper(this)
        val cursor = db.getUserByEmail(email)
        var firstName = ""
        var businessName = ""
        if (cursor != null && cursor.moveToFirst()) {
            firstName = cursor.getString(cursor.getColumnIndexOrThrow("FIRST_NAME"))
            businessName = cursor.getString(cursor.getColumnIndexOrThrow("BUSINESS_NAME"))
            cursor.close()
        }
        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, NavigationActivity::class.java)
        intent.putExtra("FIRST_NAME", firstName)
        intent.putExtra("BUSINESS_NAME", businessName)
        intent.putExtra("EMAIL", email)
        startActivity(intent)
        setResult(RESULT_OK)
        finish()
    }
}