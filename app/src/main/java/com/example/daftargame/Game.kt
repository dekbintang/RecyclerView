package com.example.daftargame

data class Game(
    val nama: String,
    val genre: String,
    val platform: String,
    val rating: Float,
    val imagePath: String = ""
)