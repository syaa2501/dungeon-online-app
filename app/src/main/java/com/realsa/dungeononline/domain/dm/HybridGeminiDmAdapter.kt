package com.realsa.dungeononline.domain.dm

import com.realsa.dungeononline.data.local.AiConfigProvider
import com.realsa.dungeononline.domain.session.CampaignSessionState
import com.realsa.dungeononline.domain.session.LogEntryType
import com.realsa.dungeononline.domain.session.SessionLogEntry
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

fun interface AiNarrationTransport {
    fun generateNarration(apiKey: String, model: String, prompt: String): String?
}

class HttpGeminiTransport : AiNarrationTransport {
    override fun generateNarration(apiKey: String, model: String, prompt: String): String? = runCatching {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 10_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("x-goog-api-key", apiKey)
        }
        val body = """{"contents":[{"parts":[{"text":"${escapeJsonString(prompt)}"}]}],"generationConfig":{"maxOutputTokens":180,"temperature":0.7}}"""
        conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        if (conn.responseCode in 200..299) {
            val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            extractFirstTextField(raw)
        } else {
            null
        }
    }.getOrNull()
}

class HybridGeminiDmAdapter(
    private val localAdapter: LocalMockDmAdapter,
    private val configProvider: AiConfigProvider,
    private val quotaGuard: FreeTierQuotaGuard,
    private val isOnlineProvider: () -> Boolean,
    private val transport: AiNarrationTransport = HttpGeminiTransport(),
    private val clock: () -> Long = { System.currentTimeMillis() }
) : DmAdapter {

    var lastFallbackReason: String? = null
        private set

    override fun advanceScene(state: CampaignSessionState): CampaignSessionState =
        localAdapter.advanceScene(state)

    fun useItem(state: CampaignSessionState, itemId: String): CampaignSessionState =
        localAdapter.useItem(state, itemId)

    override fun processFreeformAction(state: CampaignSessionState, rawPlayerInput: String): DmTurnResult {
        val baseResult = localAdapter.processFreeformAction(state, rawPlayerInput)
        if (baseResult.needsClarification) {
            lastFallbackReason = null
            return baseResult
        }
        if (configProvider.getProviderMode() == DmProviderMode.LOCAL_OFFLINE) {
            lastFallbackReason = "Mode Luring ($0)"
            return baseResult
        }
        val apiKey = configProvider.getApiKey()
        val decision = quotaGuard.tryAcquire(hasApiKey = apiKey.isNotBlank(), isOnline = isOnlineProvider())
        if (decision is QuotaDecision.FallbackToLocal) {
            lastFallbackReason = decision.reason
            return baseResult
        }

        val outcomeLabel = baseResult.checkEvaluation?.outcome?.label ?: "Selesai"
        val prompt = "Kamu adalah Dungeon Master TTRPG berbahasa Indonesia (maksimal 2 kalimat). " +
            "Adegan: ${state.sceneTitle} (${state.sceneLocation}). " +
            "Pahlawan: ${state.character.name}. Aksi: '$rawPlayerInput'. Hasil aturan dadu: $outcomeLabel. " +
            "Tulis narasi konsekuensi tanpa mengubah angka dadu."

        val aiText = transport.generateNarration(apiKey, configProvider.getModelName(), prompt)?.trim()
        if (aiText.isNullOrBlank()) {
            lastFallbackReason = "AI tidak merespons; memakai DM Lokal ($0)."
            return baseResult
        }

        lastFallbackReason = null
        val logs = baseResult.updatedState.logs.toMutableList()
        val lastNarIdx = logs.indexOfLast { it.type == LogEntryType.NARRATION }
        val aiEntry = SessionLogEntry(UUID.randomUUID().toString(), LogEntryType.NARRATION, "DM (Gemini)", aiText, clock())
        if (lastNarIdx >= 0) logs[lastNarIdx] = aiEntry else logs.add(aiEntry)
        return baseResult.copy(updatedState = baseResult.updatedState.copy(logs = logs))
    }
}

internal fun escapeJsonString(value: String): String = buildString {
    for (c in value) {
        when (c) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(c)
        }
    }
}

internal fun extractFirstTextField(json: String): String? {
    val keyIdx = json.indexOf("\"text\"")
    if (keyIdx < 0) return null
    var i = keyIdx + 6
    while (i < json.length && (json[i].isWhitespace() || json[i] == ':')) i++
    if (i >= json.length || json[i] != '"') return null
    i++
    val sb = StringBuilder()
    while (i < json.length) {
        val c = json[i]
        if (c == '\\' && i + 1 < json.length) {
            when (val next = json[i + 1]) {
                '"' -> sb.append('"')
                '\\' -> sb.append('\\')
                'n' -> sb.append('\n')
                'r' -> sb.append('\r')
                't' -> sb.append('\t')
                else -> sb.append(next)
            }
            i += 2
        } else if (c == '"') {
            return sb.toString().trim().takeIf { it.isNotEmpty() }
        } else {
            sb.append(c)
            i++
        }
    }
    return null
}
