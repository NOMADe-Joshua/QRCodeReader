package com.example.labqrscanner.data

data class ScanRecord(
    val id: Long,
    val dateDisplay: String,
    val dateIso: String,
    val time: String,
    val uniqueId: String,
    val status: ScanStatus,
    val comment: String = "",
    /** Raw content of the location QR code scanned for Moved to or in inventory; empty otherwise. */
    val location: String = "",
    /** Company-internal batch / lot number, typed in for codes that need one; empty otherwise. */
    val batch: String = ""
)
