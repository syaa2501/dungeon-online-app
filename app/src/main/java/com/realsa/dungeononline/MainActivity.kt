package com.realsa.dungeononline

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.audio.GameSoundCue
import com.realsa.dungeononline.audio.GameSoundEngine
import com.realsa.dungeononline.data.local.LocalAiConfigStore
import com.realsa.dungeononline.data.local.LocalSessionStore
import com.realsa.dungeononline.data.local.MultiplayerRoomStore
import com.realsa.dungeononline.data.local.PlayerAuthStore
import com.realsa.dungeononline.domain.dm.FreeTierQuotaGuard
import com.realsa.dungeononline.domain.dm.HybridGeminiDmAdapter
import com.realsa.dungeononline.domain.dm.LocalMockDmAdapter
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.CheckOutcome
import com.realsa.dungeononline.domain.rules.DiceRollRequest
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.PillarAttribute
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignCatalog
import com.realsa.dungeononline.domain.session.HeroRole
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.PlayMode
import com.realsa.dungeononline.domain.session.RoomManager
import com.realsa.dungeononline.domain.session.RoomMember
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import com.realsa.dungeononline.ui.ArenaPlayTab
import com.realsa.dungeononline.ui.CampaignBoardTab
import com.realsa.dungeononline.ui.CharacterDiceTab
import com.realsa.dungeononline.ui.DiceOverlayCard
import com.realsa.dungeononline.ui.DiceOverlayData
import com.realsa.dungeononline.ui.LoginScreen
import com.realsa.dungeononline.ui.RoomLobbyTab
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var soundEngine: GameSoundEngine? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val diceRoller = DiceRoller()
        val rulesEngine = RulesEngine(diceRoller = diceRoller)
        val localDm = LocalMockDmAdapter(rulesEngine = rulesEngine)
        val aiConfigStore = LocalAiConfigStore(applicationContext)
        val quotaGuard = FreeTierQuotaGuard()
        val hybridDm = HybridGeminiDmAdapter(localDm, aiConfigStore, quotaGuard, isOnlineProvider = { true })
        val sessionStore = LocalSessionStore(applicationContext)
        val authStore = PlayerAuthStore(applicationContext)
        val roomStore = MultiplayerRoomStore(applicationContext)
        val audio = GameSoundEngine(applicationContext).also { soundEngine = it }
        val scheme = darkColorScheme(primary = Color(0xFFD4AF37), background = Color(0xFF0D0F14), surface = Color(0xFF161922))
        setContent {
            MaterialTheme(colorScheme = scheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0D0F14)) {
                    DungeonOnlineApp(rulesEngine, diceRoller, hybridDm, aiConfigStore, quotaGuard, sessionStore, authStore, roomStore, audio)
                }
            }
        }
    }

    override fun onDestroy() {
        soundEngine?.release()
        super.onDestroy()
    }
}

