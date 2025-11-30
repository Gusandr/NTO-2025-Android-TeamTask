package ru.myitschool.work.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

val Context.dataStore by preferencesDataStore("auth_prefs")

class UserStore(private val context: Context) {

    private companion object {
        val CODE_KEY = stringPreferencesKey("auth_code")
    }

    val codeFlow: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[CODE_KEY] }

    suspend fun getCodeSnapshot(): String? {
        return codeFlow.firstOrNull()
    }

    suspend fun saveCode(code: String) {
        context.dataStore.edit { it[CODE_KEY] = code }
    }

    suspend fun clear() {
        context.dataStore.edit { it.remove(CODE_KEY) }
    }
}