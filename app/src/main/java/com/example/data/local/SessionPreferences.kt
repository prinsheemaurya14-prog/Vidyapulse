package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PortalRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "vidyapulse_session")

data class SessionState(
    val activePortal: PortalRole = PortalRole.STUDENT,
    val loggedInTeacherId: String? = null,
    val isAdminLoggedIn: Boolean = false,
    val studentName: String = "Aarav Verma"
)

class SessionPreferences(private val context: Context) {

    private object Keys {
        val ACTIVE_PORTAL = stringPreferencesKey("active_portal")
        val TEACHER_ID = stringPreferencesKey("teacher_id")
        val ADMIN_LOGGED_IN = booleanPreferencesKey("admin_logged_in")
        val STUDENT_NAME = stringPreferencesKey("student_name")
    }

    val sessionFlow: Flow<SessionState> = context.dataStore.data.map { prefs ->
        val portal = runCatching {
            PortalRole.valueOf(prefs[Keys.ACTIVE_PORTAL] ?: PortalRole.STUDENT.name)
        }.getOrDefault(PortalRole.STUDENT)

        SessionState(
            activePortal = portal,
            loggedInTeacherId = prefs[Keys.TEACHER_ID]?.takeIf { it.isNotBlank() },
            isAdminLoggedIn = prefs[Keys.ADMIN_LOGGED_IN] ?: false,
            studentName = prefs[Keys.STUDENT_NAME]?.takeIf { it.isNotBlank() } ?: "Aarav Verma"
        )
    }

    suspend fun setActivePortal(portal: PortalRole) {
        context.dataStore.edit { it[Keys.ACTIVE_PORTAL] = portal.name }
    }

    suspend fun setTeacherSession(teacherId: String?) {
        context.dataStore.edit {
            if (teacherId.isNullOrBlank()) it.remove(Keys.TEACHER_ID)
            else it[Keys.TEACHER_ID] = teacherId
        }
    }

    suspend fun setAdminLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { it[Keys.ADMIN_LOGGED_IN] = loggedIn }
    }

    suspend fun setStudentName(name: String) {
        context.dataStore.edit { it[Keys.STUDENT_NAME] = name.trim().ifEmpty { "Aarav Verma" } }
    }
}
