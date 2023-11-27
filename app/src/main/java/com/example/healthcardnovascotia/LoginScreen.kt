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

class LoginScreen : AppCompatActivity(), View.OnClickListener {

    private lateinit var signIn: Button
    private lateinit var signUp: TextView
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText

    private lateinit var auth: FirebaseAuth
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

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.sign_in -> {
                val email = emailEditText.text.toString()
                val password = passwordEditText.text.toString()

                if (isValidInput(email, password)) {
                    signInUser(email, password)
                }else {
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

    private fun isValidInput(email: String, password: String): Boolean {
        // Validate email
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(
                this, "Please enter a valid email address.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        // Validate password (you can add more criteria as needed)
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

