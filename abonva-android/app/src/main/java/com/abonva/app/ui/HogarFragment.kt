package com.abonva.app.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.abonva.app.MainActivity
import com.abonva.app.data.MemberRequest
import com.abonva.app.data.NetworkModule
import com.abonva.app.databinding.FragmentHogarBinding
import com.abonva.app.databinding.SheetInviteBinding
import com.abonva.app.formatEuro
import kotlinx.coroutines.launch

class HogarFragment : Fragment() {
    private var _binding: FragmentHogarBinding? = null
    private val binding get() = _binding!!
    private val membersAdapter = HouseMemberAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHogarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.houseMembersList.layoutManager = LinearLayoutManager(requireContext())
        binding.houseMembersList.adapter = membersAdapter
        binding.settleButton.setOnClickListener { settle() }
        binding.homeSpaceButton.setOnClickListener { openInvite() }
        binding.homeSpaceButton.setOnLongClickListener {
            openInvite()
            true
        }
        bindData()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return
        val space = host.spaces.firstOrNull()
        if (space == null) {
            membersAdapter.submit(emptyList())
            binding.settleButton.isEnabled = false
            return
        }
        binding.settleButton.isEnabled = true
        membersAdapter.submit(
            space.members.map { m ->
                Triple(
                    m.displayName,
                    m.email,
                    "${m.sharePercent.toInt()} %\n${formatEuro(requireContext(), space.sharedMonthlyEstimate * m.sharePercent / 100.0)}",
                )
            },
        )
    }

    private fun settle() {
        val host = activity as? MainActivity ?: return
        val space = host.spaces.firstOrNull()
        if (space == null) {
            Toast.makeText(requireContext(), "No hay hogar compartido", Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = NetworkModule.api.settlement(host.authHeader, space.id)
                val detail = if (result.transfers.isEmpty()) {
                    result.narrative.ifBlank { "Sin transferencias pendientes" }
                } else {
                    result.transfers.joinToString("\n") {
                        "${it.fromMember} → ${it.toMember}: ${formatEuro(requireContext(), it.amount)}"
                    }
                }
                Toast.makeText(requireContext(), detail, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "Liquidación fallida", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openInvite() {
        val host = activity as? MainActivity ?: return
        val space = host.spaces.firstOrNull()
        if (space == null) {
            Toast.makeText(requireContext(), "Crea un espacio hogar primero (web o seed demo)", Toast.LENGTH_SHORT).show()
            return
        }
        val sheet = SheetInviteBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)

        fun refreshEnabled() {
            sheet.sendInviteButton.isEnabled =
                !sheet.inviteEmailInput.text.isNullOrBlank() &&
                    sheet.inviteEmailInput.text.toString().contains("@")
        }
        sheet.inviteEmailInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = refreshEnabled()
            override fun afterTextChanged(s: Editable?) = Unit
        })

        sheet.sendInviteButton.setOnClickListener {
            val email = sheet.inviteEmailInput.text?.toString()?.trim().orEmpty()
            if (email.isBlank()) return@setOnClickListener
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    NetworkModule.api.addSpaceMember(
                        host.authHeader,
                        space.id,
                        MemberRequest(email = email, role = "MEMBER", sharePercent = 50.0),
                    )
                    dialog.dismiss()
                    host.refreshAll {
                        Toast.makeText(requireContext(), "Invitación enviada a $email", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message ?: "No se pudo invitar", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
