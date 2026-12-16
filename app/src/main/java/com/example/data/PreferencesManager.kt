package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ncert_hub_prefs")

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    HI("hi", "हिंदी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val adminPin: String = "1234",
    val dailyGoalChapters: Int = 2,
    val streakDays: Int = 1,
    val lastStudyDay: String = "",
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_STUDY_DAY = stringPreferencesKey("last_study_day")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            adminPin = prefs[Keys.ADMIN_PIN] ?: "1234",
            dailyGoalChapters = prefs[Keys.DAILY_GOAL] ?: 2,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            lastStudyDay = prefs[Keys.LAST_STUDY_DAY] ?: "",
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAdminPin(newPin: String) {
        context.dataStore.edit { it[Keys.ADMIN_PIN] = newPin }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(1, 10) }
    }

    suspend fun recordStudyActivity() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .format(Date(System.currentTimeMillis() - 86_400_000L))
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_STUDY_DAY] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            when (last) {
                today -> { /* already counted */ }
                yesterday -> {
                    prefs[Keys.STREAK_DAYS] = (currentStreak + 1).coerceAtLeast(1)
                    prefs[Keys.LAST_STUDY_DAY] = today
                }
                else -> {
                    prefs[Keys.STREAK_DAYS] = 1
                    prefs[Keys.LAST_STUDY_DAY] = today
                }
            }
        }
    }
}
