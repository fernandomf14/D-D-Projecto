package com.example.dicerollerdd

data class Tirada (
    val dados: List<Dado>,
    val total: Int,
    val fecha: Long = System.currentTimeMillis()
)