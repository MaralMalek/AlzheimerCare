package com.example.loginapp.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Feedback(
    val question: String,
    val correctAnswer: String,
    val wasCorrect: Boolean
) : Parcelable
