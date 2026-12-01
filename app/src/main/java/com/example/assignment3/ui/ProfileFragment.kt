package com.example.assignment3.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.assignment3.R
import com.example.assignment3.databinding.FragmentProfileBinding
import com.example.assignment3.viewmodel.MediaViewModel
import java.util.Locale

class ProfileFragment : Fragment() {

    companion object {
        private const val TAG = "ProfileFragment"
    }
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MediaViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: Inflating FragmentProfileBinding")
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hardcoded user profile
        binding.tvProfileName.text = getString(R.string.profile_name)
        binding.tvProfileHandle.text = getString(R.string.profile_handle)
        binding.tvProfileInitials.text = getString(R.string.profile_initials)

        observeStats()

        binding.btnSettings.setOnClickListener {
            Log.d(TAG, "Settings button clicked. Navigating to SettingsFragment")
            findNavController().navigate(R.id.action_profileFragment_to_settingsFragment)
        }
    }

    private fun observeStats() {
        // Observe the full list — any change triggers a full stats refresh
        viewModel.mediaList.observe(viewLifecycleOwner) {
            Log.d(TAG, "Media list data stream updated. Triggering stats and genre UI refresh.")
            refreshStats()
            refreshGenreBars()
        }
    }

    private fun refreshStats() {
        val total     = viewModel.getTotalCount()
        val completed = viewModel.getCompletedCount()
        val progress  = viewModel.getInProgressCount()
        val plan      = viewModel.getPlanCount()
        val avgRating = viewModel.getAverageRating()

        binding.tvStatTotal.text     = total.toString()
        binding.tvStatCompleted.text = completed.toString()
        binding.tvStatProgress.text  = progress.toString()
        binding.tvStatPlan.text      = plan.toString()
        binding.tvStatAvgRating.text = if (avgRating > 0)
            String.format(Locale.getDefault(), "%.1f ★", avgRating) else getString(R.string.placeholder_no_rating)
        binding.tvTopGenre.text      = viewModel.getTopGenre()
    }

    private fun refreshGenreBars() {
        val genreCounts = viewModel.getGenreCounts()
        val maxCount = genreCounts.values.maxOrNull()?.takeIf { it > 0 } ?: 1

        // Genre bar rows are defined in XML (bar1-bar4); bind dynamically
        val barViews = listOf(
            Pair(binding.tvGenreLabel1, binding.progressGenre1),
            Pair(binding.tvGenreLabel2, binding.progressGenre2),
            Pair(binding.tvGenreLabel3, binding.progressGenre3),
            Pair(binding.tvGenreLabel4, binding.progressGenre4)
        )

        genreCounts.entries.forEachIndexed { i, (genre, count) ->
            if (i >= barViews.size) return@forEachIndexed
            val (label, bar) = barViews[i]
            label.text = genre
            bar.max = maxCount
            bar.progress = count
            label.visibility = View.VISIBLE
            bar.visibility = View.VISIBLE
        }

        // Hide unused rows
        for (i in genreCounts.size until barViews.size) {
            barViews[i].first.visibility = View.GONE
            barViews[i].second.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView: Clearing view binding reference")
        super.onDestroyView()
        _binding = null
    }
}