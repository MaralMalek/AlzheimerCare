package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DaySelectorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_day_selector)

        hookUp(R.id.btnMonday, "Monday")
        hookUp(R.id.btnTuesday, "Tuesday")
        hookUp(R.id.btnWednesday, "Wednesday")
        hookUp(R.id.btnThursday, "Thursday")
        hookUp(R.id.btnFriday, "Friday")
        hookUp(R.id.btnSaturday, "Saturday")
        hookUp(R.id.btnSunday, "Sunday")
    }

    private fun hookUp(buttonId: Int, day: String) {
        findViewById<Button>(buttonId).setOnClickListener {
            Toast.makeText(this, "Opening $day…", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, CareAlertActivity::class.java)
            intent.putExtra("selectedDay", day)
            startActivity(intent)
        }
    }
}
