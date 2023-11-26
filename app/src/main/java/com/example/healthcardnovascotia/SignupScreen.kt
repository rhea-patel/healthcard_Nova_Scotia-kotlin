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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupScreen : AppCompatActivity(), View.OnClickListener {

    private lateinit var signIn: TextView
    private lateinit var signUpButton: Button
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var nameEditText: EditText

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup_screen)

        signIn = findViewById(R.id.sign_in)
        signUpButton = findViewById(R.id.sign_up)
        emailEditText = findViewById(R.id.email)
        passwordEditText = findViewById(R.id.password)
        nameEditText = findViewById(R.id.fullname)

        signIn.setOnClickListener(this)
        signUpButton.setOnClickListener(this)

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.sign_in -> {
                finish()
            }
            R.id.sign_up -> {
                // Handle sign-up here
                val email = emailEditText.text.toString()
                val intent = Intent(this, Home::class.java)
                intent.putExtra("USER_EMAIL", email)
                startActivity(intent)
                val password = passwordEditText.text.toString()
                val name = nameEditText.text.toString()

                if (email.isNotEmpty() && password.isNotEmpty() && name.isNotEmpty()) {
                    signUpUser(email, password, name)
                } else {
                    Toast.makeText(
                        this, "Please fill in all fields.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun signUpUser(email: String, password: String, name: String) {
        // Check if the user is already registered
        checkUserExistence(email, password, name)
    }

    private fun checkUserExistence(email: String, password: String, name: String) {
        firestore.collection("users")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    // User is not registered, proceed with registration
                    storeUserData(name, email, password)
                    Toast.makeText(
                        this, "Sign up successful!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Move to LoginScreen after successful sign-up
                    val intent = Intent(this, LoginScreen::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    // User is already registered
                    Toast.makeText(
                        this, "User with this email already exists. Please sign in.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error checking user existence", e)
                Toast.makeText(
                    this, "Sign up failed. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun storeUserData(name: String, email: String, password: String) {
        val user = hashMapOf(
            "name" to name,
            "email" to email,
            "password" to password
        )

        firestore.collection("users")
            .add(user)
            .addOnSuccessListener { documentReference ->
                Log.d(TAG, "DocumentSnapshot added with ID: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding document", e)
            }
    }
}