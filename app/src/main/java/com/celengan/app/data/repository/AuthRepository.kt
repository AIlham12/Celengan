package com.celengan.app.data.repository

import com.celengan.app.data.remote.AuthUser
import com.celengan.app.data.remote.FirebaseAuthDataSource
import com.celengan.app.data.session.SessionManager
import com.celengan.app.data.sync.SyncManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthState(
    val user: AuthUser? = null,
    val isFirebaseConfigured: Boolean = false,
)

class AuthRepository(
    private val authDataSource: FirebaseAuthDataSource,
    private val sessionManager: SessionManager,
    private val categoryRepository: CategoryRepository,
    private val syncManager: SyncManager,
) {
    private val _authState = MutableStateFlow(
        AuthState(
            user = authDataSource.currentUser(),
            isFirebaseConfigured = authDataSource.isConfigured(),
        ),
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val isFirebaseConfigured: Boolean
        get() = authDataSource.isConfigured()

    init {
        val existingUser = authDataSource.currentUser()
        if (existingUser != null) {
            sessionManager.setActiveUser(existingUser.uid)
        }
    }

    suspend fun signIn(email: String, password: String): Result<AuthUser> =
        authDataSource.signIn(email, password).onSuccess { user ->
            // Sesuai keputusan Tahap 1: data lokal_default tidak dipindahkan ke akun Firebase
            sessionManager.setActiveUser(user.uid)
            categoryRepository.ensureDefaultCategories()
            _authState.value = AuthState(user = user, isFirebaseConfigured = true)
            syncManager.enqueueOneTimeSync()
        }

    suspend fun signUp(email: String, password: String): Result<AuthUser> =
        authDataSource.signUp(email, password).onSuccess { user ->
            sessionManager.setActiveUser(user.uid)
            categoryRepository.ensureDefaultCategories()
            _authState.value = AuthState(user = user, isFirebaseConfigured = true)
            syncManager.enqueueOneTimeSync()
        }

    suspend fun sendPasswordReset(email: String): Result<Unit> =
        authDataSource.sendPasswordReset(email)

    fun signOut() {
        authDataSource.signOut()
        sessionManager.setActiveUser(SessionManager.LOCAL_DEFAULT_USER_ID)
        _authState.value = AuthState(user = null, isFirebaseConfigured = authDataSource.isConfigured())
    }
}
