package com.vidareal.game.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vidareal.game.model.LifeState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.vidaDataStore by preferencesDataStore(name = "vida_real_prefs")

class VidaRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("life_state_json")

    val lifeStateFlow: Flow<LifeState> = context.vidaDataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            LifeState()
        } else {
            runCatching { json.decodeFromString<LifeState>(raw) }.getOrElse { LifeState() }
        }
    }

    suspend fun saveState(state: LifeState) {
        val encoded = json.encodeToString(state)
        context.vidaDataStore.edit { prefs ->
            prefs[stateKey] = encoded
        }
    }

    fun exportBackupKey(state: LifeState): String {
        val rawJson = json.encodeToString(state)
        val b64 = Base64.encodeToString(rawJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        return "VIDAREAL-KEY-1:$b64"
    }

    fun importBackupKey(key: String): Result<LifeState> = runCatching {
        val trimmed = key.trim()
        require(trimmed.startsWith("VIDAREAL-KEY-1:")) {
            "Chave inválida. Deve começar com VIDAREAL-KEY-1:"
        }
        val payload = trimmed.removePrefix("VIDAREAL-KEY-1:")
        val decoded = String(Base64.decode(payload, Base64.DEFAULT), Charsets.UTF_8)
        json.decodeFromString<LifeState>(decoded)
    }
}
