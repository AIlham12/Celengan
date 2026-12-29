package com.celengan.app.data.backup

import android.content.Context
import android.net.Uri
import com.celengan.app.data.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate

class CsvExporter(
    private val context: Context,
    private val transactionRepository: TransactionRepository,
) {
    suspend fun exportToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val transactions = transactionRepository.observeAll().first()
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: error("Tidak bisa membuka lokasi file untuk menyimpan CSV.")

            outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                // UTF-8 BOM agar Microsoft Excel menampilkan karakter Indonesia dengan rapi
                writer.write('\uFEFF'.code)
                writer.appendLine("Tanggal,Jenis,Kategori,Nominal,Catatan,Status Kategori")
                transactions.forEach { tx ->
                    val date = LocalDate.ofEpochDay(tx.dateEpochDay).toString()
                    val status = if (tx.categoryArchived) "Diarsipkan" else "Aktif"
                    writer.appendLine(
                        listOf(
                            date,
                            tx.type.label,
                            tx.categoryName,
                            tx.amount.toString(),
                            tx.note,
                            status,
                        ).joinToString(",") { escapeCsv(it) },
                    )
                }
            }
            transactions.size
        }
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
