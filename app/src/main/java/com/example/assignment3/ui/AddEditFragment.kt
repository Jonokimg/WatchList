package com.example.assignment3.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.assignment3.R
import com.example.assignment3.data.MediaModel
import com.example.assignment3.databinding.FragmentAddEditBinding
import com.example.assignment3.viewmodel.MediaViewModel

class AddEditFragment : Fragment() {

    companion object {
        private const val TAG = "AddEditFragment"
    }

    private var _binding: FragmentAddEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MediaViewModel by activityViewModels()
    private val args: AddEditFragmentArgs by navArgs()
    private var editingItem: MediaModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: Inflating FragmentAddEditBinding")
        _binding = FragmentAddEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: Initialising AddEditFragment views")
        setupGenreDropdown()
        setupStatusChips()
        decideMode()
        setupButtons()
        observeOperationStatus()
    }

    private fun decideMode() {
        val currentItem = viewModel.selectedItem.value
        if (args.isEditMode && currentItem != null) {
            Log.d(TAG, "decideMode: Configuring UI for Edit Mode (Target ID: ${currentItem.id})")
            editingItem = currentItem
            populateForm(currentItem)
            binding.tvPageTitle.text = getString(R.string.title_edit_movie)
            binding.tvPageSubtitle.text = currentItem.title
            binding.btnDelete.visibility = View.VISIBLE
        } else {
            Log.d(TAG, "decideMode: Configuring UI for Add Mode (New Entry)")
            binding.tvPageTitle.text = getString(R.string.title_add_movie)
            binding.tvPageSubtitle.text = getString(R.string.subtitle_add)
            binding.btnDelete.visibility = View.GONE
        }
    }

    private fun populateForm(item: MediaModel) {
        binding.etTitle.setText(item.title)
        binding.etDirector.setText(item.director)
        binding.etYear.setText(item.year)
        binding.actvGenre.setText(item.genre, false)
        binding.etPosterUrl.setText(item.posterUrl)
        binding.etNotes.setText(item.notes)
        binding.ratingBar.rating = item.rating
        val chipId = when (item.status) {
            "In Progress" -> R.id.chipInProgress
            "Completed"   -> R.id.chipCompleted
            else          -> R.id.chipPlanToWatch
        }
        binding.chipGroupStatus.check(chipId)
    }

    private fun setupGenreDropdown() {
        Log.v(TAG, "setupGenreDropdown: Initialising genre selection adapter")
        val genres = resources.getStringArray(R.array.genres)
        // Use Android's built-in simple dropdown item layout
        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.dropdown_item,
            genres
        )
        binding.actvGenre.setAdapter(adapter)
    }

    private fun setupStatusChips() {
        binding.chipGroupStatus.isSingleSelection = true
        if (binding.chipGroupStatus.checkedChipId == View.NO_ID) {
            binding.chipGroupStatus.check(R.id.chipPlanToWatch)
        }
    }

    private fun getSelectedStatus(): String {
        return when (binding.chipGroupStatus.checkedChipId) {
            R.id.chipInProgress -> "In Progress"
            R.id.chipCompleted  -> "Completed"
            else                -> "Plan to Watch"
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            if (title.isBlank()) {
                binding.tilTitle.error = "Title is required"
                return@setOnClickListener
            }
            binding.tilTitle.error = null
            Log.i(TAG, "Validation passed. Packaging MediaModel for ViewModel dispatch")

            val item = MediaModel(
                id = editingItem?.id ?: "",
                title = title,
                director = binding.etDirector.text.toString().trim(),
                year = binding.etYear.text.toString().trim(),
                genre = binding.actvGenre.text.toString().trim(),
                status = getSelectedStatus(),
                rating = binding.ratingBar.rating,
                posterUrl = binding.etPosterUrl.text.toString().trim(),
                notes = binding.etNotes.text.toString().trim(),
                addedAt = editingItem?.addedAt ?: System.currentTimeMillis()
            )

            if (editingItem != null) viewModel.updateMedia(item)
            else viewModel.addMedia(item)
        }

        binding.btnDelete.setOnClickListener {
            Log.i(TAG, "Delete button clicked")
            editingItem?.id?.let { id -> viewModel.deleteMedia(id) }
        }
    }

    private fun observeOperationStatus() {
        viewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            status ?: return@observe
            Toast.makeText(requireContext(), status, Toast.LENGTH_SHORT).show()
            viewModel.clearStatus()
            findNavController().navigate(R.id.action_addEditFragment_to_homeFragment)
        }
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView: Clearing view binding reference")
        super.onDestroyView()
        _binding = null
    }
}