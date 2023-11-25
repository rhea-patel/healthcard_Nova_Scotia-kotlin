package com.example.healthcardnovascotia

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class MyProfile : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var userNameTextView: TextView
    private lateinit var locationTextView: TextView
    private lateinit var nameDetailsTextView: TextView
    private lateinit var phoneNoDetailsTextView: TextView
    private lateinit var emailDetailsTextView: TextView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_profile)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        userNameTextView = findViewById(R.id.user_name)
        //locationTextView = findViewById(R.id.location)
        nameDetailsTextView = findViewById(R.id.name_details)
        //phoneNoDetailsTextView = findViewById(R.id.phone_no_details)
        emailDetailsTextView = findViewById(R.id.user_email)

        // Get the current user's email
        val currentUserEmail = auth.currentUser?.email

        // Query Firestore for user data based on email
        if (currentUserEmail != null) {
            getUserData(currentUserEmail)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun getUserData(userEmail: String) {
        firestore.collection("users")
            .whereEqualTo("email", userEmail)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    // User found, retrieve and display data
                    val userData: DocumentSnapshot = documents.documents[0]
                    val userName = userData.getString("name")
                    val userLocation = userData.getString("location")
                    val userPhoneNo = userData.getString("phone_no")

                    userNameTextView.text = userName
                    locationTextView.text = userLocation
                    nameDetailsTextView.text = userName
                    phoneNoDetailsTextView.text = userPhoneNo
                    emailDetailsTextView.text = userEmail
                } else {
                    // User not found, handle accordingly
                    Log.d(TAG, "User not found in Firestore.")
                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error getting user data", e)
            }
    }

    companion object {
        private const val TAG = "MyProfileActivity"
    }
}
