package com.karflex.app.home.myrental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.karflex.app.R
import com.karflex.app.databinding.FragmentTabPlaceholderBinding

/** My Rental tab: the user's active rentals. Placeholder until its slice is built. */
class MyRentalFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentTabPlaceholderBinding.inflate(inflater, container, false)
        viewBinding.tabTitle.setText(R.string.nav_my_rental)
        viewBinding.tabSubtitle.setText(R.string.my_rental_subtitle)
        return viewBinding.root
    }
}
