package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.CartItem
import com.example.data.DeviceCompatibilityHelper
import com.example.data.GoogleAuthHelper
import com.example.data.OrderEntity
import com.example.data.SelectedPhone
import com.example.data.StoreLogicHelper
import com.example.ui.AppViewModel
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.NativeBottomSheetModal
import com.example.ui.components.PouchThumbImage
import com.example.ui.components.ProfileDetailsDialog
import com.example.ui.components.PulsingWhatsAppIcon
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseCharcoal
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseGreenLight
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeLight
import com.example.ui.theme.iCaseRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartAndCheckoutScreen(
    viewModel: AppViewModel,
    onTrackOrder: (String) -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val spec = LocalResponsiveSpec.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val cartItems by viewModel.cartItems.collectAsState()
    val customerProfile by viewModel.customerProfile.collectAsState()
    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val selectedPhone = remember(selectedPhoneBrand, selectedPhoneModel) {
        SelectedPhone(selectedPhoneBrand, selectedPhoneModel)
    }

    val isOneHourGloballyEnabled by viewModel.isOneHourDeliveryGloballyEnabled.collectAsState()
    val standardDeliveryFee by viewModel.standardDeliveryFee.collectAsState()
    val expressDeliveryFee by viewModel.expressDeliveryFee.collectAsState()
    val freeDeliveryThreshold by viewModel.freeDeliveryThreshold.collectAsState()
    val isStoreOnline by viewModel.isStoreOnline.collectAsState()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsState()
    val phoneBrands by viewModel.phoneBrands.collectAsState()
    val phoneModels by viewModel.phoneModels.collectAsState()
    val extendedSettings by viewModel.extendedSettings.collectAsState()
    val myOrders by viewModel.myOrders.collectAsState()

    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val appliedCouponDiscount by viewModel.appliedCouponDiscount.collectAsState()
    val couponErrorMessage by viewModel.couponErrorMessage.collectAsState()
    val isValidatingCoupon by viewModel.isValidatingCoupon.collectAsState()

    var isCheckoutStep by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showEditAddressDialog by remember { mutableStateOf(false) }
    var showPhonePickerSheet by remember { mutableStateOf(false) }

    var discountInput by remember { mutableStateOf("") }
    var checkoutValidationError by remember { mutableStateOf<String?>(null) }

    var customerName by remember(customerProfile) { mutableStateOf(customerProfile.name) }
    var customerPhone by remember(customerProfile) { mutableStateOf(customerProfile.phone) }
    var whatsappNumber by remember(customerProfile) { mutableStateOf(customerProfile.whatsapp) }
    var deliveryAddress by remember(customerProfile) { mutableStateOf(customerProfile.address) }

    val allItemsEligibleForOneHour = cartItems.isNotEmpty() && cartItems.all { it.product.isOneHourEligible }
    val canChooseOneHour = allItemsEligibleForOneHour && isOneHourGloballyEnabled && extendedSettings.oneHourEnabled

    val subtotal = cartItems.sumOf { it.product.price * it.quantity }
    LaunchedEffect(subtotal) {
        viewModel.recalculateAppliedCoupon(subtotal)
    }

    val needsInstallation = remember(cartItems) {
        StoreLogicHelper.cartRequiresInstallation(cartItems)
    }
    val availableInstallOptions = remember(extendedSettings) {
        buildList {
            if (extendedSettings.shopInstallEnabled) add("Shop Installation")
            if (extendedSettings.homeInstallEnabled) add("Home Installation")
            if (extendedSettings.deliveryPickupInstallEnabled) add("Delivery / Pickup")
        }.ifEmpty { listOf("Delivery / Pickup") }
    }
    var selectedInstallOption by remember { mutableStateOf("") }
    LaunchedEffect(needsInstallation, availableInstallOptions) {
        if (!needsInstallation) {
            selectedInstallOption = ""
        } else if (selectedInstallOption.isBlank() || !availableInstallOptions.contains(selectedInstallOption)) {
            selectedInstallOption = availableInstallOptions.firstOrNull() ?: "Shop Installation"
        }
    }

    val dayOptions = remember {
        val dayAfterLabel = SimpleDateFormat("EEE, dd MMM", Locale.US)
            .format(Date(System.currentTimeMillis() + 2L * 86_400_000L))
        listOf("Today", "Tomorrow", dayAfterLabel)
    }
    var selectedInstallDay by remember { mutableStateOf("Today") }
    val slotOptions = remember(extendedSettings.timeSlots) {
        extendedSettings.timeSlots.ifEmpty { listOf("10 AM - 1 PM", "2 PM - 5 PM", "5 PM - 8 PM") }
    }
    var selectedInstallSlot by remember(slotOptions) { mutableStateOf(slotOptions.first()) }
    LaunchedEffect(slotOptions) {
        if (!slotOptions.contains(selectedInstallSlot)) {
            selectedInstallSlot = slotOptions.first()
        }
    }

    val needsInstallSlot = needsInstallation &&
        (selectedInstallOption == "Shop Installation" || selectedInstallOption == "Home Installation")
    val isHomeInstall = needsInstallation && selectedInstallOption == "Home Installation"
    val isShopInstall = needsInstallation && selectedInstallOption == "Shop Installation"

    var selectedDeliveryType by remember { mutableStateOf("STANDARD") }
    LaunchedEffect(canChooseOneHour, isShopInstall) {
        if (isShopInstall && selectedDeliveryType == "STANDARD") {
            selectedDeliveryType = "SHOP_PICKUP"
        }
        if (!canChooseOneHour && selectedDeliveryType == "ONE_HOUR") {
            selectedDeliveryType = if (isShopInstall) "SHOP_PICKUP" else "STANDARD"
        }
    }

    val requiresDeliveryAddress = isHomeInstall || selectedDeliveryType != "SHOP_PICKUP"

    val homeVisitAllowedForDay = if (isHomeInstall) {
        StoreLogicHelper.canBookHomeInstall(myOrders, selectedInstallDay, extendedSettings.dailyHomeVisitLimit)
    } else true
    val homeAreaAllowed = if (isHomeInstall) {
        StoreLogicHelper.matchesAllowedArea(deliveryAddress, extendedSettings.allowedPincodes)
    } else true

    val appliedPromoCode = appliedCoupon?.code.orEmpty()
    val discountAmount = appliedCouponDiscount.coerceAtMost(subtotal).coerceAtLeast(0.0)
    val discountedSubtotal = (subtotal - discountAmount).coerceAtLeast(0.0)
    val installCharge = if (needsInstallation && selectedInstallOption.isNotBlank()) {
        StoreLogicHelper.calculateInstallationFee(selectedInstallOption, extendedSettings)
    } else 0.0
    val isFreeStandardQualified = freeDeliveryThreshold > 0.0 && subtotal >= freeDeliveryThreshold
    val deliveryFee = if (cartItems.isEmpty()) {
        0.0
    } else {
        StoreLogicHelper.calculateDeliveryFee(
            deliveryType = selectedDeliveryType,
            subtotal = subtotal,
            settings = extendedSettings.copy(
                standardFee = standardDeliveryFee,
                expressFee = expressDeliveryFee,
                freeThreshold = freeDeliveryThreshold
            )
        )
    }
    val cartOnlyTotal = if (cartItems.isEmpty()) 0.0 else discountedSubtotal
    val checkoutTotal = if (cartItems.isEmpty()) 0.0 else (discountedSubtotal + installCharge + deliveryFee).coerceAtLeast(0.0)

    var selectedPaymentMethod by remember { mutableStateOf("Cash on Delivery") }
    LaunchedEffect(selectedDeliveryType) {
        if (selectedDeliveryType == "SHOP_PICKUP") {
            selectedPaymentMethod = "Pay at shop"
        } else if (selectedPaymentMethod == "Pay at shop") {
            selectedPaymentMethod = "Cash on Delivery"
        }
    }
    var completedOrder by remember { mutableStateOf<OrderEntity?>(null) }

    BackHandler(enabled = isCheckoutStep) {
        isCheckoutStep = false
    }

    NativeBottomSheetModal(
        visible = showClearDialog,
        onDismissRequest = { showClearDialog = false },
        title = {
            Text(
                text = "Clear Shopping Cart",
                fontWeight = FontWeight.Bold,
                color = iCaseCharcoal,
                fontSize = spec.sp(18)
            )
        },
        actions = {
            OutlinedButton(
                onClick = { showClearDialog = false },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", color = iCaseCharcoal)
            }
            val clearInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    viewModel.clearCart()
                    viewModel.removeCoupon()
                    discountInput = ""
                    showClearDialog = false
                },
                interactionSource = clearInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(clearInteraction, pressedScale = 0.95f)
            ) {
                Text("Clear Cart", color = Color.White)
            }
        }
    ) {
        Text(
            text = "Are you sure you want to remove all items from your cart?",
            fontSize = spec.sp(14),
            color = Color(0xFF4B5563)
        )
    }

    ProfileDetailsDialog(
        visible = showEditAddressDialog,
        title = if (requiresDeliveryAddress) {
            if (customerName.isNotBlank() && deliveryAddress.isNotBlank()) "Edit Delivery Details" else "Add Delivery Details"
        } else {
            "Customer Contact Details"
        },
        initialProfile = customerProfile,
        initialName = customerName,
        initialPhone = customerPhone,
        initialWhatsapp = whatsappNumber,
        initialAddress = deliveryAddress,
        showAddressField = requiresDeliveryAddress,
        requireAddress = requiresDeliveryAddress,
        onDismiss = { showEditAddressDialog = false },
        onSave = { name, phone, whatsapp, address ->
            customerName = name
            customerPhone = phone
            whatsappNumber = whatsapp
            if (address.isNotBlank() || requiresDeliveryAddress) {
                deliveryAddress = address
            }
            checkoutValidationError = null
            viewModel.updateCustomerProfile(name, phone, whatsapp, deliveryAddress)
            showEditAddressDialog = false
        }
    )

    PhonePickerBottomSheet(
        visible = showPhonePickerSheet,
        currentBrand = selectedPhoneBrand,
        currentModel = selectedPhoneModel,
        phoneBrands = phoneBrands,
        phoneModels = phoneModels,
        onSubmitModelRequest = { brand, model -> viewModel.submitPhoneModelRequest(brand, model) },
        onDismiss = { showPhonePickerSheet = false },
        onPhoneSelected = { brand, model ->
            viewModel.selectUserPhone(brand, model)
            checkoutValidationError = null
        }
    )

    OrderSuccessDialog(
        order = completedOrder,
        onDismiss = { completedOrder = null },
        onTrackOrder = {
            val orderId = completedOrder?.id ?: return@OrderSuccessDialog
            completedOrder = null
            onTrackOrder(orderId)
        },
        onSendWhatsApp = {
            completedOrder?.let { viewModel.sendWhatsAppOrderNotification(it) }
        }
    )

    if (cartItems.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .testTag("cart_empty_screen")
        ) {
            // Consistent minimal Cart header even when empty
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        )
                    )
                    .padding(horizontal = spec.horizontalPadding, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onContinueShopping,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("cart_empty_back_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = iCaseCharcoal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "My Cart",
                    fontSize = spec.sp(18),
                    fontWeight = FontWeight.Bold,
                    color = iCaseCharcoal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(iCaseOrangeLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = null,
                                tint = iCaseOrange,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Your Cart is Empty",
                            fontSize = spec.sp(20),
                            fontWeight = FontWeight.Bold,
                            color = iCaseCharcoal
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Explore cases, tempered glass, chargers, earphones, cables and power banks.",
                            fontSize = spec.sp(13.5f),
                            color = Color(0xFF6B7280),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        val emptyShopInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onContinueShopping,
                            interactionSource = emptyShopInteraction,
                            colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                            shape = RoundedCornerShape(26.dp),
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .smoothPressScale(emptyShopInteraction, pressedScale = 0.95f)
                                .testTag("cart_explore_shop_button")
                        ) {
                            Text(
                                text = "Shop Accessories →",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    AnimatedContent(
        targetState = isCheckoutStep,
        transitionSpec = {
            val easing = FastOutSlowInEasing
            if (targetState) {
                (slideInHorizontally(tween(260, easing = easing)) { it / 4 } +
                    fadeIn(tween(220, easing = easing))) togetherWith
                    (slideOutHorizontally(tween(200, easing = easing)) { -it / 5 } +
                        fadeOut(tween(170)))
            } else {
                (slideInHorizontally(tween(260, easing = easing)) { -it / 4 } +
                    fadeIn(tween(220, easing = easing))) togetherWith
                    (slideOutHorizontally(tween(200, easing = easing)) { it / 4 } +
                        fadeOut(tween(170)))
            }.using(SizeTransform(clip = false))
        },
        label = "cartCheckoutStepTransition"
    ) { inCheckout ->
        if (!inCheckout) {
            // =====================================================
            // REFERENCE SCREEN 3: MY CART + WHATSAPP ORDER SHEET
            // =====================================================
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(BackgroundLight)
                    .imePadding()
                    .testTag("cart_screen")
            ) {
                // Reference-style Minimal Cart Header: circular Back | centered "My Cart" | Clear Trash
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                            )
                        )
                        .padding(horizontal = spec.horizontalPadding, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onContinueShopping,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("cart_back_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, BorderLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = iCaseCharcoal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "My Cart",
                        fontSize = spec.sp(18.5f),
                        fontWeight = FontWeight.Bold,
                        color = iCaseCharcoal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("cart_clear_all_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, BorderLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Clear Cart",
                                tint = iCaseOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Cart Items List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        top = 4.dp,
                        bottom = 14.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cartItems, key = { "${it.product.id}_${it.selectedColor}" }) { item ->
                        val fitsPhone = DeviceCompatibilityHelper.doesProductFitPhone(
                            product = item.product,
                            phoneBrand = selectedPhoneBrand,
                            phoneModel = selectedPhoneModel
                        )
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            ReferenceCartItemCard(
                                item = item,
                                fitsPhone = fitsPhone,
                                onIncrease = { viewModel.updateCartQuantity(item.product.id, item.quantity + 1) },
                                onDecrease = { viewModel.updateCartQuantity(item.product.id, item.quantity - 1) },
                                onRemove = { viewModel.removeFromCart(item.product.id) }
                            )
                        }
                    }
                }

                // Sticky Bottom White Rounded Summary & "Order on WhatsApp" Sheet (Reference Screen 3)
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = Color.White,
                    shadowElevation = 14.dp,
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
                                .padding(horizontal = spec.horizontalPadding + 4.dp, vertical = 14.dp)
                        ) {
                            // Selected Phone pill so customer confirms phone model sent in WhatsApp message
                            Surface(
                                color = if (selectedPhone.isSelected) iCaseOrangeLight else SurfaceSubtle,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedPhone.isSelected) iCaseOrange.copy(alpha = 0.35f) else BorderLight
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .smoothPressClickable(pressedScale = 0.985f) {
                                        showPhonePickerSheet = true
                                    }
                                    .testTag("cart_phone_chip")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhoneAndroid,
                                            contentDescription = null,
                                            tint = iCaseOrange,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (selectedPhone.isSelected) {
                                                "Phone: ${selectedPhone.displayName}"
                                            } else {
                                                "Select your phone model for exact fit"
                                            },
                                            fontSize = spec.sp(12),
                                            fontWeight = FontWeight.SemiBold,
                                            color = iCaseCharcoal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (selectedPhone.isSelected) "Change" else "Select",
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseOrange
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Coupon Code Pill Input + "Apply" button (live Firestore single-doc validation)
                            Surface(
                                color = SurfaceSubtle,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (discountInput.isEmpty()) {
                                            Text(
                                                text = "Enter coupon code",
                                                fontSize = spec.sp(12.5f),
                                                color = Color(0xFF9CA3AF),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        BasicTextField(
                                            value = discountInput,
                                            onValueChange = { discountInput = it.uppercase() },
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                fontSize = spec.sp(13),
                                                fontWeight = FontWeight.SemiBold,
                                                color = iCaseCharcoal
                                            ),
                                            cursorBrush = SolidColor(iCaseOrange),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("cart_discount_input")
                                        )
                                    }

                                    if (appliedCoupon != null) {
                                        TextButton(
                                            onClick = {
                                                viewModel.removeCoupon()
                                                discountInput = ""
                                            },
                                            modifier = Modifier.testTag("cart_remove_discount_button")
                                        ) {
                                            Text(
                                                text = "Remove",
                                                fontSize = spec.sp(12.5f),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseRed
                                            )
                                        }
                                    } else {
                                        val applyInteraction = remember { MutableInteractionSource() }
                                        TextButton(
                                            onClick = {
                                                viewModel.applyCouponCode(discountInput, subtotal)
                                            },
                                            enabled = !isValidatingCoupon,
                                            interactionSource = applyInteraction,
                                            modifier = Modifier
                                                .smoothPressScale(applyInteraction, pressedScale = 0.94f)
                                                .testTag("cart_apply_discount_button")
                                        ) {
                                            if (isValidatingCoupon) {
                                                CircularProgressIndicator(
                                                    color = iCaseOrange,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "Apply",
                                                    fontSize = spec.sp(14),
                                                    fontWeight = FontWeight.Bold,
                                                    color = iCaseOrange
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(visible = appliedCoupon != null || couponErrorMessage != null) {
                                Text(
                                    text = if (appliedCoupon != null) {
                                        "${appliedCoupon!!.code} applied (-₹${discountAmount.roundToInt()})"
                                    } else {
                                        couponErrorMessage ?: ""
                                    },
                                    fontSize = spec.sp(11.5f),
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (appliedCoupon != null) iCaseGreen else iCaseRed,
                                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Subtotal",
                                    color = Color(0xFF6B7280),
                                    fontSize = spec.sp(14.5f)
                                )
                                Text(
                                    text = "₹${"%,.0f".format(subtotal)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = spec.sp(15.5f),
                                    color = iCaseCharcoal
                                )
                            }

                            if (discountAmount > 0.0) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Coupon ($appliedPromoCode)",
                                        color = iCaseGreen,
                                        fontSize = spec.sp(13.5f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "-₹${"%,.0f".format(discountAmount)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = spec.sp(14.5f),
                                        color = iCaseGreen
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = BorderLight
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = spec.sp(16),
                                    color = iCaseCharcoal
                                )
                                Text(
                                    text = "₹${"%,.0f".format(cartOnlyTotal)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = spec.sp(19),
                                    color = iCaseCharcoal
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Primary Full-Width Orange CTA: "Checkout & Track In-App"
                            val checkoutBtnInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    checkoutValidationError = null
                                    isCheckoutStep = true
                                },
                                interactionSource = checkoutBtnInteraction,
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                shape = RoundedCornerShape(28.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .smoothPressScale(checkoutBtnInteraction, pressedScale = 0.96f)
                                    .testTag("proceed_to_checkout_button")
                            ) {
                                Text(
                                    text = "Checkout & Track In-App",
                                    fontSize = spec.sp(16),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Secondary Outlined CTA: "Order on WhatsApp instead"
                            val whatsAppInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = {
                                    val msg = StoreLogicHelper.buildWhatsAppCheckoutMessage(
                                        items = cartItems,
                                        phoneModel = selectedPhone.displayName,
                                        installOption = selectedInstallOption,
                                        installDay = if (needsInstallSlot) selectedInstallDay else "",
                                        installSlot = if (needsInstallSlot) selectedInstallSlot else "",
                                        subtotal = subtotal,
                                        installCharge = installCharge,
                                        deliveryFee = 0.0,
                                        discountAmount = discountAmount,
                                        total = cartOnlyTotal,
                                        couponCode = appliedPromoCode,
                                        customerName = customerName,
                                        address = deliveryAddress
                                    )
                                    viewModel.openWhatsAppEnquiry(msg)
                                },
                                interactionSource = whatsAppInteraction,
                                border = BorderStroke(1.2.dp, Color(0xFF25D366)),
                                shape = RoundedCornerShape(28.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .smoothPressScale(whatsAppInteraction, pressedScale = 0.96f)
                                    .testTag("order_on_whatsapp_button")
                            ) {
                                PulsingWhatsAppIcon(
                                    size = 22.dp,
                                    iconSize = 13.dp,
                                    badgeBg = Color(0xFF25D366),
                                    ringColor = Color(0xFF25D366),
                                    icon = Icons.Default.Chat,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Order on WhatsApp instead",
                                    fontSize = spec.sp(14),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // ==========================================
            // STEP 2: IN-APP CHECKOUT & ORDER TRACKING
            // ==========================================
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(BackgroundLight)
                    .testTag("checkout_screen"),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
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
                                    .windowInsetsPadding(
                                        WindowInsets.safeDrawing.only(
                                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                                        )
                                    )
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { isCheckoutStep = false },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceSubtle),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back to Cart",
                                            tint = iCaseCharcoal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "In-App Checkout",
                                        fontSize = spec.sp(18),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal
                                    )
                                    Text(
                                        text = "Address, delivery speed & payment",
                                        fontSize = spec.sp(11.5f),
                                        color = Color(0xFF6B7280)
                                    )
                                }
                                Surface(
                                    color = iCaseGreenLight,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    Text(
                                        text = "Cart ✓",
                                        fontSize = spec.sp(11),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = BorderLight, thickness = 1.dp)
                        }
                    }
                }

                if (!isStoreOnline) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spec.horizontalPadding),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = iCaseOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Store orders are temporarily paused by Admin. Please check back shortly or message us on WhatsApp.",
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF991B1B)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!customerProfile.isGoogleSignedIn) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spec.horizontalPadding),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = iCaseLightBlue)
                                ) {
                                    FlowRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            Text(
                                                text = "Sync Orders to Your Google Account",
                                                fontSize = spec.sp(13),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseCharcoal
                                            )
                                            Text(
                                                text = "Keep your personal order history isolated & backed up.",
                                                fontSize = spec.sp(11.5f),
                                                color = Color(0xFF475569)
                                            )
                                        }
                                        val googleSignInInteraction = remember { MutableInteractionSource() }
                                        Button(
                                            onClick = {
                                                GoogleAuthHelper.onGoogleSignInClicked(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onAuthSuccess = { user -> viewModel.onGoogleUserAuthenticated(user) },
                                                    onAuthError = {}
                                                )
                                            },
                                            interactionSource = googleSignInInteraction,
                                            colors = ButtonDefaults.buttonColors(containerColor = iCaseCharcoal),
                                            shape = RoundedCornerShape(18.dp),
                                            modifier = Modifier
                                                .heightIn(min = 42.dp)
                                                .smoothPressScale(googleSignInInteraction, pressedScale = 0.95f)
                                        ) {
                                            Text("Google Sign-In", fontSize = spec.sp(11.5f), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }

                // (a) Phone Model (Required)
                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(
                                1.dp,
                                if (selectedPhone.isSelected) iCaseGreen.copy(alpha = 0.45f) else iCaseRed.copy(alpha = 0.5f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .smoothPressClickable(pressedScale = 0.985f) { showPhonePickerSheet = true }
                                    .padding(spec.cardPadding)
                                    .testTag("checkout_phone_model_card"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = if (selectedPhone.isSelected) iCaseGreen else iCaseRed,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "1. Phone Model (Required)",
                                            fontSize = spec.sp(12),
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF6B7280)
                                        )
                                        Text(
                                            text = if (selectedPhone.isSelected) selectedPhone.displayName else "Tap to select your phone",
                                            fontSize = spec.sp(15),
                                            fontWeight = FontWeight.Bold,
                                            color = if (selectedPhone.isSelected) iCaseCharcoal else iCaseRed
                                        )
                                    }
                                }
                                Text(
                                    text = if (selectedPhone.isSelected) "Change" else "Select",
                                    fontSize = spec.sp(13),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseOrange
                                )
                            }
                        }
                    }
                }

                // (b) Conditional Installation Options (only when cart contains screen guard / camera lens)
                if (needsInstallation) {
                    item { Spacer(modifier = Modifier.height(14.dp)) }
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spec.horizontalPadding),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderLight),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(spec.cardPadding)) {
                                    Text(
                                        text = "2. Installation Option",
                                        fontSize = spec.sp(15),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    availableInstallOptions.forEach { option ->
                                        val active = selectedInstallOption == option
                                        val fee = StoreLogicHelper.calculateInstallationFee(option, extendedSettings)
                                        val subtitle = when (option) {
                                            "Shop Installation" -> "Dust-free install at iCASE Edappal"
                                            "Home Installation" -> "Technician visits your home"
                                            else -> "Sealed kit delivered or picked up"
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (active) iCaseOrangeLight else Color.Transparent)
                                                .smoothPressClickable(pressedScale = 0.985f) {
                                                    selectedInstallOption = option
                                                    checkoutValidationError = null
                                                    if (option == "Shop Installation") {
                                                        selectedDeliveryType = "SHOP_PICKUP"
                                                    } else if (selectedDeliveryType == "SHOP_PICKUP" && option == "Home Installation") {
                                                        selectedDeliveryType = "STANDARD"
                                                    }
                                                }
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = active,
                                                onClick = {
                                                    selectedInstallOption = option
                                                    checkoutValidationError = null
                                                    if (option == "Shop Installation") {
                                                        selectedDeliveryType = "SHOP_PICKUP"
                                                    } else if (selectedDeliveryType == "SHOP_PICKUP" && option == "Home Installation") {
                                                        selectedDeliveryType = "STANDARD"
                                                    }
                                                },
                                                colors = RadioButtonDefaults.colors(selectedColor = iCaseOrange)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = option,
                                                    fontSize = spec.sp(14),
                                                    fontWeight = FontWeight.Bold,
                                                    color = iCaseCharcoal
                                                )
                                                Text(
                                                    text = subtitle,
                                                    fontSize = spec.sp(11.5f),
                                                    color = Color(0xFF6B7280)
                                                )
                                            }
                                            Text(
                                                text = if (fee <= 0.0) "Free" else "₹${fee.roundToInt()}",
                                                fontSize = spec.sp(13),
                                                fontWeight = FontWeight.Bold,
                                                color = if (fee <= 0.0) iCaseGreen else iCaseCharcoal
                                            )
                                        }
                                    }

                                    if (needsInstallSlot) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Preferred Day",
                                            fontSize = spec.sp(12.5f),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseNavy
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            dayOptions.forEach { day ->
                                                val chosen = selectedInstallDay == day
                                                Surface(
                                                    color = if (chosen) iCaseNavy else SurfaceSubtle,
                                                    shape = RoundedCornerShape(16.dp),
                                                    border = BorderStroke(1.dp, if (chosen) iCaseNavy else BorderLight),
                                                    modifier = Modifier.smoothPressClickable(pressedScale = 0.96f) {
                                                        selectedInstallDay = day
                                                        checkoutValidationError = null
                                                    }
                                                ) {
                                                    Text(
                                                        text = day,
                                                        fontSize = spec.sp(12),
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (chosen) Color.White else iCaseCharcoal,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Time Slot",
                                            fontSize = spec.sp(12.5f),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseNavy
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            slotOptions.forEach { slot ->
                                                val chosen = selectedInstallSlot == slot
                                                Surface(
                                                    color = if (chosen) iCaseOrange else SurfaceSubtle,
                                                    shape = RoundedCornerShape(16.dp),
                                                    border = BorderStroke(1.dp, if (chosen) iCaseOrange else BorderLight),
                                                    modifier = Modifier.smoothPressClickable(pressedScale = 0.96f) {
                                                        selectedInstallSlot = slot
                                                    }
                                                ) {
                                                    Text(
                                                        text = slot,
                                                        fontSize = spec.sp(12),
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (chosen) Color.White else iCaseCharcoal,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (isHomeInstall && !homeVisitAllowedForDay) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Daily home visit limit (${extendedSettings.dailyHomeVisitLimit}) reached for $selectedInstallDay. Pick another day or Shop Installation.",
                                                fontSize = spec.sp(11.5f),
                                                fontWeight = FontWeight.SemiBold,
                                                color = iCaseRed
                                            )
                                        }
                                        if (isHomeInstall && deliveryAddress.isNotBlank() && !homeAreaAllowed) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Home installation available only in: ${extendedSettings.allowedPincodes.joinToString(", ")}",
                                                fontSize = spec.sp(11.5f),
                                                fontWeight = FontWeight.SemiBold,
                                                color = iCaseRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }

                // (c) Delivery Method
                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(spec.cardPadding)) {
                                Text(
                                    text = if (needsInstallation) "3. Delivery Method" else "2. Delivery Method",
                                    fontSize = spec.sp(15),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                val stdDeliveryBg by animateColorAsState(
                                    targetValue = if (selectedDeliveryType == "STANDARD") iCaseOrangeLight else Color.Transparent,
                                    animationSpec = tween(200),
                                    label = "stdDeliveryBg"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(stdDeliveryBg)
                                        .smoothPressClickable(pressedScale = 0.985f) { selectedDeliveryType = "STANDARD" }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedDeliveryType == "STANDARD",
                                        onClick = { selectedDeliveryType = "STANDARD" },
                                        colors = RadioButtonDefaults.colors(selectedColor = iCaseOrange)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Home Delivery",
                                            fontSize = spec.sp(14),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseCharcoal
                                        )
                                        Text(
                                            text = if (isFreeStandardQualified) "1-2 Days • Free Shipping Unlocked" else "1-2 Days Local Delivery",
                                            fontSize = spec.sp(12),
                                            color = if (isFreeStandardQualified) iCaseGreen else Color.Gray
                                        )
                                    }
                                    Text(
                                        text = if (isFreeStandardQualified) "FREE" else "₹${"%.0f".format(standardDeliveryFee)}",
                                        fontSize = spec.sp(13),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFreeStandardQualified) iCaseGreen else iCaseCharcoal
                                    )
                                }

                                if (canChooseOneHour) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val expressDeliveryBg by animateColorAsState(
                                        targetValue = if (selectedDeliveryType == "ONE_HOUR") iCaseOrangeLight else Color.Transparent,
                                        animationSpec = tween(200),
                                        label = "expressDeliveryBg"
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(expressDeliveryBg)
                                            .smoothPressClickable(pressedScale = 0.985f) { selectedDeliveryType = "ONE_HOUR" }
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selectedDeliveryType == "ONE_HOUR",
                                            onClick = { selectedDeliveryType = "ONE_HOUR" },
                                            colors = RadioButtonDefaults.colors(selectedColor = iCaseOrange)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Express 1-Hour Delivery ⚡",
                                                fontSize = spec.sp(14),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseOrange
                                            )
                                            Text(
                                                text = "Direct doorstep delivery in Edappal",
                                                fontSize = spec.sp(12),
                                                color = Color.Gray
                                            )
                                        }
                                        Text(
                                            text = "₹${"%.0f".format(expressDeliveryFee)}",
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseOrange
                                        )
                                    }
                                }

                                if (!isHomeInstall) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val shopPickupBg by animateColorAsState(
                                        targetValue = if (selectedDeliveryType == "SHOP_PICKUP") iCaseOrangeLight else Color.Transparent,
                                        animationSpec = tween(200),
                                        label = "shopPickupBg"
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(shopPickupBg)
                                            .smoothPressClickable(pressedScale = 0.985f) { selectedDeliveryType = "SHOP_PICKUP" }
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selectedDeliveryType == "SHOP_PICKUP",
                                            onClick = { selectedDeliveryType = "SHOP_PICKUP" },
                                            colors = RadioButtonDefaults.colors(selectedColor = iCaseOrange)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Pickup from iCASE Shop",
                                                fontSize = spec.sp(14),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseCharcoal
                                            )
                                            Text(
                                                text = "Collect & pay at iCASE Edappal counter",
                                                fontSize = spec.sp(12),
                                                color = Color.Gray
                                            )
                                        }
                                        Text(
                                            text = "₹0",
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }

                // (d) Delivery Address / Shop Pickup Contact Card
                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(spec.cardPadding)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = iCaseOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (requiresDeliveryAddress) "Delivery Address" else "Shop Pickup Contact",
                                            fontSize = spec.sp(15),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseCharcoal
                                        )
                                    }

                                    Text(
                                        text = if (customerName.isNotBlank() && customerPhone.filter { it.isDigit() }.length >= 10) "Edit" else "+ Add",
                                        fontSize = spec.sp(13),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseOrange,
                                        modifier = Modifier
                                            .clickable { showEditAddressDialog = true }
                                            .padding(6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                val hasRequiredContact = customerName.isNotBlank() &&
                                    customerPhone.filter { it.isDigit() }.length >= 10 &&
                                    (!requiresDeliveryAddress || deliveryAddress.isNotBlank())

                                if (hasRequiredContact) {
                                    Text(
                                        text = customerName,
                                        fontSize = spec.sp(14),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal
                                    )
                                    if (customerPhone.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = customerPhone,
                                            fontSize = spec.sp(12.5f),
                                            color = Color.Gray
                                        )
                                    }
                                    if (requiresDeliveryAddress && deliveryAddress.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = deliveryAddress,
                                            fontSize = spec.sp(13),
                                            color = Color(0xFF6B7280),
                                            lineHeight = spec.sp(18)
                                        )
                                    } else if (!requiresDeliveryAddress) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "Pickup at: ${extendedSettings.address}",
                                            fontSize = spec.sp(12.5f),
                                            color = iCaseGreen,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(SurfaceSubtle)
                                            .clickable { showEditAddressDialog = true }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (requiresDeliveryAddress) "No delivery address entered yet" else "Add your name & mobile number",
                                                fontSize = spec.sp(13),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseCharcoal
                                            )
                                            Text(
                                                text = if (requiresDeliveryAddress) "Tap to add name, 10-digit phone & address" else "Required for shop counter pickup confirmation",
                                                fontSize = spec.sp(12),
                                                color = Color.Gray
                                            )
                                        }
                                        Text(
                                            text = "Add →",
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }

                // (e) Payment Method: Cash on Delivery / Pay at shop
                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(spec.cardPadding)) {
                                Text(
                                    text = "Payment Method",
                                    fontSize = spec.sp(15),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                listOf(
                                    "Cash on Delivery" to Icons.Default.Payments,
                                    "Pay at shop" to Icons.Default.CreditCard
                                ).forEach { (method, icon) ->
                                    val selected = selectedPaymentMethod == method
                                    val bg by animateColorAsState(
                                        targetValue = if (selected) iCaseOrangeLight else Color.Transparent,
                                        animationSpec = tween(200),
                                        label = "pay_$method"
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bg)
                                            .smoothPressClickable(pressedScale = 0.985f) { selectedPaymentMethod = method }
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { selectedPaymentMethod = method },
                                            colors = RadioButtonDefaults.colors(selectedColor = iCaseOrange)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = method,
                                            fontSize = spec.sp(14),
                                            fontWeight = FontWeight.Medium,
                                            color = iCaseCharcoal,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (method == "Cash on Delivery") iCaseGreen else iCaseBlue,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }

                // (f) Order Summary
                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(spec.cardPadding)) {
                                Text(
                                    text = "Order Summary (${cartItems.sumOf { it.quantity }} items)",
                                    fontSize = spec.sp(15),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal
                                )
                                if (selectedPhone.isSelected) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Phone: ${selectedPhone.displayName}",
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.SemiBold,
                                        color = iCaseOrange
                                    )
                                }
                                if (needsInstallation && selectedInstallOption.isNotBlank()) {
                                    val slotInfo = if (needsInstallSlot) " ($selectedInstallDay, $selectedInstallSlot)" else ""
                                    Text(
                                        text = "Installation: $selectedInstallOption$slotInfo",
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.SemiBold,
                                        color = iCaseBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = cartItems.joinToString(", ") {
                                        val colorNote = if (it.selectedColor.isNotBlank()) " (${it.selectedColor})" else ""
                                        "${it.quantity}× ${it.product.name}$colorNote"
                                    },
                                    fontSize = spec.sp(12.5f),
                                    color = Color(0xFF475569),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Items Subtotal", fontSize = spec.sp(13), color = Color.Gray)
                                    Text("₹${"%,.0f".format(subtotal)}", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = iCaseCharcoal)
                                }
                                if (needsInstallation) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Installation Charge", fontSize = spec.sp(13), color = Color.Gray)
                                        Text(
                                            text = if (installCharge <= 0.0) "FREE" else "₹${installCharge.roundToInt()}",
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = if (installCharge <= 0.0) iCaseGreen else iCaseCharcoal
                                        )
                                    }
                                }
                                if (discountAmount > 0.0) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Coupon ($appliedPromoCode)", fontSize = spec.sp(13), color = iCaseGreen)
                                        Text("-₹${"%,.0f".format(discountAmount)}", fontSize = spec.sp(13), fontWeight = FontWeight.Bold, color = iCaseGreen)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Delivery Charge", fontSize = spec.sp(13), color = Color.Gray)
                                    Text(
                                        text = if (deliveryFee == 0.0) "FREE" else "₹${"%.0f".format(deliveryFee)}",
                                        fontSize = spec.sp(13),
                                        fontWeight = FontWeight.Bold,
                                        color = if (deliveryFee == 0.0) iCaseGreen else iCaseCharcoal
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Payment Method", fontSize = spec.sp(13), color = Color.Gray)
                                    Text(
                                        text = selectedPaymentMethod,
                                        fontSize = spec.sp(13),
                                        fontWeight = FontWeight.SemiBold,
                                        color = iCaseCharcoal
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BorderLight)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Total Payable", fontSize = spec.sp(15), fontWeight = FontWeight.Bold, color = iCaseCharcoal)
                                    Text("₹${"%,.0f".format(checkoutTotal)}", fontSize = spec.sp(18), fontWeight = FontWeight.Black, color = iCaseOrange)
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }

                item {
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        val missingDetails =
                            customerName.isBlank() ||
                                customerPhone.filter { it.isDigit() }.length < 10 ||
                                (requiresDeliveryAddress && deliveryAddress.isBlank())

                        Column(
                            modifier = Modifier
                                .padding(horizontal = spec.horizontalPadding)
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (checkoutValidationError != null) {
                                Surface(
                                    color = Color(0xFFFEE2E2),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, iCaseRed.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = checkoutValidationError!!,
                                        fontSize = spec.sp(12.5f),
                                        fontWeight = FontWeight.SemiBold,
                                        color = iCaseRed,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (missingDetails) {
                                Surface(
                                    color = Color(0xFFFFFBEB),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .smoothPressClickable(pressedScale = 0.985f) {
                                            showEditAddressDialog = true
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (requiresDeliveryAddress) {
                                                "Add your name, 10-digit phone & address to place this order."
                                            } else {
                                                "Add your name & 10-digit phone for shop pickup."
                                            },
                                            fontSize = spec.sp(12),
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Fill →",
                                            fontSize = spec.sp(12),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseOrange
                                        )
                                    }
                                }
                            }

                            val placeOrderInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    if (isPlacingOrder) return@Button
                                    if (!isStoreOnline) {
                                        checkoutValidationError = "Store is currently closed for orders."
                                        return@Button
                                    }
                                    if (!selectedPhone.isSelected) {
                                        checkoutValidationError = "Please select your phone model before placing the order."
                                        showPhonePickerSheet = true
                                        return@Button
                                    }
                                    if (isHomeInstall && !homeVisitAllowedForDay) {
                                        checkoutValidationError = "Daily limit for home visits reached on $selectedInstallDay. Pick another day or Shop Installation."
                                        return@Button
                                    }
                                    val phoneDigits = customerPhone.filter { it.isDigit() }
                                    if (customerName.isBlank() || phoneDigits.length < 10 || (requiresDeliveryAddress && deliveryAddress.isBlank())) {
                                        showEditAddressDialog = true
                                        return@Button
                                    }
                                    if (isHomeInstall && !homeAreaAllowed) {
                                        checkoutValidationError = "Home installation is only available in: ${extendedSettings.allowedPincodes.joinToString(", ")}"
                                        return@Button
                                    }

                                    checkoutValidationError = null
                                    val finalAddress = if (requiresDeliveryAddress) {
                                        deliveryAddress.trim()
                                    } else {
                                        "Shop Pickup (${extendedSettings.address})"
                                    }
                                    viewModel.updateCustomerProfile(
                                        customerName.trim(),
                                        customerPhone.trim(),
                                        whatsappNumber.trim(),
                                        deliveryAddress.trim()
                                    )
                                    viewModel.placeOrder(
                                        customerName = customerName.trim(),
                                        customerPhone = customerPhone.trim(),
                                        whatsappNumber = whatsappNumber.trim(),
                                        deliveryAddress = finalAddress,
                                        deliveryType = selectedDeliveryType,
                                        deliveryFee = deliveryFee,
                                        phoneModel = selectedPhone.displayName,
                                        installationOption = selectedInstallOption,
                                        installCharge = installCharge,
                                        installDay = if (needsInstallSlot) selectedInstallDay else "",
                                        installTimeSlot = if (needsInstallSlot) selectedInstallSlot else "",
                                        couponCode = appliedPromoCode,
                                        discountAmount = discountAmount,
                                        paymentMethod = selectedPaymentMethod,
                                        onSuccess = { order ->
                                            discountInput = ""
                                            completedOrder = order
                                        }
                                    )
                                },
                                enabled = isStoreOnline && !isPlacingOrder,
                                interactionSource = placeOrderInteraction,
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                shape = RoundedCornerShape(28.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .smoothPressScale(placeOrderInteraction, enabled = isStoreOnline && !isPlacingOrder, pressedScale = 0.96f)
                                    .testTag("place_order_button")
                            ) {
                                if (isPlacingOrder) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Placing Order...",
                                        fontSize = spec.sp(16),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                } else {
                                    Text(
                                        text = if (isStoreOnline) "Place Order • ₹${"%,.0f".format(checkoutTotal)} →" else "Store Currently Closed",
                                        fontSize = spec.sp(16),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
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

/**
 * Reference Screen 3 Cart Item Card:
 * White card with square gray image box, title, category/color subtitle,
 * "Fits your phone" pill (when compatible), bold ₹ price,
 * top-right orange trash delete icon, and bottom-right pill quantity stepper.
 */
@Composable
fun ReferenceCartItemCard(
    item: CartItem,
    fitsPhone: Boolean,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    val spec = LocalResponsiveSpec.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spec.horizontalPadding)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("cart_item_${item.product.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                PouchThumbImage(
                    imageUrl = item.product.imageUrl,
                    contentDescription = item.product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.product.name,
                            fontSize = spec.sp(14.5f),
                            fontWeight = FontWeight.Bold,
                            color = iCaseCharcoal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val subtitle = buildString {
                            append(item.product.category)
                            if (item.selectedColor.isNotBlank()) {
                                append(" • ${item.selectedColor}")
                            }
                        }
                        Text(
                            text = subtitle,
                            fontSize = spec.sp(11.5f),
                            color = Color(0xFF9CA3AF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val removeInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onRemove,
                        interactionSource = removeInteraction,
                        modifier = Modifier
                            .size(34.dp)
                            .smoothPressScale(removeInteraction, pressedScale = 0.9f)
                            .testTag("cart_remove_${item.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Remove ${item.product.name}",
                            tint = iCaseOrange,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (fitsPhone) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = iCaseGreenLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF047857),
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Fits your phone",
                                fontSize = spec.sp(10),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "₹${"%,.0f".format(item.product.price)}",
                        fontSize = spec.sp(15.5f),
                        fontWeight = FontWeight.ExtraBold,
                        color = iCaseCharcoal
                    )

                    CartQuantityStepper(
                        quantity = item.quantity,
                        onDecrease = onDecrease,
                        onIncrease = onIncrease
                    )
                }
            }
        }
    }
}

@Composable
private fun CartQuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    val reducedMotion = LocalReducedMotion.current
    val decInteraction = remember { MutableInteractionSource() }
    val incInteraction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceSubtle)
            .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        IconButton(
            onClick = onDecrease,
            interactionSource = decInteraction,
            modifier = Modifier
                .size(34.dp)
                .smoothPressScale(decInteraction, pressedScale = 0.88f)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease quantity",
                tint = iCaseCharcoal,
                modifier = Modifier.size(15.dp)
            )
        }
        AnimatedContent(
            targetState = quantity,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else if (targetState > initialState) {
                    (slideInVertically(tween(140)) { it / 2 } + fadeIn(tween(140))) togetherWith
                        (slideOutVertically(tween(110)) { -it / 2 } + fadeOut(tween(110)))
                } else {
                    (slideInVertically(tween(140)) { -it / 2 } + fadeIn(tween(140))) togetherWith
                        (slideOutVertically(tween(110)) { it / 2 } + fadeOut(tween(110)))
                }
            },
            label = "cartQtyStep"
        ) { qty ->
            Text(
                text = "$qty",
                fontSize = spec.sp(13.5f),
                fontWeight = FontWeight.Bold,
                color = iCaseCharcoal,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
        IconButton(
            onClick = onIncrease,
            interactionSource = incInteraction,
            modifier = Modifier
                .size(34.dp)
                .smoothPressScale(incInteraction, pressedScale = 0.88f)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase quantity",
                tint = iCaseCharcoal,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun OrderSuccessDialog(
    order: OrderEntity?,
    onDismiss: () -> Unit,
    onTrackOrder: () -> Unit,
    onSendWhatsApp: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var latestOrder by remember { mutableStateOf(order) }
    LaunchedEffect(order) {
        if (order != null) {
            latestOrder = order
        }
    }
    val displayOrder = order ?: latestOrder ?: return

    val trackInteraction = remember { MutableInteractionSource() }
    val whatsAppInteraction = remember { MutableInteractionSource() }

    NativeBottomSheetModal(
        visible = order != null,
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iCaseGreen),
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
                        text = "Order Placed!",
                        fontSize = spec.sp(18),
                        fontWeight = FontWeight.Bold,
                        color = iCaseCharcoal
                    )
                    Text(
                        text = "ID: ${displayOrder.id}",
                        fontSize = spec.sp(13),
                        fontWeight = FontWeight.Bold,
                        color = iCaseOrange
                    )
                }
            }
        },
        actions = {
            val closeInteraction = remember { MutableInteractionSource() }
            OutlinedButton(
                onClick = onDismiss,
                interactionSource = closeInteraction,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(closeInteraction, pressedScale = 0.95f)
            ) {
                Text("Close", color = iCaseCharcoal)
            }
            Button(
                onClick = onTrackOrder,
                interactionSource = trackInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(trackInteraction, pressedScale = 0.95f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Track Order Now", color = Color.White)
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Your order has been recorded in the iCASE system. Our logistics team is preparing it for shipment.",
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
                        Text("Delivery Type:", fontSize = spec.sp(12), color = Color.Gray)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (displayOrder.deliveryType) {
                                "ONE_HOUR" -> "⚡ 1-Hour Express"
                                "SHOP_PICKUP" -> "Pickup from Shop"
                                else -> "Home Delivery"
                            },
                            fontSize = spec.sp(12),
                            fontWeight = FontWeight.Bold,
                            color = if (displayOrder.deliveryType == "ONE_HOUR") iCaseOrange else iCaseBlue
                        )
                    }
                    if (displayOrder.phoneModel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Phone Model:", fontSize = spec.sp(12), color = Color.Gray)
                            Text(displayOrder.phoneModel, fontSize = spec.sp(12), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (displayOrder.installationOption.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Installation:", fontSize = spec.sp(12), color = Color.Gray)
                            Text(
                                text = listOf(displayOrder.installationOption, displayOrder.installDay, displayOrder.installTimeSlot)
                                    .filter { it.isNotBlank() }.joinToString(" • "),
                                fontSize = spec.sp(11.5f),
                                fontWeight = FontWeight.SemiBold,
                                color = iCaseBlue
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Payable:", fontSize = spec.sp(12), color = Color.Gray)
                        Text("₹${"%,.0f".format(displayOrder.totalAmount)}", fontSize = spec.sp(12), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Initial Status:", fontSize = spec.sp(12), color = Color.Gray)
                        Text(displayOrder.status, fontSize = spec.sp(12), fontWeight = FontWeight.Bold, color = iCaseCharcoal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onSendWhatsApp,
                interactionSource = whatsAppInteraction,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .smoothPressScale(whatsAppInteraction, pressedScale = 0.95f)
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
                    color = iCaseCharcoal,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = spec.sp(13)
                )
            }
        }
    }
}
