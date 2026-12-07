package com.realsa.dungeononline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.session.MultiplayerRoomState

@Composable
fun RoomLobbyTab(
    activeRoom: MultiplayerRoomState?,
    currentPlayerId: String,
    roomNameInput: String,
    joinCodeInput: String,
    chatInput: String,
    supabaseUrlInput: String,
    supabaseKeyInput: String,
    onRoomNameChange: (String) -> Unit,
    onJoinCodeChange: (String) -> Unit,
    onChatInputChange: (String) -> Unit,
    onSupabaseUrlChange: (String) -> Unit,
    onSupabaseKeyChange: (String) -> Unit,
    onCreateRoom: () -> Unit,
    onJoinRoom: () -> Unit,
    onAddCompanion: () -> Unit,
    onToggleReady: () -> Unit,
    onStartPartyAdventure: () -> Unit,
    onSendChat: () -> Unit,
    onSaveCloudConfig: () -> Unit,
    onSyncCloudRoom: () -> Unit,
    onLeaveRoom: () -> Unit
) {
    val gold = Color(0xFFD4AF37)
    val goldBtn = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A))

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (activeRoom == null) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Buat Room Mabar Baru", fontWeight = FontWeight.Bold, color = gold)
                        OutlinedTextField(roomNameInput, onRoomNameChange, label = { Text("Nama Room Party") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(onClick = onCreateRoom, colors = goldBtn, modifier = Modifier.fillMaxWidth()) {
                            Text("Buat Room & Dapatkan Kode", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Gabung Room dengan Kode", fontWeight = FontWeight.Bold, color = gold)
                        OutlinedTextField(joinCodeInput, onJoinCodeChange, label = { Text("Kode Room (contoh: DNG-7K2P)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedButton(onClick = onJoinRoom, modifier = Modifier.fillMaxWidth()) {
                            Text("Masuk ke Room")
                        }
                    }
                }
            }
        } else {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF171B24), RoundedCornerShape(16.dp)).border(1.dp, gold, RoundedCornerShape(16.dp)).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("KODE ROOM: ${activeRoom.roomCode}", color = gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("${activeRoom.roomName} • ${activeRoom.campaignTitle}", color = Color(0xFFB8B0A0), fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = onLeaveRoom, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                            Text("Keluar Room", fontSize = 10.sp)
                        }
                    }
                    Text("Anggota Party (${activeRoom.members.size}/4):", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    activeRoom.members.forEach { m ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${m.name} (${m.role.title} Lv.${m.level})", color = Color(0xFFF2EBDC), fontSize = 12.sp)
                            Text(if (m.isReady) "SIAP" else "MENUNGGU", color = if (m.isReady) Color(0xFF81C784) else Color(0xFFFFB74D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = onToggleReady, Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) { Text("Siap / Batal", fontSize = 11.sp) }
                        OutlinedButton(onClick = onAddCompanion, Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) { Text("+ Rekan Party", fontSize = 11.sp) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = onStartPartyAdventure, colors = goldBtn, modifier = Modifier.weight(1.3f)) {
                            Text("Mulai Mabar di Arena", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = onSyncCloudRoom, Modifier.weight(1f)) { Text("Sync Room", fontSize = 11.sp) }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Obrolan Koordinasi Party", fontWeight = FontWeight.Bold, color = gold)
                        activeRoom.messages.takeLast(6).forEach { msg ->
                            HorizontalDivider(color = Color(0xFF282D3A))
                            Text("${msg.senderName}: ${msg.text}", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(chatInput, onChatInputChange, placeholder = { Text("Pesan ke tim...") }, singleLine = true, modifier = Modifier.weight(1f))
                            Button(onClick = onSendChat, colors = goldBtn) { Text("Kirim", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Server Mabar Supabase Gratis (Opsional, BYOK)", fontWeight = FontWeight.Bold, color = gold, fontSize = 13.sp)
                    Text("Kosongkan untuk mabar lokal ($0). Isi URL & Anon Key Supabase milikmu untuk sinkron lintas HP.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(supabaseUrlInput, onSupabaseUrlChange, label = { Text("Supabase Project URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(supabaseKeyInput, onSupabaseKeyChange, label = { Text("Supabase Anon Key") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = onSaveCloudConfig, modifier = Modifier.fillMaxWidth()) { Text("Simpan Konfigurasi Server") }
                }
            }
        }
    }
}
