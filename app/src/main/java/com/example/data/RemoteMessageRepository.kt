package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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

private val Context.tickerDataStore: DataStore<Preferences> by preferencesDataStore(name = "remote_ticker_prefs")

const val REMOTE_MESSAGE_URL = "https://eclipse-solaire-tunisie.wuaze.com/message.json"

data class RemoteTickerMessage(
    val id: String,
    val messageAr: String,
    val fields: Map<String, String>,
    val rawJson: String,
    val fetchedAtMillis: Long
)

object RemoteMessageParser {
    fun parse(rawResponse: String, nowMillis: Long = System.currentTimeMillis()): RemoteTickerMessage? {
        val cleaned = rawResponse.trim().removePrefix("\uFEFF")
        if (!cleaned.startsWith("{")) return null

        return runCatching {
            val json = JSONObject(cleaned)
            val allFields = linkedMapOf<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.opt(key)
                allFields[key] = if (value == null || value === JSONObject.NULL) "" else value.toString()
            }

            val id = allFields["id"].orEmpty()
            val messageAr = allFields["message_ar"].orEmpty().trim()

            RemoteTickerMessage(
                id = id,
                messageAr = messageAr,
                fields = allFields,
                rawJson = cleaned,
                fetchedAtMillis = nowMillis
            )
        }.getOrNull()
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
        val cacheBustedUrl = "$REMOTE_MESSAGE_URL?t=$now"
        var connection: HttpURLConnection? = null

        try {
            connection = (URL(cacheBustedUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                useCaches = false
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) AlMawaqit/1.0")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext TickerFetchResult.Error
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }

            val parsed = RemoteMessageParser.parse(body, now)
                ?: return@withContext TickerFetchResult.Error

            // Persist all parsed JSON fields locally so the last valid message survives offline periods
            context.tickerDataStore.edit { prefs ->
                prefs[Keys.RAW_JSON] = parsed.rawJson
                prefs[Keys.MESSAGE_ID] = parsed.id
                prefs[Keys.MESSAGE_AR] = parsed.messageAr
                prefs[Keys.FETCHED_AT] = parsed.fetchedAtMillis
            }

            TickerFetchResult.Updated(parsed)
        } catch (_: Exception) {
            TickerFetchResult.Error
        } finally {
            connection?.disconnect()
        }
    }
}
