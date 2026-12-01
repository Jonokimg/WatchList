package com.example.assignment3.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.assignment3.R
import com.example.assignment3.databinding.FragmentDetailBinding
import com.example.assignment3.viewmodel.MediaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailFragment : Fragment() {

    companion object {
        private const val TAG = "DetailFragment"
    }

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MediaViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: Inflating FragmentDetailBinding")
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "onViewCreated: Initialising DetailFragment views")
        super.onViewCreated(view, savedInstanceState)
        observeSelectedItem()
        setupButtons()
    }

    private fun observeSelectedItem() {
        Log.d(TAG, "observeSelectedItem: Subscribing to selectedItem LiveData stream")
        viewModel.selectedItem.observe(viewLifecycleOwner) { item ->
            item ?: return@observe

            binding.tvDetailTitle.text = item.title
            binding.tvDetailDirector.text = buildString {
                append(item.director)
                if (item.year.isNotBlank()) append(" · ${item.year}")
            }
            binding.tvDetailGenre.text = item.genre.ifBlank { "—" }
            binding.tvDetailNotes.text = item.notes.ifBlank { "No notes added." }
            binding.ratingBarDetail.rating = item.rating
            binding.tvDetailRatingValue.text = if (item.rating > 0) {
                String.format(Locale.getDefault(), "%.1f", item.rating)
            } else {
                getString(R.string.placeholder_no_rating)
            }

            val sdf = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
            binding.tvDetailDate.text = sdf.format(Date(item.addedAt))

            binding.tvDetailStatus.text = item.status
            val (bgColor, textColor) = when (item.status) {
                "Completed"   -> Pair(R.color.status_completed_bg, R.color.status_completed_text)
                "In Progress" -> Pair(R.color.status_progress_bg, R.color.status_progress_text)
                else          -> Pair(R.color.status_plan_bg, R.color.status_plan_text)
            }
            binding.tvDetailStatus.backgroundTintList =
                ContextCompat.getColorStateList(requireContext(), bgColor)
            binding.tvDetailStatus.setTextColor(
                ContextCompat.getColor(requireContext(), textColor)
            )

            if (item.posterUrl.isNotBlank()) {
                Glide.with(this)
                    .load(item.posterUrl)
                    .placeholder(R.drawable.bg_poster_placeholder)
                    .error(R.drawable.bg_poster_placeholder)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .centerCrop()
                    .into(binding.imgDetailPoster)
            } else {
                binding.imgDetailPoster.setImageResource(R.drawable.bg_poster_placeholder)
            }
        }
    }

    private fun setupButtons() {
        binding.btnDetailBack.setOnClickListener {
            Log.d(TAG, "Back button clicked")
            findNavController().navigateUp()
        }

        binding.btnEdit.setOnClickListener {
            Log.d(TAG, "Edit button clicked.")
            val action = DetailFragmentDirections
                .actionDetailFragmentToAddEditFragment(isEditMode = true)
            findNavController().navigate(action)
        }

        binding.btnShare.setOnClickListener {
            Log.d(TAG, "Share button clicked.")
            val item = viewModel.selectedItem.value ?: return@setOnClickListener

            //Fetch the localized fallback strings
            val fallbackUnknown = getString(R.string.unknown)
            val fallbackNotRated = getString(R.string.not_rated)

            //Format rating text safely
            val ratingText = if (item.rating > 0) {
                String.format(Locale.getDefault(), "%.1f / 5.0", item.rating)
            } else {
                fallbackNotRated
            }

            // Inject into the template
            val shareText = getString(
                R.string.share_template,
                item.title,
                item.director.ifBlank { fallbackUnknown },
                item.genre.ifBlank { fallbackUnknown },
                item.status,
                ratingText
            )

            // Trigger the Share Sheet
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.btn_share)))
        }

        binding.btnDetailDelete.setOnClickListener {
            Log.d(TAG, "Delete button clicked.")
            val itemId = viewModel.selectedItem.value?.id ?: return@setOnClickListener
            viewModel.deleteMedia(itemId)
            findNavController().navigate(R.id.action_detailFragment_to_homeFragment)
        }
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView: Clearing view binding reference")
        super.onDestroyView()
        _binding = null
    }
}