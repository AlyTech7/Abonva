package com.valo.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.valo.app.MainActivity
import com.valo.app.SessionStore
import com.valo.app.data.NetworkModule
import com.valo.app.data.PreferencesRequest
import com.valo.app.databinding.FragmentSettingsBinding
import kotlinx.coroutines.launch
import java.util.Locale

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.logoutButton.setOnClickListener {
            (activity as? MainActivity)?.logout()
        }
        binding.saveSettingsButton.setOnClickListener { savePreferences() }
        bindData()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return
        val name = SessionStore.displayName(requireContext())
        binding.textAccountName.text = name
        binding.avatarInitial.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "V"
        binding.textAccountMeta.text = "Cuenta personal · Plan gratuito"

        val prefs = host.preferences
        val budget = prefs?.monthlyBudget ?: host.dashboard?.monthlyBudget
        if (budget != null) {
            binding.budgetInput.setText(String.format(Locale.US, "%.2f", budget))
        }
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
