package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DeviceCompatibilityHelper
import com.example.data.JsonHelper
import com.example.data.ProductColorOption
import com.example.data.ProductEntity
import com.example.data.ProductRatingSummary
import com.example.data.ReviewEntity
import com.example.data.ReviewRatingHelper
import com.example.data.SelectedPhone
import com.example.ui.AppViewModel
import com.example.ui.Screen
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MediaVideoPlayerDialog
import com.example.ui.components.NativeBottomSheetModal
import com.example.ui.components.PouchThumbImage
import com.example.ui.components.gentleWiggle
import com.example.ui.components.interactive3dTilt
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.ResponsiveSpec
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseCharcoal
import com.example.ui.theme.iCaseGold
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseGreenLight
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeDark
import com.example.ui.theme.iCaseOrangeLight
import com.example.ui.theme.iCaseRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ProductDetailTab(val title: String) {
    DESCRIPTION("Description"),
    SPECIFICATIONS("Specifications"),
    REVIEWS("Reviews")
}

@Composable
fun ProductDetailScreen(
    product: ProductEntity,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToRepair: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val spec = LocalResponsiveSpec.current
    val allProducts by viewModel.allProducts.collectAsState()
    val liveProduct = remember(allProducts, product) {
        allProducts.firstOrNull { it.id == product.id } ?: product
    }

    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val selectedPhone = remember(selectedPhoneBrand, selectedPhoneModel) {
        SelectedPhone(selectedPhoneBrand, selectedPhoneModel)
    }
    val fitsPhone = remember(liveProduct, selectedPhoneBrand, selectedPhoneModel) {
        DeviceCompatibilityHelper.doesProductFitPhone(liveProduct, selectedPhoneBrand, selectedPhoneModel)
    }

    val storePhone by viewModel.storePhone.collectAsState()
    val storeEmail by viewModel.storeEmail.collectAsState()
    val publicProductReviews by viewModel.publicProductReviews.collectAsState()
    val customerProfile by viewModel.customerProfile.collectAsState()
    val phoneBrands by viewModel.phoneBrands.collectAsState()
    val phoneModels by viewModel.phoneModels.collectAsState()
    val isAvailable = liveProduct.inStock && liveProduct.stockCount > 0
    val productReviews = remember(publicProductReviews, liveProduct.id, liveProduct.name) {
        ReviewRatingHelper.matchingReviews(publicProductReviews, liveProduct.id, liveProduct.name)
    }
    val ratingSummary = remember(publicProductReviews, liveProduct.id, liveProduct.name) {
        ReviewRatingHelper.summarizeProductRating(publicProductReviews, liveProduct.id, liveProduct.name)
    }

    var showWriteReviewDialog by remember { mutableStateOf(false) }
    var showPhonePickerSheet by remember { mutableStateOf(false) }
    var showVideoDialog by remember { mutableStateOf(false) }
    var quantity by remember { mutableIntStateOf(1) }
    var activeTab by remember { mutableStateOf(ProductDetailTab.DESCRIPTION) }

    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val isFavorite = wishlistIds.contains(liveProduct.id)

    val colorOptions = remember(liveProduct.colorOptionsJson) {
        JsonHelper.parseColorOptions(liveProduct.colorOptionsJson)
    }
    var selectedColorIndex by remember(liveProduct.id) { mutableIntStateOf(0) }
    val safeColorIndex = if (colorOptions.isNotEmpty()) {
        selectedColorIndex.coerceIn(0, colorOptions.lastIndex)
    } else {
        0
    }
    val activeColorName = colorOptions.getOrNull(safeColorIndex)?.name.orEmpty()

    fun shareProduct() {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out ${liveProduct.name} for ₹${"%,.0f".format(liveProduct.price)} at iCASE Edappal!"
                )
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share product"))
        } catch (_: Exception) {
        }
    }

    fun handleAddToCart() {
        viewModel.addToCart(liveProduct, quantity, activeColorName)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val res = snackbarHostState.showSnackbar(
                message = "Added $quantity × ${liveProduct.name} to cart",
                actionLabel = "View Cart",
                duration = SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed) {
                viewModel.navigateTo(Screen.Cart)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceSubtle)
            .testTag("product_detail_screen")
    ) {
        if (spec.isExpanded) {
            // Wide Tablet / Desktop Split Layout
            Column(modifier = Modifier.fillMaxSize()) {
                ProductTopShowcaseBar(
                    isFavorite = isFavorite,
                    onBack = onBack,
                    onShare = { shareProduct() },
                    onToggleWishlist = {
                        val added = viewModel.toggleWishlist(liveProduct.id)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (added) "Saved ${liveProduct.name} to Wishlist" else "Removed from Wishlist"
                            )
                        }
                    }
                )
                ResponsiveCenteredBox(
                    maxWidth = spec.browseMaxWidth,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = spec.horizontalPadding, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        ProductShowcaseHeroArea(
                            liveProduct = liveProduct,
                            dotCount = colorOptions.size.coerceAtLeast(3),
                            activeDot = safeColorIndex,
                            onDotSelected = { idx ->
                                if (idx < colorOptions.size) selectedColorIndex = idx
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                        )
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState())
                                        .padding(20.dp)
                                ) {
                                    ProductDetailSheetBody(
                                        liveProduct = liveProduct,
                                        selectedPhone = selectedPhone,
                                        fitsPhone = fitsPhone,
                                        onChangePhoneClick = { showPhonePickerSheet = true },
                                        colorOptions = colorOptions,
                                        safeColorIndex = safeColorIndex,
                                        onSelectColor = { selectedColorIndex = it },
                                        activeTab = activeTab,
                                        onSelectTab = { activeTab = it },
                                        ratingSummary = ratingSummary,
                                        productReviews = productReviews,
                                        storePhone = storePhone,
                                        storeEmail = storeEmail,
                                        onWatchVideo = { showVideoDialog = true },
                                        onCallSupport = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$storePhone")))
                                            } catch (_: Exception) {
                                            }
                                        },
                                        onNavigateToRepair = onNavigateToRepair,
                                        onWriteReviewClick = { showWriteReviewDialog = true },
                                        spec = spec
                                    )
                                }
                                StickyDarkAddToCartBar(
                                    quantity = quantity,
                                    inStock = isAvailable,
                                    onDecrease = { if (quantity > 1) quantity-- },
                                    onIncrease = { if (quantity < liveProduct.stockCount.coerceAtLeast(1)) quantity++ },
                                    onAddToCart = { handleAddToCart() },
                                    spec = spec,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Mobile Reference Screen 2 Layout: Top light gray showcase + rounded white bottom sheet + sticky dark bottom bar
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Light gray top showcase with overlaid Back / Share / Heart buttons & large product image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceSubtle)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ProductTopShowcaseBar(
                                isFavorite = isFavorite,
                                onBack = onBack,
                                onShare = { shareProduct() },
                                onToggleWishlist = {
                                    val added = viewModel.toggleWishlist(liveProduct.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (added) "Saved ${liveProduct.name} to Wishlist" else "Removed from Wishlist"
                                        )
                                    }
                                }
                            )
                            ProductShowcaseHeroArea(
                                liveProduct = liveProduct,
                                dotCount = colorOptions.size.coerceAtLeast(4),
                                activeDot = safeColorIndex,
                                onDotSelected = { idx ->
                                    if (idx < colorOptions.size) selectedColorIndex = idx
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    // Rounded White Sheet
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                        ) {
                            ProductDetailSheetBody(
                                liveProduct = liveProduct,
                                selectedPhone = selectedPhone,
                                fitsPhone = fitsPhone,
                                onChangePhoneClick = { showPhonePickerSheet = true },
                                colorOptions = colorOptions,
                                safeColorIndex = safeColorIndex,
                                onSelectColor = { selectedColorIndex = it },
                                activeTab = activeTab,
                                onSelectTab = { activeTab = it },
                                ratingSummary = ratingSummary,
                                productReviews = productReviews,
                                storePhone = storePhone,
                                storeEmail = storeEmail,
                                onWatchVideo = { showVideoDialog = true },
                                onCallSupport = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$storePhone")))
                                    } catch (_: Exception) {
                                    }
                                },
                                onNavigateToRepair = onNavigateToRepair,
                                onWriteReviewClick = { showWriteReviewDialog = true },
                                spec = spec
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                // Sticky Rounded Dark Bottom Bar (#141414) matching reference Screen 2
                Surface(
                    color = Color.White,
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        StickyDarkAddToCartBar(
                            quantity = quantity,
                            inStock = isAvailable,
                            onDecrease = { if (quantity > 1) quantity-- },
                            onIncrease = { if (quantity < liveProduct.stockCount.coerceAtLeast(1)) quantity++ },
                            onAddToCart = { handleAddToCart() },
                            spec = spec
                        )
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
        onPhoneSelected = { brand, model -> viewModel.selectUserPhone(brand, model) }
    )

    if (showVideoDialog && liveProduct.videoUrl.isNotBlank()) {
        MediaVideoPlayerDialog(
            title = liveProduct.name,
            videoUrl = liveProduct.videoUrl,
            onDismiss = { showVideoDialog = false }
        )
    }

    if (showWriteReviewDialog) {
        WriteProductReviewDialog(
            productName = liveProduct.name,
            defaultCustomerName = customerProfile.name,
            onDismiss = { showWriteReviewDialog = false },
            onSubmit = { refId, customerName, rating, comment, onError ->
                viewModel.submitProductReview(
                    productId = liveProduct.id,
                    productName = liveProduct.name,
                    referenceId = refId,
                    customerName = customerName,
                    rating = rating,
                    comment = comment
                ) { res ->
                    res.onSuccess {
                        showWriteReviewDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Review submitted! Visible once approved by Admin.")
                        }
                    }.onFailure { err ->
                        onError(err.message ?: "Could not submit review.")
                    }
                }
            }
        )
    }
}

