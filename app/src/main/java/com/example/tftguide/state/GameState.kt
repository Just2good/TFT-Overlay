package com.example.tftguide.state

data class GameState(
    val round: String = "",
    val gold: Int = 0,
    val level: Int = 1,
    val hp: Int = 100,
    val streak: Int = 0,
    val shop: List<String> = emptyList(),
    val augmentsOffered: List<String> = emptyList(),
    val itemsOwned: List<String> = emptyList()
)
