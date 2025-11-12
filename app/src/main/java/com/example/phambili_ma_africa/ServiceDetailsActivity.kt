package com.example.phambili_ma_africa

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ServiceDetailsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentLayout(R.layout.activity_service_details)
        setupBaseActivity()

        setupServiceDetails()
        setupGallery()
        setupClickListeners()

        // Back button listener
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener {
            finish()
        }
    }

    private fun setupServiceDetails() {
        val title = intent.getStringExtra("title") ?: "Service"
        val price = intent.getStringExtra("price") ?: "R0"
        val rating = intent.getDoubleExtra("rating", 0.0)
        val reviews = intent.getIntExtra("reviews", 0)
        val imageResId = intent.getIntExtra("imageResId", R.drawable.cleanings)
        val description = intent.getStringExtra("description") ?: "No description available."

        findViewById<ImageView>(R.id.service_image).setImageResource(imageResId)
        findViewById<TextView>(R.id.service_title).text = title
        findViewById<TextView>(R.id.service_price).text = price
        findViewById<TextView>(R.id.service_rating).text = "★ $rating"
        findViewById<TextView>(R.id.service_reviews).text = "($reviews reviews)"

        val formattedDescription = HtmlCompat.fromHtml(description, HtmlCompat.FROM_HTML_MODE_LEGACY)
        findViewById<TextView>(R.id.service_description).text = formattedDescription
    }

    private fun setupGallery() {
        val serviceName = intent.getStringExtra("title") ?: ""
        val galleryImages = getGalleryImagesForService(serviceName)
        val galleryRecycler = findViewById<RecyclerView>(R.id.gallery_recycler)
        galleryRecycler.layoutManager = GridLayoutManager(this, 3)
        galleryRecycler.adapter = GalleryAdapter(galleryImages)
    }

    private fun getGalleryImagesForService(serviceName: String): List<Int> {
        return when {
            serviceName.contains("carpet", ignoreCase = true) -> listOf(
                R.drawable.carpet_cleaning,
                R.drawable.cartpt,
                R.drawable.carpet
            )
            serviceName.contains("window", ignoreCase = true) -> listOf(
                R.drawable.cleaningwindows,
                R.drawable.windowcleaning,
                R.drawable.windowsss,
                R.drawable.wwww,
                R.drawable.windowss
            )
            serviceName.contains("office", ignoreCase = true) -> listOf(
                R.drawable.officecleaning,
                R.drawable.offices,
                R.drawable.of,
                R.drawable.officess
            )
            serviceName.contains("upholstery", ignoreCase = true) -> listOf(
                R.drawable.upholsterycleaning,
                R.drawable.upp,
                R.drawable.up,
                R.drawable.upholsterypcleaning,
                R.drawable.upholestry
            )
            serviceName.contains("fumigation", ignoreCase = true) -> listOf(
                R.drawable.fumigation,
                R.drawable.gation,
                R.drawable.fume
            )
            serviceName.contains("Pest Control", ignoreCase = true) -> listOf(
                R.drawable.pest,
                R.drawable.pestcontrol,
                R.drawable.pests,
                R.drawable.pestq
            )
            serviceName.contains("Gardening", ignoreCase = true) -> listOf(
                R.drawable.gardening,
                R.drawable.gardening,
                R.drawable.gardening
            )
            else -> listOf(
                R.drawable.cleanings,
                R.drawable.deep,
                R.drawable.deepcleaning
            )
        }
    }

    private fun setupClickListeners() {
        findViewById<Button>(R.id.book_now_btn).setOnClickListener {
            val serviceName = intent.getStringExtra("title") ?: ""
            val price = intent.getStringExtra("price") ?: ""

            val intent = Intent(this, Booking::class.java).apply {
                putExtra("serviceName", serviceName)
                putExtra("price", price)
            }
            startActivity(intent)
        }

        findViewById<TextView>(R.id.see_all).setOnClickListener {
            val serviceName = intent.getStringExtra("title") ?: ""
            val intent = Intent(this, GalleryActivity::class.java).apply {
                putExtra("serviceName", serviceName)
            }
            startActivity(intent)
        }

    }

    // Inner GalleryAdapter class
    private inner class GalleryAdapter(private val images: List<Int>) :
        RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder>() {

        inner class GalleryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val img: ImageView = view.findViewById(R.id.gallery_image)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_gallery_image, parent, false)
            return GalleryViewHolder(view)
        }

        override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
            holder.img.setImageResource(images[position])

            holder.itemView.setOnClickListener {
                // You can implement full screen image viewer here
            }
        }

        override fun getItemCount() = images.size
    }
}