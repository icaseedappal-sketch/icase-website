package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PhoneBrandConfig
import com.example.data.PhoneModelConfig
import com.example.data.StoreLogicHelper
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchableDeviceSelector(
    selectedBrand: String,
    selectedModel: String,
    onDeviceSelected: (brand: String, model: String) -> Unit,
    modifier: Modifier = Modifier,
    phoneBrands: List<PhoneBrandConfig> = remember { StoreLogicHelper.buildSeededBrands() },
    phoneModels: List<PhoneModelConfig> = remember { StoreLogicHelper.buildSeededModels() },
    onSubmitModelRequest: (brand: String, model: String) -> Unit = { _, _ -> }
) {
    val spec = LocalResponsiveSpec.current
    var showModelPickerDialog by remember { mutableStateOf(false) }
    var showManualModelInput by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val visibleBrands = remember(phoneBrands) {
        val visible = phoneBrands.filter { it.visible }.sortedBy { it.sortOrder }.map { it.name }
        visible.ifEmpty { StoreLogicHelper.seeded15Brands }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Select Brand",
            fontSize = spec.sp(12.5f),
            fontWeight = FontWeight.Bold,
            color = iCaseNavy
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (visibleBrands + "Other").forEach { brand ->
                val isSelected = selectedBrand.equals(brand, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (brand == "Other") {
                            onDeviceSelected("Other", if (selectedBrand == "Other") selectedModel else "")
                            showManualModelInput = true
                        } else {
                            val nextModel = if (isSelected) selectedModel else ""
                            onDeviceSelected(brand, nextModel)
                            searchQuery = ""
                            if (!showManualModelInput) {
                                showModelPickerDialog = true
                            }
                        }
                    },
                    label = {
                        Text(
                            text = brand,
                            fontSize = spec.sp(12),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = iCaseNavy,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        containerColor = SurfaceSubtle,
                        labelColor = iCaseNavy
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = BorderLight,
                        selectedBorderColor = iCaseNavy
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("device_brand_chip_${brand.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Device Model",
                fontSize = spec.sp(12.5f),
                fontWeight = FontWeight.Bold,
                color = iCaseNavy
            )
            Surface(
                color = if (showManualModelInput) iCaseRedLight else SurfaceSubtle,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (showManualModelInput) iCaseRed.copy(alpha = 0.35f) else BorderLight),
                modifier = Modifier
                    .smoothPressClickable(pressedScale = 0.95f) {
                        showManualModelInput = !showManualModelInput
                    }
                    .testTag("toggle_manual_device_entry")
            ) {
                Text(
                    text = if (showManualModelInput) "Browse Model List" else "My phone is not listed",
                    fontSize = spec.sp(11.5f),
                    fontWeight = FontWeight.Bold,
                    color = iCaseRed,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clip(RoundedCornerShape(12.dp))
                .smoothPressClickable(pressedScale = 0.95f) {
                    searchQuery = ""
                    showModelPickerDialog = true
                }
                .testTag("repair_device_dropdown_trigger"),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(
                width = if (selectedModel.isNotBlank()) 1.5.dp else 1.dp,
                color = if (selectedModel.isNotBlank()) iCaseNavy else Color(0xFFCBD5E1)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (selectedModel.isNotBlank()) iCaseRedLight else SurfaceSubtle,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = if (selectedModel.isNotBlank()) iCaseRed else Color(0xFF64748B),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (selectedBrand.isNotBlank() && selectedModel.isNotBlank()) {
                            Text(
                                text = selectedBrand,
                                fontSize = spec.sp(11),
                                fontWeight = FontWeight.Bold,
                                color = iCaseRed
                            )
                            Text(
                                text = selectedModel,
                                fontSize = spec.sp(14.5f),
                                fontWeight = FontWeight.Bold,
                                color = iCaseNavy
                            )
                        } else if (selectedBrand.isNotBlank()) {
                            Text(
                                text = "Tap to search & choose $selectedBrand model...",
                                fontSize = spec.sp(13.5f),
                                color = Color(0xFF475569)
                            )
                        } else {
                            Text(
                                text = "Search & select Brand & Model...",
                                fontSize = spec.sp(13.5f),
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Open Device Selector",
                    tint = iCaseNavy
                )
            }
        }

        AnimatedVisibility(visible = showManualModelInput) {
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = selectedModel,
                    onValueChange = { typedModel ->
                        val effectiveBrand = selectedBrand.ifBlank { "Other" }
                        onDeviceSelected(effectiveBrand, typedModel)
                    },
                    label = { Text("Enter Your Device Model Manually") },
                    placeholder = { Text("e.g. Nothing Phone (3a), Pixel 9a, Moto Edge 50") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = iCaseNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = iCaseNavy,
                        unfocusedBorderColor = BorderLight,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_device_model_input")
                )
                if (selectedModel.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            onSubmitModelRequest(selectedBrand.ifBlank { "Other" }, selectedModel.trim())
                            showManualModelInput = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Text(
                            text = "Confirm \"${selectedModel.trim()}\" & Request Model",
                            fontSize = spec.sp(12),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy
                        )
                    }
                }
            }
        }
    }

    var modalBrand by remember { mutableStateOf(selectedBrand) }
    var modalManualMode by remember { mutableStateOf(false) }
    var modalManualBrand by remember { mutableStateOf(selectedBrand) }
    var modalManualModel by remember { mutableStateOf("") }

    LaunchedEffect(showModelPickerDialog, selectedBrand) {
        if (showModelPickerDialog) {
            modalBrand = selectedBrand
            modalManualMode = false
            modalManualBrand = selectedBrand
            modalManualModel = ""
        }
    }

    val filteredOptions = remember(phoneModels, modalBrand, searchQuery) {
        val cleanQuery = searchQuery.trim()
        val brand = if (modalBrand.isBlank() || modalBrand == "Other") "" else modalBrand
        val matching = phoneModels.filter { it.visible }.filter { m ->
            val brandOk = brand.isBlank() || m.brand.equals(brand, ignoreCase = true)
            val queryOk = cleanQuery.isBlank() ||
                m.name.contains(cleanQuery, ignoreCase = true) ||
                m.brand.contains(cleanQuery, ignoreCase = true) ||
                m.keywords.any { it.contains(cleanQuery, ignoreCase = true) }
            brandOk && queryOk
        }
        StoreLogicHelper.sortModelsNewestFirst(matching)
    }

    NativeBottomSheetModal(
        visible = showModelPickerDialog,
        onDismissRequest = { showModelPickerDialog = false },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (modalBrand.isBlank()) "Select Your Device" else "Select $modalBrand Model",
                    fontSize = spec.sp(17),
                    fontWeight = FontWeight.Bold,
                    color = iCaseNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showModelPickerDialog = false },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF64748B)
                    )
                }
            }
        },
        actions = {
            OutlinedButton(
                onClick = {
                    if (modalManualMode) {
                        modalManualMode = false
                    } else {
                        modalManualBrand = modalBrand
                        modalManualModel = searchQuery.trim()
                        modalManualMode = true
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, iCaseOrange.copy(alpha = 0.5f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .weight(1f)
            ) {
                Text(
                    text = if (modalManualMode) "Back to List" else "My phone is not listed",
                    color = iCaseOrange,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = { showModelPickerDialog = false },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("repair_device_close_button")
            ) {
                Text("Close", color = iCaseNavy, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = !modalManualMode && modalBrand.isBlank(),
                    onClick = {
                        modalManualMode = false
                        modalBrand = ""
                    },
                    label = { Text("All Brands", fontSize = spec.sp(11)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = iCaseRed,
                        selectedLabelColor = Color.White
                    )
                )
                visibleBrands.forEach { brand ->
                    FilterChip(
                        selected = !modalManualMode && modalBrand.equals(brand, ignoreCase = true),
                        onClick = {
                            modalManualMode = false
                            modalBrand = brand
                        },
                        label = { Text(brand, fontSize = spec.sp(11)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = iCaseNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    modalManualMode = false
                },
                placeholder = { Text("Search model (e.g. iPhone 16, S25, Nord 4)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search device",
                        tint = Color(0xFF64748B)
                    )
                },
                trailingIcon = if (searchQuery.isNotBlank()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("device_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (modalManualMode) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = modalManualBrand,
                        onValueChange = { modalManualBrand = it },
                        label = { Text("Brand (Optional)") },
                        placeholder = { Text("e.g. Sony, Honor, Asus") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = modalManualModel,
                        onValueChange = { modalManualModel = it },
                        label = { Text("Phone Model *") },
                        placeholder = { Text("e.g. Xperia 1 VI, Nothing Phone (3a)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val resolvedBrand = modalManualBrand.trim().ifBlank { "Other" }
                            val resolvedModel = modalManualModel.trim()
                            if (resolvedModel.isNotBlank()) {
                                onSubmitModelRequest(resolvedBrand, resolvedModel)
                                onDeviceSelected(resolvedBrand, resolvedModel)
                                showModelPickerDialog = false
                            }
                        },
                        enabled = modalManualModel.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Use & Request Model", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (filteredOptions.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No matching preset model found.",
                                    fontSize = spec.sp(13),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        modalManualBrand = modalBrand.ifBlank { "Other" }
                                        modalManualModel = searchQuery.trim()
                                        modalManualMode = true
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = if (searchQuery.isNotBlank()) {
                                            "Use & Request \"${searchQuery.trim()}\""
                                        } else {
                                            "My phone is not listed"
                                        },
                                        color = iCaseBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredOptions, key = { "${it.id}_${it.brand}_${it.name}" }) { option ->
                            val isCurrent = selectedBrand.equals(option.brand, ignoreCase = true) &&
                                selectedModel.equals(option.name, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCurrent) Color(0xFFEAF2FF) else Color.Transparent)
                                    .smoothPressClickable(pressedScale = 0.97f) {
                                        onDeviceSelected(option.brand, option.name)
                                        showModelPickerDialog = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 12.dp)
                                    .testTag("device_option_${option.brand.lowercase()}_${option.name.lowercase().replace(" ", "_")}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.name,
                                        fontSize = spec.sp(14),
                                        fontWeight = FontWeight.SemiBold,
                                        color = iCaseNavy
                                    )
                                    if (modalBrand.isBlank()) {
                                        Text(
                                            text = option.brand,
                                            fontSize = spec.sp(11),
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                                if (isCurrent) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = iCaseBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }
    }
}
