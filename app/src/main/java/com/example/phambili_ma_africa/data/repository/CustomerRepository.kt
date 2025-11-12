package com.example.phambili_ma_africa.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.example.phambili_ma_africa.data.model.Customer
import kotlinx.coroutines.tasks.await

class CustomerRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    companion object {
        private const val COLLECTION_CUSTOMERS = "customers"
    }

    // Save or update customer data
    suspend fun saveCustomer(customer: Customer): Boolean {
        return try {
            // Use mapOf with explicit type declaration
            val customerData = mapOf<String, Any>(
                "full_name" to customer.fullName,
                "email" to customer.email,
                "phone" to customer.phone,
                "address" to customer.address,
                "is_active" to customer.isActive,
                "email_verified" to customer.emailVerified,
                "login_attempts" to customer.loginAttempts,
                "updated_at" to com.google.firebase.Timestamp.now()
            )

            // If customer ID is provided, update existing, else create new
            if (customer.id.isNotEmpty()) {
                firestore.collection(COLLECTION_CUSTOMERS)
                    .document(customer.id)
                    .set(customerData, SetOptions.merge())
                    .await()
            } else {
                // Create new map with created_at for new customers
                val newCustomerData = customerData.toMutableMap().apply {
                    put("created_at", com.google.firebase.Timestamp.now())
                }
                firestore.collection(COLLECTION_CUSTOMERS)
                    .add(newCustomerData)
                    .await()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Get customer by ID
    suspend fun getCustomerById(customerId: String): Customer? {
        return try {
            val document = firestore.collection(COLLECTION_CUSTOMERS)
                .document(customerId)
                .get()
                .await()

            if (document.exists()) {
                document.toObject(Customer::class.java)?.copy(id = document.id)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Get customer by email
    suspend fun getCustomerByEmail(email: String): Customer? {
        return try {
            val query = firestore.collection(COLLECTION_CUSTOMERS)
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .await()

            if (!query.isEmpty) {
                val document = query.documents[0]
                document.toObject(Customer::class.java)?.copy(id = document.id)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Update customer profile
    suspend fun updateCustomerProfile(customerId: String, fullName: String, phone: String, address: String): Boolean {
        return try {
            val updateData = mapOf<String, Any>(
                "full_name" to fullName,
                "phone" to phone,
                "address" to address,
                "updated_at" to com.google.firebase.Timestamp.now()
            )

            firestore.collection(COLLECTION_CUSTOMERS)
                .document(customerId)
                .update(updateData)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Check if customer exists and create if not
    suspend fun createCustomerIfNotExists(userId: String, email: String, fullName: String): Boolean {
        return try {
            val existingCustomer = getCustomerById(userId)
            if (existingCustomer == null) {
                val newCustomer = Customer(
                    id = userId,
                    fullName = fullName,
                    email = email,
                    phone = "",
                    address = "",
                    isActive = true,
                    emailVerified = false,
                    loginAttempts = 0
                )
                saveCustomer(newCustomer)
            } else {
                true // Customer already exists
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Alternative method using direct Firestore operations (simpler approach)
    suspend fun saveCustomerDirect(userId: String, fullName: String, email: String, phone: String = "", address: String = ""): Boolean {
        return try {
            val customerData = mapOf<String, Any>(
                "full_name" to fullName,
                "email" to email,
                "phone" to phone,
                "address" to address,
                "is_active" to true,
                "email_verified" to false,
                "login_attempts" to 0,
                "created_at" to com.google.firebase.Timestamp.now(),
                "updated_at" to com.google.firebase.Timestamp.now()
            )

            firestore.collection(COLLECTION_CUSTOMERS)
                .document(userId)
                .set(customerData)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Update specific customer fields
    suspend fun updateCustomerField(customerId: String, field: String, value: Any): Boolean {
        return try {
            val updateData = mapOf<String, Any>(
                field to value,
                "updated_at" to com.google.firebase.Timestamp.now()
            )

            firestore.collection(COLLECTION_CUSTOMERS)
                .document(customerId)
                .update(updateData)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}