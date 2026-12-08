package com.example.traders.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.traders.core.constants.AppStrings
import java.io.File

/** Phone, WhatsApp, maps and CSV sharing helpers. */
object ShareUtils {

    private fun digits(phone: String) = phone.filter { it.isDigit() }

    fun call(context: Context, phone: String) {
        start(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${digits(phone)}")))
    }

    /** Opens WhatsApp chat with the message (adds 91 to 10-digit numbers, like the web). */
    fun whatsApp(context: Context, phone: String, message: String) {
        val number = digits(phone).let { if (it.length == 10) "91$it" else it }
        val url = "https://wa.me/$number?text=${Uri.encode(message)}"
        start(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun openMap(context: Context, location: String) {
        val url = "https://maps.google.com/?q=${Uri.encode(location)}"
        start(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    /** Writes rows to a CSV file and opens the share sheet (opens in Excel / Sheets). */
    fun shareCsv(context: Context, fileName: String, rows: List<List<String>>) {
        val dir = File(context.cacheDir, EXPORT_DIR).apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(rows.joinToString("\n") { row -> row.joinToString(",") { csvCell(it) } })
        val uri = FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = CSV_MIME
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        start(context, Intent.createChooser(intent, fileName))
    }

    private fun csvCell(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else value

    private fun start(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, AppStrings.NO_APP_FOUND, Toast.LENGTH_SHORT).show()
        }
    }

    private const val EXPORT_DIR = "exports"
    private const val AUTHORITY_SUFFIX = ".fileprovider"
    private const val CSV_MIME = "text/csv"
}
