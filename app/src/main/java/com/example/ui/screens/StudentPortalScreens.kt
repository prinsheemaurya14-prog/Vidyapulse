package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.LiveMode
import com.example.data.model.LiveStatus
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.EdTechUiState
import kotlinx.coroutines.delay

enum class StudentTab(val label: String) {
    HOME("Home"),
    LIVE("Live"),
    MY_BATCHES("My Batches"),
    APPLY_TEACH("Teach")
}

@Composable
fun StudentHomeScreen(
    uiState: EdTechUiState,
    onJoinLiveClass: (LiveClassEntity) -> Unit,
    onOpenBatchClassroom: (String) -> Unit,
    onRequestEnroll: (BatchEntity) -> Unit
) {
    val activeBatches = remember(uiState.batches) { uiState.batches.filter { it.isActive } }
    val activeLiveClasses = remember(uiState.liveClasses) {
        uiState.liveClasses.filter { it.status == LiveStatus.LIVE.name }
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }

    val tags = remember(activeBatches) {
        listOf("All") + activeBatches.map { it.examTag }.distinct()
    }

    val filteredBatches = remember(activeBatches, searchQuery, selectedTag) {
        activeBatches.filter { batch ->
            val matchesTag = selectedTag == "All" || batch.examTag == selectedTag
            val matchesQuery = searchQuery.isBlank() ||
                batch.title.contains(searchQuery, ignoreCase = true) ||
                batch.examTag.contains(searchQuery, ignoreCase = true) ||
                batch.assignedTeacherNamesCsv.contains(searchQuery, ignoreCase = true)
            matchesTag && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Live Now Alert Banner(s)
        if (activeLiveClasses.isNotEmpty()) {
            item(key = "live_now_header") {
                LiveNowAlertBanner(
                    liveClass = activeLiveClasses.first(),
                    onJoinClick = { onJoinLiveClass(activeLiveClasses.first()) }
                )
            }
        }

        // 2. Hero Banner Carousel
        if (uiState.banners.isNotEmpty()) {
            item(key = "hero_banners") {
                HeroBannerCarousel(
                    banners = uiState.banners,
                    onBannerClick = { banner ->
                        val targetBatch = activeBatches.firstOrNull { it.id == banner.targetBatchId }
                        if (targetBatch != null) {
                            if (targetBatch.id in uiState.enrolledBatchIds) {
                                onOpenBatchClassroom(targetBatch.id)
                            } else {
                                onRequestEnroll(targetBatch)
                            }
                        }
                    }
                )
            }
        }

        // 3. Search & Exam Filter Chips
        item(key = "search_and_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Explore Top Batches",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyDeep
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search JEE, NEET, Physics, Teachers...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CrispWhite,
                        unfocusedContainerColor = CrispWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_batch_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tags) { tag ->
                        FilterChip(
                            selected = selectedTag == tag,
                            onClick = { selectedTag = tag },
                            label = { Text(tag) }
                        )
                    }
                }
            }
        }

        // 4. Batch Storefront Cards
        if (filteredBatches.isEmpty()) {
            item(key = "empty_batches") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No matching batches found",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyDeep
                        )
                    }
                }
            }
        } else {
            items(filteredBatches, key = { it.id }) { batch ->
                val isEnrolled = batch.id in uiState.enrolledBatchIds
                val hasLiveNow = activeLiveClasses.any { it.batchId == batch.id }
                BatchPosterCard(
                    batch = batch,
                    isEnrolled = isEnrolled,
                    hasLiveNow = hasLiveNow,
                    onActionClick = {
                        if (isEnrolled) onOpenBatchClassroom(batch.id)
                        else onRequestEnroll(batch)
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroBannerCarousel(
    banners: List<BannerEntity>,
    onBannerClick: (BannerEntity) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4500)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val banner = banners[page]
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clickable { onBannerClick(banner) }
                    .testTag("hero_banner_${banner.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ImageAsset(
                        uriOrResKey = banner.imageUri,
                        contentDescription = banner.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NavyDeep.copy(alpha = 0.92f),
                                        NavyDeep.copy(alpha = 0.45f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (banner.badgeText.isNotBlank()) {
                            Surface(
                                color = AmberHighlight,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = banner.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = CrispWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (banners.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(banners.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) RoyalBlue else SlateBorder)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentLiveClassesScreen(
    uiState: EdTechUiState,
    onJoinLiveClass: (LiveClassEntity) -> Unit
) {
    val liveNow = remember(uiState.liveClasses) {
        uiState.liveClasses.filter { it.status == LiveStatus.LIVE.name }
    }
    val upcoming = remember(uiState.liveClasses) {
        uiState.liveClasses.filter { it.status == LiveStatus.UPCOMING.name }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Live Classrooms",
                style = MaterialTheme.typography.headlineMedium,
                color = NavyDeep
            )
            Text(
                text = "Interactive WebRTC camera rooms & HD streams with doubt chat",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryDark
            )
        }

        if (liveNow.isNotEmpty()) {
            item {
                Text(
                    text = "Streaming Right Now",
                    style = MaterialTheme.typography.titleMedium,
                    color = LiveRedDark
                )
            }
            items(liveNow, key = { it.id }) { live ->
                LiveNowAlertBanner(
                    liveClass = live,
                    onJoinClick = { onJoinLiveClass(live) }
                )
            }
        }

        item {
            Text(
                text = "Upcoming Schedule",
                style = MaterialTheme.typography.titleMedium,
                color = NavyDeep
            )
        }

        if (upcoming.isEmpty() && liveNow.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.LiveTv,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No live sessions scheduled right now",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyDeep
                        )
                    }
                }
            }
        } else {
            items(upcoming, key = { it.id }) { item ->
                UpcomingClassCard(liveClass = item)
            }
        }
    }
}

@Composable
private fun UpcomingClassCard(liveClass: LiveClassEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftIndigoBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (liveClass.mode == LiveMode.WEBRTC_ROOM.name) Icons.Filled.VideoCameraFront else Icons.Filled.OndemandVideo,
                    contentDescription = null,
                    tint = RoyalBlue
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = AmberSoft,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = liveClass.scheduledTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = liveClass.topic,
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyDeep
                )
                Text(
                    text = "${liveClass.subject} • ${liveClass.teacherName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryDark
                )
            }
        }
    }
}

