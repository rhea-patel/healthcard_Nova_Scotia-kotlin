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
                    val intent = Intent(this, LoginScreen::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    // If sign up fails, display a message to the user.
                    Toast.makeText(
                        this, "Sign up failed. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }


    private fun storeUserData(userId: String?, name: String, email: String, password: String) {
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
                .addOnSuccessListener {e ->
                    // Handle errors here
                    Toast.makeText(
                        this, "Document stored sucessfully: $e",
                        Toast.LENGTH_SHORT
                    ).show()
                    // DocumentSnapshot added successfully
                    //                    // You can perform additional actions if needed
                }
                .addOnFailureListener { e ->
                    // Handle errors here
                    Toast.makeText(
                        this, "Error storing user data: $e",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }
}