package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ItemCondition
import com.example.data.model.MarketplaceCategory
import com.example.data.model.MarketplaceItem
import com.example.data.model.NigerianInstitution
import com.example.data.model.StudentRecord
import com.example.data.model.UiState
import com.example.ui.components.BlueVerifiedBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PortalImageUtils
import com.example.ui.components.SearchableInstitutionSheet
import com.example.ui.components.StatusPill
import com.example.ui.components.dialSellerPhone
import com.example.ui.components.formatNaira
import com.example.ui.components.formatPortalTimestamp
import com.example.ui.components.openWhatsAppChat
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.RoyalIndigoSoft
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MarketplaceScreen(
    itemsState: UiState<List<MarketplaceItem>>,
    currentUserId: String,
    activeStudent: StudentRecord?,
    isAdmin: Boolean,
    isBusy: Boolean,
    onCreateItem: (
        title: String,
        description: String,
        priceNaira: Long,
        category: MarketplaceCategory,
        condition: ItemCondition,
        schoolName: String,
        sellerPhone: String,
        imageBase64: String,
        onDone: () -> Unit,
    ) -> Unit,
    onRecordOrder: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<MarketplaceCategory?>(null) }
    var selectedSchoolFilter by remember { mutableStateOf("ALL") }
    var showSchoolFilterSheet by remember { mutableStateOf(false) }
    var showSellDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
        ) {
            // Hero Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(RoyalIndigo, RoyalIndigoDark)))
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Campus Marketplace",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = "Buy & sell gas cylinders, gadgets, handouts, hostel items & services.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showSchoolFilterSheet = true }
                                .testTag("market_school_filter_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.AccountBalance, contentDescription = "Filter by school", tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (selectedSchoolFilter == "ALL") "All Schools" else selectedSchoolFilter.take(14),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All Items") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalIndigo,
                        selectedLabelColor = Color.White,
                    ),
                )
                MarketplaceCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = marketplaceCategoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalIndigo,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (itemsState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Storefront,
                        title = "Marketplace unavailable",
                        message = itemsState.message,
                    )
                }
                is UiState.Success -> {
                    val filtered = itemsState.data.filter { item ->
                        val catOk = selectedCategory == null || MarketplaceCategory.fromRaw(item.category) == selectedCategory
                        val schoolOk = selectedSchoolFilter == "ALL" ||
                            item.schoolName.equals(selectedSchoolFilter, ignoreCase = true) ||
                            item.schoolName.contains(selectedSchoolFilter, ignoreCase = true)
                        catOk && schoolOk
                    }

                    if (filtered.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Rounded.Storefront,
                                title = "No items listed yet",
                                message = if (selectedSchoolFilter == "ALL") {
                                    "List your cooking gas, textbooks, phones, or services for fellow students."
                                } else {
                                    "No items found for $selectedSchoolFilter yet. Try All Schools or post the first item."
                                },
                                action = {
                                    Button(
                                        onClick = { showSellDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                                        modifier = Modifier.testTag("market_empty_sell_button"),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text("Post Item for Sale")
                                    }
                                },
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                val isSeller = item.sellerUid == currentUserId
                                MarketplaceItemCard(
                                    item = item,
                                    isSeller = isSeller,
                                    canDelete = isSeller || isAdmin,
                                    onWhatsApp = {
                                        if (!isSeller) onRecordOrder(item.id)
                                        openWhatsAppChat(
                                            context,
                                            item.sellerPhone,
                                            "Hi ${item.sellerName}, I saw your '${item.title}' (${formatNaira(item.priceNaira)}) on Student Site Marketplace. Is it still available?",
                                        )
                                    },
                                    onCall = {
                                        if (!isSeller) onRecordOrder(item.id)
                                        dialSellerPhone(context, item.sellerPhone)
                                    },
                                    onConfirmSale = { onRecordOrder(item.id) },
                                    onDelete = { onDeleteItem(item.id) },
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showSellDialog = true },
            containerColor = RoyalIndigo,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("market_sell_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Sell an item on marketplace")
        }
    }

    if (showSchoolFilterSheet) {
        SearchableInstitutionSheet(
            allowAllSchools = true,
            onDismiss = { showSchoolFilterSheet = false },
            onSelect = { inst ->
                selectedSchoolFilter = if (inst.shortCode == "ALL") "ALL" else inst.name
                showSchoolFilterSheet = false
            },
        )
    }

    if (showSellDialog) {
        SellItemDialog(
            defaultSchool = activeStudent?.institutionName.orEmpty(),
            isBusy = isBusy,
            onDismiss = { showSellDialog = false },
            onSubmit = { title, desc, price, cat, cond, school, phone, base64 ->
                onCreateItem(title, desc, price, cat, cond, school, phone, base64) {
                    showSellDialog = false
                }
            },
        )
    }
}

