package com.example.assignment3.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assignment3.R
import com.example.assignment3.adapter.MediaAdapter
import com.example.assignment3.databinding.FragmentHomeBinding
import com.example.assignment3.viewmodel.MediaViewModel
import com.google.android.material.chip.Chip

class HomeFragment : Fragment() {

    companion object {
        private const val TAG = "HomeFragment"
    }

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MediaViewModel by activityViewModels()
    private lateinit var adapter: MediaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: Inflating FragmentHomeBinding")
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterChips()
        observeViewModel()
        setupSearchListener()

        binding.btnAdd.setOnClickListener {
            Log.d(TAG, "Add button clicked. Navigating to AddEditFragment")
            findNavController().navigate(R.id.action_homeFragment_to_addEditFragment)
        }
    }

    private fun setupRecyclerView() {
        Log.d(TAG, "setupRecyclerView: Initialising RecyclerView adapter and LinearLayoutManager")
        adapter = MediaAdapter { item ->
            viewModel.selectItem(item)
            findNavController().navigate(R.id.action_homeFragment_to_detailFragment)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    //The chips to filter movie based on their current status
    private fun setupFilterChips() {
        Log.v(TAG, "setupFilterChips: Generating status filtering chips")
        val filters = listOf(
            "All" to R.string.filter_all,
            "Plan to Watch" to R.string.filter_plan,
            "In Progress" to R.string.filter_progress,
            "Completed" to R.string.filter_completed
        )

        binding.chipGroupFilter.removeAllViews() // Clear any existing views to prevent duplicates

        filters.forEach { (dbKey, stringResId) ->
            val chip = Chip(requireContext()).apply {
                text = getString(stringResId) // Sets localized string (English/Malay)
                tag = dbKey                  // Stores fixed backend value safely
                isCheckable = true
                isChecked = dbKey == "All"
                setChipBackgroundColorResource(R.color.chip_selector)
                setTextColor(resources.getColorStateList(R.color.chip_text_selector, null))
                setOnClickListener { viewModel.setFilter(dbKey) }
            }
            binding.chipGroupFilter.addView(chip)
        }
    }

    //listener for search, if clicked -> applysearchfilter
    private fun setupSearchListener() {
        Log.v(TAG, "setupSearchListener")
        binding.etSearch.addTextChangedListener {
            applySearchAndFilter()
        }
    }

    private fun observeViewModel() {
        viewModel.filteredList.observe(viewLifecycleOwner) { _ ->
            applySearchAndFilter()
        }

        // Keeps chips visually highlighted correctly by checking the .tag value instead of text
        viewModel.activeFilter.observe(viewLifecycleOwner) { activeFilter ->
            Log.d(TAG, "Filtered List updated")
            for (i in 0 until binding.chipGroupFilter.childCount) {
                val chip = binding.chipGroupFilter.getChildAt(i) as? Chip ?: continue
                chip.isChecked = (chip.tag == activeFilter)
            }
        }
    }

    // Search movie function
    private fun applySearchAndFilter() {
        val query = binding.etSearch.text?.toString()?.trim()?.lowercase().orEmpty()
        val masterList = viewModel.filteredList.value ?: emptyList()
        Log.v(TAG, "applySearchAndFilter: Processing query='$query' against dataset of size=${masterList.size}")

        val finalDisplayList = if (query.isEmpty()) {
            masterList
        } else {
            masterList.filter { item ->
                item.title.lowercase().contains(query) || item.director.lowercase().contains(query) || item.genre.lowercase().contains(query)
            }
        }

        // Submit calculations down to layout adapter stream
        adapter.submitList(finalDisplayList)

        // Handle empty placeholder transitions smoothly
        if (finalDisplayList.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView: Clearing view binding reference")
        super.onDestroyView()
        _binding = null
    }
}