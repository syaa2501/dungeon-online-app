package com.realsa.dungeononline.data.local

import android.content.Context
import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import org.json.JSONArray
import org.json.JSONObject

class LocalSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("dungeon_online_local_session", Context.MODE_PRIVATE)

    fun saveSession(state: CampaignSessionState): Boolean {
        return runCatching {
            val savedAt = System.currentTimeMillis()
            val toSave = state.copy(lastSavedAtEpochMs = savedAt)
            val root = JSONObject().apply {
                put("sessionId", toSave.sessionId)
                put("campaignTitle", toSave.campaignTitle)
                put("sceneTitle", toSave.sceneTitle)
                put("sceneLocation", toSave.sceneLocation)
                put("isPaused", toSave.isPaused)
                put("lastSavedAtEpochMs", savedAt)

                val charObj = JSONObject().apply {
                    put("id", toSave.character.id)
                    put("name", toSave.character.name)
                    put("fisik", toSave.character.attributes.fisik)
                    put("akal", toSave.character.attributes.akal)
                    put("karisma", toSave.character.attributes.karisma)
                    put("maxStamina", toSave.character.maxStamina)
                    put("currentStamina", toSave.character.currentStamina)
                    val condArr = JSONArray()
                    toSave.character.conditions.forEach { condArr.put(it.name) }
                    put("conditions", condArr)
                }
                put("character", charObj)

                val factsArr = JSONArray()
                toSave.confirmedFacts.forEach { factsArr.put(it) }
                put("confirmedFacts", factsArr)

                val logsArr = JSONArray()
                toSave.logs.forEach { log ->
                    val logObj = JSONObject().apply {
                        put("id", log.id)
                        put("type", log.type.name)
                        put("sender", log.sender)
                        put("message", log.message)
                        put("createdAtEpochMs", log.createdAtEpochMs)
                    }
                    logsArr.put(logObj)
                }
                put("logs", logsArr)
            }
            prefs.edit().putString(KEY_LATEST_SESSION, root.toString()).apply()
            true
        }.getOrDefault(false)
    }

    fun loadSession(): CampaignSessionState? {
        val raw = prefs.getString(KEY_LATEST_SESSION, null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val charObj = root.getJSONObject("character")
            val condSet = mutableSetOf<ActiveCondition>()
            val condArr = charObj.optJSONArray("conditions") ?: JSONArray()
            for (i in 0 until condArr.length()) {
                val condName = condArr.optString(i)
                runCatching { ActiveCondition.valueOf(condName) }.getOrNull()?.let { condSet.add(it) }
            }

            val character = SessionCharacter(
                id = charObj.getString("id"),
                name = charObj.getString("name"),
                attributes = CharacterAttributes(
                    fisik = charObj.getInt("fisik"),
                    akal = charObj.getInt("akal"),
                    karisma = charObj.getInt("karisma")
                ),
                maxStamina = charObj.getInt("maxStamina"),
                currentStamina = charObj.getInt("currentStamina"),
                conditions = condSet
            )

            val facts = mutableListOf<String>()
            val factsArr = root.optJSONArray("confirmedFacts") ?: JSONArray()
            for (i in 0 until factsArr.length()) {
                facts.add(factsArr.optString(i))
            }

            val logs = mutableListOf<SessionLogEntry>()
            val logsArr = root.optJSONArray("logs") ?: JSONArray()
            for (i in 0 until logsArr.length()) {
                val item = logsArr.getJSONObject(i)
                val logType = runCatching { LogEntryType.valueOf(item.getString("type")) }
                    .getOrDefault(LogEntryType.SYSTEM)
                logs.add(
                    SessionLogEntry(
                        id = item.getString("id"),
                        type = logType,
                        sender = item.getString("sender"),
                        message = item.getString("message"),
                        createdAtEpochMs = item.getLong("createdAtEpochMs")
                    )
                )
            }

            CampaignSessionState(
                sessionId = root.getString("sessionId"),
                campaignTitle = root.getString("campaignTitle"),
                sceneTitle = root.getString("sceneTitle"),
                sceneLocation = root.getString("sceneLocation"),
                character = character,
                confirmedFacts = facts,
                logs = logs,
                isPaused = root.optBoolean("isPaused", false),
                lastSavedAtEpochMs = if (root.has("lastSavedAtEpochMs")) root.getLong("lastSavedAtEpochMs") else null
            )
        }.getOrNull()
    }

    companion object {
        private const val KEY_LATEST_SESSION = "latest_session_json"
    }
}
