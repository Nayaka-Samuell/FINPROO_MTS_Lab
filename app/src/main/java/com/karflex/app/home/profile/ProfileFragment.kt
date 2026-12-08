package com.karflex.app.home.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.karflex.app.R
import com.karflex.app.databinding.FragmentTabPlaceholderBinding

/** Profile tab: account info and navigation. Placeholder until its slice is built. */
class ProfileFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentTabPlaceholderBinding.inflate(inflater, container, false)
        viewBinding.tabTitle.setText(R.string.nav_profile)
        viewBinding.tabSubtitle.setText(R.string.profile_subtitle)
        return viewBinding.root
    }
}
