package com.example.loginapp

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailEdit: EditText
    private lateinit var passwordEdit: EditText
    private lateinit var emergencyEdit: EditText
    private lateinit var saveBtn: Button
    private lateinit var updateEmailBtn: Button
    private lateinit var updatePasswordBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        auth = FirebaseAuth.getInstance()

        emailEdit = findViewById(R.id.editEmail)
        passwordEdit = findViewById(R.id.editPassword)
        emergencyEdit = findViewById(R.id.editEmergency)
        saveBtn = findViewById(R.id.saveEmergencyBtn)
        updateEmailBtn = findViewById(R.id.updateEmailBtn)
        updatePasswordBtn = findViewById(R.id.updatePasswordBtn)


        val prefs = getSharedPreferences("sos_prefs", Context.MODE_PRIVATE)
        emergencyEdit.setText(prefs.getString("emergency_number", ""))


        updatePasswordBtn.setOnClickListener {
            val newPassword = passwordEdit.text.toString().trim()
            if (newPassword.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            } else {
                auth.currentUser?.updatePassword(newPassword)
                    ?.addOnSuccessListener {
                        Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show()
                    }
                    ?.addOnFailureListener {
                        Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }


        updateEmailBtn.setOnClickListener {
            val newEmail = emailEdit.text.toString().trim()
            if (newEmail.isEmpty()) {
                Toast.makeText(this, "Email cannot be empty", Toast.LENGTH_SHORT).show()
            } else {
                auth.currentUser?.updateEmail(newEmail)
                    ?.addOnSuccessListener {
                        Toast.makeText(this, "Email updated", Toast.LENGTH_SHORT).show()
                    }
                    ?.addOnFailureListener {
                        Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }


        saveBtn.setOnClickListener {
            val number = emergencyEdit.text.toString().trim()


            prefs.edit().putString("emergency_number", number).apply()


            val userId = auth.currentUser?.uid
            if (userId != null) {
                val userRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(userId)
                userRef.child("emergencyNumber").setValue(number)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Emergency number saved successfully", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to save to Firebase: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
