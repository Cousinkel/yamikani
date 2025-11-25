package com.example.yamikani_chanza.data

data class Attraction(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val location: String = "",
    val category: String = "",
    val userImages: Map<String, String> = emptyMap()
)