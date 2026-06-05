package com.pasajero.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pasajero.app.data.repository.AuthRepository
import com.pasajero.app.databinding.SheetMenuBinding
import com.pasajero.app.ui.auth.WelcomeActivity

/** Simple account sheet opened from the map menu button (profile + logout). */
class MenuSheetFragment : BottomSheetDialogFragment() {

    private var _binding: SheetMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = SheetMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val auth = AuthRepository(requireContext())
        val user = auth.currentUser()
        binding.tvMenuName.text = user?.name ?: "Pasajero"
        binding.tvMenuEmail.text = user?.email ?: ""

        binding.btnLogout.setOnClickListener {
            auth.logout()
            val intent = Intent(requireContext(), WelcomeActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "MenuSheet"
    }
}
