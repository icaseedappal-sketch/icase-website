package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceCompatibilityHelper
import com.example.data.ProductEntity
import com.example.data.ReviewRatingHelper
import com.example.data.ScreenGuardCatalog
import com.example.data.SelectedPhone
import com.example.ui.AppViewModel
import com.example.ui.Screen
import com.example.ui.components.BrandFooterBanner
import com.example.ui.components.CustomerSupportCard
import com.example.ui.components.ICaseLogo
import com.example.ui.components.MediaVideoPlayerDialog
import com.example.ui.components.PouchThumbImage
import com.example.ui.components.ProductCard
import com.example.ui.components.VerifiedPublicReviewsSection
import com.example.ui.components.VerifiedReviewDialog
import com.example.ui.components.gentleWiggle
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
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeDark
import com.example.ui.theme.iCaseOrangeLight
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class HomeCategoryCircle(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val bgColor: Color,
    val onClick: () -> Unit
)

private data class HomePromoSlide(
    val eyebrow: String,
    val title: String,
    val highlight: String,
    val ctaText: String,
    val bgStart: Color,
    val bgEnd: Color,
    val useHeroArtwork: Boolean,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onProductClick: (ProductEntity) -> Unit,
    onNavigateToRepair: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val allProducts by viewModel.allProducts.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val storePhone by viewModel.storePhone.collectAsState()
    val storeWhatsapp by viewModel.storeWhatsapp.collectAsState()
    val storeEmail by viewModel.storeEmail.collectAsState()
    val storeHours by viewModel.storeHours.collectAsState()
    val storeAddress by viewModel.storeAddress.collectAsState()
    val publicProductReviews by viewModel.publicProductReviews.collectAsState()
    val customerProfile by viewModel.customerProfile.collectAsState()
    val screenGuardConfig by viewModel.screenGuardConfig.collectAsState()

    val selectedPhone = remember(selectedPhoneBrand, selectedPhoneModel) {
        SelectedPhone(selectedPhoneBrand, selectedPhoneModel)
    }

    var searchQuery by remember { mutableStateOf("") }
    var onlyFitsMyPhone by remember { mutableStateOf(false) }
    var showPhonePickerSheet by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var activeVideoPreview by remember { mutableStateOf<Pair<String, String>?>(null) }

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val displayedProducts = remember(allProducts, searchQuery, onlyFitsMyPhone, selectedPhoneBrand, selectedPhoneModel) {
        allProducts.filter { prod ->
            val matchesSearch = if (searchQuery.isBlank()) true else {
                prod.name.contains(searchQuery, ignoreCase = true) ||
                    prod.description.contains(searchQuery, ignoreCase = true) ||
                    prod.category.contains(searchQuery, ignoreCase = true)
            }
            val matchesFit = if (!onlyFitsMyPhone || !selectedPhone.isSelected) true else {
                DeviceCompatibilityHelper.doesProductFitPhone(prod, selectedPhoneBrand, selectedPhoneModel)
            }
            matchesSearch && matchesFit
        }.sortedWith(
            compareByDescending<ProductEntity> { prod ->
                if (selectedPhone.isSelected &&
                    DeviceCompatibilityHelper.doesProductFitPhone(prod, selectedPhoneBrand, selectedPhoneModel)
                ) 1 else 0
            }.thenByDescending { it.isPopular }.thenBy { it.popularityRank }
        )
    }

    val promoSlides = remember(viewModel, onNavigateToRepair) {
        listOf(
            HomePromoSlide(
                eyebrow = "iCASE SPECIAL OFFER",
                title = "Phone Cases & Gear",
                highlight = "Up to 40% OFF",
                ctaText = "Shop Now",
                bgStart = Color(0xFF0A1128),
                bgEnd = Color(0xFF1E293B),
                useHeroArtwork = true,
                onClick = { viewModel.navigateToShopCategory("All") }
            ),
            HomePromoSlide(
                eyebrow = "EDGE-TO-EDGE PROTECTION",
                title = "9H Tempered Glass",
                highlight = "Custom Fit Today",
                ctaText = "Shop Now",
                bgStart = Color(0xFF1F2937),
                bgEnd = Color(0xFF374151),
                useHeroArtwork = false,
                onClick = { viewModel.navigateTo(Screen.ScreenGuards("TEMPERED_GLASS")) }
            ),
            HomePromoSlide(
                eyebrow = "DOORSTEP CARE • EDAPPAL",
                title = "Express Repair",
                highlight = "Free Home Pickup",
                ctaText = "Book Repair",
                bgStart = Color(0xFF141414),
                bgEnd = Color(0xFF2C1810),
                useHeroArtwork = false,
                onClick = { onNavigateToRepair() }
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { promoSlides.size })

    val homeCategories = remember(viewModel, onNavigateToRepair) {
        listOf(
            HomeCategoryCircle(
                label = "Cases",
                icon = Icons.Default.PhoneAndroid,
                tint = iCaseCharcoal,
                bgColor = Color(0xFFF3F4F6),
                onClick = { viewModel.navigateToShopCategory("Cases") }
            ),
            HomeCategoryCircle(
                label = "Tempered\nglass",
                icon = Icons.Default.Shield,
                tint = iCaseOrange,
                bgColor = iCaseOrangeLight,
                onClick = { viewModel.navigateTo(Screen.ScreenGuards("TEMPERED_GLASS")) }
            ),
            HomeCategoryCircle(
                label = "Chargers",
                icon = Icons.Default.ElectricalServices,
                tint = iCaseCharcoal,
                bgColor = Color(0xFFF3F4F6),
                onClick = { viewModel.navigateToShopCategory("Fast Chargers") }
            ),
            HomeCategoryCircle(
                label = "Earphones",
                icon = Icons.Default.Headphones,
                tint = iCaseCharcoal,
                bgColor = Color(0xFFF3F4F6),
                onClick = { viewModel.navigateToShopCategory("Audio") }
            ),
            HomeCategoryCircle(
                label = "Cables",
                icon = Icons.Default.Cable,
                tint = iCaseCharcoal,
                bgColor = Color(0xFFF3F4F6),
                onClick = { viewModel.navigateToShopCategory("Cables") }
            ),
            HomeCategoryCircle(
                label = "Power\nbanks",
                icon = Icons.Default.BatteryChargingFull,
                tint = iCaseCharcoal,
                bgColor = Color(0xFFF3F4F6),
                onClick = { viewModel.navigateToShopCategory("Power banks") }
            ),
            HomeCategoryCircle(
                label = "Repair",
                icon = Icons.Default.Build,
                tint = iCaseOrangeDark,
                bgColor = iCaseOrangeLight,
                onClick = { onNavigateToRepair() }
            )
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = if (spec.useNavRail) 24.dp else 96.dp)
    ) {
        // 1. Reference-aligned Top Row: Left Grid Icon | Center iCASE Logo + Phone Selector | Right Bell Icon
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                            )
                        )
                        .padding(horizontal = spec.horizontalPadding, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val gridInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { viewModel.navigateTo(Screen.Shop) },
                            interactionSource = gridInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .smoothPressScale(gridInteraction, pressedScale = 0.93f)
                                .testTag("home_top_grid_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GridView,
                                    contentDescription = "All Categories",
                                    tint = iCaseCharcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Center 5-tap iCASE Logo + Selected Phone Selector Chip
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Box(modifier = Modifier.testTag("app_logo_tap")) {
                                ICaseLogo(
                                    scale = 0.72f,
                                    showTagline = false,
                                    onClick = { viewModel.onLogoClicked() }
                                )
                            }
                            Surface(
                                color = if (selectedPhone.isSelected) iCaseOrangeLight else SurfaceSubtle,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedPhone.isSelected) iCaseOrange.copy(alpha = 0.35f) else BorderLight
                                ),
                                modifier = Modifier
                                    .smoothPressClickable(pressedScale = 0.96f) { showPhonePickerSheet = true }
                                    .testTag("home_phone_selector_chip")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = if (selectedPhone.isSelected) iCaseOrange else Color(0xFF6B7280),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (selectedPhone.isSelected) selectedPhone.displayName else "Select your phone",
                                        fontSize = spec.sp(11),
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedPhone.isSelected) iCaseOrangeDark else iCaseCharcoal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Change phone",
                                        tint = if (selectedPhone.isSelected) iCaseOrange else Color(0xFF6B7280),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        val bellInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { viewModel.navigateTo(Screen.TrackOrder) },
                            interactionSource = bellInteraction,
                            modifier = Modifier
                                .size(48.dp)
                                .smoothPressScale(bellInteraction, pressedScale = 0.93f)
                                .testTag("home_notifications_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Track Orders & Updates",
                                    tint = iCaseCharcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Rounded Search Pill Bar matching reference Screen 1
                    val searchBorderColor by animateColorAsState(
                        targetValue = if (searchQuery.isNotBlank()) iCaseOrange else Color.Transparent,
                        animationSpec = tween(200),
                        label = "homeSearchBorder"
                    )
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = SurfaceSubtle,
                        border = BorderStroke(
                            width = if (searchQuery.isNotBlank()) 1.5.dp else 0.5.dp,
                            color = if (searchQuery.isNotBlank()) searchBorderColor else BorderLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .animateContentSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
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
                                        text = "Search...",
                                        fontSize = spec.sp(14),
                                        color = Color(0xFF9CA3AF),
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
                                        color = iCaseCharcoal
                                    ),
                                    cursorBrush = SolidColor(iCaseOrange),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home_search_input")
                                )
                            }
                            AnimatedVisibility(
                                visible = searchQuery.isNotBlank(),
                                enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
                                exit = scaleOut() + fadeOut()
                            ) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = Color(0xFF6B7280),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(Color(0xFFD1D5DB))
                            )
                            IconButton(
                                onClick = { showPhonePickerSheet = true },
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("home_search_filter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Filter by phone model",
                                    tint = if (selectedPhone.isSelected) iCaseOrange else iCaseCharcoal,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Promo Banner Carousel with "Shop Now" button & pager indicator dots
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 4.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_promo_pager")
                    ) { pageIndex ->
                        val slide = promoSlides[pageIndex]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (pageIndex == 0) {
                                        Modifier.staggeredReveal(
                                            index = 0,
                                            stepDelayMs = 150,
                                            maxDelayMs = 900,
                                            slideOffsetDp = 18f,
                                            durationMs = 500
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .smoothPressClickable(pressedScale = 0.985f) { slide.onClick() }
                                .testTag("home_promo_banner_$pageIndex"),
                            shape = RoundedCornerShape(22.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (spec.isCompactSmall) 168.dp else 182.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(slide.bgStart, slide.bgEnd)
                                        )
                                    )
                            ) {
                                if (slide.useHeroArtwork) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_hero_clean_1796213693114),
                                        contentDescription = "iCASE Phone Accessories",
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.CenterEnd,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.horizontalGradient(
                                                    0.0f to slide.bgStart.copy(alpha = 0.95f),
                                                    0.55f to slide.bgStart.copy(alpha = 0.80f),
                                                    0.85f to slide.bgStart.copy(alpha = 0.30f),
                                                    1.0f to slide.bgStart.copy(alpha = 0.12f)
                                                )
                                            )
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp, vertical = 18.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                                        Text(
                                            text = slide.eyebrow,
                                            fontSize = spec.sp(10.5f),
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFB07A),
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = slide.title,
                                            fontSize = spec.sp(20),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = slide.highlight,
                                            fontSize = spec.sp(22),
                                            fontWeight = FontWeight.Black,
                                            color = iCaseGold,
                                            maxLines = 1
                                        )
                                    }

                                    val ctaInteraction = remember { MutableInteractionSource() }
                                    Button(
                                        onClick = { slide.onClick() },
                                        interactionSource = ctaInteraction,
                                        colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                        shape = RoundedCornerShape(22.dp),
                                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .smoothPressScale(ctaInteraction, pressedScale = 0.95f)
                                            .testTag("promo_shop_now_button_$pageIndex")
                                    ) {
                                        Text(
                                            text = slide.ctaText,
                                            fontSize = spec.sp(13),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                // Pager dots centered at bottom matching reference Screen 1
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(promoSlides.size) { dotIdx ->
                                        val isCurrent = pagerState.currentPage == dotIdx
                                        Box(
                                            modifier = Modifier
                                                .width(if (isCurrent) 16.dp else 6.dp)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCurrent) iCaseOrange else Color.White.copy(alpha = 0.55f)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Horizontal Row of 7 Round Category Icons
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spec.horizontalPadding, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.testTag("home_category_circles_row")
                ) {
                    itemsIndexed(homeCategories) { idx, cat ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .staggeredReveal(index = idx, stepDelayMs = 45, maxDelayMs = 315, durationMs = 420)
                                .smoothPressClickable(pressedScale = 0.93f) { cat.onClick() }
                                .testTag("home_cat_${cat.label.lowercase().replace("\n", "_").replace(" ", "_")}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(cat.bgColor)
                                    .border(1.dp, BorderLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.label.replace("\n", " "),
                                    tint = cat.tint,
                                    modifier = Modifier
                                        .size(25.dp)
                                        .then(
                                            if (cat.label == "Repair") Modifier.gentleWiggle() else Modifier
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = cat.label,
                                fontSize = spec.sp(11),
                                lineHeight = spec.sp(13.5f),
                                fontWeight = FontWeight.SemiBold,
                                color = iCaseCharcoal,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. "Special For You" + "See all" Section Header
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) "Special For You" else "Search Results (${displayedProducts.size})",
                            fontSize = spec.sp(19),
                            fontWeight = FontWeight.ExtraBold,
                            color = iCaseCharcoal,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "See all",
                            fontSize = spec.sp(13.5f),
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6B7280),
                            modifier = Modifier
                                .smoothPressClickable(pressedScale = 0.95f) {
                                    viewModel.navigateToShopCategory("All")
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("special_for_you_see_all")
                        )
                    }

                    if (selectedPhone.isSelected) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (onlyFitsMyPhone) iCaseGreen else iCaseGreenLight,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, iCaseGreen.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .smoothPressClickable(pressedScale = 0.95f) {
                                        onlyFitsMyPhone = !onlyFitsMyPhone
                                    }
                                    .testTag("home_fits_my_phone_filter")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (onlyFitsMyPhone) Color.White else Color(0xFF047857),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (onlyFitsMyPhone) "Showing: Fits ${selectedPhone.model}" else "Filter: Fits ${selectedPhone.model}",
                                        fontSize = spec.sp(11.5f),
                                        fontWeight = FontWeight.Bold,
                                        color = if (onlyFitsMyPhone) Color.White else Color(0xFF065F46),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // 6. "Special For You" 2-Column Product Grid
        if (displayedProducts.isEmpty()) {
            item {
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceSubtle),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching accessories found",
                                fontSize = spec.sp(15),
                                fontWeight = FontWeight.Bold,
                                color = iCaseCharcoal
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Reset filters or try another phone model.",
                                fontSize = spec.sp(12.5f),
                                color = Color(0xFF6B7280),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val emptyResetInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    searchQuery = ""
                                    onlyFitsMyPhone = false
                                },
                                interactionSource = emptyResetInteraction,
                                colors = ButtonDefaults.buttonColors(containerColor = iCaseOrange),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .smoothPressScale(emptyResetInteraction, pressedScale = 0.95f)
                            ) {
                                Text("Show All Accessories", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        } else {
            itemsIndexed(displayedProducts.chunked(spec.gridColumns)) { rowIdx, rowProducts ->
                ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spec.horizontalPadding, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (spec.isCompactSmall) 8.dp else 12.dp)
                    ) {
                        rowProducts.forEachIndexed { colIdx, product ->
                            val ratingSummary = remember(publicProductReviews, product.id, product.name) {
                                ReviewRatingHelper.summarizeProductRating(
                                    publicProductReviews,
                                    product.id,
                                    product.name
                                )
                            }
                            val fitsPhone = remember(product, selectedPhoneBrand, selectedPhoneModel) {
                                DeviceCompatibilityHelper.doesProductFitPhone(
                                    product,
                                    selectedPhoneBrand,
                                    selectedPhoneModel
                                )
                            }
                            val isWishlisted = wishlistIds.contains(product.id)
                            val revealIndex = if (rowIdx < 2) {
                                1 + rowIdx * spec.gridColumns + colIdx
                            } else {
                                colIdx
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .staggeredReveal(
                                        index = revealIndex,
                                        stepDelayMs = 150,
                                        maxDelayMs = 900,
                                        slideOffsetDp = 18f,
                                        durationMs = 500
                                    )
                            ) {
                                ProductCard(
                                    product = product,
                                    ratingSummary = ratingSummary,
                                    isWishlisted = isWishlisted,
                                    fitsPhone = fitsPhone,
                                    onToggleWishlist = {
                                        val added = viewModel.toggleWishlist(product.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (added) "Saved ${product.name} to Wishlist" else "Removed from Wishlist"
                                            )
                                        }
                                    },
                                    onClick = { onProductClick(product) },
                                    onAddToCart = {
                                        viewModel.addToCart(product)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Added ${product.name} to cart")
                                        }
                                    }
                                )
                            }
                        }
                        repeat(spec.gridColumns - rowProducts.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 7. Preserved Custom Protection & Doorstep Repair Care Section
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                val startingGlassPrice = remember(screenGuardConfig) {
                    ScreenGuardCatalog.startingTemperedGlassPrice(screenGuardConfig).roundToInt()
                }
                val startingLensPrice = remember(screenGuardConfig) {
                    ScreenGuardCatalog.startingCameraLensPrice(screenGuardConfig).roundToInt()
                }
                val startingPouchPrice = remember(screenGuardConfig) {
                    ScreenGuardCatalog.startingPouchPrice(screenGuardConfig).roundToInt()
                }
                val glassImg = remember(screenGuardConfig.temperedGlassImageUrl) {
                    ScreenGuardCatalog.resolveTemperedGlassImageUrl(screenGuardConfig)
                }
                val camImg = remember(screenGuardConfig.cameraLensImageUrl) {
                    ScreenGuardCatalog.resolveCameraLensImageUrl(screenGuardConfig)
                }
                val pouchImg = remember(screenGuardConfig.pouchCardImageUrl) {
                    ScreenGuardCatalog.resolvePouchCardImageUrl(screenGuardConfig)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Custom Fit Protection & Repair",
                            fontSize = spec.sp(17),
                            fontWeight = FontWeight.Bold,
                            color = iCaseCharcoal
                        )
                        Text(
                            text = "Configure",
                            fontSize = spec.sp(13),
                            fontWeight = FontWeight.Bold,
                            color = iCaseOrange,
                            modifier = Modifier
                                .smoothPressClickable(pressedScale = 0.95f) { viewModel.navigateTo(Screen.ScreenGuards()) }
                                .padding(4.dp)
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            ProtectionQuickTile(
                                title = "Tempered Glass",
                                subtitle = "From ₹$startingGlassPrice",
                                imageUrl = glassImg,
                                badge = if (selectedPhone.isSelected) "Fits ${selectedPhone.model}" else "All Models",
                                modifier = Modifier.staggeredReveal(index = 0, stepDelayMs = 150, maxDelayMs = 450, durationMs = 500),
                                onClick = { viewModel.navigateTo(Screen.ScreenGuards("TEMPERED_GLASS")) }
                            )
                        }
                        item {
                            ProtectionQuickTile(
                                title = "Camera Lens Guard",
                                subtitle = "From ₹$startingLensPrice",
                                imageUrl = camImg,
                                badge = "9H Sapphire",
                                modifier = Modifier.staggeredReveal(index = 1, stepDelayMs = 150, maxDelayMs = 450, durationMs = 500),
                                onClick = { viewModel.navigateTo(Screen.ScreenGuards("CAMERA_LENS")) }
                            )
                        }
                        item {
                            ProtectionQuickTile(
                                title = "Custom Pouches",
                                subtitle = "From ₹$startingPouchPrice",
                                imageUrl = pouchImg,
                                badge = "MagSafe & Armor",
                                modifier = Modifier.staggeredReveal(index = 2, stepDelayMs = 150, maxDelayMs = 450, durationMs = 500),
                                onClick = { viewModel.navigateTo(Screen.ScreenGuards("POUCHES")) }
                            )
                        }
                    }

                    // Compact Doorstep Repair Banner
                    Surface(
                        color = SurfaceSubtle,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredReveal(index = 0, stepDelayMs = 150, maxDelayMs = 300, durationMs = 500)
                            .smoothPressClickable(pressedScale = 0.985f) { onNavigateToRepair() }
                            .testTag("repair_spotlight_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iCaseOrangeLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TwoWheeler,
                                    contentDescription = "Doorstep Repair Pickup",
                                    tint = iCaseOrange,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .gentleWiggle()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Free Doorstep Repair Pickup",
                                    fontSize = spec.sp(14.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseCharcoal
                                )
                                Text(
                                    text = "Display, battery & charging repair by certified techs",
                                    fontSize = spec.sp(11.5f),
                                    color = Color(0xFF6B7280),
                                    maxLines = 2
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = iCaseOrange,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "Book",
                                    fontSize = spec.sp(12),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Verified Reviews
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 6.dp)
                ) {
                    VerifiedPublicReviewsSection(
                        reviews = publicProductReviews,
                        onWriteReviewClick = { showReviewDialog = true }
                    )
                }
            }
        }

        // 9. Customer Support Card
        item {
            ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.horizontalPadding, vertical = 10.dp)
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

        // 10. Brand Footer
        item {
            BrandFooterBanner()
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

    activeVideoPreview?.let { (title, url) ->
        MediaVideoPlayerDialog(
            title = title,
            videoUrl = url,
            onDismiss = { activeVideoPreview = null }
        )
    }
}

@Composable
private fun ProtectionQuickTile(
    title: String,
    subtitle: String,
    imageUrl: String,
    badge: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Card(
        modifier = modifier
            .width(164.dp)
            .smoothPressClickable(pressedScale = 0.96f) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(SurfaceSubtle)
            ) {
                PouchThumbImage(
                    imageUrl = imageUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = iCaseNavy.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = spec.sp(9.5f),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = title,
                    fontSize = spec.sp(13),
                    fontWeight = FontWeight.Bold,
                    color = iCaseCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = spec.sp(12),
                    fontWeight = FontWeight.Bold,
                    color = iCaseOrange
                )
            }
        }
    }
}
