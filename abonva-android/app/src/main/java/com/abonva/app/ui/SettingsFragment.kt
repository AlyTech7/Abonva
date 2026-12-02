package com.abonva.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.abonva.app.MainActivity
import com.abonva.app.R
import com.abonva.app.SessionStore
import com.abonva.app.data.NetworkModule
import com.abonva.app.data.PreferencesRequest
import com.abonva.app.databinding.FragmentSettingsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        AbonvaSafeArea.protectTop(binding.headerRail)
        binding.logoutButton.setOnClickListener {
            (activity as? MainActivity)?.logout()
        }
        binding.saveSettingsButton.setOnClickListener { savePreferences() }
        binding.exportAccountButton.setOnClickListener { exportAccount() }
        binding.deleteAccountButton.setOnClickListener { confirmDelete() }
        binding.privacySwitch.setOnCheckedChangeListener { _, checked ->
            SessionStore.setHideAmounts(requireContext(), checked)
            (activity as? MainActivity)?.refreshAll()
        }
        bindData()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return
        val name = SessionStore.displayName(requireContext())
        binding.textAccountName.text = name
        binding.avatarInitial.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
        binding.textAccountMeta.text = "Cuenta personal · Plan gratuito"
        binding.privacySwitch.isChecked = SessionStore.hideAmounts(requireContext())

        val prefs = host.preferences
        val budget = prefs?.monthlyBudget ?: host.dashboard?.monthlyBudget
        if (budget != null) {
            binding.budgetInput.setText(String.format(Locale.US, "%.2f", budget))
        }
        binding.aiConsentSwitch.isChecked = prefs?.aiConsent == true
        host.savingsGoal?.let {
            binding.textAccountMeta.text = "Meta ahorro ${it.percent}% · ${prefs?.currency ?: "EUR"}"
        }
    }

    private fun savePreferences() {
        val host = activity as? MainActivity ?: return
        val raw = binding.budgetInput.text?.toString()
            ?.replace("€", "")
            ?.replace(" ", "")
            ?.replace(',', '.')
            ?.trim()
            .orEmpty()
        val budget = raw.toDoubleOrNull()
        if (budget == null || budget < 0) {
            Toast.makeText(requireContext(), "Introduce un presupuesto válido", Toast.LENGTH_SHORT).show()
            return
        }
        val current = host.preferences
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                NetworkModule.api.updatePreferences(
                    host.authHeader,
                    PreferencesRequest(
                        currency = current?.currency ?: "EUR",
                        alertDaysBefore = current?.alertDaysBefore ?: 3,
                        monthlyBudget = budget,
                        savingsGoal = current?.savingsGoal ?: 50.0,
                        aiConsent = binding.aiConsentSwitch.isChecked,
                    ),
                )
                host.refreshAll {
                    Toast.makeText(requireContext(), "Preferencias guardadas", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "No se pudo guardar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun exportAccount() {
        val host = activity as? MainActivity ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val body = NetworkModule.api.exportAccount(host.authHeader)
                val json = withContext(Dispatchers.IO) { body.string() }
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_SUBJECT, "Abonva export")
                    putExtra(Intent.EXTRA_TEXT, json)
                }
                startActivity(Intent.createChooser(share, "Exportar cuenta Abonva"))
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "Error al exportar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(requireContext())
            .setMessage(R.string.settings_delete_confirm)
            .setPositiveButton(R.string.settings_delete_account) { _, _ -> deleteAccount() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun deleteAccount() {
        val host = activity as? MainActivity ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                NetworkModule.api.deleteAccount(host.authHeader)
                host.logout()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "No se pudo borrar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
