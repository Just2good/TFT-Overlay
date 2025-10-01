package com.example.tftguide.data

data class Champion(val name: String, val aliases: List<String>)
data class Trait(val name: String, val aliases: List<String>)
data class Augment(val name: String, val aliases: List<String>)
data class ItemRecipe(val name: String, val components: List<String>)
