package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BatchEntity::class,
        BannerEntity::class,
        TeacherEntity::class,
        LiveClassEntity::class,
        LiveChatMessageEntity::class,
        RecordedLectureEntity::class,
        StudyNoteEntity::class,
        AnnouncementEntity::class,
        EnrollmentEntity::class,
        TeacherApplicationEntity::class,
        PollVoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun batchDao(): BatchDao
    abstract fun bannerDao(): BannerDao
    abstract fun teacherDao(): TeacherDao
    abstract fun liveClassDao(): LiveClassDao
    abstract fun liveChatDao(): LiveChatDao
    abstract fun recordedLectureDao(): RecordedLectureDao
    abstract fun studyNoteDao(): StudyNoteDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun enrollmentDao(): EnrollmentDao
    abstract fun teacherApplicationDao(): TeacherApplicationDao
    abstract fun pollVoteDao(): PollVoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vidyapulse_edtech.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
