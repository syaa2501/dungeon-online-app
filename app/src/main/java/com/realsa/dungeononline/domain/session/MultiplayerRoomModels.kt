package com.realsa.dungeononline.domain.session

import java.util.UUID
import kotlin.random.Random

data class RoomMember(
    val playerId: String,
    val name: String,
    val role: HeroRole,
    val level: Int,
    val currentStamina: Int,
    val maxStamina: Int,
    val isHost: Boolean,
    val isReady: Boolean,
    val isBotCompanion: Boolean = false
)

data class RoomMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestampMs: Long
)

data class MultiplayerRoomState(
    val roomCode: String,
    val roomName: String,
    val campaignTitle: String,
    val hostPlayerId: String,
    val isStarted: Boolean,
    val members: List<RoomMember>,
    val messages: List<RoomMessage>
)

object RoomManager {
    private const val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generateRoomCode(random: Random = Random.Default): String {
        val suffix = (1..4).map { CODE_CHARS[random.nextInt(CODE_CHARS.length)] }.joinToString("")
        return "DNG-$suffix"
    }

    fun createRoom(
        host: RoomMember,
        roomName: String,
        campaignTitle: String,
        roomCode: String = generateRoomCode(),
        nowMs: Long = System.currentTimeMillis()
    ): MultiplayerRoomState {
        val cleanName = roomName.trim().ifBlank { "Ekspedisi ${host.name}" }
        val welcome = RoomMessage(UUID.randomUUID().toString(), "Sistem Room", "Room $roomCode dibuat oleh ${host.name}.", nowMs)
        return MultiplayerRoomState(
            roomCode = roomCode.uppercase(),
            roomName = cleanName,
            campaignTitle = campaignTitle,
            hostPlayerId = host.playerId,
            isStarted = false,
            members = listOf(host.copy(isHost = true, isReady = true)),
            messages = listOf(welcome)
        )
    }

    fun joinOrUpdateMember(
        room: MultiplayerRoomState,
        member: RoomMember,
        nowMs: Long = System.currentTimeMillis()
    ): MultiplayerRoomState {
        val existingIdx = room.members.indexOfFirst { it.playerId == member.playerId }
        return if (existingIdx >= 0) {
            val updated = room.members.toMutableList().apply { this[existingIdx] = member }
            room.copy(members = updated)
        } else {
            if (room.members.size >= 4) return room
            val msg = RoomMessage(UUID.randomUUID().toString(), "Sistem Room", "${member.name} (${member.role.title}) bergabung ke party.", nowMs)
            room.copy(members = room.members + member, messages = (room.messages + msg).takeLast(20))
        }
    }

    fun addCompanion(room: MultiplayerRoomState, nowMs: Long = System.currentTimeMillis()): MultiplayerRoomState {
        if (room.members.size >= 4) return room
        val candidates = listOf(
            Triple("BOT-1", "Raka", HeroRole.PENGINTAI),
            Triple("BOT-2", "Sari", HeroRole.UTUSAN),
            Triple("BOT-3", "Bima", HeroRole.CENDEKIAWAN),
            Triple("BOT-4", "Damar", HeroRole.KSATRIA)
        )
        val next = candidates.firstOrNull { cand -> room.members.none { it.playerId == cand.first } } ?: return room
        val st = next.third.maxStamina()
        val bot = RoomMember(next.first, next.second, next.third, 1, st, st, isHost = false, isReady = true, isBotCompanion = true)
        return joinOrUpdateMember(room, bot, nowMs)
    }

    fun toggleReady(room: MultiplayerRoomState, playerId: String): MultiplayerRoomState {
        val updated = room.members.map {
            if (it.playerId == playerId) it.copy(isReady = !it.isReady) else it
        }
        return room.copy(members = updated)
    }

    fun postMessage(
        room: MultiplayerRoomState,
        senderName: String,
        text: String,
        nowMs: Long = System.currentTimeMillis()
    ): MultiplayerRoomState {
        val clean = text.trim()
        if (clean.isBlank()) return room
        val msg = RoomMessage(UUID.randomUUID().toString(), senderName, clean, nowMs)
        return room.copy(messages = (room.messages + msg).takeLast(20))
    }

    fun serialize(room: MultiplayerRoomState): String {
        fun esc(s: String): String = s.replace("%", "%25").replace("|", "%7C").replace("\n", "%0A").replace(";", "%3B")
        val header = listOf(esc(room.roomCode), esc(room.roomName), esc(room.campaignTitle), esc(room.hostPlayerId), room.isStarted.toString()).joinToString("|")
        val membersStr = room.members.joinToString(";") { m ->
            listOf(esc(m.playerId), esc(m.name), m.role.name, m.level.toString(), m.currentStamina.toString(), m.maxStamina.toString(), m.isHost.toString(), m.isReady.toString(), m.isBotCompanion.toString()).joinToString("|")
        }
        val msgsStr = room.messages.joinToString(";") { msg ->
            listOf(esc(msg.id), esc(msg.senderName), esc(msg.text), msg.timestampMs.toString()).joinToString("|")
        }
        return "$header\n$membersStr\n$msgsStr"
    }

    fun deserialize(raw: String): MultiplayerRoomState? = runCatching {
        fun unesc(s: String): String = s.replace("%3B", ";").replace("%0A", "\n").replace("%7C", "|").replace("%25", "%")
        val lines = raw.split("\n")
        if (lines.size < 3) return null
        val h = lines[0].split("|")
        val members = lines[1].split(";").filter { it.isNotBlank() }.map { item ->
            val p = item.split("|")
            RoomMember(unesc(p[0]), unesc(p[1]), HeroRole.valueOf(p[2]), p[3].toInt(), p[4].toInt(), p[5].toInt(), p[6].toBoolean(), p[7].toBoolean(), p[8].toBoolean())
        }
        val messages = lines[2].split(";").filter { it.isNotBlank() }.map { item ->
            val p = item.split("|")
            RoomMessage(unesc(p[0]), unesc(p[1]), unesc(p[2]), p[3].toLong())
        }
        MultiplayerRoomState(unesc(h[0]), unesc(h[1]), unesc(h[2]), unesc(h[3]), h[4].toBoolean(), members, messages)
    }.getOrNull()
}
