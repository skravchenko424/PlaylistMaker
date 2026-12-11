package com.example.playlistmaker.presentation.settings.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentSettingsBinding
import com.example.playlistmaker.domain.sharing.model.EmailData
import com.example.playlistmaker.presentation.settings.view_model.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by viewModel()

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeIsDarkTheme().observe(viewLifecycleOwner) {
            binding.themeSwitcher.isChecked = it
            binding.themeSwitcher.jumpDrawablesToCurrentState()
            (requireContext().applicationContext as App).applyTheme(it)
        }

        binding.themeSwitcher.setOnCheckedChangeListener { _, checked ->
            viewModel.switchTheme(checked)
        }

        binding.shareButton.setOnClickListener {
            viewModel.shareApp(getString(R.string.share_link))
        }

        binding.contactSupportButton.setOnClickListener {
            val emailData = EmailData(
                mailTo = "mailto:",
                recipients = arrayOf(getString(R.string.support_mail)),
                subject = getString(R.string.support_subject),
                body = getString(R.string.support_text_body)
            )

            viewModel.openSupport(emailData)
        }

        binding.licenseAgreementButton.setOnClickListener {
            viewModel.openTerms(getString(R.string.license_agreement_link))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}