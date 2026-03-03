package com.example.userblinkitclone.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.userblinkitclone.R
import com.example.userblinkitclone.adapters.AdapterOrders
import com.example.userblinkitclone.databinding.FragmentOrdersBinding
import com.example.userblinkitclone.models.Orders
import com.example.userblinkitclone.viewmodel.UserViewModel
import kotlinx.coroutines.launch


class OrdersFragment : Fragment() {
    private lateinit var binding: FragmentOrdersBinding
    private val viewModel : UserViewModel by viewModels()
    private val adapterOrders by lazy { AdapterOrders(::onOrderViewedClicked) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOrdersBinding.inflate(inflater, container, false)
        onBackButtonClicked()
        getAllOrders()
        return binding.root
    }

    private fun getAllOrders() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvOrders.adapter = adapterOrders
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getAllOrders().collect {
                    if (it.isNotEmpty()) {
                        adapterOrders.differ.submitList(it)
                        binding.progressBar.visibility = View.GONE
                        binding.tvNoOrders.visibility = View.GONE
                        binding.rvOrders.visibility = View.VISIBLE
                    } else {
                        binding.progressBar.visibility = View.GONE
                        binding.tvNoOrders.visibility = View.VISIBLE
                        binding.rvOrders.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun onOrderViewedClicked(order: Orders) {
        val bundle = Bundle()
        bundle.putString("orderId", order.orderId)
        bundle.putInt("status", order.orderStatus)
        findNavController().navigate(R.id.action_ordersFragment_to_orderDetailFragment, bundle)
    }

    private fun onBackButtonClicked() {
        binding.tbOrdersFragment.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_ordersFragment_to_profileFragment)
        }
    }
}