package com.example.tftguide.state

import android.content.Context
import com.example.tftguide.data.AssetRepository
import com.example.tftguide.data.Augment
import com.example.tftguide.data.Champion
import com.example.tftguide.engine.SuggestionEngine
import com.example.tftguide.ocr.OcrResult
import com.example.tftguide.util.FuzzyMatch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameStateTracker(
    context: Context,
    private val scope: CoroutineScope
) {
    private val repository = AssetRepository(context)
    private val engine = SuggestionEngine()

    private val champions = mutableListOf<Champion>()
    private val augments = mutableListOf<Augment>()

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _activeComp = MutableStateFlow<CompPlan?>(null)
    val activeComp: StateFlow<CompPlan?> = _activeComp.asStateFlow()

    private val _compPlans = MutableStateFlow<List<CompPlan>>(emptyList())
    val compPlans: StateFlow<List<CompPlan>> = _compPlans.asStateFlow()

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    private val goldRegex = Regex("(\\d+)\\s*g", RegexOption.IGNORE_CASE)
    private val levelRegex = Regex("lvl?\\s*(\\d+)", RegexOption.IGNORE_CASE)
    private val roundRegex = Regex("\\b\\d-\\d\\b")

    init {
        scope.launch {
            champions += repository.loadChampions()
            augments += repository.loadAugments()
            repository.loadTraits() // warm assets
            repository.loadItems()
            val comps = repository.loadCompPlans()
            _compPlans.value = comps
            _activeComp.value = comps.firstOrNull()
            recalcSuggestions()
        }
    }

    fun setActiveComp(plan: CompPlan) {
        _activeComp.value = plan
        recalcSuggestions()
    }

    fun updateFromManual(state: GameState) {
        _gameState.value = state
        recalcSuggestions()
    }

    fun updateFromOcr(result: OcrResult) {
        val current = _gameState.value
        var round = current.round
        var gold = current.gold
        var level = current.level
        val shop = mutableListOf<String>()
        val augmentsFound = mutableListOf<String>()

        for (line in result.lines) {
            roundRegex.find(line)?.let { round = it.value }
            goldRegex.find(line)?.let { match ->
                gold = match.groupValues[1].toIntOrNull() ?: gold
            }
            levelRegex.find(line)?.let { match ->
                level = match.groupValues[1].toIntOrNull() ?: level
            }
            resolveChampion(line)?.let { champ ->
                if (!shop.contains(champ) && shop.size < 5) {
                    shop += champ
                }
            }
            resolveAugment(line)?.let { augment ->
                if (!augmentsFound.contains(augment) && augmentsFound.size < 3) {
                    augmentsFound += augment
                }
            }
        }

        val newState = current.copy(
            round = round,
            gold = gold,
            level = level,
            shop = if (shop.isNotEmpty()) shop else current.shop,
            augmentsOffered = if (augmentsFound.isNotEmpty()) augmentsFound else current.augmentsOffered
        )
        if (newState != current) {
            _gameState.value = newState
            recalcSuggestions()
        }
    }

    private fun recalcSuggestions() {
        val suggestions = engine.generate(_gameState.value, _activeComp.value)
        _suggestions.value = suggestions
    }

    private fun resolveChampion(raw: String): String? {
        if (champions.isEmpty()) return null
        val all = champions.flatMap { listOf(it.name) + it.aliases }
        return FuzzyMatch.bestMatch(raw, all, tolerance = 3)?.let { matched ->
            champions.firstOrNull { it.name.equals(matched, true) || it.aliases.any { alias -> alias.equals(matched, true) } }?.name
        }
    }

    private fun resolveAugment(raw: String): String? {
        if (augments.isEmpty()) return null
        val all = augments.flatMap { listOf(it.name) + it.aliases }
        return FuzzyMatch.bestMatch(raw, all, tolerance = 3)?.let { matched ->
            augments.firstOrNull { it.name.equals(matched, true) || it.aliases.any { alias -> alias.equals(matched, true) } }?.name
        }
    }
}
