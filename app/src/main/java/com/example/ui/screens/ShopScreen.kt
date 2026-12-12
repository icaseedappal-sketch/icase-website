package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeviceCompatibilityHelper
import com.example.data.ProductEntity
import com.example.data.ReviewRatingHelper
import com.example.data.SelectedPhone
import com.example.ui.AppViewModel
import com.example.ui.components.AnimatedHeaderCartButton
import com.example.ui.components.BrandFooterBanner
import com.example.ui.components.CustomerSupportCard
import com.example.ui.components.ProductCard
import com.example.ui.components.VerifiedPublicReviewsSection
import com.example.ui.components.VerifiedReviewDialog
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.components.staggeredReveal
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseCharcoal
import com.example.ui.theme.iCaseGold
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseGreenLight
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseNavyElevated
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeLight
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import kotlinx.coroutines.launch

data class CategoryItem(
    val name: String,
    val icon: ImageVector,
    val iconColor: Color,
    val bgColor: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onOpenScreenGuards: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val allProducts by viewModel.allProducts.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val selectedPhone = remember(selectedPhoneBrand, selectedPhoneModel) {
        SelectedPhone(selectedPhoneBrand, selectedPhoneModel)
    }
    val storePhone by viewModel.storePhone.collectAsState()
    val storeWhatsapp by viewModel.storeWhatsapp.collectAsState()
    val storeEmail by viewModel.storeEmail.collectAsState()
    val storeHours by viewModel.storeHours.collectAsState()
    val storeAddress by viewModel.storeAddress.collectAsState()
    val publicProductReviews by viewModel.publicProductReviews.collectAsState()
    val customerProfile by viewModel.customerProfile.collectAsState()
    val totalCartCount = cartItems.sumOf { it.quantity }

    val selectedCategory by viewModel.selectedCategory.collectAsState()
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var onlyFitsMyPhone by remember { mutableStateOf(false) }
    var showPhonePickerSheet by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val categoryList = listOf(
        CategoryItem("Cases", Icons.Default.PhoneAndroid, iCaseOrange, iCaseOrangeLight),
        CategoryItem("Screen Protectors", Icons.Default.Shield, Color(0xFF047857), Color(0xFFD1FAE5)),
        CategoryItem("Fast Chargers", Icons.Default.ElectricalServices, Color(0xFFB45309), Color(0xFFFEF3C7)),
        CategoryItem("Audio", Icons.Default.Headphones, Color(0xFF6D28D9), Color(0xFFEDE9FE)),
        CategoryItem("Cables", Icons.Default.Cable, Color(0xFF0369A1), Color(0xFFE0F2FE)),
        CategoryItem("Power banks", Icons.Default.BatteryChargingFull, Color(0xFFEA580C), Color(0xFFFFEDD5)),
        CategoryItem("Accessories", Icons.Default.Star, Color(0xFF475569), Color(0xFFF1F5F9))
    )

    val topBrands = listOf("Apple", "SAMSUNG", "Xiaomi", "oppo", "vivo", "realme")

    val displayedProducts = allProducts.filter { prod ->
        val matchesCategory = DeviceCompatibilityHelper.matchesHomeCategory(prod, selectedCategory)
        val matchesBrand = if (selectedBrand == null) true else prod.name.contains(selectedBrand!!, ignoreCase = true) || prod.description.contains(selectedBrand!!, ignoreCase = true)
        val matchesSearch = if (searchQuery.isBlank()) true else {
            prod.name.contains(searchQuery, ignoreCase = true) ||
                prod.description.contains(searchQuery, ignoreCase = true) ||
                prod.category.contains(searchQuery, ignoreCase = true)
        }
        val matchesPhone = if (!onlyFitsMyPhone || !selectedPhone.isSelected) true else {
            DeviceCompatibilityHelper.doesProductFitPhone(prod, selectedPhoneBrand, selectedPhoneModel)
        }
        matchesCategory && matchesBrand && matchesSearch && matchesPhone
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("shop_categories_screen")
    ) {
        // Top Header with safe drawing insets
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        val backInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = onBack,
                            interactionSource = backInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .smoothPressScale(backInteraction, pressedScale = 0.92f)
                                .testTag("categories_back_button")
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedCategory == "All") "Shop Accessories" else selectedCategory,
                                fontSize = spec.sp(18),
                                fontWeight = FontWeight.Bold,
                                color = iCaseNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${displayedProducts.size} genuine items available",
                                fontSize = spec.sp(11.5f),
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    AnimatedHeaderCartButton(
                        totalCartCount = totalCartCount,
                        onClick = onCartClick,
                        testTag = "categories_cart_button"
                    )
                }
                HorizontalDivider(color = BorderLight, thickness = 1.dp)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (spec.useNavRail) 24.dp else 96.dp)
        ) {
            // Inline Shop Search Pill
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 10.dp)
                    ) {
                        val searchBorderColor by animateColorAsState(
                            targetValue = if (searchQuery.isNotBlank()) iCaseRed else BorderLight,
                            animationSpec = tween(200),
                            label = "shopSearchBorder"
                        )
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            border = BorderStroke(
                                width = if (searchQuery.isNotBlank()) 1.5.dp else 1.dp,
                                color = searchBorderColor
                            ),
                            shadowElevation = 1.5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Shop",
                                    tint = if (searchQuery.isNotBlank()) iCaseRed else Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search in ${if (selectedCategory == "All") "all categories" else selectedCategory}...",
                                            fontSize = spec.sp(13.5f),
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = spec.sp(14),
                                            fontWeight = FontWeight.Medium,
                                            color = iCaseNavy
                                        ),
                                        cursorBrush = SolidColor(iCaseRed),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("shop_search_input")
                                    )
                                }
                                AnimatedVisibility(
                                    visible = searchQuery.isNotBlank(),
                                    enter = scaleIn() + fadeIn(),
                                    exit = scaleOut() + fadeOut()
                                ) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Phone Selector + "Fits my phone" filter strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (selectedPhone.isSelected) iCaseOrangeLight else Color.White,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedPhone.isSelected) iCaseOrange else BorderLight
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .smoothPressClickable(pressedScale = 0.97f) {
                                        showPhonePickerSheet = true
                                    }
                                    .testTag("shop_phone_picker_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = iCaseOrange,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (selectedPhone.isSelected) {
                                            selectedPhone.displayName
                                        } else {
                                            "Select phone"
                                        },
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Change",
                                        fontSize = spec.sp(11),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseOrange
                                    )
                                }
                            }

                            if (selectedPhone.isSelected) {
                                Surface(
                                    color = if (onlyFitsMyPhone) iCaseGreen else Color.White,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (onlyFitsMyPhone) iCaseGreen else BorderLight
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .smoothPressClickable(pressedScale = 0.95f) {
                                            onlyFitsMyPhone = !onlyFitsMyPhone
                                        }
                                        .testTag("shop_fits_phone_filter")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = if (onlyFitsMyPhone) Color.White else iCaseGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Fits mine",
                                            fontSize = spec.sp(11.5f),
                                            fontWeight = FontWeight.Bold,
                                            color = if (onlyFitsMyPhone) Color.White else iCaseCharcoal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Active filter feedback + instant jump to product list
                        val hasActiveFilter = selectedCategory != "All" || selectedBrand != null || searchQuery.isNotBlank() || onlyFitsMyPhone
                        AnimatedVisibility(visible = hasActiveFilter) {
                            Surface(
                                color = iCaseOrangeLight,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, iCaseOrange.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${displayedProducts.size} matching items",
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseCharcoal,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = iCaseOrange,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.smoothPressClickable(pressedScale = 0.95f) {
                                                scope.launch { listState.animateScrollToItem(5) }
                                            }
                                        ) {
                                            Text(
                                                text = "View ↓",
                                                fontSize = spec.sp(11),
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, BorderLight),
                                            modifier = Modifier.smoothPressClickable(pressedScale = 0.95f) {
                                                viewModel.selectedCategory.value = "All"
                                                selectedBrand = null
                                                searchQuery = ""
                                                onlyFitsMyPhone = false
                                            }
                                        ) {
                                            Text(
                                                text = "Clear",
                                                fontSize = spec.sp(11),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseOrange,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
            // Adaptive Categories Grid (2 cols on phones, 3 cols on tablets)
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = spec.horizontalPadding,
                            vertical = 6.dp
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Explore Categories",
                                fontSize = spec.sp(17),
                                fontWeight = FontWeight.Bold,
                                color = iCaseNavy,
                                modifier = Modifier.weight(1f)
                            )
                            AnimatedVisibility(
                                visible = selectedCategory != "All" || selectedBrand != null || searchQuery.isNotBlank() || onlyFitsMyPhone,
                                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
                                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.9f)
                            ) {
                                Surface(
                                    color = iCaseRedLight,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.smoothPressClickable(pressedScale = 0.95f) {
                                        viewModel.selectedCategory.value = "All"
                                        selectedBrand = null
                                        searchQuery = ""
                                        onlyFitsMyPhone = false
                                    }
                                ) {
                                    Text(
                                        text = "Reset Filter",
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.Bold,
                                        color = iCaseRed,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        categoryList.chunked(spec.categoryColumns).forEachIndexed { rowIdx, rowCats ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(if (spec.isCompactSmall) 8.dp else 12.dp)
                            ) {
                                rowCats.forEachIndexed { colIdx, cat ->
                                    val isSelected = selectedCategory.equals(cat.name, ignoreCase = true)
                                    val catCount = remember(allProducts, cat.name) {
                                        allProducts.count { DeviceCompatibilityHelper.matchesHomeCategory(it, cat.name) }
                                    }
                                    val containerCol by animateColorAsState(
                                        targetValue = if (isSelected) iCaseOrange else Color.White,
                                        animationSpec = tween(220),
                                        label = "catCardBg"
                                    )
                                    val borderCol by animateColorAsState(
                                        targetValue = if (isSelected) iCaseOrange else BorderLight,
                                        animationSpec = tween(220),
                                        label = "catBorderCol"
                                    )
                                    val cardElev by animateDpAsState(
                                        targetValue = if (isSelected) 5.dp else 1.5.dp,
                                        animationSpec = tween(220),
                                        label = "catElev"
                                    )
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 98.dp)
                                            .staggeredReveal(
                                                index = rowIdx * spec.categoryColumns + colIdx,
                                                stepDelayMs = 60,
                                                maxDelayMs = 360,
                                                durationMs = 360
                                            )
                                            .smoothPressClickable(pressedScale = 0.95f) {
                                                viewModel.selectedCategory.value = if (isSelected) "All" else cat.name
                                            }
                                            .testTag("category_card_${cat.name.lowercase().replace(" ", "_")}"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = containerCol),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = borderCol
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = cardElev)
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            this@Card.AnimatedVisibility(
                                                visible = isSelected,
                                                enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
                                                exit = scaleOut() + fadeOut(),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = iCaseGold,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                val iconContainerCol by animateColorAsState(
                                                    targetValue = if (isSelected) Color.White.copy(alpha = 0.16f) else cat.bgColor,
                                                    animationSpec = tween(200),
                                                    label = "catIconBg"
                                                )
                                                val iconCol by animateColorAsState(
                                                    targetValue = if (isSelected) Color.White else cat.iconColor,
                                                    animationSpec = tween(200),
                                                    label = "catIconTint"
                                                )
                                                val titleCol by animateColorAsState(
                                                    targetValue = if (isSelected) Color.White else iCaseNavy,
                                                    animationSpec = tween(200),
                                                    label = "catTitleCol"
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(42.dp)
                                                        .clip(RoundedCornerShape(13.dp))
                                                        .background(iconContainerCol),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = cat.icon,
                                                        contentDescription = cat.name,
                                                        tint = iconCol,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(7.dp))
                                                Text(
                                                    text = cat.name,
                                                    fontSize = spec.sp(12.5f),
                                                    fontWeight = FontWeight.Bold,
                                                    color = titleCol,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "$catCount items",
                                                    fontSize = spec.sp(10.5f),
                                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color(0xFF64748B),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(spec.categoryColumns - rowCats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Dedicated Tempered Glass & Camera Lens Protection Banner
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 6.dp)
                            .smoothPressClickable(pressedScale = 0.98f) { onOpenScreenGuards() }
                            .testTag("shop_open_guards_banner"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, iCaseRed.copy(alpha = 0.28f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spec.cardPadding),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(iCaseRedLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Tempered Glass and Camera Lens Protection",
                                    tint = iCaseRed,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tempered Glass, Lens & Pouches",
                                    fontSize = spec.sp(15),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy
                                )
                                Text(
                                    text = "Pick exact phone model & protection type →",
                                    fontSize = spec.sp(12),
                                    color = iCaseRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Top Brands Section
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Top Brands",
                                fontSize = spec.sp(17),
                                fontWeight = FontWeight.Bold,
                                color = iCaseNavy,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = iCaseRedLight,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.smoothPressClickable(pressedScale = 0.95f) {
                                    selectedBrand = null
                                    scope.launch { listState.animateScrollToItem(5) }
                                }
                            ) {
                                Text(
                                    text = "View All →",
                                    fontSize = spec.sp(12),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseRed,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = spec.horizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(topBrands) { brand ->
                                val isSelected = selectedBrand == brand
                                val chipBg by animateColorAsState(
                                    targetValue = if (isSelected) iCaseRed else Color.White,
                                    animationSpec = tween(200),
                                    label = "brandChipBg"
                                )
                                val chipBorder by animateColorAsState(
                                    targetValue = if (isSelected) iCaseRed else BorderLight,
                                    animationSpec = tween(200),
                                    label = "brandChipBorder"
                                )
                                val chipText by animateColorAsState(
                                    targetValue = if (isSelected) Color.White else iCaseNavy,
                                    animationSpec = tween(200),
                                    label = "brandChipText"
                                )
                                Card(
                                    modifier = Modifier
                                        .smoothPressClickable(pressedScale = 0.96f) {
                                            selectedBrand = if (selectedBrand == brand) null else brand
                                        }
                                        .testTag("brand_chip_$brand"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = chipBg),
                                    border = BorderStroke(1.dp, chipBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = brand,
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = chipText,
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

            // Best Quality Best Price Banner with Trust Badges
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 12.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = iCaseNavy),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(iCaseNavy, iCaseNavyElevated)
                                    )
                                )
                                .padding(spec.cardPadding)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Best Quality • Best Price",
                                        fontSize = spec.sp(18.5f),
                                        fontWeight = FontWeight.Black,
                                        color = iCaseGold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "100% Genuine Mobile Accessories in Edappal",
                                        fontSize = spec.sp(12),
                                        color = Color(0xFFD6E0EC),
                                        lineHeight = spec.sp(17)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(iCaseRed.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Crown",
                                        tint = iCaseGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("100% Genuine", "6-Mo Warranty", "1-Hr Local Delivery").forEach { tag ->
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            fontSize = spec.sp(10.5f),
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Product List Header
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (selectedBrand != null) "$selectedBrand Products" else if (selectedCategory == "All") "All Accessories" else selectedCategory,
                            fontSize = spec.sp(18),
                            fontWeight = FontWeight.Bold,
                            color = iCaseNavy,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${displayedProducts.size} items",
                            fontSize = spec.sp(13),
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (displayedProducts.isEmpty()) {
                item {
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No matching products found",
                                    fontSize = spec.sp(15.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Try resetting your filters or pick a popular category below.",
                                    fontSize = spec.sp(12.5f),
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Cases", "Fast Chargers", "Power banks", "Cables").forEach { quickCat ->
                                        Surface(
                                            color = SurfaceSubtle,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, BorderLight),
                                            modifier = Modifier.smoothPressClickable(pressedScale = 0.96f) {
                                                viewModel.selectedCategory.value = quickCat
                                                selectedBrand = null
                                                searchQuery = ""
                                                onlyFitsMyPhone = false
                                            }
                                        ) {
                                            Text(
                                                text = quickCat,
                                                fontSize = spec.sp(11.5f),
                                                fontWeight = FontWeight.Bold,
                                                color = iCaseNavy,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                val showAllInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = {
                                        viewModel.selectedCategory.value = "All"
                                        selectedBrand = null
                                        searchQuery = ""
                                        onlyFitsMyPhone = false
                                    },
                                    interactionSource = showAllInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                    shape = RoundedCornerShape(22.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .smoothPressScale(showAllInteraction, pressedScale = 0.95f)
                                ) {
                                    Text("Show All Products", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            } else {
                // Adaptive Multi-Column Products Grid
                items(displayedProducts.chunked(spec.gridColumns)) { row ->
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (spec.isCompactSmall) 8.dp else 12.dp)
                        ) {
                            row.forEachIndexed { colIdx, prod ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .staggeredReveal(
                                            index = colIdx,
                                            stepDelayMs = 90,
                                            maxDelayMs = 450,
                                            durationMs = 380
                                        )
                                ) {
                                    val ratingSummary = remember(publicProductReviews, prod.id, prod.name) {
                                        ReviewRatingHelper.summarizeProductRating(
                                            publicProductReviews,
                                            prod.id,
                                            prod.name
                                        )
                                    }
                                    val fitsPhone = DeviceCompatibilityHelper.doesProductFitPhone(
                                        product = prod,
                                        phoneBrand = selectedPhoneBrand,
                                        phoneModel = selectedPhoneModel
                                    )
                                    ProductCard(
                                        product = prod,
                                        ratingSummary = ratingSummary,
                                        isWishlisted = wishlistIds.contains(prod.id),
                                        onToggleWishlist = { viewModel.toggleWishlist(prod.id) },
                                        fitsPhone = fitsPhone,
                                        onClick = { onProductClick(prod) },
                                        onAddToCart = {
                                            viewModel.addToCart(prod)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Added ${prod.name} to cart")
                                            }
                                        }
                                    )
                                }
                            }
                            repeat(spec.gridColumns - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Verified Customer Reviews (Approved Product Reviews Only)
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 8.dp)
                    ) {
                        VerifiedPublicReviewsSection(
                            reviews = publicProductReviews,
                            onWriteReviewClick = { showReviewDialog = true }
                        )
                    }
                }
            }

            // Customer Support Section
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 14.dp)
                    ) {
                        CustomerSupportCard(
                            storePhone = storePhone,
                            storeWhatsapp = storeWhatsapp,
                            storeEmail = storeEmail,
                            storeHours = storeHours,
                            storeAddress = storeAddress
                        )
                    }
                }
            }

            // Brand Footer Banner
            item {
                BrandFooterBanner()
            }
        }
    }

    PhonePickerBottomSheet(
        visible = showPhonePickerSheet,
        currentBrand = selectedPhoneBrand,
        currentModel = selectedPhoneModel,
        onDismiss = { showPhonePickerSheet = false },
        onPhoneSelected = { brand, model ->
            viewModel.selectUserPhone(brand, model)
            if (brand.isBlank() && model.isBlank()) {
                onlyFitsMyPhone = false
            }
        }
    )

    if (showReviewDialog) {
        VerifiedReviewDialog(
            viewModel = viewModel,
            defaultCustomerName = customerProfile.name,
            onDismiss = { showReviewDialog = false },
            onSubmitted = { msg ->
                showReviewDialog = false
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
    }
}