@Composable
private fun ProductTopShowcaseBar(
    isFavorite: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onToggleWishlist: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val wishScale by animateFloatAsState(
        targetValue = if (!reducedMotion && isFavorite) 1.15f else 1f,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "detailHeartScale"
    )
    val backInteraction = remember { MutableInteractionSource() }
    val shareInteraction = remember { MutableInteractionSource() }
    val wishInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                )
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            interactionSource = backInteraction,
            modifier = Modifier
                .size(48.dp)
                .smoothPressScale(backInteraction, pressedScale = 0.92f)
                .testTag("detail_back_button")
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = iCaseCharcoal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
                onClick = onShare,
                interactionSource = shareInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .smoothPressScale(shareInteraction, pressedScale = 0.92f)
                    .testTag("detail_share_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share product",
                            tint = iCaseCharcoal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleWishlist,
                interactionSource = wishInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .smoothPressScale(wishInteraction, pressedScale = 0.92f)
                    .testTag("detail_wishlist_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isFavorite) iCaseOrange else iCaseCharcoal,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = wishScale
                                    scaleY = wishScale
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductShowcaseHeroArea(
    liveProduct: ProductEntity,
    dotCount: Int,
    activeDot: Int,
    onDotSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val scope = rememberCoroutineScope()
    val isAvailable = liveProduct.inStock && liveProduct.stockCount > 0
    val images = remember(liveProduct.imageUrl, liveProduct.extraImagesJson) {
        DeviceCompatibilityHelper.parseProductImages(liveProduct).ifEmpty { listOf("") }
    }
    val pagerState = rememberPagerState(pageCount = { images.size })
    val totalDots = if (images.size > 1) images.size else dotCount.coerceIn(3, 5)
    val currentActiveDot = if (images.size > 1) pagerState.currentPage else activeDot

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(spec.detailHeroHeight.coerceIn(210.dp, 290.dp))
                .interactive3dTilt(maxTiltX = 7f, maxTiltY = 10f, ambientMotion = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("product_image_pager")
                ) { pageIdx ->
                    PouchThumbImage(
                        imageUrl = images[pageIdx],
                        contentDescription = "${liveProduct.name} photo ${pageIdx + 1}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (liveProduct.isOneHourEligible) {
                    Surface(
                        color = iCaseOrange,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ElectricBolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "1-Hr Delivery",
                                fontSize = spec.sp(10.5f),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                Surface(
                    color = if (isAvailable) iCaseGreen else Color(0xFF6B7280),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (isAvailable) "In Stock" else "Out of Stock",
                        fontSize = spec.sp(10.5f),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalDots) { idx ->
                val isCurrent = idx == currentActiveDot
                Box(
                    modifier = Modifier
                        .width(if (isCurrent) 18.dp else 7.dp)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(if (isCurrent) iCaseCharcoal else Color(0xFFD1D5DB))
                        .clickable {
                            if (images.size > 1) {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            } else {
                                onDotSelected(idx)
                            }
                        }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductDetailSheetBody(
    liveProduct: ProductEntity,
    selectedPhone: SelectedPhone,
    fitsPhone: Boolean,
    onChangePhoneClick: () -> Unit,
    colorOptions: List<ProductColorOption>,
    safeColorIndex: Int,
    onSelectColor: (Int) -> Unit,
    activeTab: ProductDetailTab,
    onSelectTab: (ProductDetailTab) -> Unit,
    ratingSummary: ProductRatingSummary,
    productReviews: List<ReviewEntity>,
    storePhone: String,
    storeEmail: String,
    onWatchVideo: () -> Unit,
    onCallSupport: () -> Unit,
    onNavigateToRepair: () -> Unit,
    onWriteReviewClick: () -> Unit,
    spec: ResponsiveSpec
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Product Title
        Text(
            text = liveProduct.name,
            fontSize = spec.sp(21),
            lineHeight = spec.sp(26),
            fontWeight = FontWeight.ExtraBold,
            color = iCaseCharcoal
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Price + Seller Row matching Screen 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "₹${"%,.0f".format(liveProduct.price)}",
                    fontSize = spec.sp(22),
                    fontWeight = FontWeight.Black,
                    color = iCaseCharcoal
                )
                if (liveProduct.originalPrice > liveProduct.price) {
                    Text(
                        text = "₹${"%,.0f".format(liveProduct.originalPrice)}",
                        fontSize = spec.sp(14),
                        color = Color(0xFF9CA3AF),
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }
            Text(
                text = "Seller: iCASE Edappal",
                fontSize = spec.sp(12.5f),
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4B5563)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Orange Rating Badge + "Fits your phone" Compatibility Pill
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val avg = if (ratingSummary.reviewCount > 0) ratingSummary.averageRating else 4.8
            val countLabel = if (ratingSummary.reviewCount > 0) "${ratingSummary.reviewCount} Reviews" else "iCASE Verified"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.testTag("product_detail_rating_badge")
            ) {
                Surface(
                    color = iCaseOrange,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${"%.1f".format(avg)}",
                            fontSize = spec.sp(11.5f),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "($countLabel)",
                    fontSize = spec.sp(12),
                    color = Color(0xFF6B7280)
                )
            }

            if (fitsPhone && selectedPhone.isSelected) {
                Surface(
                    color = iCaseGreenLight,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, iCaseGreen.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .smoothPressClickable(pressedScale = 0.96f) { onChangePhoneClick() }
                        .testTag("detail_fits_phone_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF047857),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Fits your phone (${selectedPhone.model})",
                            fontSize = spec.sp(11.5f),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF065F46),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Surface(
                    color = SurfaceSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .smoothPressClickable(pressedScale = 0.96f) { onChangePhoneClick() }
                        .testTag("detail_select_phone_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = iCaseOrange,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (selectedPhone.isSelected) "Check fit (${selectedPhone.model})" else "Select phone to check fit",
                            fontSize = spec.sp(11.5f),
                            fontWeight = FontWeight.SemiBold,
                            color = iCaseCharcoal
                        )
                    }
                }
            }
        }

        // Color Selector
        if (colorOptions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            val activeColor = colorOptions[safeColorIndex]
            Column(modifier = Modifier.testTag("product_color_selector")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Color",
                        fontSize = spec.sp(16),
                        fontWeight = FontWeight.Bold,
                        color = iCaseCharcoal
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• ${activeColor.name}",
                        fontSize = spec.sp(13),
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6B7280)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colorOptions.forEachIndexed { index, option ->
                        val isSelected = safeColorIndex == index
                        val parsedColor = remember(option.hex) {
                            try {
                                Color(android.graphics.Color.parseColor(option.hex))
                            } catch (_: Exception) {
                                Color(0xFF1F2937)
                            }
                        }
                        val swatchScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "swatchScale"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (isSelected) iCaseCharcoal else Color(0xFFD1D5DB),
                            animationSpec = tween(180),
                            label = "swatchBorderColor"
                        )
                        val borderWidth by animateDpAsState(
                            targetValue = if (isSelected) 2.5.dp else 1.dp,
                            animationSpec = tween(180),
                            label = "swatchBorderWidth"
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .smoothPressClickable(pressedScale = 0.92f) { onSelectColor(index) }
                                .testTag("product_color_option_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        scaleX = swatchScale
                                        scaleY = swatchScale
                                    }
                                    .clip(CircleShape)
                                    .border(borderWidth, borderColor, CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(parsedColor)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 3-Tab Pill Switcher matching Reference Screen 2: Description | Specifications | Reviews
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductDetailTab.entries.forEach { tab ->
                val isSelected = activeTab == tab
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) iCaseOrange else Color.Transparent,
                    animationSpec = tween(180),
                    label = "tabBg_${tab.name}"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else iCaseCharcoal,
                    animationSpec = tween(180),
                    label = "tabFg_${tab.name}"
                )
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .smoothPressClickable(pressedScale = 0.96f) { onSelectTab(tab) }
                        .testTag("product_tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.title,
                            fontSize = spec.sp(12.5f),
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Active Tab Body
        when (activeTab) {
            ProductDetailTab.DESCRIPTION -> {
                Text(
                    text = liveProduct.description,
                    fontSize = spec.sp(14),
                    color = Color(0xFF4B5563),
                    lineHeight = spec.sp(21)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = SurfaceSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = iCaseOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "iCASE Care & Guarantee",
                                fontSize = spec.sp(13.5f),
                                fontWeight = FontWeight.Bold,
                                color = iCaseCharcoal
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (liveProduct.isOneHourEligible) {
                                "• Eligible for 1-Hour Express delivery in Edappal.\n• 100% Genuine quality check at doorstep."
                            } else {
                                "• Local delivery in 2–4 hours.\n• 100% Genuine quality check at doorstep."
                            },
                            fontSize = spec.sp(12.5f),
                            color = Color(0xFF4B5563),
                            lineHeight = spec.sp(18)
                        )
                    }
                }

                if (liveProduct.videoUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val videoInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onWatchVideo,
                        interactionSource = videoInteraction,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .smoothPressScale(videoInteraction, pressedScale = 0.96f)
                            .testTag("detail_watch_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = iCaseOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Watch Product Video",
                            fontSize = spec.sp(13.5f),
                            fontWeight = FontWeight.Bold,
                            color = iCaseCharcoal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = iCaseOrangeLight,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .smoothPressClickable(pressedScale = 0.985f) { onNavigateToRepair() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = iCaseOrangeDark,
                            modifier = Modifier
                                .size(22.dp)
                                .gentleWiggle()
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need Device Repair?",
                                fontSize = spec.sp(14),
                                fontWeight = FontWeight.Bold,
                                color = iCaseCharcoal
                            )
                            Text(
                                text = "Free doorstep pickup by iCASE technicians",
                                fontSize = spec.sp(12),
                                color = Color(0xFF4B5563)
                            )
                        }
                        Text(
                            text = "Book →",
                            fontSize = spec.sp(13),
                            fontWeight = FontWeight.Bold,
                            color = iCaseOrangeDark
                        )
                    }
                }
            }

            ProductDetailTab.SPECIFICATIONS -> {
                Surface(
                    color = SurfaceSubtle,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_specifications_panel")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SpecificationRow("Category", liveProduct.category, spec)
                        HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 8.dp))
                        SpecificationRow(
                            "Availability",
                            if (liveProduct.inStock && liveProduct.stockCount > 0) "In Stock (${liveProduct.stockCount} units)" else "Out of Stock",
                            spec
                        )
                        HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 8.dp))
                        SpecificationRow(
                            "Delivery",
                            if (liveProduct.isOneHourEligible) "1-Hour Express Local Delivery" else "Same-Day Standard Delivery",
                            spec
                        )
                        HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 8.dp))
                        SpecificationRow(
                            "Phone Fit",
                            if (selectedPhone.isSelected) {
                                if (fitsPhone) "Fits ${selectedPhone.displayName}" else "Universal / Check model"
                            } else {
                                "Select phone to verify"
                            },
                            spec
                        )
                        HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 8.dp))
                        SpecificationRow("Warranty", "6 Months Replacement Support", spec)
                        HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 8.dp))
                        SpecificationRow("Seller", "iCASE Edappal, Malappuram", spec)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .smoothPressClickable(pressedScale = 0.985f) { onCallSupport() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = iCaseOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Questions? Call $storePhone or email $storeEmail",
                            fontSize = spec.sp(12.5f),
                            color = iCaseCharcoal,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            ProductDetailTab.REVIEWS -> {
                ProductReviewsCard(
                    ratingSummary = ratingSummary,
                    reviews = productReviews,
                    onWriteReviewClick = onWriteReviewClick,
                    spec = spec
                )
            }
        }
    }
}

