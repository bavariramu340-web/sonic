package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlaylistEntity::class, SongEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SonicDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao

    companion object {
        @Volatile
        private var INSTANCE: SonicDatabase? = null
        @Volatile
        private var INSTANCE_APP_HASH: Int = 0

        fun getInstance(context: Context): SonicDatabase {
            val appCtx = context.applicationContext
            val appHash = System.identityHashCode(appCtx)
            val existing = INSTANCE
            if (existing != null && INSTANCE_APP_HASH == appHash) {
                return existing
            }
            return synchronized(this) {
                val synced = INSTANCE
                if (synced != null && INSTANCE_APP_HASH == appHash) {
                    synced
                } else {
                    Room.databaseBuilder(
                        appCtx,
                        SonicDatabase::class.java,
                        "sonic_home.db"
                    ).build().also {
                        INSTANCE = it
                        INSTANCE_APP_HASH = appHash
                    }
                }
            }
        }
    }
}
