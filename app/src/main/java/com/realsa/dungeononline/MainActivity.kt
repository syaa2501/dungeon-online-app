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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realsa.dungeononline.data.local.LocalSessionStore
import com.realsa.dungeononline.domain.dm.LocalMockDmAdapter
import com.realsa.dungeononline.domain.rules.CharacterAttributes
import com.realsa.dungeononline.domain.rules.DiceRoller
import com.realsa.dungeononline.domain.rules.DiceRollEvent
import com.realsa.dungeononline.domain.rules.DiceRollRequest
import com.realsa.dungeononline.domain.rules.DieType
import com.realsa.dungeononline.domain.rules.DifficultyClass
import com.realsa.dungeononline.domain.rules.RollMode
import com.realsa.dungeononline.domain.rules.RulesEngine
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionCharacter
import com.realsa.dungeononline.domain.session.SessionLogEntry
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val diceRoller = DiceRoller()
        val rulesEngine = RulesEngine(diceRoller = diceRoller)
        val dmAdapter = LocalMockDmAdapter(rulesEngine = rulesEngine)
        val sessionStore = LocalSessionStore(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PhaseTwoPortraitScreen(
                        rulesEngine = rulesEngine,
                        diceRoller = diceRoller,
                        dmAdapter = dmAdapter,
                        sessionStore = sessionStore
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhaseTwoPortraitScreen(
    rulesEngine: RulesEngine,
    diceRoller: DiceRoller,
    dmAdapter: LocalMockDmAdapter,
    sessionStore: LocalSessionStore
) {
    var characterName by remember { mutableStateOf("Rendi") }
    var fisik by remember { mutableIntStateOf(2) }
    var akal by remember { mutableIntStateOf(1) }
    var karisma by remember { mutableIntStateOf(0) }

    val attributes = CharacterAttributes(fisik = fisik, akal = akal, karisma = karisma)
    val isValidAllocation = rulesEngine.validateInitialAttributes(attributes)
    val maxStamina = rulesEngine.calculateMaxStamina(fisik.coerceIn(-1, 5))

    var sessionState by remember {
        mutableStateOf(
            CampaignSessionState(
                sessionId = "local-session-1",
                campaignTitle = "Ekspedisi Luring (Budget $0)",
                sceneTitle = "Gerbang Reruntuhan",
                sceneLocation = "Pelataran Utara",
                character = SessionCharacter(
                    id = "char-local-1",
                    name = characterName,
                    attributes = attributes,
                    maxStamina = maxStamina,
                    currentStamina = maxStamina
                ),
                confirmedFacts = listOf("Pintu gerbang tertutup rapat dan berdebu."),
                logs = listOf(
                    SessionLogEntry(
                        id = UUID.randomUUID().toString(),
                        type = LogEntryType.NARRATION,
                        sender = "DM (Lokal)",
                        message = "Kamu berdiri di pelataran gerbang reruntuhan. Ketik tindakan bebasmu lalu tekan Kirim ke DM.",
                        createdAtEpochMs = System.currentTimeMillis()
                    )
                )
            )
        )
    }

    var freeformActionInput by remember { mutableStateOf("Aku memeriksa pintu gerbang sebelum membukanya.") }
    var statusBanner by remember { mutableStateOf("Mode Luring Aktif — Tanpa Biaya & Tanpa Layanan Cloud") }

    var selectedDie by remember { mutableStateOf(DieType.D20) }
    var diceCount by remember { mutableIntStateOf(1) }
    var modifierInput by remember { mutableIntStateOf(0) }
    var rollMode by remember { mutableStateOf(RollMode.NORMAL) }
    var targetDc by remember { mutableStateOf(DifficultyClass.STANDAR) }
    var purposeText by remember { mutableStateOf("Lemparan dadu bebas") }

    val syncedCharacter = sessionState.character.copy(
        name = characterName.ifBlank { "Petualang" },
        attributes = attributes,
        maxStamina = maxStamina,
        currentStamina = sessionState.character.currentStamina.coerceIn(0, maxStamina)
    )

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
                    text = "DUNGEON ONLINE — FASE 2",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.

cd ~/dungeon-online-app && \
git status -s && \
wc -l app/src/main/java/com/realsa/dungeononline/MainActivity.kt app/src/test/java/com/realsa/dungeononline/domain/dm/LocalDmAndStoreTest.kt && \
git add app/ && \
git commit -m "fix(test,ui): create test folder, fix JVM test, and clean portrait steppers" || true && \
git push origin main

cd ~/dungeon-online-app && \
git status -sb && \
git log -n 2 --oneline

cd ~/dungeon-online-app && \
git status -sb && \
git log -n 3 --oneline

cd ~/dungeon-online-app && \
cat << 'EOF' > .github/workflows/android-ci.yml
name: Android CI (Zero-Budget Debug Build)

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build-and-test:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "17"

      - name: Setup Gradle 8.9
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: "8.9"

      - name: Run Unit Tests
        run: gradle testDebugUnitTest --info --stacktrace

      - name: Run Android Lint
        run: gradle lintDebug --info --stacktrace

      - name: Assemble Debug APK
        run: gradle assembleDebug --info --stacktrace

      - name: Upload Debug APK Artifact
        uses: actions/upload-artifact@v4
        with:
          name: dungeon-online-debug-apk
          path: app/build/outputs/apk/debug/app-debug.apk
          if-no-files-found: error