@Composable
private fun MarketplaceItemCard(
    item: MarketplaceItem,
    isSeller: Boolean,
    canDelete: Boolean,
    onWhatsApp: () -> Unit,
    onCall: () -> Unit,
    onConfirmSale: () -> Unit,
    onDelete: () -> Unit,
) {
    val decodedImg = remember(item.imageBase64) {
        PortalImageUtils.decodeBase64ToImageBitmap(item.imageBase64)
    }
    val category = MarketplaceCategory.fromRaw(item.category)
    val condition = ItemCondition.fromRaw(item.condition)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoyalIndigoSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    if (decodedImg != null) {
                        Image(
                            bitmap = decodedImg,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(
                            imageVector = marketplaceCategoryIcon(category),
                            contentDescription = category.label,
                            tint = RoyalIndigo,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (canDelete) {
                            IconButton(onClick = onDelete) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete listing", tint = CrimsonFake, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Text(
                        text = formatNaira(item.priceNaira),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoyalIndigo,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = condition.label,
                            textColor = if (condition == ItemCondition.NEW) EmeraldVerified else RoyalIndigo,
                            containerColor = if (condition == ItemCondition.NEW) EmeraldSoft else RoyalIndigoSoft,
                        )
                        if (item.orderCount > 0L) {
                            StatusPill(
                                text = "${item.orderCount} ${if (item.orderCount == 1L) "order" else "orders"}",
                                textColor = EmeraldVerified,
                                containerColor = EmeraldSoft,
                            )
                        }
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = item.sellerName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.sellerVerified) BlueVerifiedBadge(sizeDp = 15)
                }
                Text(
                    text = "${item.schoolName.take(22)} • ${formatPortalTimestamp(item.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (isSeller) {
                Button(
                    onClick = onConfirmSale,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("market_confirm_sale_${item.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Confirm Sale (+1 toward Verified Badge)", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onWhatsApp,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("WhatsApp", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onCall,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Call Seller")
                    }
                }
            }
        }
    }
}

@Composable
private fun SellItemDialog(
    defaultSchool: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Long, MarketplaceCategory, ItemCondition, String, String, String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MarketplaceCategory.BOOKS_HANDOUTS) }
    var condition by remember { mutableStateOf(ItemCondition.USED) }
    var schoolName by remember { mutableStateOf(defaultSchool) }
    var imageBase64 by remember { mutableStateOf("") }
    var showSchoolPicker by remember { mutableStateOf(false) }

    val previewBitmap = remember(imageBase64) {
        PortalImageUtils.decodeBase64ToImageBitmap(imageBase64)
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    PortalImageUtils.uriToCompactBase64(context, uri)
                }
                if (encoded != null) imageBase64 = encoded
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("List Item for Sale") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Zero-permission Photo Picker button
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(if (imageBase64.isBlank()) "Attach HD Photo (Optional)" else "HD Photo Attached • Change")
                }
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = "Item photo preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Item Title") },
                    placeholder = { Text("e.g. 6kg Cooking Gas Cylinder") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sell_title_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Price in Naira (₦)") },
                    placeholder = { Text("15000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("sell_price_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp / Phone Number") },
                    placeholder = { Text("08012345678") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("sell_phone_input"),
                    shape = RoundedCornerShape(12.dp),
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showSchoolPicker = true },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = RoyalIndigo, modifier = Modifier.size(18.dp))
                        Text(
                            text = schoolName.ifBlank { "Select School Location…" },
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Text("Condition", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ItemCondition.entries.forEach { c ->
                        FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(c.label) })
                    }
                }

                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MarketplaceCategory.entries.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & Pickup Point") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("sell_desc_input"),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    onSubmit(title, description, price, category, condition, schoolName.ifBlank { "Nigeria Campus" }, phone, imageBase64)
                },
                enabled = !isBusy && title.isNotBlank() && description.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                modifier = Modifier.testTag("sell_submit_button"),
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )

    if (showSchoolPicker) {
        SearchableInstitutionSheet(
            allowAllSchools = false,
            onDismiss = { showSchoolPicker = false },
            onSelect = { inst: NigerianInstitution ->
                schoolName = inst.name
                showSchoolPicker = false
            },
        )
    }
}

private fun marketplaceCategoryIcon(cat: MarketplaceCategory): ImageVector = when (cat) {
    MarketplaceCategory.COOKING_GAS -> Icons.Rounded.LocalFireDepartment
    MarketplaceCategory.PHONES_GADGETS -> Icons.Rounded.PhoneAndroid
    MarketplaceCategory.BOOKS_HANDOUTS -> Icons.Rounded.MenuBook
    MarketplaceCategory.HOSTEL_FURNITURE -> Icons.Rounded.Chair
    MarketplaceCategory.SERVICES -> Icons.Rounded.Build
}
