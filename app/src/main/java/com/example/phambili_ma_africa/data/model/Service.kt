package com.example.phambili_ma_africa.data.model

data class Service(
    val id: Int = 0,
    val name: String,
    val description: String? = null,
    val duration: Int = 60, // Default 60 minutes
    val price: String? = null,
    val rating: Double? = null,
    val reviews: Int? = null,
    val isAvailable: Boolean = true,
    val imageUrl: String? = null,
    val imageResId: Int = 0, // Add this field for local drawable resources
    val category: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    // Secondary constructor for easier creation with drawable resources
    constructor(
        name: String,
        price: String,
        rating: Double,
        reviews: Int,
        imageResId: Int,
        description: String
    ) : this(
        id = 0,
        name = name,
        price = price,
        rating = rating,
        reviews = reviews,
        imageResId = imageResId,
        description = description,
        duration = 60,
        isAvailable = true
    )
}

data class ServiceCategory(
    val id: String = "",
    val name: String = "", // Fixed: changed from Int to String
    val iconRes: Int = 0,
    val description: String = "",
    val serviceCount: Int = 0
)