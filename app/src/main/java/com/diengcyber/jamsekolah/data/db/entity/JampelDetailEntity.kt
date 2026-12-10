package com.diengcyber.jamsekolah.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "jampel_detail",
    foreignKeys = [
        ForeignKey(
            entity = JampelEntity::class,
            parentColumns = ["id"],
            childColumns = ["id_jampel"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["id_jampel"])]
)
data class JampelDetailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "id_jampel") val idJampel: Long,
    val mapel: String,
    val guru: String,
    val kelas: String
)
