package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.InitialData
import com.example.data.RepairBookingEntity
import com.example.ui.AppViewModel
import com.example.ui.components.GpsDetectLocationButton
import com.example.ui.components.PulsingWhatsAppIcon
import com.example.ui.components.SearchableDeviceSelector
import com.example.ui.components.gentleWiggle
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseNavyElevated
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepairPickupScreen(
    viewModel: AppViewModel,
    onTrackRepair: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalResponsiveSpec.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val customerProfile by viewModel.customerProfile.collectAsState()
    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val storePhone by viewModel.storePhone.collectAsState()
    val storeEmail by viewModel.storeEmail.collectAsState()
    val isBookingRepair by viewModel.isBookingRepair.collectAsState()
    val myRepairs by viewModel.myRepairs.collectAsState()
    val phoneBrands by viewModel.phoneBrands.collectAsState()
    val phoneModels by viewModel.phoneModels.collectAsState()
    val activeRepair = remember(myRepairs) {
        myRepairs.firstOrNull { com.example.data.StoreLogicHelper.isRepairActive(it.status) }
    }

    var brandName by remember(selectedPhoneBrand) { mutableStateOf(selectedPhoneBrand) }
    var modelName by remember(selectedPhoneModel) { mutableStateOf(selectedPhoneModel) }
    val selectedComplaints = remember { mutableStateListOf<String>() }
    var problemDescription by remember { mutableStateOf("") }
    var photoUriString by remember { mutableStateOf<String?>(null) }

    var pickupAddress by remember(customerProfile) { mutableStateOf(customerProfile.address) }
    var customerName by remember(customerProfile) { mutableStateOf(customerProfile.name) }
    var phoneNumber by remember(customerProfile) { mutableStateOf(customerProfile.phone) }
    var whatsappNumber by remember(customerProfile) { mutableStateOf(customerProfile.whatsapp) }

    var preferredDate by remember { mutableStateOf("Today") }
    var preferredTimeSlot by remember { mutableStateOf("10:00 AM - 12:00 PM") }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showPreConfirmDialog by remember { mutableStateOf(false) }
    var bookedRepair by remember { mutableStateOf<RepairBookingEntity?>(null) }

    // Photo picker launcher (Android Photo Picker)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUriString = uri.toString()
        }
    }

    if (showPreConfirmDialog) {
        AlertDialog(
            onDismissRequest = { if (!isBookingRepair) showPreConfirmDialog = false },
            title = {
                Text(
                    text = "Confirm Repair Booking?",
                    fontSize = spec.sp(18),
                    fontWeight = FontWeight.Bold,
                    color = iCaseNavy
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Please review your device and doorstep pickup details before confirming:",
                        fontSize = spec.sp(13),
                        color = Color(0xFF475569)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceSubtle),
                        border = BorderStroke(1.dp, BorderLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RepairSummaryLine("Device", "$brandName $modelName", spec)
                            RepairSummaryLine("Issues", selectedComplaints.joinToString(", "), spec)
                            if (problemDescription.isNotBlank()) {
                                RepairSummaryLine("Notes", problemDescription.trim(), spec)
                            }
                            RepairSummaryLine("Pickup Slot", "$preferredDate • $preferredTimeSlot", spec)
                            RepairSummaryLine("Address", pickupAddress.trim(), spec)
                            RepairSummaryLine("Contact", "$customerName ($phoneNumber)", spec)
                        }
                    }
                }
            },
            confirmButton = {
                val confirmInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        if (isBookingRepair) return@Button
                        viewModel.updateCustomerProfile(
                            customerName.trim(),
                            phoneNumber.trim(),
                            whatsappNumber.trim(),
                            pickupAddress.trim()
                        )
                        viewModel.bookRepair(
                            brandName = brandName.trim(),
                            modelName = modelName.trim(),
                            complaints = selectedComplaints.toList(),
                            description = problemDescription.trim(),
                            photoUri = photoUriString,
                            pickupAddress = pickupAddress.trim(),
                            customerName = customerName.trim(),
                            phoneNumber = phoneNumber.trim(),
                            whatsappNumber = whatsappNumber.trim(),
                            preferredDate = preferredDate,
                            preferredTimeSlot = preferredTimeSlot,
                            onSuccess = { booking ->
                                showPreConfirmDialog = false
                                bookedRepair = booking
                            }
                        )
                    },
                    enabled = !isBookingRepair,
                    interactionSource = confirmInteraction,
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .smoothPressScale(confirmInteraction, enabled = !isBookingRepair, pressedScale = 0.95f)
                        .testTag("confirm_repair_final_submit_button")
                ) {
                    if (isBookingRepair) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Booking...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Confirm & Submit", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                val editInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = { showPreConfirmDialog = false },
                    enabled = !isBookingRepair,
                    interactionSource = editInteraction,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .smoothPressScale(editInteraction, enabled = !isBookingRepair, pressedScale = 0.95f)
                ) {
                    Text("Edit Details", color = iCaseNavy)
                }
            }
        )
    }

    if (bookedRepair != null) {
        RepairSuccessDialog(
            repair = bookedRepair!!,
            onDismiss = { bookedRepair = null },
            onTrackRepair = {
                val repId = bookedRepair!!.id
                bookedRepair = null
                onTrackRepair(repId)
            },
            onSendWhatsApp = {
                viewModel.sendWhatsAppRepairNotification(bookedRepair!!)
            }
        )
    }

    val deviceReady = brandName.isNotBlank() && modelName.isNotBlank()
    val issuesReady = selectedComplaints.isNotEmpty()
    val pickupReady = pickupAddress.isNotBlank() && customerName.isNotBlank() && phoneNumber.isNotBlank()

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = iCaseNavy,
        unfocusedBorderColor = BorderLight,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("repair_pickup_screen"),
        contentPadding = PaddingValues(bottom = if (spec.useNavRail) 24.dp else 100.dp)
    ) {
        // Top Header + 3-Step Live Progress Indicator
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = iCaseNavy,
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(iCaseNavy, iCaseNavyElevated)
                            )
                        )
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(horizontal = spec.horizontalPadding, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(iCaseRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(21.dp)
                                    .gentleWiggle()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Repair & Pickup Service",
                                fontSize = spec.sp(18.5f),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Free Doorstep Pickup • Free Diagnosis",
                                fontSize = spec.sp(11.5f),
                                color = Color(0xFFD6E0EC)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.09f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RepairProgressStepPill(
                            stepNumber = "1",
                            label = "Device",
                            isDone = deviceReady,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .smoothPressClickable(pressedScale = 0.96f) {
                                    scope.launch { listState.animateScrollToItem(1) }
                                }
                                .padding(vertical = 2.dp)
                        )
                        Text(
                            text = "›",
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        RepairProgressStepPill(
                            stepNumber = "2",
                            label = "Issues",
                            isDone = issuesReady,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .smoothPressClickable(pressedScale = 0.96f) {
                                    scope.launch { listState.animateScrollToItem(2) }
                                }
                                .padding(vertical = 2.dp)
                        )
                        Text(
                            text = "›",
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        RepairProgressStepPill(
                            stepNumber = "3",
                            label = "Pickup",
                            isDone = pickupReady,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .smoothPressClickable(pressedScale = 0.96f) {
                                    scope.launch { listState.animateScrollToItem(3) }
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Active Repair Status Card for logged-in user (Booked -> Received -> Diagnosing -> Repairing -> Ready -> Delivered)
        if (activeRepair != null) {
            item {
                ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                    ActiveRepairStatusBannerCard(
                        repair = activeRepair,
                        onTrackClick = { onTrackRepair(activeRepair.id) },
                        modifier = Modifier.padding(horizontal = spec.horizontalPadding, vertical = 6.dp)
                    )
                }
            }
        }

        // Section 1: Searchable Device Selector + Manual Model Entry
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        RepairStepHeader(
                            stepNumber = "1",
                            title = "Device Information",
                            subtitle = "Pick your brand & model, or type it manually",
                            isCompleted = deviceReady
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SearchableDeviceSelector(
                            selectedBrand = brandName,
                            selectedModel = modelName,
                            phoneBrands = phoneBrands,
                            phoneModels = phoneModels,
                            onSubmitModelRequest = { reqBrand, reqModel ->
                                viewModel.submitPhoneModelRequest(reqBrand, reqModel)
                            },
                            onDeviceSelected = { brand, model ->
                                brandName = brand
                                modelName = model
                                validationError = null
                            }
                        )
                    }
                }
            }
        }

        // Section 2: Complaint Selection
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        RepairStepHeader(
                            stepNumber = "2",
                            title = "Select Issue / Complaint(s)",
                            subtitle = "Tap all issues that apply to your phone",
                            isCompleted = issuesReady
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Multi-select complaint chips with responsive FlowRow
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            InitialData.complaintOptions.forEach { complaint ->
                                val isSelected = selectedComplaints.contains(complaint)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) selectedComplaints.remove(complaint)
                                        else selectedComplaints.add(complaint)
                                        validationError = null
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
                                    label = {
                                        Text(
                                            text = complaint,
                                            fontSize = spec.sp(12),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = iCaseRed,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = SurfaceSubtle,
                                        labelColor = iCaseNavy
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = BorderLight,
                                        selectedBorderColor = iCaseRed
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("complaint_chip_${complaint.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = problemDescription,
                            onValueChange = { problemDescription = it },
                            label = { Text("Detailed Problem Description (Optional)") },
                            placeholder = { Text("Describe what happened (e.g. cracked glass, touch not working, phone gets hot while charging)...") },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repair_description_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Display cracked",
                                "Touch not working",
                                "Battery drains fast",
                                "Charging loose"
                            ).forEach { quickNote ->
                                val alreadyAdded = problemDescription.contains(quickNote, ignoreCase = true)
                                Surface(
                                    color = if (alreadyAdded) iCaseRedLight else SurfaceSubtle,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (alreadyAdded) iCaseRed.copy(alpha = 0.45f) else BorderLight
                                    ),
                                    modifier = Modifier.smoothPressClickable(pressedScale = 0.96f) {
                                        if (!alreadyAdded) {
                                            problemDescription = if (problemDescription.isBlank()) {
                                                quickNote
                                            } else {
                                                "${problemDescription.trim().trimEnd(',')}, $quickNote"
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (alreadyAdded) "✓ $quickNote" else "+ $quickNote",
                                        fontSize = spec.sp(11),
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (alreadyAdded) iCaseRed else iCaseNavy,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Optional Photo Upload
                        val photoButtonInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            interactionSource = photoButtonInteraction,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (photoUriString != null) iCaseGreen else iCaseBlue.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .smoothPressScale(photoButtonInteraction, pressedScale = 0.96f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = if (photoUriString != null) iCaseGreen else iCaseBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (photoUriString != null) "Photo Attached (Change Photo)" else "Upload Optional Photo of Damage",
                                color = if (photoUriString != null) iCaseGreen else iCaseBlue,
                                fontSize = spec.sp(12.5f),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (photoUriString != null) {
                            Text(
                                text = "✓ Diagnostic photo attached for technician review.",
                                color = iCaseGreen,
                                fontSize = spec.sp(11.5f),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Pickup Address
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        RepairStepHeader(
                            stepNumber = "3",
                            title = "Doorstep Pickup Address",
                            subtitle = "Use current GPS location or type your address manually",
                            isCompleted = pickupAddress.isNotBlank()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        GpsDetectLocationButton(
                            onAddressDetected = { detected ->
                                pickupAddress = detected
                                validationError = null
                            },
                            buttonLabel = "Use GPS / Detect Current Location",
                            testTag = "use_current_location_button"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = pickupAddress,
                            onValueChange = {
                                pickupAddress = it
                                validationError = null
                            },
                            label = { Text("Or Manually Enter Address / Landmark") },
                            placeholder = { Text("House / Flat No., Street, Landmark, City, PIN") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repair_address_input")
                        )
                    }
                }
            }
        }

        // Section 4: Customer Contact Details
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        RepairStepHeader(
                            stepNumber = "4",
                            title = "Customer Contact Details",
                            subtitle = "For pickup coordination & live repair updates",
                            isCompleted = customerName.isNotBlank() && phoneNumber.isNotBlank()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Customer Name") },
                            placeholder = { Text("e.g. Rahul Sharma") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repair_name_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth < 420.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = phoneNumber,
                                        onValueChange = { phoneNumber = it },
                                        label = { Text("Phone Number") },
                                        placeholder = { Text("e.g. +91 98460 12345") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("repair_phone_input")
                                    )
                                    OutlinedTextField(
                                        value = whatsappNumber,
                                        onValueChange = { whatsappNumber = it },
                                        label = { Text("WhatsApp Number") },
                                        placeholder = { Text("e.g. +91 98460 12345") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("repair_whatsapp_input")
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = phoneNumber,
                                        onValueChange = { phoneNumber = it },
                                        label = { Text("Phone Number") },
                                        placeholder = { Text("e.g. +91 98460 12345") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("repair_phone_input")
                                    )
                                    OutlinedTextField(
                                        value = whatsappNumber,
                                        onValueChange = { whatsappNumber = it },
                                        label = { Text("WhatsApp Number") },
                                        placeholder = { Text("e.g. +91 98460 12345") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("repair_whatsapp_input")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Preferred Pickup Schedule
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        RepairStepHeader(
                            stepNumber = "5",
                            title = "Preferred Pickup Date & Time",
                            subtitle = "Choose when our rider should arrive",
                            isCompleted = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Pickup Date:", fontSize = spec.sp(12), color = Color(0xFF475569), fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Today", "Tomorrow", "In 2 Days").forEach { dateOption ->
                                val isSel = preferredDate == dateOption
                                FilterChip(
                                    selected = isSel,
                                    onClick = { preferredDate = dateOption },
                                    leadingIcon = if (isSel) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else null,
                                    label = { Text(dateOption, fontSize = spec.sp(12), maxLines = 1) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSel,
                                        borderColor = BorderLight,
                                        selectedBorderColor = iCaseNavy
                                    ),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = iCaseNavy,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = SurfaceSubtle,
                                        labelColor = iCaseNavy
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Time Window:", fontSize = spec.sp(12), color = Color(0xFF475569), fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                "10:00 AM - 12:00 PM",
                                "02:00 PM - 04:00 PM",
                                "05:00 PM - 07:00 PM"
                            ).forEach { slot ->
                                val isSel = preferredTimeSlot == slot
                                FilterChip(
                                    selected = isSel,
                                    onClick = { preferredTimeSlot = slot },
                                    leadingIcon = if (isSel) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else null,
                                    label = { Text(slot, fontSize = spec.sp(12), maxLines = 1) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSel,
                                        borderColor = BorderLight,
                                        selectedBorderColor = iCaseNavy
                                    ),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = iCaseNavy,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = SurfaceSubtle,
                                        labelColor = iCaseNavy
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Strict Compliance Notice: No repair prices & No 1-Hour delivery for repairs
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSubtle),
                    border = BorderStroke(1.dp, BorderLight),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = iCaseBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Repair diagnosis is free. Exact quote is provided after technician inspection of your device.",
                            fontSize = spec.sp(11.5f),
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }

        // Booking Summary Preview before confirmation
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 6.dp)
                        .testTag("repair_booking_summary_card"),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Booking Summary",
                            fontSize = spec.sp(15.5f),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy
                        )
                        HorizontalDivider(color = BorderLight)
                        RepairSummaryLine(
                            label = "Device",
                            value = if (deviceReady) "$brandName $modelName" else "Select brand & model above",
                            spec = spec,
                            isPlaceholder = !deviceReady
                        )
                        RepairSummaryLine(
                            label = "Issues",
                            value = if (issuesReady) selectedComplaints.joinToString(", ") else "Select at least one issue",
                            spec = spec,
                            isPlaceholder = !issuesReady
                        )
                        RepairSummaryLine(
                            label = "Pickup Slot",
                            value = "$preferredDate • $preferredTimeSlot",
                            spec = spec
                        )
                        RepairSummaryLine(
                            label = "Address",
                            value = if (pickupAddress.isNotBlank()) pickupAddress.trim() else "Enter or detect address",
                            spec = spec,
                            isPlaceholder = pickupAddress.isBlank()
                        )
                        RepairSummaryLine(
                            label = "Contact",
                            value = if (customerName.isNotBlank() && phoneNumber.isNotBlank()) {
                                "${customerName.trim()} • ${phoneNumber.trim()}"
                            } else {
                                "Enter name & phone number"
                            },
                            spec = spec,
                            isPlaceholder = customerName.isBlank() || phoneNumber.isBlank()
                        )
                    }
                }
            }
        }

        // Validation error display & Confirm Button
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Column(modifier = Modifier.padding(spec.horizontalPadding)) {
                    AnimatedVisibility(visible = validationError != null) {
                        Surface(
                            color = iCaseRedLight,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = validationError ?: "",
                                color = iCaseRed,
                                fontSize = spec.sp(13),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    val reviewRepairInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (isBookingRepair) return@Button
                            if (brandName.isBlank()) {
                                validationError = "Step 1: Please select your device brand."
                                scope.launch { listState.animateScrollToItem(1) }
                                return@Button
                            }
                            if (modelName.isBlank()) {
                                validationError = "Step 1: Please select or enter your device model."
                                scope.launch { listState.animateScrollToItem(1) }
                                return@Button
                            }
                            if (selectedComplaints.isEmpty()) {
                                validationError = "Step 2: Please select at least one complaint / issue."
                                scope.launch { listState.animateScrollToItem(2) }
                                return@Button
                            }
                            if (pickupAddress.isBlank()) {
                                validationError = "Step 3: Please provide or detect your pickup address."
                                scope.launch { listState.animateScrollToItem(3) }
                                return@Button
                            }
                            if (customerName.isBlank() || phoneNumber.isBlank()) {
                                validationError = "Step 4: Please enter customer name and phone number."
                                scope.launch { listState.animateScrollToItem(4) }
                                return@Button
                            }

                            validationError = null
                            showPreConfirmDialog = true
                        },
                        enabled = !isBookingRepair,
                        interactionSource = reviewRepairInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .smoothPressScale(reviewRepairInteraction, enabled = !isBookingRepair, pressedScale = 0.96f)
                            .testTag("confirm_repair_booking_button")
                    ) {
                        if (isBookingRepair) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Submitting Booking...",
                                fontSize = spec.sp(15),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(19.dp)
                                    .gentleWiggle()
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Review & Confirm Repair Pickup",
                                fontSize = spec.sp(15),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Interactive Customer Support banner in Repair
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .smoothPressClickable(pressedScale = 0.985f) {
                                try {
                                    val dialUri = Uri.parse("tel:${storePhone.filter { it.isDigit() || it == '+' }}")
                                    context.startActivity(Intent(Intent.ACTION_DIAL, dialUri))
                                } catch (_: Exception) {}
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call Shop",
                                tint = iCaseNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Questions? Call $storePhone or email $storeEmail",
                                fontSize = spec.sp(12),
                                color = Color(0xFF334155),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = SurfaceSubtle,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "Call",
                                    fontSize = spec.sp(11.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            com.example.ui.components.BrandFooterBanner()
        }
    }
}

@Composable
fun RepairSuccessDialog(
    repair: RepairBookingEntity,
    onDismiss: () -> Unit,
    onTrackRepair: () -> Unit,
    onSendWhatsApp: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iCaseBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Booking Confirmed!",
                        fontSize = spec.sp(18),
                        fontWeight = FontWeight.Bold,
                        color = iCaseNavy
                    )
                    Text(
                        text = "Booking ID: ${repair.id}",
                        fontSize = spec.sp(13),
                        fontWeight = FontWeight.Bold,
                        color = iCaseRed
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Your repair pickup has been scheduled. Our technician will arrive during your preferred time slot.",
                    fontSize = spec.sp(13),
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BackgroundLight)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Device:", fontSize = spec.sp(12), color = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${repair.brandName} ${repair.modelName}",
                                fontSize = spec.sp(12),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pickup Slot:", fontSize = spec.sp(12), color = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${repair.preferredDate} (${repair.preferredTimeSlot})",
                                fontSize = spec.sp(12),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pickup Address:", fontSize = spec.sp(12), color = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = repair.pickupAddress,
                                fontSize = spec.sp(11),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val repairWhatsAppInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onSendWhatsApp,
                    interactionSource = repairWhatsAppInteraction,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .smoothPressScale(repairWhatsAppInteraction, pressedScale = 0.95f)
                ) {
                    PulsingWhatsAppIcon(
                        size = 24.dp,
                        iconSize = 13.dp,
                        icon = Icons.Default.Chat,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Send WhatsApp Confirmation",
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = spec.sp(13)
                    )
                }
            }
        },
        confirmButton = {
            val trackRepairInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onTrackRepair,
                interactionSource = trackRepairInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(trackRepairInteraction, pressedScale = 0.95f)
            ) {
                Text("Track Repair Status")
            }
        },
        dismissButton = {
            val doneInteraction = remember { MutableInteractionSource() }
            OutlinedButton(
                onClick = onDismiss,
                interactionSource = doneInteraction,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(doneInteraction, pressedScale = 0.95f)
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun RepairProgressStepPill(
    stepNumber: String,
    label: String,
    isDone: Boolean,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (isDone) iCaseGreen else Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            } else {
                Text(
                    text = stepNumber,
                    fontSize = spec.sp(10.5f),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = spec.sp(11.5f),
            fontWeight = if (isDone) FontWeight.Bold else FontWeight.Medium,
            color = if (isDone) Color.White else Color(0xFFD6E0EC),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RepairStepHeader(
    stepNumber: String,
    title: String,
    subtitle: String,
    isCompleted: Boolean
) {
    val spec = LocalResponsiveSpec.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isCompleted) iCaseGreen else iCaseNavy),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Text(
                    text = stepNumber,
                    fontSize = spec.sp(13),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = spec.sp(15.5f),
                fontWeight = FontWeight.Bold,
                color = iCaseNavy
            )
            Text(
                text = subtitle,
                fontSize = spec.sp(12),
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun RepairSummaryLine(
    label: String,
    value: String,
    spec: com.example.ui.theme.ResponsiveSpec,
    isPlaceholder: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = spec.sp(12.5f),
            color = Color(0xFF64748B),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = value,
            fontSize = spec.sp(12.5f),
            fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.SemiBold,
            color = if (isPlaceholder) Color(0xFF94A3B8) else iCaseNavy,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActiveRepairStatusBannerCard(
    repair: RepairBookingEntity,
    onTrackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val stages = com.example.data.StoreLogicHelper.allRepairStatuses
    val activeIdx = com.example.data.StoreLogicHelper.normalizeRepairStageIndex(repair.status)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_repair_status_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
        border = BorderStroke(1.2.dp, com.example.ui.theme.iCaseOrange.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Active Repair • #${repair.id}",
                        fontSize = spec.sp(11.5f),
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.iCaseOrangeDark
                    )
                    Text(
                        text = "${repair.brandName} ${repair.modelName}".trim(),
                        fontSize = spec.sp(15),
                        fontWeight = FontWeight.ExtraBold,
                        color = iCaseNavy
                    )
                }
                Surface(
                    color = com.example.ui.theme.iCaseOrange,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.smoothPressClickable { onTrackClick() }
                ) {
                    Text(
                        text = repair.status,
                        fontSize = spec.sp(11),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 6-step progress indicator: Booked, Received, Diagnosing, Repairing, Ready, Delivered
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                stages.forEachIndexed { idx, label ->
                    val completed = idx <= activeIdx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (completed) com.example.ui.theme.iCaseOrange else Color(0xFFE2E8F0)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = label,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else {
                                Text(
                                    text = "${idx + 1}",
                                    fontSize = spec.sp(9),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontSize = spec.sp(8.5f),
                            fontWeight = if (completed) FontWeight.Bold else FontWeight.Medium,
                            color = if (completed) iCaseNavy else Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (repair.quotedPrice > 0.0 || repair.estimatedDate.isNotBlank() || repair.adminNotes.isNotBlank()) {
                val metaParts = buildList {
                    if (repair.quotedPrice > 0.0) add("Estimate: ₹${repair.quotedPrice.toInt()}")
                    if (repair.estimatedDate.isNotBlank()) add("ETA: ${repair.estimatedDate}")
                    if (repair.adminNotes.isNotBlank()) add(repair.adminNotes)
                }.joinToString(" • ")
                Text(
                    text = metaParts,
                    fontSize = spec.sp(11.5f),
                    color = Color(0xFF475569),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

