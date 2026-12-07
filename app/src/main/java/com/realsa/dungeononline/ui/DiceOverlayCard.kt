package com.realsa.dungeononline.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.realsa.dungeononline.domain.rules.CheckOutcome
import com.realsa.dungeononline.domain.rules.DiceRollEvent
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.PillarAttribute
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class DiceOverlayData(
    val title: String,
    val subtitle: String,
    val rollEvent: DiceRollEvent,
    val effectiveModifier: Int,
    val outcome: CheckOutcome?,
    val difficulty: DifficultyClass?,
    val attribute: PillarAttribute?
)

@Composable
fun DiceOverlayCard(data: DiceOverlayData, onDismiss: () -> Unit) {
    val rawMain = data.rollEvent.selectedResults.firstOrNull() ?: data.rollEvent.total
    val modText = if (data.effectiveModifier >= 0) "+${data.effectiveModifier}" else "${data.effectiveModifier}"
    val badgeColor = when (data.outcome) {
        CheckOutcome.CRITICAL_SUCCESS, CheckOutcome.SUCCESS -> Color(0xFF2E7D32)
        CheckOutcome.CRITICAL_FAILURE, CheckOutcome.FAILURE -> Color(0xFFC62828)
        null -> Color(0xFF9E7B1E)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC090B0E))
            .clickable { onDismiss() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF171A21), RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFFD4AF37), RoundedCornerShape(20.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(data.title, color = Color(0xFFF3EAD8), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(data.subtitle, color = Color(0xFFB8B0A0), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)

            Box(modifier = Modifier.size(136.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.46f
                    val hex = Path()
                    for (i in 0 until 6) {
                        val angle = (PI / 3.0 * i) - (PI / 2.0)
                        val x = cx + (r * cos(angle)).toFloat()
                        val y = cy + (r * sin(angle)).toFloat()
                        if (i == 0) hex.moveTo(x, y) else hex.lineTo(x, y)
                    }
                    hex.close()
                    drawPath(hex, color = Color(0xFFE0A82E))
                    drawPath(hex, color = Color(0xFF5C3D06), style = Stroke(width = 4f))
                    drawLine(Color(0xFF8C6214), Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 2f)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$rawMain", color = Color(0xFF14110A), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text(modText, color = Color(0xFF2B210B), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .background(badgeColor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text("= ${data.rollEvent.total}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            data.outcome?.let {
                Text(it.label.uppercase(), color = Color(0xFFE0A82E), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }
            Text(
                "Ekspresi: ${data.rollEvent.expression} | Dadu: ${data.rollEvent.individualResults}",
                color = Color(0xFF9E988C),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37), contentColor = Color(0xFF14110A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lanjutkan", fontWeight = FontWeight.Bold)
            }
        }
    }
}
