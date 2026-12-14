package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.ApplicationStatus
import com.example.data.model.LiveMode
import com.example.data.model.LiveStatus
import com.example.ui.components.ImageAsset
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.EdTechUiState

@Composable
fun AdminPortalScreen(
    uiState: EdTechUiState,
    onLogin: (String, String) -> Unit,
    onLogout: () -> Unit,
    onImportImage: suspend (Uri) -> String,
    onSaveBatch: (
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
    ) -> Unit,
    onToggleBatchVisibility: (BatchEntity) -> Unit,
    onDeleteBatch: (String) -> Unit,
    onSaveBanner: (
        existingId: String?,
        title: String,
        subtitle: String,
        badgeText: String,
        imageUri: String,
        targetBatchId: String
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onJoinLiveAsAdmin: (LiveClassEntity) -> Unit,
    onStartLiveAsAdmin: (BatchEntity, String, String, LiveMode, String) -> Unit,
    onEndLiveClass: (LiveClassEntity) -> Unit,
    onCreateTeacher: (String, String, String, String, String) -> Unit,
    onToggleTeacherActive: (TeacherEntity) -> Unit,
    onResetTeacherPassword: (TeacherEntity) -> Unit,
    onApproveApplication: (TeacherApplicationEntity) -> Unit,
    onRejectApplication: (TeacherApplicationEntity) -> Unit
) {
    if (!uiState.session.isAdminLoggedIn) {
        AdminLoginScreen(
            authError = uiState.authErrorMessage,
            onLogin = onLogin
        )
    } else {
        AdminDashboardScreen(
            uiState = uiState,
            onLogout = onLogout,
            onImportImage = onImportImage,
            onSaveBatch = onSaveBatch,
            onToggleBatchVisibility = onToggleBatchVisibility,
            onDeleteBatch = onDeleteBatch,
            onSaveBanner = onSaveBanner,
            onDeleteBanner = onDeleteBanner,
            onJoinLiveAsAdmin = onJoinLiveAsAdmin,
            onStartLiveAsAdmin = onStartLiveAsAdmin,
            onEndLiveClass = onEndLiveClass,
            onCreateTeacher = onCreateTeacher,
            onToggleTeacherActive = onToggleTeacherActive,
            onResetTeacherPassword = onResetTeacherPassword,
            onApproveApplication = onApproveApplication,
            onRejectApplication = onRejectApplication
        )
    }
}

@Composable
private fun AdminLoginScreen(
    authError: String?,
    onLogin: (String, String) -> Unit
) {
    var username by remember { mutableStateOf("") }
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
                        color = NavyDeep,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CrispWhite)
                        }
                    }
                    Column {
                        Text("Admin Control Panel", style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                        Text("Protected Owner Access", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Surface(color = LiveRedSoft, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = LiveRedDark,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Admin Username") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_username_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Admin Password") },
                    leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
                )

                Button(
                    onClick = { onLogin(username, password) },
                    enabled = username.isNotBlank() && password.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_login_submit_button")
                ) {
                    Text("Unlock Admin Panel", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardScreen(
    uiState: EdTechUiState,
    onLogout: () -> Unit,
    onImportImage: suspend (Uri) -> String,
    onSaveBatch: (String?, String, String, String, String, Int, Int, String, List<String>, Boolean) -> Unit,
    onToggleBatchVisibility: (BatchEntity) -> Unit,
    onDeleteBatch: (String) -> Unit,
    onSaveBanner: (String?, String, String, String, String, String) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onJoinLiveAsAdmin: (LiveClassEntity) -> Unit,
    onStartLiveAsAdmin: (BatchEntity, String, String, LiveMode, String) -> Unit,
    onEndLiveClass: (LiveClassEntity) -> Unit,
    onCreateTeacher: (String, String, String, String, String) -> Unit,
    onToggleTeacherActive: (TeacherEntity) -> Unit,
    onResetTeacherPassword: (TeacherEntity) -> Unit,
    onApproveApplication: (TeacherApplicationEntity) -> Unit,
    onRejectApplication: (TeacherApplicationEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val pendingHiringCount = remember(uiState.teacherApplications) {
        uiState.teacherApplications.count { it.status == ApplicationStatus.PENDING.name }
    }
    val tabs = listOf(
        "Overview",
        "Batches",
        "Banners",
        "Live Monitor",
        "Teachers",
        if (pendingHiringCount > 0) "Hiring ($pendingHiringCount)" else "Hiring"
    )

    var showBatchDialog by remember { mutableStateOf(false) }
    var editingBatch by remember { mutableStateOf<BatchEntity?>(null) }
    var showBannerDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<BannerEntity?>(null) }
    var showCreateTeacherDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface)
    ) {
        Surface(color = NavyPrimary, contentColor = CrispWhite) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Admin Control Center", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                        Text("Logged in as Harsh", style = MaterialTheme.typography.bodySmall, color = CrispWhite.copy(alpha = 0.75f))
                    }
                    TextButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.textButtonColors(contentColor = CrispWhite),
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Logout")
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NavyPrimary,
                    contentColor = CrispWhite,
                    edgePadding = 12.dp
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("admin_tab_$idx")
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(uiState = uiState, onSelectTab = { selectedTab = it })
            1 -> AdminBatchesTab(
                batches = uiState.batches,
                onCreateBatch = {
                    editingBatch = null
                    showBatchDialog = true
                },
                onEditBatch = {
                    editingBatch = it
                    showBatchDialog = true
                },
                onToggleVisibility = onToggleBatchVisibility,
                onDeleteBatch = onDeleteBatch
            )
            2 -> AdminBannersTab(
                banners = uiState.banners,
                onAddBanner = {
                    editingBanner = null
                    showBannerDialog = true
                },
                onEditBanner = {
                    editingBanner = it
                    showBannerDialog = true
                },
                onDeleteBanner = onDeleteBanner
            )
            3 -> AdminLiveMonitorTab(
                uiState = uiState,
                onJoinLiveAsAdmin = onJoinLiveAsAdmin,
                onStartLiveAsAdmin = onStartLiveAsAdmin,
                onEndLiveClass = onEndLiveClass
            )
            4 -> AdminTeachersTab(
                teachers = uiState.teachers,
                onAddTeacher = { showCreateTeacherDialog = true },
                onCopyWhatsApp = { t -> copyTeacherCredentialsForWhatsApp(context, t) },
                onResetPassword = onResetTeacherPassword,
                onToggleActive = onToggleTeacherActive
            )
            5 -> AdminHiringInboxTab(
                applications = uiState.teacherApplications,
                teachers = uiState.teachers,
                onApprove = onApproveApplication,
                onReject = onRejectApplication,
                onCopyWhatsApp = { t -> copyTeacherCredentialsForWhatsApp(context, t) }
            )
        }
    }

    if (showBatchDialog) {
        BatchEditorDialog(
            existingBatch = editingBatch,
            teachers = uiState.teachers,
            onImportImage = onImportImage,
            onDismiss = { showBatchDialog = false },
            onSave = { existingId, title, examTag, desc, poster, orig, disc, start, teacherIds, active ->
                onSaveBatch(existingId, title, examTag, desc, poster, orig, disc, start, teacherIds, active)
                showBatchDialog = false
            }
        )
    }

    if (showBannerDialog) {
        BannerEditorDialog(
            existingBanner = editingBanner,
            batches = uiState.batches,
            onImportImage = onImportImage,
            onDismiss = { showBannerDialog = false },
            onSave = { existingId, title, sub, badge, img, targetBatch ->
                onSaveBanner(existingId, title, sub, badge, img, targetBatch)
                showBannerDialog = false
            }
        )
    }

    if (showCreateTeacherDialog) {
        CreateTeacherDialog(
            onDismiss = { showCreateTeacherDialog = false },
            onCreate = { name, phone, subject, qual, exp ->
                onCreateTeacher(name, phone, subject, qual, exp)
                showCreateTeacherDialog = false
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    uiState: EdTechUiState,
    onSelectTab: (Int) -> Unit
) {
    val activeLives = uiState.liveClasses.count { it.status == LiveStatus.LIVE.name }
    val pendingHiring = uiState.teacherApplications.count { it.status == ApplicationStatus.PENDING.name }
    val totalRevenue = uiState.enrollments.sumOf { it.amountPaidInr }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Active Batches",
                    value = "${uiState.batches.count { it.isActive }}/${uiState.batches.size}",
                    accent = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTab(1) }
                )
                MetricCard(
                    title = "Live Now",
                    value = "$activeLives",
                    accent = LiveRed,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTab(3) }
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Teachers",
                    value = "${uiState.teachers.count { it.isActive }}",
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTab(4) }
                )
                MetricCard(
                    title = "Hiring Inbox",
                    value = "$pendingHiring Pending",
                    accent = AmberDark,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTab(5) }
                )
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Total Enrollments & Revenue", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("₹$totalRevenue", style = MaterialTheme.typography.displaySmall, color = CrispWhite)
                    Text("${uiState.enrollments.size} enrolled batch passes persisted locally", style = MaterialTheme.typography.bodySmall, color = CrispWhite.copy(alpha = 0.78f))
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = TextSecondaryDark)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent)
        }
    }
}

