package com.diengcyber.jamsekolah.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.diengcyber.jamsekolah.data.db.dao.JampelDao
import com.diengcyber.jamsekolah.data.db.entity.JampelDetailEntity
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity

@Database(
    entities = [JampelEntity::class, JampelDetailEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun jampelDao(): JampelDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "jam_sekolah_db"
            ).build().also { INSTANCE = it }
        }
    }
}
