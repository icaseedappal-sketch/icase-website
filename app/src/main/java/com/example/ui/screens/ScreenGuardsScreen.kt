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
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.components.AnimatedHeaderCartButton
import com.example.ui.components.BrandFooterBanner
import com.example.ui.components.CameraLensProtectionCard
import com.example.ui.components.GuardSampleVideoCard
import com.example.ui.components.InstallationOptionCard
import com.example.ui.components.PouchesFinderCard
import com.example.ui.components.TemperedGlassFinderCard
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.staggeredReveal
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
import kotlinx.coroutines.launch

@Composable
fun ScreenGuardsScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialSection: String = "",
    initialGlassType: String = ""
) {
    val spec = LocalResponsiveSpec.current
    val screenGuardConfig by viewModel.screenGuardConfig.collectAsState()
    val extendedSettings by viewModel.extendedSettings.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val totalCartCount = cartItems.sumOf { it.quantity }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val activeSectionIndex by remember {
        derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, 2) }
    }

    val installationOption = remember(extendedSettings) {
        if (extendedSettings.shopInstallEnabled) "Shop Installation"
        else if (extendedSettings.homeInstallEnabled) "Home Installation"
        else "Delivery / Pickup"
    }
    var selectedGlassTriple by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var selectedGlassDevice by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(initialSection) {
        val targetIndex = when (initialSection.uppercase()) {
            "TEMPERED_GLASS" -> 0
            "CAMERA_LENS" -> 1
            "POUCHES" -> 2
            else -> -1
        }
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    fun notifyAdded(label: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val res = snackbarHostState.showSnackbar(
                message = "Added $label to Cart",
                actionLabel = "View Cart",
                duration = SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed) {
                onCartClick()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("screen_guards_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("guards_back_button")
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
                                    text = "Screen Guards, Lens & Cases",
                                    fontSize = spec.sp(17.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Pick phone model • $installationOption",
                                    fontSize = spec.sp(11),
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        AnimatedHeaderCartButton(
                            totalCartCount = totalCartCount,
                            onClick = onCartClick,
                            testTag = "guards_cart_button"
                        )
                    }
                    // Quick-jump protection section pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = spec.horizontalPadding, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val sections = listOf(
                            Triple(0, "Tempered Glass", Icons.Default.Shield),
                            Triple(1, "Camera Lens", Icons.Default.CameraAlt),
                            Triple(2, "Pouches & Cases", Icons.Default.PhoneAndroid)
                        )
                        sections.forEach { (idx, title, icon) ->
                            val selected = activeSectionIndex == idx
                            val pillBg by animateColorAsState(
                                targetValue = if (selected) iCaseNavy else SurfaceSubtle,
                                animationSpec = tween(200),
                                label = "guardsTabBg_$idx"
                            )
                            val pillFg by animateColorAsState(
                                targetValue = if (selected) Color.White else iCaseNavy,
                                animationSpec = tween(200),
                                label = "guardsTabFg_$idx"
                            )
                            Surface(
                                color = pillBg,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, if (selected) iCaseNavy else BorderLight),
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .smoothPressClickable(pressedScale = 0.96f) {
                                        scope.launch { listState.animateScrollToItem(idx) }
                                    }
                                    .testTag("guards_quick_tab_$idx")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = pillFg,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = title,
                                        fontSize = spec.sp(12),
                                        fontWeight = FontWeight.Bold,
                                        color = pillFg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = BorderLight, thickness = 1.dp)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = if (spec.useNavRail) 24.dp else 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Tempered Glass Section
                item {
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        TemperedGlassFinderCard(
                            config = screenGuardConfig,
                            isHighlighted = initialSection.equals("TEMPERED_GLASS", ignoreCase = true),
                            initialGlassType = initialGlassType,
                            installationOption = installationOption,
                            onAddToCart = { brand, model, glassType ->
                                viewModel.addTemperedGlassToCart(brand, model, glassType, installationOption)
                                notifyAdded("$model ($glassType)")
                            },
                            onSelectionChanged = { brand, model, glassType ->
                                selectedGlassTriple = if (model.isNotBlank() && glassType.isNotBlank()) {
                                    Triple(brand, model, glassType)
                                } else {
                                    null
                                }
                                selectedGlassDevice = if (model.isNotBlank()) brand to model else null
                            },
                            onWhatsAppUvEnquiry = {
                                viewModel.openWhatsAppEnquiry(
                                    "Hi iCASE Edappal, I would like UV tempered glass options for a curved-display Samsung S series phone."
                                )
                            },
                            onWhatsAppOrder = { msg ->
                                viewModel.openWhatsAppEnquiry(msg)
                            },
                            modifier = Modifier
                                .padding(horizontal = spec.horizontalPadding)
                                .staggeredReveal(index = 0, stepDelayMs = 45)
                        )
                    }
                }

                // 2. Camera Lens Protection + Quick Combo Section
                item {
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        CameraLensProtectionCard(
                            config = screenGuardConfig,
                            isHighlighted = initialSection.equals("CAMERA_LENS", ignoreCase = true),
                            installationOption = installationOption,
                            selectedGlassSelection = selectedGlassTriple,
                            selectedGlassDevice = selectedGlassDevice,
                            onAddToCart = { brand, model ->
                                viewModel.addCameraLensToCart(brand, model, installationOption)
                                notifyAdded("$model Camera Lens")
                            },
                            onAddComboToCart = { gBrand, gModel, gType, cBrand, cModel ->
                                viewModel.addComboToCart(
                                    glassBrand = gBrand,
                                    glassModel = gModel,
                                    glassType = gType,
                                    cameraBrand = cBrand,
                                    cameraModel = cModel,
                                    installationOption = installationOption
                                )
                                notifyAdded("$gModel + Lens Combo")
                            },
                            onWhatsAppOrder = { msg ->
                                viewModel.openWhatsAppEnquiry(msg)
                            },
                            modifier = Modifier
                                .padding(horizontal = spec.horizontalPadding)
                                .staggeredReveal(index = 1, stepDelayMs = 45)
                        )
                    }
                }

                // 3. Separate Pouches Section (iPhone, Samsung S Series & WhatsApp for Other Android)
                item {
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        PouchesFinderCard(
                            config = screenGuardConfig,
                            isHighlighted = initialSection.equals("POUCHES", ignoreCase = true),
                            onAddPouchToCart = { brand, model, pouch, selectedColor ->
                                viewModel.addPouchToCart(brand, model, pouch, selectedColor)
                                val label = if (selectedColor.isNotBlank()) {
                                    "${pouch.name} • $selectedColor ($model)"
                                } else {
                                    "${pouch.name} ($model)"
                                }
                                notifyAdded(label)
                            },
                            onWhatsAppStockPhotos = {
                                viewModel.openWhatsAppEnquiry(
                                    "Hi iCASE Edappal, please share today's available pouch stock photos for my Android smartphone."
                                )
                            },
                            onWhatsAppOtherAndroidOrder = { msg ->
                                viewModel.openWhatsAppEnquiry(msg)
                            },
                            modifier = Modifier
                                .padding(horizontal = spec.horizontalPadding)
                                .staggeredReveal(index = 2, stepDelayMs = 45)
                        )
                    }
                }

                // 4. Compact 1-line Installation Note (authoritative selector lives in Checkout)
                item {
                    ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                        val installSummaryNote = remember(extendedSettings) {
                            when {
                                extendedSettings.shopInstallEnabled && extendedSettings.shopInstallCharge <= 0.0 ->
                                    "Free shop installation available — pick installation mode at checkout"
                                extendedSettings.homeInstallEnabled && extendedSettings.homeInstallCharge > 0.0 ->
                                    "Shop or Home installation (₹${extendedSettings.homeInstallCharge.toInt()}) selectable at checkout"
                                else ->
                                    "Installation & pickup options selectable at checkout"
                            }
                        }
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.horizontalPadding)
                                .testTag("installation_note_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = iCaseBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = installSummaryNote,
                                    fontSize = spec.sp(12),
                                    fontWeight = FontWeight.SemiBold,
                                    color = iCaseNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 5. Bottom Video Banner (hidden unless Admin configures demoVideoUrl in Settings)
                if (extendedSettings.demoVideoUrl.isNotBlank()) {
                    item {
                        ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
                            GuardSampleVideoCard(
                                videoUrl = extendedSettings.demoVideoUrl,
                                modifier = Modifier.padding(horizontal = spec.horizontalPadding)
                            )
                        }
                    }
                }

                item {
                    BrandFooterBanner()
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                    )
                )
                .padding(bottom = if (spec.useNavRail) 16.dp else 80.dp, start = 16.dp, end = 16.dp)
        )
    }
}
