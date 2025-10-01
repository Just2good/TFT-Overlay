package com.example.tftguide.engine

import com.example.tftguide.state.CompPlan
import com.example.tftguide.state.GameState

class SuggestionEngine {
    fun generate(state: GameState, compPlan: CompPlan?): List<String> {
        val suggestions = mutableListOf<String>()
        suggestions += economySuggestion(state)
        suggestions += shopSuggestion(state, compPlan)
        suggestions += augmentSuggestion(state, compPlan)
        if (state.itemsOwned.isNotEmpty() || compPlan != null) {
            suggestions += itemSuggestion(state, compPlan)
        }
        return suggestions.filter { it.isNotBlank() }.take(3)
    }

    private fun economySuggestion(state: GameState): String {
        val target = when {
            state.round.startsWith("2-") -> 10
            state.round.startsWith("3-") -> 30
            state.round.startsWith("4-") -> 50
            else -> 20
        }
        return if (state.gold >= target) {
            "Econ on track: hold ${state.gold}g for interest."
        } else {
            "Bank up: reach ${target}g for interest soon."
        }
    }

    private fun shopSuggestion(state: GameState, compPlan: CompPlan?): String {
        if (compPlan == null || state.shop.isEmpty()) {
            return "Shop: hold pairs and level on curve."
        }
        val hits = state.shop.mapNotNull { raw ->
            val normalized = raw.trim()
            if (compPlan.core.any { it.equals(normalized, true) }) normalized else null
        }
        return if (hits.isNotEmpty()) {
            val units = hits.joinToString(", ")
            "Buy $units to progress core comp."
        } else {
            "No core hits: hold gold unless pair upgrades."
        }
    }

    private fun augmentSuggestion(state: GameState, compPlan: CompPlan?): String {
        if (state.augmentsOffered.isEmpty()) {
            return "Scout augments; pick econ/tempo fits."
        }
        val best = state.augmentsOffered.maxByOrNull { name ->
            compPlan?.augmentTiers?.get(name)?.let { tierScore(it) } ?: 0
        }
        val tier = best?.let { compPlan?.augmentTiers?.get(it) }
        return if (best != null && tier != null) {
            "Augment: take $best ($tier tier) for this comp."
        } else {
            "Augment: favor econ/combat to stabilize board."
        }
    }

    private fun itemSuggestion(state: GameState, compPlan: CompPlan?): String {
        if (compPlan == null) {
            return "Item: slam frontline + damage mix to stay healthy."
        }
        val missing = compPlan.items.flatMap { (champ, items) ->
            items.filter { item -> !state.itemsOwned.contains(item) }
        }
        val top = missing.firstOrNull()
        return if (top != null) {
            "Prioritize building $top next for power spike."
        } else {
            "Items set: position core carries for fights."
        }
    }

    private fun tierScore(tier: String): Int = when (tier.uppercase()) {
        "S" -> 4
        "A+" -> 3
        "A" -> 2
        "A-" -> 1
        "B" -> 0
        else -> -1
    }
}
