package com.example.calmpulse.model

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** One instance per process, shared by the screen and the background service. */
private val Context.settings: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Keeps the chosen [Sensitivity] on the phone (Jetpack DataStore). Only this one word is stored. */
object SensitivityStore {
    private val KEY = stringPreferencesKey("sensitivity")

    /** The current choice and every later change. A damaged or unreadable file gives the default. */
    fun sensitivity(context: Context): Flow<Sensitivity> = context.applicationContext.settings.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { Sensitivity.fromName(it[KEY]) }

    suspend fun set(context: Context, sensitivity: Sensitivity) {
        context.applicationContext.settings.edit { it[KEY] = sensitivity.name }
    }
}
