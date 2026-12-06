package com.meepleradar.data.local

import android.content.Context
import com.meepleradar.data.model.BggExpansion
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CachedFavoriteExpansions(
    val expansions: List<BggExpansion> = emptyList(),
    val fetchedBaseIds: Set<Int> = emptySet(),
)

interface FavoriteExpansionsStore {
    fun load(): CachedFavoriteExpansions
    fun save(cache: CachedFavoriteExpansions)
    fun clear()
}

class SharedPreferencesFavoriteExpansionsStore(
    context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : FavoriteExpansionsStore {
    private val preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    override fun load(): CachedFavoriteExpansions {
        val raw = preferences.getString(KEY_CACHE, null) ?: return CachedFavoriteExpansions()
        return try {
            json.decodeFromString<CachedFavoriteExpansions>(raw)
        } catch (_: Exception) {
            CachedFavoriteExpansions()
        }
    }

    override fun save(cache: CachedFavoriteExpansions) {
        preferences.edit()
            .putString(KEY_CACHE, json.encodeToString(cache))
            .apply()
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val PREF_NAME = "meeple_radar_favorite_expansions"
        const val KEY_CACHE = "favorite_expansions_cache"
    }
}
