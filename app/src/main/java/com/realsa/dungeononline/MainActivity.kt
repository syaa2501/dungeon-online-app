package com.realsa.dungeononline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realsa.dungeononline.data.local.LocalSessionStore
import com.realsa.dungeononline.domain.dm.LocalMockDmAdapter
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRollRequest
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.PillarAttribute
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import com.realsa.dungeononline.ui.ArenaPlayTab
import com.realsa.dungeononline.ui.CharacterDiceTab
import com.realsa.dungeononline.ui.DiceOverlayCard
import com.realsa.dungeononline.ui.DiceOverlayData
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val diceRoller = DiceRoller()
        val rulesEngine = RulesEngine(diceRoller = diceRoller)
        val dmAdapter = LocalMockDmAdapter(rulesEngine = rulesEngine)
        val sessionStore = LocalSessionStore(applicationContext)
        val scheme = darkColorScheme(
            primary = Color(0xFFD4AF37),
            background = Color(0xFF0D0F14),
            surface = Color(0xFF161922)
        )
        setContent {
            MaterialTheme(colorScheme = scheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0D0F14)) {
                    DungeonOnlineApp(rulesEngine, diceRoller, dmAdapter, sessionStore)
                }
            }
        }
    }
}

@Composable
fun DungeonOnlineApp(
    rulesEngine: RulesEngine,
    diceRoller: DiceRoller,
    dmAdapter: LocalMockDmAdapter,
    sessionStore: LocalSessionStore
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("Rendi") }
    var fisik by remember { mutableIntStateOf(2) }
    var akal by remember { mutableIntStateOf(1) }
    var karisma by remember { mutableIntStateOf(0) }
    val attrs = CharacterAttributes(fisik, akal, karisma)
    val isValid = listOf(fisik, akal, karisma).sorted() == listOf(0, 1, 2)
    val maxStamina = 10 + (fisik.coerceIn(-1, 5) * 2)

    var session by remember {
        mutableStateOf(
            CampaignSessionState(
                sessionId = "local-1",
                campaignTitle = "Ekspedisi Luring ($0)",
                sceneTitle = "Gerbang Reruntuhan",
                sceneLocation = "Pelataran Utara",
                character = SessionCharacter("c-1", name, attrs, maxStamina, maxStamina),
                confirmedFacts = listOf("Gerbang batu tertutup rapat."),
                logs = listOf(
                    SessionLogEntry(
                        UUID.randomUUID().toString(),
                        LogEntryType.NARRATION,
                        "DM (Lokal)",
                        "Kamu berdiri di depan gerbang reruntuhan. Pilih aksi Tiga Pilar atau tulis tindakanmu.",
                        System.currentTimeMillis()
                    )
                )
            )
        )
    }
    var actionText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Luring ($0) — Aturan Tiga Pilar") }
    var diceOverlay by remember { mutableStateOf<DiceOverlayData?>(null) }

    val currentChar = session.character.copy(
        name = name.ifBlank { "Petualang" },
        attributes = attrs,
        maxStamina = maxStamina,
        currentStamina = session.character.currentStamina.coerceIn(0, maxStamina)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(containerColor = Color(0xFF0D0F14)) { pad ->
            Column(modifier = Modifier.fillMaxSize().padding(pad)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val goldBtn = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color(0xFF14110A))
                    if (activeTab == 0) {
                        Button({ activeTab = 0 }, Modifier.weight(1f), colors = goldBtn) { Text("Arena Bermain", fontWeight = FontWeight.Bold) }
                        OutlinedButton({ activeTab = 1 }, Modifier.weight(1f)) { Text("Pahlawan & Dadu") }
                    } else {
                        OutlinedButton({ activeTab = 0 }, Modifier.weight(1f)) { Text("Arena Bermain") }
                        Button({ activeTab = 1 }, Modifier.weight(1f), colors = goldBtn) { Text("Pahlawan & Dadu", fontWeight = FontWeight.Bold) }
                    }
                }
                Text(statusText, color = Color(0xFF9E988C), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 16.dp))

                if (activeTab == 0) {
                    ArenaPlayTab(
                        session = session,
                        character = currentChar,
                        actionText = actionText,
                        onActionTextChange = { actionText = it },
                        onSubmitAction = { input ->
                            val res = dmAdapter.processFreeformAction(session.copy(character = currentChar), input)
                            session = res.updatedState
                            statusText = if (res.needsClarification) "DM meminta klarifikasi." else "Babak diproses DM lokal."
                            actionText = ""
                            res.checkEvaluation?.let { ev ->
                                val pillarName = when (res.checkedAttribute) {
                                    PillarAttribute.FISIK -> "Fisik"
                                    PillarAttribute.AKAL -> "Akal"
                                    PillarAttribute.KARISMA -> "Karisma"
                                    null -> "Tiga Pilar"
                                }
                                val dcLabel = res.checkedDifficulty?.label ?: "Standar"
                                diceOverlay = DiceOverlayData(
                                    title = "Cek $pillarName",
                                    subtitle = "Target: $dcLabel",
                                    rollEvent = ev.rollEvent,
                                    effectiveModifier = ev.effectiveModifier,
                                    outcome = ev.outcome,
                                    difficulty = res.checkedDifficulty,
                                    attribute = res.checkedAttribute
                                )
                            }
                        },
                        onAdvanceScene = {
                            session = dmAdapter.advanceScene(session.copy(character = currentChar))
                            statusText = "Berpindah ke ${session.sceneTitle}."
                        },
                        onSave = {
                            statusText = if (sessionStore.saveSession(session.copy(character = currentChar, isPaused = true))) "Sesi tersimpan lokal." else "Gagal simpan."
                        },
                        onLoad = {
                            val loaded = sessionStore.loadSession()
                            if (loaded != null) {
                                session = loaded.copy(isPaused = false)
                                name = loaded.character.name
                                fisik = loaded.character.attributes.fisik
                                akal = loaded.character.attributes.akal
                                karisma = loaded.character.attributes.karisma
                                statusText = "Sesi lokal dimuat."
                            } else statusText = "Belum ada sesi tersimpan."
                        },
                        onToggleCondition = { cond ->
                            val updated = if (cond in currentChar.conditions) currentChar.conditions - cond else currentChar.conditions + cond
                            session = session.copy(character = currentChar.copy(conditions = updated))
                        }
                    )
                } else {
                    CharacterDiceTab(
                        name = name,
                        fisik = fisik,
                        akal = akal,
                        karisma = karisma,
                        maxStamina = maxStamina,
                        isValidAllocation = isValid,
                        onNameChange = { name = it },
                        onFisikChange = { fisik = it },
                        onAkalChange = { akal = it },
                        onKarismaChange = { karisma = it },
                        onResetAttributes = { fisik = 2; akal = 1; karisma = 0 },
                        onManualRoll = { die, cnt, mod, mode, dc ->
                            val ev = diceRoller.roll(DiceRollRequest(session.sessionId, currentChar.id, die, cnt, mod, mode, "Lemparan manual"))
                            val outcome = if (die == DieType.D20 && cnt == 1) rulesEngine.classifyD20Outcome(ev.selectedResults.first(), ev.total, dc.dc) else null
                            val verdict = outcome?.let { " -> ${it.label}" } ?: ""
                            val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.DICE_AUDIT, currentChar.name, "[${ev.expression}] ${ev.individualResults} -> Total ${ev.total}$verdict", System.currentTimeMillis())
                            session = session.copy(logs = session.logs + entry)
                            diceOverlay = DiceOverlayData(
                                title = "Dadu ${die.label} (${mode.name})",
                                subtitle = if (outcome != null) "Target: ${dc.label}" else "Lemparan Teraudit Manual",
                                rollEvent = ev,
                                effectiveModifier = mod,
                                outcome = outcome,
                                difficulty = if (outcome != null) dc else null,
                                attribute = null
                            )
                        }
                    )
                }
            }
        }
        diceOverlay?.let { overlay ->
            DiceOverlayCard(data = overlay, onDismiss = { diceOverlay = null })
        }
    }
}
