package com.diengcyber.jamsekolah.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jampel")
data class JampelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hari: String,
    @ColumnInfo(name = "jam_mulai") val jamMulai: String,
    @ColumnInfo(name = "jam_selesai") val jamSelesai: String,
    val keterangan: String,
    @ColumnInfo(name = "audio_uri") val audioUri: String? = null
)
