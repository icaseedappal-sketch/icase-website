package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryConfig
import com.example.data.ExportShareHelper
import com.example.data.HomeBannerConfig
import com.example.data.PhoneBrandConfig
import com.example.data.PhoneModelConfig
import com.example.data.PhoneModelRequest
import com.example.data.ProductEntity
import com.example.data.StoreLogicHelper
import com.example.ui.components.PouchImageHelper
import com.example.ui.components.PouchThumbImage
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun categoryIconForKey(key: String): ImageVector = when (key.lowercase()) {
    "cases" -> Icons.Default.PhoneAndroid
    "glass" -> Icons.Default.Shield
    "chargers" -> Icons.Default.Power
    "audio" -> Icons.Default.Headphones
    "cables" -> Icons.Default.Cable
    "powerbank" -> Icons.Default.BatteryChargingFull
    "accessories" -> Icons.Default.DevicesOther
    else -> Icons.Default.Category
}

private fun safeParseColor(hex: String, fallback: Color = iCaseOrange): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCategoriesTab(
    categories: List<CategoryConfig>,
    products: List<ProductEntity>,
    onSaveCategory: (CategoryConfig) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val sorted = remember(categories) { categories.sortedBy { it.sortOrder } }
    var editingCategory by remember { mutableStateOf<CategoryConfig?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var deletingCategory by remember { mutableStateOf<CategoryConfig?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_categories_tab"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 14.dp)
    ) {
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Shop Categories (${sorted.size})", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            Text("Rename, recolor, reorder or hide customer shop categories.", fontSize = spec.sp(11.5f), color = Color(0xFF64748B))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontWeight = FontWeight.Bold, fontSize = spec.sp(12))
                        }
                    }
                }
            }
        }

        items(sorted, key = { it.id }) { cat ->
            val index = sorted.indexOfFirst { it.id == cat.id }
            val itemCount = products.count { it.category.equals(cat.name, ignoreCase = true) }
            val accent = safeParseColor(cat.colorHex)
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (cat.visible) Color.White else Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(categoryIconForKey(cat.iconKey), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, fontSize = spec.sp(14), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            Text(
                                text = "$itemCount product(s) • ${if (cat.visible) "Visible" else "Hidden"}",
                                fontSize = spec.sp(11),
                                color = if (cat.visible) iCaseGreen else Color(0xFF64748B)
                            )
                        }
                        IconButton(
                            enabled = index > 0,
                            onClick = {
                                if (index > 0) {
                                    val prev = sorted[index - 1]
                                    onSaveCategory(cat.copy(sortOrder = prev.sortOrder))
                                    onSaveCategory(prev.copy(sortOrder = cat.sortOrder))
                                }
                            }
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = if (index > 0) iCaseNavy else Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            enabled = index in 0 until sorted.lastIndex,
                            onClick = {
                                if (index in 0 until sorted.lastIndex) {
                                    val next = sorted[index + 1]
                                    onSaveCategory(cat.copy(sortOrder = next.sortOrder))
                                    onSaveCategory(next.copy(sortOrder = cat.sortOrder))
                                }
                            }
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = if (index < sorted.lastIndex) iCaseNavy else Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                        Switch(
                            checked = cat.visible,
                            onCheckedChange = { vis ->
                                onSaveCategory(cat.copy(visible = vis))
                                onNotify("${cat.name} ${if (vis) "shown" else "hidden"}")
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = iCaseGreen)
                        )
                        IconButton(onClick = { editingCategory = cat }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Category", tint = iCaseBlue, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { deletingCategory = cat }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Category", tint = iCaseRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }

    if (showAddDialog || editingCategory != null) {
        val initial = editingCategory
        var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
        var iconKey by remember(initial?.id) { mutableStateOf(initial?.iconKey ?: "category") }
        var colorHex by remember(initial?.id) { mutableStateOf(initial?.colorHex ?: "#FF660E") }
        var visible by remember(initial?.id) { mutableStateOf(initial?.visible ?: true) }
        val iconChoices = listOf("cases", "glass", "chargers", "audio", "cables", "powerbank", "accessories", "category")
        val colorChoices = listOf("#FF660E", "#0F172A", "#2563EB", "#7C3AED", "#059669", "#DC2626", "#D97706")

        AlertDialog(
            onDismissRequest = { showAddDialog = false; editingCategory = null },
            title = { Text(if (initial == null) "Add Category" else "Edit Category", fontWeight = FontWeight.Bold, color = iCaseNavy) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Category Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Icon", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseNavy)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        iconChoices.forEach { key ->
                            FilterChip(
                                selected = iconKey == key,
                                onClick = { iconKey = key },
                                leadingIcon = { Icon(categoryIconForKey(key), contentDescription = null, modifier = Modifier.size(15.dp)) },
                                label = { Text(key, fontSize = spec.sp(11)) }
                            )
                        }
                    }
                    Text("Accent Color", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseNavy)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colorChoices.forEach { hex ->
                            val c = safeParseColor(hex)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (colorHex.equals(hex, true)) 2.5.dp else 1.dp, if (colorHex.equals(hex, true)) iCaseNavy else Color.LightGray, CircleShape)
                                    .clickable { colorHex = hex }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = colorHex,
                        onValueChange = { colorHex = it },
                        label = { Text("Hex Color") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Visible to customers", fontSize = spec.sp(13), fontWeight = FontWeight.SemiBold)
                        Switch(checked = visible, onCheckedChange = { visible = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = name.trim()
                        if (clean.isNotBlank()) {
                            onSaveCategory(
                                CategoryConfig(
                                    id = initial?.id ?: "cat_${StoreLogicHelper.slug(clean)}",
                                    name = clean,
                                    iconKey = iconKey,
                                    colorHex = colorHex.trim().ifBlank { "#FF660E" },
                                    sortOrder = initial?.sortOrder ?: ((sorted.maxOfOrNull { it.sortOrder } ?: -1) + 1),
                                    visible = visible
                                )
                            )
                            onNotify("Category '$clean' saved")
                            showAddDialog = false
                            editingCategory = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; editingCategory = null }) { Text("Cancel") }
            }
        )
    }

    if (deletingCategory != null) {
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text("Delete Category?", fontWeight = FontWeight.Bold) },
            text = { Text("Delete \"${deletingCategory!!.name}\"? Products keep their existing category tag.") },
            confirmButton = {
                Button(
                    onClick = {
                        val cat = deletingCategory!!
                        onDeleteCategory(cat.id)
                        deletingCategory = null
                        onNotify("Deleted category '${cat.name}'")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseRed)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingCategory = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPhonesTab(
    brands: List<PhoneBrandConfig>,
    models: List<PhoneModelConfig>,
    requests: List<PhoneModelRequest>,
    onSaveBrand: (PhoneBrandConfig) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onSaveModel: (PhoneModelConfig) -> Unit,
    onBulkAddModels: (brand: String, rawLines: String, onDone: (Int) -> Unit) -> Unit,
    onDeleteModel: (String) -> Unit,
    onApproveRequest: (PhoneModelRequest, String, String) -> Unit,
    onDismissRequest: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var subTab by remember { mutableIntStateOf(0) } // 0: Models, 1: Brands, 2: Requests
    var brandFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    var showAddBrandDialog by remember { mutableStateOf(false) }
    var editingBrand by remember { mutableStateOf<PhoneBrandConfig?>(null) }
    var showAddModelDialog by remember { mutableStateOf(false) }
    var editingModel by remember { mutableStateOf<PhoneModelConfig?>(null) }
    var showBulkDialog by remember { mutableStateOf(false) }
    var approvingReq by remember { mutableStateOf<PhoneModelRequest?>(null) }

    val sortedBrands = remember(brands) { brands.sortedBy { it.sortOrder } }
    val sortedModels = remember(models) { StoreLogicHelper.sortModelsNewestFirst(models) }
    val filteredModels = remember(sortedModels, brandFilter, searchQuery) {
        sortedModels.filter { m ->
            val matchB = brandFilter == "All" || m.brand.equals(brandFilter, true)
            val q = searchQuery.trim()
            val matchQ = q.isBlank() || m.name.contains(q, true) || m.brand.contains(q, true)
            matchB && matchQ
        }
    }

    Column(modifier = Modifier.fillMaxSize().testTag("admin_phones_tab")) {
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = spec.horizontalPadding, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        label = { Text("Models (${models.size})", fontSize = spec.sp(12)) }
                    )
                    FilterChip(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        label = { Text("Brands (${brands.size})", fontSize = spec.sp(12)) }
                    )
                    FilterChip(
                        selected = subTab == 2,
                        onClick = { subTab = 2 },
                        label = { Text("Requests (${requests.size})", fontSize = spec.sp(12)) }
                    )
                }
            }
        }

        when (subTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 12.dp)
                ) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { showAddModelDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add Model", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { showBulkDialog = true },
                                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                    ) {
                                        Icon(Icons.Default.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Bulk Add", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search phone models...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        FilterChip(
                                            selected = brandFilter == "All",
                                            onClick = { brandFilter = "All" },
                                            label = { Text("All", fontSize = spec.sp(11)) }
                                        )
                                    }
                                    items(sortedBrands) { b ->
                                        FilterChip(
                                            selected = brandFilter.equals(b.name, true),
                                            onClick = { brandFilter = b.name },
                                            label = { Text(b.name, fontSize = spec.sp(11)) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(filteredModels, key = { it.id }) { m ->
                        ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderLight)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${m.brand} • ${m.name}", fontSize = spec.sp(13.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
                                        Text(
                                            text = buildString {
                                                append(if (m.visible) "Visible" else "Hidden")
                                                if (m.year != null) append(" • ${m.year}")
                                            },
                                            fontSize = spec.sp(11),
                                            color = if (m.visible) iCaseGreen else Color.Gray
                                        )
                                    }
                                    Switch(
                                        checked = m.visible,
                                        onCheckedChange = { onSaveModel(m.copy(visible = it)) }
                                    )
                                    IconButton(onClick = { editingModel = m }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Model", tint = iCaseBlue, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        onDeleteModel(m.id)
                                        onNotify("Removed ${m.name}")
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Model", tint = iCaseRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(60.dp)) }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 12.dp)
                ) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                            Button(
                                onClick = { showAddBrandDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Phone Brand", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    items(sortedBrands, key = { it.id }) { b ->
                        val idx = sortedBrands.indexOfFirst { it.id == b.id }
                        val count = models.count { it.brand.equals(b.name, true) }
                        ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderLight)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.name, fontSize = spec.sp(14), fontWeight = FontWeight.Bold, color = iCaseNavy)
                                        Text("$count model(s) • ${if (b.visible) "Visible" else "Hidden"}", fontSize = spec.sp(11), color = Color.Gray)
                                    }
                                    IconButton(
                                        enabled = idx > 0,
                                        onClick = {
                                            if (idx > 0) {
                                                val prev = sortedBrands[idx - 1]
                                                onSaveBrand(b.copy(sortOrder = prev.sortOrder))
                                                onSaveBrand(prev.copy(sortOrder = b.sortOrder))
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        enabled = idx in 0 until sortedBrands.lastIndex,
                                        onClick = {
                                            if (idx in 0 until sortedBrands.lastIndex) {
                                                val next = sortedBrands[idx + 1]
                                                onSaveBrand(b.copy(sortOrder = next.sortOrder))
                                                onSaveBrand(next.copy(sortOrder = b.sortOrder))
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", modifier = Modifier.size(18.dp))
                                    }
                                    Switch(checked = b.visible, onCheckedChange = { onSaveBrand(b.copy(visible = it)) })
                                    IconButton(onClick = { editingBrand = b }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Brand", tint = iCaseBlue, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        onDeleteBrand(b.id)
                                        onNotify("Deleted brand '${b.name}'")
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Brand", tint = iCaseRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(60.dp)) }
                }
            }

            else -> {
                if (requests.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No customer model requests right now.", color = Color.Gray, fontSize = spec.sp(14))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 12.dp)
                    ) {
                        items(requests, key = { it.id }) { req ->
                            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, BorderLight)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${req.brand} — ${req.modelName}", fontSize = spec.sp(14.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
                                        Text(
                                            text = "Requested by: ${req.customerName.ifBlank { "Customer" }}",
                                            fontSize = spec.sp(12),
                                            color = Color(0xFF64748B)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { approvingReq = req },
                                                colors = ButtonDefaults.buttonColors(containerColor = iCaseGreen),
                                                modifier = Modifier.weight(1f).heightIn(min = 42.dp)
                                            ) {
                                                Text("Add as model", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    onDismissRequest(req.id)
                                                    onNotify("Dismissed request")
                                                },
                                                modifier = Modifier.heightIn(min = 42.dp)
                                            ) {
                                                Text("Dismiss", fontSize = spec.sp(12), color = iCaseRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBrandDialog || editingBrand != null) {
        val initial = editingBrand
        var brandName by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
        var visible by remember(initial?.id) { mutableStateOf(initial?.visible ?: true) }
        AlertDialog(
            onDismissRequest = { showAddBrandDialog = false; editingBrand = null },
            title = { Text(if (initial == null) "Add Phone Brand" else "Edit Phone Brand", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Brand Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Visible to customers", fontSize = spec.sp(13))
                        Switch(checked = visible, onCheckedChange = { visible = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = brandName.trim()
                        if (clean.isNotBlank()) {
                            onSaveBrand(
                                PhoneBrandConfig(
                                    id = initial?.id ?: "brand_${StoreLogicHelper.slug(clean)}",
                                    name = clean,
                                    sortOrder = initial?.sortOrder ?: ((sortedBrands.maxOfOrNull { it.sortOrder } ?: -1) + 1),
                                    visible = visible
                                )
                            )
                            onNotify("Brand '$clean' saved")
                            showAddBrandDialog = false
                            editingBrand = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddBrandDialog = false; editingBrand = null }) { Text("Cancel") } }
        )
    }

    if (showAddModelDialog || editingModel != null) {
        val initial = editingModel
        var brand by remember(initial?.id) { mutableStateOf(initial?.brand ?: sortedBrands.firstOrNull()?.name ?: "Apple") }
        var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
        var yearStr by remember(initial?.id) { mutableStateOf(initial?.year?.toString() ?: "") }
        var keywordsStr by remember(initial?.id) { mutableStateOf(initial?.keywords?.joinToString(", ") ?: "") }
        var visible by remember(initial?.id) { mutableStateOf(initial?.visible ?: true) }

        AlertDialog(
            onDismissRequest = { showAddModelDialog = false; editingModel = null },
            title = { Text(if (initial == null) "Add Phone Model" else "Edit Phone Model", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Brand:", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseNavy)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sortedBrands) { b ->
                            FilterChip(selected = brand.equals(b.name, true), onClick = { brand = b.name }, label = { Text(b.name, fontSize = spec.sp(11)) })
                        }
                    }
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Model Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = yearStr, onValueChange = { yearStr = it }, label = { Text("Release Year (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = keywordsStr, onValueChange = { keywordsStr = it }, label = { Text("Search Keywords (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Visible to customers", fontSize = spec.sp(13))
                        Switch(checked = visible, onCheckedChange = { visible = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = name.trim()
                        val cleanBrand = brand.trim().ifBlank { "Other" }
                        if (cleanName.isNotBlank()) {
                            onSaveModel(
                                PhoneModelConfig(
                                    id = initial?.id ?: "model_${StoreLogicHelper.slug(cleanBrand)}_${StoreLogicHelper.slug(cleanName)}",
                                    brand = cleanBrand,
                                    name = cleanName,
                                    year = yearStr.toIntOrNull() ?: StoreLogicHelper.inferModelYear(cleanName),
                                    keywords = keywordsStr.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf(cleanBrand.lowercase(), cleanName.lowercase()) },
                                    visible = visible,
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                            onNotify("Model '$cleanName' saved")
                            showAddModelDialog = false
                            editingModel = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddModelDialog = false; editingModel = null }) { Text("Cancel") } }
        )
    }

    if (showBulkDialog) {
        var bulkBrand by remember { mutableStateOf(sortedBrands.firstOrNull()?.name ?: "Apple") }
        var bulkLines by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBulkDialog = false },
            title = { Text("Bulk Add Phone Models", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sortedBrands) { b ->
                            FilterChip(selected = bulkBrand == b.name, onClick = { bulkBrand = b.name }, label = { Text(b.name, fontSize = spec.sp(11)) })
                        }
                    }
                    OutlinedTextField(
                        value = bulkLines,
                        onValueChange = { bulkLines = it },
                        label = { Text("One model per line") },
                        placeholder = { Text("iPhone 16 Pro Max\niPhone 16 Pro\niPhone 16") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBulkAddModels(bulkBrand, bulkLines) { added ->
                            onNotify("Added $added model(s) under $bulkBrand")
                        }
                        showBulkDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange)
                ) { Text("Add Models") }
            },
            dismissButton = { TextButton(onClick = { showBulkDialog = false }) { Text("Cancel") } }
        )
    }

    if (approvingReq != null) {
        val req = approvingReq!!
        var finalBrand by remember(req.id) { mutableStateOf(req.brand) }
        var finalModel by remember(req.id) { mutableStateOf(req.modelName) }
        AlertDialog(
            onDismissRequest = { approvingReq = null },
            title = { Text("Approve Model Request", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = finalBrand, onValueChange = { finalBrand = it }, label = { Text("Brand") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = finalModel, onValueChange = { finalModel = it }, label = { Text("Model Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApproveRequest(req, finalBrand, finalModel)
                        onNotify("Added '$finalModel' to $finalBrand")
                        approvingReq = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseGreen)
                ) { Text("Add Model") }
            },
            dismissButton = { TextButton(onClick = { approvingReq = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBannersTab(
    banners: List<HomeBannerConfig>,
    categories: List<CategoryConfig>,
    products: List<ProductEntity>,
    onSaveBanner: (HomeBannerConfig) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val sorted = remember(banners) { banners.sortedBy { it.sortOrder } }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<HomeBannerConfig?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_banners_tab"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 14.dp)
    ) {
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(spec.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Home Promo Banners (${sorted.size})", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            Text("Scheduled promotional slides shown on Home screen.", fontSize = spec.sp(11.5f), color = Color(0xFF64748B))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showAdd = true },
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontWeight = FontWeight.Bold, fontSize = spec.sp(12))
                        }
                    }
                }
            }
        }

        items(sorted, key = { it.id }) { ban ->
            val idx = sorted.indexOfFirst { it.id == ban.id }
            val activeToday = StoreLogicHelper.isBannerActiveToday(ban)
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (ban.imageUrl.isNotBlank()) {
                            PouchThumbImage(
                                imageUrl = ban.imageUrl,
                                contentDescription = ban.heading,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF1F5F9))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ban.heading.ifBlank { ban.smallLabel.ifBlank { "Banner" } }, fontSize = spec.sp(14), fontWeight = FontWeight.Bold, color = iCaseNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${ban.offerText} • ${ban.layout} -> ${ban.targetType}:${ban.targetValue}", fontSize = spec.sp(11), color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = when {
                                    !ban.active -> "Paused"
                                    activeToday -> "Live Now"
                                    else -> "Scheduled (${ban.startDate}..${ban.endDate})"
                                },
                                fontSize = spec.sp(10.5f),
                                fontWeight = FontWeight.Bold,
                                color = if (activeToday) iCaseGreen else Color(0xFFD97706)
                            )
                        }
                        IconButton(
                            enabled = idx > 0,
                            onClick = {
                                if (idx > 0) {
                                    val prev = sorted[idx - 1]
                                    onSaveBanner(ban.copy(sortOrder = prev.sortOrder))
                                    onSaveBanner(prev.copy(sortOrder = ban.sortOrder))
                                }
                            }
                        ) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", modifier = Modifier.size(18.dp)) }
                        IconButton(
                            enabled = idx in 0 until sorted.lastIndex,
                            onClick = {
                                if (idx in 0 until sorted.lastIndex) {
                                    val next = sorted[idx + 1]
                                    onSaveBanner(ban.copy(sortOrder = next.sortOrder))
                                    onSaveBanner(next.copy(sortOrder = ban.sortOrder))
                                }
                            }
                        ) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", modifier = Modifier.size(18.dp)) }
                        Switch(checked = ban.active, onCheckedChange = { onSaveBanner(ban.copy(active = it)) })
                        IconButton(onClick = { editing = ban }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Banner", tint = iCaseBlue, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = {
                            onDeleteBanner(ban.id)
                            onNotify("Banner deleted")
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Banner", tint = iCaseRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }

    if (showAdd || editing != null) {
        val initial = editing
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var smallLabel by remember(initial?.id) { mutableStateOf(initial?.smallLabel ?: "") }
        var heading by remember(initial?.id) { mutableStateOf(initial?.heading ?: "") }
        var offerText by remember(initial?.id) { mutableStateOf(initial?.offerText ?: "") }
        var buttonText by remember(initial?.id) { mutableStateOf(initial?.buttonText ?: "Shop Now") }
        var imageUrl by remember(initial?.id) { mutableStateOf(initial?.imageUrl ?: "") }
        var targetType by remember(initial?.id) { mutableStateOf(initial?.targetType ?: "CATEGORY") }
        var targetValue by remember(initial?.id) { mutableStateOf(initial?.targetValue ?: "Cases") }
        var startDate by remember(initial?.id) { mutableStateOf(initial?.startDate ?: "") }
        var endDate by remember(initial?.id) { mutableStateOf(initial?.endDate ?: "") }
        var layout by remember(initial?.id) { mutableStateOf(initial?.layout ?: "DARK_RIGHT") }
        var active by remember(initial?.id) { mutableStateOf(initial?.active ?: true) }
        var processingImg by remember { mutableStateOf(false) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                scope.launch {
                    processingImg = true
                    val encoded = withContext(Dispatchers.IO) { ExportShareHelper.compressImageToDataUrl(context, uri) }
                    if (encoded != null) imageUrl = encoded
                    processingImg = false
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showAdd = false; editing = null },
            title = { Text(if (initial == null) "Add Home Banner" else "Edit Home Banner", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (imageUrl.isNotBlank()) {
                            PouchThumbImage(imageUrl = imageUrl, contentDescription = "Banner preview", contentScale = ContentScale.Crop, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)))
                        }
                        OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                            if (processingImg) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Image", fontSize = spec.sp(12))
                        }
                    }
                    OutlinedTextField(value = if (imageUrl.startsWith("data:image")) "" else imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL (or picked)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = smallLabel, onValueChange = { smallLabel = it }, label = { Text("Small Label (e.g., NEW DROP)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = heading, onValueChange = { heading = it }, label = { Text("Heading") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = offerText, onValueChange = { offerText = it }, label = { Text("Offer Text (e.g., Flat 20% Off)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = buttonText, onValueChange = { buttonText = it }, label = { Text("Button Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Layout Style:", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = layout == "DARK_RIGHT", onClick = { layout = "DARK_RIGHT" }, label = { Text("Dark + Image") })
                        FilterChip(selected = layout == "FULL_IMAGE", onClick = { layout = "FULL_IMAGE" }, label = { Text("Full Image") })
                    }

                    Text("Tap Destination:", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = targetType == "CATEGORY", onClick = { targetType = "CATEGORY"; targetValue = categories.firstOrNull()?.name ?: "Cases" }, label = { Text("Category") })
                        FilterChip(selected = targetType == "PRODUCT", onClick = { targetType = "PRODUCT"; targetValue = products.firstOrNull()?.id ?: "" }, label = { Text("Product") })
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (targetType == "CATEGORY") {
                            items(categories) { c ->
                                FilterChip(selected = targetValue.equals(c.name, true), onClick = { targetValue = c.name }, label = { Text(c.name, fontSize = spec.sp(11)) })
                            }
                        } else {
                            items(products.take(25)) { p ->
                                FilterChip(selected = targetValue == p.id, onClick = { targetValue = p.id }, label = { Text(p.name.take(18), fontSize = spec.sp(11)) })
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start yyyy-MM-dd") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End yyyy-MM-dd") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Banner Active", fontSize = spec.sp(13))
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveBanner(
                            HomeBannerConfig(
                                id = initial?.id ?: "",
                                smallLabel = smallLabel.trim(),
                                heading = heading.trim(),
                                offerText = offerText.trim(),
                                buttonText = buttonText.trim().ifBlank { "Shop Now" },
                                imageUrl = imageUrl.trim(),
                                targetType = targetType,
                                targetValue = targetValue.trim(),
                                startDate = startDate.trim(),
                                endDate = endDate.trim(),
                                layout = layout,
                                active = active,
                                sortOrder = initial?.sortOrder ?: ((sorted.maxOfOrNull { it.sortOrder } ?: -1) + 1)
                            )
                        )
                        onNotify("Banner saved")
                        showAdd = false
                        editing = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false; editing = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnhancedProductCompatibilitySection(
    phoneModels: List<PhoneModelConfig>,
    selectedModels: List<String>,
    onSelectedModelsChange: (List<String>) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var modelSearch by remember { mutableStateOf("") }
    val isUniversal = remember(selectedModels) {
        selectedModels.any { it.equals("Universal", true) || it.equals("All Phones", true) }
    }
    val visibleSuggestions = remember(phoneModels, modelSearch) {
        val q = modelSearch.trim().lowercase()
        val list = if (q.isBlank()) phoneModels.take(18) else phoneModels.filter {
            it.name.lowercase().contains(q) || it.brand.lowercase().contains(q)
        }.take(24)
        list
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text("Compatible Phone Models (${selectedModels.size})", fontSize = spec.sp(12.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Universal (Fits All Phones)", fontSize = spec.sp(12), fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
            Switch(
                checked = isUniversal,
                onCheckedChange = { checked ->
                    onSelectedModelsChange(
                        if (checked) (selectedModels + "Universal").distinct()
                        else selectedModels.filterNot { it.equals("Universal", true) || it.equals("All Phones", true) }
                    )
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = iCaseGreen)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = modelSearch,
            onValueChange = { modelSearch = it },
            placeholder = { Text("Filter phone models...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            visibleSuggestions.forEach { m ->
                val selected = selectedModels.any { it.equals(m.name, true) }
                FilterChip(
                    selected = selected,
                    onClick = {
                        onSelectedModelsChange(
                            if (selected) selectedModels.filterNot { it.equals(m.name, true) }
                            else (selectedModels + m.name).distinct()
                        )
                    },
                    leadingIcon = if (selected) { { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) } } else null,
                    label = { Text(m.name, fontSize = spec.sp(11)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = iCaseLightBlue, selectedLabelColor = iCaseNavy)
                )
            }
        }
    }
}
