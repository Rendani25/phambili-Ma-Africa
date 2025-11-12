package com.example.phambili_ma_africa

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class BookingHistoryActivity : BaseActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookingAdapter
    private lateinit var emptyState: LinearLayout
    private lateinit var backButton: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_history)

        initializeViews()
        setupRecyclerView()
        loadBookings()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.bookings_recycler_view)
        emptyState = findViewById(R.id.empty_state)
        backButton = findViewById(R.id.back_button)

        backButton.setOnClickListener {
            onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        adapter = BookingAdapter(emptyList()) { booking ->
            showBookingDetails(booking)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadBookings() {
        val bookings = getExistingBookings().sortedByDescending { it.id.toLongOrNull() ?: 0 }

        if (bookings.isEmpty()) {
            recyclerView.visibility = android.view.View.GONE
            emptyState.visibility = android.view.View.VISIBLE
        } else {
            recyclerView.visibility = android.view.View.VISIBLE
            emptyState.visibility = android.view.View.GONE
            adapter.updateBookings(bookings)
        }
    }

    private fun getExistingBookings(): List<Booking> {
        val sharedPreferences = getSharedPreferences("booking_history", MODE_PRIVATE)
        val allEntries = sharedPreferences.all
        val bookings = mutableListOf<Booking>()

        for ((key, value) in allEntries) {
            if (value is String) {
                val lines = value.split("\n")
                var service = ""
                var date = ""
                var time = ""
                var status = ""
                var property = ""
                var address = ""
                var instructions = ""

                for (line in lines) {
                    when {
                        line.startsWith("Service:") -> service = line.substringAfter("Service:").trim()
                        line.startsWith("Date:") -> date = line.substringAfter("Date:").trim()
                        line.startsWith("Time:") -> time = line.substringAfter("Time:").trim()
                        line.startsWith("Status:") -> status = line.substringAfter("Status:").trim()
                        line.startsWith("Property:") -> property = line.substringAfter("Property:").trim()
                        line.startsWith("Address:") -> address = line.substringAfter("Address:").trim()
                        line.startsWith("Instructions:") -> instructions = line.substringAfter("Instructions:").trim()
                    }
                }

                if (service.isNotEmpty()) {
                    bookings.add(Booking(key, service, property, date, time, status, address, instructions))
                }
            }
        }

        return bookings
    }

    private fun showBookingDetails(booking: Booking) {
        val details = """
            Service: ${booking.service}
            Property: ${booking.property}
            Date: ${booking.date}
            Time: ${booking.time}
            Address: ${booking.address}
            Status: ${booking.status}
            Instructions: ${booking.instructions}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Booking Details")
            .setMessage(details)
            .setPositiveButton("OK", null)
            .show()
    }

    data class Booking(
        val id: String,
        val service: String,
        val property: String,
        val date: String,
        val time: String,
        val status: String,
        val address: String,
        val instructions: String
    )
}