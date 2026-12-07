package com.realsa.dungeononline.data.local

import android.content.Context
import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.PillarAttribute
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.GearItem
import com.realsa.dungeononline.domain.session.ItemSlot
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import com.realsa.dungeononline.domain.session.defaultStarterGear
import org.json.JSONArray
import org.json.JSONObject

class LocalSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("dungeon_online_local_session", Context.MODE_PRIVATE)

    fun saveSession(state: CampaignSessionState): Boolean = runCatching {
        val savedAt = System.currentTimeMillis()
        val toSave = state.copy(lastSavedAtEpochMs = savedAt)
        val condArr = JSONArray().apply { toSave.character.conditions.forEach { put(it.name) } }
        val invArr = JSONArray().apply {
            toSave.character.inventory.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id); put("name", g.name); put("slot", g.slot.name); put("description", g.description)
                    put("bonusAttribute", g.bonusAttribute?.name ?: ""); put("bonusValue", g.bonusValue)
                    put("staminaRestore", g.staminaRestore); put("equipped", g.equipped)
                })
            }
        }
        val charObj = JSONObject().apply {
            put("id", toSave.character.id); put("name", toSave.character.name)
            put("fisik", toSave.character.attributes.fisik); put("akal", toSave.character.attributes.akal); put("karisma", toSave.character.attributes.karisma)
            put("maxStamina", toSave.character.maxStamina); put("currentStamina", toSave.character.currentStamina)
            put("level", toSave.character.level); put("xp", toSave.character.xp); put("gold", toSave.character.gold)
            put("conditions", condArr); put("inventory", invArr)
        }
        val factsArr = JSONArray().apply { toSave.confirmedFacts.forEach { put(it) } }
        val logsArr = JSONArray().apply {
            toSave.logs.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("type", l.type.name); put("sender", l.sender); put("message", l.message); put("createdAtEpochMs", l.createdAtEpochMs)
                })
            }
        }
        val root = JSONObject().apply {
            put("sessionId", toSave.sessionId); put("campaignTitle", toSave.campaignTitle)
            put("sceneTitle", toSave.sceneTitle); put("sceneLocation", toSave.sceneLocation)
            put("isPaused", toSave.isPaused); put("lastSavedAtEpochMs", savedAt)
            put("character", charObj); put("confirmedFacts", factsArr); put("logs", logsArr)
        }
        prefs.edit().putString("latest_session_json", root.toString()).apply()
        true
    }.getOrDefault(false)

    fun loadSession(): CampaignSessionState? {
        val raw = prefs.getString("latest_session_json", null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val c = root.getJSONObject("character")
            val conds = mutableSetOf<ActiveCondition>()
            val cArr = c.optJSONArray("conditions") ?: JSONArray()
            for (i in 0 until cArr.length()) runCatching { ActiveCondition.valueOf(cArr.optString(i)) }.getOrNull()?.let { conds.add(it) }
            val inv = if (c.has("inventory")) {
                val arr = c.getJSONArray("inventory")
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    val attr = o.optString("bonusAttribute").takeIf { it.isNotBlank() }?.let { runCatching { PillarAttribute.valueOf(it) }.getOrNull() }
                    GearItem(o.getString("id"), o.getString("name"), ItemSlot.valueOf(o.getString("slot")), o.optString("description"), attr, o.optInt("bonusValue", 0), o.optInt("staminaRestore", 0), o.optBoolean("equipped", false))
                }
            } else defaultStarterGear()
            val char = SessionCharacter(
                c.getString("id"), c.getString("name"),
                CharacterAttributes(c.getInt("fisik"), c.getInt("akal"), c.getInt("karisma")),
                c.getInt("maxStamina"), c.getInt("currentStamina"), conds,
                c.optInt("level", 1), c.optInt("xp", 0), c.optInt("gold", 25), inv
            )
            val facts = (0 until (root.optJSONArray("confirmedFacts")?.length() ?: 0)).map { root.getJSONArray("confirmedFacts").optString(it) }
            val lArr = root.optJSONArray("logs") ?: JSONArray()
            val logs = (0 until lArr.length()).map { i ->
                val item = lArr.getJSONObject(i)
                SessionLogEntry(item.getString("id"), runCatching { LogEntryType.valueOf(item.getString("type")) }.getOrDefault(LogEntryType.SYSTEM), item.getString("sender"), item.getString("message"), item.getLong("createdAtEpochMs"))
            }
            CampaignSessionState(root.getString("sessionId"), root.getString("campaignTitle"), root.getString("sceneTitle"), root.getString("sceneLocation"), char, facts, logs, root.optBoolean("isPaused", false), if (root.has("lastSavedAtEpochMs")) root.getLong("lastSavedAtEpochMs") else null)
        }.getOrNull()
    }
}
