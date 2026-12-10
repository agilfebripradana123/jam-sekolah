package com.diengcyber.jamsekolah.data.db.model

import androidx.room.Embedded
import androidx.room.Relation
import com.diengcyber.jamsekolah.data.db.entity.JampelDetailEntity
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity

class JampelWithDetails(
    @Embedded val jampel: JampelEntity,
    @Relation(parentColumn = "id", entityColumn = "id_jampel")
    val details: List<JampelDetailEntity>
)
