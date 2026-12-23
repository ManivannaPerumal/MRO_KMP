package org.example.mro.sharedLogic.feature.home.data.local

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.example.mro.sharedLogic.feature.home.domain.model.HomePageData

class HomeLocalDataSource(private val settings: Settings) {

    companion object {
        private const val KEY_CACHED_HOME_DATA = "cached_home_page_data"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun getCachedHomePageData(): HomePageData? {
        val rawJson = settings.getString(KEY_CACHED_HOME_DATA, "")
        if (rawJson.isBlank()) return null
        return try {
            json.decodeFromString<HomePageData>(rawJson)
        } catch (_: Exception) {
            null
        }
    }

    fun saveHomePageData(data: HomePageData) {
        try {
            val rawJson = json.encodeToString(data)
            settings.set(KEY_CACHED_HOME_DATA, rawJson)
        } catch (_: Exception) {}
    }

    fun clearCache() {
        settings.remove(KEY_CACHED_HOME_DATA)
    }
}