@Composable
fun DungeonOnlineApp(
    rulesEngine: RulesEngine,
    diceRoller: DiceRoller,
    dmAdapter: HybridGeminiDmAdapter,
    aiConfigStore: LocalAiConfigStore,
    quotaGuard: FreeTierQuotaGuard,
    sessionStore: LocalSessionStore,
    authStore: PlayerAuthStore,
    roomStore: MultiplayerRoomStore,
    soundEngine: GameSoundEngine
) {
    val context = LocalContext.current
    var activeAccount by remember { mutableStateOf(authStore.getActiveAccount()) }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isMuted by remember { mutableStateOf(soundEngine.isMuted()) }

    val initialRole = activeAccount?.role ?: HeroRole.KSATRIA
    var selectedRole by remember { mutableStateOf(initialRole) }
    var playMode by remember { mutableStateOf(activeAccount?.playMode ?: PlayMode.SINGLE_PLAYER) }
    var name by remember { mutableStateOf(activeAccount?.username ?: "Rendi") }
    var fisik by remember { mutableIntStateOf(initialRole.baseAttributes.fisik) }
    var akal by remember { mutableIntStateOf(initialRole.baseAttributes.akal) }
    var karisma by remember { mutableIntStateOf(initialRole.baseAttributes.karisma) }
    val attrs = CharacterAttributes(fisik, akal, karisma)
    val isValid = listOf(fisik, akal, karisma).sorted() == listOf(0, 1, 2)
    val maxStamina = 10 + (fisik.coerceIn(-1, 5) * 2)

    var session by remember {
        mutableStateOf(
            CampaignCatalog.startScenario(
                CampaignCatalog.allScenarios.first(),
                SessionCharacter(activeAccount?.playerId ?: "c-1", name, attrs, maxStamina, maxStamina, inventory = initialRole.starterGear())
            )
        )
    }

    var activeTab by remember { mutableIntStateOf(if (playMode == PlayMode.MULTIPLAYER_ROOM) 3 else 0) }
    var activeRoom by remember { mutableStateOf(roomStore.loadActiveRoom()) }
    var roomNameInput by remember { mutableStateOf("Party Reruntuhan") }
    var joinCodeInput by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }
    var supabaseUrlInput by remember { mutableStateOf(roomStore.getSupabaseUrl()) }
    var supabaseKeyInput by remember { mutableStateOf(roomStore.getSupabaseAnonKey()) }

    if (activeAccount == null) {
        LoginScreen(
            errorMessage = loginError,
            onLoginSubmit = { userInput, pinInput, chosenRole, chosenMode ->
                val result = authStore.loginOrRegister(userInput, pinInput, chosenRole, chosenMode)
                result.onSuccess { acc ->
                    soundEngine.play(GameSoundCue.SCENE_ADVANCE)
                    loginError = null; activeAccount = acc; selectedRole = acc.role; playMode = acc.playMode; name = acc.username
                    fisik = acc.role.baseAttributes.fisik; akal = acc.role.baseAttributes.akal; karisma = acc.role.baseAttributes.karisma
                    val st = acc.role.maxStamina()
                    session = CampaignCatalog.startScenario(CampaignCatalog.allScenarios.first(), SessionCharacter(acc.playerId, acc.username, acc.role.baseAttributes, st, st, inventory = acc.role.starterGear()))
                    activeTab = if (acc.playMode == PlayMode.MULTIPLAYER_ROOM) 3 else 0
                }.onFailure { err ->
                    soundEngine.play(GameSoundCue.CHECK_FAILURE)
                    loginError = err.message ?: "Gagal masuk."
                }
            }
        )
        return
    }

    val scope = rememberCoroutineScope()
    var providerMode by remember { mutableStateOf(aiConfigStore.getProviderMode()) }
    var apiKeyInput by remember { mutableStateOf(aiConfigStore.getApiKey()) }
    var remainingQuota by remember { mutableIntStateOf(quotaGuard.remainingToday()) }
    var isBusy by remember { mutableStateOf(false) }
    var actionText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("${playMode.label} — ${selectedRole.title}") }
    var diceOverlay by remember { mutableStateOf<DiceOverlayData?>(null) }
    var customBackdrop by remember { mutableStateOf<ImageBitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val loadedBmp = withContext(Dispatchers.IO) {
                    runCatching {
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap() }
                    }.getOrNull()
                }
                if (loadedBmp != null) { customBackdrop = loadedBmp; soundEngine.play(GameSoundCue.CLICK); statusText = "Foto latar diterapkan." }
            }
        }
    }

    val currentChar = session.character.copy(
        name = name.ifBlank { "Petualang" },
        attributes = attrs,
        maxStamina = maxStamina,
        currentStamina = session.character.currentStamina.coerceIn(0, maxStamina)
    )

    val applyRolePreset: (HeroRole) -> Unit = { newRole ->
        soundEngine.play(GameSoundCue.CLICK)
        selectedRole = newRole
        fisik = newRole.baseAttributes.fisik; akal = newRole.baseAttributes.akal; karisma = newRole.baseAttributes.karisma
        val newMax = newRole.maxStamina()
        session = session.copy(character = currentChar.copy(attributes = newRole.baseAttributes, maxStamina = newMax, currentStamina = newMax, inventory = newRole.starterGear()))
        authStore.updateRoleAndMode(newRole, playMode)
        statusText = "Role ${newRole.title} aktif."
    }

    val loadSavedSession: () -> Unit = {
        val loaded = sessionStore.loadSession()
        if (loaded != null) {
            soundEngine.play(GameSoundCue.SCENE_ADVANCE)
            session = loaded.copy(isPaused = false); name = loaded.character.name
            fisik = loaded.character.attributes.fisik; akal = loaded.character.attributes.akal; karisma = loaded.character.attributes.karisma
            statusText = "Sesi dimuat."
        } else { soundEngine.play(GameSoundCue.CHECK_FAILURE); statusText = "Belum ada sesi tersimpan." }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(containerColor = Color(0xFF0D0F14)) { pad ->
            Column(modifier = Modifier.fillMaxSize().padding(pad)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    val roomBadge = activeRoom?.let { " • Room ${it.roomCode}" } ?: ""
                    Text("${activeAccount!!.username}$roomBadge", color = Color(0xFFD4AF37), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { val m = !isMuted; isMuted = m; soundEngine.setMuted(m); if (!m) soundEngine.play(GameSoundCue.CLICK) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) { Text(if (isMuted) "Suara: OFF" else "Suara: ON", fontSize = 10.sp) }
                        OutlinedButton(
                            onClick = { soundEngine.play(GameSoundCue.CLICK); authStore.logout(); activeAccount = null },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) { Text("Keluar", fontSize = 10.sp) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val tabs = listOf("Arena", "Pahlawan", "Kampanye", "Room")
                    val goldBtn = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color(0xFF14110A))
                    val compactPad = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    tabs.forEachIndexed { index, label ->
                        if (activeTab == index) {
                            Button({ soundEngine.play(GameSoundCue.CLICK); activeTab = index }, Modifier.weight(1f), colors = goldBtn, contentPadding = compactPad) { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        } else {
                            OutlinedButton({ soundEngine.play(GameSoundCue.CLICK); activeTab = index }, Modifier.weight(1f), contentPadding = compactPad) { Text(label, fontSize = 11.sp) }
                        }
                    }
                }
                Text("Lv.${currentChar.level} (${currentChar.xp}/${currentChar.xpToNextLevel()} XP) | Emas: ${currentChar.gold} | $statusText", color = Color(0xFF9E988C), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 16.dp))

                when (activeTab) {
                    0 -> ArenaPlayTab(
                        session = session, character = currentChar, customBackdrop = customBackdrop, actionText = actionText,
                        onActionTextChange = { actionText = it },
                        onSubmitAction = { input ->
                            if (!isBusy) {
                                isBusy = true; statusText = "Memproses giliran..."; actionText = ""
                                scope.launch {
                                    val res = withContext(Dispatchers.IO) { dmAdapter.processFreeformAction(session.copy(character = currentChar), input) }
                                    session = res.updatedState; remainingQuota = quotaGuard.remainingToday(); isBusy = false
                                    statusText = when {
                                        res.needsClarification -> "DM meminta klarifikasi."
                                        dmAdapter.lastFallbackReason != null -> dmAdapter.lastFallbackReason!!
                                        else -> "Narasi AI (Gemini) aktif."
                                    }
                                    val ev = res.checkEvaluation
                                    if (ev != null) {
                                        val cue = when (ev.outcome) {
                                            CheckOutcome.CRITICAL_SUCCESS -> GameSoundCue.CHECK_CRITICAL
                                            CheckOutcome.SUCCESS -> GameSoundCue.CHECK_SUCCESS
                                            CheckOutcome.CRITICAL_FAILURE, CheckOutcome.FAILURE -> GameSoundCue.CHECK_FAILURE
                                        }
                                        soundEngine.play(cue)
                                        val pillarName = when (res.checkedAttribute) {
                                            PillarAttribute.FISIK -> "Fisik"; PillarAttribute.AKAL -> "Akal"
                                            PillarAttribute.KARISMA -> "Karisma"; null -> "Tiga Pilar"
                                        }
                                        diceOverlay = DiceOverlayData("Cek $pillarName", "Target: ${res.checkedDifficulty?.label ?: "Standar"}", ev.rollEvent, ev.effectiveModifier, ev.outcome, res.checkedDifficulty, res.checkedAttribute)
                                    } else soundEngine.play(GameSoundCue.CLICK)
                                }
                            }
                        },
                        onAdvanceScene = { soundEngine.play(GameSoundCue.SCENE_ADVANCE); session = dmAdapter.advanceScene(session.copy(character = currentChar)); statusText = "Babak ${session.chapterIndex + 1}: ${session.sceneTitle}." },
                        onPickBackdropPhoto = { soundEngine.play(GameSoundCue.CLICK); photoPicker.launch("image/*") },
                        onClearBackdropPhoto = { soundEngine.play(GameSoundCue.CLICK); customBackdrop = null; statusText = "Kembali ke latar ilustrasi." },
                        onSave = { val ok = sessionStore.saveSession(session.copy(character = currentChar, isPaused = true)); soundEngine.play(if (ok) GameSoundCue.CLICK else GameSoundCue.CHECK_FAILURE); statusText = if (ok) "Sesi tersimpan." else "Gagal simpan." },
                        onLoad = loadSavedSession,
                        onToggleCondition = { cond ->
                            soundEngine.play(GameSoundCue.CLICK)
                            val updated = if (cond in currentChar.conditions) currentChar.conditions - cond else currentChar.conditions + cond
                            session = session.copy(character = currentChar.copy(conditions = updated))
                        }
                    )
                    1 -> CharacterDiceTab(
                        character = currentChar, selectedRole = selectedRole, name = name, fisik = fisik, akal = akal, karisma = karisma,
                        maxStamina = maxStamina, isValidAllocation = isValid, providerMode = providerMode, apiKeyInput = apiKeyInput, remainingQuotaToday = remainingQuota,
                        onSelectRole = applyRolePreset,
                        onProviderModeChange = { soundEngine.play(GameSoundCue.CLICK); providerMode = it; aiConfigStore.setProviderMode(it); statusText = "Mode DM: ${it.name}" },
                        onApiKeyInputChange = { apiKeyInput = it },
                        onSaveAiConfig = { soundEngine.play(GameSoundCue.CLICK); aiConfigStore.setApiKey(apiKeyInput); statusText = "Kunci API disimpan lokal." },
                        onClearApiKey = { soundEngine.play(GameSoundCue.CLICK); apiKeyInput = ""; aiConfigStore.clearApiKey(); statusText = "Kunci API dihapus." },
                        onNameChange = { name = it }, onFisikChange = { fisik = it }, onAkalChange = { akal = it }, onKarismaChange = { karisma = it },
                        onUseOrEquipItem = { itemId -> soundEngine.play(GameSoundCue.CLICK); session = dmAdapter.useItem(session.copy(character = currentChar), itemId); statusText = "Perlengkapan diperbarui." },
                        onManualRoll = { die, cnt, mod, mode, dc ->
                            val ev = diceRoller.roll(DiceRollRequest(session.sessionId, currentChar.id, die, cnt, mod, mode, "Lemparan manual"))
                            val outcome = if (die == DieType.D20 && cnt == 1) rulesEngine.classifyD20Outcome(ev.selectedResults.first(), ev.total, dc.dc) else null
                            val cue = when (outcome) {
                                CheckOutcome.CRITICAL_SUCCESS -> GameSoundCue.CHECK_CRITICAL
                                CheckOutcome.SUCCESS -> GameSoundCue.CHECK_SUCCESS
                                CheckOutcome.CRITICAL_FAILURE, CheckOutcome.FAILURE -> GameSoundCue.CHECK_FAILURE
                                null -> GameSoundCue.DICE_ROLL
                            }
                            soundEngine.play(cue)
                            val verdict = outcome?.let { " -> ${it.label}" } ?: ""
                            val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.DICE_AUDIT, currentChar.name, "[${ev.expression}] ${ev.individualResults} -> Total ${ev.total}$verdict", System.currentTimeMillis())
                            session = session.copy(logs = session.logs + entry)
                            diceOverlay = DiceOverlayData("Dadu ${die.label} (${mode.name})", if (outcome != null) "Target: ${dc.label}" else "Lemparan Teraudit Manual", ev, mod, outcome, if (outcome != null) dc else null, null)
                        }
                    )
                    2 -> CampaignBoardTab(
                        activeSession = session,
                        onContinueActive = { soundEngine.play(GameSoundCue.CLICK); activeTab = 0 },
                        onLoadSaved = { loadSavedSession(); activeTab = 0 },
                        onSelectScenario = { scenario -> soundEngine.play(GameSoundCue.SCENE_ADVANCE); session = CampaignCatalog.startScenario(scenario, currentChar); statusText = "Skenario: ${scenario.title}"; activeTab = 0 }
                    )
                    else -> RoomLobbyTab(
                        activeRoom = activeRoom,
                        currentPlayerId = activeAccount!!.playerId,
                        roomNameInput = roomNameInput,
                        joinCodeInput = joinCodeInput,
                        chatInput = chatInput,
                        supabaseUrlInput = supabaseUrlInput,
                        supabaseKeyInput = supabaseKeyInput,
                        onRoomNameChange = { roomNameInput = it },
                        onJoinCodeChange = { joinCodeInput = it },
                        onChatInputChange = { chatInput = it },
                        onSupabaseUrlChange = { supabaseUrlInput = it },
                        onSupabaseKeyChange = { supabaseKeyInput = it },
                        onCreateRoom = {
                            soundEngine.play(GameSoundCue.SCENE_ADVANCE)
                            val host = RoomMember(activeAccount!!.playerId, currentChar.name, selectedRole, currentChar.level, currentChar.currentStamina, currentChar.maxStamina, isHost = true, isReady = true)
                            val created = RoomManager.createRoom(host, roomNameInput, session.campaignTitle)
                            activeRoom = created; roomStore.saveActiveRoom(created); playMode = PlayMode.MULTIPLAYER_ROOM
                            statusText = "Room ${created.roomCode} dibuat."
                        },
                        onJoinRoom = {
                            val found = roomStore.loadRoomByCode(joinCodeInput)
                            if (found != null) {
                                soundEngine.play(GameSoundCue.SCENE_ADVANCE)
                                val member = RoomMember(activeAccount!!.playerId, currentChar.name, selectedRole, currentChar.level, currentChar.currentStamina, currentChar.maxStamina, isHost = false, isReady = true)
                                val joined = RoomManager.joinOrUpdateMember(found, member)
                                activeRoom = joined; roomStore.saveActiveRoom(joined); playMode = PlayMode.MULTIPLAYER_ROOM
                                statusText = "Bergabung ke Room ${joined.roomCode}."
                            } else {
                                soundEngine.play(GameSoundCue.CHECK_FAILURE)
                                statusText = "Kode room '${joinCodeInput.trim()}' tidak ditemukan di perangkat."
                            }
                        },
                        onAddCompanion = {
                            activeRoom?.let { r ->
                                soundEngine.play(GameSoundCue.CLICK)
                                val updated = RoomManager.addCompanion(r)
                                activeRoom = updated; roomStore.saveActiveRoom(updated)
                                statusText = "Anggota party (${updated.members.size}/4)."
                            }
                        },
                        onToggleReady = {
                            activeRoom?.let { r ->
                                soundEngine.play(GameSoundCue.CLICK)
                                val updated = RoomManager.toggleReady(r, activeAccount!!.playerId)
                                activeRoom = updated; roomStore.saveActiveRoom(updated)
                            }
                        },
                        onStartPartyAdventure = {
                            activeRoom?.let { r ->
                                soundEngine.play(GameSoundCue.SCENE_ADVANCE)
                                val started = r.copy(isStarted = true)
                                activeRoom = started; roomStore.saveActiveRoom(started)
                                val roster = started.members.joinToString(", ") { "${it.name} (${it.role.title})" }
                                val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.SYSTEM, "Room ${started.roomCode}", "Ekspedisi mabar dimulai! Party: $roster", System.currentTimeMillis())
                                session = session.copy(logs = session.logs + entry)
                                statusText = "Mabar aktif (${started.roomCode})"
                                activeTab = 0
                            }
                        },
                        onSendChat = {
                            activeRoom?.let { r ->
                                if (chatInput.isNotBlank()) {
                                    soundEngine.play(GameSoundCue.CLICK)
                                    val updated = RoomManager.postMessage(r, currentChar.name, chatInput)
                                    activeRoom = updated; roomStore.saveActiveRoom(updated)
                                    val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.SYSTEM, "Party [${currentChar.name}]", chatInput.trim(), System.currentTimeMillis())
                                    session = session.copy(logs = session.logs + entry)
                                    chatInput = ""
                                }
                            }
                        },
                        onSaveCloudConfig = {
                            soundEngine.play(GameSoundCue.CLICK)
                            roomStore.saveCloudConfig(supabaseUrlInput, supabaseKeyInput)
                            statusText = "Konfigurasi server tersimpan lokal."
                        },
                        onSyncCloudRoom = {
                            activeRoom?.let { r ->
                                scope.launch {
                                    val msg = withContext(Dispatchers.IO) { roomStore.syncRoomToCloud(r) }
                                    soundEngine.play(GameSoundCue.CLICK)
                                    statusText = msg
                                }
                            }
                        },
                        onLeaveRoom = {
                            soundEngine.play(GameSoundCue.CLICK)
                            roomStore.clearActiveRoom(); activeRoom = null
                            statusText = "Keluar dari Room."
                        }
                    )
                }
            }
        }
        diceOverlay?.let { overlay -> DiceOverlayCard(data = overlay, onDismiss = { soundEngine.play(GameSoundCue.CLICK); diceOverlay = null }) }
    }
}
