package com.example.loginapp.model

data class Reminder(
    val title: String,
    val hour: Int,
    val minute: Int
) {
    fun toDisplayString(): String {
        val amPm = if (hour >= 12) "PM" else "AM"
        val hourFormatted = if (hour % 12 == 0) 12 else hour % 12
        return "%02d:%02d %s".format(hourFormatted, minute, amPm)
    }
}
