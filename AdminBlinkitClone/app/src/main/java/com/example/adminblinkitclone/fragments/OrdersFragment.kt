package com.example.adminblinkitclone.fragments

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.adminblinkitclone.R
import com.example.adminblinkitclone.adapters.AdapterOrders
import com.example.adminblinkitclone.databinding.FragmentOrdersBinding
import com.example.adminblinkitclone.models.Orders
import com.example.adminblinkitclone.viewmodels.AdminViewModel
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private lateinit var binding: FragmentOrdersBinding
    private val viewModel: AdminViewModel by viewModels()
    private val adapterOrders: AdapterOrders by lazy {
        AdapterOrders(::onOrderItemClick)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getAllOrders()
        observeOrders()
        onBackButtonClicked()
    }

    private fun onBackButtonClicked() {
        binding.tbOrdersFragment.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_ordersFragment_to_homeFragment)
        }
    }

    private fun observeOrders() {
        lifecycleScope.launch {
            viewModel.allOrders.collect { orders ->
                if (orders.isNotEmpty()) {
                    adapterOrders.differ.submitList(orders)
                    binding.rvOrders.adapter = adapterOrders
                    binding.tvNoOrders.visibility = View.GONE
                } else {
                    binding.tvNoOrders.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun getAllOrders() {
        viewModel.fetchAllOrders()
    }

    private fun onOrderItemClick(order: Orders) {
        val bundle = Bundle()
        bundle.putSerializable("order", order)
        findNavController().navigate(R.id.action_ordersFragment_to_orderDetailFragment, bundle)
    }
}