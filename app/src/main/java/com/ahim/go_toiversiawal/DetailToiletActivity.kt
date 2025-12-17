package com.ahim.go_toiversiawal

import ReviewAdapter
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.ahim.go_toiversiawal.databinding.ActivityDetailToiletBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class DetailToiletActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailToiletBinding
    private val auth = FirebaseAuth.getInstance()

    private val toiletDb by lazy {
        FirebaseDatabase
            .getInstance("https://go-toi-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("toilets")
    }

    private val reviewDb by lazy {
        FirebaseDatabase
            .getInstance("https://go-toi-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("reviews")
    }

    private lateinit var toiletId: String

    // 🔥 DATA REVIEW
    private val reviewList = mutableListOf<ReviewModel>()
    private lateinit var reviewAdapter: ReviewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailToiletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        toiletId = intent.getStringExtra("toiletId") ?: run {
            finish()
            return
        }

        setupRecyclerView()
        loadDetail()
        loadReviews()

        binding.btnSubmitReview.setOnClickListener {
            submitReview()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    // ==============================
    // SETUP RV
    // ==============================
    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter(reviewList)
        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(this@DetailToiletActivity)
            adapter = reviewAdapter
        }
    }

    // ==============================
    // LOAD DETAIL TOILET
    // ==============================
    private fun loadDetail() {
        toiletDb.child(toiletId).get().addOnSuccessListener { snapshot ->
            binding.tvName.text = snapshot.child("name").value.toString()
            binding.tvAddress.text = snapshot.child("address").value.toString()
            binding.tvOpen.text = snapshot.child("schedule").value.toString()

            val avgRating = snapshot.child("ratingAvg")
                .getValue(Double::class.java) ?: 0.0
            binding.ratingBar.rating = avgRating.toFloat()

            val imageName = snapshot.child("imageName").value.toString()
            val imageRes = resources.getIdentifier(
                imageName, "drawable", packageName
            )
            binding.imgToilet.setImageResource(
                if (imageRes != 0) imageRes else R.drawable.ic_uad
            )
        }
    }

    // ==============================
    // 🔥 LOAD REVIEWS
    // ==============================
    private fun loadReviews() {
        reviewDb.child(toiletId)
            .orderByChild("timestamp")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    reviewList.clear()

                    for (data in snapshot.children) {
                        val review = data.getValue(ReviewModel::class.java)
                        if (review != null) {
                            reviewList.add(review)
                        }
                    }

                    // tampilkan terbaru di atas
                    reviewList.sortByDescending { it.timestamp }
                    reviewAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@DetailToiletActivity,
                        "Gagal memuat review",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // ==============================
    // SUBMIT REVIEW
    // ==============================
    private fun submitReview() {
        val rating = binding.ratingBar.rating
        val comment = binding.etComment.text.toString().trim()

        if (rating == 0f || comment.isEmpty()) {
            Toast.makeText(this, "Lengkapi rating & komentar", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Silakan login", Toast.LENGTH_SHORT).show()
            return
        }

        val review = ReviewModel(
            uid = uid,
            rating = rating,
            comment = comment,
            timestamp = System.currentTimeMillis()
        )

        reviewDb.child(toiletId).push()
            .setValue(review)
            .addOnSuccessListener {
                updateRating(rating)
                binding.etComment.text.clear()
                binding.ratingBar.rating = 0f
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengirim ulasan", Toast.LENGTH_SHORT).show()
            }
    }

    // ==============================
    // UPDATE RATING RATA-RATA
    // ==============================
    private fun updateRating(newRating: Float) {
        toiletDb.child(toiletId).get().addOnSuccessListener {
            val oldAvg = it.child("ratingAvg").getValue(Double::class.java) ?: 0.0
            val count = it.child("ratingCount").getValue(Int::class.java) ?: 0

            val newCount = count + 1
            val newAvg = (oldAvg * count + newRating) / newCount

            val updateMap = mapOf(
                "ratingAvg" to newAvg,
                "ratingCount" to newCount
            )

            toiletDb.child(toiletId).updateChildren(updateMap)
        }
    }
}
