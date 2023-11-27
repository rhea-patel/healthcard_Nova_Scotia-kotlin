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

// Declare the class LoginScreen which inherits from AppCompatActivity and implements View.OnClickListener
class LoginScreen : AppCompatActivity(), View.OnClickListener {

    // Declare UI elements
    private lateinit var signIn: Button
    private lateinit var signUp: TextView
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText

    // Declare Firebase Auth and Firestore instances
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // Override the onCreate method, called when the activity is first created
    override fun onCreate(savedInstanceState: Bundle?) {
        // Call the superclass onCreate method
        super.onCreate(savedInstanceState)

        // Set the content view of the activity to the layout defined in activity_login_screen.xml
        setContentView(R.layout.activity_login_screen)

        // Initialize UI elements
        signIn = findViewById(R.id.sign_in)
        signUp = findViewById(R.id.sign_up)
        emailEditText = findViewById(R.id.email)
        passwordEditText = findViewById(R.id.password)

        // Set click listeners for UI elements
        signIn.setOnClickListener(this)
        signUp.setOnClickListener(this)

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    // Override the onClick method, called when a clickable View is clicked
    override fun onClick(view: View) {
        // Check which View was clicked
        when (view.id) {
            R.id.sign_in -> {
                // Get email and password from EditText fields
                val email = emailEditText.text.toString()
                val password = passwordEditText.text.toString()

                // Validate input and sign in if valid
                if (isValidInput(email, password)) {
                    signInUser(email, password)
                } else {
                    Toast.makeText(
                        this, "Please enter a valid email and password.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            R.id.sign_up -> {
                // Start the SignupScreen activity when the "Sign Up" TextView is clicked
                val intent = Intent(applicationContext, SignupScreen::class.java)
                startActivity(intent)
            }
        }
    }

    // Function to sign in the user with provided email and password
    private fun signInUser(email: String, password: String) {
        // Use Firebase Auth to sign in
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign in success, update UI with the signed-in user's information
                    Log.d(TAG, "signInWithEmail:success")
                    val user = auth.currentUser
                    val intent = Intent(this, Home::class.java).putExtra("USER_EMAIL", email)
                    startActivity(intent)
                } else {
                    // If sign in fails, display a message to the user.
                    Log.w(TAG, "signInWithEmail:failure", task.exception)
                    Toast.makeText(
                        baseContext, "Authentication failed. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    // Function to validate email and password input
    private fun isValidInput(email: String, password: String): Boolean {
        // Validate email
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(
                this, "Please enter a valid email address.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        // Validate password
        if (password.isEmpty()) {
            Toast.makeText(
                this, "Please enter your password.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        return true
    }
}
