package edu.cit.rosero.orderhq

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.EditText
import android.widget.ImageButton

class RegisterActivity : Activity(){

    private var isPasswordVisible = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val enterPassword = findViewById<EditText>(R.id.enterPassword)
        val btnShowPassword = findViewById<ImageButton>(R.id.btnShowPassword)

        btnBack.setOnClickListener {
            val Intent = Intent(this, MainActivity::class.java)
            startActivity(Intent)
        }
        enterPassword.setHintTextColor(Color.parseColor("#80A0A0A0"))
        enterPassword.typeface = Typeface.create("sans-serif", Typeface.BOLD)

        btnShowPassword.setOnClickListener{
            togglePasswordVisibility(enterPassword, btnShowPassword)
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
}