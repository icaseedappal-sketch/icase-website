package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.data.RepairBookingEntity
import com.example.data.StoreLogicHelper
import com.example.ui.AppViewModel
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class AdminPortalTab(val label: String, val tag: String) {
    OVERVIEW("Overview", "admin_tab_overview"),
    ORDERS("Orders", "admin_tab_orders"),
    REPAIRS("Repairs", "admin_tab_repairs"),
    PRODUCTS("Products", "admin_tab_products"),
    CATEGORIES("Categories", "admin_tab_categories"),
    PHONES("Phones", "admin_tab_phones"),
    BANNERS("Banners", "admin_tab_banners"),
    COUPONS("Coupons", "admin_tab_coupons"),
    CUSTOMERS("Customers", "admin_tab_customers"),
    REPORTS("Reports", "admin_tab_reports"),
    SETTINGS("Settings", "admin_tab_settings")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AppViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isStaffMode by viewModel.isStaffMode.collectAsState()
    val latestAdminAlert by viewModel.latestAdminAlert.collectAsState()
    val unreadOrdersCount by viewModel.unreadAdminOrdersCount.collectAsState()
    val unreadRepairsCount by viewModel.unreadAdminRepairsCount.collectAsState()

    val allOrders by viewModel.allOrders.collectAsState()
    val allRepairs by viewModel.allRepairs.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val popularProducts by viewModel.popularProducts.collectAsState()
    val adminAllReviews by viewModel.adminAllReviews.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val phoneBrands by viewModel.phoneBrands.collectAsState()
    val phoneModels by viewModel.phoneModels.collectAsState()
    val phoneRequests by viewModel.phoneRequests.collectAsState()
    val homeBanners by viewModel.homeBanners.collectAsState()
    val adminCoupons by viewModel.adminCoupons.collectAsState()
    val adminLogs by viewModel.adminLogs.collectAsState()
    val extendedSettings by viewModel.extendedSettings.collectAsState()

    val ordersCount by viewModel.ordersCount.collectAsState()
    val pendingOrdersCount by viewModel.pendingOrdersCount.collectAsState()
    val repairsCount by viewModel.repairsCount.collectAsState()
    val pendingRepairsCount by viewModel.pendingRepairsCount.collectAsState()

    val isOneHourGloballyEnabled by viewModel.isOneHourDeliveryGloballyEnabled.collectAsState()
    val standardDeliveryFee by viewModel.standardDeliveryFee.collectAsState()
    val expressDeliveryFee by viewModel.expressDeliveryFee.collectAsState()
    val freeDeliveryThreshold by viewModel.freeDeliveryThreshold.collectAsState()

    val isStoreOnline by viewModel.isStoreOnline.collectAsState()
    val storeName by viewModel.storeName.collectAsState()
    val storePhone by viewModel.storePhone.collectAsState()
    val storeAddress by viewModel.storeAddress.collectAsState()
    val adminRecoveryCode by viewModel.adminRecoveryCode.collectAsState()
    val screenGuardConfig by viewModel.screenGuardConfig.collectAsState()

    val visibleTabs = remember(isStaffMode) {
        if (isStaffMode) listOf(AdminPortalTab.ORDERS, AdminPortalTab.REPAIRS)
        else AdminPortalTab.entries
    }
    var selectedTabIndex by remember(isStaffMode) { mutableIntStateOf(0) }
    val activeTab = visibleTabs.getOrElse(selectedTabIndex) { visibleTabs.first() }

    // Secondary overlay tools preserved from original Admin Portal
    var overlaySubView by remember { mutableStateOf<String?>(null) } // "REVIEWS" | "GLASS_OFFERS"

    // Dialog States
    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var productToDelete by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var orderToUpdate by remember { mutableStateOf<OrderEntity?>(null) }
    var orderToDelete by remember { mutableStateOf<OrderEntity?>(null) }
    var repairToUpdate by remember { mutableStateOf<RepairBookingEntity?>(null) }
    var repairToReschedule by remember { mutableStateOf<RepairBookingEntity?>(null) }
    var repairToDelete by remember { mutableStateOf<RepairBookingEntity?>(null) }
    var showExportCodeDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (overlaySubView != null) {
            overlaySubView = null
        } else {
            onLogout()
        }
    }

    // Play live alert chime when new order or repair arrives in real time
    LaunchedEffect(latestAdminAlert?.id) {
        if (latestAdminAlert != null && extendedSettings.alertsSoundEnabled) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(activeTab) {
        viewModel.recordAdminActivity()
        if (activeTab == AdminPortalTab.ORDERS) viewModel.clearUnreadAdminOrders()
        if (activeTab == AdminPortalTab.REPAIRS) viewModel.clearUnreadAdminRepairs()
    }

    fun selectTab(tab: AdminPortalTab) {
        overlaySubView = null
        val idx = visibleTabs.indexOf(tab)
        if (idx >= 0) selectedTabIndex = idx
        viewModel.recordAdminActivity()
    }

    fun notify(msg: String) {
        viewModel.recordAdminActivity()
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("admin_dashboard_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
        ) {
            // Admin Top Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = iCaseNavy,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(horizontal = spec.horizontalPadding, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (overlaySubView != null) {
                            IconButton(onClick = { overlaySubView = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(iCaseOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = when (overlaySubView) {
                                        "REVIEWS" -> "Reviews Moderation"
                                        "GLASS_OFFERS" -> "Screen Guard & Pouches"
                                        else -> "iCASE Admin Portal"
                                    },
                                    fontSize = spec.sp(17),
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isStaffMode) iCaseBlue else iCaseGreen)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isStaffMode) "STAFF MODE" else "FULL CONTROL",
                                        fontSize = spec.sp(9),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Text(
                                text = if (isStaffMode) "Orders & Repairs Fulfillment Only" else "Real-Time Cloud Firestore Sync Enabled",
                                fontSize = spec.sp(11),
                                color = Color(0xFFBAC7D5),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("admin_logout_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exit", color = Color.White, fontSize = spec.sp(12), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            // Dismissible Live Alert Banner
            AnimatedVisibility(visible = latestAdminAlert != null) {
                latestAdminAlert?.let { alert ->
                    Surface(
                        color = iCaseOrange.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, iCaseOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = iCaseOrange, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alert.title, fontSize = spec.sp(12.5f), fontWeight = FontWeight.Bold, color = iCaseNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (alert.subtitle.isNotBlank()) {
                                    Text(alert.subtitle, fontSize = spec.sp(11), color = Color(0xFF475569), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            TextButton(
                                onClick = {
                                    if (alert.type == "REPAIR") selectTab(AdminPortalTab.REPAIRS)
                                    else selectTab(AdminPortalTab.ORDERS)
                                    viewModel.dismissLatestAdminAlert()
                                }
                            ) {
                                Text("View", fontWeight = FontWeight.Bold, color = iCaseOrange, fontSize = spec.sp(12))
                            }
                            IconButton(onClick = { viewModel.dismissLatestAdminAlert() }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF475569), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            if (overlaySubView == "REVIEWS") {
                AdminReviewsTab(
                    reviews = adminAllReviews,
                    onApproveToggle = { review, approved ->
                        viewModel.setProductReviewApproved(review.id, approved)
                        notify(if (approved) "Approved review for public view" else "Review hidden from public")
                    },
                    onEditReview = { review, title, customerName, rating, comment, isApproved ->
                        viewModel.updateReview(review.id, title, customerName, rating, comment, isApproved)
                        notify("Review updated & synced to Cloud Firestore")
                    },
                    onReply = { review, reply ->
                        viewModel.replyToReview(review.id, reply)
                        notify("Reply saved for ${review.customerName}")
                    },
                    onDelete = { review ->
                        viewModel.deleteReview(review.id)
                        notify("Deleted review from ${review.customerName}")
                    },
                    onAddManual = { refId, reviewType, targetTitle, customerName, rating, comment, isApproved ->
                        viewModel.addManualVerifiedReview(refId, reviewType, targetTitle, customerName, rating, comment, isApproved) {
                            notify(if (reviewType == "SERVICE") "Added private service feedback" else "Added verified product review")
                        }
                    }
                )
            } else if (overlaySubView == "GLASS_OFFERS") {
                AdminGlassOffersTab(
                    config = screenGuardConfig,
                    onSaveConfig = { updatedCfg, msg ->
                        viewModel.saveScreenGuardConfig(updatedCfg)
                        notify(msg)
                    },
                    onOpenExportCode = { showExportCodeDialog = true }
                )
            } else {
                // Scrollable 11-Tab Bar (or 2-Tab Bar in Staff Mode)
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex.coerceIn(0, visibleTabs.lastIndex),
                    containerColor = Color.White,
                    contentColor = iCaseNavy,
                    edgePadding = spec.horizontalPadding,
                    indicator = { tabPositions ->
                        val safeIdx = selectedTabIndex.coerceIn(0, tabPositions.lastIndex)
                        TabRowDefaults.Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[safeIdx]),
                            color = iCaseOrange
                        )
                    }
                ) {
                    visibleTabs.forEachIndexed { idx, tab ->
                        val badgeCount = when (tab) {
                            AdminPortalTab.ORDERS -> unreadOrdersCount
                            AdminPortalTab.REPAIRS -> unreadRepairsCount
                            else -> 0
                        }
                        val tabTitle = when (tab) {
                            AdminPortalTab.ORDERS -> "Orders (${allOrders.size})"
                            AdminPortalTab.REPAIRS -> "Repairs (${allRepairs.size})"
                            AdminPortalTab.PRODUCTS -> "Products (${allProducts.size})"
                            AdminPortalTab.PHONES -> if (phoneRequests.isNotEmpty()) "Phones (${phoneRequests.size})" else "Phones"
                            else -> tab.label
                        }
                        Tab(
                            selected = selectedTabIndex == idx,
                            onClick = { selectTab(tab) },
                            modifier = Modifier.testTag(tab.tag),
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(tabTitle, fontSize = spec.sp(13), fontWeight = FontWeight.Bold)
                                    if (badgeCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(iCaseRed)
                                                .padding(horizontal = 6.dp, vertical = 1.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (badgeCount > 99) "99+" else "$badgeCount",
                                                color = Color.White,
                                                fontSize = spec.sp(10),
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                when (activeTab) {
                    AdminPortalTab.OVERVIEW -> AdminOverviewTab(
                        ordersCount = ordersCount,
                        pendingOrdersCount = pendingOrdersCount,
                        repairsCount = repairsCount,
                        pendingRepairsCount = pendingRepairsCount,
                        totalRevenue = allOrders.filterNot { it.status.equals(StoreLogicHelper.ORDER_STATUS_CANCELLED, true) }.sumOf { it.totalAmount },
                        productsCount = allProducts.size,
                        inStockProductsCount = allProducts.count { it.inStock && it.stockCount > 0 },
                        lowOrOutStockCount = allProducts.count { !it.inStock || it.stockCount <= 5 },
                        phoneRequestsCount = phoneRequests.size,
                        pendingReviewsCount = adminAllReviews.count { it.reviewType == "PRODUCT" && !it.isApproved },
                        isOneHourEnabled = isOneHourGloballyEnabled,
                        isStoreOnline = isStoreOnline,
                        standardDeliveryFee = standardDeliveryFee,
                        expressDeliveryFee = expressDeliveryFee,
                        freeDeliveryThreshold = freeDeliveryThreshold,
                        onToggleOneHour = {
                            viewModel.toggleOneHourDelivery(it)
                            notify(if (it) "1-Hour Express Delivery enabled" else "1-Hour Express Delivery paused")
                        },
                        onToggleStoreOnline = {
                            viewModel.toggleStoreOnline(it)
                            notify(if (it) "Store is now Online" else "Store orders paused")
                        },
                        onNavigateToOrders = { selectTab(AdminPortalTab.ORDERS) },
                        onNavigateToRepairs = { selectTab(AdminPortalTab.REPAIRS) },
                        onNavigateToProducts = { selectTab(AdminPortalTab.PRODUCTS) },
                        onNavigateToPhones = { selectTab(AdminPortalTab.PHONES) },
                        onNavigateToSettings = { selectTab(AdminPortalTab.SETTINGS) },
                        onOpenReviews = { overlaySubView = "REVIEWS" }
                    )

                    AdminPortalTab.ORDERS -> AdminOrdersTab(
                        orders = allOrders,
                        shopName = storeName,
                        shopAddress = storeAddress,
                        shopPhone = storePhone,
                        onUpdateStatus = { orderToUpdate = it },
                        onCancelWithReason = { ord, reason ->
                            viewModel.cancelOrderWithReason(ord.id, reason)
                            notify("Order ${ord.id} cancelled")
                        },
                        onWhatsAppOrder = { viewModel.sendWhatsAppOrderNotification(it) },
                        onDeleteOrder = { orderToDelete = it }
                    )

                    AdminPortalTab.REPAIRS -> AdminRepairsTab(
                        repairs = allRepairs,
                        onUpdateStatus = { repairToUpdate = it },
                        onReschedule = { repairToReschedule = it },
                        onWhatsAppRepair = { viewModel.sendWhatsAppRepairNotification(it) },
                        onDeleteRepair = { repairToDelete = it }
                    )

                    AdminPortalTab.PRODUCTS -> AdminProductsTab(
                        products = allProducts,
                        categories = categories,
                        onEdit = { productToEdit = it },
                        onDuplicate = { prod ->
                            val copy = prod.copy(
                                id = "prod_${System.currentTimeMillis()}",
                                name = "${prod.name} (Copy)"
                            )
                            viewModel.addProduct(copy)
                            notify("Duplicated ${prod.name}")
                        },
                        onDelete = { productToDelete = it },
                        onOpenExportCode = { showExportCodeDialog = true }
                    )

                    AdminPortalTab.CATEGORIES -> AdminCategoriesTab(
                        categories = categories,
                        products = allProducts,
                        onSaveCategory = { viewModel.saveCategory(it) },
                        onDeleteCategory = { viewModel.deleteCategory(it) },
                        onNotify = { notify(it) }
                    )

                    AdminPortalTab.PHONES -> AdminPhonesTab(
                        brands = phoneBrands,
                        models = phoneModels,
                        requests = phoneRequests,
                        onSaveBrand = { viewModel.savePhoneBrand(it) },
                        onDeleteBrand = { viewModel.deletePhoneBrand(it) },
                        onSaveModel = { viewModel.savePhoneModel(it) },
                        onBulkAddModels = { b, lines, onDone -> viewModel.bulkAddPhoneModels(b, lines, onDone) },
                        onDeleteModel = { viewModel.deletePhoneModel(it) },
                        onApproveRequest = { req, b, m -> viewModel.approveModelRequest(req, b, m) },
                        onDismissRequest = { viewModel.dismissModelRequest(it) },
                        onNotify = { notify(it) }
                    )

                    AdminPortalTab.BANNERS -> AdminBannersTab(
                        banners = homeBanners,
                        categories = categories,
                        products = allProducts,
                        onSaveBanner = { viewModel.saveBanner(it) },
                        onDeleteBanner = { viewModel.deleteBanner(it) },
                        onNotify = { notify(it) }
                    )

                    AdminPortalTab.COUPONS -> AdminCouponsTab(
                        coupons = adminCoupons,
                        onSaveCoupon = { viewModel.saveCoupon(it) },
                        onDeleteCoupon = { viewModel.deleteCoupon(it) },
                        onNotify = { notify(it) }
                    )

                    AdminPortalTab.CUSTOMERS -> AdminCustomersTab(
                        orders = allOrders,
                        repairs = allRepairs
                    )

                    AdminPortalTab.REPORTS -> AdminReportsTab(
                        orders = allOrders,
                        products = allProducts,
                        onNotify = { notify(it) }
                    )

                    AdminPortalTab.SETTINGS -> AdminExtendedSettingsTab(
                        extendedSettings = extendedSettings,
                        popularProducts = popularProducts,
                        allProducts = allProducts,
                        allOrders = allOrders,
                        allRepairs = allRepairs,
                        categories = categories,
                        brands = phoneBrands,
                        models = phoneModels,
                        banners = homeBanners,
                        coupons = adminCoupons,
                        adminLogs = adminLogs,
                        adminRecoveryCode = adminRecoveryCode,
                        reviewsCount = adminAllReviews.size,
                        onSaveExtendedSettings = { viewModel.saveExtendedSettings(it) },
                        onUpdatePopular = { prod, isPop, rank -> viewModel.setProductPopular(prod.id, isPop, rank) },
                        onSaveSecurityCredentials = { newPin, newRec -> viewModel.updateAdminCredentials(newPin, newRec) },
                        onOpenReviewsModal = { overlaySubView = "REVIEWS" },
                        onOpenGlassOffersModal = { overlaySubView = "GLASS_OFFERS" },
                        onOpenExportCode = { showExportCodeDialog = true },
                        onNotify = { notify(it) }
                    )
                }
            }
        }

        // Add Product FAB on Products Tab
        if (overlaySubView == null && activeTab == AdminPortalTab.PRODUCTS) {
            FloatingActionButton(
                onClick = { showAddProductDialog = true },
                containerColor = iCaseOrange,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(24.dp)
                    .testTag("admin_add_product_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Product")
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(16.dp)
        )
    }

    // Product Add/Edit Dialog
    if (showAddProductDialog || productToEdit != null) {
        val initial = productToEdit
        AddEditProductDialog(
            product = initial,
            categories = categories,
            phoneModels = phoneModels,
            onDismiss = {
                showAddProductDialog = false
                productToEdit = null
            },
            onSave = { product ->
                if (initial != null) {
                    viewModel.updateProduct(product)
                    notify("Updated ${product.name}")
                } else {
                    viewModel.addProduct(product)
                    notify("Added ${product.name} to catalog")
                }
                showAddProductDialog = false
                productToEdit = null
            }
        )
    }

    // Product Delete Confirmation Dialog
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete Product?", fontWeight = FontWeight.Bold, color = iCaseNavy) },
            text = { Text("Remove \"${productToDelete!!.name}\" from the catalog and Cloud Firestore?") },
            confirmButton = {
                Button(
                    onClick = {
                        val name = productToDelete!!.name
                        viewModel.deleteProduct(productToDelete!!.id)
                        productToDelete = null
                        notify("Deleted $name")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { productToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Order Status Update Dialog
    if (orderToUpdate != null) {
        UpdateOrderStatusDialog(
            order = orderToUpdate!!,
            onDismiss = { orderToUpdate = null },
            onUpdate = { newStatus, notes ->
                val oid = orderToUpdate!!.id
                viewModel.updateOrderStatus(oid, newStatus, notes)
                orderToUpdate = null
                notify("Order $oid updated to $newStatus")
            }
        )
    }

    // Order Delete Confirmation Dialog
    if (orderToDelete != null) {
        AlertDialog(
            onDismissRequest = { orderToDelete = null },
            title = { Text("Delete Order?", fontWeight = FontWeight.Bold, color = iCaseNavy) },
            text = { Text("Permanently remove order ${orderToDelete!!.id} (${orderToDelete!!.customerName})?") },
            confirmButton = {
                Button(
                    onClick = {
                        val oid = orderToDelete!!.id
                        viewModel.deleteOrder(oid)
                        orderToDelete = null
                        notify("Deleted order $oid")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseRed)
                ) {
                    Text("Delete Order")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { orderToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Repair Status + Price Quote Update Dialog
    if (repairToUpdate != null) {
        UpdateRepairStatusDialog(
            repair = repairToUpdate!!,
            onDismiss = { repairToUpdate = null },
            onUpdate = { newStatus, notes ->
                val rid = repairToUpdate!!.id
                viewModel.updateRepairStatus(rid, newStatus, notes)
                repairToUpdate = null
                notify("Repair $rid updated to $newStatus")
            },
            onUpdateDetails = { newStatus, notes, quotedPrice, estimatedDate ->
                val rid = repairToUpdate!!.id
                viewModel.updateRepairDetails(rid, newStatus, notes, quotedPrice, estimatedDate)
                repairToUpdate = null
                notify("Repair $rid updated to $newStatus")
            }
        )
    }

    // Repair Reschedule Dialog
    if (repairToReschedule != null) {
        RescheduleRepairDialog(
            repair = repairToReschedule!!,
            onDismiss = { repairToReschedule = null },
            onSave = { newDate, newSlot, notes ->
                val rid = repairToReschedule!!.id
                viewModel.rescheduleRepair(rid, newDate, newSlot, notes)
                repairToReschedule = null
                notify("Rescheduled pickup for $rid")
            }
        )
    }

    // Repair Delete Confirmation Dialog
    if (repairToDelete != null) {
        AlertDialog(
            onDismissRequest = { repairToDelete = null },
            title = { Text("Delete Repair Booking?", fontWeight = FontWeight.Bold, color = iCaseNavy) },
            text = { Text("Permanently remove repair booking ${repairToDelete!!.id}?") },
            confirmButton = {
                Button(
                    onClick = {
                        val rid = repairToDelete!!.id
                        viewModel.deleteRepair(rid)
                        repairToDelete = null
                        notify("Deleted repair $rid")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iCaseRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { repairToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showExportCodeDialog) {
        val exportText = remember(allProducts, screenGuardConfig, storeName, storePhone, storeAddress, isStoreOnline, isOneHourGloballyEnabled, standardDeliveryFee, expressDeliveryFee, freeDeliveryThreshold) {
            viewModel.buildDefaultCodeExport()
        }
        ExportDefaultCodeDialog(
            exportCode = exportText,
            onDismiss = { showExportCodeDialog = false },
            onCopied = { notify("Default code copied to clipboard!") }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOverviewTab(
    ordersCount: Int,
    pendingOrdersCount: Int,
    repairsCount: Int,
    pendingRepairsCount: Int,
    totalRevenue: Double,
    productsCount: Int,
    inStockProductsCount: Int,
    lowOrOutStockCount: Int,
    phoneRequestsCount: Int,
    pendingReviewsCount: Int,
    isOneHourEnabled: Boolean,
    isStoreOnline: Boolean,
    standardDeliveryFee: Double,
    expressDeliveryFee: Double,
    freeDeliveryThreshold: Double,
    onToggleOneHour: (Boolean) -> Unit,
    onToggleStoreOnline: (Boolean) -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToRepairs: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToPhones: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenReviews: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val needsAttentionTotal = pendingOrdersCount + pendingRepairsCount + phoneRequestsCount + lowOrOutStockCount + pendingReviewsCount

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 16.dp)
    ) {
        // Needs Attention Card
        if (needsAttentionTotal > 0) {
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                        border = BorderStroke(1.dp, iCaseOrange.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(spec.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = iCaseOrange, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Needs Attention", fontSize = spec.sp(15), fontWeight = FontWeight.Black, color = iCaseNavy)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (pendingOrdersCount > 0) {
                                    OutlinedButton(onClick = onNavigateToOrders, modifier = Modifier.heightIn(min = 38.dp)) {
                                        Text("$pendingOrdersCount Active Order(s)", fontSize = spec.sp(11.5f), color = iCaseNavy, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (pendingRepairsCount > 0) {
                                    OutlinedButton(onClick = onNavigateToRepairs, modifier = Modifier.heightIn(min = 38.dp)) {
                                        Text("$pendingRepairsCount Open Repair(s)", fontSize = spec.sp(11.5f), color = iCaseRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (lowOrOutStockCount > 0) {
                                    OutlinedButton(onClick = onNavigateToProducts, modifier = Modifier.heightIn(min = 38.dp)) {
                                        Text("$lowOrOutStockCount Low/Sold Out", fontSize = spec.sp(11.5f), color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (phoneRequestsCount > 0) {
                                    OutlinedButton(onClick = onNavigateToPhones, modifier = Modifier.heightIn(min = 38.dp)) {
                                        Text("$phoneRequestsCount Phone Request(s)", fontSize = spec.sp(11.5f), color = iCaseBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (pendingReviewsCount > 0) {
                                    OutlinedButton(onClick = onOpenReviews, modifier = Modifier.heightIn(min = 38.dp)) {
                                        Text("$pendingReviewsCount Pending Review(s)", fontSize = spec.sp(11.5f), color = iCaseNavy, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isStoreOnline) Color(0xFFE8FDF2) else Color(0xFFFEE2E2)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = if (isStoreOnline) iCaseGreen else iCaseRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Store Operational Status",
                                    fontSize = spec.sp(15),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isStoreOnline)
                                    "ONLINE: Accepting customer checkout orders."
                                else
                                    "PAUSED: Customer checkout is disabled.",
                                fontSize = spec.sp(12),
                                color = if (isStoreOnline) Color(0xFF166534) else Color(0xFF991B1B)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = isStoreOnline,
                            onCheckedChange = onToggleStoreOnline,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = iCaseGreen
                            ),
                            modifier = Modifier.testTag("admin_toggle_store_online")
                        )
                    }
                }
            }
        }

        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOneHourEnabled) iCaseRedLight else Color(0xFFF1F5F9)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ElectricBolt,
                                    contentDescription = null,
                                    tint = if (isOneHourEnabled) iCaseRed else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "1-Hour Express Delivery Switch",
                                    fontSize = spec.sp(15),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isOneHourEnabled)
                                    "ACTIVE: Eligible customers can select 1-Hour local delivery."
                                else
                                    "PAUSED: 1-Hour delivery is hidden in Checkout.",
                                fontSize = spec.sp(12),
                                color = if (isOneHourEnabled) Color(0xFF991B1B) else Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = isOneHourEnabled,
                            onCheckedChange = onToggleOneHour,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = iCaseRed
                            ),
                            modifier = Modifier.testTag("admin_toggle_one_hour")
                        )
                    }
                }
            }
        }

        // KPI Stat Cards
        item {
            data class AdminStatItem(
                val label: String,
                val value: String,
                val valueColor: Color,
                val subtext: String,
                val subColor: Color,
                val onClick: () -> Unit
            )
            val statItems = listOf(
                AdminStatItem("Total Orders", "$ordersCount", iCaseNavy, "$pendingOrdersCount Active", iCaseBlue, onNavigateToOrders),
                AdminStatItem("Repair Bookings", "$repairsCount", iCaseRed, "$pendingRepairsCount In Progress", iCaseRed, onNavigateToRepairs),
                AdminStatItem("Order Revenue", "₹${totalRevenue.roundToInt()}", iCaseGreen, "Excl. Cancelled", Color.Gray, onNavigateToOrders),
                AdminStatItem("Catalog Products", "$productsCount", iCaseBlue, "$inStockProductsCount In Stock", iCaseGreen, onNavigateToProducts)
            )

            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    statItems.chunked(spec.adminStatColumns).forEach { rowStats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowStats.forEach { stat ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { stat.onClick() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                                        Text(stat.label, fontSize = spec.sp(12), color = Color.Gray, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(stat.value, fontSize = spec.sp(22), fontWeight = FontWeight.Black, color = stat.valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(stat.subtext, fontSize = spec.sp(12), color = stat.subColor, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            repeat(spec.adminStatColumns - rowStats.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Delivery Fee Snapshot Card
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(spec.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Active Delivery Charges", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseNavy, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Edit Fees & Settings →",
                                fontSize = spec.sp(12),
                                fontWeight = FontWeight.Bold,
                                color = iCaseBlue,
                                modifier = Modifier.clickable { onNavigateToSettings() }.padding(4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Standard Home Delivery:", fontSize = spec.sp(13), color = Color.Gray, modifier = Modifier.weight(1f))
                            Text("₹${standardDeliveryFee.roundToInt()}", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = iCaseNavy)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Express 1-Hour Delivery:", fontSize = spec.sp(13), color = Color.Gray, modifier = Modifier.weight(1f))
                            Text("₹${expressDeliveryFee.roundToInt()}", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = iCaseRed)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Free Delivery Threshold:", fontSize = spec.sp(13), color = Color.Gray, modifier = Modifier.weight(1f))
                            Text(
                                text = if (freeDeliveryThreshold > 0.0) "Orders ≥ ₹${freeDeliveryThreshold.roundToInt()}" else "Disabled",
                                fontSize = spec.sp(13),
                                fontWeight = FontWeight.Bold,
                                color = if (freeDeliveryThreshold > 0.0) iCaseGreen else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}
