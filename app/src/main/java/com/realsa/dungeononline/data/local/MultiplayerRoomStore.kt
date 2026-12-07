package com.realsa.dungeononline.data.local

import android.content.Context
import com.realsa.dungeononline.domain.session.MultiplayerRoomState
import com.realsa.dungeononline.domain.session.RoomManager
import java.net.HttpURLConnection
import java.net.URL

class MultiplayerRoomStore(context: Context) {
    private val prefs = context.getSharedPreferences("dungeon_online_rooms", Context.MODE_PRIVATE)

    fun saveActiveRoom(room: MultiplayerRoomState) {
        val serialized = RoomManager.serialize(room)
        prefs.edit()
            .putString("active_room_code", room.roomCode)
            .putString("room_data_${room.roomCode}", serialized)
            .apply()
    }

    fun loadActiveRoom(): MultiplayerRoomState? {
        val code = prefs.getString("active_room_code", null) ?: return null
        return loadRoomByCode(code)
    }

    fun loadRoomByCode(code: String): MultiplayerRoomState? {
        val clean = code.trim().uppercase()
        val raw = prefs.getString("room_data_$clean", null) ?: return null
        return RoomManager.deserialize(raw)
    }

    fun clearActiveRoom() {
        prefs.edit().remove("active_room_code").apply()
    }

    fun getSupabaseUrl(): String = prefs.getString("supabase_url", "")?.trim().orEmpty()
    fun getSupabaseAnonKey(): String = prefs.getString("supabase_anon_key", "")?.trim().orEmpty()

    fun saveCloudConfig(url: String, anonKey: String) {
        prefs.edit()
            .putString("supabase_url", url.trim().removeSuffix("/"))
            .putString("supabase_anon_key", anonKey.trim())
            .apply()
    }

    fun syncRoomToCloud(room: MultiplayerRoomState): String {
        val baseUrl = getSupabaseUrl()
        val key = getSupabaseAnonKey()
        if (baseUrl.isBlank() || key.isBlank()) {
            saveActiveRoom(room)
            return "Tersimpan lokal ($0). Isi URL & Anon Key Supabase jika ingin sync online."
        }
        return runCatching {
            val endpoint = URL("$baseUrl/rest/v1/dungeon_rooms?on_conflict=room_code")
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 7_000
                readTimeout = 7_000
                doOutput = true
                setRequestProperty("apikey", key)
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates")
            }
            val payload = escapeJson(RoomManager.serialize(room))
            val body = """{"room_code":"${escapeJson(room.roomCode)}","payload":"$payload"}"""
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode in 200..299) {
                saveActiveRoom(room)
                "Room ${room.roomCode} tersinkron ke Supabase."
            } else {
                saveActiveRoom(room)
                "Sync cloud HTTP ${conn.responseCode}; tersimpan lokal."
            }
        }.getOrElse {
            saveActiveRoom(room)
            "Offline; room ${room.roomCode} tersimpan lokal ($0)."
        }
    }

    private fun escapeJson(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
}
