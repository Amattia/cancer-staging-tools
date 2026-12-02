package info.cancertools.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import info.cancertools.data.model.CtcaeVersion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val CTCAE_VERSION = stringPreferencesKey("ctcae_version")
    }

    val ctcaeVersion: Flow<CtcaeVersion> = context.dataStore.data.map { prefs ->
        CtcaeVersion.fromRawName(prefs[Keys.CTCAE_VERSION])
    }

    suspend fun setCtcaeVersion(version: CtcaeVersion) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CTCAE_VERSION] = version.rawName
        }
    }
}
