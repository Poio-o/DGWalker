package com.alanturing.dgwalker.core.data.local.db

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.alanturing.dgwalker.core.data.local.db.dao.DigimonDao
import com.alanturing.dgwalker.core.data.local.db.dao.IncubatorDao
import com.alanturing.dgwalker.core.data.local.db.dao.ItemDao
import com.alanturing.dgwalker.core.data.local.db.dao.PendingWalkSyncDao
import com.alanturing.dgwalker.core.data.local.db.entities.LocalDigimonEntity
import com.alanturing.dgwalker.core.data.local.db.entities.LocalIncubatorSlotEntity
import com.alanturing.dgwalker.core.data.local.db.entities.LocalItemEntity
import com.alanturing.dgwalker.core.data.local.db.entities.PendingWalkSyncEntity

@Database(
    entities = [
        LocalDigimonEntity::class,
        LocalItemEntity::class,
        LocalIncubatorSlotEntity::class,
        PendingWalkSyncEntity::class
    ],
    version = 3,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun digimonDao(): DigimonDao
    abstract fun itemDao(): ItemDao
    abstract fun incubatorDao(): IncubatorDao
    abstract fun pendingWalkSyncDao(): PendingWalkSyncDao

    companion object {
        const val DATABASE_NAME = "dgwalker_database.db"
    }
}