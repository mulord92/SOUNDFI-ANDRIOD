package com.example.player

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val audioUrl: String,
    val coverUrl: String,
    val costGold: String = "0.42 FBT/min"
)
