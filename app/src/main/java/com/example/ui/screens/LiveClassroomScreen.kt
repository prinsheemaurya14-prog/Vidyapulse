package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.data.local.LiveChatMessageEntity
import com.example.data.local.LiveClassEntity
import com.example.data.local.RecordedLectureEntity
import com.example.data.model.LiveMode
import com.example.data.model.LiveStatus
import com.example.data.model.PortalRole
import com.example.data.model.SenderRole
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.EdTechUiState

@Composable
fun LiveClassroomScreen(
    liveClass: LiveClassEntity,
    uiState: EdTechUiState,
    onBack: () -> Unit,
    onSendChat: (String) -> Unit,
    onTogglePinChat: (LiveChatMessageEntity) -> Unit,
    onLaunchPoll: (String, List<String>) -> Unit,
    onClearPoll: () -> Unit,
    onCastVote: (Int) -> Unit,
    onEndLiveClass: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val canModerate = uiState.session.activePortal == PortalRole.TEACHER ||
        uiState.session.activePortal == PortalRole.ADMIN
    val isLive = liveClass.status == LiveStatus.LIVE.name

    var chatInput by remember { mutableStateOf("") }
    var showPollCreator by remember { mutableStateOf(false) }

    val messages = remember(uiState.liveChatMessages, liveClass.id) {
        uiState.liveChatMessages.filter { it.liveClassId == liveClass.id }
    }
    val pinnedMessages = remember(messages) { messages.filter { it.isPinned } }

    var hasAvPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasAvPermissions = results.values.all { it }
    }

    LaunchedEffect(liveClass.mode) {
        if (liveClass.mode == LiveMode.WEBRTC_ROOM.name && !hasAvPermissions) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    val targetUrl = remember(liveClass) {
        if (liveClass.mode == LiveMode.WEBRTC_ROOM.name) {
            "https://meet.jit.si/${liveClass.roomCode}#config.prejoinPageEnabled=false&config.disableDeepLinking=true"
        } else {
            liveClass.streamUrl
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface)
            .navigationBarsPadding()
    ) {
        // PW-styled Top Classroom Header
        Surface(color = NavyDeep, contentColor = CrispWhite) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("live_room_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit Live Room",
                            tint = CrispWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isLive) PulsingLiveBadge()
                            Text(
                                text = liveClass.subject,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricBlue
                            )
                        }
                        Text(
                            text = liveClass.topic,
                            style = MaterialTheme.typography.titleSmall,
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open stream in browser",
                            tint = CrispWhite
                        )
                    }
                }

                // Teacher / Admin Live Controls
                if (canModerate) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showPollCreator = true },
                            border = BorderStroke(1.dp, ElectricBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("create_live_poll_button")
                        ) {
                            Icon(Icons.Filled.Poll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Quiz Poll", style = MaterialTheme.typography.labelMedium)
                        }
                        if (isLive) {
                            Button(
                                onClick = {
                                    onEndLiveClass()
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LiveRed,
                                    contentColor = CrispWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(42.dp)
                                    .testTag("end_live_class_button")
                            ) {
                                Icon(Icons.Filled.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("End & Save", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Responsive Video / WebRTC Player
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(NavyPrimary)
        ) {
            ClassroomWebViewPlayer(
                mode = if (liveClass.mode == LiveMode.WEBRTC_ROOM.name) LiveMode.WEBRTC_ROOM else LiveMode.YOUTUBE,
                url = targetUrl,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = NavyDeep.copy(alpha = 0.78f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (liveClass.mode == LiveMode.WEBRTC_ROOM.name) {
                        "WebRTC Room: ${liveClass.roomCode}"
                    } else {
                        "HD Stream • ${liveClass.teacherName}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispWhite,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Live Poll + Live Doubt Chat Container
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (liveClass.activePollQuestion.isNotBlank()) {
                item(key = "active_poll") {
                    LiveQuizPollWidget(
                        liveClass = liveClass,
                        selectedOption = uiState.pollVotes[liveClass.id],
                        canModerate = canModerate,
                        onVote = onCastVote,
                        onClearPoll = onClearPoll
                    )
                }
            }

            if (pinnedMessages.isNotEmpty()) {
                item(key = "pinned_chat") {
                    Surface(
                        color = AmberSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberHighlight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = AmberDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pinned by ${pinnedMessages.last().senderName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberDark
                                )
                                Text(
                                    text = pinnedMessages.last().message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimaryDark
                                )
                            }
                        }
                    }
                }
            }

            item(key = "chat_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Doubt Chat (${messages.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyDeep
                    )
                    Text(
                        text = if (canModerate) "Tap pin to highlight doubts" else "Ask your doubts live",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedDark
                    )
                }
            }

            if (messages.isEmpty()) {
                item(key = "empty_chat") {
                    Text(
                        text = "No doubts posted yet. Start the discussion below!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedDark,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    ChatMessageItem(
                        msg = msg,
                        canModerate = canModerate,
                        onTogglePin = { onTogglePinChat(msg) }
                    )
                }
            }
        }

        // Chat Input Bar
        Surface(
            color = CrispWhite,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Ask a doubt or reply...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_chat_input")
                )
                FilledIconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            onSendChat(chatInput)
                            chatInput = ""
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = RoyalBlue,
                        contentColor = CrispWhite
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_live_chat_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Chat")
                }
            }
        }
    }

    if (showPollCreator) {
        CreatePollDialog(
            onDismiss = { showPollCreator = false },
            onLaunch = { question, options ->
                onLaunchPoll(question, options)
                showPollCreator = false
            }
        )
    }
}

