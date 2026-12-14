package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.BatchEntity
import com.example.data.local.LiveClassEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.LiveMode
import com.example.data.model.LiveStatus
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.EdTechUiState

@Composable
fun TeacherPortalScreen(
    uiState: EdTechUiState,
    onLogin: (String, String) -> Unit,
    onLogout: () -> Unit,
    onStartOrScheduleLive: (
        batch: BatchEntity,
        subject: String,
        topic: String,
        mode: LiveMode,
        streamUrl: String,
        scheduledTime: String,
        startImmediately: Boolean
    ) -> Unit,
    onGoLiveNow: (LiveClassEntity) -> Unit,
    onJoinLiveRoom: (LiveClassEntity) -> Unit,
    onEndLiveClass: (LiveClassEntity) -> Unit,
    onUploadRecorded: (batchId: String, subject: String, topic: String, videoUrl: String, duration: String) -> Unit,
    onUploadNote: (batchId: String, subject: String, title: String, noteType: String, contentOrUrl: String) -> Unit,
    onPostAnnouncement: (batchId: String, title: String, message: String) -> Unit
) {
    val activeTeacher = uiState.activeTeacher
    if (activeTeacher == null) {
        TeacherLoginScreen(
            authError = uiState.authErrorMessage,
            onLogin = onLogin
        )
    } else {
        TeacherDashboardScreen(
            teacher = activeTeacher,
            uiState = uiState,
            onLogout = onLogout,
            onStartOrScheduleLive = onStartOrScheduleLive,
            onGoLiveNow = onGoLiveNow,
            onJoinLiveRoom = onJoinLiveRoom,
            onEndLiveClass = onEndLiveClass,
            onUploadRecorded = onUploadRecorded,
            onUploadNote = onUploadNote,
            onPostAnnouncement = onPostAnnouncement
        )
    }
}

@Composable
private fun TeacherLoginScreen(
    authError: String?,
    onLogin: (String, String) -> Unit
) {
    var teacherId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CrispWhite),
            border = BorderStroke(1.dp, SlateBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = SoftIndigoBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.CastForEducation, contentDescription = null, tint = RoyalBlue)
                        }
                    }
                    Column {
                        Text(
                            text = "Teacher Portal Login",
                            style = MaterialTheme.typography.titleLarge,
                            color = NavyDeep
                        )
                        Text(
                            text = "Use Teacher ID & Password from Admin",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryDark
                        )
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Surface(
                        color = LiveRedSoft,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = LiveRedDark,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = teacherId,
                    onValueChange = { teacherId = it },
                    label = { Text("Teacher ID (e.g., TCH101)") },
                    leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("teacher_login_id_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("teacher_login_password_input")
                )

                Button(
                    onClick = { onLogin(teacherId, password) },
                    enabled = teacherId.isNotBlank() && password.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("teacher_login_submit_button")
                ) {
                    Text("Login to Teacher Studio", style = MaterialTheme.typography.labelLarge)
                }

                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Text(
                        text = "Demo Teacher: ID TCH101 • Pass PW101 (Manage or generate new IDs in Admin Panel)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherDashboardScreen(
    teacher: TeacherEntity,
    uiState: EdTechUiState,
    onLogout: () -> Unit,
    onStartOrScheduleLive: (
        batch: BatchEntity,
        subject: String,
        topic: String,
        mode: LiveMode,
        streamUrl: String,
        scheduledTime: String,
        startImmediately: Boolean
    ) -> Unit,
    onGoLiveNow: (LiveClassEntity) -> Unit,
    onJoinLiveRoom: (LiveClassEntity) -> Unit,
    onEndLiveClass: (LiveClassEntity) -> Unit,
    onUploadRecorded: (batchId: String, subject: String, topic: String, videoUrl: String, duration: String) -> Unit,
    onUploadNote: (batchId: String, subject: String, title: String, noteType: String, contentOrUrl: String) -> Unit,
    onPostAnnouncement: (batchId: String, title: String, message: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Go Live", "Upload Content", "Announcements")

    val assignedBatches = remember(uiState.batches, teacher.id) {
        val assigned = uiState.batches.filter { batch ->
            batch.assignedTeacherIdsCsv.split(",").map { it.trim() }.contains(teacher.id)
        }
        assigned.ifEmpty { uiState.batches }
    }

    val teacherLiveClasses = remember(uiState.liveClasses, teacher.id) {
        uiState.liveClasses.filter { it.status != LiveStatus.ENDED.name }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface)
    ) {
        Surface(color = NavyPrimary, contentColor = CrispWhite) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${teacher.name} (${teacher.id})",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite
                        )
                        Text(
                            text = "${teacher.subject} • ${teacher.qualification}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.78f)
                        )
                    }
                    TextButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.textButtonColors(contentColor = CrispWhite),
                        modifier = Modifier.testTag("teacher_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Logout")
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NavyPrimary,
                    contentColor = CrispWhite
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> TeacherGoLivePanel(
                batches = assignedBatches,
                defaultSubject = teacher.subject,
                liveClasses = teacherLiveClasses,
                onStartOrScheduleLive = onStartOrScheduleLive,
                onGoLiveNow = onGoLiveNow,
                onJoinLiveRoom = onJoinLiveRoom,
                onEndLiveClass = onEndLiveClass
            )
            1 -> TeacherUploadContentPanel(
                batches = assignedBatches,
                defaultSubject = teacher.subject,
                onUploadRecorded = onUploadRecorded,
                onUploadNote = onUploadNote
            )
            2 -> TeacherAnnouncementPanel(
                batches = assignedBatches,
                onPostAnnouncement = onPostAnnouncement
            )
        }
    }
}