@Composable
fun StudentMyBatchesScreen(
    uiState: EdTechUiState,
    onOpenBatchClassroom: (String) -> Unit,
    onExploreBatches: () -> Unit
) {
    val enrolledBatches = remember(uiState.batches, uiState.enrolledBatchIds) {
        uiState.batches.filter { it.id in uiState.enrolledBatchIds }
    }
    val activeLiveClasses = remember(uiState.liveClasses) {
        uiState.liveClasses.filter { it.status == LiveStatus.LIVE.name }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "My Enrolled Batches",
                style = MaterialTheme.typography.headlineMedium,
                color = NavyDeep
            )
            Text(
                text = "Welcome back, ${uiState.session.studentName}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryDark
            )
        }

        if (enrolledBatches.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CollectionsBookmark,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No Batches Enrolled Yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = NavyDeep
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Browse our JEE, NEET, and Foundation batches to start learning.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryDark
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onExploreBatches,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Explore Batches")
                        }
                    }
                }
            }
        } else {
            items(enrolledBatches, key = { it.id }) { batch ->
                BatchPosterCard(
                    batch = batch,
                    isEnrolled = true,
                    hasLiveNow = activeLiveClasses.any { it.batchId == batch.id },
                    onActionClick = { onOpenBatchClassroom(batch.id) }
                )
            }
        }
    }
}

