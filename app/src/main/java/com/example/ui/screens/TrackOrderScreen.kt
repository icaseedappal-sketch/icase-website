package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.OrderItemJson
import com.example.data.RepairBookingEntity
import com.example.data.ReviewEligibilityHelper
import com.example.data.StoreLogicHelper
import com.example.data.TrackingResult
import com.example.ui.AppViewModel
import com.example.ui.components.VerifiedReviewDialog
import com.example.ui.components.gentleWiggle
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.components.tilt3dOnEntrance
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrackOrderScreen(
    viewModel: AppViewModel,
    initialId: String? = null,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val trackingQuery by viewModel.trackingQuery.collectAsState()
    var searchId by remember(trackingQuery, initialId) {
        mutableStateOf(initialId ?: trackingQuery)
    }
    val trackingResult by viewModel.trackingResult.collectAsState()
    val isSearching by viewModel.isSearchingTracking.collectAsState()
    val customerProfile by viewModel.customerProfile.collectAsState()
    val myOrders by viewModel.myOrders.collectAsState()
    val myRepairs by viewModel.myRepairs.collectAsState()
    var reviewRefToLaunch by remember { mutableStateOf<String?>(null) }
    var reviewSubmittedBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialId) {
        if (!initialId.isNullOrBlank()) {
            searchId = initialId
            viewModel.searchTracking(initialId)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("track_order_screen"),
        contentPadding = PaddingValues(bottom = if (spec.useNavRail) 24.dp else 100.dp)
    ) {
        // Pure White Top Bar with Back Arrow and "Track Order"
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val backInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { viewModel.navigateBack() },
                            interactionSource = backInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .smoothPressScale(backInteraction, pressedScale = 0.92f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = iCaseNavy,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Track Order & Pickup",
                            fontSize = spec.sp(18),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = BorderLight, thickness = 1.dp)
                }
            }
        }

        // Search Input Card
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.horizontalPadding),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        Text(
                            text = "Enter Reference Number",
                            fontSize = spec.sp(14),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchId,
                                onValueChange = {
                                    searchId = it
                                    if (it.isBlank()) {
                                        viewModel.clearTracking()
                                    }
                                },
                                placeholder = { Text("e.g. ORD-10294 or REP-5819", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        if (searchId.isNotBlank()) {
                                            viewModel.searchTracking(searchId.trim())
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("track_search_input")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val searchBtnInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    if (searchId.isNotBlank()) {
                                        viewModel.searchTracking(searchId.trim())
                                    }
                                },
                                interactionSource = searchBtnInteraction,
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .smoothPressScale(searchBtnInteraction, pressedScale = 0.94f)
                                    .testTag("track_search_button")
                            ) {
                                if (isSearching) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tracking Result Content
        when (val res = trackingResult) {
            is TrackingResult.NotFound -> {
                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding)
                                .tilt3dOnEntrance(initialTiltX = 7f, initialScale = 0.96f),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = iCaseRed,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Order Not Found",
                                    fontSize = spec.sp(18),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "We could not find an active order matching \"$searchId\". Please check your ID and retry.",
                                    fontSize = spec.sp(13),
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
            is TrackingResult.ProductOrder -> {
                if (reviewSubmittedBanner != null) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spec.horizontalPadding, vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8FDF2)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = reviewSubmittedBanner!!,
                                    color = Color(0xFF065F46),
                                    fontSize = spec.sp(12.5f),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    ResponsiveCenteredBox(
                        maxWidth = spec.formMaxWidth,
                        modifier = Modifier.tilt3dOnEntrance(initialTiltX = 7f, initialScale = 0.96f)
                    ) {
                        Screen9ProductOrderCard(
                            order = res.order,
                            items = res.items,
                            onWriteReview = { reviewRefToLaunch = res.order.id }
                        )
                    }
                }
            }
            is TrackingResult.Repair -> {
                if (reviewSubmittedBanner != null) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spec.horizontalPadding, vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2FF)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = reviewSubmittedBanner!!,
                                    color = iCaseNavy,
                                    fontSize = spec.sp(12.5f),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    ResponsiveCenteredBox(
                        maxWidth = spec.formMaxWidth,
                        modifier = Modifier.tilt3dOnEntrance(initialTiltX = 7f, initialScale = 0.96f)
                    ) {
                        Screen9RepairBookingCard(
                            repair = res.repair,
                            complaints = res.complaints,
                            onWriteReview = { reviewRefToLaunch = res.repair.id }
                        )
                    }
                }
            }
            null -> {
                if (myOrders.isNotEmpty()) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spec.horizontalPadding, vertical = 6.dp)
                                    .tilt3dOnEntrance(initialTiltX = 6f, initialScale = 0.97f),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderLight),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(spec.cardPadding),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocalShipping,
                                            contentDescription = null,
                                            tint = iCaseBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Recent Product Orders",
                                            fontSize = spec.sp(15),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseNavy
                                        )
                                    }
                                    myOrders.take(4).forEach { order ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SurfaceSubtle)
                                                .smoothPressClickable(pressedScale = 0.985f) {
                                                    searchId = order.id
                                                    viewModel.searchTracking(order.id)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${order.id}",
                                                    fontSize = spec.sp(13),
                                                    fontWeight = FontWeight.Bold,
                                                    color = iCaseNavy
                                                )
                                                Text(
                                                    text = "₹${"%,.0f".format(order.totalAmount)} • ${order.status}",
                                                    fontSize = spec.sp(11.5f),
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                            Text(
                                                text = "Track →",
                                                fontSize = spec.sp(12),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (myRepairs.isNotEmpty()) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spec.horizontalPadding, vertical = 6.dp)
                                    .tilt3dOnEntrance(initialTiltX = 6f, initialScale = 0.97f),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderLight),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(spec.cardPadding),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Build,
                                            contentDescription = null,
                                            tint = iCaseRed,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .gentleWiggle()
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Recent Repair Bookings",
                                            fontSize = spec.sp(15),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseNavy
                                        )
                                    }
                                    myRepairs.take(4).forEach { repair ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SurfaceSubtle)
                                                .smoothPressClickable(pressedScale = 0.985f) {
                                                    searchId = repair.id
                                                    viewModel.searchTracking(repair.id)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${repair.id} • ${repair.brandName} ${repair.modelName}",
                                                    fontSize = spec.sp(13),
                                                    fontWeight = FontWeight.Bold,
                                                    color = iCaseNavy,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${repair.preferredDate} • ${repair.status}",
                                                    fontSize = spec.sp(11.5f),
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                            Text(
                                                text = "Track →",
                                                fontSize = spec.sp(12),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (myOrders.isEmpty() && myRepairs.isEmpty()) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spec.horizontalPadding),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderLight),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF1F5F9)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = iCaseNavy,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Track Your Order or Repair",
                                        fontSize = spec.sp(17),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseNavy,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Enter your Order ID or Repair Booking ID above and tap search to view live tracking details.",
                                        fontSize = spec.sp(14),
                                        color = Color(0xFF64748B),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (reviewRefToLaunch != null) {
        VerifiedReviewDialog(
            viewModel = viewModel,
            initialReferenceId = reviewRefToLaunch,
            defaultCustomerName = customerProfile.name,
            onDismiss = { reviewRefToLaunch = null },
            onSubmitted = { msg ->
                reviewRefToLaunch = null
                reviewSubmittedBanner = msg
            }
        )
    }
}

