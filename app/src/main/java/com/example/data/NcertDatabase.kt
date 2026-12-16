package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudyClassEntity::class,
        SubjectEntity::class,
        ChapterEntity::class,
        QuestionEntity::class,
        McqEntity::class,
        BookmarkEntity::class,
        RecentViewEntity::class,
        CompletedChapterEntity::class,
        QuizAttemptEntity::class,
        RecentSearchEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class NcertDatabase : RoomDatabase() {
    abstract fun ncertDao(): NcertDao

    companion object {
        @Volatile
        private var INSTANCE: NcertDatabase? = null

        fun getInstance(context: Context): NcertDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NcertDatabase::class.java,
                    "ncert_notes_hub.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
