package com.audionode.mobile.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private object PreferencesKeys {
        val SERVER_IP = stringPreferencesKey("server_ip")
        val PORT = intPreferencesKey("port")
    }

    override val settings: Flow<AppSettings> = context.dataStore.data.map { preferences ->
        AppSettings(
            serverIp = preferences[PreferencesKeys.SERVER_IP] ?: "192.168.1.100",
            port = preferences[PreferencesKeys.PORT] ?: 12345
        )
    }

    override suspend fun updateSettings(settings: AppSettings) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SERVER_IP] = settings.serverIp
            preferences[PreferencesKeys.PORT] = settings.port
        }
    }
}