/**
 * Real Product Order Timeline matching Screen 9 styling
 */
@Composable
fun Screen9ProductOrderCard(
    order: OrderEntity,
    items: List<OrderItemJson>,
    onWriteReview: (() -> Unit)? = null
) {
    val spec = LocalResponsiveSpec.current
    val isCancelled = order.status.equals(StoreLogicHelper.ORDER_STATUS_CANCELLED, ignoreCase = true)
    val hasInstallation = order.installationOption.isNotBlank() &&
        !order.installationOption.equals("Delivery / Pickup", ignoreCase = true) &&
        !order.installationOption.equals("None", ignoreCase = true)

    val steps = if (hasInstallation) {
        listOf("Pending", "Confirmed", "Technician assigned", "On the way", "Installed", "Delivered")
    } else {
        listOf("Pending", "Confirmed", "Technician assigned", "Out for delivery", "Delivered")
    }
    val rawStage = StoreLogicHelper.normalizeOrderStageIndex(order.status, hasInstallation)
    val currentStepIndex = if (hasInstallation) {
        rawStage.coerceIn(0, 5)
    } else {
        when (rawStage) {
            4, 5 -> 4
            3 -> 3
            2 -> 2
            1 -> 1
            else -> 0
        }
    }

    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateHeaderFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val orderDate = Date(order.createdAt)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spec.horizontalPadding)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Surface(
                    color = iCaseLightBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "PRODUCT ORDER STATUS",
                        fontSize = spec.sp(10),
                        fontWeight = FontWeight.ExtraBold,
                        color = iCaseBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${order.id}",
                            fontSize = spec.sp(18),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dateHeaderFormat.format(orderDate),
                            fontSize = spec.sp(13),
                            color = Color(0xFF64748B)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    isCancelled -> Color(0xFFFEE2E2)
                                    order.status.equals("Delivered", true) || order.status.equals("Installed", true) -> Color(0xFFE8FDF2)
                                    else -> Color(0xFFFFF1F2)
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = order.status,
                            fontSize = spec.sp(12),
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCancelled -> iCaseRed
                                order.status.equals("Delivered", true) || order.status.equals("Installed", true) -> Color(0xFF10B981)
                                else -> iCaseRed
                            },
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (isCancelled) {
                    Surface(
                        color = Color(0xFFFEE2E2),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, iCaseRed.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Order Cancelled",
                                fontSize = spec.sp(14),
                                fontWeight = FontWeight.Bold,
                                color = iCaseRed
                            )
                            val reason = order.cancelReason.ifBlank { order.statusNotes }
                            if (reason.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Reason: $reason",
                                    fontSize = spec.sp(12.5f),
                                    color = Color(0xFF991B1B)
                                )
                            }
                        }
                    }
                } else {
                    steps.forEachIndexed { index, stepName ->
                        val isCompleted = index <= currentStepIndex
                        val dotColor by animateColorAsState(
                            targetValue = if (isCompleted) Color(0xFF10B981) else Color(0xFFE2E8F0),
                            animationSpec = tween(260),
                            label = "orderDotColor"
                        )
                        val lineColor by animateColorAsState(
                            targetValue = if (index < currentStepIndex) Color(0xFF10B981) else Color(0xFFE2E8F0),
                            animationSpec = tween(260),
                            label = "orderLineColor"
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(dotColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (index < steps.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height(34.dp)
                                            .background(lineColor)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = if (index < steps.size - 1) 20.dp else 4.dp)
                            ) {
                                Text(
                                    text = stepName,
                                    fontSize = spec.sp(14),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCompleted) iCaseNavy else Color.Gray
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isCompleted) dateFormat.format(orderDate) else "Pending",
                                    fontSize = spec.sp(12),
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderLight)

                Text(
                    text = "Items: ${items.joinToString(", ") { "${it.quantity}x ${it.productName}" }}",
                    fontSize = spec.sp(13),
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF334155)
                )
                if (order.phoneModel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Phone Model: ${order.phoneModel}",
                        fontSize = spec.sp(12.5f),
                        fontWeight = FontWeight.SemiBold,
                        color = iCaseNavy
                    )
                }
                if (order.installationOption.isNotBlank()) {
                    val slotInfo = listOf(order.installDay, order.installTimeSlot).filter { it.isNotBlank() }.joinToString(", ")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Installation: ${order.installationOption}${if (slotInfo.isNotBlank()) " ($slotInfo)" else ""}",
                        fontSize = spec.sp(12.5f),
                        fontWeight = FontWeight.SemiBold,
                        color = iCaseBlue
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                val deliveryLabel = when (order.deliveryType) {
                    "ONE_HOUR" -> "⚡ Express 1-Hour"
                    "SHOP_PICKUP" -> "Pickup from Shop"
                    else -> "Home Delivery"
                }
                Text(
                    text = "Total Amount: ₹${"%,.0f".format(order.totalAmount)} ($deliveryLabel • ${order.paymentMethod})",
                    fontSize = spec.sp(13),
                    fontWeight = FontWeight.Bold,
                    color = iCaseRed
                )
                if (order.discountAmount > 0.0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coupon ${order.couponCode}: -₹${"%,.0f".format(order.discountAmount)} saved",
                        fontSize = spec.sp(12),
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10B981)
                    )
                }
                if (order.deliveryAddress.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Address / Pickup: ${order.deliveryAddress}",
                        fontSize = spec.sp(12),
                        color = Color(0xFF475569)
                    )
                }
                if (order.statusNotes.isNotBlank() && !isCancelled) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Update Note: ${order.statusNotes}",
                        fontSize = spec.sp(12),
                        fontWeight = FontWeight.SemiBold,
                        color = iCaseNavy
                    )
                }
            }
        }

        if (order.status == "Delivered") {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your order has been delivered!",
                        fontSize = spec.sp(15),
                        fontWeight = FontWeight.Bold,
                        color = iCaseNavy,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Thank you for shopping with iCASE ❤️",
                        fontSize = spec.sp(13),
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                    if (onWriteReview != null && ReviewEligibilityHelper.isOrderCompleted(order.status)) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val writeReviewInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onWriteReview,
                            interactionSource = writeReviewInteraction,
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .smoothPressScale(writeReviewInteraction, pressedScale = 0.96f)
                                .testTag("track_write_order_review_button")
                        ) {
                            Icon(imageVector = Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Write Verified Product Review", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Real Repair Booking Timeline matching Screen 9 styling
 */
@Composable
fun Screen9RepairBookingCard(
    repair: RepairBookingEntity,
    complaints: List<String>,
    onWriteReview: (() -> Unit)? = null
) {
    val spec = LocalResponsiveSpec.current
    val steps = StoreLogicHelper.allRepairStatuses
    val currentIndex = StoreLogicHelper.normalizeRepairStageIndex(repair.status)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spec.horizontalPadding)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Surface(
                    color = iCaseRedLight,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "REPAIR & PICKUP STATUS",
                        fontSize = spec.sp(10),
                        fontWeight = FontWeight.ExtraBold,
                        color = iCaseRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${repair.id}",
                            fontSize = spec.sp(18),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${repair.brandName} ${repair.modelName}",
                            fontSize = spec.sp(13),
                            color = Color(0xFF64748B)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (repair.status == "Delivered") Color(0xFFE8FDF2) else Color(0xFFFFF1F2))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = repair.status,
                            fontSize = spec.sp(12),
                            fontWeight = FontWeight.Bold,
                            color = if (repair.status == "Delivered") Color(0xFF10B981) else iCaseRed,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                steps.forEachIndexed { index, stepName ->
                    val isCompleted = index <= currentIndex
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isCompleted) Color(0xFF10B981) else Color(0xFFE2E8F0)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                            }

                            if (index < steps.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(28.dp)
                                        .background(if (index < currentIndex) Color(0xFF10B981) else Color(0xFFE2E8F0))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = if (index < steps.size - 1) 16.dp else 4.dp)
                        ) {
                            Text(
                                text = stepName,
                                fontSize = spec.sp(13),
                                fontWeight = FontWeight.Bold,
                                color = if (isCompleted) iCaseNavy else Color.Gray
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderLight)

                Text(
                    text = "Reported Issues: ${complaints.joinToString(", ")}",
                    fontSize = spec.sp(12.5f),
                    fontWeight = FontWeight.SemiBold,
                    color = iCaseRed
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pickup Slot: ${repair.preferredDate} • ${repair.preferredTimeSlot}",
                    fontSize = spec.sp(12.5f),
                    fontWeight = FontWeight.Medium,
                    color = iCaseNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pickup Address: ${repair.pickupAddress}",
                    fontSize = spec.sp(12),
                    color = Color(0xFF475569)
                )
                if (repair.quotedPrice > 0.0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Quoted Price: ₹${"%,.0f".format(repair.quotedPrice)}",
                        fontSize = spec.sp(12.5f),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
                if (repair.estimatedDate.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Estimated Ready: ${repair.estimatedDate}",
                        fontSize = spec.sp(12.5f),
                        fontWeight = FontWeight.SemiBold,
                        color = iCaseNavy
                    )
                }
                if (repair.adminNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Technician Note: ${repair.adminNotes}",
                        fontSize = spec.sp(12),
                        fontWeight = FontWeight.SemiBold,
                        color = iCaseBlue
                    )
                }

                if (onWriteReview != null && ReviewEligibilityHelper.isRepairCompleted(repair.status)) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val feedbackInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onWriteReview,
                        interactionSource = feedbackInteraction,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .smoothPressScale(feedbackInteraction, pressedScale = 0.96f)
                            .testTag("track_write_repair_feedback_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RateReview,
                            contentDescription = null,
                            tint = iCaseBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share Private Service Feedback",
                            fontWeight = FontWeight.Bold,
                            color = iCaseBlue
                        )
                    }
                }
            }
        }

        if (repair.status == "Delivered") {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your device has been repaired and delivered!",
                        fontSize = spec.sp(15),
                        fontWeight = FontWeight.Bold,
                        color = iCaseNavy,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Thank you for trusting iCASE Edappal ❤️",
                        fontSize = spec.sp(13),
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
