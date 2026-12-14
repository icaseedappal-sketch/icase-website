package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminActivityLog
import com.example.data.CategoryConfig
import com.example.data.CouponConfig
import com.example.data.ExportShareHelper
import com.example.data.HomeBannerConfig
import com.example.data.OrderEntity
import com.example.data.PhoneBrandConfig
import com.example.data.PhoneModelConfig
import com.example.data.ProductEntity
import com.example.data.RepairBookingEntity
import com.example.data.StoreExtendedSettings
import com.example.data.StoreLogicHelper
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AdminCouponsTab(
    coupons: List<CouponConfig>,
    onSaveCoupon: (CouponConfig) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CouponConfig?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_coupons_tab"),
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
                            Text("Promo Coupons (${coupons.size})", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            Text("Customer Cart validates each code live against Firestore.", fontSize = spec.sp(11.5f), color = Color(0xFF64748B))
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

        if (coupons.isEmpty()) {
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = iCaseOrange, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("No coupon codes created yet.", fontSize = spec.sp(13.5f), fontWeight = FontWeight.SemiBold, color = iCaseNavy)
                            Text("Tap Add to create a live discount code.", fontSize = spec.sp(12), color = Color.Gray)
                        }
                    }
                }
            }
        } else {
            items(coupons, key = { it.code }) { coupon ->
                val statusLabel = StoreLogicHelper.couponStatusLabel(coupon)
                val statusColor = when (statusLabel) {
                    "Active" -> iCaseGreen
                    "Expired", "Used up" -> iCaseRed
                    else -> Color(0xFF64748B)
                }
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
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(coupon.code, fontSize = spec.sp(15), fontWeight = FontWeight.Black, color = iCaseNavy)
                                    Surface(color = statusColor.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                        Text(statusLabel, fontSize = spec.sp(10.5f), fontWeight = FontWeight.Bold, color = statusColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                val valLabel = if (coupon.type == "FLAT") "Flat ₹${coupon.value.roundToInt()} off" else "${coupon.value.roundToInt()}% off"
                                val minLabel = if (coupon.minOrderAmount > 0.0) "Min ₹${coupon.minOrderAmount.roundToInt()}" else "No min"
                                val capLabel = if (coupon.maxDiscount > 0.0) "Max ₹${coupon.maxDiscount.roundToInt()}" else ""
                                Text(listOf(valLabel, minLabel, capLabel).filter { it.isNotBlank() }.joinToString(" • "), fontSize = spec.sp(11.5f), color = Color(0xFF475569))
                                val usageText = if (coupon.usageLimit > 0) "Used ${coupon.usedCount}/${coupon.usageLimit}" else "Used ${coupon.usedCount} • Unlimited"
                                val expText = if (coupon.expiryDate.isNotBlank()) "Exp ${coupon.expiryDate}" else "No expiry"
                                Text("$usageText • $expText", fontSize = spec.sp(11), color = Color.Gray)
                            }
                            Switch(checked = coupon.active, onCheckedChange = { onSaveCoupon(coupon.copy(active = it)) })
                            IconButton(onClick = { editing = coupon }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Coupon", tint = iCaseBlue, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                onDeleteCoupon(coupon.code)
                                onNotify("Deleted coupon ${coupon.code}")
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Coupon", tint = iCaseRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }

    if (showAdd || editing != null) {
        val initial = editing
        var code by remember(initial?.code) { mutableStateOf(initial?.code ?: "") }
        var type by remember(initial?.code) { mutableStateOf(initial?.type ?: "PERCENTAGE") }
        var valueStr by remember(initial?.code) { mutableStateOf(initial?.value?.roundToInt()?.toString() ?: "10") }
        var minOrderStr by remember(initial?.code) { mutableStateOf(initial?.minOrderAmount?.roundToInt()?.toString() ?: "0") }
        var maxDiscStr by remember(initial?.code) { mutableStateOf(initial?.maxDiscount?.roundToInt()?.toString() ?: "0") }
        var expiryDate by remember(initial?.code) { mutableStateOf(initial?.expiryDate ?: "") }
        var usageLimitStr by remember(initial?.code) { mutableStateOf(initial?.usageLimit?.toString() ?: "0") }
        var active by remember(initial?.code) { mutableStateOf(initial?.active ?: true) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAdd = false; editing = null },
            title = { Text(if (initial == null) "Add Coupon" else "Edit Coupon ${initial.code}", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase(); err = null },
                        enabled = initial == null,
                        label = { Text("Coupon Code (e.g., DIWALI15)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "PERCENTAGE", onClick = { type = "PERCENTAGE" }, label = { Text("% Percentage") })
                        FilterChip(selected = type == "FLAT", onClick = { type = "FLAT" }, label = { Text("₹ Flat Amount") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = valueStr,
                            onValueChange = { valueStr = it },
                            label = { Text(if (type == "FLAT") "Amount ₹" else "Percent %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minOrderStr,
                            onValueChange = { minOrderStr = it },
                            label = { Text("Min Order ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = maxDiscStr,
                            onValueChange = { maxDiscStr = it },
                            label = { Text("Max Discount ₹ (0=no cap)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = usageLimitStr,
                            onValueChange = { usageLimitStr = it },
                            label = { Text("Usage Limit (0=∞)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("Expiry Date (yyyy-MM-dd, optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Active", fontSize = spec.sp(13))
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                    if (err != null) Text(err!!, color = iCaseRed, fontSize = spec.sp(12))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = code.trim().uppercase()
                        val valNum = valueStr.toDoubleOrNull() ?: 0.0
                        if (clean.isBlank() || valNum <= 0.0) {
                            err = "Enter a valid code and discount value."
                            return@Button
                        }
                        onSaveCoupon(
                            CouponConfig(
                                code = clean,
                                type = type,
                                value = valNum,
                                minOrderAmount = (minOrderStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                maxDiscount = (maxDiscStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                expiryDate = expiryDate.trim(),
                                usageLimit = (usageLimitStr.toIntOrNull() ?: 0).coerceAtLeast(0),
                                usedCount = initial?.usedCount ?: 0,
                                active = active
                            )
                        )
                        onNotify("Coupon $clean saved")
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

@Composable
fun AdminCustomersTab(
    orders: List<OrderEntity>,
    repairs: List<RepairBookingEntity>
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val allCustomers = remember(orders, repairs) {
        StoreLogicHelper.aggregateCustomers(orders, repairs)
    }
    val filtered = remember(allCustomers, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) allCustomers
        else allCustomers.filter {
            it.name.lowercase().contains(q) || it.phone.contains(q) || it.address.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize().testTag("admin_customers_tab")) {
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column(modifier = Modifier.padding(horizontal = spec.horizontalPadding, vertical = 10.dp)) {
                    Text("Customers (${allCustomers.size})", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search name, phone, area...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No matching customers yet.", color = Color.Gray, fontSize = spec.sp(14))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 12.dp)
            ) {
                items(filtered, key = { it.key }) { cust ->
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cust.name, fontSize = spec.sp(14.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
                                        Text("Phone: ${cust.phone.ifBlank { "N/A" }}", fontSize = spec.sp(12), color = Color(0xFF475569))
                                    }
                                    Text("₹${cust.totalSpent.roundToInt()}", fontSize = spec.sp(16), fontWeight = FontWeight.Black, color = iCaseGreen)
                                }
                                if (cust.address.isNotBlank()) {
                                    Text(cust.address, fontSize = spec.sp(11.5f), color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${cust.orderCount} order(s) • ${cust.repairCount} repair(s)", fontSize = spec.sp(12), fontWeight = FontWeight.SemiBold, color = iCaseBlue)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (cust.phone.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${cust.phone}"))
                                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {}
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 38.dp)
                                            ) {
                                                Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Call", fontSize = spec.sp(11.5f))
                                            }
                                        }
                                        val waDigits = cust.whatsapp.filter { it.isDigit() }.let { if (it.length == 10) "91$it" else it }
                                        if (waDigits.isNotBlank()) {
                                            Button(
                                                onClick = {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$waDigits"))
                                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {}
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 38.dp)
                                            ) {
                                                Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("WhatsApp", fontSize = spec.sp(11.5f))
                                            }
                                        }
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

@Composable
fun AdminReportsTab(
    orders: List<OrderEntity>,
    products: List<ProductEntity>,
    onNotify: (String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    val report = remember(orders) { StoreLogicHelper.buildSalesReport(orders) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_reports_tab"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 14.dp)
    ) {
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("Today", report.todayRevenue, report.todayOrders),
                        Triple("7 Days", report.weekRevenue, report.weekOrders),
                        Triple("30 Days", report.monthRevenue, report.monthOrders)
                    ).forEach { (title, rev, count) ->
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(title, fontSize = spec.sp(11.5f), color = Color.Gray, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("₹${rev.roundToInt()}", fontSize = spec.sp(18), fontWeight = FontWeight.Black, color = iCaseNavy, maxLines = 1)
                                Text("$count order(s)", fontSize = spec.sp(11), color = iCaseGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // 7-Day Sales Bar Chart using Compose Canvas
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        Text("Last 7 Days Sales", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        Spacer(modifier = Modifier.height(12.dp))
                        val maxRev = remember(report.dailyBuckets) {
                            (report.dailyBuckets.maxOfOrNull { it.revenue } ?: 0.0).coerceAtLeast(100.0)
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            val buckets = report.dailyBuckets
                            if (buckets.isNotEmpty()) {
                                val slotW = size.width / buckets.size
                                val barW = slotW * 0.52f
                                val maxH = size.height - 12f
                                buckets.forEachIndexed { idx, bucket ->
                                    val ratio = (bucket.revenue / maxRev).toFloat().coerceIn(0f, 1f)
                                    val barH = (maxH * ratio).coerceAtLeast(if (bucket.revenue > 0.0) 10f else 4f)
                                    val left = idx * slotW + (slotW - barW) / 2f
                                    drawRoundRect(
                                        color = if (bucket.revenue > 0.0) Color(0xFFFF660E) else Color(0xFFE2E8F0),
                                        topLeft = Offset(left, size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            report.dailyBuckets.forEach { b ->
                                Text(
                                    text = b.label.take(6),
                                    fontSize = spec.sp(9.5f),
                                    color = Color(0xFF64748B),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top Products
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Top Selling Products", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        if (report.topProducts.isEmpty()) {
                            Text("No completed order items yet.", fontSize = spec.sp(12), color = Color.Gray)
                        } else {
                            report.topProducts.forEachIndexed { idx, tp ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${idx + 1}. ${tp.name}", fontSize = spec.sp(12.5f), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${tp.quantitySold} sold • ₹${tp.revenue.roundToInt()}", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseOrange)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Coupon Stats
        if (report.couponStats.isNotEmpty()) {
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Coupon Usage", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                            report.couponStats.forEach { cs ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(cs.code, fontSize = spec.sp(12.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
                                    Text("${cs.orderCount} use(s) • Saved ₹${cs.totalDiscount.roundToInt()}", fontSize = spec.sp(12), color = iCaseGreen)
                                }
                            }
                        }
                    }
                }
            }
        }

        // CSV Export Buttons
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val csv = StoreLogicHelper.buildOrdersCsv(orders)
                            ExportShareHelper.shareTextFile(context, "icase_orders.csv", "text/csv", csv, "iCASE Orders CSV")
                            onNotify("Prepared Orders CSV")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export Orders CSV", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val csv = StoreLogicHelper.buildProductsCsv(products)
                            ExportShareHelper.shareTextFile(context, "icase_products.csv", "text/csv", csv, "iCASE Products CSV")
                            onNotify("Prepared Products CSV")
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export Products CSV", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminExtendedSettingsTab(
    extendedSettings: StoreExtendedSettings,
    popularProducts: List<ProductEntity>,
    allProducts: List<ProductEntity>,
    allOrders: List<OrderEntity>,
    allRepairs: List<RepairBookingEntity>,
    categories: List<CategoryConfig>,
    brands: List<PhoneBrandConfig>,
    models: List<PhoneModelConfig>,
    banners: List<HomeBannerConfig>,
    coupons: List<CouponConfig>,
    adminLogs: List<AdminActivityLog>,
    adminRecoveryCode: String,
    reviewsCount: Int,
    onSaveExtendedSettings: (StoreExtendedSettings) -> Unit,
    onUpdatePopular: (ProductEntity, Boolean, Int) -> Unit,
    onSaveSecurityCredentials: (newPin: String, newRecoveryCode: String) -> Unit,
    onOpenReviewsModal: () -> Unit,
    onOpenGlassOffersModal: () -> Unit,
    onOpenExportCode: () -> Unit,
    onNotify: (String) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current

    var shopName by remember(extendedSettings.shopName) { mutableStateOf(extendedSettings.shopName) }
    var phone by remember(extendedSettings.phone) { mutableStateOf(extendedSettings.phone) }
    var whatsapp by remember(extendedSettings.whatsapp) { mutableStateOf(extendedSettings.whatsapp) }
    var email by remember(extendedSettings.email) { mutableStateOf(extendedSettings.email) }
    var address by remember(extendedSettings.address) { mutableStateOf(extendedSettings.address) }
    var hours by remember(extendedSettings.hours) { mutableStateOf(extendedSettings.hours) }
    var storeOnline by remember(extendedSettings.storeOnline) { mutableStateOf(extendedSettings.storeOnline) }
    var announcementText by remember(extendedSettings.announcementText) { mutableStateOf(extendedSettings.announcementText) }

    var standardFeeStr by remember(extendedSettings.standardFee) { mutableStateOf(extendedSettings.standardFee.roundToInt().toString()) }
    var expressFeeStr by remember(extendedSettings.expressFee) { mutableStateOf(extendedSettings.expressFee.roundToInt().toString()) }
    var freeThresholdStr by remember(extendedSettings.freeThreshold) { mutableStateOf(extendedSettings.freeThreshold.roundToInt().toString()) }
    var oneHourEnabled by remember(extendedSettings.oneHourEnabled) { mutableStateOf(extendedSettings.oneHourEnabled) }

    var shopInstallEnabled by remember(extendedSettings.shopInstallEnabled) { mutableStateOf(extendedSettings.shopInstallEnabled) }
    var shopInstallFeeStr by remember(extendedSettings.shopInstallCharge) { mutableStateOf(extendedSettings.shopInstallCharge.roundToInt().toString()) }
    var homeInstallEnabled by remember(extendedSettings.homeInstallEnabled) { mutableStateOf(extendedSettings.homeInstallEnabled) }
    var homeInstallFeeStr by remember(extendedSettings.homeInstallCharge) { mutableStateOf(extendedSettings.homeInstallCharge.roundToInt().toString()) }
    var deliveryPickupEnabled by remember(extendedSettings.deliveryPickupInstallEnabled) { mutableStateOf(extendedSettings.deliveryPickupInstallEnabled) }
    var deliveryPickupFeeStr by remember(extendedSettings.deliveryPickupInstallCharge) { mutableStateOf(extendedSettings.deliveryPickupInstallCharge.roundToInt().toString()) }

    var allowedPincodes by remember(extendedSettings.allowedPincodes) { mutableStateOf(extendedSettings.allowedPincodes) }
    var newPincodeInput by remember { mutableStateOf("") }
    var timeSlots by remember(extendedSettings.timeSlots) { mutableStateOf(extendedSettings.timeSlots) }
    var newSlotInput by remember { mutableStateOf("") }
    var dailyCapStr by remember(extendedSettings.dailyHomeVisitLimit) { mutableStateOf(extendedSettings.dailyHomeVisitLimit.toString()) }
    var demoVideoUrl by remember(extendedSettings.demoVideoUrl) { mutableStateOf(extendedSettings.demoVideoUrl) }
    var alertsSoundEnabled by remember(extendedSettings.alertsSoundEnabled) { mutableStateOf(extendedSettings.alertsSoundEnabled) }
    var staffPinInput by remember(extendedSettings.staffPin) { mutableStateOf(extendedSettings.staffPin) }

    var newPinInput by remember { mutableStateOf("") }
    var recoveryInput by remember(adminRecoveryCode) { mutableStateOf(adminRecoveryCode) }
    var pinErr by remember { mutableStateOf<String?>(null) }

    fun saveAllExtended() {
        onSaveExtendedSettings(
            extendedSettings.copy(
                shopName = shopName.trim().ifBlank { extendedSettings.shopName },
                phone = phone.trim(),
                whatsapp = whatsapp.trim(),
                email = email.trim(),
                address = address.trim(),
                hours = hours.trim(),
                storeOnline = storeOnline,
                standardFee = (standardFeeStr.toDoubleOrNull() ?: extendedSettings.standardFee).coerceAtLeast(0.0),
                expressFee = (expressFeeStr.toDoubleOrNull() ?: extendedSettings.expressFee).coerceAtLeast(0.0),
                freeThreshold = (freeThresholdStr.toDoubleOrNull() ?: extendedSettings.freeThreshold).coerceAtLeast(0.0),
                oneHourEnabled = oneHourEnabled,
                announcementText = announcementText.trim(),
                shopInstallEnabled = shopInstallEnabled,
                shopInstallCharge = (shopInstallFeeStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                homeInstallEnabled = homeInstallEnabled,
                homeInstallCharge = (homeInstallFeeStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                deliveryPickupInstallEnabled = deliveryPickupEnabled,
                deliveryPickupInstallCharge = (deliveryPickupFeeStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                allowedPincodes = allowedPincodes,
                timeSlots = timeSlots.ifEmpty { StoreExtendedSettings().timeSlots },
                dailyHomeVisitLimit = (dailyCapStr.toIntOrNull() ?: 5).coerceAtLeast(1),
                demoVideoUrl = demoVideoUrl.trim(),
                alertsSoundEnabled = alertsSoundEnabled,
                staffPin = staffPinInput.trim()
            )
        )
        onNotify("All store & installation settings saved")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_settings_tab"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 14.dp)
    ) {
        // Quick Access Tools (Reviews Moderation, Screen Guard / Pouches, GitHub Code Export, JSON Backup)
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Store Tools & Moderation", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onOpenReviewsModal, modifier = Modifier.heightIn(min = 42.dp)) {
                                Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reviews ($reviewsCount)", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = onOpenGlassOffersModal, modifier = Modifier.heightIn(min = 42.dp)) {
                                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Glass & Pouches", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = onOpenExportCode, modifier = Modifier.heightIn(min = 42.dp)) {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GitHub Code Export", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val json = StoreLogicHelper.buildFullBackupJson(
                                        products = allProducts,
                                        orders = allOrders,
                                        repairs = allRepairs,
                                        categories = categories,
                                        brands = brands,
                                        models = models,
                                        banners = banners,
                                        coupons = coupons,
                                        settings = extendedSettings
                                    )
                                    ExportShareHelper.shareTextFile(context, "icase_full_backup.json", "application/json", json, "iCASE Full JSON Backup")
                                    onNotify("Full JSON backup ready to share")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                                modifier = Modifier.heightIn(min = 42.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export JSON Backup", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Store Info & Announcement
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                    Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Store Info & Announcement", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(if (storeOnline) "Store Online" else "Store Paused", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = if (storeOnline) iCaseGreen else iCaseRed)
                            Switch(checked = storeOnline, onCheckedChange = { storeOnline = it })
                        }
                        OutlinedTextField(value = announcementText, onValueChange = { announcementText = it }, label = { Text("Home Announcement Strip (blank = hidden)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Store Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Store Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // Delivery & Installation Config
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                    Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Delivery & Installation Settings", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = standardFeeStr, onValueChange = { standardFeeStr = it }, label = { Text("Standard ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = expressFeeStr, onValueChange = { expressFeeStr = it }, label = { Text("1-Hour ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = freeThresholdStr, onValueChange = { freeThresholdStr = it }, label = { Text("Free Min ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Enable 1-Hour Express Delivery", fontSize = spec.sp(13), fontWeight = FontWeight.SemiBold)
                            Switch(checked = oneHourEnabled, onCheckedChange = { oneHourEnabled = it })
                        }

                        HorizontalDivider()

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(checked = shopInstallEnabled, onCheckedChange = { shopInstallEnabled = it })
                            Text("Shop Installation", modifier = Modifier.weight(1f), fontSize = spec.sp(12.5f))
                            OutlinedTextField(value = shopInstallFeeStr, onValueChange = { shopInstallFeeStr = it }, label = { Text("Fee ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.width(100.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(checked = homeInstallEnabled, onCheckedChange = { homeInstallEnabled = it })
                            Text("Home Installation", modifier = Modifier.weight(1f), fontSize = spec.sp(12.5f))
                            OutlinedTextField(value = homeInstallFeeStr, onValueChange = { homeInstallFeeStr = it }, label = { Text("Fee ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.width(100.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(checked = deliveryPickupEnabled, onCheckedChange = { deliveryPickupEnabled = it })
                            Text("Delivery / Pickup", modifier = Modifier.weight(1f), fontSize = spec.sp(12.5f))
                            OutlinedTextField(value = deliveryPickupFeeStr, onValueChange = { deliveryPickupFeeStr = it }, label = { Text("Fee ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.width(100.dp))
                        }

                        OutlinedTextField(value = dailyCapStr, onValueChange = { dailyCapStr = it }, label = { Text("Daily Home Visit Cap") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = demoVideoUrl, onValueChange = { demoVideoUrl = it }, label = { Text("Screen Guard Demo Video URL (blank = hidden)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                        // Allowed Pincodes
                        Text("Allowed Pincodes / Areas", fontSize = spec.sp(12.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            allowedPincodes.forEach { pin ->
                                FilterChip(
                                    selected = true,
                                    onClick = { allowedPincodes = allowedPincodes.filterNot { it == pin } },
                                    label = { Text(pin, fontSize = spec.sp(11)) },
                                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = newPincodeInput, onValueChange = { newPincodeInput = it }, label = { Text("Add Pincode / Area") }, singleLine = true, modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    val clean = newPincodeInput.trim()
                                    if (clean.isNotBlank() && !allowedPincodes.contains(clean)) {
                                        allowedPincodes = allowedPincodes + clean
                                        newPincodeInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy)
                            ) { Text("Add") }
                        }

                        // Time Slots
                        Text("Installation Time Slots", fontSize = spec.sp(12.5f), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            timeSlots.forEach { slot ->
                                FilterChip(
                                    selected = true,
                                    onClick = { timeSlots = timeSlots.filterNot { it == slot } },
                                    label = { Text(slot, fontSize = spec.sp(11)) },
                                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = newSlotInput, onValueChange = { newSlotInput = it }, label = { Text("Add Slot (e.g., 6 PM - 9 PM)") }, singleLine = true, modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    val clean = newSlotInput.trim()
                                    if (clean.isNotBlank() && !timeSlots.contains(clean)) {
                                        timeSlots = timeSlots + clean
                                        newSlotInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy)
                            ) { Text("Add") }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Play Sound on New Order / Repair", fontSize = spec.sp(13), fontWeight = FontWeight.SemiBold)
                            Switch(checked = alertsSoundEnabled, onCheckedChange = { alertsSoundEnabled = it })
                        }

                        OutlinedTextField(
                            value = staffPinInput,
                            onValueChange = { staffPinInput = it },
                            label = { Text("Staff PIN (Orders & Repairs only, blank = off)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { saveAllExtended() },
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Save Store & Installation Settings", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Security Credentials (Admin PIN & Recovery Code)
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                    Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Admin Password / PIN & Recovery Code", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        OutlinedTextField(value = newPinInput, onValueChange = { newPinInput = it; pinErr = null }, label = { Text("New Admin PIN (blank = unchanged)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = recoveryInput, onValueChange = { recoveryInput = it; pinErr = null }, label = { Text("Master Recovery Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (pinErr != null) Text(pinErr!!, color = iCaseRed, fontSize = spec.sp(12))
                        Button(
                            onClick = {
                                val p = newPinInput.trim()
                                val r = recoveryInput.trim()
                                if (p.isNotEmpty() && p.length < 4) {
                                    pinErr = "Admin PIN must be at least 4 characters."
                                    return@Button
                                }
                                if (r.isNotEmpty() && r.length < 4) {
                                    pinErr = "Recovery code must be at least 4 characters."
                                    return@Button
                                }
                                onSaveSecurityCredentials(p, r)
                                newPinInput = ""
                                onNotify("Admin credentials updated")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                        ) { Text("Update Admin Security", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        // Popular Showcase Management
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        Text("Popular Showcase (${popularProducts.size} active)", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        Spacer(modifier = Modifier.height(8.dp))
                        allProducts.take(20).forEach { prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onUpdatePopular(prod, !prod.isPopular, prod.popularityRank) }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = prod.isPopular, onCheckedChange = { onUpdatePopular(prod, it, prod.popularityRank) }, colors = CheckboxDefaults.colors(checkedColor = iCaseBlue))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, fontSize = spec.sp(13), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                    Text("₹${prod.price.roundToInt()} • Rank #${prod.popularityRank}", fontSize = spec.sp(11), color = Color.Gray)
                                }
                                if (prod.isPopular) {
                                    IconButton(onClick = { onUpdatePopular(prod, true, (prod.popularityRank - 1).coerceAtLeast(1)) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease Rank", modifier = Modifier.size(16.dp))
                                    }
                                    Text("#${prod.popularityRank}", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onUpdatePopular(prod, true, prod.popularityRank + 1) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase Rank", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Activity Logs
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                    Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }
                        Text("Recent Activity Log (${adminLogs.size})", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        if (adminLogs.isEmpty()) {
                            Text("No admin actions logged yet.", fontSize = spec.sp(12), color = Color.Gray)
                        } else {
                            adminLogs.take(15).forEach { log ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${log.action} (${log.actor})", fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseNavy)
                                        if (log.detail.isNotBlank()) Text(log.detail, fontSize = spec.sp(11), color = Color(0xFF475569))
                                    }
                                    Text(fmt.format(Date(log.createdAt)), fontSize = spec.sp(10.5f), color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}
