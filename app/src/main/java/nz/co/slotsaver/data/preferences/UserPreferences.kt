package nz.co.slotsaver.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "slotsaver_prefs")

/**
 * User-controlled settings that don't belong in Room (no history needed,
 * or they're frequently read on the hot path).
 *
 * Stored in DataStore Preferences — survives app restart, scoped to
 * the single user.
 */
class UserPreferences(private val context: Context) {

    private object Keys {
        val COMMIT_AMOUNT_CENTS = intPreferencesKey("commit_amount_cents")
        val THEME_ID = stringPreferencesKey("theme_id")
        val ACTIVE_GOAL_ID = intPreferencesKey("active_goal_id")
        val DAILY_LIMIT_CENTS = intPreferencesKey("daily_limit_cents")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
        val LAST_SPIN_DAY = stringPreferencesKey("last_spin_day")  // yyyy-MM-dd in NZ
    }

    val commitAmountCents: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.COMMIT_AMOUNT_CENTS] ?: DEFAULT_COMMIT_CENTS
    }

    val themeId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME_ID] ?: DEFAULT_THEME_ID
    }

    val dailyLimitCents: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_LIMIT_CENTS] ?: DEFAULT_DAILY_LIMIT_CENTS
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SOUND_ENABLED] ?: true
    }

    val hapticsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.HAPTICS_ENABLED] ?: true
    }

    val onboardingSeen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_SEEN] ?: false
    }

    val lastSpinDay: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_SPIN_DAY]
    }

    suspend fun setCommitAmountCents(value: Int) {
        context.dataStore.edit { it[Keys.COMMIT_AMOUNT_CENTS] = value }
    }

    suspend fun setThemeId(value: String) {
        context.dataStore.edit { it[Keys.THEME_ID] = value }
    }

    suspend fun setDailyLimitCents(value: Int) {
        context.dataStore.edit { it[Keys.DAILY_LIMIT_CENTS] = value }
    }

    suspend fun setSoundEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = value }
    }

    suspend fun setHapticsEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = value }
    }

    suspend fun setOnboardingSeen(value: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_SEEN] = value }
    }

    suspend fun setLastSpinDay(value: String) {
        context.dataStore.edit { it[Keys.LAST_SPIN_DAY] = value }
    }

    companion object {
        const val DEFAULT_COMMIT_CENTS: Int = 200            // $2
        const val DEFAULT_DAILY_LIMIT_CENTS: Int = 2_000      // $20
        const val DEFAULT_THEME_ID: String = "classic_gold"
    }
}