@Composable
private fun TeacherGoLivePanel(
    batches: List<BatchEntity>,
    defaultSubject: String,
    liveClasses: List<LiveClassEntity>,
    onStartOrScheduleLive: (
        batch: BatchEntity,
        subject: String,
        topic: String,
        mode: LiveMode,
        streamUrl: String,
        scheduledTime: String,
        startImmediately: Boolean
    ) -> Unit,
    onGoLiveNow: (LiveClassEntity) -> Unit,
    onJoinLiveRoom: (LiveClassEntity) -> Unit,
    onEndLiveClass: (LiveClassEntity) -> Unit
) {
    var selectedBatch by remember(batches) { mutableStateOf(batches.firstOrNull()) }
    var subject by remember { mutableStateOf(defaultSubject) }
    var topic by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(LiveMode.WEBRTC_ROOM) }
    var streamUrl by remember { mutableStateOf("") }
    var scheduledTime by remember { mutableStateOf("Today • 08:00 PM") }
    var batchDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Go Live / Schedule Live Class",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyDeep
                    )

                    Box {
                        OutlinedButton(
                            onClick = { batchDropdownExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                text = selectedBatch?.title ?: "Select Batch",
                                modifier = Modifier.weight(1f),
                                color = NavyDeep
                            )
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = batchDropdownExpanded,
                            onDismissRequest = { batchDropdownExpanded = false }
                        ) {
                            batches.forEach { batch ->
                                DropdownMenuItem(
                                    text = { Text(batch.title) },
                                    onClick = {
                                        selectedBatch = batch
                                        batchDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Class Topic *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("teacher_live_topic_input")
                    )

                    Text(
                        text = "Broadcast Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyDeep
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == LiveMode.WEBRTC_ROOM,
                            onClick = { mode = LiveMode.WEBRTC_ROOM },
                            label = { Text("Camera / Screen Room") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = mode == LiveMode.YOUTUBE,
                            onClick = { mode = LiveMode.YOUTUBE },
                            label = { Text("YouTube Live URL") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (mode == LiveMode.YOUTUBE) {
                        OutlinedTextField(
                            value = streamUrl,
                            onValueChange = { streamUrl = it },
                            label = { Text("YouTube / Stream Live URL *") },
                            placeholder = { Text("https://youtube.com/watch?v=...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = scheduledTime,
                        onValueChange = { scheduledTime = it },
                        label = { Text("Schedule Date & Time (for later)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val b = selectedBatch ?: return@Button
                                if (topic.isNotBlank()) {
                                    onStartOrScheduleLive(b, subject, topic, mode, streamUrl, scheduledTime, true)
                                    topic = ""
                                }
                            },
                            enabled = selectedBatch != null && topic.isNotBlank() &&
                                (mode == LiveMode.WEBRTC_ROOM || streamUrl.isNotBlank()),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LiveRed,
                                contentColor = CrispWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("teacher_go_live_now_button")
                        ) {
                            Icon(Icons.Filled.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Go Live Now")
                        }

                        OutlinedButton(
                            onClick = {
                                val b = selectedBatch ?: return@OutlinedButton
                                if (topic.isNotBlank()) {
                                    onStartOrScheduleLive(b, subject, topic, mode, streamUrl, scheduledTime, false)
                                    topic = ""
                                }
                            },
                            enabled = selectedBatch != null && topic.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Schedule")
                        }
                    }
                }
            }
        }

        if (liveClasses.isNotEmpty()) {
            item {
                Text(
                    text = "Active & Scheduled Sessions",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyDeep
                )
            }
            items(liveClasses, key = { it.id }) { live ->
                val isLive = live.status == LiveStatus.LIVE.name
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    border = BorderStroke(1.dp, if (isLive) LiveRed else SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLive) PulsingLiveBadge() else Text(live.scheduledTime, style = MaterialTheme.typography.labelSmall, color = AmberDark)
                            Text(live.batchTitle, style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(live.topic, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                        Text("${live.subject} • ${live.teacherName}", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isLive) {
                                Button(
                                    onClick = { onJoinLiveRoom(live) },
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Text("Open Room")
                                }
                                Button(
                                    onClick = { onEndLiveClass(live) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LiveRed),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Text("End & Save")
                                }
                            } else {
                                Button(
                                    onClick = { onGoLiveNow(live) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LiveRed),
                                    modifier = Modifier.fillMaxWidth().height(44.dp)
                                ) {
                                    Text("Start Scheduled Class Now")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherUploadContentPanel(
    batches: List<BatchEntity>,
    defaultSubject: String,
    onUploadRecorded: (batchId: String, subject: String, topic: String, videoUrl: String, duration: String) -> Unit,
    onUploadNote: (batchId: String, subject: String, title: String, noteType: String, contentOrUrl: String) -> Unit
) {
    var selectedBatch by remember(batches) { mutableStateOf(batches.firstOrNull()) }
    var batchDropdownExpanded by remember { mutableStateOf(false) }

    var recSubject by remember { mutableStateOf(defaultSubject) }
    var recTopic by remember { mutableStateOf("") }
    var recUrl by remember { mutableStateOf("") }
    var recDuration by remember { mutableStateOf("55m") }

    var noteSubject by remember { mutableStateOf(defaultSubject) }
    var noteTitle by remember { mutableStateOf("") }
    var noteType by remember { mutableStateOf("Notes") }
    var noteContent by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box {
            OutlinedButton(
                onClick = { batchDropdownExpanded = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Target Batch: ${selectedBatch?.title ?: "None"}", modifier = Modifier.weight(1f), color = NavyDeep)
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = batchDropdownExpanded, onDismissRequest = { batchDropdownExpanded = false }) {
                batches.forEach { batch ->
                    DropdownMenuItem(text = { Text(batch.title) }, onClick = {
                        selectedBatch = batch
                        batchDropdownExpanded = false
                    })
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CrispWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Upload Recorded Video Lecture", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                OutlinedTextField(value = recSubject, onValueChange = { recSubject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = recTopic, onValueChange = { recTopic = it }, label = { Text("Lecture Topic *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = recUrl, onValueChange = { recUrl = it }, label = { Text("Video URL (YouTube / MP4) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = recDuration, onValueChange = { recDuration = it }, label = { Text("Duration (e.g., 1h 10m)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val b = selectedBatch ?: return@Button
                        if (recTopic.isNotBlank() && recUrl.isNotBlank()) {
                            onUploadRecorded(b.id, recSubject, recTopic, recUrl, recDuration)
                            recTopic = ""
                            recUrl = ""
                        }
                    },
                    enabled = selectedBatch != null && recTopic.isNotBlank() && recUrl.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Publish Recorded Lecture")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CrispWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Upload Study Notes & DPP", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = noteType == "Notes", onClick = { noteType = "Notes" }, label = { Text("Class Notes") })
                    FilterChip(selected = noteType == "DPP", onClick = { noteType = "DPP" }, label = { Text("DPP Sheet") })
                }
                OutlinedTextField(value = noteSubject, onValueChange = { noteSubject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    label = { Text("PDF URL or Study Notes Text *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val b = selectedBatch ?: return@Button
                        if (noteTitle.isNotBlank() && noteContent.isNotBlank()) {
                            onUploadNote(b.id, noteSubject, noteTitle, noteType, noteContent)
                            noteTitle = ""
                            noteContent = ""
                        }
                    },
                    enabled = selectedBatch != null && noteTitle.isNotBlank() && noteContent.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Upload $noteType")
                }
            }
        }
    }
}

@Composable
private fun TeacherAnnouncementPanel(
    batches: List<BatchEntity>,
    onPostAnnouncement: (batchId: String, title: String, message: String) -> Unit
) {
    var selectedBatch by remember(batches) { mutableStateOf(batches.firstOrNull()) }
    var batchDropdownExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CrispWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Post Batch Announcement", style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                Box {
                    OutlinedButton(
                        onClick = { batchDropdownExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(selectedBatch?.title ?: "Select Batch", modifier = Modifier.weight(1f), color = NavyDeep)
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = batchDropdownExpanded, onDismissRequest = { batchDropdownExpanded = false }) {
                        batches.forEach { batch ->
                            DropdownMenuItem(text = { Text(batch.title) }, onClick = {
                                selectedBatch = batch
                                batchDropdownExpanded = false
                            })
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Alert Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Homework / Class Timing Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val b = selectedBatch ?: return@Button
                        if (title.isNotBlank() && message.isNotBlank()) {
                            onPostAnnouncement(b.id, title, message)
                            title = ""
                            message = ""
                        }
                    },
                    enabled = selectedBatch != null && title.isNotBlank() && message.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Alert to Students")
                }
            }
        }
    }
}
