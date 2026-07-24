package edu.cit.rosero.orderhq.navigation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import edu.cit.rosero.orderhq.HomeFragment
import edu.cit.rosero.orderhq.ProfileFragment
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.databinding.ActivityNavigationBinding
import edu.cit.rosero.orderhq.feature.catalog.CatalogFragment
import edu.cit.rosero.orderhq.feature.createorder.CreateOrderFragment
import edu.cit.rosero.orderhq.feature.orders.OrdersFragment

class NavigationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNavigationBinding
    var firstName = ""
    var businessName = ""
    var email = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNavigationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firstName = intent.getStringExtra("FIRST_NAME") ?: ""
        businessName = intent.getStringExtra("BUSINESS_NAME") ?: ""
        email = intent.getStringExtra("EMAIL") ?: ""

        setupBottomNavigation()

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> { replaceFragment(HomeFragment()); true }
                R.id.orders -> { replaceFragment(OrdersFragment()); true }
                R.id.createOrder -> { replaceFragment(CreateOrderFragment()); true }
                R.id.catalog -> { replaceFragment(CatalogFragment()); true }
                R.id.profile -> { replaceFragment(ProfileFragment()); true }
                else -> false
            }
        }
    }

    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout, fragment)
            .commit()
    }
}