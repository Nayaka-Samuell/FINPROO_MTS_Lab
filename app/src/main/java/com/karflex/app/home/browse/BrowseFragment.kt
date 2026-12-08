package com.karflex.app.home.browse

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.karflex.app.R
import com.karflex.app.databinding.FragmentTabPlaceholderBinding

/** Browse tab: vehicle list. Placeholder until its slice is built. */
class BrowseFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentTabPlaceholderBinding.inflate(inflater, container, false)
        viewBinding.tabTitle.setText(R.string.app_name)
        viewBinding.tabSubtitle.setText(R.string.app_tagline)
        return viewBinding.root
    }
}
