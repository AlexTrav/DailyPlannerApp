package com.example.dailyplannerapp

data class Task(
    val id: Int = 0,
    val title: String,
    val description: String,
    val status: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    var isExpanded: Boolean = false   // ВОТ ЭТО
)
