package com.example.labqrscanner.export

import com.example.labqrscanner.data.ScanRecord
import com.example.labqrscanner.data.ScanStatus

/**
 * Narrows an export to a subset of statuses. [ALL] is what you get when the
 * export is not split at all; the other entries are the split choices.
 */
enum class StatusFilter(
    val label: String,
    val description: String,
    val fileSuffix: String,
    val statuses: Set<ScanStatus>
) {
    ALL(
        label = "All records",
        description = "Opened, Trash and Used",
        fileSuffix = "all",
        statuses = ScanStatus.entries.toSet()
    ),
    OPENED_AND_TRASH(
        label = "Opened & Trash only",
        description = "Everything except used-up bottles",
        fileSuffix = "opened-trash",
        statuses = setOf(ScanStatus.OPENED, ScanStatus.TRASH)
    ),
    USED(
        label = "Used only",
        description = "Only bottles marked as used",
        fileSuffix = "used",
        statuses = setOf(ScanStatus.USED)
    );

    fun filter(records: List<ScanRecord>): List<ScanRecord> =
        if (this == ALL) records else records.filter { it.status in statuses }
}
