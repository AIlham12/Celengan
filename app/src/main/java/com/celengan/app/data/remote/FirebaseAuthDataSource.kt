package com.celengan.app.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

data class AuthUser(
    val uid: String,
    val email: String?,
)

class FirebaseAuthDataSource(private val context: Context) {

    fun isConfigured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    private fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    fun currentUser(): AuthUser? {
        if (!isConfigured()) return null
        val user = auth().currentUser ?: return null
        return AuthUser(uid = user.uid, email = user.email)
    }

    suspend fun signIn(email: String, password: String): Result<AuthUser> = runCatching {
        check(isConfigured()) {
            "Firebase belum dikonfigurasi. Tambahkan google-services.json ke folder app/ lalu build ulang."
        }
        val result = auth().signInWithEmailAndPassword(email.trim(), password).await()
        val user = checkNotNull(result.user) { "Gagal masuk. Silakan coba lagi." }
        AuthUser(uid = user.uid, email = user.email)
    }

    suspend fun signUp(email: String, password: String): Result<AuthUser> = runCatching {
        check(isConfigured()) {
            "Firebase belum dikonfigurasi. Tambahkan google-services.json ke folder app/ lalu build ulang."
        }
        val result = auth().createUserWithEmailAndPassword(email.trim(), password).await()
        val user = checkNotNull(result.user) { "Gagal mendaftar. Silakan coba lagi." }
        AuthUser(uid = user.uid, email = user.email)
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        check(isConfigured()) {
            "Firebase belum dikonfigurasi. Tambahkan google-services.json ke folder app/ lalu build ulang."
        }
        auth().sendPasswordResetEmail(email.trim()).await()
    }

    fun signOut() {
        if (isConfigured()) {
            auth().signOut()
        }
    }
}
