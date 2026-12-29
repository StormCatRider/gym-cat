/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — data/db/GymDatabase.kt                       ║
║ Creates the database file "gymcat.db" on the phone and lists all   ║
║ its tables. When a table or column is added, the version goes up   ║
║ and a "migration" adds it without touching your data:              ║
║   version 1 → first release                                        ║
║   version 2 → "posts" table (your timeline, app 1.3.0)             ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WorkoutEntity::class, SetEntity::class, RoutineEntity::class, RoutineItemEntity::class,
        CustomExerciseEntity::class, ExercisePrefEntity::class, MeasureEntity::class, PhotoEntity::class,
        ProgramStateEntity::class, BadgeEntity::class, LadderEntity::class, PostEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao

    companion object {
        /** 1 → 2: only ADDS the posts table. Must match PostEntity exactly, or Room refuses to open. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `posts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `workoutId` INTEGER NOT NULL, `text` TEXT NOT NULL, `photo` TEXT NOT NULL, `created` INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_posts_workoutId` ON `posts` (`workoutId`)")
            }
        }

        fun create(context: Context): GymDatabase =
            Room.databaseBuilder(context, GymDatabase::class.java, "gymcat.db").addMigrations(MIGRATION_1_2).build()
    }
}
