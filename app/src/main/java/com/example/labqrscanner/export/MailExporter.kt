package com.example.labqrscanner.export

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.labqrscanner.data.ScanRecord
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object MailExporter {

    /** Excel (Windows and Mac) only detects UTF-8 in a CSV when the file starts with a BOM. */
    private val UTF8_BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())

    fun shareAsCsv(
        context: Context,
        records: List<ScanRecord>,
        range: ExportRange,
        statusFilter: StatusFilter
    ) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val file = File(exportsDir, "qr_scans_${range.fileSuffix}_${statusFilter.fileSuffix}_$timestamp.csv")

        val csv = CsvExporter.toCsv(records, inventory = statusFilter == StatusFilter.INVENTORY)
        FileOutputStream(file).use { stream ->
            // The BOM is only needed for characters beyond ASCII (umlauts, µ, ...), and
            // apps that do not expect it, such as Google Sheets on Android, show it as
            // "ï»¿" in front of the first header. Plain ASCII reads the same either way.
            if (csv.any { it.code > 0x7F }) stream.write(UTF8_BOM)
            stream.write(csv.toByteArray(Charsets.UTF_8))
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val selection = "${range.label} / ${statusFilter.label}"

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            // FLAG_GRANT_READ_URI_PERMISSION only covers the intent's data and
            // clipData, not EXTRA_STREAM. Without this the share sheet cannot read
            // the file to show a preview, and some receivers get no read access.
            clipData = ClipData.newUri(context.contentResolver, file.name, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Lab QR scan export ($selection)")
            putExtra(
                Intent.EXTRA_TEXT,
                buildString {
                    append("Attached: ").append(records.size).append(" scan record(s).\n\n")
                    append("Time range: ").append(range.label).append('\n')
                    append("Statuses: ").append(statusFilter.description)
                }
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Send scan export via"))
    }
}
