package com.example.phambili_ma_africa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class BookingAdapter(
    private var bookings: List<BookingHistoryActivity.Booking>,
    private val onItemClick: (BookingHistoryActivity.Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        holder.bind(booking)
        holder.itemView.setOnClickListener { onItemClick(booking) }
    }

    override fun getItemCount(): Int = bookings.size

    fun updateBookings(newBookings: List<BookingHistoryActivity.Booking>) {
        this.bookings = newBookings
        notifyDataSetChanged()
    }

    class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val serviceText: TextView = itemView.findViewById(R.id.service_text)
        private val dateText: TextView = itemView.findViewById(R.id.date_text)
        private val timeText: TextView = itemView.findViewById(R.id.time_text)
        private val statusText: TextView = itemView.findViewById(R.id.status_text)
        private val propertyText: TextView = itemView.findViewById(R.id.property_text)

        fun bind(booking: BookingHistoryActivity.Booking) {
            serviceText.text = booking.service
            dateText.text = booking.date
            timeText.text = booking.time
            propertyText.text = booking.property
            statusText.text = booking.status

            // Set status color
            val color = when (booking.status.lowercase()) {
                "completed" -> R.color.green
                "cancelled" -> R.color.red
                "in progress" -> R.color.orange
                else -> R.color.primary_blue
            }
            statusText.setTextColor(ContextCompat.getColor(itemView.context, color))
        }
    }
}