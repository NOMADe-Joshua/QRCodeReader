package com.example.labqrscanner.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ScanRepository(context: Context) {

    private val dbHelper = ScanDbHelper(context)

    suspend fun addScan(
        uniqueId: String,
        status: ScanStatus,
        comment: String = "",
        location: String = "",
        batch: String = ""
    ): Unit = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        val dateIso = now.toLocalDate().format(ISO_DATE_FORMAT)
        val dateDisplay = now.toLocalDate().format(DISPLAY_DATE_FORMAT)
        val time = now.toLocalTime().format(TIME_FORMAT)
        dbHelper.insert(dateIso, dateDisplay, time, uniqueId, status, comment, location, batch)
    }

    suspend fun updateDetails(id: Long, comment: String, batch: String): Unit = withContext(Dispatchers.IO) {
        dbHelper.updateDetails(id, comment, batch)
    }

    suspend fun delete(id: Long): Unit = withContext(Dispatchers.IO) {
        dbHelper.delete(id)
    }

    suspend fun deleteWithStatuses(statuses: Collection<ScanStatus>): Unit = withContext(Dispatchers.IO) {
        dbHelper.deleteWithStatuses(statuses)
    }

    suspend fun getAll(): List<ScanRecord> = withContext(Dispatchers.IO) {
        dbHelper.getAll()
    }

    companion object {
        val ISO_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val DISPLAY_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
