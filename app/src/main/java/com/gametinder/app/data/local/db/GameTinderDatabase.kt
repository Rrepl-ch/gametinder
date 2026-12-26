package com.gametinder.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SwipedGameEntity::class,
        SteamOwnedGameEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GameTinderDatabase : RoomDatabase() {
    abstract fun swipedGameDao(): SwipedGameDao
    abstract fun steamOwnedGameDao(): SteamOwnedGameDao

    companion object {
        const val DB_NAME = "gametinder.db"
    }
}
