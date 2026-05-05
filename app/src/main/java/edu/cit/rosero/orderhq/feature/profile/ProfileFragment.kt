package edu.cit.rosero.orderhq

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.feature.auth.MainActivity

class ProfileFragment : Fragment(), ProfileContract.View {

    private lateinit var presenter: ProfilePresenter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presenter = ProfilePresenter(OrderHQApp.instance.preferencesManager)
        presenter.attachView(this)

        view.findViewById<LinearLayout>(R.id.btnLogout).setOnClickListener {
            presenter.onLogoutClicked()
        }

        presenter.loadProfile()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── ProfileContract.View ─────────────────────────────────────────────────

    override fun showProfile(name: String, businessName: String, email: String) {
        requireView().apply {
            findViewById<TextView>(R.id.tvProfileName).text     = name
            findViewById<TextView>(R.id.tvProfileBusiness).text = businessName
            findViewById<TextView>(R.id.tvProfileEmail).text    = email
        }
    }

    override fun navigateToLanding() {
        val intent = Intent(requireContext(), MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}