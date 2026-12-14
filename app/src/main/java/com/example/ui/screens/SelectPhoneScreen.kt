package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PhoneBrandConfig
import com.example.data.PhoneModelConfig
import com.example.data.StoreLogicHelper
import com.example.ui.components.ICaseLogo
import com.example.ui.components.NativeBottomSheetModal
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseCharcoal
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseGreenLight
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeLight

@Composable
fun SelectPhoneScreen(
    initialBrand: String = "",
    initialModel: String = "",
    phoneBrands: List<PhoneBrandConfig> = remember { StoreLogicHelper.buildSeededBrands() },
    phoneModels: List<PhoneModelConfig> = remember { StoreLogicHelper.buildSeededModels() },
    onSubmitModelRequest: (brand: String, model: String) -> Unit = { _, _ -> },
    onPhoneConfirmed: (brand: String, model: String) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    var selectedBrandFilter by remember(initialBrand) { mutableStateOf(initialBrand) }
    var chosenBrand by remember(initialBrand) { mutableStateOf(initialBrand) }
    var chosenModel by remember(initialModel) { mutableStateOf(initialModel) }
    var searchQuery by remember { mutableStateOf("") }
    var manualEntryMode by remember { mutableStateOf(false) }
    var manualBrandText by remember { mutableStateOf("") }
    var manualModelText by remember { mutableStateOf("") }

    val activeBrandNames = remember(phoneBrands) {
        val visible = phoneBrands.filter { it.visible }.sortedBy { it.sortOrder }.map { it.name }
        visible.ifEmpty { StoreLogicHelper.seeded15Brands }
    }

    val matchingModels = remember(phoneModels, selectedBrandFilter, searchQuery) {
        val cleanQuery = searchQuery.trim()
        val brand = if (selectedBrandFilter.equals("All", ignoreCase = true) || selectedBrandFilter == "Other") "" else selectedBrandFilter
        val source = phoneModels.filter { it.visible }
        val filtered = source.filter { m ->
            val brandOk = brand.isBlank() || m.brand.equals(brand, ignoreCase = true)
            val queryOk = cleanQuery.isBlank() ||
                m.name.contains(cleanQuery, ignoreCase = true) ||
                m.brand.contains(cleanQuery, ignoreCase = true) ||
                m.keywords.any { it.contains(cleanQuery, ignoreCase = true) }
            brandOk && queryOk
        }
        StoreLogicHelper.sortModelsNewestFirst(filtered)
    }

    val effectiveBrand = if (manualEntryMode) {
        manualBrandText.trim().ifBlank {
            selectedBrandFilter.takeIf { it.isNotBlank() && !it.equals("All", ignoreCase = true) } ?: "Other"
        }
    } else {
        chosenBrand
    }
    val effectiveModel = if (manualEntryMode) manualModelText.trim() else chosenModel.trim()
    val canContinue = effectiveModel.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .imePadding()
            .testTag("select_phone_screen")
    ) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        )
                    )
                    .padding(horizontal = spec.horizontalPadding, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ICaseLogo(scale = 0.85f, showTagline = false)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Select your phone",
                    fontSize = spec.sp(22),
                    fontWeight = FontWeight.ExtraBold,
                    color = iCaseCharcoal,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "We'll highlight cases, tempered glass & accessories that fit your phone.",
                    fontSize = spec.sp(13),
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = spec.sp(18)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SurfaceSubtle,
                    border = BorderStroke(
                        width = if (searchQuery.isNotBlank()) 1.5.dp else 1.dp,
                        color = if (searchQuery.isNotBlank()) iCaseOrange else BorderLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search phone model",
                            tint = if (searchQuery.isNotBlank()) iCaseOrange else Color(0xFF6B7280),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search model (e.g. iPhone 16, S25 Ultra)...",
                                    fontSize = spec.sp(13.5f),
                                    color = Color(0xFF9CA3AF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    if (manualEntryMode) manualEntryMode = false
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = spec.sp(14),
                                    fontWeight = FontWeight.Medium,
                                    color = iCaseCharcoal
                                ),
                                cursorBrush = SolidColor(iCaseOrange),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_phone_search_input")
                            )
                        }
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color(0xFF6B7280),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val brandChips = listOf("All") + activeBrandNames + listOf("Other")
                    brandChips.forEach { brand ->
                        val active = (brand == "All" && selectedBrandFilter.isBlank() && !manualEntryMode) ||
                            (brand == "Other" && manualEntryMode) ||
                            (!manualEntryMode && selectedBrandFilter.equals(brand, ignoreCase = true))
                        val chipBg by animateColorAsState(
                            targetValue = if (active) iCaseOrange else Color.White,
                            animationSpec = tween(180),
                            label = "startupBrandBg"
                        )
                        Surface(
                            color = chipBg,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (active) iCaseOrange else BorderLight),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .smoothPressClickable(pressedScale = 0.95f) {
                                    if (brand == "Other") {
                                        selectedBrandFilter = "Other"
                                        manualEntryMode = true
                                    } else {
                                        selectedBrandFilter = if (brand == "All") "" else brand
                                        manualEntryMode = false
                                    }
                                }
                                .testTag("startup_brand_${brand.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = brand,
                                    fontSize = spec.sp(12.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else iCaseCharcoal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        ResponsiveCenteredBox(
            maxWidth = spec.formMaxWidth,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = spec.horizontalPadding,
                    end = spec.horizontalPadding,
                    top = 12.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Surface(
                        color = if (manualEntryMode) iCaseOrangeLight else Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (manualEntryMode) iCaseOrange else BorderLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .smoothPressClickable(pressedScale = 0.98f) {
                                manualEntryMode = !manualEntryMode
                            }
                            .testTag("startup_manual_entry_toggle")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (manualEntryMode) iCaseOrange else SurfaceSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = if (manualEntryMode) Color.White else iCaseOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (manualEntryMode) "Typing unlisted phone" else "My phone is not listed",
                                    fontSize = spec.sp(13.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal
                                )
                                Text(
                                    text = if (manualEntryMode) "Tap to browse listed models" else "Enter your brand & model to save & request it",
                                    fontSize = spec.sp(11.5f),
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }
                }

                if (manualEntryMode) {
                    item {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Enter Phone Details",
                                    fontSize = spec.sp(14),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal
                                )
                                OutlinedTextField(
                                    value = manualBrandText,
                                    onValueChange = { manualBrandText = it },
                                    label = { Text("Brand (Optional)") },
                                    placeholder = { Text("e.g. Sony, Honor, Asus") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = iCaseOrange,
                                        cursorColor = iCaseOrange
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = manualModelText,
                                    onValueChange = { manualModelText = it },
                                    label = { Text("Phone Model *") },
                                    placeholder = { Text("e.g. Xperia 1 VI, ROG Phone 8") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = iCaseOrange,
                                        cursorColor = iCaseOrange
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("startup_manual_model_input")
                                )
                            }
                        }
                    }
                } else {
                    items(matchingModels, key = { "${it.id}_${it.brand}_${it.name}" }) { option ->
                        val isSelected = chosenBrand.equals(option.brand, ignoreCase = true) &&
                            chosenModel.equals(option.name, ignoreCase = true)
                        Surface(
                            color = if (isSelected) iCaseOrangeLight else Color.White,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) iCaseOrange else BorderLight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .smoothPressClickable(pressedScale = 0.985f) {
                                    chosenBrand = option.brand
                                    chosenModel = option.name
                                }
                                .testTag("startup_model_${option.name.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) iCaseOrange else SurfaceSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else Color(0xFF4B5563),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.name,
                                        fontSize = spec.sp(14.5f),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal
                                    )
                                    Text(
                                        text = option.brand,
                                        fontSize = spec.sp(11.5f),
                                        color = if (isSelected) iCaseOrange else Color(0xFF6B7280),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) iCaseOrange else Color.Transparent)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) iCaseOrange else Color(0xFFD1D5DB),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                            )
                        )
                        .padding(horizontal = spec.horizontalPadding, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val continueInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (canContinue) {
                                if (manualEntryMode) {
                                    onSubmitModelRequest(effectiveBrand, effectiveModel)
                                }
                                onPhoneConfirmed(effectiveBrand, effectiveModel)
                            }
                        },
                        enabled = canContinue,
                        interactionSource = continueInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = iCaseOrange,
                            disabledContainerColor = Color(0xFFE5E7EB)
                        ),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .smoothPressScale(continueInteraction, enabled = canContinue, pressedScale = 0.96f)
                            .testTag("select_phone_continue_button")
                    ) {
                        Text(
                            text = if (canContinue) "Continue with $effectiveModel" else "Choose your phone model",
                            fontSize = spec.sp(15),
                            fontWeight = FontWeight.Bold,
                            color = if (canContinue) Color.White else Color(0xFF9CA3AF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val skipInteraction = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = onSkip,
                        interactionSource = skipInteraction,
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .smoothPressScale(skipInteraction, pressedScale = 0.95f)
                            .testTag("select_phone_skip_button")
                    ) {
                        Text(
                            text = "Skip for now — Browse all phones",
                            fontSize = spec.sp(13),
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PhonePickerBottomSheet(
    visible: Boolean,
    currentBrand: String,
    currentModel: String,
    phoneBrands: List<PhoneBrandConfig> = remember { StoreLogicHelper.buildSeededBrands() },
    phoneModels: List<PhoneModelConfig> = remember { StoreLogicHelper.buildSeededModels() },
    onSubmitModelRequest: (brand: String, model: String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
    onPhoneSelected: (brand: String, model: String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var selectedBrand by remember(visible, currentBrand) { mutableStateOf(currentBrand) }
    var searchQuery by remember(visible) { mutableStateOf("") }
    var manualMode by remember(visible) { mutableStateOf(false) }
    var manualBrand by remember(visible, currentBrand) {
        mutableStateOf(if (currentBrand.equals("All", true)) "" else currentBrand)
    }
    var manualModel by remember(visible, currentModel) { mutableStateOf("") }

    val visibleBrands = remember(phoneBrands) {
        val visibleList = phoneBrands.filter { it.visible }.sortedBy { it.sortOrder }.map { it.name }
        visibleList.ifEmpty { StoreLogicHelper.seeded15Brands }
    }

    val models = remember(phoneModels, selectedBrand, searchQuery) {
        val cleanQuery = searchQuery.trim()
        val brand = if (selectedBrand.isBlank() || selectedBrand.equals("All", ignoreCase = true) || selectedBrand == "Other") "" else selectedBrand
        val filtered = phoneModels.filter { it.visible }.filter { m ->
            val brandOk = brand.isBlank() || m.brand.equals(brand, ignoreCase = true)
            val queryOk = cleanQuery.isBlank() ||
                m.name.contains(cleanQuery, ignoreCase = true) ||
                m.brand.contains(cleanQuery, ignoreCase = true) ||
                m.keywords.any { it.contains(cleanQuery, ignoreCase = true) }
            brandOk && queryOk
        }
        StoreLogicHelper.sortModelsNewestFirst(filtered)
    }

    NativeBottomSheetModal(
        visible = visible,
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Select your phone",
                        fontSize = spec.sp(18),
                        fontWeight = FontWeight.Bold,
                        color = iCaseCharcoal
                    )
                    Text(
                        text = if (currentModel.isNotBlank()) "Current: $currentBrand $currentModel" else "See \"Fits your phone\" tags on compatible gear",
                        fontSize = spec.sp(12),
                        color = Color(0xFF6B7280)
                    )
                }
                if (currentModel.isNotBlank()) {
                    Surface(
                        color = iCaseGreenLight,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable {
                            onPhoneSelected("", "")
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = "Clear",
                            fontSize = spec.sp(11.5f),
                            fontWeight = FontWeight.Bold,
                            color = iCaseGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        },
        actions = {
            OutlinedButton(
                onClick = {
                    if (manualMode) {
                        manualMode = false
                    } else {
                        manualMode = true
                        manualModel = searchQuery.trim()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, iCaseOrange.copy(alpha = 0.5f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .weight(1f)
            ) {
                Text(
                    text = if (manualMode) "Back to List" else "My phone is not listed",
                    color = iCaseOrange,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("phone_picker_close_button")
            ) {
                Text("Close", color = iCaseNavy, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, if (searchQuery.isNotBlank()) iCaseOrange else BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = iCaseOrange,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search phone model...",
                                fontSize = spec.sp(13),
                                color = Color(0xFF9CA3AF)
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                manualMode = false
                            },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = spec.sp(13.5f), color = iCaseCharcoal),
                            cursorBrush = SolidColor(iCaseOrange),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (listOf("All") + visibleBrands).forEach { brand ->
                    val active = !manualMode && ((brand == "All" && selectedBrand.isBlank()) ||
                        selectedBrand.equals(brand, ignoreCase = true))
                    Surface(
                        color = if (active) iCaseOrange else Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, if (active) iCaseOrange else BorderLight),
                        modifier = Modifier.smoothPressClickable(pressedScale = 0.95f) {
                            selectedBrand = if (brand == "All") "" else brand
                            manualMode = false
                        }
                    ) {
                        Text(
                            text = brand,
                            fontSize = spec.sp(12),
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else iCaseCharcoal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (manualMode) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = manualBrand,
                        onValueChange = { manualBrand = it },
                        label = { Text("Brand (Optional)") },
                        placeholder = { Text("e.g. Pixel, Honor, Nothing") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = iCaseOrange,
                            cursorColor = iCaseOrange
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = manualModel,
                        onValueChange = { manualModel = it },
                        label = { Text("Phone Model *") },
                        placeholder = { Text("e.g. Pixel 9a, Nothing Phone (3a)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = iCaseOrange,
                            cursorColor = iCaseOrange
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val savePhoneInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (manualModel.isNotBlank()) {
                                val resolvedBrand = manualBrand.trim().ifBlank { "Other" }
                                val resolvedModel = manualModel.trim()
                                onSubmitModelRequest(resolvedBrand, resolvedModel)
                                onPhoneSelected(resolvedBrand, resolvedModel)
                                onDismiss()
                            }
                        },
                        enabled = manualModel.isNotBlank(),
                        interactionSource = savePhoneInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .smoothPressScale(savePhoneInteraction, enabled = manualModel.isNotBlank(), pressedScale = 0.96f)
                    ) {
                        Text("Save & Request Model", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (models.isEmpty()) {
                        item {
                            Surface(
                                color = iCaseOrangeLight,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, iCaseOrange.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Model not in list yet",
                                        fontSize = spec.sp(14),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            manualBrand = selectedBrand
                                            manualModel = searchQuery.trim()
                                            manualMode = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text("Request & Use \"${searchQuery.ifBlank { "Custom Model" }}\"", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        items(models, key = { "${it.id}_${it.brand}_${it.name}" }) { opt ->
                            val isCurr = currentBrand.equals(opt.brand, ignoreCase = true) &&
                                currentModel.equals(opt.name, ignoreCase = true)
                            Surface(
                                color = if (isCurr) iCaseOrangeLight else SurfaceSubtle,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isCurr) iCaseOrange else Color.Transparent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onPhoneSelected(opt.brand, opt.name)
                                        onDismiss()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = opt.name,
                                            fontSize = spec.sp(13.5f),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseCharcoal
                                        )
                                        Text(
                                            text = opt.brand,
                                            fontSize = spec.sp(11),
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    if (isCurr) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = iCaseOrange,
                                            modifier = Modifier.size(18.dp)
                                        )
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
