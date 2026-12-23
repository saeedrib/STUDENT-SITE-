package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Department
import com.example.data.model.NigerianDepartment
import com.example.data.model.NigerianDepartmentsDirectory
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableDepartmentSheet(
    firestoreDepartments: List<Department>,
    selectedCode: String,
    onDismiss: () -> Unit,
    onSelect: (code: String, name: String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var showOtherInput by remember { mutableStateOf(false) }
    var customDeptName by remember { mutableStateOf("") }

    val mergedList = remember(firestoreDepartments) {
        val map = linkedMapOf<String, NigerianDepartment>()
        firestoreDepartments.forEach { d ->
            map[d.code.uppercase()] = NigerianDepartment(
                code = d.code.uppercase(),
                name = d.name,
                faculty = d.faculty,
            )
        }
        NigerianDepartmentsDirectory.all.forEach { nd ->
            map.putIfAbsent(nd.code.uppercase(), nd)
        }
        map.values.sortedBy { it.name }
    }

    val filtered = remember(mergedList, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) mergedList
        else mergedList.filter {
            it.name.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.faculty.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (showOtherInput) "Enter Your Department" else "Select Department",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close department picker")
                }
            }

            if (showOtherInput) {
                Text(
                    text = "Can't find your department in the list? Type it below and tap Done.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = customDeptName,
                    onValueChange = { customDeptName = it },
                    label = { Text("Department Name") },
                    placeholder = { Text("e.g. Mechatronics Engineering") },
                    leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_dept_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextButton(
                        onClick = { showOtherInput = false },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Back to List")
                    }
                    Button(
                        onClick = {
                            val clean = customDeptName.trim()
                            if (clean.length >= 2) {
                                val code = NigerianDepartmentsDirectory.codeFromCustomName(clean)
                                onSelect(code, clean)
                            }
                        },
                        enabled = customDeptName.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("custom_dept_done_button"),
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search department, code, or faculty…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dept_search_input"),
                    shape = RoundedCornerShape(14.dp),
                )

                // Always-visible "Other" option at top
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showOtherInput = true }
                        .testTag("dept_other_option"),
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalIndigoSoft,
                    border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Rounded.AddCircleOutline,
                            contentDescription = null,
                            tint = RoyalIndigo,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = NigerianDepartmentsDirectory.OTHER_LABEL,
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalIndigo,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Type your department manually & tap Done",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filtered, key = { "${it.code}_${it.name}" }) { dept ->
                        val isSelected = dept.code.equals(selectedCode, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(dept.code, dept.name) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) RoyalIndigoSoft else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) RoyalIndigo else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dept.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${dept.code} • ${dept.faculty}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = RoyalIndigo,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No match found. Tap \"Other (Enter Department)\" above to add yours.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
