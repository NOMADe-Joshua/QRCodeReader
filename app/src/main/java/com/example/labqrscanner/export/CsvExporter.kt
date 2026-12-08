package com.example.labqrscanner.export

import com.example.labqrscanner.data.ScanRecord

object CsvExporter {

    private const val DELIMITER = ";"
    private const val LINE_END = "\r\n"

    /** Every export has the location; the batch belongs to inventory scans only. */
    fun toCsv(records: List<ScanRecord>, inventory: Boolean): String {
        val builder = StringBuilder()
        builder.append("Date").append(DELIMITER)
            .append("Time").append(DELIMITER)
            .append("Unique ID").append(DELIMITER)
            .append("Status").append(DELIMITER)
            .append("Location").append(DELIMITER)
        if (inventory) {
            builder.append("Batch").append(DELIMITER)
        }
        builder.append("Comment").append(LINE_END)

        records.forEach { record ->
            builder.append(escape(record.dateDisplay)).append(DELIMITER)
                .append(escape(record.time)).append(DELIMITER)
                .append(escape(record.uniqueId)).append(DELIMITER)
                .append(escape(record.status.label)).append(DELIMITER)
                .append(escape(record.location)).append(DELIMITER)
            if (inventory) {
                builder.append(escape(record.batch)).append(DELIMITER)
            }
            builder.append(escape(record.comment)).append(LINE_END)
        }
        return builder.toString()
    }

    /** Comments are free text and may contain the delimiter, quotes or line breaks. */
    private fun escape(value: String): String {
        val needsQuoting = value.any { it == ';' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuoting) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
