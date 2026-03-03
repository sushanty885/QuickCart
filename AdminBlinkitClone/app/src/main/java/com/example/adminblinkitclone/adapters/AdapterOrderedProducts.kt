package com.example.adminblinkitclone.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.adminblinkitclone.databinding.ItemOrderedProductBinding
import com.example.adminblinkitclone.models.Product

class AdapterOrderedProducts(private val productList: List<Product>) :
    RecyclerView.Adapter<AdapterOrderedProducts.OrderedProductsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderedProductsViewHolder {
        val binding = ItemOrderedProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderedProductsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderedProductsViewHolder, position: Int) {
        holder.bind(productList[position])
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    inner class OrderedProductsViewHolder(private val binding: ItemOrderedProductBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.apply {
                tvProductTitle.text = product.title
                tvProductQuantity.text = product.quantity.toString()
                tvProductPrice.text = "₹${product.price}"
                ivProductImage.load(product.imageurls.firstOrNull())
            }
        }
    }
}