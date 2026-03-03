package com.example.adminblinkitclone.fragments

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.adminblinkitclone.R
import com.example.adminblinkitclone.Utils
import com.example.adminblinkitclone.adapters.AdapterOrderedProducts
import com.example.adminblinkitclone.databinding.FragmentOrderDetailBinding
import com.example.adminblinkitclone.models.OrderedItem
import com.example.adminblinkitclone.models.Orders
import com.example.adminblinkitclone.models.Product
import com.example.adminblinkitclone.viewmodels.AdminViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch

class OrderDetailFragment : Fragment() {

    private lateinit var binding: FragmentOrderDetailBinding
    private lateinit var adapterOrderedProducts: AdapterOrderedProducts
    private var order: Orders? = null
    private val viewModel: AdminViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        getValues()

        lifecycleScope.launch {
            order?.let {
                binding.tvCustomerName.text = it.userAddress?.substringBefore(",")
                binding.tvCustomerAddress.text = it.userAddress
                binding.tvCustomerNumber.text = it.userAddress?.substringAfterLast(",")

                val gson = Gson()
                val type = object : TypeToken<List<OrderedItem>>() {}.type
                val orderedItems = gson.fromJson<List<OrderedItem>>(it.orderList, type)
                val products = orderedItems.map { orderedItem ->
                    Product(
                        id = orderedItem.id,
                        title = orderedItem.title,
                        quantity = orderedItem.quantity,
                        price = orderedItem.price,
                        imageurls = listOf(orderedItem.image ?: "")
                    )
                }

                adapterOrderedProducts = AdapterOrderedProducts(products)
                binding.rvProductsItems.layoutManager = LinearLayoutManager(requireContext())
                binding.rvProductsItems.adapter = adapterOrderedProducts
            }
        }

        binding.tbOrderDetailFragment.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        setStatus()
        onChangStatusButtonClicked()

        return binding.root
    }

    private fun onChangStatusButtonClicked() {
        binding.btnChangeStatus.setOnClickListener { view ->
            val popupMenu = PopupMenu(requireContext(), view)
            popupMenu.menuInflater.inflate(R.menu.menu_popup, popupMenu.menu)
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.menuReceived -> {
                        updateStatus(1, "Received")
                        true
                    }
                    R.id.menuDispatched -> {
                        updateStatus(2, "Dispatched")
                        true
                    }
                    R.id.menuDelivered -> {
                        updateStatus(3, "Delivered")
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun updateStatus(status: Int, statusText: String) {
        order?.let {
            if (it.orderStatus < status) {
                viewModel.updateOrderStatus(it.orderId!!, status)
                it.orderStatus = status // Update local order status
                setStatus()
            } else {
                Utils.showToast(requireContext(), "Order is already $statusText")
            }
        }
    }

    private fun getValues() {
        val bundle = arguments
        order = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            bundle?.getSerializable("order", Orders::class.java)
        } else {
            @Suppress("DEPRECATION")
            bundle?.getSerializable("order") as? Orders
        }
    }

    private fun setStatus() {
        order?.let {
            val statusToViews = mapOf(
                0 to listOf(binding.iv1),
                1 to listOf(binding.iv1, binding.v1, binding.iv2),
                2 to listOf(binding.iv1, binding.v1, binding.iv2, binding.v2, binding.iv3),
                3 to listOf(binding.iv1, binding.v1, binding.iv2, binding.v2, binding.iv3, binding.v3, binding.iv4)
            )

            // Reset all views to default color first
            listOf(binding.iv1, binding.v1, binding.iv2, binding.v2, binding.iv3, binding.v3, binding.iv4).forEach { view ->
                view.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.grey)
            }

            val viewsToTint = statusToViews.getOrDefault(it.orderStatus, emptyList())

            for (view in viewsToTint) {
                view.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.blue)
            }
        }
    }
}
