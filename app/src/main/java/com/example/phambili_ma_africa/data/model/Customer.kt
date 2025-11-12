package com.example.phambili_ma_africa.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

data class Customer(
    @PropertyName("id")
    val id: String = "",

    @PropertyName("full_name")
    val fullName: String = "",

    @PropertyName("email")
    val email: String = "",

    @PropertyName("phone")
    val phone: String = "",

    @PropertyName("address")
    val address: String = "",

    @PropertyName("is_active")
    val isActive: Boolean = true,

    @PropertyName("email_verified")
    val emailVerified: Boolean = false,

    @PropertyName("login_attempts")
    val loginAttempts: Int = 0,

    @PropertyName("created_at")
    @ServerTimestamp
    val createdAt: Timestamp? = null,

    @PropertyName("updated_at")
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)