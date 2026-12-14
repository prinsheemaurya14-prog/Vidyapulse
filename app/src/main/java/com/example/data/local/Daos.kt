package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BatchDao {
    @Query("SELECT * FROM batches ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BatchEntity>>

    @Query("SELECT COUNT(*) FROM batches")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(batch: BatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(batches: List<BatchEntity>)

    @Query("DELETE FROM batches WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BannerDao {
    @Query("SELECT * FROM banners ORDER BY sortOrder ASC, createdAt DESC")
    fun observeAll(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(banner: BannerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(banners: List<BannerEntity>)

    @Query("DELETE FROM banners WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TeacherDao {
    @Query("SELECT * FROM teachers ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TeacherEntity?

    @Query("SELECT COUNT(*) FROM teachers")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(teacher: TeacherEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(teachers: List<TeacherEntity>)

    @Query("DELETE FROM teachers WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface LiveClassDao {
    @Query("SELECT * FROM live_classes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<LiveClassEntity>>

    @Query("SELECT * FROM live_classes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LiveClassEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(liveClass: LiveClassEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(liveClasses: List<LiveClassEntity>)

    @Query("DELETE FROM live_classes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface LiveChatDao {
    @Query("SELECT * FROM live_chat_messages ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<LiveChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(message: LiveChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(messages: List<LiveChatMessageEntity>)

    @Query("UPDATE live_chat_messages SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean)
}

@Dao
interface RecordedLectureDao {
    @Query("SELECT * FROM recorded_lectures ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RecordedLectureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(lecture: RecordedLectureEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(lectures: List<RecordedLectureEntity>)

    @Query("DELETE FROM recorded_lectures WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface StudyNoteDao {
    @Query("SELECT * FROM study_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StudyNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: StudyNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(notes: List<StudyNoteEntity>)

    @Query("DELETE FROM study_notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(announcement: AnnouncementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(announcements: List<AnnouncementEntity>)
}

@Dao
interface EnrollmentDao {
    @Query("SELECT * FROM enrollments ORDER BY enrolledAt DESC")
    fun observeAll(): Flow<List<EnrollmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(enrollment: EnrollmentEntity)
}

@Dao
interface TeacherApplicationDao {
    @Query("SELECT * FROM teacher_applications ORDER BY appliedAt DESC")
    fun observeAll(): Flow<List<TeacherApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(application: TeacherApplicationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(applications: List<TeacherApplicationEntity>)
}

@Dao
interface PollVoteDao {
    @Query("SELECT * FROM poll_votes")
    fun observeAll(): Flow<List<PollVoteEntity>>

    @Query("SELECT * FROM poll_votes WHERE liveClassId = :liveClassId LIMIT 1")
    suspend fun getVoteForClass(liveClassId: String): PollVoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(vote: PollVoteEntity)

    @Query("DELETE FROM poll_votes WHERE liveClassId = :liveClassId")
    suspend fun clearForClass(liveClassId: String)
}
