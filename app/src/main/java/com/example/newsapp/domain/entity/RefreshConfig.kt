package com.example.newsapp.domain.entity

data class RefreshConfig(
    val language: Language,
    val interval: Interval,
    val updateOverWifiOnly: Boolean
)
