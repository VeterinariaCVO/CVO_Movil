package me.cvo.movil.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cvo_session")

class SessionManager(private val context: Context) {

    companion object {
        private val TOKEN = stringPreferencesKey("token")
        private val ROLE_ID = intPreferencesKey("role_id")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN] }
    val roleFlow: Flow<Int?> = context.dataStore.data.map { it[ROLE_ID] }
    val userNameFlow: Flow<String?> = context.dataStore.data.map { it[USER_NAME] }
    val userEmailFlow: Flow<String?> = context.dataStore.data.map { it[USER_EMAIL] }

    suspend fun getToken(): String? = tokenFlow.first()
    suspend fun getRoleId(): Int? = roleFlow.first()
    suspend fun getUserName(): String? = userNameFlow.first()
    suspend fun getUserEmail(): String? = userEmailFlow.first()

    suspend fun saveSession(
        token: String,
        roleId: Int,
        userName: String,
        userEmail: String
    ) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[ROLE_ID] = roleId
            it[USER_NAME] = userName
            it[USER_EMAIL] = userEmail
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}