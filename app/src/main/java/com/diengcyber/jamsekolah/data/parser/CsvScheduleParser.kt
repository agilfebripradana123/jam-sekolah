package com.diengcyber.jamsekolah.data.parser

import android.content.Context
import android.net.Uri
import com.diengcyber.jamsekolah.data.db.dao.JampelDao
import com.diengcyber.jamsekolah.data.db.entity.JampelDetailEntity
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

data class ImportSummary(
    val jumlahSesi: Int,
    val jumlahDetail: Int,
    val infoText: String? = null
)

object CsvScheduleParser {

    private data class GroupKey(
        val hari: String,
        val jamMulai: String,
        val jamSelesai: String,
        val keterangan: String
    )

    suspend fun importFromInputStream(
        inputStream: InputStream,
        dao: JampelDao,
        replaceExisting: Boolean = true
    ): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val lines = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
                .readLines()
                .mapIndexed { index, s -> if (index == 0) s.removePrefix("\uFEFF").trim() else s.trim() }
                .filter { it.isNotEmpty() }

            require(lines.isNotEmpty()) { "File CSV kosong." }

            var infoText: String? = null
            val dataLines = mutableListOf<String>()
            for (line in lines) {
                if (line.lowercase().startsWith("#info")) {
                    val infoDelimiter = if (line.count { it == ';' } > line.count { it == ',' } && !line.contains(",\"")) ';' else ','
                    val cols = splitCsvLine(line, infoDelimiter)
                    val parsedInfo = cols.getOrNull(1)?.trim().orEmpty()
                    if (parsedInfo.isNotEmpty()) {
                        infoText = parsedInfo
                    }
                } else {
                    dataLines.add(line)
                }
            }

            require(dataLines.isNotEmpty()) { "Header CSV tidak ditemukan." }

            val headerLine = dataLines.first()
            val delimiter = if (headerLine.count { it == ';' } > headerLine.count { it == ',' }) ';' else ','
            val headers = splitCsvLine(headerLine, delimiter).map { it.trim().lowercase() }

            val expected = listOf("hari", "jam_mulai", "jam_selesai", "keterangan", "kelas", "mapel", "guru")
            require(headers.size >= 7 && expected.indices.all { headers[it] == expected[it] }) {
                "Format header CSV tidak sesuai. Gunakan: hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru"
            }

            val grouped = linkedMapOf<GroupKey, MutableList<Triple<String, String, String>>>()

            for (line in dataLines.drop(1)) {
                val cols = splitCsvLine(line, delimiter)
                if (cols.size < 4) continue

                val hari = cols[0].trim()
                val jamMulai = cols[1].trim()
                val jamSelesai = cols[2].trim()
                val keterangan = cols[3].trim()
                if (hari.isEmpty() || jamMulai.isEmpty() || jamSelesai.isEmpty()) continue

                val key = GroupKey(hari, jamMulai, jamSelesai, keterangan)
                val details = grouped.getOrPut(key) { mutableListOf() }

                val kelas = cols.getOrNull(4)?.trim().orEmpty()
                val mapel = cols.getOrNull(5)?.trim().orEmpty()
                val guru = cols.getOrNull(6)?.trim().orEmpty()

                if ((kelas.isNotEmpty() && kelas != "-") || (mapel.isNotEmpty() && mapel != "-")) {
                    details.add(Triple(kelas, mapel, guru))
                }
            }

            if (replaceExisting) {
                dao.deleteAllDetails()
                dao.deleteAllJampel()
            }

            var totalDetail = 0
            for ((key, detailTriples) in grouped) {
                val jampelId = dao.insertJampel(
                    JampelEntity(
                        hari = key.hari,
                        jamMulai = key.jamMulai,
                        jamSelesai = key.jamSelesai,
                        keterangan = key.keterangan
                    )
                )
                if (detailTriples.isNotEmpty()) {
                    val detailEntities = detailTriples.map { (kelas, mapel, guru) ->
                        JampelDetailEntity(
                            idJampel = jampelId,
                            mapel = mapel,
                            guru = guru,
                            kelas = kelas
                        )
                    }
                    dao.insertDetails(detailEntities)
                    totalDetail += detailEntities.size
                }
            }

            ImportSummary(jumlahSesi = grouped.size, jumlahDetail = totalDetail, infoText = infoText)
        }
    }

    suspend fun seedFromAssetsIfEmpty(context: Context, dao: JampelDao): String? {
        return withContext(Dispatchers.IO) {
            if (dao.countJampel() == 0) {
                context.assets.open("template_jadwal.csv").use { stream ->
                    importFromInputStream(stream, dao, replaceExisting = false).getOrNull()?.infoText
                }
            } else {
                null
            }
        }
    }

    suspend fun exportTemplateToUri(
        context: Context,
        targetUri: Uri,
        runningText: String? = null
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val templateLines = context.assets.open("template_jadwal.csv").bufferedReader(Charsets.UTF_8).use {
                    it.readLines()
                }
                context.contentResolver.openOutputStream(targetUri)?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                    val info = runningText?.trim()
                    if (!info.isNullOrEmpty()) {
                        writer.appendLine("#info,\"${info.replace("\"", "\"\"")}\"")
                        templateLines.filterNot { it.trimStart().lowercase().startsWith("#info") }
                            .forEach { writer.appendLine(it) }
                    } else {
                        templateLines.forEach { writer.appendLine(it) }
                    }
                } ?: error("Gagal membuka file tujuan untuk menulis template.")
                Unit
            }
        }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }
}
