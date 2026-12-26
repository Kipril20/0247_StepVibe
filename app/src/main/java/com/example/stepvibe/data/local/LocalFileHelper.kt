package com.example.stepvibe.data.local

import android.content.Context
import com.example.stepvibe.data.model.StepLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalFileHelper(private val context: Context) {
    private val reportsDir: File
        get() = File(context.filesDir, "stepvibe_reports").apply {
            if (!exists()) mkdirs()
        }

    fun exportStepLogsToCsv(logs: List<StepLog>): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(reportsDir, "stepvibe_report_$timestamp.csv")
        val content = buildString {
            appendLine("id_log,tanggal,jumlah_langkah,jarak_km,kalori_terbakar,catatan")
            logs.forEach { log ->
                val cleanNote = (log.catatan ?: "").replace(",", ";").replace("\n", " ")
                appendLine("${log.idLog},${log.tanggal},${log.jumlahLangkah},${log.jarakKm},${log.kaloriTerbakar},$cleanNote")
            }
        }
        file.writeText(content)
        return file
    }

    fun listReportFiles(): List<File> =
        reportsDir.listFiles()?.filter { it.isFile && it.extension == "csv" }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()

    fun readFileContent(file: File): String =
        if (file.exists()) file.readText() else ""
}