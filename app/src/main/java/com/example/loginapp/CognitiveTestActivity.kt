package com.example.loginapp

import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.loginapp.model.Feedback

class CognitiveTestActivity : AppCompatActivity() {


    private lateinit var soundPool: SoundPool
    private var clickSoundId: Int = 0


    private var isAdvancing = false


    companion object {
        const val DOMAIN_ORIENTATION_TIME = "Orientation & Time"      // Level 1
        const val DOMAIN_THINKING_NUMBERS = "Thinking & Numbers"      // Level 2
        const val DOMAIN_MEMORY_WORDS     = "Memory & Words"          // Level 3
        const val DOMAIN_DAILY_LIFE       = "Daily Life Skills"       // Level 4
        const val DOMAIN_JUDGMENT_CHOICES = "Judgment & Choices"      // Level 5
    }

    private var domain: String = DOMAIN_ORIENTATION_TIME


    data class Question(
        val text: String,
        val options: List<String>,
        val correctAnswerIndex: Int
    )


    private val level1Questions = listOf(
        Question("What year is it?", listOf("2023", "2024", "2025"), 2),
        Question("What month comes after June?", listOf("July", "August", "September"), 0),
        Question("What is 15 - 7?", listOf("7", "8", "9"), 1),
        Question("Spell the word ‘world’", listOf("wurld", "world", "werld"), 1),
        Question("What day comes after Friday?", listOf("Thursday", "Saturday", "Sunday"), 1),
    )

    private val level2Questions = listOf(
        Question("What comes next: 3, 6, 9, ___?", listOf("10", "12", "15"), 1),
        Question("Which one is different: Dog, Cat, Table?", listOf("Dog", "Cat", "Table"), 2),
        Question("What is the opposite of 'big'?", listOf("Small", "Tall", "Heavy"), 0),
        Question("Which clock shows 3:00?", listOf("🕒", "🕕", "🕘"), 0),
        Question("What comes next: A, C, E, ___?", listOf("F", "G", "H"), 1),
    )

    private val level3Questions = listOf(
        Question("Which one is a fruit?", listOf("Pear", "Carrot", "Beef"), 0),
        Question("Which of these words did you just hear: House, Tree, River?", listOf("House", "Chair", "Car"), 0),
        Question("What fruit is yellow?", listOf("Banana", "Apple", "Grapes"), 0),
        Question("Which list contains all foods?", listOf("Table, Chair, Lamp", "Apple, Bread, Milk", "Car, Bus, Train"), 1),
        Question("Which one is used for writing?", listOf("Pen", "Spoon", "Plate"), 0),
    )

    private val level4Questions = listOf(
        Question("What do we use to cook food?", listOf("Oven", "Pillow", "Shoe"), 0),
        Question("What do we use to pay in a shop?", listOf("Money", "Book", "Glass"), 0),
        Question("What do we wear on our feet?", listOf("Shoes", "Hat", "Gloves"), 0),
        Question("Which item do we need to call someone?", listOf("Phone", "Spoon", "Plate"), 0),
        Question("What do we use to open a locked door?", listOf("Pen", "Key", "Fork"), 1),
    )

    private val level5Questions = listOf(
        Question("If you feel hungry, what should you do?", listOf("Eat food", "Go to sleep", "Read a book"), 0),
        Question("If the traffic light is red, what should you do?", listOf("Stop", "Go", "Turn"), 0),
        Question("If it is raining, what should you take with you?", listOf("Umbrella", "Book", "Shoes"), 0),
        Question("If you want to watch TV, what should you use?", listOf("Remote", "Toothbrush", "Spoon"), 0),
        Question("If your hands are dirty, what should you do?", listOf("Wash them", "Eat food", "Go outside"), 0),
    )


    private var questions: List<Question> = emptyList()
    private var level: Int = 1

    private var currentQuestionIndex = 0
    private var selectedOptionIndex: Int? = null

    private val feedbackList = ArrayList<Feedback>()
    private val userSelections = mutableListOf<Int?>()


