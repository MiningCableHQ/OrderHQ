package edu.cit.rosero.orderhq

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnLogin = findViewById<Button>(R.id.btnSignin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            Toast.makeText(this, "Sign in to your account!", Toast.LENGTH_LONG).show()
            val Intent = Intent(this, LoginActivity::class.java)
            startActivity(Intent)
        }

        btnRegister.setOnClickListener {
            Toast.makeText(this, "Register an account!", Toast.LENGTH_LONG).show()
            val Intent = Intent(this, RegisterActivity::class.java)
            startActivity(Intent)
        }
    }
}