package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.BatchEntity
import com.example.data.model.LiveStatus
import com.example.data.model.PortalRole
import com.example.data.model.SenderRole
import com.example.ui.components.TopPortalSwitcherBar
import com.example.ui.components.UpiPaymentDialog
import com.example.ui.screens.*
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.VidyaPulseTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VidyaPulseTheme {
                VidyaPulseApp()
            }
        }
    }
}

@Composable
fun VidyaPulseApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var studentTab by remember { mutableStateOf(StudentTab.HOME) }
    var selectedBatchIdForClassroom by remember { mutableStateOf<String?>(null) }
    var activeLiveClassId by remember { mutableStateOf<String?>(null) }
    var activeRecordedLectureId by remember { mutableStateOf<String?>(null) }
    var checkoutBatch by remember { mutableStateOf<BatchEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeLiveClass = remember(uiState.liveClasses, activeLiveClassId) {
        activeLiveClassId?.let { id -> uiState.liveClasses.firstOrNull { it.id == id } }
    }
    val activeRecordedLecture = remember(uiState.recordedLectures, activeRecordedLectureId) {
        activeRecordedLectureId?.let { id -> uiState.recordedLectures.firstOrNull { it.id == id } }
    }
    val classroomBatch = remember(uiState.batches, selectedBatchIdForClassroom) {
        selectedBatchIdForClassroom?.let { id -> uiState.batches.firstOrNull { it.id == id } }
    }

    val liveNowCount = remember(uiState.liveClasses) {
        uiState.liveClasses.count { it.status == LiveStatus.LIVE.name }
    }

    // Full-screen overlay destinations: Live Classroom or Recorded Lecture Player
    when {
        activeLiveClass != null -> {
            LiveClassroomScreen(
                liveClass = activeLiveClass,
                uiState = uiState,
                onBack = { activeLiveClassId = null },
                onSendChat = { msg ->
                    val role = when (uiState.session.activePortal) {
                        PortalRole.ADMIN -> SenderRole.ADMIN
                        PortalRole.TEACHER -> SenderRole.TEACHER
                        PortalRole.STUDENT -> SenderRole.STUDENT
                    }
                    val senderName = when (uiState.session.activePortal) {
                        PortalRole.ADMIN -> "Harsh (Admin)"
                        PortalRole.TEACHER -> uiState.activeTeacher?.name ?: "Teacher"
                        PortalRole.STUDENT -> uiState.session.studentName
                    }
                    viewModel.sendChatMessage(activeLiveClass.id, senderName, role, msg)
                },
                onTogglePinChat = { msg -> viewModel.togglePinChatMessage(msg) },
                onLaunchPoll = { q, opts -> viewModel.launchLivePoll(activeLiveClass, q, opts) },
                onClearPoll = { viewModel.clearLivePoll(activeLiveClass) },
                onCastVote = { idx -> viewModel.castPollVote(activeLiveClass.id, idx) },
                onEndLiveClass = { viewModel.endLiveClass(activeLiveClass) }
            )
            return
        }
        activeRecordedLecture != null -> {
            RecordedLecturePlayerScreen(
                lecture = activeRecordedLecture,
                onBack = { activeRecordedLectureId = null }
            )
            return
        }
    }

    if (uiState.session.activePortal == PortalRole.STUDENT && classroomBatch != null) {
        BackHandler { selectedBatchIdForClassroom = null }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopPortalSwitcherBar(
                activePortal = uiState.session.activePortal,
                liveCount = liveNowCount,
                onSwitchPortal = { role ->
                    selectedBatchIdForClassroom = null
                    viewModel.switchPortal(role)
                }
            )
        },
        bottomBar = {
            if (uiState.session.activePortal == PortalRole.STUDENT && classroomBatch == null) {
                NavigationBar(
                    containerColor = CrispWhite,
                    contentColor = NavyDeep
                ) {
                    StudentTab.entries.forEach { tab ->
                        val selected = studentTab == tab
                        val icon = when (tab) {
                            StudentTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                            StudentTab.LIVE -> if (selected) Icons.Filled.LiveTv else Icons.Outlined.LiveTv
                            StudentTab.MY_BATCHES -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
                            StudentTab.APPLY_TEACH -> if (selected) Icons.Filled.Work else Icons.Outlined.WorkOutline
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { studentTab = tab },
                            icon = {
                                if (tab == StudentTab.LIVE && liveNowCount > 0) {
                                    BadgedBox(badge = { Badge { Text("$liveNowCount") } }) {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoyalBlue,
                                selectedTextColor = RoyalBlue,
                                unselectedIconColor = NavyDeep.copy(alpha = 0.6f),
                                unselectedTextColor = NavyDeep.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("student_nav_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.session.activePortal) {
                PortalRole.STUDENT -> {
                    if (classroomBatch != null) {
                        BatchClassroomScreen(
                            batch = classroomBatch,
                            uiState = uiState,
                            onBack = { selectedBatchIdForClassroom = null },
                            onJoinLiveClass = { live -> activeLiveClassId = live.id },
                            onPlayRecordedLecture = { lec -> activeRecordedLectureId = lec.id }
                        )
                    } else {
                        when (studentTab) {
                            StudentTab.HOME -> StudentHomeScreen(
                                uiState = uiState,
                                onJoinLiveClass = { live -> activeLiveClassId = live.id },
                                onOpenBatchClassroom = { batchId -> selectedBatchIdForClassroom = batchId },
                                onRequestEnroll = { batch -> checkoutBatch = batch }
                            )
                            StudentTab.LIVE -> StudentLiveClassesScreen(
                                uiState = uiState,
                                onJoinLiveClass = { live -> activeLiveClassId = live.id }
                            )
                            StudentTab.MY_BATCHES -> StudentMyBatchesScreen(
                                uiState = uiState,
                                onOpenBatchClassroom = { batchId -> selectedBatchIdForClassroom = batchId },
                                onExploreBatches = { studentTab = StudentTab.HOME }
                            )
                            StudentTab.APPLY_TEACH -> ApplyAsTeacherScreen(
                                onSubmitApplication = { name, phone, qual, subj, exp, demo ->
                                    viewModel.submitTeacherApplication(name, phone, qual, subj, exp, demo)
                                }
                            )
                        }
                    }
                }

                PortalRole.TEACHER -> {
                    val activeTeacher = uiState.activeTeacher
                    TeacherPortalScreen(
                        uiState = uiState,
                        onLogin = { id, pass -> viewModel.loginTeacher(id, pass) },
                        onLogout = { viewModel.logoutTeacher() },
                        onStartOrScheduleLive = { batch, subj, topic, mode, url, sched, immediate ->
                            if (activeTeacher != null) {
                                viewModel.startOrScheduleLiveClass(
                                    batch = batch,
                                    subject = subj,
                                    topic = topic,
                                    teacherId = activeTeacher.id,
                                    teacherName = activeTeacher.name,
                                    mode = mode,
                                    streamUrl = url,
                                    scheduledTime = sched,
                                    startImmediately = immediate,
                                    onStarted = { created ->
                                        if (immediate) activeLiveClassId = created.id
                                    }
                                )
                            }
                        },
                        onGoLiveNow = { live ->
                            viewModel.goLiveNow(live)
                            activeLiveClassId = live.id
                        },
                        onJoinLiveRoom = { live -> activeLiveClassId = live.id },
                        onEndLiveClass = { live -> viewModel.endLiveClass(live) },
                        onUploadRecorded = { batchId, subj, topic, url, dur ->
                            viewModel.uploadRecordedLecture(
                                batchId = batchId,
                                subject = subj,
                                topic = topic,
                                teacherName = activeTeacher?.name ?: "Faculty",
                                videoUrl = url,
                                durationLabel = dur
                            )
                        },
                        onUploadNote = { batchId, subj, title, type, content ->
                            viewModel.uploadStudyNote(
                                batchId = batchId,
                                subject = subj,
                                title = title,
                                noteType = type,
                                fileUrlOrContent = content,
                                teacherName = activeTeacher?.name ?: "Faculty"
                            )
                        },
                        onPostAnnouncement = { batchId, title, msg ->
                            viewModel.postAnnouncement(
                                batchId = batchId,
                                title = title,
                                message = msg,
                                authorName = activeTeacher?.name ?: "Faculty",
                                authorRole = "Teacher"
                            )
                        }
                    )
                }

                PortalRole.ADMIN -> {
                    AdminPortalScreen(
                        uiState = uiState,
                        onLogin = { u, p -> viewModel.loginAdmin(u, p) },
                        onLogout = { viewModel.logoutAdmin() },
                        onImportImage = { uri -> viewModel.importPickedImage(uri) },
                        onSaveBatch = { id, title, tag, desc, poster, orig, disc, start, tids, active ->
                            viewModel.saveBatch(id, title, tag, desc, poster, orig, disc, start, tids, active)
                        },
                        onToggleBatchVisibility = { batch -> viewModel.toggleBatchVisibility(batch) },
                        onDeleteBatch = { batchId -> viewModel.deleteBatch(batchId) },
                        onSaveBanner = { id, title, sub, badge, img, targetBatch ->
                            viewModel.saveBanner(id, title, sub, badge, img, targetBatch)
                        },
                        onDeleteBanner = { bannerId -> viewModel.deleteBanner(bannerId) },
                        onJoinLiveAsAdmin = { live -> activeLiveClassId = live.id },
                        onStartLiveAsAdmin = { batch, subj, topic, mode, url ->
                            viewModel.startOrScheduleLiveClass(
                                batch = batch,
                                subject = subj,
                                topic = topic,
                                teacherId = "ADMIN",
                                teacherName = "Harsh (Admin)",
                                mode = mode,
                                streamUrl = url,
                                scheduledTime = "Live Now",
                                startImmediately = true,
                                onStarted = { created -> activeLiveClassId = created.id }
                            )
                        },
                        onEndLiveClass = { live -> viewModel.endLiveClass(live) },
                        onCreateTeacher = { name, phone, subj, qual, exp ->
                            viewModel.createTeacherAccount(name, phone, subj, qual, exp)
                        },
                        onToggleTeacherActive = { t -> viewModel.toggleTeacherActive(t) },
                        onResetTeacherPassword = { t -> viewModel.resetTeacherPassword(t) },
                        onApproveApplication = { app -> viewModel.approveApplication(app) },
                        onRejectApplication = { app -> viewModel.rejectApplication(app) }
                    )
                }
            }
        }
    }

    checkoutBatch?.let { batch ->
        UpiPaymentDialog(
            batch = batch,
            defaultStudentName = uiState.session.studentName,
            onDismiss = { checkoutBatch = null },
            onConfirmPayment = { studentName ->
                viewModel.enrollInBatch(batch, studentName)
                checkoutBatch = null
                studentTab = StudentTab.MY_BATCHES
                selectedBatchIdForClassroom = batch.id
            }
        )
    }
}
