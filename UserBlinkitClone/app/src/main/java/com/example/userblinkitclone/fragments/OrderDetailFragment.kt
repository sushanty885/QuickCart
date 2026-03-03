package com.example.userblinkitclone.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.userblinkitclone.R
import com.example.userblinkitclone.adapters.AdapterOrderedProducts
import com.example.userblinkitclone.databinding.FragmentOrderDetailBinding
import com.example.userblinkitclone.models.OrderedItem
import com.example.userblinkitclone.models.Product
import com.example.userblinkitclone.viewmodel.UserViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class OrderDetailFragment : Fragment() {

    private lateinit var binding: FragmentOrderDetailBinding
    private val viewModel: UserViewModel by viewModels()
    private lateinit var adapterOrderedProducts: AdapterOrderedProducts
    private var orderId: String? = null
    private var status: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        getValues()
        if (orderId != null) {
            lifecycleScope.launch {
                viewModel.getOrderById(orderId!!).collect {
                    if (it != null) {
                        binding.tvCustomerName.text = it.userAddress?.substringBefore(",")
                        binding.tvCustomerAddress.text = it.userAddress
                        binding.tvCustomerNumber.text = it.userAddress?.substringAfterLast(",")

                        val json = Json { ignoreUnknownKeys = true }
                        val orderedItems = json.decodeFromString(ListSerializer(OrderedItem.serializer()), it.orderList)
                        val products = orderedItems.map { orderedItem ->
                            Product(
                                id = 0, // You might want to get the actual id
                                title = orderedItem.title ?: "",
                                quantity = orderedItem.quantity ?: 0,
                                unit = "", // You might want to get the actual unit
                                price = orderedItem.price ?: 0.0,
                                stock = 0, // You might want to get the actual stock
                                category = "", // You might want to get the actual category
                                productType = "", // You might want to get the actual productType
                                imageUrls = listOf(orderedItem.image ?: "") // You might want to get the actual imageUrls
                            )
                        }

                        adapterOrderedProducts = AdapterOrderedProducts(ArrayList(products))
                        binding.rvProductsItems.layoutManager = LinearLayoutManager(requireContext())
                        binding.rvProductsItems.adapter = adapterOrderedProducts
                    }
                }
            }
        }

        binding.tbOrderDetailFragment.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        setStatus()

        return binding.root
    }

    private fun getValues() {
        val bundle = arguments
        orderId = bundle?.getString("orderId")
        status = bundle?.getInt("status")
    }

    private fun setStatus() {
        val statusToViews = mapOf(
            0 to listOf(binding.iv1),
            1 to listOf(binding.iv1, binding.v1, binding.iv2),
            2 to listOf(binding.iv1, binding.v1, binding.iv2, binding.v2, binding.iv3),
            3 to listOf(binding.iv1, binding.v1, binding.iv2, binding.v2, binding.iv3, binding.v3, binding.iv4)
        )

        val viewsToTint = statusToViews.getOrDefault(status, emptyList())

        for (view in viewsToTint) {
            view.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.blue)
        }
    }
}
