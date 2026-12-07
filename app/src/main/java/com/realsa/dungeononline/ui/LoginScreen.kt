package com.realsa.dungeononline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.session.HeroRole
import com.realsa.dungeononline.domain.session.PlayMode

@Composable
fun LoginScreen(
    errorMessage: String?,
    onLoginSubmit: (username: String, pin: String, role: HeroRole, mode: PlayMode) -> Unit
) {
    val gold = Color(0xFFD4AF37)
    val goldBtn = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A))
    var username by remember { mutableStateOf("Rendi") }
    var pin by remember { mutableStateOf("1234") }
    var selectedRole by remember { mutableStateOf(HeroRole.KSATRIA) }
    var selectedMode by remember { mutableStateOf(PlayMode.SINGLE_PLAYER) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0D0F14)).padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("DUNGEON ONLINE", color = gold, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("Masuk atau buat akun pahlawan luring ($0) untuk mulai berpetualang.", color = Color(0xFFB8B0A0), style = MaterialTheme.typography.bodySmall)
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF161922), RoundedCornerShape(16.dp)).border(1.dp, Color(0xFF2B3140), RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Akun Pemain", color = gold, fontWeight = FontWeight.Bold)
                OutlinedTextField(username, { username = it }, label = { Text("Nama Pahlawan (Username)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pin, { pin = it }, label = { Text("PIN Akun (Min. 4 digit)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                errorMessage?.let { Text(it, color = Color(0xFFE57373), style = MaterialTheme.typography.bodySmall) }
            }
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF161922), RoundedCornerShape(16.dp)).border(1.dp, Color(0xFF2B3140), RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("2. Pilih Role (Atribut & Gear Otomatis)", color = gold, fontWeight = FontWeight.Bold)
                HeroRole.entries.forEach { role ->
                    val isSelected = role == selectedRole
                    val a = role.baseAttributes
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) Color(0xFF231F18) else Color(0xFF12141B), RoundedCornerShape(12.dp))
                            .border(1.dp, if (isSelected) gold else Color(0xFF282D3A), RoundedCornerShape(12.dp))
                            .clickable { selectedRole = role }
                            .padding(10.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(role.title, color = if (isSelected) gold else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("F:+${a.fisik} A:+${a.akal} K:+${a.karisma} | Tenaga ${role.maxStamina()}", color = Color(0xFF81C784), fontSize = 11.sp)
                        }
                        Text(role.summary, color = Color(0xFFA8A090), fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF161922), RoundedCornerShape(16.dp)).border(1.dp, Color(0xFF2B3140), RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("3. Pilih Mode Permainan", color = gold, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayMode.entries.forEach { mode ->
                        if (mode == selectedMode) {
                            Button({ selectedMode = mode }, Modifier.weight(1f), colors = goldBtn) { Text(mode.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        } else {
                            OutlinedButton({ selectedMode = mode }, Modifier.weight(1f)) { Text(mode.label, fontSize = 11.sp) }
                        }
                    }
                }
                Button(
                    onClick = { onLoginSubmit(username, pin, selectedRole, selectedMode) },
                    colors = goldBtn,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Masuk ke Dunia Dungeon", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
