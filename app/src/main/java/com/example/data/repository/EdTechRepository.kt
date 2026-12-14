package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.*
import com.example.data.model.ApplicationStatus
import com.example.data.model.LiveMode
import com.example.data.model.LiveStatus
import com.example.data.model.SenderRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

class EdTechRepository(
    private val context: Context,
    private val db: AppDatabase,
    val sessionPreferences: SessionPreferences
) {
    private val seedMutex = Mutex()

    val batches: Flow<List<BatchEntity>> = db.batchDao().observeAll()
    val banners: Flow<List<BannerEntity>> = db.bannerDao().observeAll()
    val teachers: Flow<List<TeacherEntity>> = db.teacherDao().observeAll()
    val liveClasses: Flow<List<LiveClassEntity>> = db.liveClassDao().observeAll()
    val liveChatMessages: Flow<List<LiveChatMessageEntity>> = db.liveChatDao().observeAll()
    val recordedLectures: Flow<List<RecordedLectureEntity>> = db.recordedLectureDao().observeAll()
    val studyNotes: Flow<List<StudyNoteEntity>> = db.studyNoteDao().observeAll()
    val announcements: Flow<List<AnnouncementEntity>> = db.announcementDao().observeAll()
    val enrollments: Flow<List<EnrollmentEntity>> = db.enrollmentDao().observeAll()
    val teacherApplications: Flow<List<TeacherApplicationEntity>> = db.teacherApplicationDao().observeAll()
    val pollVotes: Flow<List<PollVoteEntity>> = db.pollVoteDao().observeAll()

    suspend fun seedDemoDataIfNeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            if (db.batchDao().count() > 0 || db.teacherDao().count() > 0) return@withLock

            val now = System.currentTimeMillis()
            val sampleTeachers = listOf(
                TeacherEntity(
                    id = "TCH101",
                    password = "PW101",
                    name = "Alakh Sharma",
                    phone = "9876543210",
                    subject = "Physics",
                    qualification = "B.Tech IIT Kanpur",
                    experience = "8 Years (JEE Top Rankers)",
                    isActive = true,
                    createdAt = now - 500000
                ),
                TeacherEntity(
                    id = "TCH102",
                    password = "PW102",
                    name = "Dr. Meera Nair",
                    phone = "9811223344",
                    subject = "Chemistry & Biology",
                    qualification = "Ph.D. Organic Chemistry",
                    experience = "6 Years (NEET Specialist)",
                    isActive = true,
                    createdAt = now - 400000
                )
            )
            db.teacherDao().upsertAll(sampleTeachers)

            val sampleBatches = listOf(
                BatchEntity(
                    id = "batch_lakshya_jee",
                    title = "Lakshya JEE 2026 Rankers",
                    examTag = "JEE Main & Adv",
                    description = "Complete Class 12 + 11 revision with daily LIVE classes, handwritten Kota notes, DPPs with video solutions, and Sunday mock tests.",
                    posterUri = "res:img_batch_lakshya",
                    originalPriceInr = 7999,
                    discountedPriceInr = 3499,
                    startDate = "15 Jan 2026",
                    assignedTeacherIdsCsv = "TCH101,TCH102",
                    assignedTeacherNamesCsv = "Alakh Sharma, Dr. Meera Nair",
                    isActive = true,
                    createdAt = now - 300000
                ),
                BatchEntity(
                    id = "batch_arjuna_neet",
                    title = "Arjuna NEET & Foundation",
                    examTag = "NEET UG",
                    description = "NCERT line-by-line mastery for Physics, Chemistry, and Biology with live doubt counters, 3D concept visualizations, and weekly AIATS.",
                    posterUri = "res:img_batch_arjuna",
                    originalPriceInr = 6499,
                    discountedPriceInr = 2799,
                    startDate = "22 Jan 2026",
                    assignedTeacherIdsCsv = "TCH102",
                    assignedTeacherNamesCsv = "Dr. Meera Nair",
                    isActive = true,
                    createdAt = now - 200000
                )
            )
            db.batchDao().upsertAll(sampleBatches)

            val sampleBanners = listOf(
                BannerEntity(
                    id = "banner_1",
                    title = "Lakshya JEE 2026 Batch",
                    subtitle = "Daily Live Classes, DPPs & Rank Booster Tests",
                    badgeText = "56% OFF • ADMISSIONS OPEN",
                    imageUri = "res:img_banner_jee",
                    targetBatchId = "batch_lakshya_jee",
                    sortOrder = 0,
                    createdAt = now - 200000
                ),
                BannerEntity(
                    id = "banner_2",
                    title = "Arjuna NEET Mastery",
                    subtitle = "NCERT Line-by-Line + Live Doubt Solving",
                    badgeText = "NEW BATCH STARTING SOON",
                    imageUri = "res:img_banner_foundation",
                    targetBatchId = "batch_arjuna_neet",
                    sortOrder = 1,
                    createdAt = now - 100000
                )
            )
            db.bannerDao().upsertAll(sampleBanners)

            val liveClass1 = LiveClassEntity(
                id = "live_demo_1",
                batchId = "batch_lakshya_jee",
                batchTitle = "Lakshya JEE 2026 Rankers",
                subject = "Physics",
                topic = "Electrostatics L-04: Gauss's Law & Flux Shortcuts",
                teacherId = "TCH101",
                teacherName = "Alakh Sharma",
                mode = LiveMode.WEBRTC_ROOM.name,
                roomCode = "VidyaPulse-Electrostatics-101",
                streamUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                scheduledTime = "Live Now • 05:00 PM",
                status = LiveStatus.LIVE.name,
                activePollQuestion = "Net electric flux through a closed cube enclosing charge +q at its center is:",
                activePollOptionsCsv = "q / ε₀|q / 6ε₀|6q / ε₀|Zero",
                activePollVotesCsv = "42|11|4|3",
                createdAt = now - 60000
            )
            val liveClass2 = LiveClassEntity(
                id = "live_demo_2",
                batchId = "batch_arjuna_neet",
                batchTitle = "Arjuna NEET & Foundation",
                subject = "Organic Chemistry",
                topic = "GOC L-02: Inductive Effect & Carbocation Stability",
                teacherId = "TCH102",
                teacherName = "Dr. Meera Nair",
                mode = LiveMode.YOUTUBE.name,
                roomCode = "VidyaPulse-GOC-102",
                streamUrl = "https://www.youtube.com/watch?v=5qap5aO4i9A",
                scheduledTime = "Today • 07:30 PM",
                status = LiveStatus.UPCOMING.name,
                createdAt = now - 30000
            )
            db.liveClassDao().upsertAll(listOf(liveClass1, liveClass2))

            val sampleChats = listOf(
                LiveChatMessageEntity(
                    id = "chat_1",
                    liveClassId = "live_demo_1",
                    senderName = "Alakh Sharma",
                    senderRole = SenderRole.TEACHER.name,
                    message = "Welcome Champions! Keep your formula notebook ready. Gauss's Law only depends on enclosed charge q_in!",
                    isPinned = true,
                    timestamp = now - 50000
                ),
                LiveChatMessageEntity(
                    id = "chat_2",
                    liveClassId = "live_demo_1",
                    senderName = "Rohan Gupta",
                    senderRole = SenderRole.STUDENT.name,
                    message = "Sir, what if the charge is placed on the corner of the cube?",
                    isPinned = false,
                    timestamp = now - 30000
                ),
                LiveChatMessageEntity(
                    id = "chat_3",
                    liveClassId = "live_demo_1",
                    senderName = "Ananya Singh",
                    senderRole = SenderRole.STUDENT.name,
                    message = "Awesome! Option A (q / ε₀) is crystal clear!",
                    isPinned = false,
                    timestamp = now - 15000
                )
            )
            db.liveChatDao().upsertAll(sampleChats)

            val sampleLectures = listOf(
                RecordedLectureEntity(
                    id = "rec_1",
                    batchId = "batch_lakshya_jee",
                    subject = "Physics",
                    topic = "Electrostatics L-03: Electric Dipole & Torque",
                    teacherName = "Alakh Sharma",
                    videoUrl = "https://www.youtube.com/watch?v=jfKfPfyJRdk",
                    durationLabel = "1h 18m",
                    dateLabel = "12 Dec 2026",
                    createdAt = now - 86400000L
                ),
                RecordedLectureEntity(
                    id = "rec_2",
                    batchId = "batch_arjuna_neet",
                    subject = "Biology",
                    topic = "Cell Cycle & Division L-01: Mitosis Mastery",
                    teacherName = "Dr. Meera Nair",
                    videoUrl = "https://www.youtube.com/watch?v=5qap5aO4i9A",
                    durationLabel = "1h 05m",
                    dateLabel = "11 Dec 2026",
                    createdAt = now - 172800000L
                )
            )
            db.recordedLectureDao().upsertAll(sampleLectures)

            val sampleNotes = listOf(
                StudyNoteEntity(
                    id = "note_1",
                    batchId = "batch_lakshya_jee",
                    subject = "Physics",
                    title = "Electrostatics Complete Formula Sheet & DPP-04",
                    noteType = "DPP",
                    fileUrlOrContent = """
                        VIDYAPULSE CLASS NOTES & DPP-04
                        Topic: Gauss's Law & Electric Flux
                        
                        1. Electric Flux: Φ = ∮ E · dA = q_enclosed / ε₀
                        2. Charge at center of cube: Total flux = q / ε₀; Flux per face = q / 6ε₀
                        3. Charge at corner of cube: Shared by 8 cubes → Flux through cube = q / 8ε₀
                        4. Infinite line charge (λ): E = λ / (2πε₀r)
                        5. Infinite plane sheet (σ): E = σ / (2ε₀)
                        
                        DPP Practice Questions:
                        Q1. A charge Q is placed at the center of a hemisphere. Find flux through the curved surface.
                        Q2. Find electric field inside a uniformly charged solid sphere at distance r < R.
                    """.trimIndent(),
                    teacherName = "Alakh Sharma",
                    createdAt = now - 40000
                ),
                StudyNoteEntity(
                    id = "note_2",
                    batchId = "batch_arjuna_neet",
                    subject = "Chemistry",
                    title = "GOC Resonance & Stability Cheat Sheet",
                    noteType = "Notes",
                    fileUrlOrContent = """
                        ORGANIC CHEMISTRY HANDWRITTEN SUMMARY
                        1. Carbocation Stability: 3° > 2° > 1° > CH₃⁺ (Hyperconjugation + +I effect)
                        2. Resonance > Hyperconjugation > Inductive Effect
                        3. Aromaticity (Hückel's Rule): Cyclic, Planar, Conjugated, (4n + 2) π electrons.
                    """.trimIndent(),
                    teacherName = "Dr. Meera Nair",
                    createdAt = now - 35000
                )
            )
            db.studyNoteDao().upsertAll(sampleNotes)

            val sampleAnnouncements = listOf(
                AnnouncementEntity(
                    id = "ann_1",
                    batchId = "batch_lakshya_jee",
                    title = "Sunday Mega Practice Test",
                    message = "Syllabus: Electrostatics L-01 to L-04. Attempt DPP-04 before Saturday 8 PM!",
                    authorName = "Alakh Sharma",
                    authorRole = "Teacher",
                    createdAt = now - 25000
                ),
                AnnouncementEntity(
                    id = "ann_2",
                    batchId = "batch_arjuna_neet",
                    title = "NCERT Highlighted PDF Uploaded",
                    message = "Check the Notes & DPP tab for the latest GOC Stability cheat sheet.",
                    authorName = "Dr. Meera Nair",
                    authorRole = "Teacher",
                    createdAt = now - 20000
                )
            )
            db.announcementDao().upsertAll(sampleAnnouncements)

            // Pre-enroll Lakshya JEE demo batch so student immediately experiences My Batches + LIVE NOW,
            // while Arjuna NEET remains ready to test the Enroll + UPI QR flow!
            db.enrollmentDao().upsert(
                EnrollmentEntity(
                    batchId = "batch_lakshya_jee",
                    studentName = "Aarav Verma",
                    paymentRef = "UPI-VP-DEMO-2026",
                    amountPaidInr = 3499,
                    enrolledAt = now - 100000
                )
            )

            // Sample pending teacher application in Admin Hiring Inbox
            db.teacherApplicationDao().upsert(
                TeacherApplicationEntity(
                    id = "app_demo_1",
                    name = "Vikramaditya Rao",
                    phone = "9988776655",
                    qualification = "M.Sc. Mathematics, NIT Trichy",
                    subject = "Mathematics",
                    experience = "5 Years JEE Mains & Adv",
                    demoVideoUrl = "https://www.youtube.com/watch?v=jfKfPfyJRdk",
                    status = ApplicationStatus.PENDING.name,
                    appliedAt = now - 50000
                )
            )
        }
    }

    suspend fun copyPickedImageToInternalStorage(uri: Uri): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "posters").apply { if (!exists()) mkdirs() }
        val file = File(dir, "img_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        "file://${file.absolutePath}"
    }

    suspend fun enrollInBatch(batch: BatchEntity, studentName: String) {
        val ref = "UPI-VP-${Random.nextInt(100000, 999999)}"
        db.enrollmentDao().upsert(
            EnrollmentEntity(
                batchId = batch.id,
                studentName = studentName,
                paymentRef = ref,
                amountPaidInr = batch.discountedPriceInr
            )
        )
    }

    suspend fun saveBatch(batch: BatchEntity) {
        db.batchDao().upsert(batch)
    }

    suspend fun deleteBatch(batchId: String) {
        db.batchDao().deleteById(batchId)
    }

    suspend fun saveBanner(banner: BannerEntity) {
        db.bannerDao().upsert(banner)
    }

    suspend fun deleteBanner(bannerId: String) {
        db.bannerDao().deleteById(bannerId)
    }

    suspend fun authenticateTeacher(teacherId: String, password: String): TeacherEntity? {
        val teacher = db.teacherDao().getById(teacherId.trim().uppercase(Locale.ROOT)) ?: return null
        return if (teacher.isActive && teacher.password == password.trim()) teacher else null
    }

    suspend fun generateNextTeacherId(): String {
        var num = 101 + db.teacherDao().count()
        while (db.teacherDao().getById("TCH$num") != null) {
            num++
        }
        return "TCH$num"
    }

    fun generatePassword(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "PW" + (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    suspend fun saveTeacher(teacher: TeacherEntity) {
        db.teacherDao().upsert(teacher)
    }

    suspend fun toggleTeacherActive(teacher: TeacherEntity) {
        db.teacherDao().upsert(teacher.copy(isActive = !teacher.isActive))
    }

    suspend fun resetTeacherPassword(teacher: TeacherEntity): String {
        val newPass = generatePassword()
        db.teacherDao().upsert(teacher.copy(password = newPass))
        return newPass
    }

    suspend fun submitTeacherApplication(
        name: String,
        phone: String,
        qualification: String,
        subject: String,
        experience: String,
        demoVideoUrl: String
    ) {
        db.teacherApplicationDao().upsert(
            TeacherApplicationEntity(
                id = "app_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                phone = phone.trim(),
                qualification = qualification.trim(),
                subject = subject.trim(),
                experience = experience.trim(),
                demoVideoUrl = demoVideoUrl.trim(),
                status = ApplicationStatus.PENDING.name
            )
        )
    }

    suspend fun approveTeacherApplication(app: TeacherApplicationEntity): TeacherEntity {
        val newId = generateNextTeacherId()
        val newPass = generatePassword()
        val teacher = TeacherEntity(
            id = newId,
            password = newPass,
            name = app.name,
            phone = app.phone,
            subject = app.subject,
            qualification = app.qualification,
            experience = app.experience,
            isActive = true
        )
        db.teacherDao().upsert(teacher)
        db.teacherApplicationDao().upsert(
            app.copy(
                status = ApplicationStatus.APPROVED.name,
                generatedTeacherId = newId
            )
        )
        return teacher
    }

    suspend fun rejectTeacherApplication(app: TeacherApplicationEntity) {
        db.teacherApplicationDao().upsert(app.copy(status = ApplicationStatus.REJECTED.name))
    }

    suspend fun startOrScheduleLiveClass(
        batch: BatchEntity,
        subject: String,
        topic: String,
        teacherId: String,
        teacherName: String,
        mode: LiveMode,
        streamUrl: String,
        scheduledTime: String,
        startImmediately: Boolean
    ): LiveClassEntity {
        val cleanSlug = topic.replace(Regex("[^A-Za-z0-9]"), "").take(12).ifEmpty { "Class" }
        val roomCode = "VidyaPulse-$cleanSlug-${Random.nextInt(1000, 9999)}"
        val entity = LiveClassEntity(
            id = "live_${UUID.randomUUID().toString().take(8)}",
            batchId = batch.id,
            batchTitle = batch.title,
            subject = subject.trim(),
            topic = topic.trim(),
            teacherId = teacherId,
            teacherName = teacherName,
            mode = mode.name,
            roomCode = roomCode,
            streamUrl = streamUrl.trim(),
            scheduledTime = if (startImmediately) "Live Now" else scheduledTime.trim().ifEmpty { "Scheduled Today" },
            status = if (startImmediately) LiveStatus.LIVE.name else LiveStatus.UPCOMING.name
        )
        db.liveClassDao().upsert(entity)
        return entity
    }

    suspend fun goLiveNow(liveClass: LiveClassEntity) {
        db.liveClassDao().upsert(
            liveClass.copy(
                status = LiveStatus.LIVE.name,
                scheduledTime = "Live Now"
            )
        )
    }

    suspend fun endLiveClassAndSaveRecording(liveClass: LiveClassEntity) {
        db.liveClassDao().upsert(liveClass.copy(status = LiveStatus.ENDED.name))
        val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val recordedUrl = if (liveClass.mode == LiveMode.YOUTUBE.name && liveClass.streamUrl.isNotBlank()) {
            liveClass.streamUrl
        } else {
            "https://meet.jit.si/${liveClass.roomCode}"
        }
        db.recordedLectureDao().upsert(
            RecordedLectureEntity(
                id = "rec_live_${liveClass.id}",
                batchId = liveClass.batchId,
                subject = liveClass.subject,
                topic = "${liveClass.topic} (Live Replay)",
                teacherName = liveClass.teacherName,
                videoUrl = recordedUrl,
                durationLabel = "Live Session",
                dateLabel = today,
                fromLiveClassId = liveClass.id
            )
        )
    }

    suspend fun sendChatMessage(
        liveClassId: String,
        senderName: String,
        senderRole: SenderRole,
        message: String
    ) {
        if (message.isBlank()) return
        db.liveChatDao().upsert(
            LiveChatMessageEntity(
                id = "chat_${UUID.randomUUID().toString().take(8)}",
                liveClassId = liveClassId,
                senderName = senderName,
                senderRole = senderRole.name,
                message = message.trim()
            )
        )
    }

    suspend fun togglePinChatMessage(msg: LiveChatMessageEntity) {
        db.liveChatDao().setPinned(msg.id, !msg.isPinned)
    }

    suspend fun launchLivePoll(
        liveClass: LiveClassEntity,
        question: String,
        options: List<String>
    ) {
        db.pollVoteDao().clearForClass(liveClass.id)
        val cleanOptions = options.map { it.trim().ifEmpty { "Option" } }.take(4)
        db.liveClassDao().upsert(
            liveClass.copy(
                activePollQuestion = question.trim(),
                activePollOptionsCsv = cleanOptions.joinToString("|"),
                activePollVotesCsv = List(cleanOptions.size) { "0" }.joinToString("|")
            )
        )
    }

    suspend fun clearLivePoll(liveClass: LiveClassEntity) {
        db.pollVoteDao().clearForClass(liveClass.id)
        db.liveClassDao().upsert(
            liveClass.copy(
                activePollQuestion = "",
                activePollOptionsCsv = "",
                activePollVotesCsv = "0|0|0|0"
            )
        )
    }

    suspend fun castPollVote(liveClassId: String, optionIndex: Int) {
        val currentClass = db.liveClassDao().getById(liveClassId) ?: return
        val existingVote = db.pollVoteDao().getVoteForClass(liveClassId)
        val counts = currentClass.activePollVotesCsv.split("|")
            .map { it.toIntOrNull() ?: 0 }
            .toMutableList()
        while (counts.size < 4) counts.add(0)

        if (existingVote != null && existingVote.selectedOptionIndex in counts.indices) {
            counts[existingVote.selectedOptionIndex] = (counts[existingVote.selectedOptionIndex] - 1).coerceAtLeast(0)
        }
        if (optionIndex in counts.indices) {
            counts[optionIndex] = counts[optionIndex] + 1
        }
        db.pollVoteDao().upsert(PollVoteEntity(liveClassId = liveClassId, selectedOptionIndex = optionIndex))
        db.liveClassDao().upsert(currentClass.copy(activePollVotesCsv = counts.joinToString("|")))
    }

    suspend fun uploadRecordedLecture(
        batchId: String,
        subject: String,
        topic: String,
        teacherName: String,
        videoUrl: String,
        durationLabel: String
    ) {
        val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        db.recordedLectureDao().upsert(
            RecordedLectureEntity(
                id = "rec_${UUID.randomUUID().toString().take(8)}",
                batchId = batchId,
                subject = subject.trim(),
                topic = topic.trim(),
                teacherName = teacherName,
                videoUrl = videoUrl.trim(),
                durationLabel = durationLabel.trim().ifEmpty { "45m" },
                dateLabel = today
            )
        )
    }

    suspend fun uploadStudyNote(
        batchId: String,
        subject: String,
        title: String,
        noteType: String,
        fileUrlOrContent: String,
        teacherName: String
    ) {
        db.studyNoteDao().upsert(
            StudyNoteEntity(
                id = "note_${UUID.randomUUID().toString().take(8)}",
                batchId = batchId,
                subject = subject.trim(),
                title = title.trim(),
                noteType = noteType,
                fileUrlOrContent = fileUrlOrContent.trim(),
                teacherName = teacherName
            )
        )
    }

    suspend fun postAnnouncement(
        batchId: String,
        title: String,
        message: String,
        authorName: String,
        authorRole: String
    ) {
        db.announcementDao().upsert(
            AnnouncementEntity(
                id = "ann_${UUID.randomUUID().toString().take(8)}",
                batchId = batchId,
                title = title.trim(),
                message = message.trim(),
                authorName = authorName,
                authorRole = authorRole
            )
        )
    }
}
