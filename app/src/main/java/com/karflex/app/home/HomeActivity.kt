package com.karflex.app.home

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.karflex.app.R
import com.karflex.app.auth.AuthenticatedActivity
import com.karflex.app.databinding.ActivityHomeBinding
import com.karflex.app.home.browse.BrowseFragment
import com.karflex.app.home.myrental.MyRentalFragment
import com.karflex.app.home.profile.ProfileFragment

/** Hosts the three Home tabs behind a bottom navigation bar. Session guard comes from [AuthenticatedActivity]. */
class HomeActivity : AuthenticatedActivity() {
    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Bottom nav pads itself for the navigation bar; the content needs the status bar inset.
        ViewCompat.setOnApplyWindowInsetsListener(binding.homeFragmentContainer) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top)
            insets
        }

        binding.homeBottomNav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
            true
        }
        // Re-selecting the current tab does nothing for now (no scroll-to-top yet).
        binding.homeBottomNav.setOnItemReselectedListener { }

        if (savedInstanceState == null) {
            binding.homeBottomNav.selectedItemId = R.id.nav_browse
        }
    }

    /** Lets a tab send the user to another tab, e.g. "Browse vehicles" from the My Rental empty state. */
    fun selectTab(itemId: Int) {
        binding.homeBottomNav.selectedItemId = itemId
    }

    private fun showTab(itemId: Int) {
        val fragment: Fragment =
            when (itemId) {
                R.id.nav_my_rental -> MyRentalFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> BrowseFragment()
            }
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.home_fragment_container, fragment)
        }
    }
}
