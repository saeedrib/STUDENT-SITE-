package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.InstitutionType
import com.example.data.model.NigerianInstitution
import com.example.data.model.NigerianInstitutionsDirectory
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.VerifiedBlue

@Composable
fun BlueVerifiedBadge(
    modifier: Modifier = Modifier,
    sizeDp: Int = 16,
    contentDescription: String = "Verified Nigerian student",
) {
    Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = contentDescription,
        tint = VerifiedBlue,
        modifier = modifier.size(sizeDp.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableInstitutionSheet(
    allowAllSchools: Boolean = false,
    onDismiss: () -> Unit,
    onSelect: (NigerianInstitution) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<InstitutionType?>(null) }
    var selectedOwnership by remember { mutableStateOf("All") }

    val filtered = remember(query, selectedType, selectedOwnership) {
        NigerianInstitutionsDirectory.all.filter { inst ->
            val qMatch = query.isBlank() ||
                inst.name.contains(query, ignoreCase = true) ||
                inst.shortCode.contains(query, ignoreCase = true) ||
                inst.state.contains(query, ignoreCase = true)
            val tMatch = selectedType == null || inst.type == selectedType || inst.shortCode == "OTHER"
            val oMatch = selectedOwnership == "All" || inst.ownership.equals(selectedOwnership, ignoreCase = true) || inst.shortCode == "OTHER"
            qMatch && tMatch && oMatch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Select Nigerian Institution",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close institution picker")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search school name, acronym or state…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text("All Types") },
                )
                FilterChip(
                    selected = selectedType == InstitutionType.UNIVERSITY,
                    onClick = { selectedType = InstitutionType.UNIVERSITY },
                    label = { Text("Universities") },
                )
                FilterChip(
                    selected = selectedType == InstitutionType.POLYTECHNIC,
                    onClick = { selectedType = InstitutionType.POLYTECHNIC },
                    label = { Text("Polytechnics") },
                )
                FilterChip(
                    selected = selectedType == InstitutionType.COLLEGE_OF_EDUCATION,
                    onClick = { selectedType = InstitutionType.COLLEGE_OF_EDUCATION },
                    label = { Text("COEs") },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("All", "Federal", "State", "Private").forEach { owner ->
                    FilterChip(
                        selected = selectedOwnership == owner,
                        onClick = { selectedOwnership = owner },
                        label = { Text(owner) },
                    )
                }
            }

            Text(
                text = "${filtered.size} institutions across Nigeria (36 states & FCT)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
            ) {
                if (allowAllSchools) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(
                                        NigerianInstitution("All Schools", "ALL", InstitutionType.UNIVERSITY, "All", "Nigeria"),
                                    )
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = RoyalIndigo)
                            Text("All Schools (Nigeria)", style = MaterialTheme.typography.titleSmall, color = RoyalIndigo)
                        }
                        HorizontalDivider()
                    }
                }
                items(filtered, key = { "${it.shortCode}_${it.name}" }) { inst ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(inst) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = inst.displayLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${inst.ownership} ${inst.type.displayName} • ${inst.state}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}
