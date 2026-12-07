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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.rules.ActiveCondition
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.StoryArcEngine

@Composable
fun ArenaPlayTab(
    session: CampaignSessionState,
    character: SessionCharacter,
    customBackdrop: ImageBitmap?,
    actionText: String,
    onActionTextChange: (String) -> Unit,
    onSubmitAction: (String) -> Unit,
    onAdvanceScene: () -> Unit,
    onPickBackdropPhoto: () -> Unit,
    onClearBackdropPhoto: () -> Unit,
    onSave: () -> Unit,
    onLoad: () -> Unit,
    onToggleCondition: (ActiveCondition) -> Unit
) {
    val gold = Color(0xFFD4AF37)
    val chapters = StoryArcEngine.chaptersFor(session.campaignTitle)
    val activeChapter = StoryArcEngine.chapterAt(session.campaignTitle, session.chapterIndex)
    val latestNarration = session.logs.lastOrNull { it.type == LogEntryType.NARRATION }?.message ?: activeChapter.narration

    Box(modifier = Modifier.fillMaxSize()) {
        SceneBackdropCanvas(theme = session.backdropTheme, customPhoto = customBackdrop)

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xCC161922), RoundedCornerShape(12.dp)).padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Babak ${session.chapterIndex + 1}/${chapters.size}: ${session.sceneTitle}", color = gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${session.campaignTitle} • ${session.sceneLocation}", color = Color(0xFFB8B0A0), fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(onClick = if (customBackdrop == null) onPickBackdropPhoto else onClearBackdropPhoto, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                        Text(if (customBackdrop == null) "Foto Latar" else "Reset Latar", fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = onSave, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("Simpan", fontSize = 10.sp) }
                    OutlinedButton(onClick = onLoad, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("Muat", fontSize = 10.sp) }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ActiveCondition.entries.forEach { cond ->
                    val active = cond in character.conditions
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onToggleCondition(cond) }) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape)
                                .background(if (active) Color(0xFF5A1D1D) else Color(0xCC1A1E28))
                                .border(2.dp, if (active) Color(0xFFE57373) else Color(0xFF3E4556), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text(cond.label.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                        Text(cond.label, color = if (active) Color(0xFFE57373) else Color(0xFFB8B0A0), fontSize = 10.sp)
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .background(Color(0xB812141B), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF282D3A), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        Text(latestNarration, color = Color(0xFFF5EFE2), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        session.confirmedFacts.lastOrNull()?.let { fact ->
                            Text("Fakta: $fact", color = gold, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        HorizontalDivider(modifier = Modifier.padding(top = 6.dp), color = Color(0xFF282D3A))
                    }
                    items(session.logs.takeLast(6).reversed()) { log ->
                        Column(Modifier.fillMaxWidth()) {
                            Text("[${log.type.name}] ${log.sender}", color = gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(log.message, color = Color(0xFFD0C9BC), fontSize = 11.sp)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pilihan Alur Cerita:", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                activeChapter.choices.forEach { choiceText ->
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xCC191D28), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF3A4152), RoundedCornerShape(10.dp))
                            .clickable { onSubmitAction(choiceText) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("➤ $choiceText", color = Color(0xFFF2EBDC), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onSubmitAction("Aku beristirahat sejenak untuk pulih") }) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xCC1B2420)).border(1.dp, Color(0xFF4CAF50), CircleShape), contentAlignment = Alignment.Center) {
                        Text("+3", color = Color(0xFF81C784), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("Istirahat", color = Color(0xFFB8B0A0), fontSize = 10.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(54.dp).clip(CircleShape).background(Color(0xDD231F18)).border(2.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(character.name.take(2).uppercase(), color = gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("${character.currentStamina}/${character.maxStamina}", color = Color.White, fontSize = 10.sp)
                        }
                    }
                    val a = character.effectiveAttributes()
                    Text("${character.name} (F:${fmtAttr(a.fisik)} A:${fmtAttr(a.akal)} K:${fmtAttr(a.karisma)})", color = Color(0xFFF2EBDC), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onAdvanceScene() }) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xCC1D202B)).border(1.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                        Text(">>", color = gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("Babak +1", color = Color(0xFFB8B0A0), fontSize = 10.sp)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = actionText, onValueChange = onActionTextChange, placeholder = { Text("Atau tulis tindakan bebas...") }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = { onSubmitAction(actionText) }, colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A)), shape = RoundedCornerShape(14.dp)) {
                    Text("Aksi", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun fmtAttr(v: Int): String = if (v > 0) "+$v" else "$v"
