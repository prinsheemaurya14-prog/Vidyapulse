package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.model.LiveMode
import com.example.data.model.PortalRole
import com.example.data.model.SenderRole
import com.example.data.repository.EdTechRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class EdTechUiState(
    val session: SessionState = SessionState(),
    val batches: List<BatchEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val teachers: List<TeacherEntity> = emptyList(),
    val liveClasses: List<LiveClassEntity> = emptyList(),
    val liveChatMessages: List<LiveChatMessageEntity> = emptyList(),
    val recordedLectures: List<RecordedLectureEntity> = emptyList(),
    val studyNotes: List<StudyNoteEntity> = emptyList(),
    val announcements: List<AnnouncementEntity> = emptyList(),
    val enrollments: List<EnrollmentEntity> = emptyList(),
    val teacherApplications: List<TeacherApplicationEntity> = emptyList(),
    val pollVotes: Map<String, Int> = emptyMap(),
    val authErrorMessage: String? = null,
    val isInitialized: Boolean = false
) {
    val activeTeacher: TeacherEntity?
        get() = session.loggedInTeacherId?.let { id ->
            teachers.firstOrNull { it.id == id && it.isActive }
        }

    val enrolledBatchIds: Set<String>
        get() = enrollments.map { it.batchId }.toSet()
}

private data class CoreCatalog(
    val session: SessionState,
    val batches: List<BatchEntity>,
    val banners: List<BannerEntity>,
    val teachers: List<TeacherEntity>,
    val liveClasses: List<LiveClassEntity>
)

private data class LearningContent(
    val chats: List<LiveChatMessageEntity>,
    val lectures: List<RecordedLectureEntity>,
    val notes: List<StudyNoteEntity>,
    val announcements: List<AnnouncementEntity>
)

