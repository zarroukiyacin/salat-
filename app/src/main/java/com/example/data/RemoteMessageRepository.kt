package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

private val Context.tickerDataStore: DataStore<Preferences> by preferencesDataStore(name = "remote_ticker_prefs")

const val REMOTE_MESSAGE_URL = "https://eclipse-solaire-tunisie.wuaze.com/message.json"
private const val TAG = "ZitounaTpray"
private const val USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

data class RemoteTickerMessage(
    val id: String,
    val messageAr: String,
    val isActive: Boolean,
    val fields: Map<String, String>,
    val rawJson: String,
    val fetchedAtMillis: Long
)

data class AesChallengeSolution(
    val cookieHeader: String,
    val redirectUrl: String
)

object RemoteMessageParser {

    private val toNumbersRegex = Regex("""toNumbers\("([0-9a-fA-F]+)"\)""")
    private val cookieNameRegex = Regex("""document\.cookie\s*=\s*"([^=]+)="""")
    private val redirectHrefRegex = Regex("""location\.href\s*=\s*"([^"]+)"""")

    /**
     * Parses the remote JSON payload safely, stripping UTF-8 BOM and trailing commas
     * (outside quoted strings) so non-strict JSON like `{"message_ar": "...",}` succeeds.
     */
    fun parse(rawResponse: String, nowMillis: Long = System.currentTimeMillis()): RemoteTickerMessage? {
        val cleaned = rawResponse.trim().removePrefix("\uFEFF")
        val jsonCandidate = stripTrailingCommas(cleaned)
        if (!jsonCandidate.startsWith("{")) return null

        return runCatching {
            val json = JSONObject(jsonCandidate)
            val allFields = linkedMapOf<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.opt(key)
                allFields[key] = if (value == null || value === JSONObject.NULL) "" else value.toString()
            }

            val id = allFields["id"].orEmpty()
            val messageAr = allFields["message_ar"].orEmpty().trim()
            val isActive = if (json.has("active") && !json.isNull("active")) {
                when (val rawActive = json.opt("active")) {
                    is Boolean -> rawActive
                    is Number -> rawActive.toInt() != 0
                    is String -> rawActive.equals("true", ignoreCase = true) || rawActive == "1"
                    else -> true
                }
            } else {
                true
            }

            RemoteTickerMessage(
                id = id,
                messageAr = messageAr,
                isActive = isActive,
                fields = allFields,
                rawJson = jsonCandidate,
                fetchedAtMillis = nowMillis
            )
        }.getOrNull()
    }

    /**
     * Solves InfinityFree / wuaze.com `slowAES.decrypt(c, 2, a, b)` JavaScript cookie challenges
     * natively using AES-128-CBC (NoPadding) without needing a WebView.
     */
    fun solveAesChallenge(html: String, fallbackUrl: String): AesChallengeSolution? {
        if (!html.contains("slowAES.decrypt")) return null
        val hexParams = toNumbersRegex.findAll(html).map { it.groupValues[1] }.take(3).toList()
        if (hexParams.size < 3) return null

        val keyBytes = hexToBytes(hexParams[0]) ?: return null
        val ivBytes = hexToBytes(hexParams[1]) ?: return null
        val cipherBytes = hexToBytes(hexParams[2]) ?: return null

        val cookieValue = runCatching {
            val cipher = Cipher.getInstance("AES/CBC/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), IvParameterSpec(ivBytes))
            val decrypted = cipher.doFinal(cipherBytes)
            bytesToHex(decrypted)
        }.getOrNull() ?: return null

        val cookieName = cookieNameRegex.find(html)?.groupValues?.get(1) ?: "__test"
        val redirectUrl = redirectHrefRegex.find(html)?.groupValues?.get(1) ?: fallbackUrl
        return AesChallengeSolution(
            cookieHeader = "$cookieName=$cookieValue",
            redirectUrl = redirectUrl
        )
    }

    fun stripTrailingCommas(input: String): String {
        val sb = StringBuilder(input.length)
        var inQuotes = false
        var escaped = false
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (escaped) {
                sb.append(ch)
                escaped = false
                i++
                continue
            }
            if (inQuotes) {
                sb.append(ch)
                if (ch == '\\') escaped = true
                else if (ch == '"') inQuotes = false
                i++
                continue
            }
            if (ch == '"') {
                inQuotes = true
                sb.append(ch)
                i++
                continue
            }
            if (ch == ',') {
                var j = i + 1
                while (j < input.length && input[j].isWhitespace()) j++
                if (j < input.length && (input[j] == '}' || input[j] == ']')) {
                    // Skip trailing comma before closing brace/bracket
                    i++
                    continue
                }
            }
            sb.append(ch)
            i++
        }
        return sb.toString()
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return runCatching {
            ByteArray(hex.length / 2) { idx ->
                hex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val digits = "0123456789abcdef"
        val chars = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            chars[i * 2] = digits[v ushr 4]
            chars[i * 2 + 1] = digits[v and 0x0F]
        }
        return String(chars)
    }
}

sealed class TickerFetchResult {
    data class Updated(val message: RemoteTickerMessage) : TickerFetchResult()
    data object Offline : TickerFetchResult()
    data object Error : TickerFetchResult()
}

class RemoteMessageRepository(private val context: Context) {

    private object Keys {
        val RAW_JSON = stringPreferencesKey("ticker_raw_json")
        val MESSAGE_ID = stringPreferencesKey("ticker_id")
        val MESSAGE_AR = stringPreferencesKey("ticker_message_ar")
        val FETCHED_AT = longPreferencesKey("ticker_fetched_at")
    }

    @Volatile
    private var cachedHostCookie: String? = null

    val cachedMessageFlow: Flow<RemoteTickerMessage?> = context.tickerDataStore.data.map { prefs ->
        val rawJson = prefs[Keys.RAW_JSON]
        val fetchedAt = prefs[Keys.FETCHED_AT] ?: 0L
        if (!rawJson.isNullOrBlank()) {
            RemoteMessageParser.parse(rawJson, fetchedAt)
        } else {
            val messageAr = prefs[Keys.MESSAGE_AR]
            if (!messageAr.isNullOrBlank()) {
                val id = prefs[Keys.MESSAGE_ID].orEmpty()
                RemoteTickerMessage(
                    id = id,
                    messageAr = messageAr,
                    isActive = true,
                    fields = mapOf("id" to id, "message_ar" to messageAr),
                    rawJson = "",
                    fetchedAtMillis = fetchedAt
                )
            } else {
                null
            }
        }
    }

    fun isNetworkAvailable(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchAndCacheMessage(): TickerFetchResult = withContext(Dispatchers.IO) {
        if (!isNetworkAvailable()) {
            return@withContext TickerFetchResult.Offline
        }

        val now = System.currentTimeMillis()
        try {
            val initialBody = executeGet(REMOTE_MESSAGE_URL, cachedHostCookie)
                ?: return@withContext TickerFetchResult.Error

            val resolvedBody = if (initialBody.contains("slowAES.decrypt")) {
                val solution = RemoteMessageParser.solveAesChallenge(
                    html = initialBody,
                    fallbackUrl = "$REMOTE_MESSAGE_URL?i=1"
                ) ?: return@withContext TickerFetchResult.Error

                cachedHostCookie = solution.cookieHeader
                // Append cache-buster safely alongside ?i=1 redirect query param
                val sep = if (solution.redirectUrl.contains("?")) "&" else "?"
                executeGet("${solution.redirectUrl}${sep}t=$now", solution.cookieHeader)
                    ?: return@withContext TickerFetchResult.Error
            } else {
                initialBody
            }

            val parsed = RemoteMessageParser.parse(resolvedBody, now)
            if (parsed == null) {
                Log.w(TAG, "Unable to parse remote message response as JSON")
                return@withContext TickerFetchResult.Error
            }

            // Persist all parsed JSON fields locally so the last valid message survives offline periods
            context.tickerDataStore.edit { prefs ->
                prefs[Keys.RAW_JSON] = parsed.rawJson
                prefs[Keys.MESSAGE_ID] = parsed.id
                prefs[Keys.MESSAGE_AR] = parsed.messageAr
                prefs[Keys.FETCHED_AT] = parsed.fetchedAtMillis
            }

            Log.d(TAG, "Updated ticker message id=${parsed.id} active=${parsed.isActive}")
            TickerFetchResult.Updated(parsed)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch remote message", e)
            TickerFetchResult.Error
        }
    }

    private fun executeGet(urlString: String, cookieHeader: String?): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                useCaches = false
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json,text/html,*/*")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("User-Agent", USER_AGENT)
                if (!cookieHeader.isNullOrBlank()) {
                    setRequestProperty("Cookie", cookieHeader)
                }
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "HTTP $code for $urlString")
                return null
            }

            BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
        } finally {
            connection?.disconnect()
        }
    }
}
