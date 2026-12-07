package com.realsa.dungeononline.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.dm.DmProviderMode
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.RollMode
import com.realsa.dungeononline.domain.session.HeroRole
import com.realsa.dungeononline.domain.session.ItemSlot
import com.realsa.dungeononline.domain.session.SessionCharacter

@Composable
fun CharacterDiceTab(
    character: SessionCharacter,
    selectedRole: HeroRole,
    name: String,
    fisik: Int,
    akal: Int,
    karisma: Int,
    maxStamina: Int,
    isValidAllocation: Boolean,
    providerMode: DmProviderMode,
    apiKeyInput: String,
    remainingQuotaToday: Int,
    onSelectRole: (HeroRole) -> Unit,
    onProviderModeChange: (DmProviderMode) -> Unit,
    onApiKeyInputChange: (String) -> Unit,
    onSaveAiConfig: () -> Unit,
    onClearApiKey: () -> Unit,
    onNameChange: (String) -> Unit,
    onFisikChange: (Int) -> Unit,
    onAkalChange: (Int) -> Unit,
    onKarismaChange: (Int) -> Unit,
    onUseOrEquipItem: (String) -> Unit,
    onManualRoll: (DieType, Int, Int, RollMode, DifficultyClass) -> Unit
) {
    val diceList = DieType.entries
    var dieIdx by remember { mutableIntStateOf(diceList.indexOf(DieType.D20).coerceAtLeast(0)) }
    var count by remember { mutableIntStateOf(1) }
    var mod by remember { mutableIntStateOf(0) }
    val modes = RollMode.entries
    var modeIdx by remember { mutableIntStateOf(0) }
    val dcs = DifficultyClass.entries
    var dcIdx by remember { mutableIntStateOf(1) }
    val eff = character.effectiveAttributes()
    val gold = Color(0xFFD4AF37)
    val goldBtn = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A))

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Lembar Pahlawan — ${selectedRole.title} (Lv.${character.level})", fontWeight = FontWeight.Bold, color = gold)
                    Text("XP: ${character.xp}/${character.xpToNextLevel()} | Emas: ${character.gold} | Efektif F:${eff.fisik} A:${eff.akal} K:${eff.karisma}", style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HeroRole.entries.forEach { role ->
                            val pad = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                            if (role == selectedRole) {
                                Button({ onSelectRole(role) }, Modifier.weight(1f), colors = goldBtn, contentPadding = pad) { Text(role.title, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            } else {
                                OutlinedButton({ onSelectRole(role) }, Modifier.weight(1f), contentPadding = pad) { Text(role.title, fontSize = 10.sp) }
                            }
                        }
                    }
                    OutlinedTextField(name, onNameChange, label = { Text("Nama Pahlawan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    AttrStepperRow("Fisik (Dasar)", fisik, true) { onFisikChange(it.coerceIn(-1, 5)) }
                    AttrStepperRow("Akal (Dasar)", akal, true) { onAkalChange(it.coerceIn(-1, 5)) }
                    AttrStepperRow("Karisma (Dasar)", karisma, true) { onKarismaChange(it.coerceIn(-1, 5)) }
                    Text("Tenaga Maks: $maxStamina | " + if (isValidAllocation) "VALID (+2/+1/0)" else "SESUAIKAN ALOKASI", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tas Perlengkapan (${character.inventory.size} item)", fontWeight = FontWeight.Bold, color = gold)
                    character.inventory.forEach { item ->
                        HorizontalDivider(color = Color(0xFF282D3A))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("${item.name} [${item.slot.label}]", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(item.description, style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedButton(onClick = { onUseOrEquipItem(item.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                val btnLabel = when {
                                    item.slot == ItemSlot.KONSUMSI -> "Pakai"
                                    item.equipped -> "Lepas"
                                    else -> "Pasang"
                                }
                                Text(btnLabel, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            AiConfigCard(providerMode, apiKeyInput, remainingQuotaToday, onProviderModeChange, onApiKeyInputChange, onSaveAiConfig, onClearApiKey)
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dadu Teraudit (d4–d100)", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton({ dieIdx = if (dieIdx == 0) diceList.lastIndex else dieIdx - 1 }) { Text("<") }
                        Text("Dadu: ${diceList[dieIdx].label}", modifier = Modifier.padding(vertical = 10.dp))
                        OutlinedButton({ dieIdx = (dieIdx + 1) % diceList.size }) { Text(">") }
                    }
                    AttrStepperRow("Jumlah", count, false) { count = it.coerceIn(1, 6) }
                    AttrStepperRow("Modifier", mod, true) { mod = it.coerceIn(-5, 10) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ modeIdx = (modeIdx + 1) % modes.size }, Modifier.weight(1f)) { Text(modes[modeIdx].name) }
                        OutlinedButton({ dcIdx = (dcIdx + 1) % dcs.size }, Modifier.weight(1f)) { Text(dcs[dcIdx].label) }
                    }
                    Button(onClick = { onManualRoll(diceList[dieIdx], count, mod, modes[modeIdx], dcs[dcIdx]) }, colors = goldBtn, modifier = Modifier.fillMaxWidth()) {
                        Text("Lempar Dadu", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AttrStepperRow(label: String, value: Int, showPlus: Boolean, onChange: (Int) -> Unit) {
    val formatted = if (showPlus && value > 0) "+$value" else "$value"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        OutlinedButton({ onChange(value - 1) }) { Text("-") }
        Text("$label: $formatted", modifier = Modifier.padding(vertical = 10.dp))
        OutlinedButton({ onChange(value + 1) }) { Text("+") }
    }
}
