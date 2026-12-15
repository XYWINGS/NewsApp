package com.example.newsapp.presentation.utils

import android.icu.text.DateFormat
import android.icu.text.SimpleDateFormat
import androidx.compose.runtime.Composable
import com.example.newsapp.domain.entity.Interval
import com.example.newsapp.domain.entity.Language

private val formatter = SimpleDateFormat.getDateInstance(DateFormat.SHORT)

fun Long.formatDate(): String {
    return formatter.format(this)
}

@Composable
fun Language.toReadableFormat(): String {
    return when (this) {
        Language.ENGLISH -> "English"
        Language.SINHALA -> "Sinhala"
    }
}

@Composable
fun Interval.toReadableFormat(): String {
    return when (this) {
        Interval.MIN_15 -> "15 Min"
        Interval.MIN_30 -> "30 Min"
        Interval.MIN_60 -> "1 Hour"
    }
}