@Composable
fun BatchClassroomScreen(
    batch: BatchEntity,
    uiState: EdTechUiState,
    onBack: () -> Unit,
    onJoinLiveClass: (LiveClassEntity) -> Unit,
    onPlayRecordedLecture: (RecordedLectureEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Live", "Recorded", "Notes & DPP", "Notices")
    var openNote by remember { mutableStateOf<StudyNoteEntity?>(null) }

    val batchLives = remember(uiState.liveClasses, batch.id) {
        uiState.liveClasses.filter { it.batchId == batch.id && it.status != LiveStatus.ENDED.name }
    }
    val liveNow = batchLives.filter { it.status == LiveStatus.LIVE.name }
    val upcoming = batchLives.filter { it.status == LiveStatus.UPCOMING.name }

    val batchRecorded = remember(uiState.recordedLectures, batch.id) {
        uiState.recordedLectures.filter { it.batchId == batch.id }
    }
    val batchNotes = remember(uiState.studyNotes, batch.id) {
        uiState.studyNotes.filter { it.batchId == batch.id }
    }
    val batchAnnouncements = remember(uiState.announcements, batch.id) {
        uiState.announcements.filter { it.batchId == batch.id }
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
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("classroom_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to My Batches",
                            tint = CrispWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = batch.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${batch.examTag} • ${batch.assignedTeacherNamesCsv}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (liveNow.isNotEmpty()) {
                        PulsingLiveBadge(modifier = Modifier.padding(end = 8.dp))
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NavyPrimary,
                    contentColor = CrispWhite
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (liveNow.isNotEmpty()) {
                        items(liveNow, key = { it.id }) { live ->
                            LiveNowAlertBanner(
                                liveClass = live,
                                onJoinClick = { onJoinLiveClass(live) }
                            )
                        }
                    }
                    if (upcoming.isNotEmpty()) {
                        item {
                            Text(
                                "Upcoming Classes",
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyDeep
                            )
                        }
                        items(upcoming, key = { it.id }) { up ->
                            UpcomingClassCard(liveClass = up)
                        }
                    }
                    if (liveNow.isEmpty() && upcoming.isEmpty()) {
                        item {
                            EmptySectionCard(
                                icon = Icons.Filled.LiveTv,
                                title = "No live classes right now",
                                subtitle = "Check Recorded Lectures or wait for your teacher to go live."
                            )
                        }
                    }
                }
                1 -> {
                    if (batchRecorded.isEmpty()) {
                        item {
                            EmptySectionCard(
                                icon = Icons.Filled.VideoLibrary,
                                title = "No recorded lectures yet",
                                subtitle = "Completed live classes are automatically saved here!"
                            )
                        }
                    } else {
                        items(batchRecorded, key = { it.id }) { lecture ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayRecordedLecture(lecture) }
                                    .testTag("recorded_lecture_${lecture.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(NavyDeep),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Play Lecture",
                                            tint = CrispWhite,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${lecture.subject} • ${lecture.dateLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = lecture.topic,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NavyDeep
                                        )
                                        Text(
                                            text = "${lecture.teacherName} • ${lecture.durationLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondaryDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (batchNotes.isEmpty()) {
                        item {
                            EmptySectionCard(
                                icon = Icons.Filled.Description,
                                title = "No Notes or DPPs uploaded",
                                subtitle = "Teachers will post PDFs & formula sheets here."
                            )
                        }
                    } else {
                        items(batchNotes, key = { it.id }) { note ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openNote = note }
                                    .testTag("study_note_${note.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(EmeraldSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PictureAsPdf,
                                            contentDescription = "Open Note",
                                            tint = EmeraldDark
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${note.noteType} • ${note.subject}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldDark
                                        )
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NavyDeep
                                        )
                                        Text(
                                            text = "By ${note.teacherName} • Tap to read/download",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondaryDark
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = "View or Download",
                                        tint = RoyalBlue
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    if (batchAnnouncements.isEmpty()) {
                        item {
                            EmptySectionCard(
                                icon = Icons.Filled.Campaign,
                                title = "No announcements yet",
                                subtitle = "Homework and schedule updates will appear here."
                            )
                        }
                    } else {
                        items(batchAnnouncements, key = { it.id }) { ann ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Campaign,
                                            contentDescription = null,
                                            tint = AmberDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = ann.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NavyDeep
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = ann.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimaryDark
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Posted by ${ann.authorName} (${ann.authorRole})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    openNote?.let { note ->
        NoteViewerDialog(note = note, onDismiss = { openNote = null })
    }
}

@Composable
private fun EmptySectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondaryDark)
        }
    }
}

@Composable
fun ApplyAsTeacherScreen(
    onSubmitApplication: (
        name: String,
        phone: String,
        qualification: String,
        subject: String,
        experience: String,
        demoVideoUrl: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var demoVideoUrl by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NavyDeep),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Join VidyaPulse Faculty",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Teach thousands of JEE, NEET & Board aspirants. Approved applicants receive a Teacher ID & Password directly from Admin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrispWhite.copy(alpha = 0.8f)
                )
            }
        }

        if (submitted) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSoft),
                border = BorderStroke(1.dp, EmeraldSuccess),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldDark)
                    Text(
                        text = "Application received! Admin can review & approve it in the Hiring Inbox.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldDark
                    )
                }
            }
        }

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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apply_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone / WhatsApp Number *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apply_phone_input")
                )
                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("Qualification (e.g., B.Tech IIT / M.Sc.) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apply_qual_input")
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject Expertise (Physics, Chem, Maths, Bio) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apply_subject_input")
                )
                OutlinedTextField(
                    value = experience,
                    onValueChange = { experience = it },
                    label = { Text("Teaching Experience (e.g., 4 Years)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apply_exp_input")
                )
                OutlinedTextField(
                    value = demoVideoUrl,
                    onValueChange = { demoVideoUrl = it },
                    label = { Text("Demo Lecture Link (YouTube / Drive)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("apply_demo_input")
                )

                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank() && subject.isNotBlank()) {
                            onSubmitApplication(
                                name,
                                phone,
                                qualification.ifBlank { "Graduate" },
                                subject,
                                experience.ifBlank { "1+ Year" },
                                demoVideoUrl
                            )
                            submitted = true
                            name = ""
                            phone = ""
                            qualification = ""
                            subject = ""
                            experience = ""
                            demoVideoUrl = ""
                        }
                    },
                    enabled = name.isNotBlank() && phone.isNotBlank() && subject.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_teacher_application_button")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Application", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
