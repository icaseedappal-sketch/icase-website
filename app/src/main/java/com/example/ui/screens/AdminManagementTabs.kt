package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryConfig
import com.example.data.DeviceCompatibilityHelper
import com.example.data.ExportShareHelper
import com.example.data.InitialData
import com.example.data.JsonHelper
import com.example.data.OrderEntity
import com.example.data.PhoneModelConfig
import com.example.data.ProductColorOption
import com.example.data.ProductEntity
import com.example.data.RepairBookingEntity
import com.example.data.StoreLogicHelper
import com.example.ui.components.MediaVideoPlayerDialog
import com.example.ui.components.PouchImageHelper
import com.example.ui.components.PouchThumbImage
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOrdersTab(
    orders: List<OrderEntity>,
    shopName: String = "iCASE Mobile Accessories & Repair",
    shopAddress: String = "Main Road, Near Town Square, Edappal",
    shopPhone: String = "9961454059",
    onUpdateStatus: (OrderEntity) -> Unit,
    onCancelWithReason: (OrderEntity, String) -> Unit = { _, _ -> },
    onWhatsAppOrder: (OrderEntity) -> Unit = {},
    onDeleteOrder: (OrderEntity) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var orderToCancel by remember { mutableStateOf<OrderEntity?>(null) }
    val statusFilters = remember { listOf("All") + StoreLogicHelper.allOrderStatuses }

    val filtered = remember(orders, searchQuery, selectedStatusFilter) {
        orders.filter { order ->
            val matchesStatus = selectedStatusFilter == "All" || order.status.equals(selectedStatusFilter, true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                order.id.contains(q, ignoreCase = true) ||
                order.customerName.contains(q, ignoreCase = true) ||
                order.customerPhone.contains(q, ignoreCase = true) ||
                order.phoneModel.contains(q, ignoreCase = true) ||
                order.userId.contains(q, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = spec.horizontalPadding, vertical = 10.dp)
        ) {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Order ID, customer, phone, model...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(statusFilters) { status ->
                            FilterChip(
                                selected = selectedStatusFilter == status,
                                onClick = { selectedStatusFilter = status },
                                label = { Text(status, fontSize = spec.sp(11)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = iCaseNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(spec.horizontalPadding), contentAlignment = Alignment.Center) {
                Text(
                    text = if (orders.isEmpty()) "No customer orders recorded yet." else "No orders match the current filter.",
                    color = Color.Gray,
                    fontSize = spec.sp(14)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 12.dp)
            ) {
                items(filtered, key = { it.id }) { order ->
                    val items = JsonHelper.parseOrderItems(order.itemsJson)
                    val isCancelled = order.status.equals(StoreLogicHelper.ORDER_STATUS_CANCELLED, true)
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isCancelled) Color(0xFFFEF2F2) else Color.White)
                        ) {
                            Column(modifier = Modifier.padding(spec.cardPadding)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = order.id,
                                            fontSize = spec.sp(16),
                                            fontWeight = FontWeight.Black,
                                            color = iCaseNavy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(order.customerName, fontSize = spec.sp(13), fontWeight = FontWeight.Bold)
                                        if (order.phoneModel.isNotBlank()) {
                                            Text("Phone: ${order.phoneModel}", fontSize = spec.sp(11.5f), color = iCaseOrange, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when {
                                                    isCancelled -> iCaseRed
                                                    order.status.equals("Delivered", true) || order.status.equals("Installed", true) -> iCaseGreen
                                                    order.status.contains("way", true) || order.status.contains("delivery", true) -> iCaseOrange
                                                    else -> iCaseBlue
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = order.status,
                                            fontSize = spec.sp(11),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Phone: ${order.customerPhone} • WhatsApp: ${order.whatsappNumber}", fontSize = spec.sp(12), color = Color.Gray)
                                if (order.deliveryAddress.isNotBlank()) {
                                    Text("Address: ${order.deliveryAddress}", fontSize = spec.sp(12), color = Color(0xFF475569))
                                }
                                if (order.installationOption.isNotBlank() && order.installationOption != "None") {
                                    val slotInfo = listOf(order.installDay, order.installTimeSlot).filter { it.isNotBlank() }.joinToString(", ")
                                    Text(
                                        text = "Install: ${order.installationOption}${if (slotInfo.isNotBlank()) " ($slotInfo)" else ""}",
                                        fontSize = spec.sp(12),
                                        color = iCaseBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Items: " + items.joinToString(", ") { "${it.quantity}x ${it.productName}" }, fontSize = spec.sp(12), color = Color(0xFF1E293B))
                                val summaryLine = buildString {
                                    append("Sub: ₹${order.subtotal.roundToInt()}")
                                    if (order.installCharge > 0.0) append(" • Install: ₹${order.installCharge.roundToInt()}")
                                    if (order.deliveryFee > 0.0) append(" • Del: ₹${order.deliveryFee.roundToInt()}")
                                    if (order.discountAmount > 0.0) append(" • ${order.couponCode}: -₹${order.discountAmount.roundToInt()}")
                                    append(" • ${order.paymentMethod}")
                                }
                                Text(summaryLine, fontSize = spec.sp(11), color = Color.Gray)

                                if (isCancelled && order.cancelReason.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Cancelled: ${order.cancelReason}", fontSize = spec.sp(11.5f), fontWeight = FontWeight.Bold, color = iCaseRed)
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Total: ₹${order.totalAmount.roundToInt()} (${order.deliveryType})",
                                    fontSize = spec.sp(13.5f),
                                    fontWeight = FontWeight.Black,
                                    color = iCaseNavy
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = { onUpdateStatus(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = iCaseBlue),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp).testTag("admin_update_order_${order.id}")
                                    ) {
                                        Text("Update Status", fontSize = spec.sp(11.5f), fontWeight = FontWeight.Bold)
                                    }

                                    if (!isCancelled) {
                                        OutlinedButton(
                                            onClick = { orderToCancel = order },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 40.dp)
                                        ) {
                                            Icon(Icons.Default.Cancel, contentDescription = null, tint = iCaseRed, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Cancel", fontSize = spec.sp(11.5f), color = iCaseRed, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    if (order.customerPhone.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                try {
                                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.customerPhone}"))
                                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    context.startActivity(intent)
                                                } catch (_: Exception) {}
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 40.dp)
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Call", fontSize = spec.sp(11.5f))
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onWhatsAppOrder(order) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = iCaseGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("WhatsApp", fontSize = spec.sp(11.5f), color = iCaseGreen, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { ExportShareHelper.shareOrderBillAsPng(context, order, shopName, shopAddress, shopPhone) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("PNG Bill", fontSize = spec.sp(11.5f))
                                    }

                                    OutlinedButton(
                                        onClick = { ExportShareHelper.shareOrderBillAsPdf(context, order, shopName, shopAddress, shopPhone) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("PDF Bill", fontSize = spec.sp(11.5f))
                                    }

                                    IconButton(
                                        onClick = { onDeleteOrder(order) },
                                        modifier = Modifier.testTag("admin_delete_order_${order.id}")
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Order", tint = iCaseRed)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(60.dp)) }
            }
        }
    }

    if (orderToCancel != null) {
        val ord = orderToCancel!!
        var reason by remember(ord.id) { mutableStateOf("Out of stock / Customer requested") }
        AlertDialog(
            onDismissRequest = { orderToCancel = null },
            title = { Text("Cancel Order #${ord.id}?", fontWeight = FontWeight.Bold, color = iCaseRed) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Cancellation Reason (shown to customer)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelWithReason(ord, reason.trim())
                        orderToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseRed)
                ) { Text("Confirm Cancel") }
            },
            dismissButton = { TextButton(onClick = { orderToCancel = null }) { Text("Back") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminRepairsTab(
    repairs: List<RepairBookingEntity>,
    onUpdateStatus: (RepairBookingEntity) -> Unit,
    onReschedule: (RepairBookingEntity) -> Unit,
    onWhatsAppRepair: (RepairBookingEntity) -> Unit = {},
    onDeleteRepair: (RepairBookingEntity) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    val statusFilters = remember { listOf("All") + StoreLogicHelper.allRepairStatuses }

    val filtered = remember(repairs, searchQuery, selectedStatusFilter) {
        repairs.filter { repair ->
            val matchesStatus = selectedStatusFilter == "All" || repair.status.equals(selectedStatusFilter, true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                repair.id.contains(q, ignoreCase = true) ||
                repair.customerName.contains(q, ignoreCase = true) ||
                repair.phoneNumber.contains(q, ignoreCase = true) ||
                repair.brandName.contains(q, ignoreCase = true) ||
                repair.modelName.contains(q, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = spec.horizontalPadding, vertical = 10.dp)
        ) {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Repair ID, device, customer...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(statusFilters) { status ->
                            FilterChip(
                                selected = selectedStatusFilter == status,
                                onClick = { selectedStatusFilter = status },
                                label = { Text(status, fontSize = spec.sp(11)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = iCaseNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(spec.horizontalPadding), contentAlignment = Alignment.Center) {
                Text(
                    text = if (repairs.isEmpty()) "No repair bookings scheduled yet." else "No repairs match the current filter.",
                    color = Color.Gray,
                    fontSize = spec.sp(14)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 12.dp)
            ) {
                items(filtered, key = { it.id }) { repair ->
                    val complaints = JsonHelper.parseComplaints(repair.complaintsJson)
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(spec.cardPadding)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = repair.id,
                                            fontSize = spec.sp(16),
                                            fontWeight = FontWeight.Black,
                                            color = iCaseNavy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text("${repair.brandName} ${repair.modelName}", fontSize = spec.sp(14), fontWeight = FontWeight.Bold, color = iCaseRed)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when {
                                                    repair.status.equals("Delivered", true) -> iCaseGreen
                                                    repair.status.equals("Ready", true) || repair.status.equals("Repair Completed", true) -> Color(0xFF0F766E)
                                                    repair.status.equals("Repairing", true) -> iCaseRed
                                                    else -> iCaseNavy
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = repair.status,
                                            fontSize = spec.sp(11),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Customer: ${repair.customerName} (${repair.phoneNumber})", fontSize = spec.sp(12), fontWeight = FontWeight.Medium)
                                Text("Pickup: ${repair.preferredDate} - ${repair.preferredTimeSlot}", fontSize = spec.sp(12), color = iCaseBlue, fontWeight = FontWeight.Bold)
                                Text("Address: ${repair.pickupAddress}", fontSize = spec.sp(12), color = Color.Gray)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Complaints: ${complaints.joinToString(", ")}", fontSize = spec.sp(12), color = iCaseRed, fontWeight = FontWeight.SemiBold)
                                if (repair.quotedPrice > 0.0 || repair.estimatedDate.isNotBlank()) {
                                    Text(
                                        text = buildString {
                                            if (repair.quotedPrice > 0.0) append("Quote: ₹${repair.quotedPrice.roundToInt()}")
                                            if (repair.quotedPrice > 0.0 && repair.estimatedDate.isNotBlank()) append(" • ")
                                            if (repair.estimatedDate.isNotBlank()) append("Est. Ready: ${repair.estimatedDate}")
                                        },
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseGreen
                                    )
                                }
                                if (repair.description.isNotBlank()) {
                                    Text("Notes: ${repair.description}", fontSize = spec.sp(11), color = Color(0xFF475569))
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = { onUpdateStatus(repair) },
                                        colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp).testTag("admin_update_repair_${repair.id}")
                                    ) {
                                        Text("Update & Quote", fontSize = spec.sp(11.5f), fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onReschedule(repair) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text("Reschedule", fontSize = spec.sp(11.5f))
                                    }
                                    if (repair.phoneNumber.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                try {
                                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${repair.phoneNumber}"))
                                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    context.startActivity(intent)
                                                } catch (_: Exception) {}
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 40.dp)
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Call", fontSize = spec.sp(11.5f))
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onWhatsAppRepair(repair) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = iCaseGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("WhatsApp", fontSize = spec.sp(11.5f), color = iCaseGreen, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { onDeleteRepair(repair) },
                                        modifier = Modifier.testTag("admin_delete_repair_${repair.id}")
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Repair", tint = iCaseRed)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(60.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminProductsTab(
    products: List<ProductEntity>,
    categories: List<CategoryConfig> = StoreLogicHelper.defaultCategories,
    onEdit: (ProductEntity) -> Unit,
    onDuplicate: (ProductEntity) -> Unit = {},
    onDelete: (ProductEntity) -> Unit,
    onOpenExportCode: () -> Unit = {}
) {
    val spec = LocalResponsiveSpec.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categoryChips = remember(categories) {
        (listOf("All") + categories.sortedBy { it.sortOrder }.map { it.name }).distinct()
    }

    val filtered = remember(products, searchQuery, selectedCategory) {
        products.filter { prod ->
            val matchesCat = selectedCategory == "All" || prod.category.equals(selectedCategory, true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                prod.name.contains(q, ignoreCase = true) ||
                prod.category.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = spec.horizontalPadding, vertical = 10.dp)
        ) {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search catalog products...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categoryChips) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = spec.sp(11)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = iCaseBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onOpenExportCode,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 42.dp)
                            .testTag("admin_products_export_code_button")
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = iCaseNavy, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Export Default Code for GitHub (No-DB Live Site)",
                            fontSize = spec.sp(12),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(start = spec.horizontalPadding, end = spec.horizontalPadding, top = 12.dp, bottom = 96.dp)
        ) {
            items(filtered, key = { it.id }) { product ->
                val isSoldOut = !product.inStock || product.stockCount <= 0
                val isLowStock = !isSoldOut && product.stockCount <= 5
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = if (product.isVisible) Color.White else Color(0xFFF8FAFC))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PouchThumbImage(
                                imageUrl = product.imageUrl,
                                contentDescription = product.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(if (spec.isCompactSmall) 48.dp else 56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9))
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    fontSize = spec.sp(13),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.category} • ₹${"%.0f".format(product.price)} • Qty: ${product.stockCount}",
                                    fontSize = spec.sp(11),
                                    color = Color.Gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isSoldOut -> "Sold Out"
                                            isLowStock -> "Low Stock (${product.stockCount})"
                                            else -> "In Stock"
                                        },
                                        fontSize = spec.sp(10),
                                        color = when {
                                            isSoldOut -> iCaseRed
                                            isLowStock -> Color(0xFFD97706)
                                            else -> iCaseGreen
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!product.isVisible) {
                                        Text("Hidden", fontSize = spec.sp(10), color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                                    }
                                    if (product.isFeatured) {
                                        Text("FEATURED", fontSize = spec.sp(10), color = iCaseOrange, fontWeight = FontWeight.Bold)
                                    }
                                    if (product.isPopular) {
                                        Text("★ #${product.popularityRank}", fontSize = spec.sp(10), color = Color(0xFFD97706), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onDuplicate(product) },
                                modifier = Modifier.testTag("admin_duplicate_product_${product.id}")
                            ) {
                                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Duplicate Product", tint = iCaseNavy, modifier = Modifier.size(18.dp))
                            }

                            IconButton(
                                onClick = { onEdit(product) },
                                modifier = Modifier.testTag("admin_edit_product_${product.id}")
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Product", tint = iCaseBlue, modifier = Modifier.size(18.dp))
                            }

                            IconButton(
                                onClick = { onDelete(product) },
                                modifier = Modifier.testTag("admin_delete_product_${product.id}")
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Product", tint = iCaseRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateOrderStatusDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onUpdate: (newStatus: String, notes: String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val statuses = StoreLogicHelper.allOrderStatuses
    var selectedStatus by remember { mutableStateOf(order.status) }
    var notes by remember { mutableStateOf(order.statusNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Order Status (${order.id})", fontWeight = FontWeight.Bold, fontSize = spec.sp(16)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Select new pipeline status:", fontSize = spec.sp(13), color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))

                statuses.forEach { st ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selectedStatus = st }
                            .background(if (selectedStatus.equals(st, true)) iCaseLightBlue else Color.Transparent)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = st,
                            fontSize = spec.sp(13.5f),
                            fontWeight = if (selectedStatus.equals(st, true)) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedStatus.equals(st, true)) iCaseBlue else Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Status Notes (visible to customer)") },
                    placeholder = { Text("e.g. Rider assigned, parcel in transit") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onUpdate(selectedStatus, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = iCaseBlue),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Confirm Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UpdateRepairStatusDialog(
    repair: RepairBookingEntity,
    onDismiss: () -> Unit,
    onUpdate: (newStatus: String, notes: String) -> Unit,
    onUpdateDetails: ((status: String, notes: String, quotedPrice: Double, estimatedDate: String) -> Unit)? = null
) {
    val spec = LocalResponsiveSpec.current
    val statuses = StoreLogicHelper.allRepairStatuses
    var selectedStatus by remember { mutableStateOf(repair.status) }
    var notes by remember { mutableStateOf(repair.adminNotes) }
    var quotedPriceStr by remember { mutableStateOf(if (repair.quotedPrice > 0.0) repair.quotedPrice.roundToInt().toString() else "") }
    var estimatedDate by remember { mutableStateOf(repair.estimatedDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Repair (${repair.id})", fontWeight = FontWeight.Bold, fontSize = spec.sp(16)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Device: ${repair.brandName} ${repair.modelName}", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = iCaseNavy)
                Spacer(modifier = Modifier.height(8.dp))

                statuses.forEach { st ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selectedStatus = st }
                            .background(if (selectedStatus.equals(st, true)) iCaseRedLight else Color.Transparent)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = st,
                            fontSize = spec.sp(13),
                            fontWeight = if (selectedStatus.equals(st, true)) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedStatus.equals(st, true)) iCaseRed else Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = quotedPriceStr,
                    onValueChange = { quotedPriceStr = it },
                    label = { Text("Price Quote ₹ (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = estimatedDate,
                    onValueChange = { estimatedDate = it },
                    label = { Text("Estimated Ready Date (e.g., Tomorrow 5 PM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Technician Diagnostic Notes") },
                    placeholder = { Text("e.g. Screen replaced, passing QA tests") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = (quotedPriceStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    if (onUpdateDetails != null) {
                        onUpdateDetails(selectedStatus, notes, price, estimatedDate.trim())
                    } else {
                        onUpdate(selectedStatus, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Update Repair")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun RescheduleRepairDialog(
    repair: RepairBookingEntity,
    onDismiss: () -> Unit,
    onSave: (newDate: String, newSlot: String, notes: String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var newDate by remember { mutableStateOf(repair.preferredDate) }
    var newSlot by remember { mutableStateOf(repair.preferredTimeSlot) }
    var notes by remember { mutableStateOf(repair.adminNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reschedule Pickup (${repair.id})", fontWeight = FontWeight.Bold, fontSize = spec.sp(16)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = newDate,
                    onValueChange = { newDate = it },
                    label = { Text("Rescheduled Date (e.g., Tomorrow, 12 Nov)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newSlot,
                    onValueChange = { newSlot = it },
                    label = { Text("Time Window (e.g., 03:00 PM - 05:00 PM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Reason / Reschedule Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(newDate, newSlot, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = iCaseBlue),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Save Reschedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditProductDialog(
    product: ProductEntity?,
    categories: List<CategoryConfig> = StoreLogicHelper.defaultCategories,
    phoneModels: List<PhoneModelConfig> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val categoryPresets = remember(categories) {
        categories.sortedBy { it.sortOrder }.map { it.name }.ifEmpty { InitialData.categories.filter { it != "All" } }
    }
    val defaultProductImageUrl = "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=500"
    var name by remember { mutableStateOf(product?.name ?: "") }
    var category by remember { mutableStateOf(product?.category ?: (categoryPresets.firstOrNull() ?: "Cases")) }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var priceStr by remember { mutableStateOf(product?.price?.toInt()?.toString() ?: "499") }
    var originalPriceStr by remember { mutableStateOf(product?.originalPrice?.toInt()?.toString() ?: "799") }

    val initialPhotos = remember(product?.id) {
        if (product != null) DeviceCompatibilityHelper.parseProductImages(product)
        else listOf(defaultProductImageUrl)
    }
    var photoList by remember(product?.id) { mutableStateOf(initialPhotos) }
    var urlToAdd by remember { mutableStateOf("") }

    var videoUrl by remember { mutableStateOf(product?.videoUrl ?: "") }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var isProcessingVideo by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var videoStatus by remember { mutableStateOf<String?>(null) }
    var showVideoPreviewDialog by remember { mutableStateOf(false) }
    var inStock by remember { mutableStateOf(product?.inStock ?: true) }
    var stockCountStr by remember { mutableStateOf(product?.stockCount?.toString() ?: "25") }
    var isOneHourEligible by remember { mutableStateOf(product?.isOneHourEligible ?: true) }
    var isPopular by remember { mutableStateOf(product?.isPopular ?: false) }
    var isFeatured by remember { mutableStateOf(product?.isFeatured ?: false) }
    var isVisible by remember { mutableStateOf(product?.isVisible ?: true) }
    var popularityRankStr by remember { mutableStateOf(product?.popularityRank?.toString() ?: "10") }

    var compatibleModels by remember(product?.id) {
        mutableStateOf(
            if (product != null) DeviceCompatibilityHelper.parseCompatibleModels(product)
            else emptyList()
        )
    }

    var colorOptions by remember(product?.id) {
        mutableStateOf(JsonHelper.parseColorOptions(product?.colorOptionsJson ?: "[]"))
    }
    var editingColorIndex by remember { mutableStateOf<Int?>(null) }
    var colorNameInput by remember { mutableStateOf("") }
    var colorHexInput by remember { mutableStateOf("#1B2A4A") }

    fun appendCompressedPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch {
            isProcessingPhoto = true
            photoError = null
            val encodedList = withContext(Dispatchers.IO) {
                uris.mapNotNull { ExportShareHelper.compressImageToDataUrl(context, it) }
            }
            if (encodedList.isNotEmpty()) {
                val base = if (photoList.size == 1 && photoList.first() == defaultProductImageUrl) emptyList() else photoList
                photoList = (base + encodedList).distinct().take(6)
            } else {
                photoError = "Could not process selected image(s)."
            }
            isProcessingPhoto = false
        }
    }

    val multiGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris ->
        appendCompressedPhotos(uris)
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingVideo = true
                videoStatus = null
                val (resolvedUrl, msg) = withContext(Dispatchers.IO) {
                    PouchImageHelper.saveShortVideoUriToUrl(context, uri)
                }
                if (resolvedUrl != null) {
                    videoUrl = resolvedUrl
                    videoStatus = msg ?: "Short video ready."
                } else {
                    videoStatus = msg ?: "Could not load video."
                }
                isProcessingVideo = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) appendCompressedPhotos(listOf(uri))
    }

    val maxDialogBodyHeight = (spec.availableHeight * 0.65f).coerceIn(260.dp, 560.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (product != null) "Edit Product" else "Add New Product", fontWeight = FontWeight.Bold, fontSize = spec.sp(16))
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxDialogBodyHeight)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Category:", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseNavy)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categoryPresets) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = spec.sp(11)) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { priceStr = it },
                            label = { Text("Selling Price (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = originalPriceStr,
                            onValueChange = { originalPriceStr = it },
                            label = { Text("Original MRP (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val mrp = originalPriceStr.toDoubleOrNull() ?: priceStr.toDoubleOrNull() ?: 0.0
                        listOf(10, 20, 30, 50).forEach { pct ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    if (mrp > 0.0) {
                                        val discounted = (mrp * (1.0 - pct / 100.0)).toInt().coerceAtLeast(1)
                                        priceStr = discounted.toString()
                                    }
                                },
                                label = { Text("-$pct% Offer", fontSize = spec.sp(10.5f)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Multi-Photo Upload / Gallery Strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                            .testTag("admin_product_image_upload_box")
                    ) {
                        Text(
                            text = "Product Photos (${photoList.size}/6)",
                            fontSize = spec.sp(12.5f),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(photoList.size) { idx ->
                                val url = photoList[idx]
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(if (idx == 0) 2.dp else 1.dp, if (idx == 0) iCaseOrange else Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (idx > 0) {
                                                photoList = listOf(url) + photoList.filterIndexed { i, _ -> i != idx }
                                            }
                                        }
                                ) {
                                    PouchThumbImage(
                                        imageUrl = url,
                                        contentDescription = "Photo ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable {
                                                photoList = photoList.filterIndexed { i, _ -> i != idx }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    multiGalleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 40.dp).testTag("admin_product_gallery_button")
                            ) {
                                if (isProcessingPhoto) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = iCaseNavy, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Photos", fontSize = spec.sp(11), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val uri = PouchImageHelper.createCameraTempUri(context)
                                        pendingCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    } catch (_: Exception) {
                                        photoError = "Camera unavailable."
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 40.dp).testTag("admin_product_camera_button")
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = iCaseNavy, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Camera", fontSize = spec.sp(11), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            }
                        }
                        if (photoError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(photoError!!, color = iCaseRed, fontSize = spec.sp(11), fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = urlToAdd,
                                onValueChange = { urlToAdd = it },
                                label = { Text("Add Photo URL") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val clean = urlToAdd.trim()
                                    if (clean.isNotBlank()) {
                                        val base = if (photoList.size == 1 && photoList.first() == defaultProductImageUrl) emptyList() else photoList
                                        photoList = (base + clean).distinct().take(6)
                                        urlToAdd = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy)
                            ) { Text("Add", fontSize = spec.sp(11)) }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Optional Product Video Block
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                            .testTag("admin_product_video_upload_box")
                    ) {
                        Text("Optional Product Video", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 38.dp)
                            ) {
                                if (isProcessingVideo) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Default.Videocam, contentDescription = null, tint = iCaseNavy, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Upload Video", fontSize = spec.sp(11), fontWeight = FontWeight.Bold)
                            }
                            if (videoUrl.isNotBlank()) {
                                OutlinedButton(onClick = { showVideoPreviewDialog = true }, modifier = Modifier.heightIn(min = 38.dp)) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = iCaseBlue, modifier = Modifier.size(15.dp))
                                    Text("Preview", fontSize = spec.sp(11))
                                }
                                TextButton(onClick = { videoUrl = ""; videoStatus = null }, modifier = Modifier.heightIn(min = 38.dp)) {
                                    Text("Remove", fontSize = spec.sp(11), color = iCaseRed)
                                }
                            }
                        }
                        if (videoStatus != null) Text(videoStatus!!, fontSize = spec.sp(11), color = Color(0xFF475569))
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = if (videoUrl.startsWith("data:video", ignoreCase = true)) "" else videoUrl,
                            onValueChange = { videoUrl = it },
                            label = { Text("Video URL / YouTube (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Compatible Phone Models Multi-Select
                    EnhancedProductCompatibilitySection(
                        phoneModels = phoneModels,
                        selectedModels = compatibleModels,
                        onSelectedModelsChange = { compatibleModels = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = stockCountStr,
                            onValueChange = {
                                stockCountStr = it
                                val parsed = it.toIntOrNull()
                                if (parsed != null) inStock = parsed > 0
                            },
                            label = { Text("Stock Qty (0 = Sold Out)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = popularityRankStr,
                            onValueChange = { popularityRankStr = it },
                            label = { Text("Pop. Rank") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Color Variants Editor
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                            .testTag("admin_color_manager")
                    ) {
                        Text("Color Variants (${colorOptions.size})", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                        colorOptions.forEachIndexed { idx, opt ->
                            val swatch = remember(opt.hex) {
                                try { Color(android.graphics.Color.parseColor(opt.hex)) } catch (_: Exception) { Color(0xFF1E293B) }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(swatch).border(1.dp, Color(0xFF94A3B8), CircleShape))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${opt.name} (${opt.hex})", fontSize = spec.sp(12), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                IconButton(onClick = {
                                    editingColorIndex = idx
                                    colorNameInput = opt.name
                                    colorHexInput = opt.hex
                                }) { Icon(Icons.Default.Edit, contentDescription = "Edit Color", tint = iCaseBlue, modifier = Modifier.size(16.dp)) }
                                IconButton(onClick = {
                                    colorOptions = colorOptions.filterIndexed { i, _ -> i != idx }
                                    if (editingColorIndex == idx) editingColorIndex = null
                                }) { Icon(Icons.Default.Delete, contentDescription = "Remove Color", tint = iCaseRed, modifier = Modifier.size(16.dp)) }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(JsonHelper.presetColors) { preset ->
                                val presetCol = remember(preset.hex) {
                                    try { Color(android.graphics.Color.parseColor(preset.hex)) } catch (_: Exception) { Color(0xFF1E293B) }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(presetCol)
                                        .border(1.dp, Color(0xFF94A3B8), CircleShape)
                                        .clickable {
                                            colorNameInput = preset.name
                                            colorHexInput = preset.hex
                                        }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = colorNameInput, onValueChange = { colorNameInput = it }, label = { Text("Color Name") }, singleLine = true, modifier = Modifier.weight(1.2f))
                            Spacer(modifier = Modifier.width(6.dp))
                            OutlinedTextField(value = colorHexInput, onValueChange = { colorHexInput = it }, label = { Text("Hex") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                val cleanName = colorNameInput.trim()
                                if (cleanName.isNotBlank()) {
                                    val entry = ProductColorOption(cleanName, JsonHelper.normalizeHexColor(colorHexInput))
                                    val idx = editingColorIndex
                                    colorOptions = if (idx != null && idx in colorOptions.indices) {
                                        colorOptions.mapIndexed { i, existing -> if (i == idx) entry else existing }
                                    } else {
                                        colorOptions + entry
                                    }
                                    editingColorIndex = null
                                    colorNameInput = ""
                                    colorHexInput = "#1B2A4A"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) { Text(if (editingColorIndex != null) "Update Color" else "Add Color", fontSize = spec.sp(12)) }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Product In Stock", fontSize = spec.sp(13), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Switch(checked = inStock, onCheckedChange = { inStock = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = iCaseGreen))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Visible to Customers", fontSize = spec.sp(13), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Switch(checked = isVisible, onCheckedChange = { isVisible = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = iCaseBlue))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isOneHourEligible, onCheckedChange = { isOneHourEligible = it })
                        Text("Eligible for Express 1-Hour Delivery", fontSize = spec.sp(12), modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it })
                        Text("Featured Product", fontSize = spec.sp(12), modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isPopular,
                            onCheckedChange = { isPopular = it },
                            modifier = Modifier.testTag("admin_product_show_on_home_checkbox")
                        )
                        Text("Show on Home Page (Special For You)", fontSize = spec.sp(12), modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val primaryImage = photoList.firstOrNull()?.takeIf { it.isNotBlank() } ?: defaultProductImageUrl
                    val extraImages = photoList.drop(1)
                    val qty = (stockCountStr.toIntOrNull() ?: 20).coerceAtLeast(0)
                    val p = ProductEntity(
                        id = product?.id ?: ("prod_" + System.currentTimeMillis()),
                        name = name.trim().ifBlank { "Untitled Product" },
                        category = category.trim().ifBlank { "Accessories" },
                        description = description.trim(),
                        price = priceStr.toDoubleOrNull() ?: 499.0,
                        originalPrice = originalPriceStr.toDoubleOrNull() ?: 799.0,
                        imageUrl = primaryImage,
                        videoUrl = videoUrl.trim(),
                        extraImagesJson = StoreLogicHelper.serializeStringListJson(extraImages),
                        compatibleModelsJson = StoreLogicHelper.serializeStringListJson(compatibleModels),
                        inStock = inStock && qty > 0,
                        stockCount = qty,
                        isOneHourEligible = isOneHourEligible,
                        isPopular = isPopular,
                        isFeatured = isFeatured,
                        isVisible = isVisible,
                        popularityRank = popularityRankStr.toIntOrNull() ?: (product?.popularityRank ?: 10),
                        colorOptionsJson = JsonHelper.serializeColorOptions(colorOptions)
                    )
                    onSave(p)
                },
                colors = ButtonDefaults.buttonColors(containerColor = iCaseBlue),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Save Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel")
            }
        }
    )

    if (showVideoPreviewDialog && videoUrl.isNotBlank()) {
        MediaVideoPlayerDialog(
            title = name.ifBlank { "Product Video Preview" },
            videoUrl = videoUrl,
            onDismiss = { showVideoPreviewDialog = false }
        )
    }
}

@Composable
fun ExportDefaultCodeDialog(
    exportCode: String,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Export Default Code for GitHub",
                fontWeight = FontWeight.Bold,
                fontSize = spec.sp(16),
                color = iCaseNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = (spec.availableHeight * 0.58f).coerceIn(240.dp, 460.dp))
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = iCaseLightBlue,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "1. Copy this code or Share it to your PC/repo.\n2. Replace INITIAL_PRODUCTS, DEFAULT_SETTINGS & BAKED_SCREEN_GUARD_CONFIG in companion-website/src/data/constants.js and public/js/data.js.\n3. Commit & push to GitHub — your live site will show all updated images, prices, offers & items without a database!",
                        fontSize = spec.sp(11.5f),
                        color = iCaseNavy,
                        lineHeight = spec.sp(16),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 240.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F172A))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = exportCode,
                        fontSize = spec.sp(10.5f),
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        try {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "iCASE default-data-export.js")
                                putExtra(Intent.EXTRA_TEXT, exportCode)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Export Code"))
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(exportCode))
                        onCopied()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("export_copy_code_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Code")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Close")
            }
        }
    )
}
