package com.realsa.dungeononline.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.dm.DmProviderMode

@Composable
fun AiConfigCard(
    providerMode: DmProviderMode,
    apiKeyInput: String,
    remainingQuotaToday: Int,
    onProviderModeChange: (DmProviderMode) -> Unit,
    onApiKeyInputChange: (String) -> Unit,
    onSaveAiConfig: () -> Unit,
    onClearApiKey: () -> Unit
) {
    val gold = Color(0xFFD4AF37)
    val goldBtn = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A))

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Mode DM & Kuota Gratis ($0)", fontWeight = FontWeight.Bold, color = gold)
            Text("Sisa kuota AI hari ini: $remainingQuotaToday/40 | Otomatis kembali ke DM Lokal jika luring.", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (providerMode == DmProviderMode.LOCAL_OFFLINE) {
                    Button({ onProviderModeChange(DmProviderMode.LOCAL_OFFLINE) }, Modifier.weight(1f), colors = goldBtn) { Text("Luring ($0)", fontSize = 12.sp) }
                    OutlinedButton({ onProviderModeChange(DmProviderMode.GEMINI_FREE_BYOK) }, Modifier.weight(1f)) { Text("Gemini BYOK", fontSize = 12.sp) }
                } else {
                    OutlinedButton({ onProviderModeChange(DmProviderMode.LOCAL_OFFLINE) }, Modifier.weight(1f)) { Text("Luring ($0)", fontSize = 12.sp) }
                    Button({ onProviderModeChange(DmProviderMode.GEMINI_FREE_BYOK) }, Modifier.weight(1f), colors = goldBtn) { Text("Gemini BYOK", fontSize = 12.sp) }
                }
            }
            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = onApiKeyInputChange,
                label = { Text("Kunci API Gemini (Opsional, Lokal)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSaveAiConfig, colors = goldBtn, modifier = Modifier.weight(1f)) { Text("Simpan Kunci", fontSize = 12.sp) }
                OutlinedButton(onClick = onClearApiKey, modifier = Modifier.weight(1f)) { Text("Hapus Kunci", fontSize = 12.sp) }
            }
        }
    }
}
