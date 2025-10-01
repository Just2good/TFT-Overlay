package com.example.tftguide.state

data class CompPlan(
    val comp: String,
    val core: Set<String>,
    val flex: Set<String>,
    val items: Map<String, List<String>>,
    val augmentTiers: Map<String, String>
)
