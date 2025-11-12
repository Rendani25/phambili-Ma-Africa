package com.example.phambili_ma_africa

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.phambili_ma_africa.adapters.ServiceAdapter
import com.example.phambili_ma_africa.data.model.Service

class ServicesActivity : BaseActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var servicesCount: TextView
    
    private val allServices = mutableListOf<Service>()
    private lateinit var serviceAdapter: ServiceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentLayout(R.layout.activity_services)
        setupBaseActivity()

        initializeViews()
        loadAllServices()
        setupRecyclerView()
        setupBackButton()
    }

    private fun initializeViews() {
        try {
            servicesCount = findViewById(R.id.services_count)
            recyclerView = findViewById(R.id.services_list)
            
            servicesCount.text = getString(R.string.services_available, 9)
        } catch (e: Exception) {
            Log.e("ServicesActivity", "Error initializing views: ${e.message}")
        }
    }

    private fun setupBackButton() {
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow?.setOnClickListener {
            onBackPressed()
        }
    }

    private fun loadAllServices() {
        allServices.clear()
        allServices.addAll(getServicesList())
    }

    private fun setupRecyclerView() {
        try {
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.setHasFixedSize(true)

            serviceAdapter = ServiceAdapter(
                services = allServices,
                onItemClick = { service -> openServiceDetails(service) },
                onBookClick = { service -> openBooking(service) }
            )
            
            recyclerView.adapter = serviceAdapter
            updateServicesCount()
        } catch (e: Exception) {
            Log.e("ServicesActivity", "Error setting up RecyclerView: ${e.message}")
        }
    }

    private fun getServicesList(): List<Service> {
        return listOf(
            Service(
                getString(R.string.deep_cleaning),
                "R350",
                4.9,
                320,
                R.drawable.deepcleaning,
                getString(R.string.deep_cleaning_description)
            ),
            Service(
                getString(R.string.window_cleaning),
                "R150",
                4.8,
                220,
                R.drawable.cleaningwindows,
                getString(R.string.window_cleaning_description)
            ),
            Service(
                getString(R.string.upholstery_cleaning),
                "R200",
                4.9,
                120,
                R.drawable.up,
                getString(R.string.upholstery_cleaning_description)
            ),
            Service(
                getString(R.string.office_cleaning),
                "R300",
                4.9,
                150,
                R.drawable.officecleaning,
                getString(R.string.office_cleaning_description)
            ),
            Service(
                getString(R.string.pest_control),
                "R500",
                4.7,
                200,
                R.drawable.pest,
                getString(R.string.pest_control_description)
            ),
            Service(
                getString(R.string.carpet_cleaning),
                "R100",
                5.0,
                800,
                R.drawable.carpet_cleaning,
                getString(R.string.carpet_cleaning_description)
            ),
            Service(
                getString(R.string.corporate_cleaning),
                "R400",
                4.8,
                220,
                R.drawable.coporate_cleaning,
                getString(R.string.corporate_cleaning_description)
            ),
            Service(
                getString(R.string.fumigation),
                "R550",
                4.6,
                90,
                R.drawable.fume,
                getString(R.string.fumigation_description)
            ),
            Service(
                getString(R.string.gardening),
                "R850",
                4.6,
                90,
                R.drawable.gardening,
                getString(R.string.gardening_description)
            )
        )
    }

    private fun openServiceDetails(service: Service) {
        try {
            Log.d("ServicesActivity", "Opening details for: ${service.name}")
            val intent = Intent(this, ServiceDetailsActivity::class.java).apply {
                putExtra("title", service.name)
                putExtra("price", service.price)
                putExtra("rating", service.rating)
                putExtra("reviews", service.reviews)
                putExtra("imageResId", service.imageResId)
                putExtra("description", service.description)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        } catch (e: Exception) {
            Log.e("ServicesActivity", "Error opening service details: ${e.message}")
            Toast.makeText(this, "Error opening service details", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openBooking(service: Service) {
        try {
            Log.d("ServicesActivity", "Opening booking for: ${service.name}")
            val intent = Intent(this, Booking::class.java).apply {
                putExtra("serviceName", service.name)
                putExtra("price", service.price)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        } catch (e: Exception) {
            Log.e("ServicesActivity", "Error opening booking: ${e.message}")
            Toast.makeText(this, "Error opening booking", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateServicesCount() {
        try {
            val count = serviceAdapter.itemCount
            servicesCount.text = getString(R.string.services_available, count)
        } catch (e: Exception) {
            Log.e("ServicesActivity", "Error updating count: ${e.message}")
        }
    }
}