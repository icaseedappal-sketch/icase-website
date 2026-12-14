package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DeviceCompatibilityHelper
import com.example.data.ProductEntity
import com.example.data.ReviewRatingHelper
import com.example.data.SelectedPhone
import com.example.ui.AppViewModel
import com.example.ui.components.AnimatedHeaderCartButton
import com.example.ui.components.ProductCard
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.components.staggeredReveal
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseCharcoal
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeLight
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import kotlinx.coroutines.launch

@Composable
fun CategoryProductsScreen(
    categoryName: String,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onOpenScreenGuards: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val spec = LocalResponsiveSpec.current
    val allProducts by viewModel.allProducts.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val phoneBrands by viewModel.phoneBrands.collectAsState()
    val phoneModels by viewModel.phoneModels.collectAsState()
    val publicProductReviews by viewModel.publicProductReviews.collectAsState()
    val scope = rememberCoroutineScope()

    val selectedPhone = remember(selectedPhoneBrand, selectedPhoneModel) {
        SelectedPhone(selectedPhoneBrand, selectedPhoneModel)
    }

    var searchQuery by remember(categoryName) { mutableStateOf("") }
    // Fits mine toggle ON by default when user has a selected phone
    var fitsMineOnly by remember(categoryName, selectedPhone.isSelected) {
        mutableStateOf(selectedPhone.isSelected)
    }
    var showPhonePickerSheet by remember { mutableStateOf(false) }

    val displayedProducts = remember(
        allProducts,
        categoryName,
        searchQuery,
        fitsMineOnly,
        selectedPhoneBrand,
        selectedPhoneModel
    ) {
        allProducts.filter { prod ->
            if (!prod.isVisible) return@filter false
            val matchesCat = DeviceCompatibilityHelper.matchesHomeCategory(prod, categoryName)
            val matchesSearch = if (searchQuery.isBlank()) true else {
                prod.name.contains(searchQuery, ignoreCase = true) ||
                    prod.description.contains(searchQuery, ignoreCase = true) ||
                    prod.category.contains(searchQuery, ignoreCase = true)
            }
            val matchesPhone = if (!fitsMineOnly || !selectedPhone.isSelected) true else {
                DeviceCompatibilityHelper.doesProductFitPhone(prod, selectedPhoneBrand, selectedPhoneModel)
            }
            matchesCat && matchesSearch && matchesPhone
        }.sortedWith(
            compareByDescending<ProductEntity> { prod ->
                if (selectedPhone.isSelected &&
                    DeviceCompatibilityHelper.doesProductFitPhone(prod, selectedPhoneBrand, selectedPhoneModel)
                ) 1 else 0
            }.thenByDescending { it.isFeatured }.thenByDescending { it.isPopular }.thenBy { it.popularityRank }
        )
    }

    val itemCountLabel = if (displayedProducts.size == 1) "1 item" else "${displayedProducts.size} items"
    val totalCartCount = cartItems.sumOf { it.quantity }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("category_products_screen")
    ) {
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
                                .testTag("category_products_back_button")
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
                                text = categoryName,
                                fontSize = spec.sp(18),
                                fontWeight = FontWeight.Bold,
                                color = iCaseNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = itemCountLabel,
                                fontSize = spec.sp(12),
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    AnimatedHeaderCartButton(
                        totalCartCount = totalCartCount,
                        onClick = onCartClick,
                        testTag = "category_products_cart_button"
                    )
                }
                HorizontalDivider(color = BorderLight, thickness = 1.dp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (spec.useNavRail) 24.dp else 96.dp)
        ) {
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val searchBorderColor by animateColorAsState(
                            targetValue = if (searchQuery.isNotBlank()) iCaseOrange else BorderLight,
                            animationSpec = tween(200),
                            label = "catSearchBorder"
                        )
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            border = BorderStroke(
                                width = if (searchQuery.isNotBlank()) 1.5.dp else 1.dp,
                                color = searchBorderColor
                            ),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search in $categoryName",
                                    tint = if (searchQuery.isNotBlank()) iCaseOrange else Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search in $categoryName...",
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
                                        cursorBrush = SolidColor(iCaseOrange),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("category_search_input")
                                    )
                                }
                                AnimatedVisibility(
                                    visible = searchQuery.isNotBlank(),
                                    enter = scaleIn() + fadeIn(),
                                    exit = scaleOut() + fadeOut()
                                ) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }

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
                                    .testTag("category_phone_chip")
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
                                        text = if (selectedPhone.isSelected) selectedPhone.displayName else "Select phone",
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
                                    color = if (fitsMineOnly) iCaseGreen else Color.White,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (fitsMineOnly) iCaseGreen else BorderLight
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .smoothPressClickable(pressedScale = 0.95f) {
                                            fitsMineOnly = !fitsMineOnly
                                        }
                                        .testTag("category_fits_mine_toggle")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = if (fitsMineOnly) Color.White else iCaseGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Fits mine",
                                            fontSize = spec.sp(11.5f),
                                            fontWeight = FontWeight.Bold,
                                            color = if (fitsMineOnly) Color.White else iCaseCharcoal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        if (categoryName.contains("Screen", ignoreCase = true) ||
                            categoryName.contains("Glass", ignoreCase = true)
                        ) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, iCaseRed.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .smoothPressClickable(pressedScale = 0.98f) { onOpenScreenGuards() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(iCaseRedLight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = iCaseRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Custom Screen & Lens Builder",
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = iCaseNavy
                                        )
                                        Text(
                                            text = "Configure 9H Matte, Privacy or Camera Glass →",
                                            fontSize = spec.sp(11),
                                            color = iCaseRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (displayedProducts.isEmpty()) {
                item {
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding, vertical = 12.dp),
                            shape = RoundedCornerShape(18.dp),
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
                                    text = "No items yet for your phone",
                                    fontSize = spec.sp(16),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (selectedPhone.isSelected) {
                                        "Message us on WhatsApp to check $categoryName stock for ${selectedPhone.displayName}."
                                    } else {
                                        "Message us on WhatsApp and our store team will help you right away."
                                    },
                                    fontSize = spec.sp(12.5f),
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                val waInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = {
                                        val phoneNote = if (selectedPhone.isSelected) " for ${selectedPhone.displayName}" else ""
                                        viewModel.openWhatsAppEnquiry(
                                            "Hi iCASE! I'm looking for $categoryName$phoneNote. Is it available?"
                                        )
                                    },
                                    interactionSource = waInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                    shape = RoundedCornerShape(22.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .smoothPressScale(waInteraction, pressedScale = 0.95f)
                                        .testTag("category_empty_whatsapp_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Ask on WhatsApp",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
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
                                            stepDelayMs = 80,
                                            maxDelayMs = 360,
                                            durationMs = 320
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
        }
    }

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
            if (brand.isBlank() && model.isBlank()) {
                fitsMineOnly = false
            } else {
                fitsMineOnly = true
            }
        }
    )
}
