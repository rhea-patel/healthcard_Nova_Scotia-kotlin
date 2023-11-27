package com.example.healthcardnovascotia

import android.content.Intent
import android.os.Bundle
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

        // Initialize UI elements
        signIn = findViewById(R.id.sign_in)
        signUpButton = findViewById(R.id.sign_up)
        emailEditText = findViewById(R.id.email)
        passwordEditText = findViewById(R.id.password)
        nameEditText = findViewById(R.id.fullname)

        // Set up click listeners
        signIn.setOnClickListener(this)
        signUpButton.setOnClickListener(this)

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.sign_in -> {
                // Handle the "Sign In" button click
                finish() // Close the current activity
            }
            R.id.sign_up -> {
                // Handle the "Sign Up" button click
                val email = emailEditText.text.toString()
                val password = passwordEditText.text.toString()
                val name = nameEditText.text.toString()

                if (isValidInput(email, password, name)) {
                    // If input is valid, create and start the intent to Home activity
                    val intent = Intent(this, Home::class.java)
                    intent.putExtra("USER_EMAIL", email)
                    startActivity(intent)
                    // Sign up the user
                    signUpUser(email, password, name)
                } else {
                    // Show a toast if input is not valid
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
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign up success, update UI or perform additional tasks
                    val user = auth.currentUser
                    // Example: Store user information in Firestore
                    storeUserData(user?.uid, name, email, password)
                    Toast.makeText(
                        this, "Sign up successful!",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Redirect to the LoginScreen activity
                    val intent = Intent(this, LoginScreen::class.java)
                    startActivity(intent)
                    finish() // Close the current activity
                } else {
                    // If sign up fails, display a message to the user.
                    Toast.makeText(
                        this, "Sign up failed. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun isValidInput(email: String, password: String, name: String): Boolean {
        // Validate email
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(
                this, "Please enter a valid email address.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        // Validate password (you can add more criteria as needed)
        if (password.isEmpty() || password.length < 6) {
            Toast.makeText(
                this, "Password must be at least 6 characters long.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        // Validate name (you can add more criteria as needed)
        if (name.isEmpty()) {
            Toast.makeText(
                this, "Please enter your name.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        return true
    }

    private fun storeUserData(userId: String?, name: String, email: String, password: String) {
        // Store user data in Firestore
        userId?.let {
            val user = hashMapOf(
                "userId" to userId,
                "name" to name,
                "email" to email,
                "password" to password
            )

            firestore.collection("users")
                .document(userId)
                .set(user)
                .addOnSuccessListener { e ->
                    // Handle success or additional actions
                    Toast.makeText(
                        this, "Document stored successfully: $e",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener { e ->
                    // Handle errors
                    Toast.makeText(
                        this, "Error storing user data: $e",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }
}
