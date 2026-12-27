package com.example.kasku.data.local

import android.content.Context
import com.example.kasku.data.model.TransaksiDto
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CsvReportHelper(context: Context) {

    private val reportDir = File(context.applicationContext.filesDir, "laporan_csv").apply {
        if (!exists()) mkdirs()
    }

    fun saveReport(items: List<TransaksiDto>): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(reportDir, "laporan_$timestamp.csv")
        val sb = StringBuilder()
        sb.appendLine("tanggal,jenis,kategori,dompet,nominal,catatan")
        items.forEach { t ->
            sb.appendLine(
                listOf(
                    escapeCsv(t.tanggal),
                    escapeCsv(t.jenis),
                    escapeCsv(t.namaKategori),
                    escapeCsv(t.namaDompet),
                    t.nominal.toLong().toString(),
                    escapeCsv(t.catatan ?: "")
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun listReports(): List<File> {
        return reportDir.listFiles { file -> file.isFile && file.name.endsWith(".csv") }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    fun readReportRows(file: File): List<List<String>> {
        if (!file.exists()) return emptyList()
        return file.readLines(Charsets.UTF_8)
            .filter { it.isNotBlank() }
            .map { parseCsvLine(it) }
    }

    fun deleteReport(file: File): Boolean {
        return if (file.exists()) file.delete() else false
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\n", " ").replace("\r", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}