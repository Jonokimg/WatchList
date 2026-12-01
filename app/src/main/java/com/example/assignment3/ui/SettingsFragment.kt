package com.example.assignment3.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.assignment3.databinding.FragmentSettingsBinding
import androidx.core.content.edit

class SettingsFragment : Fragment() {

    companion object {
        private const val TAG = "SettingsFragment"
    }

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: Inflating FragmentSettingsBinding")
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext()
            .getSharedPreferences("watchlist_prefs", Context.MODE_PRIVATE)

        // ── Load saved states ──────────────────────────────────────────────
        // Ask the system directly what the current app language is
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        val isMalay = currentLocales.toLanguageTags().contains("ms")

        val isLight = prefs.getBoolean("is_light_mode", false)

        binding.switchLanguage.isChecked = isMalay
        binding.switchLightMode.isChecked = isLight

        // ── Language toggle ────────────────────────────────────────────────
        binding.switchLanguage.setOnCheckedChangeListener { _, isChecked ->
            // Set the language tag based on the switch state
            val languageTag = if (isChecked) "ms" else "en"
            Log.i(TAG, "Language switch toggled to: $languageTag (Checked: $isChecked)")
            val appLocale = LocaleListCompat.forLanguageTags(languageTag)

            // This natively switches to values-ms/strings.xml, saves the preference,
            // and recreates the UI automatically.
            AppCompatDelegate.setApplicationLocales(appLocale)
        }

        // ── Light/Dark mode toggle ─────────────────────────────────────────
        binding.switchLightMode.setOnCheckedChangeListener { _, isChecked ->
            Log.i(TAG, "Light Mode switch toggled to: $isChecked")
            prefs.edit { putBoolean("is_light_mode", isChecked) }
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )
            } else {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )
            }
        }

        binding.btnSettingsBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView: Clearing view binding reference")
        super.onDestroyView()
        _binding = null
    }
}