package com.example.tftguide.data

import android.content.Context
import com.example.tftguide.state.CompPlan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader

class AssetRepository(private val context: Context) {
    suspend fun loadChampions(): List<Champion> = withContext(Dispatchers.IO) {
        readArray("champions.json").map { obj ->
            Champion(
                name = obj.getString("name"),
                aliases = obj.optJSONArray("aliases")?.toList() ?: emptyList()
            )
        }
    }

    suspend fun loadTraits(): List<Trait> = withContext(Dispatchers.IO) {
        readArray("traits.json").map { obj ->
            Trait(
                name = obj.getString("name"),
                aliases = obj.optJSONArray("aliases")?.toList() ?: emptyList()
            )
        }
    }

    suspend fun loadAugments(): List<Augment> = withContext(Dispatchers.IO) {
        readArray("augments.json").map { obj ->
            Augment(
                name = obj.getString("name"),
                aliases = obj.optJSONArray("aliases")?.toList() ?: emptyList()
            )
        }
    }

    suspend fun loadItems(): List<ItemRecipe> = withContext(Dispatchers.IO) {
        readArray("items.json").map { obj ->
            ItemRecipe(
                name = obj.getString("name"),
                components = obj.optJSONArray("components")?.toList() ?: emptyList()
            )
        }
    }

    suspend fun loadCompPlans(): List<CompPlan> = withContext(Dispatchers.IO) {
        val compsDir = "comps"
        val assetManager = context.assets
        val compFiles = assetManager.list(compsDir)?.toList() ?: emptyList()
        compFiles.mapNotNull { fileName ->
            val json = readJson("$compsDir/$fileName")
            json?.let { obj ->
                CompPlan(
                    comp = obj.getString("comp"),
                    core = obj.getJSONArray("core").mapToSet(),
                    flex = obj.getJSONArray("flex").mapToSet(),
                    items = obj.getJSONObject("items").mapToStringListMap(),
                    augmentTiers = obj.getJSONObject("augment_tiers").mapToStringMap()
                )
            }
        }
    }

    private suspend fun readJson(path: String): JSONObject? = withContext(Dispatchers.IO) {
        runCatching {
            context.assets.open(path).bufferedReader().use(BufferedReader::readText)
        }.mapCatching { JSONObject(it) }.getOrNull()
    }

    private suspend fun readArray(path: String): List<JSONObject> = withContext(Dispatchers.IO) {
        val json = context.assets.open(path).bufferedReader().use(BufferedReader::readText)
        val array = JSONArray(json)
        (0 until array.length()).map { index -> array.getJSONObject(index) }
    }

    private fun JSONArray.toList(): List<String> = (0 until length()).map { getString(it) }

    private fun JSONArray.mapToSet(): Set<String> = (0 until length()).map { getString(it) }.toSet()

    private fun JSONObject.mapToStringListMap(): Map<String, List<String>> {
        val map = mutableMapOf<String, List<String>>()
        val names = keys()
        while (names.hasNext()) {
            val key = names.next()
            val array = getJSONArray(key)
            map[key] = (0 until array.length()).map { array.getString(it) }
        }
        return map
    }

    private fun JSONObject.mapToStringMap(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val names = keys()
        while (names.hasNext()) {
            val key = names.next()
            map[key] = getString(key)
        }
        return map
    }
}
