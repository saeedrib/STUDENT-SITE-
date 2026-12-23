package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Announcement
import com.example.data.model.Department
import com.example.data.model.InstitutionType
import com.example.data.model.UpdateCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRegistryDialog(
    departments: List<Department>,
    onDismiss: () -> Unit,
    onAddSingle: (regNumber: String, inst: String, dept: String, level: String, expectedName: String) -> Unit,
    onAddBatch: (prefix: String, start: Int, end: Int, pad: Int, inst: String, dept: String, level: String) -> Unit,
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Single, 1 = Batch Range
    var singleReg by remember { mutableStateOf("") }
    var expectedName by remember { mutableStateOf("") }
    var prefix by remember { mutableStateOf("FSS/") }
    var startText by remember { mutableStateOf("1") }
    var endText by remember { mutableStateOf("15") }

    var inst by remember { mutableStateOf(InstitutionType.UNIVERSITY) }
    var deptCode by remember { mutableStateOf(departments.firstOrNull()?.code ?: "CSC") }
    var level by remember { mutableStateOf(InstitutionType.UNIVERSITY.defaultLevels.first()) }
    var instExpanded by remember { mutableStateOf(false) }
    var deptExpanded by remember { mutableStateOf(false) }
    var levelExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Official Reg Numbers") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = mode == 0,
                        onClick = { mode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                    ) { Text("Single") }
                    SegmentedButton(
                        selected = mode == 1,
                        onClick = { mode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                    ) { Text("Batch Range") }
                }

                if (mode == 0) {
                    OutlinedTextField(
                        value = singleReg,
                        onValueChange = { singleReg = it.uppercase() },
                        label = { Text("Reg Number") },
                        placeholder = { Text("FSS/... or 24U/...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    OutlinedTextField(
                        value = expectedName,
                        onValueChange = { expectedName = it },
                        label = { Text("Expected Student Name (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                } else {
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = { prefix = it.uppercase() },
                        label = { Text("Prefix") },
                        placeholder = { Text("e.g. FSS/ or FS/ or 24U/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startText,
                            onValueChange = { startText = it.filter(Char::isDigit) },
                            label = { Text("Start") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = endText,
                            onValueChange = { endText = it.filter(Char::isDigit) },
                            label = { Text("End (max 50)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }

                ExposedDropdownMenuBox(expanded = instExpanded, onExpandedChange = { instExpanded = it }) {
                    OutlinedTextField(
                        value = inst.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Institution Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(expanded = instExpanded, onDismissRequest = { instExpanded = false }) {
                        InstitutionType.entries.forEach { i ->
                            DropdownMenuItem(
                                text = { Text(i.displayName) },
                                onClick = {
                                    inst = i
                                    level = i.defaultLevels.first()
                                    instExpanded = false
                                },
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = deptExpanded,
                        onExpandedChange = { deptExpanded = it },
                        modifier = Modifier.weight(1f),
                    ) {
                        OutlinedTextField(
                            value = deptCode,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dept") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(12.dp),
                        )
                        ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                            val opts = if (departments.isEmpty()) listOf("CSC", "ENG", "ACC", "EDU") else departments.map { it.code }
                            opts.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { deptCode = c; deptExpanded = false })
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = levelExpanded,
                        onExpandedChange = { levelExpanded = it },
                        modifier = Modifier.weight(1f),
                    ) {
                        OutlinedTextField(
                            value = level,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Level") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(12.dp),
                        )
                        ExposedDropdownMenu(expanded = levelExpanded, onDismissRequest = { levelExpanded = false }) {
                            inst.defaultLevels.forEach { l ->
                                DropdownMenuItem(text = { Text(l) }, onClick = { level = l; levelExpanded = false })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (mode == 0) {
                        onAddSingle(singleReg, inst.displayName, deptCode, level, expectedName)
                    } else {
                        val s = startText.toIntOrNull() ?: 1
                        val e = endText.toIntOrNull() ?: s
                        onAddBatch(prefix, s, e, 3, inst.displayName, deptCode, level)
                    }
                },
            ) {
                Text(if (mode == 0) "Add Number" else "Generate Batch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementEditorDialog(
    existing: Announcement?,
    departments: List<Department>,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        title: String,
        body: String,
        category: UpdateCategory,
        departmentCode: String,
        institutionType: String,
        level: String,
        pinned: Boolean,
        published: Boolean,
        eventDateLabel: String,
        venue: String,
    ) -> Unit,
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var body by remember { mutableStateOf(existing?.body.orEmpty()) }
    var category by remember { mutableStateOf(UpdateCategory.fromRaw(existing?.category)) }
    var deptCode by remember { mutableStateOf(existing?.departmentCode ?: "ALL") }
    var institutionType by remember { mutableStateOf(existing?.institutionType ?: "All Institutions") }
    var level by remember { mutableStateOf(existing?.level ?: "All Levels") }
    var eventDateLabel by remember { mutableStateOf(existing?.eventDateLabel.orEmpty()) }
    var venue by remember { mutableStateOf(existing?.venue.orEmpty()) }
    var pinned by remember { mutableStateOf(existing?.pinned ?: false) }
    var published by remember { mutableStateOf(existing?.published ?: true) }

    var catExp by remember { mutableStateOf(false) }
    var deptExp by remember { mutableStateOf(false) }
    var instExp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Post Department Update" else "Edit Update") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message / Timetable Details") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenuBox(expanded = catExp, onExpandedChange = { catExp = it }) {
                    OutlinedTextField(
                        value = category.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(expanded = catExp, onDismissRequest = { catExp = false }) {
                        UpdateCategory.entries.forEach { c ->
                            DropdownMenuItem(text = { Text(c.label) }, onClick = { category = c; catExp = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(expanded = deptExp, onExpandedChange = { deptExp = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = deptCode,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dept") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExp) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(12.dp),
                        )
                        ExposedDropdownMenu(expanded = deptExp, onDismissRequest = { deptExp = false }) {
                            val opts = listOf("ALL") + departments.map { it.code }
                            opts.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { deptCode = c; deptExp = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = level,
                        onValueChange = { level = it },
                        label = { Text("Level") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
                ExposedDropdownMenuBox(expanded = instExp, onExpandedChange = { instExp = it }) {
                    OutlinedTextField(
                        value = institutionType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target Institution") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(expanded = instExp, onDismissRequest = { instExp = false }) {
                        val opts = listOf("All Institutions") + InstitutionType.entries.map { it.displayName }
                        opts.forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = { institutionType = item; instExp = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = eventDateLabel,
                    onValueChange = { eventDateLabel = it },
                    label = { Text("Date / Time (Optional)") },
                    placeholder = { Text("e.g. Mon, 22 Dec • 9:00 AM") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue (Optional)") },
                    placeholder = { Text("e.g. CBT Hall A") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                    Text("Pin to top")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = published, onCheckedChange = { published = it })
                    Text("Published (visible to students)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        existing?.id,
                        title,
                        body,
                        category,
                        deptCode,
                        institutionType,
                        level,
                        pinned,
                        published,
                        eventDateLabel,
                        venue,
                    )
                },
            ) {
                Text(if (existing == null) "Publish" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentEditorDialog(
    existing: Department?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        code: String,
        name: String,
        faculty: String,
        institutionType: String,
        regPrefix: String,
        active: Boolean,
    ) -> Unit,
) {
    var code by remember { mutableStateOf(existing?.code.orEmpty()) }
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var faculty by remember { mutableStateOf(existing?.faculty.orEmpty()) }
    var regPrefix by remember { mutableStateOf(existing?.regPrefix ?: "FSS/") }
    var inst by remember { mutableStateOf(InstitutionType.fromLabel(existing?.institutionType)) }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var instExp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Department" else "Edit Department") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text("Dept Code (e.g. CSC)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Department Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = faculty,
                    onValueChange = { faculty = it },
                    label = { Text("Faculty / School") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenuBox(expanded = instExp, onExpandedChange = { instExp = it }) {
                    OutlinedTextField(
                        value = inst.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Institution Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(expanded = instExp, onDismissRequest = { instExp = false }) {
                        InstitutionType.entries.forEach { i ->
                            DropdownMenuItem(text = { Text(i.displayName) }, onClick = { inst = i; instExp = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = regPrefix,
                    onValueChange = { regPrefix = it.uppercase() },
                    label = { Text("Official Reg Prefix") },
                    placeholder = { Text("e.g. FSS/ or FS/ or 24U/") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text("Active & visible to students")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(existing?.id, code, name, faculty, inst.displayName, regPrefix, active) },
            ) {
                Text("Save Department")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRegPatternDialog(
    onDismiss: () -> Unit,
    onSave: (
        schoolName: String,
        institutionType: String,
        sampleFormat: String,
        regexPattern: String,
        notes: String,
    ) -> Unit,
) {
    var schoolName by remember { mutableStateOf("") }
    var inst by remember { mutableStateOf(InstitutionType.UNIVERSITY) }
    var sampleFormat by remember { mutableStateOf("") }
    var regexPattern by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var instExp by remember { mutableStateOf(false) }

    val regexError = remember(regexPattern) {
        if (regexPattern.isBlank()) null
        else try {
            Regex(regexPattern)
            null
        } catch (e: Exception) {
            "Invalid regex syntax"
        }
    }
    val sampleMatches = remember(sampleFormat, regexPattern) {
        if (sampleFormat.isBlank() || regexPattern.isBlank() || regexError != null) null
        else try {
            Regex(regexPattern, RegexOption.IGNORE_CASE).matches(sampleFormat.trim().uppercase())
        } catch (_: Exception) {
            null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add School Format Rule") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text("School Name") },
                    placeholder = { Text("e.g. Adamawa State University, Mubi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenuBox(expanded = instExp, onExpandedChange = { instExp = it }) {
                    OutlinedTextField(
                        value = inst.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Institution Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(expanded = instExp, onDismissRequest = { instExp = false }) {
                        InstitutionType.entries.forEach { i ->
                            DropdownMenuItem(text = { Text(i.displayName) }, onClick = { inst = i; instExp = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = sampleFormat,
                    onValueChange = { sampleFormat = it.uppercase() },
                    label = { Text("Sample Reg Number") },
                    placeholder = { Text("e.g. FSS/... or FS/... or 24U/...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = regexPattern,
                    onValueChange = { regexPattern = it },
                    label = { Text("Regex Pattern") },
                    placeholder = { Text("^[A-Z]{2,4}/[A-Z]{2,4}/\\d{2}[UD]/\\d{3,5}$") },
                    isError = regexError != null,
                    supportingText = {
                        when {
                            regexError != null -> Text(regexError)
                            sampleMatches == true -> Text("Matches sample reg number!")
                            sampleMatches == false -> Text("Does not match sample above yet.")
                            else -> Text("Use standard regex to match this school's format.")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("e.g. Modern UTME/DE format") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        schoolName.trim(),
                        inst.displayName,
                        sampleFormat.trim().uppercase(),
                        regexPattern.trim(),
                        notes.trim(),
                    )
                },
                enabled = schoolName.isNotBlank() && sampleFormat.isNotBlank() && regexPattern.isNotBlank() && regexError == null,
            ) {
                Text("Save Rule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

