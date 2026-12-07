package com.realsa.dungeononline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.session.CampaignCatalog
import com.realsa.dungeononline.domain.session.CampaignScenario
import com.realsa.dungeononline.domain.session.CampaignSessionState

@Composable
fun CampaignBoardTab(
    activeSession: CampaignSessionState,
    onContinueActive: () -> Unit,
    onLoadSaved: () -> Unit,
    onSelectScenario: (CampaignScenario) -> Unit
) {
    val gold = Color(0xFFD4AF37)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF171B24), RoundedCornerShape(16.dp))
                    .border(1.dp, gold, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("KAMPANYE AKTIF", color = gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(activeSession.campaignTitle, color = Color(0xFFF3EAD8), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Adegan: ${activeSession.sceneTitle} (${activeSession.sceneLocation}) • ${activeSession.logs.size} catatan log",
                    color = Color(0xFFB8B0A0),
                    style = MaterialTheme.typography.bodySmall
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onContinueActive,
                        colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color(0xFF14110A)),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Lanjutkan", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onLoadSaved, modifier = Modifier.weight(1f)) {
                        Text("Muat Simpanan", fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Text("Papan Petualangan Luring ($0)", color = Color(0xFFF3EAD8), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        items(CampaignCatalog.allScenarios.chunked(2)) { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { scenario ->
                    val isCurrent = activeSession.campaignTitle == scenario.title
                    ScenarioCard(
                        scenario = scenario,
                        isCurrent = isCurrent,
                        onStart = { onSelectScenario(scenario) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ScenarioCard(
    scenario: CampaignScenario,
    isCurrent: Boolean,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = Color(0xFFD4AF37)
    Column(
        modifier = modifier
            .background(Color(0xFF141720), RoundedCornerShape(14.dp))
            .border(1.dp, if (isCurrent) gold else Color(0xFF2B3140), RoundedCornerShape(14.dp))
            .clickable { onStart() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            scenario.title,
            color = if (isCurrent) gold else Color(0xFFF2EBDC),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            if (isCurrent) "Sedang Berjalan" else scenario.focusTag,
            color = if (isCurrent) Color(0xFF81C784) else Color(0xFFA8A090),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            scenario.subtitle,
            color = Color(0xFF9E988C),
            fontSize = 11.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(gold),
                contentAlignment = Alignment.Center
            ) {
                Text("▶", color = Color(0xFF14110A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