@Composable
fun RecordedLecturePlayerScreen(
    lecture: RecordedLectureEntity,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSurface)
            .navigationBarsPadding()
    ) {
        Surface(color = NavyDeep, contentColor = CrispWhite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CrispWhite
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${lecture.subject} • Recorded",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlue
                    )
                    Text(
                        text = lecture.topic,
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lecture.videoUrl)))
                    }
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open video externally",
                        tint = CrispWhite
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(NavyPrimary)
        ) {
            val mode = if (lecture.videoUrl.contains("meet.jit.si", ignoreCase = true)) {
                LiveMode.WEBRTC_ROOM
            } else {
                LiveMode.YOUTUBE
            }
            ClassroomWebViewPlayer(
                mode = mode,
                url = lecture.videoUrl,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = lecture.topic,
                style = MaterialTheme.typography.headlineSmall,
                color = NavyDeep
            )
            Text(
                text = "Faculty: ${lecture.teacherName} • ${lecture.durationLabel} • ${lecture.dateLabel}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryDark
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PW-Style Lecture Player",
                        style = MaterialTheme.typography.titleSmall,
                        color = RoyalBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Watch your recorded lecture seamlessly inside the app or tap the top-right button to open in YouTube/Browser.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryDark
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ClassroomWebViewPlayer(
    mode: LiveMode,
    url: String,
    modifier: Modifier = Modifier
) {
    val youtubeId = remember(url, mode) {
        if (mode == LiveMode.YOUTUBE) extractYouTubeVideoId(url) else null
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                webViewClient = WebViewClient()
                webChromeClient = object : WebChromeClient() {
                    override fun onPermissionRequest(request: PermissionRequest?) {
                        request?.grant(request.resources)
                    }
                }
            }
        },
        update = { webView ->
            if (youtubeId != null) {
                val embedHtml = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                      html, body { margin:0; padding:0; width:100%; height:100%; background:#0A192F; overflow:hidden; }
                      iframe { width:100%; height:100%; border:0; }
                    </style>
                    </head>
                    <body>
                      <iframe src="https://www.youtube-nocookie.com/embed/$youtubeId?playsinline=1&rel=0"
                              allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
                              allowfullscreen></iframe>
                    </body>
                    </html>
                """.trimIndent()
                if (webView.tag != youtubeId) {
                    webView.tag = youtubeId
                    webView.loadDataWithBaseURL(
                        "https://www.youtube-nocookie.com",
                        embedHtml,
                        "text/html",
                        "utf-8",
                        null
                    )
                }
            } else if (url.isNotBlank() && webView.tag != url) {
                webView.tag = url
                webView.loadUrl(url)
            }
        }
    )
}

private fun extractYouTubeVideoId(url: String): String? {
    val trimmed = url.trim()
    val patterns = listOf(
        Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/watch\\?.*v=([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/live/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([A-Za-z0-9_-]{11})")
    )
    for (pattern in patterns) {
        val match = pattern.find(trimmed)
        if (match != null) return match.groupValues[1]
    }
    return null
}

@Composable
private fun LiveQuizPollWidget(
    liveClass: LiveClassEntity,
    selectedOption: Int?,
    canModerate: Boolean,
    onVote: (Int) -> Unit,
    onClearPoll: () -> Unit
) {
    val options = remember(liveClass.activePollOptionsCsv) {
        liveClass.activePollOptionsCsv.split("|").filter { it.isNotBlank() }
    }
    val counts = remember(liveClass.activePollVotesCsv, options.size) {
        val parsed = liveClass.activePollVotesCsv.split("|").map { it.toIntOrNull() ?: 0 }
        List(options.size) { idx -> parsed.getOrElse(idx) { 0 } }
    }
    val totalVotes = counts.sum().coerceAtLeast(1)
    val labels = listOf("A", "B", "C", "D")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.5.dp, RoyalBlue.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Poll, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "LIVE QUIZ POLL • ${counts.sum()} votes",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalBlue
                    )
                }
                if (canModerate) {
                    TextButton(onClick = onClearPoll) {
                        Text("Close Poll", color = LiveRed)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = liveClass.activePollQuestion,
                style = MaterialTheme.typography.titleSmall,
                color = NavyDeep
            )
            Spacer(modifier = Modifier.height(10.dp))

            options.forEachIndexed { index, optionText ->
                val isSelected = selectedOption == index
                val pct = ((counts[index] * 100f) / totalVotes).toInt()
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) SoftIndigoBg else SlateSurface,
                    border = BorderStroke(1.dp, if (isSelected) RoyalBlue else SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { onVote(index) }
                        .testTag("poll_option_$index")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${labels.getOrElse(index) { "${index + 1}" }}. $optionText",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = NavyDeep,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { counts[index].toFloat() / totalVotes.toFloat() },
                            color = if (isSelected) RoyalBlue else ElectricBlue.copy(alpha = 0.5f),
                            trackColor = SlateBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    msg: LiveChatMessageEntity,
    canModerate: Boolean,
    onTogglePin: () -> Unit
) {
    val isStaff = msg.senderRole == SenderRole.TEACHER.name || msg.senderRole == SenderRole.ADMIN.name
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isStaff) SoftIndigoBg else CrispWhite,
        border = BorderStroke(1.dp, if (isStaff) RoyalBlue.copy(alpha = 0.35f) else SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = msg.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isStaff) RoyalBlue else NavyDeep
                    )
                    if (isStaff) {
                        Surface(
                            color = RoyalBlue,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = msg.senderRole,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = msg.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimaryDark
                )
            }
            if (canModerate) {
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = if (msg.isPinned) "Unpin doubt" else "Pin doubt",
                        tint = if (msg.isPinned) AmberDark else TextMutedDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePollDialog(
    onDismiss: () -> Unit,
    onLaunch: (String, List<String>) -> Unit
) {
    var question by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("Option A") }
    var optB by remember { mutableStateOf("Option B") }
    var optC by remember { mutableStateOf("Option C") }
    var optD by remember { mutableStateOf("Option D") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CrispWhite
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Launch Live Quiz Poll",
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyDeep
                )
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Poll Question *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (question.isNotBlank()) {
                                onLaunch(question, listOf(optA, optB, optC, optD))
                            }
                        },
                        enabled = question.isNotBlank()
                    ) {
                        Text("Launch Poll")
                    }
                }
            }
        }
    }
}