@Composable
private fun SpecificationRow(label: String, value: String, spec: ResponsiveSpec) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = spec.sp(13),
            color = Color(0xFF6B7280),
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            fontSize = spec.sp(13),
            fontWeight = FontWeight.Bold,
            color = iCaseCharcoal,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun StickyDarkAddToCartBar(
    quantity: Int,
    inStock: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onAddToCart: () -> Unit,
    spec: ResponsiveSpec,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    var addTapCount by remember { mutableIntStateOf(0) }
    var isRecentlyAdded by remember { mutableStateOf(false) }

    LaunchedEffect(addTapCount) {
        if (addTapCount > 0) {
            isRecentlyAdded = true
            delay(1600L)
            isRecentlyAdded = false
        }
    }

    val decreaseInteraction = remember { MutableInteractionSource() }
    val increaseInteraction = remember { MutableInteractionSource() }
    val addInteraction = remember { MutableInteractionSource() }
    val addBtnColor by animateColorAsState(
        targetValue = when {
            !inStock -> Color(0xFF4B5563)
            isRecentlyAdded -> iCaseGreen
            else -> iCaseOrange
        },
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 200),
        label = "detailAddBtnColor"
    )

    Surface(
        color = iCaseCharcoal,
        shape = RoundedCornerShape(34.dp),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Quantity Stepper inside dark rounded pill matching Screen 2
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.55f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    IconButton(
                        onClick = onDecrease,
                        interactionSource = decreaseInteraction,
                        modifier = Modifier
                            .size(40.dp)
                            .smoothPressScale(decreaseInteraction, pressedScale = 0.88f)
                            .testTag("detail_qty_decrease")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease quantity",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "$quantity",
                        fontSize = spec.sp(15),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(
                        onClick = onIncrease,
                        interactionSource = increaseInteraction,
                        modifier = Modifier
                            .size(40.dp)
                            .smoothPressScale(increaseInteraction, pressedScale = 0.88f)
                            .testTag("detail_qty_increase")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase quantity",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = {
                    addTapCount++
                    onAddToCart()
                },
                enabled = inStock,
                interactionSource = addInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = addBtnColor,
                    disabledContainerColor = Color(0xFF4B5563)
                ),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .smoothPressScale(addInteraction, enabled = inStock, pressedScale = 0.95f)
                    .testTag("detail_add_to_cart")
            ) {
                if (isRecentlyAdded && inStock) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = when {
                        !inStock -> "Out of Stock"
                        isRecentlyAdded -> "Added"
                        else -> "Add to Cart"
                    },
                    fontSize = spec.sp(15),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductReviewsCard(
    ratingSummary: ProductRatingSummary,
    reviews: List<ReviewEntity>,
    onWriteReviewClick: () -> Unit,
    spec: ResponsiveSpec
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_detail_reviews_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceSubtle),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                        text = "Customer Ratings & Reviews",
                        fontSize = spec.sp(15.5f),
                        fontWeight = FontWeight.Bold,
                        color = iCaseCharcoal
                    )
                    if (ratingSummary.reviewCount > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = iCaseOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${"%.1f".format(ratingSummary.averageRating)} / 5 • ${ratingSummary.reviewCount} review${if (ratingSummary.reviewCount == 1) "" else "s"}",
                                fontSize = spec.sp(12.5f),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4B5563)
                            )
                        }
                    } else {
                        Text(
                            text = "No customer reviews published yet",
                            fontSize = spec.sp(12),
                            color = Color(0xFF6B7280)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onWriteReviewClick,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, iCaseOrange),
                    modifier = Modifier
                        .heightIn(min = 42.dp)
                        .testTag("write_product_review_button")
                ) {
                    Text(
                        text = "Write Review ★",
                        fontSize = spec.sp(12),
                        fontWeight = FontWeight.Bold,
                        color = iCaseOrange
                    )
                }
            }

            if (reviews.isNotEmpty()) {
                reviews.take(10).forEach { review ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, BorderLight, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = review.customerName,
                                    fontSize = spec.sp(13),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (review.isVerified) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Purchase",
                                        tint = iCaseGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = if (idx < review.rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                                        contentDescription = null,
                                        tint = if (idx < review.rating) iCaseOrange else Color(0xFFD1D5DB),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = review.comment,
                            fontSize = spec.sp(13),
                            color = Color(0xFF374151),
                            lineHeight = spec.sp(18)
                        )
                        if (review.adminReply.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(iCaseLightBlue)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "iCASE Reply: ${review.adminReply}",
                                    fontSize = spec.sp(11.5f),
                                    color = iCaseNavy,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Text(
                            text = "${if (review.isVerified) "Verified Purchase • " else ""}${dateFormat.format(Date(review.createdAt))}",
                            fontSize = spec.sp(10.5f),
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WriteProductReviewDialog(
    productName: String,
    defaultCustomerName: String,
    onDismiss: () -> Unit,
    onSubmit: (
        referenceId: String,
        customerName: String,
        rating: Int,
        comment: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    val spec = LocalResponsiveSpec.current
    var rating by remember { mutableIntStateOf(5) }
    var customerName by remember { mutableStateOf(defaultCustomerName) }
    var referenceId by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    NativeBottomSheetModal(
        visible = true,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Rate & Review", fontWeight = FontWeight.Bold, color = iCaseCharcoal, fontSize = spec.sp(18))
                Text(productName, fontSize = spec.sp(12.5f), color = iCaseOrange, fontWeight = FontWeight.SemiBold)
            }
        },
        actions = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel")
            }
            val submitReviewInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    if (comment.isBlank()) {
                        errorMsg = "Please write a short review comment."
                        return@Button
                    }
                    errorMsg = null
                    onSubmit(referenceId, customerName, rating, comment) { msg ->
                        errorMsg = msg
                    }
                },
                interactionSource = submitReviewInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(submitReviewInteraction, pressedScale = 0.95f)
                    .testTag("submit_product_review_button")
            ) {
                Text("Submit Review", color = Color.White)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Your Star Rating", fontSize = spec.sp(12.5f), fontWeight = FontWeight.Bold, color = iCaseCharcoal)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..5).forEach { star ->
                    IconButton(
                        onClick = { rating = star },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("product_review_star_$star")
                    ) {
                        Icon(
                            imageVector = if (star <= rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = "$star Star",
                            tint = if (star <= rating) iCaseOrange else Color(0xFFD1D5DB),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Your Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_review_name_input")
            )
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Write your experience *") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_review_comment_input")
            )
            OutlinedTextField(
                value = referenceId,
                onValueChange = { referenceId = it },
                label = { Text("Order ID (Optional, e.g. ORD-12345)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_review_ref_input")
            )
            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    fontSize = spec.sp(12),
                    color = iCaseRed,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
