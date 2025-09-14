package com.example.loginapp

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loginapp.model.Reminder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

class CareAlertActivity : AppCompatActivity(), ReminderAdapter.ReminderActionListener {

    private lateinit var addReminderButton: Button
    private lateinit var shareButton: Button
    private lateinit var selectAllButton: Button
    private lateinit var backToDaysButton: Button
    private lateinit var emptyText: TextView
    private lateinit var reminderRecyclerView: RecyclerView

    private val reminders = mutableListOf<Reminder>()
    private val selectedItems = mutableSetOf<Int>()
    private var isMultiSelectMode = false

    private lateinit var adapter: ReminderAdapter
    private var selectedDay: String = "General"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_care_alert)

        selectedDay = intent.getStringExtra("selectedDay") ?: "General"
        title = "Reminders for $selectedDay"

        ensureNotificationChannel()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        // Bind views
        addReminderButton = findViewById(R.id.addReminderButton)
        shareButton = findViewById(R.id.btnShareSelected)
        selectAllButton = findViewById(R.id.btnSelectAll)
        backToDaysButton = findViewById(R.id.btnBackToDays)
        emptyText = findViewById(R.id.emptyText)
        reminderRecyclerView = findViewById(R.id.recyclerReminders)

        backToDaysButton.setOnClickListener { finish() }

        loadReminders()

        adapter = ReminderAdapter(
            context = this,
            reminders = reminders,
            selectedItems = selectedItems,
            isMultiSelectModeProvider = { isMultiSelectMode },
            setMultiSelectMode = { mode -> isMultiSelectMode = mode },
            listener = this
        )
        reminderRecyclerView.layoutManager = LinearLayoutManager(this)
        reminderRecyclerView.adapter = adapter

        updateList()

        addReminderButton.setOnClickListener { showAddReminderDialog() }

        shareButton.setOnClickListener { shareSelectedReminders() }

        selectAllButton.setOnClickListener {
            if (selectedItems.size == reminders.size && reminders.isNotEmpty()) {
                selectedItems.clear()
                isMultiSelectMode = false
                Toast.makeText(this, "Unselected all", Toast.LENGTH_SHORT).show()
            } else {
                selectedItems.clear()
                reminders.indices.forEach { selectedItems.add(it) }
                isMultiSelectMode = true
                Toast.makeText(this, "Selected all", Toast.LENGTH_SHORT).show()
            }
            adapter.notifyDataSetChanged()
        }
    }

    private fun showAddReminderDialog() {
        val input = EditText(this).apply { hint = "e.g. Take medicine" }
        AlertDialog.Builder(this)
            .setTitle("Reminder Title")
            .setView(input)
            .setPositiveButton("Next") { _, _ ->
                val title = input.text.toString().trim()
                if (title.isNotEmpty()) showTimePickerDialog(title)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTimePickerDialog(title: String) {
        val now = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, h, m ->
                val reminder = Reminder(title, h, m)
                reminders.add(reminder)
                updateList()
                checkAndScheduleReminder(reminder)
            },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun showEditTimePicker(index: Int, newTitle: String) {
        val now = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, h, m ->
                reminders[index] = Reminder(newTitle, h, m)
                updateList()
            },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            false
        ).show()
    }

    override fun onEditClick(index: Int) {
        val input = EditText(this).apply { setText(reminders[index].title) }
        AlertDialog.Builder(this)
            .setTitle("Edit Reminder Title")
            .setView(input)
            .setPositiveButton("Next") { _, _ ->
                val newTitle = input.text.toString().trim()
                if (newTitle.isNotEmpty()) showEditTimePicker(index, newTitle)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDeleteClick(index: Int) {
        reminders.removeAt(index)
        selectedItems.remove(index)
        updateList()
    }

    private fun shareSelectedReminders() {
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "No reminders selected", Toast.LENGTH_SHORT).show()
            return
        }
        val selectedTexts = selectedItems.map {
            val r = reminders[it]
            "${r.title} at ${r.toDisplayString()}"
        }
        val message = selectedTexts.joinToString("\n")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        startActivity(Intent.createChooser(intent, "Share Reminders"))
    }

    private fun updateList() {
        adapter.notifyDataSetChanged()
        emptyText.visibility = if (reminders.isEmpty()) View.VISIBLE else View.GONE
        saveReminders()
    }

    override fun onBackPressed() {
        if (isMultiSelectMode) {
            isMultiSelectMode = false
            selectedItems.clear()
            adapter.notifyDataSetChanged()
        } else {
            super.onBackPressed()
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "care_alerts"
            val name = "Care Alerts"
            val desc = "Reminders & care notifications"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = desc
                enableVibration(true)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun checkAndScheduleReminder(reminder: Reminder) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
                return
            }
        }
        scheduleReminder(reminder)
    }

    private fun scheduleReminder(reminder: Reminder) {
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("reminderMessage", reminder.title)
            putExtra("reminderDay", selectedDay)
        }

        val requestCode = (reminder.title + reminder.hour + reminder.minute + selectedDay).hashCode()

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerCal.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerCal.timeInMillis, pendingIntent)
        }

        Toast.makeText(
            this,
            "Reminder set for ${reminder.toDisplayString()} ($selectedDay)",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun saveReminders() {
        val prefs = getSharedPreferences("CareAlertPrefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(reminders)
        val key = "${selectedDay}_reminders"
        prefs.edit().putString(key, json).apply()
    }

    private fun loadReminders() {
        val prefs = getSharedPreferences("CareAlertPrefs", Context.MODE_PRIVATE)
        val key = "${selectedDay}_reminders"
        val json = prefs.getString(key, null) ?: return
        val type = object : TypeToken<MutableList<Reminder>>() {}.type
        val list: MutableList<Reminder> = Gson().fromJson(json, type)
        reminders.clear()
        reminders.addAll(list)
    }
}
