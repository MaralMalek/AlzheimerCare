package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.example.loginapp.model.Feedback

class CognitiveTestResultActivity : AppCompatActivity() {

    private lateinit var scoreText: TextView
    private lateinit var starsText: TextView
    private lateinit var resultList: LinearLayout
    private lateinit var playAgainBtn: Button
    private lateinit var backToLevelsBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cognitive_test_result)

        scoreText = findViewById(R.id.scoreText)
        starsText = findViewById(R.id.starsText)
        resultList = findViewById(R.id.resultList)
        playAgainBtn = findViewById(R.id.playAgainBtn)
        backToLevelsBtn = findViewById(R.id.backToLevelsBtn)

        val score = intent.getIntExtra("score", 0)
        val total = intent.getIntExtra("total", 0)
        val questionFeedback = intent.getSerializableExtra("feedback") as? ArrayList<Feedback>


        scoreText.text = "🎯 You scored $score out of $total"


        val stars = when {
            score >= 5 -> "⭐⭐⭐"
            score >= 3 -> "⭐⭐"
            score >= 1 -> "⭐"
            else -> "No stars 😢"
        }
        starsText.text = "Achievement: $stars"


        questionFeedback?.forEach { feedback ->
            val resultView = TextView(this).apply {
                text = if (feedback.wasCorrect)
                    "✅ ${feedback.question}"
                else
                    "❌ ${feedback.question} (Answer: ${feedback.correctAnswer})"
                textSize = 16f
                setPadding(8, 8, 8, 8)
            }
            resultList.addView(resultView)
        }


        val animation = findViewById<LottieAnimationView>(R.id.successAnimation)
        animation.setAnimation("celebration.json")
        animation.playAnimation()


        playAgainBtn.setOnClickListener {
            startActivity(Intent(this, CognitiveTestActivity::class.java))
            finish()
        }


        backToLevelsBtn.setOnClickListener {
            val intent = Intent(this, LevelSelectorActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
