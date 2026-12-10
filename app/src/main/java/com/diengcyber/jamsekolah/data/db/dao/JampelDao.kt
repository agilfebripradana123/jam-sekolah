package com.diengcyber.jamsekolah.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.diengcyber.jamsekolah.data.db.entity.JampelDetailEntity
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity
import com.diengcyber.jamsekolah.data.db.model.JampelWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface JampelDao {
    @Transaction
    @Query("SELECT * FROM jampel WHERE hari = :hari ORDER BY jam_mulai ASC")
    fun observeByHari(hari: String): Flow<List<JampelWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJampel(jampel: JampelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetails(details: List<JampelDetailEntity>)

    @Query("UPDATE jampel SET audio_uri = :audioUri WHERE id = :id")
    suspend fun updateAudioUri(id: Long, audioUri: String?)

    @Query("SELECT COUNT(*) FROM jampel")
    suspend fun countJampel(): Int

    @Query("DELETE FROM jampel_detail")
    suspend fun deleteAllDetails()

    @Query("DELETE FROM jampel")
    suspend fun deleteAllJampel()

    @Query("DELETE FROM jampel WHERE id = :id")
    suspend fun deleteJampel(id: Long)
}
