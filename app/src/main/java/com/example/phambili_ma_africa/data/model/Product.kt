package com.example.phambili_ma_africa.data.model

import com.google.firebase.Timestamp

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val stock_quantity: Int = 0,
    val image_url: String = "",
    val category: String = "",
    val is_available: Boolean = true,
    val created_at: Timestamp? = null,
    val updated_at: Timestamp? = null
)
