package com.example.adminblinkitclone.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.adminblinkitclone.R
import com.example.adminblinkitclone.databinding.ItemViewOrdersBinding
import com.example.adminblinkitclone.models.Orders
import java.text.SimpleDateFormat
import java.util.Locale

class AdapterOrders(val onOrderViewedClicked: (Orders) -> Unit) : RecyclerView.Adapter<AdapterOrders.OrdersViewHolder>() {

    inner class OrdersViewHolder(val binding: ItemViewOrdersBinding) : RecyclerView.ViewHolder(binding.root)

    private val diffUtil = object : DiffUtil.ItemCallback<Orders>() {
        override fun areItemsTheSame(oldItem: Orders, newItem: Orders): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Orders, newItem: Orders): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdersViewHolder {
        return OrdersViewHolder(
            ItemViewOrdersBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: OrdersViewHolder, position: Int) {
        val order = differ.currentList[position]
        holder.binding.apply {
            tvOrderId.text = "Order id: #${order.orderId?.substring(0, 8)}"
            tvOrderDate.text = formatDate(order.createdAt)
            tvOrderAmount.text = "Amount paid: ₹${order.orderAmount}"
            tvItemCount.text = "Item count: ${order.itemCount}"

            when (order.orderStatus) {
                0 -> {
                    tvOrderStatus.text = "Ordered"
                    tvOrderStatus.backgroundTintList = ContextCompat.getColorStateList(holder.itemView.context, R.color.yellow)
                }
                1 -> {
                    tvOrderStatus.text = "Received"
                    tvOrderStatus.backgroundTintList = ContextCompat.getColorStateList(holder.itemView.context, R.color.blue)
                }
                2 -> {
                    tvOrderStatus.text = "Dispatched"
                    tvOrderStatus.backgroundTintList = ContextCompat.getColorStateList(holder.itemView.context, R.color.green)
                }
                3 -> {
                    tvOrderStatus.text = "Delivered"
                    tvOrderStatus.backgroundTintList = ContextCompat.getColorStateList(holder.itemView.context, R.color.orange)
                }
            }
        }
        holder.itemView.setOnClickListener {
            onOrderViewedClicked(order)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    private fun formatDate(rawDate: String?): String {
        return try {
            if (rawDate.isNullOrEmpty()) return "N/A"

            val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val output = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            output.format(input.parse(rawDate) ?: return "N/A")
        } catch (e: Exception) {
            "N/A"
        }
    }
}