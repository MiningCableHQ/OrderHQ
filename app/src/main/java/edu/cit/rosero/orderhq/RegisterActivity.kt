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

class RegisterActivity : Activity(){

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val prefs = PreferencesManager.getInstance(this)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnShowPassword = findViewById<ImageButton>(R.id.btnShowPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnSignin = findViewById<Button>(R.id.btnSignin)

        val enterFirstName = findViewById<EditText>(R.id.enterFirstName)
        val enterLastName = findViewById<EditText>(R.id.enterLastName)
        val enterEmailAddress = findViewById<EditText>(R.id.enterEmailAddress)
        val enterMobileNumber = findViewById<EditText>(R.id.enterMobileNumber)
        val enterBusinessName = findViewById<EditText>(R.id.enterBusinessName)
        val enterPassword = findViewById<EditText>(R.id.enterPassword)


        btnBack.setOnClickListener {
            val Intent = Intent(this, MainActivity::class.java)
            startActivity(Intent)
        }
        enterPassword.setHintTextColor(Color.parseColor("#80A0A0A0"))
        enterPassword.typeface = Typeface.create("sans-serif", Typeface.BOLD)

        btnShowPassword.setOnClickListener{
            togglePasswordVisibility(enterPassword, btnShowPassword)
        }
        btnRegister.setOnClickListener {
            var isValid = true

            if(!isValidName(enterFirstName, enterLastName)) isValid = false
            if(!isValidEmail(enterEmailAddress, prefs)) isValid = false
            if(!isValidMobileNumber(enterMobileNumber)) isValid = false
            if(!isValidBusinessName(enterBusinessName)) isValid = false
            if(!isValidPassword(enterPassword)) isValid = false

            if(isValid) performRegister(enterFirstName, enterLastName, enterEmailAddress, enterMobileNumber, enterBusinessName, enterPassword, prefs)
        }
        btnSignin.setOnClickListener {
            val Intent = Intent(this, LoginActivity::class.java)
            startActivity(Intent)
        }

        resetFieldError(enterFirstName)
        resetFieldError(enterLastName)
        resetFieldError(enterEmailAddress)
        resetFieldError(enterMobileNumber)
        resetFieldError(enterBusinessName)
        resetFieldError(enterPassword)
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
    private fun performRegister(
        enterFirstName: EditText, enterSecondName: EditText,
        enterEmailAddress: EditText, enterMobileNumber: EditText,
        enterBusinessName: EditText, enterPassword: EditText,
        prefs: PreferencesManager
    ) {
        val firstName    = enterFirstName.text.toString().trim()
        val secondName   = enterSecondName.text.toString().trim()
        val emailAddress = enterEmailAddress.text.toString().trim()
        val mobileNumber = enterMobileNumber.text.toString().trim()
        val businessName = enterBusinessName.text.toString().trim()
        val password     = enterPassword.text.toString().trim()

        prefs.saveUserProfile(firstName, secondName, emailAddress, mobileNumber, businessName, password)

        Toast.makeText(this, "Register successful!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }


    private fun isValidName(firstNameField:EditText, lastNameField:EditText): Boolean{
        var isValid = true
        val firstName = firstNameField.text.toString().trim()
        val lastName = lastNameField.text.toString().trim()

        if(firstName.isEmpty()){
            setFieldError(firstNameField, "First name is required")
            isValid = false
        }else resetFieldError(firstNameField)

        if(lastName.isEmpty()){
            setFieldError(lastNameField, "Last name is required")
            isValid = false
        }else resetFieldError(lastNameField)

        return isValid
    }
    private fun isValidEmail(emailAddressField: EditText, prefs: PreferencesManager): Boolean {
        var isValid = true
        val emailAddress = emailAddressField.text.toString().trim()

        if (emailAddress.isEmpty()) {
            setFieldError(emailAddressField, "Email address is required")
            isValid = false
        } else if (!isValidEmailFormat(emailAddress)) {
            setFieldError(emailAddressField, "Invalid email address")
            isValid = false
        } else if (prefs.emailExists(emailAddress)) {   // RETRIEVE — duplicate check
            setFieldError(emailAddressField, "Email already exists")
            Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show()
            isValid = false
        } else {
            resetFieldError(emailAddressField)
        }
        return isValid
    }

    private fun isValidMobileNumber(mobileNumField:EditText) : Boolean{
        var isValid = true
        val mobileNum = mobileNumField.text.toString().trim()

        if(!isValidMobileNumFormat(mobileNum)){
            setFieldError(mobileNumField, "Invalid phone number")
            isValid = false
        }else resetFieldError(mobileNumField)

        return isValid
    }

    private fun isValidBusinessName(businessNameField:EditText) : Boolean{
        var isValid = true
        val businessName = businessNameField.text.toString().trim()

        if(businessName.isEmpty()){
            setFieldError(businessNameField, "Business name is required")
            isValid = false

        }else resetFieldError(businessNameField)

        return isValid
    }
    private fun isValidPassword(passwordField:EditText) : Boolean{
        var isValid = true
        val password = passwordField.text.toString().trim()

        if (password.isEmpty()) {
            setFieldError(passwordField, "Password is required")
            isValid = false
        }else resetFieldError(passwordField)

        return isValid
    }

    private fun isValidEmailFormat(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    private fun isValidMobileNumFormat(mobileNum: String): Boolean {
        return android.util.Patterns.PHONE.matcher(mobileNum).matches()
    }

    private fun setFieldError(editText: EditText, errorMessage: String) {
        editText.error = errorMessage
        editText.setBackgroundResource(R.drawable.edittext_outline_error)
    }

    private fun resetFieldError(editText: EditText) {
        editText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                editText.error = null
                editText.setBackgroundResource(R.drawable.edittext_outline)
            }
        }
    }
}