@Composable
private fun AdminBatchesTab(
    batches: List<BatchEntity>,
    onCreateBatch: () -> Unit,
    onEditBatch: (BatchEntity) -> Unit,
    onToggleVisibility: (BatchEntity) -> Unit,
    onDeleteBatch: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onCreateBatch,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_create_batch_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Batch")
            }
        }
        items(batches, key = { it.id }) { batch ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ImageAsset(
                            uriOrResKey = batch.posterUri,
                            contentDescription = batch.title,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(batch.title, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                            Text("${batch.examTag} • ${if (batch.isActive) "Visible" else "Hidden"}", style = MaterialTheme.typography.labelSmall, color = if (batch.isActive) EmeraldDark else TextMutedDark)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("₹${batch.discountedPriceInr}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                                Text("₹${batch.originalPriceInr}", style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough), color = TextMutedDark)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEditBatch(batch) }, modifier = Modifier.weight(1f)) {
                            Text("Edit")
                        }
                        OutlinedButton(onClick = { onToggleVisibility(batch) }, modifier = Modifier.weight(1f)) {
                            Text(if (batch.isActive) "Hide" else "Show")
                        }
                        IconButton(onClick = { onDeleteBatch(batch.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Batch", tint = LiveRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBannersTab(
    banners: List<BannerEntity>,
    onAddBanner: () -> Unit,
    onEditBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onAddBanner,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Promotional Poster")
            }
        }
        items(banners, key = { it.id }) { banner ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    ImageAsset(
                        uriOrResKey = banner.imageUri,
                        contentDescription = banner.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(banner.title, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                    Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEditBanner(banner) }, modifier = Modifier.weight(1f)) {
                            Text("Edit Poster")
                        }
                        OutlinedButton(
                            onClick = { onDeleteBanner(banner.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveRed),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLiveMonitorTab(
    uiState: EdTechUiState,
    onJoinLiveAsAdmin: (LiveClassEntity) -> Unit,
    onStartLiveAsAdmin: (BatchEntity, String, String, LiveMode, String) -> Unit,
    onEndLiveClass: (LiveClassEntity) -> Unit
) {
    val activeOrUpcoming = remember(uiState.liveClasses) {
        uiState.liveClasses.filter { it.status != LiveStatus.ENDED.name }
    }
    var selectedBatch by remember(uiState.batches) { mutableStateOf(uiState.batches.firstOrNull()) }
    var batchMenuExpanded by remember { mutableStateOf(false) }
    var topic by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Physics") }
    var mode by remember { mutableStateOf(LiveMode.WEBRTC_ROOM) }
    var streamUrl by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Admin Instant Live Broadcast", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                    Box {
                        OutlinedButton(
                            onClick = { batchMenuExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                text = "Batch: ${selectedBatch?.title ?: "Select Batch"}",
                                modifier = Modifier.weight(1f),
                                color = NavyDeep
                            )
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = batchMenuExpanded,
                            onDismissRequest = { batchMenuExpanded = false }
                        ) {
                            uiState.batches.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text(b.title) },
                                    onClick = {
                                        selectedBatch = b
                                        batchMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == LiveMode.WEBRTC_ROOM, onClick = { mode = LiveMode.WEBRTC_ROOM }, label = { Text("WebRTC Room") }, modifier = Modifier.weight(1f))
                        FilterChip(selected = mode == LiveMode.YOUTUBE, onClick = { mode = LiveMode.YOUTUBE }, label = { Text("YouTube URL") }, modifier = Modifier.weight(1f))
                    }
                    if (mode == LiveMode.YOUTUBE) {
                        OutlinedTextField(value = streamUrl, onValueChange = { streamUrl = it }, label = { Text("YouTube Live URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = {
                            val b = selectedBatch ?: return@Button
                            if (topic.isNotBlank()) {
                                onStartLiveAsAdmin(b, subject, topic, mode, streamUrl)
                                topic = ""
                            }
                        },
                        enabled = selectedBatch != null && topic.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = LiveRed),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Start Live Class as Admin")
                    }
                }
            }
        }

        item {
            Text("Live & Upcoming Classes (${activeOrUpcoming.size})", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
        }

        items(activeOrUpcoming, key = { it.id }) { live ->
            val isLive = live.status == LiveStatus.LIVE.name
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, if (isLive) LiveRed else SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (isLive) PulsingLiveBadge() else Text(live.scheduledTime, style = MaterialTheme.typography.labelSmall, color = AmberDark)
                        Text(live.batchTitle, style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(live.topic, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
                    Text("Teacher: ${live.teacherName} • ${live.subject}", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onJoinLiveAsAdmin(live) }, modifier = Modifier.weight(1f)) {
                            Text("Join as Admin")
                        }
                        if (isLive) {
                            Button(
                                onClick = { onEndLiveClass(live) },
                                colors = ButtonDefaults.buttonColors(containerColor = LiveRed),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("End Class")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTeachersTab(
    teachers: List<TeacherEntity>,
    onAddTeacher: () -> Unit,
    onCopyWhatsApp: (TeacherEntity) -> Unit,
    onResetPassword: (TeacherEntity) -> Unit,
    onToggleActive: (TeacherEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onAddTeacher,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_teacher_button")
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Teacher & Auto-Generate ID")
            }
        }
        items(teachers, key = { it.id }) { teacher ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(teacher.name, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                            Text("${teacher.subject} • ${teacher.qualification}", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
                        }
                        Surface(
                            color = if (teacher.isActive) EmeraldSoft else LiveRedSoft,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (teacher.isActive) "ACTIVE" else "INACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (teacher.isActive) EmeraldDark else LiveRedDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(color = SoftIndigoBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "ID: ${teacher.id}   |   Password: ${teacher.password}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onCopyWhatsApp(teacher) },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { onResetPassword(teacher) }, modifier = Modifier.weight(1f)) {
                            Text("Reset PW", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { onToggleActive(teacher) }, modifier = Modifier.weight(1f)) {
                            Text(if (teacher.isActive) "Disable" else "Enable", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminHiringInboxTab(
    applications: List<TeacherApplicationEntity>,
    teachers: List<TeacherEntity>,
    onApprove: (TeacherApplicationEntity) -> Unit,
    onReject: (TeacherApplicationEntity) -> Unit,
    onCopyWhatsApp: (TeacherEntity) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (applications.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CrispWhite)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Inbox, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No teacher applications yet", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                    }
                }
            }
        } else {
            items(applications, key = { it.id }) { app ->
                val linkedTeacher = teachers.firstOrNull { it.id == app.generatedTeacherId }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(app.name, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                            Surface(
                                color = when (app.status) {
                                    ApplicationStatus.APPROVED.name -> EmeraldSoft
                                    ApplicationStatus.REJECTED.name -> LiveRedSoft
                                    else -> AmberSoft
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = app.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text("${app.subject} • ${app.qualification}", style = MaterialTheme.typography.bodySmall, color = TextPrimaryDark)
                        Text("Phone: ${app.phone} • Exp: ${app.experience}", style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)

                        if (app.demoVideoUrl.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.demoVideoUrl)))
                                    }
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Watch Demo Video")
                            }
                        }

                        if (app.status == ApplicationStatus.PENDING.name) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onApprove(app) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                    modifier = Modifier.weight(1.4f).testTag("approve_app_${app.id}")
                                ) {
                                    Text("Approve & Generate ID")
                                }
                                OutlinedButton(
                                    onClick = { onReject(app) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveRed),
                                    modifier = Modifier.weight(0.7f)
                                ) {
                                    Text("Reject")
                                }
                            }
                        } else if (linkedTeacher != null) {
                            Button(
                                onClick = { onCopyWhatsApp(linkedTeacher) },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy WhatsApp Login (${linkedTeacher.id} / ${linkedTeacher.password})")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun copyTeacherCredentialsForWhatsApp(context: Context, teacher: TeacherEntity) {
    val msg = """
        Welcome to VidyaPulse Faculty, ${teacher.name}!
        Your Teacher Portal credentials are ready:
        Teacher ID: ${teacher.id}
        Password: ${teacher.password}
        Subject: ${teacher.subject}
    """.trimIndent()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("VidyaPulse Teacher Credentials", msg))
    Toast.makeText(context, "Copied WhatsApp credentials for ${teacher.id}", Toast.LENGTH_SHORT).show()
}
