package com.example.dicerollerdd

class Dado (
    val nombre: String, // "d4", "d6", etc.
    val caras: Int,     // 4, 6, 8, 10, etc.
    var seleccionado: Boolean = false, // si el usuario lo marcó
    var resultado: Int = 0             // resultado de la tirada
)