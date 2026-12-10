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
    val jumlahDetail: Int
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
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            require(lines.isNotEmpty()) { "File CSV kosong." }

            val headerLine = lines.first().removePrefix("\uFEFF")
            val delimiter = if (headerLine.count { it == ';' } > headerLine.count { it == ',' }) ';' else ','
            val headers = splitCsvLine(headerLine, delimiter).map { it.trim().lowercase() }

            val expected = listOf("hari", "jam_mulai", "jam_selesai", "keterangan", "kelas", "mapel", "guru")
            require(headers.size >= 7 && expected.indices.all { headers[it] == expected[it] }) {
                "Format header CSV tidak sesuai. Gunakan: hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru"
            }

            val grouped = linkedMapOf<GroupKey, MutableList<Triple<String, String, String>>>()

            for (line in lines.drop(1)) {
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

            ImportSummary(jumlahSesi = grouped.size, jumlahDetail = totalDetail)
        }
    }

    suspend fun seedFromAssetsIfEmpty(context: Context, dao: JampelDao) {
        withContext(Dispatchers.IO) {
            if (dao.countJampel() == 0) {
                context.assets.open("template_jadwal.csv").use { stream ->
                    importFromInputStream(stream, dao, replaceExisting = false)
                }
            }
        }
    }

    suspend fun exportTemplateToUri(context: Context, targetUri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("template_jadwal.csv").use { input ->
                    context.contentResolver.openOutputStream(targetUri)?.use { output ->
                        input.copyTo(output)
                    } ?: error("Gagal membuka file tujuan untuk menulis template.")
                }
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
