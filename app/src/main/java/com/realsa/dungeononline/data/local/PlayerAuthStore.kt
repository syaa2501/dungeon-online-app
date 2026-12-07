package com.realsa.dungeononline.data.local

import android.content.Context
import com.realsa.dungeononline.domain.session.HeroRole
import com.realsa.dungeononline.domain.session.PlayMode
import java.util.UUID

data class PlayerAccount(
    val playerId: String,
    val username: String,
    val role: HeroRole,
    val playMode: PlayMode
)

class PlayerAuthStore(context: Context) {
    private val prefs = context.getSharedPreferences("dungeon_online_auth", Context.MODE_PRIVATE)

    fun getActiveAccount(): PlayerAccount? {
        val activeUser = prefs.getString("active_username", null) ?: return null
        val id = prefs.getString("user_id_$activeUser", null) ?: return null
        val role = runCatching {
            HeroRole.valueOf(prefs.getString("user_role_$activeUser", HeroRole.KSATRIA.name).orEmpty())
        }.getOrDefault(HeroRole.KSATRIA)
        val mode = runCatching {
            PlayMode.valueOf(prefs.getString("active_play_mode", PlayMode.SINGLE_PLAYER.name).orEmpty())
        }.getOrDefault(PlayMode.SINGLE_PLAYER)
        return PlayerAccount(id, activeUser, role, mode)
    }

    fun loginOrRegister(
        rawUsername: String,
        rawPin: String,
        role: HeroRole,
        playMode: PlayMode
    ): Result<PlayerAccount> {
        val user = rawUsername.trim()
        val pin = rawPin.trim()
        if (user.length < 3) return Result.failure(IllegalArgumentException("Nama pemain minimal 3 karakter."))
        if (pin.length < 4) return Result.failure(IllegalArgumentException("PIN minimal 4 karakter."))

        val existingPin = prefs.getString("user_pin_$user", null)
        if (existingPin != null && existingPin != pin) {
            return Result.failure(IllegalArgumentException("PIN salah untuk akun '$user'."))
        }
        val playerId = prefs.getString("user_id_$user", null)
            ?: "PLY-${UUID.randomUUID().toString().take(4).uppercase()}"

        prefs.edit()
            .putString("user_id_$user", playerId)
            .putString("user_pin_$user", pin)
            .putString("user_role_$user", role.name)
            .putString("active_username", user)
            .putString("active_play_mode", playMode.name)
            .apply()

        return Result.success(PlayerAccount(playerId, user, role, playMode))
    }

    fun updateRoleAndMode(role: HeroRole, playMode: PlayMode) {
        val user = prefs.getString("active_username", null) ?: return
        prefs.edit()
            .putString("user_role_$user", role.name)
            .putString("active_play_mode", playMode.name)
            .apply()
    }

    fun logout() {
        prefs.edit().remove("active_username").apply()
    }
}
