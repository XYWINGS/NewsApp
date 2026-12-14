package com.example.newsapp.domain.entity

data class Settings(
    val language: Language,
    val interval: Interval,
    val notificationsEnabled: Boolean,
    val updateOverWifiOnly: Boolean
){
    companion object{
        val DEFAULT_LANGUAGE = Language.ENGLISH
        val DEFAULT_INTERVAL = Interval.MIN_15
        const val DEFAULT_NOTIFICATIONS_ENABLED = false
        const val DEFAULT_UPDATE_OVER_WIFI_ONLY = true
    }
}

enum class Language {
    ENGLISH, SINHALA
}

enum class Interval(val minutes: Int) {
    MIN_15(minutes = 15), MIN_30(minutes = 30), MIN_60(minutes = 60)
}
