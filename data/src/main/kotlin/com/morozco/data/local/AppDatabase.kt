package com.morozco.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.morozco.data.local.entities.ImageEntity
import com.morozco.data.local.entities.RecentSearchEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@Database(entities = [ImageEntity::class, RecentSearchEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun imageDao(): ImageDao

    abstract fun recentSearchDao(): RecentSearchDao

    companion object {
        private var instance: AppDatabase? = null
        private const val DB_NAME = "images.db"

        /** v2 adds recent searches. Saved GIFs are untouched. */
        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `recent_searches` (`query` TEXT NOT NULL COLLATE NOCASE, " +
                            "`searched_at` INTEGER NOT NULL, PRIMARY KEY(`query`))",
                    )
                }
            }

        fun getDatabase(context: Context): AppDatabase {
            if (instance == null) {
                synchronized(AppDatabase::class.java) {
                    if (instance == null) {
                        instance =
                            Room
                                .databaseBuilder(
                                    context.applicationContext,
                                    AppDatabase::class.java,
                                    DB_NAME,
                                ).allowMainThreadQueries()
                                .addMigrations(MIGRATION_1_2)
                                .fallbackToDestructiveMigration(false)
                                .addCallback(
                                    object : Callback() {
                                        override fun onCreate(db: SupportSQLiteDatabase) {
                                            super.onCreate(db)
                                            GlobalScope.launch(Dispatchers.IO) { rebuildDB(instance) }
                                        }
                                    },
                                ).build()
                    }
                }
            }

            return instance!!
        }
    }
}
