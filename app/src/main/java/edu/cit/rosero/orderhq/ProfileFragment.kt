package edu.cit.rosero.orderhq

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity() as NavigationActivity
        view.findViewById<TextView>(R.id.tvProfileName).text = activity.firstName
        view.findViewById<TextView>(R.id.tvProfileBusiness).text = activity.businessName
        view.findViewById<TextView>(R.id.tvProfileEmail).text = activity.email

        view.findViewById<LinearLayout>(R.id.btnLogout).setOnClickListener {
            // CLEAR — wipe the login session flag from SharedPreferences
            PreferencesManager.getInstance(requireContext()).clearSession()

            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}