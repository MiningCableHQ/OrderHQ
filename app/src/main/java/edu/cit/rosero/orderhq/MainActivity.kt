package edu.cit.rosero.orderhq

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val loginLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            finish() // Landing page closes only after successful login
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = PreferencesManager.getInstance(this)
        if (prefs.isLoggedIn()) {
            val intent = Intent(this, NavigationActivity::class.java)
            intent.putExtra("FIRST_NAME",    prefs.getFirstName())
            intent.putExtra("BUSINESS_NAME", prefs.getBusinessName())
            intent.putExtra("EMAIL",         prefs.getEmail())
            startActivity(intent)
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnLogin = findViewById<Button>(R.id.btnSignin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            Toast.makeText(this, "Sign in to your account!", Toast.LENGTH_LONG).show()
            val Intent = Intent(this, LoginActivity::class.java)
            loginLauncher.launch(Intent)
        }

        btnRegister.setOnClickListener {
            Toast.makeText(this, "Register an account!", Toast.LENGTH_LONG).show()
            val Intent = Intent(this, RegisterActivity::class.java)
            startActivity(Intent)
        }
    }
}