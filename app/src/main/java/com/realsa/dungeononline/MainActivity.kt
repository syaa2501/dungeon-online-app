package com.realsa.dungeononline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRollRequest
import com.realsa.dungeononline.domain.rules.DiceRoller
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
                    PhaseTwoScreen(rulesEngine, diceRoller, dmAdapter, sessionStore)
                }
            }
        }
    }
}

@Composable
fun PhaseTwoScreen(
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
                        "Kamu berdiri di depan gerbang reruntuhan. Pilih aksi cepat atau tulis tindakanmu.",
                        System.currentTimeMillis()
                    )
                )
            )
        )
    }
    var actionText by remember { mutableStateOf("") }
    var banner by remember { mutableStateOf("Mode Luring Aktif — Budget $0") }
    val diceList = DieType.entries
    var dieIdx by remember { mutableIntStateOf(diceList.indexOf(DieType.D20).coerceAtLeast(0)) }
    var count by remember { mutableIntStateOf(1) }
    var mod by remember { mutableIntStateOf(0) }
    val modes = RollMode.entries
    var modeIdx by remember { mutableIntStateOf(0) }
    val dcs = DifficultyClass.entries
    var dcIdx by remember { mutableIntStateOf(1) }

    val currentChar = session.character.copy(
        name = name.ifBlank { "Petualang" },
        attributes = attrs,
        maxStamina = maxStamina,
        currentStamina = session.character.currentStamina.coerceIn(0, maxStamina)
    )

    fun submitAction(input: String) {
        val res = dmAdapter.processFreeformAction(session.copy(character = currentChar), input)
        session = res.updatedState
        banner = if (res.needsClarification) "DM meminta klarifikasi." else "Babak diproses DM lokal."
        actionText = ""
    }

    Scaffold { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("DUNGEON ONLINE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(banner, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeTab == 0) {
                        Button({ activeTab = 0 }, Modifier.weight(1f)) { Text("1. Alur Bermain") }
                        OutlinedButton({ activeTab = 1 }, Modifier.weight(1f)) { Text("2. Karakter & Dadu") }
                    } else {
                        OutlinedButton({ activeTab = 0 }, Modifier.weight(1f)) { Text("1. Alur Bermain") }
                        Button({ activeTab = 1 }, Modifier.weight(1f)) { Text("2. Karakter & Dadu") }
                    }
                }
            }

            if (activeTab == 0) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Adegan: ${session.sceneTitle} (${session.sceneLocation})", fontWeight = FontWeight.Bold)
                            Text("${currentChar.name} | Tenaga: ${currentChar.currentStamina}/$maxStamina | F:${if (fisik > 0) "+$fisik" else fisik} A:${if (akal > 0) "+$akal" else akal} K:${if (karisma > 0) "+$karisma" else karisma}")
                            session.confirmedFacts.lastOrNull()?.let {
                                Text("Catatan: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button({
                                    session = dmAdapter.advanceScene(session.copy(character = currentChar))
                                    banner = "Pindah ke ${session.sceneTitle}."
                                }, Modifier.weight(1.3f)) { Text("Babak Berikutnya") }
                                OutlinedButton({
                                    banner = if (sessionStore.saveSession(session.copy(character = currentChar, isPaused = true))) "Tersimpan." else "Gagal."
                                }, Modifier.weight(0.85f)) { Text("Simpan") }
                                OutlinedButton({
                                    val loaded = sessionStore.loadSession()
                                    if (loaded != null) {
                                        session = loaded.copy(isPaused = false)
                                        name = loaded.character.name
                                        fisik = loaded.character.attributes.fisik
                                        akal = loaded.character.attributes.akal
                                        karisma = loaded.character.attributes.karisma
                                        banner = "Sesi dimuat."
                                    } else banner = "Kosong."
                                }, Modifier.weight(0.85f)) { Text("Muat") }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                ActiveCondition.entries.forEach { cond ->
                                    val active = cond in currentChar.conditions
                                    OutlinedButton(
                                        onClick = {
                                            val updated = if (active) currentChar.conditions - cond else currentChar.conditions + cond
                                            session = session.copy(character = currentChar.copy(conditions = updated))
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                    ) {
                                        Text((if (active) "✓" else "") + cond.label, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Aksi Cepat & Tindakan Bebas", fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton({ submitAction("Aku memeriksa sekitar dengan teliti") }, Modifier.weight(1f)) { Text("Periksa") }
                                OutlinedButton({ submitAction("Aku mencoba membujuk dan bernegosiasi") }, Modifier.weight(1f)) { Text("Bujuk") }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton({ submitAction("Aku mendobrak rintangan dengan paksa") }, Modifier.weight(1f)) { Text("Dobrak") }
                                OutlinedButton({ submitAction("Aku beristirahat sejenak untuk pulih") }, Modifier.weight(1f)) { Text("Istirahat") }
                            }
                            OutlinedTextField(
                                value = actionText,
                                onValueChange = { actionText = it },
                                label = { Text("Atau tulis tindakan khusus...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button({ submitAction(actionText) }, Modifier.fillMaxWidth()) { Text("Kirim ke DM") }
                        }
                    }
                }

                item { Text("Log Cerita (${session.logs.size})", fontWeight = FontWeight.SemiBold) }
                items(session.logs.reversed()) { log ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp)) {
                            Text("[${log.type.name}] ${log.sender}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(log.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Atribut Karakter (Tiga Pilar)", fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(name, { name = it }, label = { Text("Nama Karakter") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            StepperRow("Fisik", fisik, true) { fisik = it.coerceIn(-1, 5) }
                            StepperRow("Akal", akal, true) { akal = it.coerceIn(-1, 5) }
                            StepperRow("Karisma", karisma, true) { karisma = it.coerceIn(-1, 5) }
                            OutlinedButton({ fisik = 2; akal = 1; karisma = 0 }, Modifier.fillMaxWidth()) {
                                Text("Reset Alokasi (+2 / +1 / 0)")
                            }
                            Text("Tenaga Maks: $maxStamina | Status: " + if (isValid) "VALID" else "SESUAIKAN (+2/+1/0)")
                        }
                    }
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Dadu Teraudit Manual", fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                OutlinedButton({ dieIdx = if (dieIdx == 0) diceList.lastIndex else dieIdx - 1 }) { Text("<") }
                                Text("Dadu: ${diceList[dieIdx].label}", modifier = Modifier.padding(vertical = 10.dp))
                                OutlinedButton({ dieIdx = (dieIdx + 1) % diceList.size }) { Text(">") }
                            }
                            StepperRow("Jumlah", count, false) { count = it.coerceIn(1, 6) }
                            StepperRow("Modifier", mod, true) { mod = it.coerceIn(-5, 10) }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton({ modeIdx = (modeIdx + 1) % modes.size }, Modifier.weight(1f)) { Text(modes[modeIdx].name) }
                                OutlinedButton({ dcIdx = (dcIdx + 1) % dcs.size }, Modifier.weight(1f)) { Text(dcs[dcIdx].label) }
                            }
                            Button({
                                val selDie = diceList[dieIdx]
                                val ev = diceRoller.roll(DiceRollRequest(session.sessionId, currentChar.id, selDie, count, mod, modes[modeIdx], "Lemparan manual"))
                                val verdict = if (selDie == DieType.D20 && count == 1) " -> ${rulesEngine.classifyD20Outcome(ev.selectedResults.first(), ev.total, dcs[dcIdx].dc).label}" else ""
                                val entry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.DICE_AUDIT, currentChar.name, "[${ev.expression}] ${ev.individualResults} -> Total ${ev.total}$verdict", System.currentTimeMillis())
                                session = session.copy(logs = session.logs + entry)
                                activeTab = 0
                                banner = "Hasil dadu dicatat ke Log Cerita."
                            }, Modifier.fillMaxWidth()) { Text("Lempar Dadu & Lihat Log") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperRow(label: String, value: Int, showPlus: Boolean, onChange: (Int) -> Unit) {
    val formatted = if (showPlus && value > 0) "+$value" else "$value"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        OutlinedButton({ onChange(value - 1) }) { Text("-") }
        Text("$label: $formatted", modifier = Modifier.padding(vertical = 10.dp))
        OutlinedButton({ onChange(value + 1) }) { Text("+") }
    }
}
