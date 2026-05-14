package com.example.myapplication.model

data class Item(
    val id: Int,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)