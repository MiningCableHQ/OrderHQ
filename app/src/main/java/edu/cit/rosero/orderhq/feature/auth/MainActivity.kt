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
            val userId = prefs.getLoggedInUserId()
            val user = OrderHQApp.instance.database.getUserById(userId)
            if (user != null) {
                navigateTo<NavigationActivity> {
                    putExtra("USER_ID",       user.id)
                    putExtra("FIRST_NAME",    user.firstName)
                    putExtra("BUSINESS_NAME", user.businessName)
                    putExtra("EMAIL",         user.email)
                }
                finish()
                return
            } else {
                // Stale session — DB was cleared; force re-login
                prefs.clearSession()
            }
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