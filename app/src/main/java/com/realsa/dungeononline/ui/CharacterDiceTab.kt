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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.RollMode

@Composable
fun CharacterDiceTab(
    name: String,
    fisik: Int,
    akal: Int,
    karisma: Int,
    maxStamina: Int,
    isValidAllocation: Boolean,
    onNameChange: (String) -> Unit,
    onFisikChange: (Int) -> Unit,
    onAkalChange: (Int) -> Unit,
    onKarismaChange: (Int) -> Unit,
    onResetAttributes: () -> Unit,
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

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Lembar Pahlawan (Aturan Tiga Pilar)", fontWeight = FontWeight.Bold)
                    OutlinedTextField(name, onNameChange, label = { Text("Nama Pahlawan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    AttrStepperRow("Fisik", fisik, true) { onFisikChange(it.coerceIn(-1, 5)) }
                    AttrStepperRow("Akal", akal, true) { onAkalChange(it.coerceIn(-1, 5)) }
                    AttrStepperRow("Karisma", karisma, true) { onKarismaChange(it.coerceIn(-1, 5)) }
                    OutlinedButton(onResetAttributes, Modifier.fillMaxWidth()) {
                        Text("Reset Alokasi Standar (+2 / +1 / 0)")
                    }
                    Text(
                        "Tenaga Maks: $maxStamina | Status: " + if (isValidAllocation) "VALID (+2/+1/0)" else "SESUAIKAN ALOKASI",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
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
                    Button(
                        onClick = { onManualRoll(diceList[dieIdx], count, mod, modes[modeIdx], dcs[dcIdx]) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color(0xFF14110A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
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