    private lateinit var questionText: TextView
    private lateinit var optionA: Button
    private lateinit var optionB: Button
    private lateinit var optionC: Button
    private lateinit var nextButton: Button
    private lateinit var backButton: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cognitive_test)


        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        clickSoundId = soundPool.load(this, R.raw.click_sound, 1)


        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                AlertDialog.Builder(this@CognitiveTestActivity)
                    .setTitle("Exit Quiz")
                    .setMessage("Are you sure you want to go back? Your progress will be lost.")
                    .setPositiveButton("Yes") { _, _ -> finish() }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        })


        level = intent.getIntExtra("level", 1)
        domain = when (level) {
            1 -> DOMAIN_ORIENTATION_TIME
            2 -> DOMAIN_THINKING_NUMBERS
            3 -> DOMAIN_MEMORY_WORDS
            4 -> DOMAIN_DAILY_LIFE
            5 -> DOMAIN_JUDGMENT_CHOICES
            else -> DOMAIN_ORIENTATION_TIME
        }


        questions = when (level) {
            1 -> level1Questions
            2 -> level2Questions
            3 -> level3Questions
            4 -> level4Questions
            5 -> level5Questions
            else -> level1Questions
        }.shuffled()


        backButton = findViewById(R.id.backButton)
        questionText = findViewById(R.id.questionText)
        optionA = findViewById(R.id.optionA)
        optionB = findViewById(R.id.optionB)
        optionC = findViewById(R.id.optionC)
        nextButton = findViewById(R.id.nextButton)

        val optionButtons = listOf(optionA, optionB, optionC)

        setQuestion()


        optionButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                if (clickSoundId != 0) {
                    soundPool.play(clickSoundId, 1f, 1f, 0, 0, 1f)
                }
                selectedOptionIndex = index
                optionButtons.forEach { it.isSelected = false }
                button.isSelected = true
            }
        }


        nextButton.setOnClickListener {
            if (isAdvancing) return@setOnClickListener
            if (selectedOptionIndex == null) {
                Toast.makeText(this, "Please choose an answer", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            isAdvancing = true
            nextButton.isEnabled = false


            if (userSelections.size > currentQuestionIndex) {
                userSelections[currentQuestionIndex] = selectedOptionIndex
            } else {
                userSelections.add(selectedOptionIndex)
            }


            val current = questions.getOrNull(currentQuestionIndex)
            if (current == null) {
                Toast.makeText(this, "Finishing quiz…", Toast.LENGTH_SHORT).show()
                goToResultsSafely()
                return@setOnClickListener
            }

            val wasCorrect = selectedOptionIndex == current.correctAnswerIndex
            val correctText = current.options[current.correctAnswerIndex]

            if (feedbackList.size > currentQuestionIndex) {
                feedbackList[currentQuestionIndex] = Feedback(current.text, correctText, wasCorrect)
            } else {
                feedbackList.add(Feedback(current.text, correctText, wasCorrect))
            }


            currentQuestionIndex++
            selectedOptionIndex = null

            if (currentQuestionIndex < questions.size) {
                setQuestion()
            } else {
                goToResultsSafely()
            }
        }


        backButton.setOnClickListener {
            if (isAdvancing) return@setOnClickListener
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--
                selectedOptionIndex = userSelections.getOrNull(currentQuestionIndex)
                setQuestion()
            } else {
                Toast.makeText(this, "You're at the first question", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun setQuestion() {
        if (currentQuestionIndex !in questions.indices) {
            if (questions.isEmpty()) {
                Toast.makeText(this, "No questions available.", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            currentQuestionIndex = questions.lastIndex
        }

        val question = questions[currentQuestionIndex]
        val options = question.options

        if (options.size < 3) {
            Toast.makeText(this, "Question options are invalid.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        questionText.text = question.text
        optionA.text = options[0]
        optionB.text = options[1]
        optionC.text = options[2]

        val buttons = listOf(optionA, optionB, optionC)
        buttons.forEachIndexed { index, btn ->
            btn.isSelected = index == selectedOptionIndex
        }


        isAdvancing = false
        nextButton.isEnabled = true
    }

    private fun goToResultsSafely() {
        // Compute final score from selections (robust even after using Back)
        val finalScore = userSelections.withIndex().count { (i, sel) ->
            i in questions.indices && sel != null && sel == questions[i].correctAnswerIndex
        }


        if (finalScore >= 2 && level < 5) {
            val prefs = getSharedPreferences("QuizPrefs", MODE_PRIVATE)
            val unlocked = prefs.getInt("unlockedLevel", 1)
            if (level == unlocked) {
                prefs.edit().putInt("unlockedLevel", level + 1).apply()
            }
        }

        val intent = Intent(this, CognitiveTestResultActivity::class.java).apply {
            putExtra("score", finalScore)
            putExtra("total", questions.size)
            putExtra("domain", domain)
            putParcelableArrayListExtra("feedback", ArrayList(feedbackList))
        }
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}
