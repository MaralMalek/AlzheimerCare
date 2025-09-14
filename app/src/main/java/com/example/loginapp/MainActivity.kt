package com.example.loginapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val emailField = findViewById<EditText>(R.id.etEmail)
        val passwordField = findViewById<EditText>(R.id.password)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val signupButton = findViewById<Button>(R.id.signupButton)
        val forgotPassword = findViewById<TextView>(R.id.forgotPassword)

        auth = FirebaseAuth.getInstance()

        loginButton.setOnClickListener {
            val email = emailField.text.toString().trim().lowercase()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val currentUser = auth.currentUser
                        val patientUid = currentUser?.uid


                        val caregiverPhone = getSharedPreferences("info_prefs", MODE_PRIVATE)
                            .getString("emergency_number", null)

                        if (patientUid != null && !caregiverPhone.isNullOrEmpty()) {
                            val database = FirebaseDatabase.getInstance().reference
                            database.child("access")
                                .child(caregiverPhone)
                                .child(patientUid)
                                .setValue(true)
                        }

                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        val errorMessage = task.exception?.localizedMessage ?: "Login failed"
                        Toast.makeText(this, "Login failed: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                }
        }

        signupButton.setOnClickListener {
            startActivity(Intent(this, InfoActivity::class.java))
        }

        forgotPassword.setOnClickListener {
            val email = emailField.text.toString().trim().lowercase()

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter a valid email first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            forgotPassword.isEnabled = false
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    forgotPassword.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Password reset email sent to $email", Toast.LENGTH_LONG).show()
                    } else {
                        val msg = task.exception?.localizedMessage ?: "Failed to send reset email"
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
