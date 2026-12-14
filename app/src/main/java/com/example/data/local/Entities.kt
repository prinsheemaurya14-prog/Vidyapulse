package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey val id: String,
    val title: String,
    val examTag: String,
    val description: String,
    val posterUri: String,
    val originalPriceInr: Int,
    val discountedPriceInr: Int,
    val startDate: String,
    val assignedTeacherIdsCsv: String,
    val assignedTeacherNamesCsv: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val imageUri: String,
    val targetBatchId: String = "",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey val id: String,
    val password: String,
    val name: String,
    val phone: String,
    val subject: String,
    val qualification: String,
    val experience: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "live_classes")
data class LiveClassEntity(
    @PrimaryKey val id: String,
    val batchId: String,
    val batchTitle: String,
    val subject: String,
    val topic: String,
    val teacherId: String,
    val teacherName: String,
    val mode: String, // "WEBRTC_ROOM" or "YOUTUBE"
    val roomCode: String,
    val streamUrl: String,
    val scheduledTime: String,
    val status: String, // "LIVE", "UPCOMING", "ENDED"
    val activePollQuestion: String = "",
    val activePollOptionsCsv: String = "",
    val activePollVotesCsv: String = "0|0|0|0",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "live_chat_messages")
data class LiveChatMessageEntity(
    @PrimaryKey val id: String,
    val liveClassId: String,
    val senderName: String,
    val senderRole: String, // "STUDENT", "TEACHER", "ADMIN"
    val message: String,
    val isPinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "recorded_lectures")
data class RecordedLectureEntity(
    @PrimaryKey val id: String,
    val batchId: String,
    val subject: String,
    val topic: String,
    val teacherName: String,
    val videoUrl: String,
    val durationLabel: String,
    val dateLabel: String,
    val fromLiveClassId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey val id: String,
    val batchId: String,
    val subject: String,
    val title: String,
    val noteType: String, // "Notes" or "DPP"
    val fileUrlOrContent: String,
    val teacherName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val batchId: String,
    val title: String,
    val message: String,
    val authorName: String,
    val authorRole: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "enrollments")
data class EnrollmentEntity(
    @PrimaryKey val batchId: String,
    val studentName: String,
    val paymentRef: String,
    val amountPaidInr: Int,
    val enrolledAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "teacher_applications")
data class TeacherApplicationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val qualification: String,
    val subject: String,
    val experience: String,
    val demoVideoUrl: String,
    val status: String = "PENDING", // "PENDING", "APPROVED", "REJECTED"
    val generatedTeacherId: String = "",
    val appliedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "poll_votes")
data class PollVoteEntity(
    @PrimaryKey val liveClassId: String,
    val selectedOptionIndex: Int,
    val votedAt: Long = System.currentTimeMillis()
)