private data class AdminAndStudentRecords(
    val enrollments: List<EnrollmentEntity>,
    val applications: List<TeacherApplicationEntity>,
    val pollVotes: List<PollVoteEntity>
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val repo = EdTechRepository(application, db, prefs)

    private val _authError = MutableStateFlow<String?>(null)
    private val _isInitialized = MutableStateFlow(false)
    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val coreCatalogFlow = combine(
        prefs.sessionFlow,
        repo.batches,
        repo.banners,
        repo.teachers,
        repo.liveClasses
    ) { session, batches, banners, teachers, liveClasses ->
        CoreCatalog(session, batches, banners, teachers, liveClasses)
    }

    private val learningContentFlow = combine(
        repo.liveChatMessages,
        repo.recordedLectures,
        repo.studyNotes,
        repo.announcements
    ) { chats, lectures, notes, announcements ->
        LearningContent(chats, lectures, notes, announcements)
    }

    private val recordsFlow = combine(
        repo.enrollments,
        repo.teacherApplications,
        repo.pollVotes
    ) { enrollments, applications, votes ->
        AdminAndStudentRecords(enrollments, applications, votes)
    }

    val uiState: StateFlow<EdTechUiState> = combine(
        coreCatalogFlow,
        learningContentFlow,
        recordsFlow,
        _authError,
        _isInitialized
    ) { core, content, records, authError, initialized ->
        EdTechUiState(
            session = core.session,
            batches = core.batches,
            banners = core.banners,
            teachers = core.teachers,
            liveClasses = core.liveClasses,
            liveChatMessages = content.chats,
            recordedLectures = content.lectures,
            studyNotes = content.notes,
            announcements = content.announcements,
            enrollments = records.enrollments,
            teacherApplications = records.applications,
            pollVotes = records.pollVotes.associate { it.liveClassId to it.selectedOptionIndex },
            authErrorMessage = authError,
            isInitialized = initialized
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EdTechUiState()
    )

    init {
        viewModelScope.launch {
            repo.seedDemoDataIfNeeded()
            _isInitialized.value = true
        }
    }

    fun switchPortal(portal: PortalRole) {
        _authError.value = null
        viewModelScope.launch { prefs.setActivePortal(portal) }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun updateStudentName(name: String) {
        viewModelScope.launch {
            prefs.setStudentName(name)
            _toastEvents.emit("Student profile updated")
        }
    }

    fun loginAdmin(username: String, password: String) {
        if (username.trim() == "harsh" && password.trim() == "7355902062") {
            _authError.value = null
            viewModelScope.launch {
                prefs.setAdminLoggedIn(true)
                _toastEvents.emit("Welcome Admin Harsh")
            }
        } else {
            _authError.value = "Invalid Admin credentials. Check Username & Password."
        }
    }

    fun logoutAdmin() {
        viewModelScope.launch {
            prefs.setAdminLoggedIn(false)
            _toastEvents.emit("Logged out from Admin Panel")
        }
    }

    fun loginTeacher(teacherId: String, password: String) {
        viewModelScope.launch {
            val teacher = repo.authenticateTeacher(teacherId, password)
            if (teacher != null) {
                _authError.value = null
                prefs.setTeacherSession(teacher.id)
                _toastEvents.emit("Welcome, ${teacher.name}")
            } else {
                _authError.value = "Invalid Teacher ID or Password, or account is inactive."
            }
        }
    }

    fun logoutTeacher() {
        viewModelScope.launch {
            prefs.setTeacherSession(null)
            _toastEvents.emit("Logged out from Teacher Portal")
        }
    }

    fun enrollInBatch(batch: BatchEntity, studentName: String) {
        viewModelScope.launch {
            if (studentName.isNotBlank()) prefs.setStudentName(studentName)
            repo.enrollInBatch(batch, studentName.ifBlank { uiState.value.session.studentName })
            _toastEvents.emit("Enrolled in ${batch.title}! Unlocked in My Batches.")
        }
    }

    fun submitTeacherApplication(
        name: String,
        phone: String,
        qualification: String,
        subject: String,
        experience: String,
        demoVideoUrl: String
    ) {
        viewModelScope.launch {
            repo.submitTeacherApplication(name, phone, qualification, subject, experience, demoVideoUrl)
            _toastEvents.emit("Application submitted to Admin Hiring Inbox!")
        }
    }

    suspend fun importPickedImage(uri: Uri): String {
        return repo.copyPickedImageToInternalStorage(uri)
    }

    fun saveBatch(
        existingId: String?,
        title: String,
        examTag: String,
        description: String,
        posterUri: String,
        originalPriceInr: Int,
        discountedPriceInr: Int,
        startDate: String,
        selectedTeacherIds: List<String>,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            val teachers = uiState.value.teachers.filter { it.id in selectedTeacherIds }
            val entity = BatchEntity(
                id = existingId ?: "batch_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                examTag = examTag.trim(),
                description = description.trim(),
                posterUri = posterUri.trim().ifEmpty { "res:img_batch_lakshya" },
                originalPriceInr = originalPriceInr,
                discountedPriceInr = discountedPriceInr,
                startDate = startDate.trim().ifEmpty { "Starting Soon" },
                assignedTeacherIdsCsv = teachers.joinToString(",") { it.id },
                assignedTeacherNamesCsv = teachers.joinToString(", ") { it.name },
                isActive = isActive
            )
            repo.saveBatch(entity)
            _toastEvents.emit("Batch saved: ${entity.title}")
        }
    }

    fun toggleBatchVisibility(batch: BatchEntity) {
        viewModelScope.launch {
            repo.saveBatch(batch.copy(isActive = !batch.isActive))
            _toastEvents.emit(if (!batch.isActive) "${batch.title} is now Visible" else "${batch.title} is now Hidden")
        }
    }

    fun deleteBatch(batchId: String) {
        viewModelScope.launch {
            repo.deleteBatch(batchId)
            _toastEvents.emit("Batch deleted")
        }
    }

    fun saveBanner(
        existingId: String?,
        title: String,
        subtitle: String,
        badgeText: String,
        imageUri: String,
        targetBatchId: String
    ) {
        viewModelScope.launch {
            val banner = BannerEntity(
                id = existingId ?: "banner_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                subtitle = subtitle.trim(),
                badgeText = badgeText.trim(),
                imageUri = imageUri.trim().ifEmpty { "res:img_banner_jee" },
                targetBatchId = targetBatchId,
                sortOrder = uiState.value.banners.size
            )
            repo.saveBanner(banner)
            _toastEvents.emit("Banner saved")
        }
    }

    fun deleteBanner(bannerId: String) {
        viewModelScope.launch {
            repo.deleteBanner(bannerId)
            _toastEvents.emit("Banner deleted")
        }
    }

    fun createTeacherAccount(
        name: String,
        phone: String,
        subject: String,
        qualification: String,
        experience: String,
        customId: String = "",
        customPassword: String = "",
        onCreated: (TeacherEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = customId.trim().uppercase().ifEmpty { repo.generateNextTeacherId() }
            val pass = customPassword.trim().ifEmpty { repo.generatePassword() }
            val teacher = TeacherEntity(
                id = id,
                password = pass,
                name = name.trim(),
                phone = phone.trim(),
                subject = subject.trim(),
                qualification = qualification.trim(),
                experience = experience.trim(),
                isActive = true
            )
            repo.saveTeacher(teacher)
            _toastEvents.emit("Created Teacher ID: $id")
            onCreated(teacher)
        }
    }

    fun toggleTeacherActive(teacher: TeacherEntity) {
        viewModelScope.launch {
            repo.toggleTeacherActive(teacher)
            _toastEvents.emit(if (!teacher.isActive) "${teacher.name} activated" else "${teacher.name} deactivated")
        }
    }

    fun resetTeacherPassword(teacher: TeacherEntity) {
        viewModelScope.launch {
            val newPass = repo.resetTeacherPassword(teacher)
            _toastEvents.emit("New password for ${teacher.id}: $newPass")
        }
    }

    fun approveApplication(app: TeacherApplicationEntity) {
        viewModelScope.launch {
            val teacher = repo.approveTeacherApplication(app)
            _toastEvents.emit("Approved ${teacher.name}! ID: ${teacher.id} | Pass: ${teacher.password}")
        }
    }

    fun rejectApplication(app: TeacherApplicationEntity) {
        viewModelScope.launch {
            repo.rejectTeacherApplication(app)
            _toastEvents.emit("Application marked rejected")
        }
    }

    fun startOrScheduleLiveClass(
        batch: BatchEntity,
        subject: String,
        topic: String,
        teacherId: String,
        teacherName: String,
        mode: LiveMode,
        streamUrl: String,
        scheduledTime: String,
        startImmediately: Boolean,
        onStarted: (LiveClassEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            val created = repo.startOrScheduleLiveClass(
                batch = batch,
                subject = subject,
                topic = topic,
                teacherId = teacherId,
                teacherName = teacherName,
                mode = mode,
                streamUrl = streamUrl,
                scheduledTime = scheduledTime,
                startImmediately = startImmediately
            )
            _toastEvents.emit(if (startImmediately) "Live Class Started!" else "Live Class Scheduled")
            onStarted(created)
        }
    }

    fun goLiveNow(liveClass: LiveClassEntity) {
        viewModelScope.launch {
            repo.goLiveNow(liveClass)
            _toastEvents.emit("Class is now LIVE!")
        }
    }

    fun endLiveClass(liveClass: LiveClassEntity) {
        viewModelScope.launch {
            repo.endLiveClassAndSaveRecording(liveClass)
            _toastEvents.emit("Live Class ended & saved to Recorded Lectures!")
        }
    }

    fun sendChatMessage(liveClassId: String, senderName: String, senderRole: SenderRole, message: String) {
        viewModelScope.launch {
            repo.sendChatMessage(liveClassId, senderName, senderRole, message)
        }
    }

    fun togglePinChatMessage(msg: LiveChatMessageEntity) {
        viewModelScope.launch {
            repo.togglePinChatMessage(msg)
        }
    }

    fun launchLivePoll(liveClass: LiveClassEntity, question: String, options: List<String>) {
        viewModelScope.launch {
            repo.launchLivePoll(liveClass, question, options)
            _toastEvents.emit("Live Quiz Poll started!")
        }
    }

    fun clearLivePoll(liveClass: LiveClassEntity) {
        viewModelScope.launch {
            repo.clearLivePoll(liveClass)
            _toastEvents.emit("Poll closed")
        }
    }

    fun castPollVote(liveClassId: String, optionIndex: Int) {
        viewModelScope.launch {
            repo.castPollVote(liveClassId, optionIndex)
        }
    }

    fun uploadRecordedLecture(
        batchId: String,
        subject: String,
        topic: String,
        teacherName: String,
        videoUrl: String,
        durationLabel: String
    ) {
        viewModelScope.launch {
            repo.uploadRecordedLecture(batchId, subject, topic, teacherName, videoUrl, durationLabel)
            _toastEvents.emit("Recorded lecture added to batch!")
        }
    }

    fun uploadStudyNote(
        batchId: String,
        subject: String,
        title: String,
        noteType: String,
        fileUrlOrContent: String,
        teacherName: String
    ) {
        viewModelScope.launch {
            repo.uploadStudyNote(batchId, subject, title, noteType, fileUrlOrContent, teacherName)
            _toastEvents.emit("$noteType uploaded successfully!")
        }
    }

    fun postAnnouncement(
        batchId: String,
        title: String,
        message: String,
        authorName: String,
        authorRole: String
    ) {
        viewModelScope.launch {
            repo.postAnnouncement(batchId, title, message, authorName, authorRole)
            _toastEvents.emit("Announcement posted to batch!")
        }
    }
}
