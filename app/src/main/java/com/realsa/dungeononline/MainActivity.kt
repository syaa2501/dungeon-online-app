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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.DiceRollEvent
import com.realsa.dungeononline.domain.rules.DiceRollRequest
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.PillarAttribute
import com.realsa.dungeononline.domain.rules.RollMode
import com.realsa.dungeononline.domain.rules.RulesEngine

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val diceRoller = DiceRoller()
        val rulesEngine = RulesEngine(diceRoller = diceRoller)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PhaseOnePortraitScreen(
                        rulesEngine = rulesEngine,
                        diceRoller = diceRoller
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhaseOnePortraitScreen(
    rulesEngine: RulesEngine,
    diceRoller: DiceRoller
) {
    var characterName by remember { mutableStateOf("Petualang Baru") }
    var fisik by remember { mutableIntStateOf(2) }
    var akal by remember { mutableIntStateOf(1) }
    var karisma by remember { mutableIntStateOf(0) }

    var selectedDie by remember { mutableStateOf(DieType.D20) }
    var diceCount by remember { mutableIntStateOf(1) }
    var modifierInput by remember { mutableIntStateOf(0) }
    var rollMode by remember { mutableStateOf(RollMode.NORMAL) }
    var targetDc by remember { mutableStateOf(DifficultyClass.STANDAR) }
    var purposeText by remember { mutableStateOf("Memeriksa pintu gerbang") }

    val auditLogs = remember { mutableStateListOf<String>() }

    val attributes = CharacterAttributes(fisik = fisik, akal = akal, karisma = karisma)
    val isValidAllocation = rulesEngine.validateInitialAttributes(attributes)
    val maxStamina = rulesEngine.calculateMaxStamina(fisik.coerceIn(-1, 5))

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
                    text = "DUNGEON ONLINE — FASE 1B",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Prototipe Luring (Budget $0): Tiga Pilar & Dadu Teraudit",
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
                            text = "1. Karakter Tiga Pilar (Alokasi Wajib: +2, +1, 0)",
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
                        PillarStepperRow(
                            label = "Fisik",
                            value = fisik,
                            onChange = { fisik = it }
                        )
                        PillarStepperRow(
                            label = "Akal",
                            value = akal,
                            onChange = { akal = it }
                        )
                        PillarStepperRow(
                            label = "Karisma",
                            value = karisma,
                            onChange = { karisma = it }
                        )
                        Text(
                            text = "Tenaga Maksimal: $maxStamina | Status Alokasi: " +
                                if (isValidAllocation) "VALID (+2/+1/0)" else "SESUAIKAN (+2/+1/0)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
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
                            text = "2. Meja Uji Dadu Teraudit (d4 - d100)",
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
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
                        }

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
                                val cleanPurpose = purposeText.ifBlank { "Lemparan uji" }
                                val event: DiceRollEvent = diceRoller.roll(
                                    DiceRollRequest(
                                        sessionId = "local-proto",
                                        userId = characterName.ifBlank { "pemain-1" },
                                        dieType = selectedDie,
                                        count = diceCount,
                                        modifier = modifierInput,
                                        mode = rollMode,
                                        purpose = cleanPurpose
                                    )
                                )
                                val outcomeSummary = if (selectedDie == DieType.D20 && diceCount == 1) {
                                    val nat = event.selectedResults.first()
                                    val verdict = rulesEngine.classifyD20Outcome(
                                        naturalRoll = nat,
                                        total = event.total,
                                        dc = targetDc.dc
                                    )
                                    " | ${verdict.label} (DC ${targetDc.dc})"
                                } else {
                                    ""
                                }
                                val line = "[${event.expression}] Dadunya: ${event.individualResults} " +
                                    "-> Dipilih: ${event.selectedResults}, Mod: ${event.modifier}, " +
                                    "Total: ${event.total}$outcomeSummary | Tujuan: ${event.purpose}"
                                auditLogs.add(0, line)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lempar Dadu Teraudit")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "3. Log Audit Lemparan (${auditLogs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (auditLogs.isNotEmpty()) {
                        OutlinedButton(onClick = { auditLogs.clear() }) {
                            Text("Bersihkan")
                        }
                    }
                }
            }

            items(auditLogs) { entry ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = entry,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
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
