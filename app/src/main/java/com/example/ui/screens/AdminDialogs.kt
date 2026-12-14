package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.BannerEntity
import com.example.data.local.BatchEntity
import com.example.data.local.TeacherEntity
import com.example.ui.components.ImageAsset
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyDeep
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchEditorDialog(
    existingBatch: BatchEntity?,
    teachers: List<TeacherEntity>,
    onImportImage: suspend (Uri) -> String,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(existingBatch?.title ?: "") }
    var examTag by remember { mutableStateOf(existingBatch?.examTag ?: "JEE Main & Adv") }
    var description by remember { mutableStateOf(existingBatch?.description ?: "") }
    var posterUri by remember { mutableStateOf(existingBatch?.posterUri ?: "res:img_batch_lakshya") }
    var originalPrice by remember { mutableStateOf(existingBatch?.originalPriceInr?.toString() ?: "5999") }
    var discountedPrice by remember { mutableStateOf(existingBatch?.discountedPriceInr?.toString() ?: "2999") }
    var startDate by remember { mutableStateOf(existingBatch?.startDate ?: "01 Feb 2026") }
    var isActive by remember { mutableStateOf(existingBatch?.isActive ?: true) }
    var selectedTeacherIds by remember {
        mutableStateOf(
            existingBatch?.assignedTeacherIdsCsv
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: teachers.take(1).map { it.id }.toSet()
        )
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { posterUri = onImportImage(uri) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CrispWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existingBatch == null) "Create New Batch" else "Edit Batch",
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyDeep
                )

                ImageAsset(
                    uriOrResKey = posterUri,
                    contentDescription = "Poster Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                    OutlinedButton(
                        onClick = { posterUri = "res:img_batch_lakshya" },
                        modifier = Modifier.weight(0.6f)
                    ) { Text("JEE Art") }
                    OutlinedButton(
                        onClick = { posterUri = "res:img_batch_arjuna" },
                        modifier = Modifier.weight(0.6f)
                    ) { Text("NEET Art") }
                }

                OutlinedTextField(
                    value = posterUri,
                    onValueChange = { posterUri = it },
                    label = { Text("Poster Image URL or Preset") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Batch Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = examTag,
                    onValueChange = { examTag = it },
                    label = { Text("Class / Exam Tag *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Batch Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = originalPrice,
                        onValueChange = { originalPrice = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Original ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountedPrice,
                        onValueChange = { discountedPrice = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Offer ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Assign Teachers", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    teachers.forEach { t ->
                        val selected = t.id in selectedTeacherIds
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedTeacherIds = if (selected) selectedTeacherIds - t.id else selectedTeacherIds + t.id
                            },
                            label = { Text("${t.name} (${t.id})") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    existingBatch?.id,
                                    title,
                                    examTag.ifBlank { "Boards" },
                                    description,
                                    posterUri,
                                    originalPrice.toIntOrNull() ?: 4999,
                                    discountedPrice.toIntOrNull() ?: 2499,
                                    startDate,
                                    selectedTeacherIds.toList(),
                                    isActive
                                )
                            }
                        },
                        enabled = title.isNotBlank()
                    ) { Text("Save Batch") }
                }
            }
        }
    }
}

@Composable
fun BannerEditorDialog(
    existingBanner: BannerEntity?,
    batches: List<BatchEntity>,
    onImportImage: suspend (Uri) -> String,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        title: String,
        subtitle: String,
        badgeText: String,
        imageUri: String,
        targetBatchId: String
    ) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(existingBanner?.title ?: "") }
    var subtitle by remember { mutableStateOf(existingBanner?.subtitle ?: "") }
    var badgeText by remember { mutableStateOf(existingBanner?.badgeText ?: "NEW LAUNCH") }
    var imageUri by remember { mutableStateOf(existingBanner?.imageUri ?: "res:img_banner_jee") }
    var targetBatchId by remember { mutableStateOf(existingBanner?.targetBatchId ?: batches.firstOrNull()?.id.orEmpty()) }
    var batchMenuExpanded by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { imageUri = onImportImage(uri) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CrispWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existingBanner == null) "Add Home Poster" else "Edit Home Poster",
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyDeep
                )
                ImageAsset(
                    uriOrResKey = imageUri,
                    contentDescription = "Banner Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }
                    OutlinedButton(onClick = { imageUri = "res:img_banner_jee" }) { Text("Banner 1") }
                    OutlinedButton(onClick = { imageUri = "res:img_banner_foundation" }) { Text("Banner 2") }
                }
                OutlinedTextField(value = imageUri, onValueChange = { imageUri = it }, label = { Text("Image URL / Preset") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = badgeText, onValueChange = { badgeText = it }, label = { Text("Promo Badge") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Box {
                    val linkedName = batches.firstOrNull { it.id == targetBatchId }?.title ?: "None"
                    OutlinedButton(
                        onClick = { batchMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Link to Batch: $linkedName", modifier = Modifier.weight(1f))
                    }
                    DropdownMenu(expanded = batchMenuExpanded, onDismissRequest = { batchMenuExpanded = false }) {
                        batches.forEach { b ->
                            DropdownMenuItem(text = { Text(b.title) }, onClick = {
                                targetBatchId = b.id
                                batchMenuExpanded = false
                            })
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(existingBanner?.id, title, subtitle, badgeText, imageUri, targetBatchId)
                            }
                        },
                        enabled = title.isNotBlank()
                    ) { Text("Save Banner") }
                }
            }
        }
    }
}

@Composable
fun CreateTeacherDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, phone: String, subject: String, qualification: String, experience: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = CrispWhite) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Create Teacher & Auto-Generate ID", style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Teacher Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && subject.isNotBlank()) {
                                onCreate(
                                    name,
                                    phone,
                                    subject,
                                    qualification.ifBlank { "M.Sc. / B.Tech" },
                                    experience.ifBlank { "2+ Years" }
                                )
                            }
                        },
                        enabled = name.isNotBlank() && subject.isNotBlank()
                    ) { Text("Generate ID & Pass") }
                }
            }
        }
    }
}
