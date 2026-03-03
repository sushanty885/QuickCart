package com.example.userblinkitclone.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.userblinkitclone.R
import com.example.userblinkitclone.Utils
import com.example.userblinkitclone.activity.AuthActivity
import com.example.userblinkitclone.databinding.AddressBookLayoutBinding
import com.example.userblinkitclone.databinding.FragmentProfileBinding
import com.example.userblinkitclone.viewmodel.UserViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    val viewModel: UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)

        onBackButtonClicked()
        onOrdersLayoutClicked()
        onAddressBookClicked()
        onLogoutClicked()

        return binding.root
    }

    private fun onLogoutClicked() {
        binding.llLogout.setOnClickListener {
            lifecycleScope.launch {
                Utils.getSupabase().auth.signOut()
                startActivity(Intent(requireActivity(), AuthActivity::class.java))
                requireActivity().finish()
            }
        }
    }

    private fun onAddressBookClicked() {
        binding.llAddress.setOnClickListener {
            val bottomSheetDialog = BottomSheetDialog(requireContext())
            val addressBookLayoutBinding = AddressBookLayoutBinding.inflate(LayoutInflater.from(requireContext()))
            viewModel.getAddress()?.let {
                addressBookLayoutBinding.etAddress.setText(it)
            }

            addressBookLayoutBinding.btnEdit.setOnClickListener {
                addressBookLayoutBinding.etAddress.isEnabled = true
                addressBookLayoutBinding.etAddress.requestFocus()
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(addressBookLayoutBinding.etAddress, InputMethodManager.SHOW_IMPLICIT)
            }
            addressBookLayoutBinding.btnSave.setOnClickListener {
                viewModel.saveAddress(addressBookLayoutBinding.etAddress.text.toString())
                bottomSheetDialog.dismiss()
            }
            bottomSheetDialog.setContentView(addressBookLayoutBinding.root)
            bottomSheetDialog.show()
        }
    }

    private fun onOrdersLayoutClicked() {
        binding.llYourOrders.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_ordersFragment)
        }
    }

    private fun onBackButtonClicked() {
        binding.tbProfileFragment.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_homeFragment2)
        }
    }
}