package com.ahim.go_toiversiawal

import ToiletModel
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.ahim.go_toiversiawal.databinding.ActivityHomeBinding
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.database.*

class HomeActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var mMap: GoogleMap
    private lateinit var database: DatabaseReference
    private var allToiletList = mutableListOf<ToiletModel>()


    private var userLat = 0.0
    private var userLng = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }

        binding.btnHome.setOnClickListener {
            // Kosongkan atau ignore (karena sudah di Home)
        }

        // 🔥 PASTIKAN URL INI SAMA DENGAN FIREBASE KAMU
        database = FirebaseDatabase
            .getInstance("https://go-toi-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("toilets")

        binding.rvToilet.layoutManager = LinearLayoutManager(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.edtSearch.addTextChangedListener { text ->
            val keyword = text.toString().lowercase()

            val filtered = allToiletList.filter {
                it.name.lowercase().contains(keyword)
            }

            binding.rvToilet.adapter =
                ToiletAdapter(filtered, userLat, userLng)
        }

    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1000
            )
            return
        }

        mMap.isMyLocationEnabled = true

        LocationServices.getFusedLocationProviderClient(this)
            .lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {

                    userLat = location.latitude
                    userLng = location.longitude

                    val userPos = LatLng(userLat, userLng)
                    mMap.addMarker(
                        MarkerOptions().position(userPos).title("Lokasi Anda")
                    )
                    mMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(userPos, 17f)
                    )

                    loadToiletFromFirebase()
                }
            }
    }

    // ======================================================
    // 🔥 LOAD DATA TOILET DARI FIREBASE
    // ======================================================
    private fun loadToiletFromFirebase() {
        database.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val toiletList = mutableListOf<ToiletModel>()
                mMap.clear()

                // Marker user
                mMap.addMarker(
                    MarkerOptions()
                        .position(LatLng(userLat, userLng))
                        .title("Lokasi Anda")
                )

                for (data in snapshot.children) {
                    val toilet = data.getValue(ToiletModel::class.java)
                    if (toilet != null) {
                        toilet.id = data.key ?: ""   // 🔥 PENTING
                        toiletList.add(toilet)

                        mMap.addMarker(
                            MarkerOptions()
                                .position(LatLng(toilet.lat, toilet.lng))
                                .title(toilet.name)
                        )
                    }
                }


                // ⭐ SORT: JARAK TERDEKAT + RATING TERTINGGI
                val sortedList = toiletList.sortedWith(
                    compareBy<ToiletModel> { toilet ->
                        val userLoc = Location("user").apply {
                            latitude = userLat
                            longitude = userLng
                        }
                        val toiletLoc = Location("toilet").apply {
                            latitude = toilet.lat
                            longitude = toilet.lng
                        }
                        userLoc.distanceTo(toiletLoc)
                    }.thenByDescending { it.ratingAvg } // ⭐ rating tinggi di atas
                )

                binding.rvToilet.adapter =
                    ToiletAdapter(sortedList, userLat, userLng)

                allToiletList.clear()
                allToiletList.addAll(sortedList)

                binding.rvToilet.adapter =
                    ToiletAdapter(sortedList, userLat, userLng)


            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }


}
