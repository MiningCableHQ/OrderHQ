package edu.cit.rosero.orderhq.feature.auth

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.app.showLongToast
import edu.cit.rosero.orderhq.feature.auth.LoginActivity
import edu.cit.rosero.orderhq.navigation.NavigationActivity

class MainActivity : AppCompatActivity() {

    private val loginLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = OrderHQApp.instance.preferencesManager
        if (prefs.isLoggedIn()) {
            navigateTo<NavigationActivity> {
                putExtra("FIRST_NAME",    prefs.getFirstName())
                putExtra("BUSINESS_NAME", prefs.getBusinessName())
                putExtra("EMAIL",         prefs.getEmail())
            }
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnSignin).setOnClickListener {
            showLongToast("Sign in to your account!")
            loginLauncher.launch(
                android.content.Intent(this, LoginActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            showLongToast("Register an account!")
            navigateTo<RegisterActivity>()
        }
    }
}