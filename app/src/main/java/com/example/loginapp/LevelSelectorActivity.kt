package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class LevelSelectorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_selector)


        val btnLevel1 = findViewById<Button>(R.id.btnLevel1)
        val btnLevel2 = findViewById<Button>(R.id.btnLevel2)
        val btnLevel3 = findViewById<Button>(R.id.btnLevel3)
        val btnLevel4 = findViewById<Button>(R.id.btnLevel4)
        val btnLevel5 = findViewById<Button>(R.id.btnLevel5)


        btnLevel1.setOnClickListener { launchLevel(1) }
        btnLevel2.setOnClickListener { launchLevel(2) }
        btnLevel3.setOnClickListener { launchLevel(3) }
        btnLevel4.setOnClickListener { launchLevel(4) }
        btnLevel5.setOnClickListener { launchLevel(5) }
    }

    private fun launchLevel(level: Int) {
        val intent = Intent(this, CognitiveTestActivity::class.java)
        intent.putExtra("level", level)
        startActivity(intent)
    }
}
