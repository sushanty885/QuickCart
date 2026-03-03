package com.example.userblinkitclone.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.userblinkitclone.databinding.ItemViewOrderedProductsBinding
import com.example.userblinkitclone.models.Product

class AdapterOrderedProducts(private val productList: ArrayList<Product>) :
    RecyclerView.Adapter<AdapterOrderedProducts.OrderedProductsViewHolder>() {

    class OrderedProductsViewHolder(val binding: ItemViewOrderedProductsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderedProductsViewHolder {
        return OrderedProductsViewHolder(
            ItemViewOrderedProductsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: OrderedProductsViewHolder, position: Int) {
        val product = productList[position]
        holder.binding.apply {
            tvProductTitle.text = product.title
            tvProductQuantity.text = "Quantity: ${product.quantity}"
            tvProductPrice.text = "Price: ₹${product.price}"

            ivProductImage.load(product.imageUrls.firstOrNull())
        }
    }

    override fun getItemCount(): Int {
        return productList.size
    }
}
