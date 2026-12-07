package com.realsa.dungeononline.data.local

import android.content.Context
import com.realsa.dungeononline.domain.dm.DmProviderMode

interface AiConfigProvider {
    fun getProviderMode(): DmProviderMode
    fun getApiKey(): String
    fun getModelName(): String
}

class LocalAiConfigStore(context: Context) : AiConfigProvider {
    private val prefs = context.getSharedPreferences("dungeon_online_ai_config", Context.MODE_PRIVATE)

    override fun getProviderMode(): DmProviderMode {
        val raw = prefs.getString("provider_mode", DmProviderMode.LOCAL_OFFLINE.name)
        return runCatching { DmProviderMode.valueOf(raw ?: "") }.getOrDefault(DmProviderMode.LOCAL_OFFLINE)
    }

    fun setProviderMode(mode: DmProviderMode) {
        prefs.edit().putString("provider_mode", mode.name).apply()
    }

    override fun getApiKey(): String = prefs.getString("gemini_api_key", "")?.trim().orEmpty()

    fun setApiKey(apiKey: String) {
        prefs.edit().putString("gemini_api_key", apiKey.trim()).apply()
    }

    fun clearApiKey() {
        prefs.edit().remove("gemini_api_key").apply()
    }

    override fun getModelName(): String =
        prefs.getString("gemini_model", "gemini-2.5-flash")?.trim().orEmpty().ifBlank { "gemini-2.5-flash" }
}
