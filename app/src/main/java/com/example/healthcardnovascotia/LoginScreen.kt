package com.example.healthcardnovascotia

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class LoginScreen : AppCompatActivity(), View.OnClickListener {

    private lateinit var signIn: Button
    private lateinit var signUp: TextView
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText

    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_screen)

        signIn = findViewById(R.id.sign_in)
        signUp = findViewById(R.id.sign_up)
        emailEditText = findViewById(R.id.email)
        passwordEditText = findViewById(R.id.password)
        signIn.setOnClickListener(this)
        signUp.setOnClickListener(this)

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.sign_in -> {
                val email = emailEditText.text.toString()
                val password = passwordEditText.text.toString()

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    signInUser(email, password)
                } else {
                    Toast.makeText(
                        this, "Please enter email and password.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            R.id.sign_up -> {
                val intent = Intent(applicationContext, SignupScreen::class.java)
                startActivity(intent)
            }
        }
    }

    private fun signInUser(email: String, password: String) {
        // Query Firestore to check if the user with the provided credentials exists
        firestore.collection("users")
            .whereEqualTo("email", email)
            .whereEqualTo("password", password)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    // User not found, show a message or handle accordingly
                    Toast.makeText(
                        this, "Invalid email or password. Please sign up.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    // User found, proceed to Home screen
                    val intent = Intent(this, Home::class.java)
                    startActivity(intent)
                    val intentUserEmail = Intent(this, Home::class.java).apply { putExtra("USER_EMAIL", email)}
                    startActivity(intentUserEmail)

                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error checking user existence", e)
                Toast.makeText(
                    this, "Sign in failed. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
