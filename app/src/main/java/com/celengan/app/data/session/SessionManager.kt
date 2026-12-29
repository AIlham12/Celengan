package com.celengan.app.data.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Menyimpan userId aktif untuk memisahkan data lokal per akun.
 * Sebelum login Firebase (Tahap 5), menggunakan akun lokal default.
 */
class SessionManager {
    private val _activeUserId = MutableStateFlow(LOCAL_DEFAULT_USER_ID)
    val activeUserId: StateFlow<String> = _activeUserId.asStateFlow()

    val currentUserId: String
        get() = _activeUserId.value

    fun setActiveUser(userId: String) {
        _activeUserId.value = userId
    }

    companion object {
        const val LOCAL_DEFAULT_USER_ID = "local_default"
    }
}
