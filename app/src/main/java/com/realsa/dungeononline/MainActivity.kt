package com.realsa.dungeononline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realsa.dungeononline.data.local.LocalSessionStore
import com.realsa.dungeononline.domain.dm.LocalMockDmAdapter
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.DiceRollEvent
import com.realsa.dungeononline.domain.rules.DiceRollRequest
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.RollMode
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val diceRoller = DiceRoller()
        val rulesEngine = RulesEngine(diceRoller = diceRoller)
        val dmAdapter = LocalMockDmAdapter(rulesEngine = rulesEngine)
        val sessionStore = LocalSessionStore(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PhaseTwoPortraitScreen(
                        rulesEngine = rulesEngine,
                        diceRoller = diceRoller,
                        dmAdapter = dmAdapter,
                        sessionStore = sessionStore
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhaseTwoPortraitScreen(
    rulesEngine: RulesEngine,
    diceRoller: DiceRoller,
    dmAdapter: LocalMockDmAdapter,
    sessionStore: LocalSessionStore
) {
    var characterName by remember { mutableStateOf("Petualang Baru") }
    var fisik by remember { mutableIntStateOf(2) }
    var akal by remember { mutableIntStateOf(1) }
    var karisma by remember { mutableIntStateOf(0) }

    val attributes = CharacterAttributes(fisik = fisik, akal = akal, karisma = karisma)
    val isValidAllocation = rulesEngine.validateInitialAttributes(attributes)
    val maxStamina = rulesEngine.calculateMaxStamina(fisik.coerceIn(-1, 5))

    var sessionState by remember {
        mutableStateOf(
            CampaignSessionState(
                sessionId = "local-session-1",
                campaignTitle = "Ekspedisi Luring (Budget $0)",
                sceneTitle = "Gerbang Reruntuhan",
                sceneLocation = "Pelataran Utara",
                character = SessionCharacter(
                    id = "char-local-1",
                    name = characterName,
                    attributes = attributes,
                    maxStamina = maxStamina,
                    currentStamina = maxStamina
                ),
                confirmedFacts = listOf("Pintu gerbang tertutup rapat dan berdebu."),
                logs = listOf(
                    SessionLogEntry(
                        id = UUID.randomUUID().toString(),
                        type = LogEntryType.NARRATION,
                        sender = "DM (Lokal)",
                        message = "Kamu berdiri di pelataran gerbang reruntuhan. Ketik tindakan bebasmu lalu tekan Kirim ke DM.",
                        createdAtEpochMs = System.currentTimeMillis()
                    )
                )
            )
        )
    }

    var freeformActionInput by remember { mutableStateOf("Aku memeriksa pintu gerbang sebelum membukanya.") }
    var statusBanner by remember { mutableStateOf("Mode Luring Aktif — Tanpa Biaya & Tanpa Layanan Cloud") }

    var selectedDie by remember { mutableStateOf(DieType.D20) }
    var diceCount by remember { mutableIntStateOf(1) }
    var modifierInput by remember { mutableIntStateOf(0) }
    var rollMode by remember { mutableStateOf(RollMode.NORMAL) }
    var targetDc by remember { mutableStateOf(DifficultyClass.STANDAR) }
    var purposeText by remember { mutableStateOf("Lemparan dadu bebas") }

    val syncedCharacter = sessionState.character.copy(
        name = characterName.ifBlank { "Petualang" },
        attributes = attributes,
        maxStamina = maxStamina,
        currentStamina = sessionState.character.currentStamina.coerceIn(0, maxStamina)
    )

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "DUNGEON ONLINE — FASE 2",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "1. Karakter Tiga Pilar & Save/Resume Lokal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = characterName,
                            onValueChange = { characterName = it },
                            label = { Text("Nama Karakter") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        PillarStepperRow(label = "Fisik", value = fisik, onChange = { fisik = it })
                        PillarStepperRow(label = "Akal", value = akal, onChange = { akal = it })
                        PillarStepperRow(label = "Karisma", value = karisma, onChange = { karisma = it })

                        Text(
                            text = "Tenaga: ${syncedCharacter.currentStamina}/${syncedCharacter.maxStamina} | " +
                                "Alokasi: " + if (isValidAllocation) "VALID (+2/+1/0)" else "SESUAIKAN (+2/+1/0)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val saved = sessionStore.saveSession(
                                        sessionState.copy(character = syncedCharacter, isPaused = true)
                                    )
                                    statusBanner = if (saved) {
                                        "Sesi tersimpan lokal di perangkat."
                                    } else {
                                        "Gagal menyimpan sesi lokal."
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Simpan Sesi")
                            }
                            OutlinedButton(
                                onClick = {
                                    val loaded = sessionStore.loadSession()
                                    if (loaded != null) {
                                        sessionState = loaded.copy(isPaused = false)
                                        characterName = loaded.character.name
                                        fisik = loaded.character.attributes.fisik
                                        akal = loaded.character.attributes.akal
                                        karisma = loaded.character.attributes.karisma
                                        statusBanner = "Sesi lokal berhasil dilanjutkan."
                                    } else {
                                        statusBanner = "Belum ada sesi tersimpan di perangkat."
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Muat Sesi")
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "2. Tindakan Bebas & Respons DM (Luring)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = freeformActionInput,
                            onValueChange = { freeformActionInput = it },
                            label = { Text("Tulis tindakan bebas karaktermu...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val currentState = sessionState.copy(character = syncedCharacter)
                                val result = dmAdapter.processFreeformAction(
                                    state = currentState,
                                    rawPlayerInput = freeformActionInput
                                )
                                sessionState = result.updatedState
                                statusBanner = if (result.needsClarification) {
                                    "DM meminta klarifikasi sebelum melangkah."
                                } else {
                                    "Tindakan diproses oleh RulesEngine & DM lokal."
                                }
                                freeformActionInput = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Kirim ke DM")
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "3. Dadu Teraudit Manual (d4 - d100)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DieType.entries.forEach { die ->
                                FilterChip(
                                    selected = selectedDie == die,
                                    onClick = { selectedDie = die },
                                    label = { Text(die.label) }
                                )
                            }
                        }
                        PillarStepperRow(
                            label = "Jumlah",
                            value = diceCount,
                            onChange = { diceCount = it.coerceIn(1, 6) }
                        )
                        PillarStepperRow(
                            label = "Mod",
                            value = modifierInput,
                            onChange = { modifierInput = it.coerceIn(-5, 10) }
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RollMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = rollMode == mode,
                                    onClick = { rollMode = mode },
                                    label = { Text(mode.name) }
                                )
                            }
                        }
                        if (selectedDie == DieType.D20) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                DifficultyClass.entries.forEach { dcOption ->
                                    FilterChip(
                                        selected = targetDc == dcOption,
                                        onClick = { targetDc = dcOption },
                                        label = { Text(dcOption.label) }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = purposeText,
                            onValueChange = { purposeText = it },
                            label = { Text("Tujuan Lemparan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val event: DiceRollEvent = diceRoller.roll(
                                    DiceRollRequest(
                                        sessionId = sessionState.sessionId,
                                        userId = syncedCharacter.id,
                                        dieType = selectedDie,
                                        count = diceCount,
                                        modifier = modifierInput,
                                        mode = rollMode,
                                        purpose = purposeText.ifBlank { "Lemparan dadu" }
                                    )
                                )
                                val verdictText = if (selectedDie == DieType.D20 && diceCount == 1) {
                                    val verdict = rulesEngine.classifyD20Outcome(
                                        naturalRoll = event.selectedResults.first(),
                                        total = event.total,
                                        dc = targetDc.dc
                                    )
                                    " -> ${verdict.label} (DC ${targetDc.dc})"
                                } else {
                                    ""
                                }
                                val entry = SessionLogEntry(
                                    id = UUID.randomUUID().toString(),
                                    type = LogEntryType.DICE_AUDIT,
                                    sender = syncedCharacter.name,
                                    message = "[${event.expression}] Dadunya: ${event.individualResults}, " +
                                        "Dipilih: ${event.selectedResults}, Mod: ${event.modifier}, " +
                                        "Total: ${event.total}$verdictText (${event.purpose})",
                                    createdAtEpochMs = System.currentTimeMillis()
                                )
                                sessionState = sessionState.copy(logs = sessionState.logs + entry)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lempar Dadu Teraudit")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "4. Log Sesi (${sessionState.logs.size} catatan)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(sessionState.logs.reversed()) { entry ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "[${entry.type.name}] ${entry.sender}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = entry.message,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarStepperRow(
    label: String,
    value: Int,
    onChange: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(onClick = { onChange(value - 1) }) {
            Text("-")
        }
        Text(
            text = "$label: ${if (value > 0) "+$value" else "$value"}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        OutlinedButton(onClick = { onChange(value + 1) }) {
            Text("+")
        }
    }
}
