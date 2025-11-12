package com.example.phambili_ma_africa

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class Booking : BaseActivity() {

    private lateinit var serviceTypeSpinner: Spinner
    private lateinit var propertyTypeSpinner: Spinner
    private lateinit var bookingDateInput: EditText
    private lateinit var bookingTimeInput: EditText
    private lateinit var bookingAddressInput: EditText
    private lateinit var instructionsInput: EditText
    private lateinit var btnSubmit: Button

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private var selectedServiceName = ""
    private var selectedServicePrice = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentLayout(R.layout.activity_booking)
        setupBaseActivity()

        initializeViews()
        setupSpinners()
        setupDateAndTimePickers()
        setupSubmitButton()
        setupBackButton()
    }

    private fun initializeViews() {
        try {
            serviceTypeSpinner = findViewById(R.id.service_type)
            propertyTypeSpinner = findViewById(R.id.property_type)
            bookingDateInput = findViewById(R.id.booking_date)
            bookingTimeInput = findViewById(R.id.booking_time)
            bookingAddressInput = findViewById(R.id.booking_address)
            instructionsInput = findViewById(R.id.special_instructions)
            btnSubmit = findViewById(R.id.submit_btn)

            // Show selected service if passed from previous activity
            selectedServiceName = intent.getStringExtra("serviceName") ?: ""
            selectedServicePrice = intent.getStringExtra("price") ?: "R0"

            if (selectedServiceName.isNotEmpty()) {
                findViewById<TextView>(R.id.booking_title)?.text = "Book: $selectedServiceName"

                // Auto-select the service in spinner if it matches
                val adapter = serviceTypeSpinner.adapter as? ArrayAdapter<*>
                if (adapter != null) {
                    val itemCount = adapter.count
                    for (i in 0 until itemCount) {
                        val item = adapter.getItem(i)?.toString() ?: ""
                        if (item.contains(selectedServiceName, true)) {
                            serviceTypeSpinner.setSelection(i)
                            break
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error initializing booking: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupBackButton() {
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener {
            onBackPressed()
        }
    }

    private fun setupSpinners() {
        // Service types
        val serviceTypes = arrayOf(
            "Regular Cleaning",
            "Deep Cleaning",
            "Office Cleaning",
            "Window Cleaning",
            "Carpet Cleaning",
            "Upholstery Cleaning",
            "Commercial Cleaning",
            "Fumigation"
        )

        val serviceAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, serviceTypes)
        serviceTypeSpinner.adapter = serviceAdapter

        // Property types
        val propertyTypes = arrayOf("Apartment", "House", "Office", "Commercial Space", "Other")
        val propertyAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, propertyTypes)
        propertyTypeSpinner.adapter = propertyAdapter
    }

    private fun setupDateAndTimePickers() {
        val calendar = Calendar.getInstance()

        // Date Picker
        bookingDateInput.setOnClickListener {
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val dateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
                    bookingDateInput.setText(dateFormat.format(selectedDate.time))

                    // Check for existing bookings when date changes
                    checkExistingBookings()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            // Set minimum date to today
            datePicker.datePicker.minDate = calendar.timeInMillis
            datePicker.show()
        }

        // Time Picker
        bookingTimeInput.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    // Check if time is after 12 PM (12:00)
                    if (hourOfDay >= 12) {
                        Toast.makeText(this, "Bookings are not allowed after 12 PM. Please select a time before 12 PM.", Toast.LENGTH_LONG).show()
                        bookingTimeInput.text.clear()
                        return@TimePickerDialog
                    }

                    val selectedTime = Calendar.getInstance()
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    selectedTime.set(Calendar.MINUTE, minute)
                    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                    bookingTimeInput.setText(timeFormat.format(selectedTime.time))
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            )
            timePicker.show()
        }
    }

    private fun setupSubmitButton() {
        btnSubmit.setOnClickListener {
            if (validateInputs()) {
                submitBooking()
            }
        }
    }

    private fun validateInputs(): Boolean {
        if (bookingDateInput.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            bookingDateInput.requestFocus()
            return false
        }

        if (bookingTimeInput.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show()
            bookingTimeInput.requestFocus()
            return false
        }

        // Validate time is before 12 PM
        val selectedTime = bookingTimeInput.text.toString().trim()
        if (!isTimeBefore12PM(selectedTime)) {
            Toast.makeText(this, "Bookings are not allowed after 12 PM. Please select a time before 12 PM.", Toast.LENGTH_LONG).show()
            bookingTimeInput.requestFocus()
            return false
        }

        if (bookingAddressInput.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Please enter your address", Toast.LENGTH_SHORT).show()
            bookingAddressInput.requestFocus()
            return false
        }

        return true
    }

    private fun isTimeBefore12PM(timeString: String): Boolean {
        return try {
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            val time = timeFormat.parse(timeString)

            val calendar = Calendar.getInstance()
            if (time != null) {
                calendar.time = time
            }

            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            // Check if time is before 12:00 PM
            hour < 12
        } catch (e: Exception) {
            // If parsing fails, assume invalid time
            false
        }
    }

    private fun submitBooking() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login to book a service", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, Login::class.java))
            return
        }

        btnSubmit.isEnabled = false
        btnSubmit.text = "Submitting..."

        val bookingData = hashMapOf(
            "customerId" to user.uid,
            ("customerName" to user.displayName ?: "Customer") as Pair<String, Any?>,
            "customerEmail" to user.email,
            "serviceType" to serviceTypeSpinner.selectedItem.toString(),
            "propertyType" to propertyTypeSpinner.selectedItem.toString(),
            "date" to bookingDateInput.text.toString(),
            "time" to bookingTimeInput.text.toString(),
            "address" to bookingAddressInput.text.toString(),
            "specialInstructions" to instructionsInput.text.toString(),
            "status" to "requested",
            "createdAt" to Calendar.getInstance().time,
            "updatedAt" to Calendar.getInstance().time
        )

        db.collection("bookings")
            .add(bookingData)
            .addOnSuccessListener { documentReference ->
                showSuccessDialog(documentReference.id)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Booking failed: ${e.message}", Toast.LENGTH_LONG).show()
                resetSubmitButton()
            }
    }

    private fun showSuccessDialog(bookingId: String) {
        val bookingDetails = """
            Service: ${serviceTypeSpinner.selectedItem}
            Property Type: ${propertyTypeSpinner.selectedItem}
            Date: ${bookingDateInput.text}
            Time: ${bookingTimeInput.text}
            Address: ${bookingAddressInput.text}
            Special Instructions: ${instructionsInput.text}
            Booking ID: $bookingId
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Booking Confirmation")
            .setMessage("Your booking has been submitted!\n\n$bookingDetails")
            .setPositiveButton("OK") { _, _ ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("booking_success", true)
                }
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun checkExistingBookings() {
        val user = auth.currentUser
        val selectedDate = bookingDateInput.text.toString()

        if (user != null && selectedDate.isNotEmpty()) {
            db.collection("bookings")
                .whereEqualTo("customerId", user.uid)
                .whereEqualTo("date", selectedDate)
                .get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val services = documents.map { it.getString("serviceType") ?: "" }
                        val servicesText = services.joinToString(", ")
                        Toast.makeText(this, "Already booked on $selectedDate: $servicesText", Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener { e ->
                    // Silent fail - don't show error for this check
                }
        }
    }

    private fun resetSubmitButton() {
        btnSubmit.isEnabled = true
        btnSubmit.text = "Submit Booking"
    }

    // Data class for booking items (optional - for type safety)
    data class BookingItem(
        val id: String,
        val serviceType: String,
        val propertyType: String,
        val date: String,
        val time: String,
        val status: String
    )
}