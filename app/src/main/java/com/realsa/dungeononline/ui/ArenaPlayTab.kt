package com.realsa.dungeononline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter

@Composable
fun ArenaPlayTab(
    session: CampaignSessionState,
    character: SessionCharacter,
    actionText: String,
    onActionTextChange: (String) -> Unit,
    onSubmitAction: (String) -> Unit,
    onAdvanceScene: () -> Unit,
    onSave: () -> Unit,
    onLoad: () -> Unit,
    onToggleCondition: (ActiveCondition) -> Unit
) {
    val gold = Color(0xFFD4AF37)
    val latestNarration = session.logs.lastOrNull { it.type == LogEntryType.NARRATION }?.message
        ?: "Menunggu tindakanmu..."

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF161922), RoundedCornerShape(12.dp)).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(session.sceneTitle, color = gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(session.sceneLocation, color = Color(0xFFA8A090), style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onSave, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Simpan", fontSize = 12.sp) }
                OutlinedButton(onClick = onLoad, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Muat", fontSize = 12.sp) }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ActiveCondition.entries.forEach { cond ->
                val active = cond in character.conditions
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onToggleCondition(cond) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF5A1D1D) else Color(0xFF1A1E28))
                            .border(2.dp, if (active) Color(0xFFE57373) else Color(0xFF3E4556), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cond.label.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text(cond.label, color = if (active) Color(0xFFE57373) else Color(0xFF9E988C), fontSize = 11.sp)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF12141B), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF282D3A), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text(
                        latestNarration,
                        color = Color(0xFFF2EBDC),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    )
                    session.confirmedFacts.lastOrNull()?.let { fact ->
                        Text("Fakta: $fact", color = gold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                    HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = Color(0xFF282D3A))
                }
                items(session.logs.takeLast(8).reversed()) { log ->
                    Column(Modifier.fillMaxWidth()) {
                        Text("[${log.type.name}] ${log.sender}", color = gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(log.message, color = Color(0xFFC5BEB0), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onSubmitAction("Aku beristirahat sejenak untuk pulih") }) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Color(0xFF1B2420)).border(1.dp, Color(0xFF4CAF50), CircleShape), contentAlignment = Alignment.Center) {
                    Text("+3", color = Color(0xFF81C784), fontWeight = FontWeight.Bold)
                }
                Text("Istirahat", color = Color(0xFFB8B0A0), fontSize = 11.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF231F18)).border(2.dp, gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(character.name.take(2).uppercase(), color = gold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("${character.currentStamina}/${character.maxStamina}", color = Color.White, fontSize = 11.sp)
                    }
                }
                val a = character.attributes
                Text(
                    "${character.name} (F:${fmtAttr(a.fisik)} A:${fmtAttr(a.akal)} K:${fmtAttr(a.karisma)})",
                    color = Color(0xFFF2EBDC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onAdvanceScene() }) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Color(0xFF1D202B)).border(1.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                    Text(">>", color = gold, fontWeight = FontWeight.Bold)
                }
                Text("Babak", color = Color(0xFFB8B0A0), fontSize = 11.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton({ onSubmitAction("Aku memeriksa sekitar dengan teliti") }, Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                Text("Periksa (Akal)", fontSize = 11.sp)
            }
            OutlinedButton({ onSubmitAction("Aku mencoba membujuk dan bernegosiasi") }, Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                Text("Bujuk (Karisma)", fontSize = 11.sp)
            }
            OutlinedButton({ onSubmitAction("Aku mendobrak rintangan dengan paksa") }, Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                Text("Dobrak (Fisik)", fontSize = 11.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = actionText,
                onValueChange = onActionTextChange,
                placeholder = { Text("Apa tindakanmu?") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { onSubmitAction(actionText) },
                colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Aksi", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun fmtAttr(v: Int): String = if (v > 0) "+$v" else "$v"
