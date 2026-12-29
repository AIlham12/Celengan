package com.celengan.app.core.navigation

object CelenganRoutes {
    const val LOGIN = "login"
    const val BERANDA = "beranda"
    const val RIWAYAT = "riwayat"
    const val ANGGARAN = "anggaran"
    const val LAPORAN = "laporan"
    const val TRANSACTION_ID_ARG = "id"
    const val TAMBAH_TRANSAKSI_PATTERN = "transaksi/form?id={$TRANSACTION_ID_ARG}"
    const val PENGATURAN = "pengaturan"
    const val KATEGORI = "kategori"

    fun addEditTransactionRoute(transactionId: String? = null): String =
        if (transactionId == null) "transaksi/form"
        else "transaksi/form?$TRANSACTION_ID_ARG=$transactionId"

    val bottomBarRoutes = setOf(BERANDA, RIWAYAT, ANGGARAN, LAPORAN)
}
