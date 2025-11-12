package com.example.phambili_ma_africa.data.model

import com.google.firebase.Timestamp

data class Booking(
    val id: String = "",
    val customer_id: String = "",
    val service_id: String = "",
    val date: String = "",
    val status: String = "requested",
    val created_date: String = "",
    val created_at: Timestamp? = null,
    val updated_at: Timestamp? = null
)
