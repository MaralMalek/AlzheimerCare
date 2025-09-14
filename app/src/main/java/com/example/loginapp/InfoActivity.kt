package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loginapp.database.UserRepository
import com.example.loginapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

class InfoActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info)

        Firebase.database.setPersistenceEnabled(false)
        Log.d("FIREBASE", "Firebase DB initialized: ${Firebase.database.reference.root}")

        val editTextUsername = findViewById<EditText>(R.id.editTextUsername)
        val editTextPassword = findViewById<EditText>(R.id.editTextPassword)
        val editTextEmail = findViewById<EditText>(R.id.editTextEmail)
        val editTextEmergencyNumber = findViewById<EditText>(R.id.editTextEmergencyNumber)
        val editTextMessage = findViewById<EditText>(R.id.editTextMessage)
        val buttonSave = findViewById<Button>(R.id.buttonRegister)
        val imageViewBack = findViewById<ImageView>(R.id.imageViewBack)

        auth = Firebase.auth

        buttonSave.setOnClickListener {
            val username = editTextUsername.text.toString().trim()
            val password = editTextPassword.text.toString()
            val email = editTextEmail.text.toString().trim()
            val emergencyNumber = editTextEmergencyNumber.text.toString().trim()
            val message = editTextMessage.text.toString().trim()


            if (!isValidEmail(email)) {
                Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isValidPassword(password)) {
                Toast.makeText(this, "Password must contain both letters and numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (emergencyNumber.length <= 8) {
                Toast.makeText(this, "Emergency number must be at least 9 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            getSharedPreferences("info_prefs", MODE_PRIVATE).edit().apply {
                putString("emergency_number", emergencyNumber)
                putString("emergency_message", message)
                apply()
            }


            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val user = User(
                            username = username,
                            email = email,
                            emergencyNumber = emergencyNumber,
                            message = message
                        )

                        UserRepository.saveUserToFirebase(user) { success, errorMessage ->
                            if (success) {
                                Toast.makeText(this, "✅ User saved to Firebase!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this, "❌ Failed to save user: $errorMessage", Toast.LENGTH_SHORT).show()
                            }

                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }

                    } else {
                        Toast.makeText(this, "❌ Failed to create user: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        imageViewBack.setOnClickListener { finish() }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
        return email.matches(emailRegex.toRegex())
    }

    private fun isValidPassword(password: String): Boolean {
        val passwordRegex = "^(?=.*[0-9])(?=.*[a-zA-Z]).{6,}$"
        return password.matches(passwordRegex.toRegex())
    }
}
