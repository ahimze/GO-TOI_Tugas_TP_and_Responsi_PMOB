package com.ahim.go_toiversiawal

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ahim.go_toiversiawal.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth

    private val db by lazy {
        FirebaseDatabase
            .getInstance("https://go-toi-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("users")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        loadUserData()

        // HOME
        binding.btnHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        // LOGOUT
        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // EDIT USERNAME
        binding.btnEditUsername.setOnClickListener {
            showEditDialog(
                title = "Edit Username",
                oldValue = binding.tvUsername.text.toString()
            ) { newValue ->
                val uid = auth.currentUser?.uid ?: return@showEditDialog
                db.child(uid).child("name").setValue(newValue)
                    .addOnSuccessListener {
                        binding.tvUsername.text = newValue
                        binding.tvProfileName.text = newValue
                        Toast.makeText(this, "Username diperbarui", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        // EDIT NO TELEPON
        binding.btnEditPhone.setOnClickListener {
            showEditDialog(
                title = "Edit No Telepon",
                oldValue = binding.tvPhoneValue.text.toString()
            ) { newPhone ->
                val uid = auth.currentUser?.uid ?: return@showEditDialog
                db.child(uid).child("phone").setValue(newPhone)
                    .addOnSuccessListener {
                        binding.tvPhoneValue.text = newPhone
                        Toast.makeText(this, "No telepon diperbarui", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    // LOAD DATA USER
    private fun loadUserData() {
        val user = auth.currentUser ?: return
        val uid = user.uid

        // EMAIL dari FirebaseAuth
        binding.tvProfileEmail.text = user.email ?: "-"

        db.child(uid).get().addOnSuccessListener { snapshot ->
            val name = snapshot.child("name").value?.toString() ?: "User"
            val phone = snapshot.child("phone").value?.toString() ?: "-"

            binding.tvUsername.text = name
            binding.tvProfileName.text = name
            binding.tvPhoneValue.text = phone
        }
    }

    // DIALOG EDIT UMUM
    private fun showEditDialog(
        title: String,
        oldValue: String,
        onSave: (String) -> Unit
    ) {
        val edt = EditText(this)
        edt.setText(oldValue)

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(edt)
            .setPositiveButton("Simpan") { _, _ ->
                val value = edt.text.toString().trim()
                if (value.isNotEmpty()) onSave(value)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
