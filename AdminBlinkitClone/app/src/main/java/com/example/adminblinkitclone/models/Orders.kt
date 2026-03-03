package com.example.adminblinkitclone.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.Serializable as JavaSerializable

@Serializable
data class Orders(
    val id: String? = null,

    @SerialName("order_list")
    val orderList: String = "",

    @SerialName("order_status")
    var orderStatus: Int = 0,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("user_address")
    val userAddress: String? = null,

    @SerialName("ordering_user_id")
    val orderingUserId: String? = null,

    @SerialName("order_id")
    val orderId: String? = null,

    @SerialName("order_date")
    val orderDate: String? = null
) : JavaSerializable {
    @kotlinx.serialization.Transient
    var orderAmount: Int = 0

    @kotlinx.serialization.Transient
    var itemCount: Int = 0
}

@Serializable
data class OrderedItem(
    val id: Int? = null,
    val title: String? = null,
    val price: Double? = null,
    val quantity: Int? = null,
    val image: String? = null
) : JavaSerializable