package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BatchEntity
import com.example.data.local.LiveClassEntity
import com.example.data.local.StudyNoteEntity
import com.example.data.model.PortalRole
import com.example.ui.theme.*
import java.io.File
import kotlin.math.absoluteValue

@Composable
fun TopPortalSwitcherBar(
    activePortal: PortalRole,
    liveCount: Int,
    onSwitchPortal: (PortalRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavyDeep,
        contentColor = CrispWhite,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(RoyalBlue, ElectricBlue)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "VidyaPulse Logo",
                            tint = CrispWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "VidyaPulse",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispWhite
                            )
                            if (liveCount > 0) {
                                Surface(
                                    color = LiveRed,
                                    shape = RoundedCornerShape(99.dp)
                                ) {
                                    Text(
                                        text = "$liveCount LIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrispWhite,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "JEE • NEET • Foundation",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Unified 3-Portal Switcher Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyPrimary)
                    .border(1.dp, CrispWhite.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PortalRole.entries.forEach { role ->
                    val selected = activePortal == role
                    val icon = when (role) {
                        PortalRole.STUDENT -> Icons.Filled.School
                        PortalRole.TEACHER -> Icons.Filled.CastForEducation
                        PortalRole.ADMIN -> Icons.Filled.AdminPanelSettings
                    }
                    Surface(
                        color = if (selected) CrispWhite else Color.Transparent,
                        contentColor = if (selected) NavyDeep else CrispWhite.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("portal_tab_${role.name.lowercase()}")
                            .clickable { onSwitchPortal(role) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = role.label,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = role.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImageAsset(
    uriOrResKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val bundledResId = remember(uriOrResKey) {
        when (uriOrResKey) {
            "res:img_banner_jee" -> R.drawable.img_banner_jee_1797272073913
            "res:img_banner_foundation" -> R.drawable.img_banner_foundation_1797272074870
            "res:img_batch_lakshya" -> R.drawable.img_batch_lakshya_1797272075298
            "res:img_batch_arjuna" -> R.drawable.img_batch_arjuna_1797272075353
            else -> null
        }
    }

    if (bundledResId != null) {
        Image(
            painter = painterResource(id = bundledResId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else if (uriOrResKey.isNotBlank()) {
        val model: Any = remember(uriOrResKey) {
            if (uriOrResKey.startsWith("file://")) File(uriOrResKey.removePrefix("file://"))
            else uriOrResKey
        }
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            placeholder = painterResource(id = R.drawable.img_batch_lakshya_1797272075298),
            error = painterResource(id = R.drawable.img_batch_lakshya_1797272075298),
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(colors = listOf(NavyDeep, RoyalBlue))
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoStories,
                contentDescription = contentDescription,
                tint = CrispWhite.copy(alpha = 0.5f),
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
fun PulsingLiveBadge(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val scale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    Surface(
        color = LiveRed,
        shape = RoundedCornerShape(99.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(CrispWhite)
            )
            Text(
                text = "LIVE NOW",
                style = MaterialTheme.typography.labelSmall,
                color = CrispWhite
            )
        }
    }
}

@Composable
fun LiveNowAlertBanner(
    liveClass: LiveClassEntity,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyDeep),
        border = BorderStroke(1.5.dp, LiveRed.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PulsingLiveBadge()
                Text(
                    text = liveClass.subject,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricBlue
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = liveClass.topic,
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${liveClass.batchTitle} • by ${liveClass.teacherName}",
                style = MaterialTheme.typography.bodySmall,
                color = CrispWhite.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onJoinClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LiveRed,
                    contentColor = CrispWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("join_live_banner_button_${liveClass.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircleFilled,
                    contentDescription = "Join Live Class",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "JOIN LIVE CLASS",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun BatchPosterCard(
    batch: BatchEntity,
    isEnrolled: Boolean,
    hasLiveNow: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val discountPct = remember(batch.originalPriceInr, batch.discountedPriceInr) {
        if (batch.originalPriceInr > 0 && batch.discountedPriceInr < batch.originalPriceInr) {
            ((batch.originalPriceInr - batch.discountedPriceInr) * 100) / batch.originalPriceInr
        } else 0
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SlateBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                ImageAsset(
                    uriOrResKey = batch.posterUri,
                    contentDescription = "${batch.title} poster",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, NavyDeep.copy(alpha = 0.65f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = NavyDeep.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = batch.examTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (hasLiveNow) {
                        PulsingLiveBadge()
                    } else if (isEnrolled) {
                        Surface(
                            color = EmeraldSuccess,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "ENROLLED",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = batch.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = batch.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Assigned Teachers",
                        tint = RoyalBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = batch.assignedTeacherNamesCsv.ifBlank { "Expert Faculty" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimaryDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = "Start Date",
                        tint = TextMutedDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Starts ${batch.startDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryDark
                    )
                }

                HorizontalDivider(
                    color = SlateBorder,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "₹${batch.discountedPriceInr}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyDeep
                            )
                            if (batch.originalPriceInr > batch.discountedPriceInr) {
                                Text(
                                    text = "₹${batch.originalPriceInr}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = TextMutedDark
                                )
                            }
                        }
                        if (discountPct > 0) {
                            Text(
                                text = "Save $discountPct% • Limited Offer",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark
                            )
                        }
                    }

                    Button(
                        onClick = onActionClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEnrolled) EmeraldSuccess else RoyalBlue,
                            contentColor = CrispWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("batch_action_${batch.id}")
                    ) {
                        Icon(
                            imageVector = if (isEnrolled) Icons.Filled.MenuBook else Icons.Filled.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEnrolled) "OPEN CLASSROOM" else "BUY NOW",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UpiPaymentDialog(
    batch: BatchEntity,
    defaultStudentName: String,
    onDismiss: () -> Unit,
    onConfirmPayment: (String) -> Unit
) {
    var studentName by remember { mutableStateOf(defaultStudentName) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CrispWhite,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "UPI Instant Checkout",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyDeep
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = batch.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalBlue
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Deterministic crisp UPI QR Canvas
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CrispWhite,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.padding(4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        UpiQrCanvas(
                            seed = "${batch.id}_${batch.discountedPriceInr}",
                            modifier = Modifier.size(148.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "UPI ID: vidyapulse.pay@okicici",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondaryDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = SoftIndigoBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payable Amount",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NavyDeep
                        )
                        Text(
                            text = "₹${batch.discountedPriceInr}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyDeep
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Student Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_student_name_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onConfirmPayment(studentName.ifBlank { "Student" }) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSuccess,
                        contentColor = CrispWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_upi_payment_button")
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirm Payment ₹${batch.discountedPriceInr}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun UpiQrCanvas(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val grid = 21
        val cellSize = size.width / grid
        val hashBase = seed.hashCode().absoluteValue

        fun drawFinder(startX: Int, startY: Int) {
            drawRect(
                color = NavyDeep,
                topLeft = Offset(startX * cellSize, startY * cellSize),
                size = Size(cellSize * 7, cellSize * 7)
            )
            drawRect(
                color = CrispWhite,
                topLeft = Offset((startX + 1) * cellSize, (startY + 1) * cellSize),
                size = Size(cellSize * 5, cellSize * 5)
            )
            drawRect(
                color = NavyDeep,
                topLeft = Offset((startX + 2) * cellSize, (startY + 2) * cellSize),
                size = Size(cellSize * 3, cellSize * 3)
            )
        }

        for (y in 0 until grid) {
            for (x in 0 until grid) {
                val inFinder = (x < 8 && y < 8) || (x >= grid - 8 && y < 8) || (x < 8 && y >= grid - 8)
                if (!inFinder) {
                    val bit = ((x * 31 + y * 17 + hashBase) % 5) < 2
                    if (bit) {
                        drawRect(
                            color = NavyDeep,
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize * 0.92f, cellSize * 0.92f)
                        )
                    }
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(grid - 7, 0)
        drawFinder(0, grid - 7)
    }
}

@Composable
fun NoteViewerDialog(
    note: StudyNoteEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isUrl = remember(note.fileUrlOrContent) {
        note.fileUrlOrContent.startsWith("http://") || note.fileUrlOrContent.startsWith("https://")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CrispWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SoftIndigoBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${note.noteType} • ${note.subject}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close note")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyDeep
                )
                Text(
                    text = "Uploaded by ${note.teacherName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedDark
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SlateBorder)

                if (isUrl) {
                    Text(
                        text = "External PDF / Study Document Link:",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondaryDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = note.fileUrlOrContent,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalBlue
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(note.fileUrlOrContent))
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open / Download PDF")
                    }
                } else {
                    Surface(
                        color = SlateSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = note.fileUrlOrContent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimaryDark,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
