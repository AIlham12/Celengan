package com.celengan.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.celenganDataStore by preferencesDataStore(name = "celengan_prefs")

class SessionPreferences(private val context: Context) {
    private fun lastSyncKey(userId: String) = longPreferencesKey("last_sync_$userId")

    suspend fun getLastSyncedAt(userId: String): Long =
        context.celenganDataStore.data
            .map { prefs -> prefs[lastSyncKey(userId)] ?: 0L }
            .first()

    suspend fun setLastSyncedAt(userId: String, timestamp: Long) {
        context.celenganDataStore.edit { prefs ->
            prefs[lastSyncKey(userId)] = timestamp
        }
    }
}
