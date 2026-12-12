package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.GoogleAuthHelper
import com.example.data.SelectedPhone
import com.example.ui.AppViewModel
import com.example.ui.Screen
import com.example.ui.components.BrandFooterBanner
import com.example.ui.components.CustomerSupportCard
import com.example.ui.components.NativeBottomSheetModal
import com.example.ui.components.ProfileDetailsDialog
import com.example.ui.components.smoothPressClickable
import com.example.ui.components.smoothPressScale
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGold
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseNavyElevated
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeLight
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: AppViewModel,
    @Suppress("UNUSED_PARAMETER") onTrackOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profile by viewModel.customerProfile.collectAsState()
    val myOrders by viewModel.myOrders.collectAsState()
    val myRepairs by viewModel.myRepairs.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val selectedPhoneBrand by viewModel.selectedPhoneBrand.collectAsState()
    val selectedPhoneModel by viewModel.selectedPhoneModel.collectAsState()
    val selectedPhone = remember(selectedPhoneBrand, selectedPhoneModel) {
        SelectedPhone(selectedPhoneBrand, selectedPhoneModel)
    }

    val storeName by viewModel.storeName.collectAsState()
    val storePhone by viewModel.storePhone.collectAsState()
    val storeWhatsapp by viewModel.storeWhatsapp.collectAsState()
    val storeEmail by viewModel.storeEmail.collectAsState()
    val storeAddress by viewModel.storeAddress.collectAsState()
    val storeHours by viewModel.storeHours.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showPhonePickerSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSupportCard by remember { mutableStateOf(false) }
    var authStatusMessage by remember { mutableStateOf<String?>(null) }

    val isProfileBlank = !profile.isLoggedIn &&
        profile.name.isBlank() &&
        profile.phone.isBlank() &&
        !profile.isGoogleSignedIn

    BackHandler(enabled = showSupportCard) {
        showSupportCard = false
    }

    fun triggerGoogleSignIn() {
        authStatusMessage = null
        GoogleAuthHelper.onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { user ->
                viewModel.onGoogleUserAuthenticated(user)
                authStatusMessage = null
            },
            onAuthError = { err ->
                authStatusMessage = err
            }
        )
    }

    ProfileDetailsDialog(
        visible = showEditProfileDialog,
        title = "Edit Profile",
        initialProfile = profile,
        initialName = profile.name,
        initialPhone = profile.phone,
        initialWhatsapp = profile.whatsapp,
        initialAddress = profile.address,
        showAddressField = false,
        requireAddress = false,
        onDismiss = { showEditProfileDialog = false },
        onSave = { name, phone, whatsapp, address ->
            viewModel.updateCustomerProfile(name, phone, whatsapp, address)
            authStatusMessage = null
            showEditProfileDialog = false
        }
    )

    PhonePickerBottomSheet(
        visible = showPhonePickerSheet,
        currentBrand = selectedPhoneBrand,
        currentModel = selectedPhoneModel,
        onDismiss = { showPhonePickerSheet = false },
        onPhoneSelected = { brand, model ->
            viewModel.selectUserPhone(brand, model)
        }
    )

    NativeBottomSheetModal(
        visible = showAboutDialog,
        onDismissRequest = { showAboutDialog = false },
        title = {
            Text(
                text = "About $storeName",
                fontWeight = FontWeight.Bold,
                color = iCaseNavy,
                fontSize = spec.sp(18)
            )
        },
        actions = {
            val gotItInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            Button(
                onClick = { showAboutDialog = false },
                interactionSource = gotItInteraction,
                colors = ButtonDefaults.buttonColors(containerColor = iCaseRed),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .smoothPressScale(gotItInteraction, pressedScale = 0.95f)
            ) {
                Text("Got it")
            }
        }
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = "$storeName is your trusted mobile accessories & express repair center located at $storeAddress.",
                fontSize = spec.sp(14),
                color = Color(0xFF334155)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "• Phone: $storePhone", fontSize = spec.sp(13), color = iCaseNavy, fontWeight = FontWeight.Medium)
            Text(text = "• Email: $storeEmail", fontSize = spec.sp(13), color = iCaseNavy, fontWeight = FontWeight.Medium)
            Text(text = "• Hours: $storeHours", fontSize = spec.sp(13), color = iCaseNavy, fontWeight = FontWeight.Medium)
            Text(text = "• Express 1-Hour local home delivery", fontSize = spec.sp(13), color = Color.Gray)
            Text(text = "• Free doorstep repair pickup & return", fontSize = spec.sp(13), color = Color.Gray)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(bottom = if (spec.useNavRail) 24.dp else 100.dp)
    ) {
        // Premium Navy Hero Header + Quick Activity Stats
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(iCaseNavy, iCaseNavyElevated)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(vertical = if (spec.isCompactSmall) 18.dp else 22.dp, horizontal = spec.horizontalPadding),
                contentAlignment = Alignment.Center
            ) {
                ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val avatarSize = if (spec.isCompactSmall) 66.dp else 76.dp
                        Box(
                            modifier = Modifier
                                .size(avatarSize)
                                .clip(CircleShape)
                                .border(2.5.dp, iCaseRed, CircleShape)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User Avatar",
                                tint = iCaseNavy,
                                modifier = Modifier.size(if (spec.isCompactSmall) 36.dp else 42.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = when {
                                profile.name.isNotBlank() -> profile.name
                                profile.email.isNotBlank() -> profile.email.substringBefore("@")
                                profile.phone.isNotBlank() -> profile.phone
                                else -> "Welcome to iCASE"
                            },
                            fontSize = spec.sp(20),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        val subtitleText = when {
                            profile.phone.isNotBlank() && profile.email.isNotBlank() -> "${profile.phone} • ${profile.email}"
                            profile.email.isNotBlank() -> profile.email
                            profile.phone.isNotBlank() -> profile.phone
                            else -> "Sign in with Google to sync orders & repairs"
                        }
                        Text(
                            text = subtitleText,
                            fontSize = spec.sp(12.5f),
                            color = Color(0xFFD6E0EC),
                            textAlign = TextAlign.Center
                        )

                        if (profile.isGoogleSignedIn) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iCaseGreen.copy(alpha = 0.22f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF4ADE80),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Google Verified Account",
                                    fontSize = spec.sp(11),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF86EFAC)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .smoothPressClickable(pressedScale = 0.95f) { showEditProfileDialog = true }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("profile_edit_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = iCaseNavy,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Edit Profile",
                                    fontSize = spec.sp(13),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseNavy
                                )
                            }

                            if (!profile.isGoogleSignedIn) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(iCaseRed)
                                        .smoothPressClickable(pressedScale = 0.95f) { triggerGoogleSignIn() }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("profile_google_signin_button"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "G",
                                        fontSize = spec.sp(14),
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Google Sign-In",
                                        fontSize = spec.sp(13),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (authStatusMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = authStatusMessage!!,
                                fontSize = spec.sp(12),
                                color = Color(0xFFFCA5A5),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 3-Column Quick-Access Summary Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileStatPill(
                                count = myOrders.size.toString(),
                                label = "Orders",
                                onClick = { viewModel.navigateTo(Screen.MyOrders) },
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )
                            ProfileStatPill(
                                count = myRepairs.size.toString(),
                                label = "Repairs",
                                onClick = { viewModel.navigateTo(Screen.MyRepairs) },
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )
                            ProfileStatPill(
                                count = wishlistIds.size.toString(),
                                label = "Wishlist",
                                onClick = { viewModel.navigateTo(Screen.Wishlist) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Section 1: My Activity & Saved
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Column(modifier = Modifier.padding(horizontal = spec.horizontalPadding)) {
                    Text(
                        text = "My Activity & Saved",
                        fontSize = spec.sp(13),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BorderLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                    ) {
                        Column {
                            ProfileMenuItemRow(
                                icon = Icons.Default.ShoppingBag,
                                iconTint = iCaseRed,
                                iconBg = iCaseRedLight,
                                title = "My Orders",
                                subtitle = "Track purchases & invoices",
                                badge = if (myOrders.isNotEmpty()) "${myOrders.size}" else null,
                                modifier = Modifier.testTag("profile_my_orders_row"),
                                onClick = { viewModel.navigateTo(Screen.MyOrders) }
                            )
                            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

                            ProfileMenuItemRow(
                                icon = Icons.Default.Build,
                                iconTint = iCaseBlue,
                                iconBg = iCaseLightBlue,
                                title = "My Repairs",
                                subtitle = "Live repair & doorstep pickup status",
                                badge = if (myRepairs.isNotEmpty()) "${myRepairs.size}" else null,
                                modifier = Modifier.testTag("profile_my_repairs_row"),
                                onClick = { viewModel.navigateTo(Screen.MyRepairs) }
                            )
                            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

                            ProfileMenuItemRow(
                                icon = Icons.Default.LocationOn,
                                iconTint = Color(0xFF15803D),
                                iconBg = Color(0xFFDCFCE7),
                                title = "My Addresses",
                                subtitle = profile.address.ifBlank { "Add delivery & pickup address" },
                                badge = if (profile.address.isNotBlank()) "1" else null,
                                modifier = Modifier.testTag("profile_my_addresses_row"),
                                onClick = { viewModel.navigateTo(Screen.MyAddresses) }
                            )
                            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

                            ProfileMenuItemRow(
                                icon = Icons.Default.Favorite,
                                iconTint = Color(0xFFBE123C),
                                iconBg = Color(0xFFFFE4E6),
                                title = "Wishlist",
                                subtitle = "Saved accessories & quick buy",
                                badge = if (wishlistIds.isNotEmpty()) "${wishlistIds.size}" else null,
                                modifier = Modifier.testTag("profile_wishlist_row"),
                                onClick = { viewModel.navigateTo(Screen.Wishlist) }
                            )
                            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

                            ProfileMenuItemRow(
                                icon = Icons.Default.PhoneAndroid,
                                iconTint = iCaseOrange,
                                iconBg = iCaseOrangeLight,
                                title = "My Phone Model",
                                subtitle = if (selectedPhone.isSelected) selectedPhone.displayName else "Select phone to see \"Fits your phone\" tags",
                                modifier = Modifier.testTag("profile_phone_model_row"),
                                onClick = { showPhonePickerSheet = true }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Section 2: Support & Account
        item {
            ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                Column(modifier = Modifier.padding(horizontal = spec.horizontalPadding)) {
                    Text(
                        text = "Support & Account",
                        fontSize = spec.sp(13),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BorderLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                    ) {
                        Column {
                            ProfileMenuItemRow(
                                icon = Icons.Default.HeadsetMic,
                                iconTint = iCaseNavy,
                                iconBg = SurfaceSubtle,
                                title = "Support",
                                subtitle = "Call, WhatsApp or visit Edappal store",
                                modifier = Modifier.testTag("profile_support_row"),
                                onClick = { showSupportCard = !showSupportCard }
                            )
                            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

                            ProfileMenuItemRow(
                                icon = Icons.Default.Info,
                                iconTint = Color(0xFF475569),
                                iconBg = SurfaceSubtle,
                                title = "About iCASE",
                                subtitle = "Store hours, warranty & contact info",
                                modifier = Modifier.testTag("profile_about_row"),
                                onClick = { showAboutDialog = true }
                            )

                            if (!isProfileBlank) {
                                HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))
                                ProfileMenuItemRow(
                                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                                    iconTint = iCaseRed,
                                    iconBg = iCaseRedLight,
                                    title = "Logout",
                                    subtitle = "Sign out from this device",
                                    isDestructive = true,
                                    modifier = Modifier.testTag("profile_logout_row"),
                                    onClick = {
                                        GoogleAuthHelper.signOut(credentialManager, scope) {
                                            viewModel.clearCustomerProfile()
                                            viewModel.navigateToHome()
                                        }
                                        showSupportCard = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = showSupportCard,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))
                    ResponsiveCenteredBox(maxWidth = spec.formMaxWidth) {
                        Box(modifier = Modifier.padding(horizontal = spec.horizontalPadding)) {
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
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }

        item {
            BrandFooterBanner()
        }
    }
}

@Composable
private fun ProfileStatPill(
    count: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .smoothPressClickable(pressedScale = 0.95f) { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            fontSize = spec.sp(17),
            fontWeight = FontWeight.Black,
            color = iCaseGold
        )
        Text(
            text = label,
            fontSize = spec.sp(11.5f),
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun ProfileMenuItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color = iCaseNavy,
    iconBg: Color = SurfaceSubtle,
    badge: String? = null,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val spec = LocalResponsiveSpec.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .smoothPressClickable(pressedScale = 0.985f) { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = spec.sp(15),
                fontWeight = FontWeight.Bold,
                color = if (isDestructive) iCaseRed else iCaseNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = spec.sp(11.5f),
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (badge != null) {
            Surface(
                color = iCaseRed,
                shape = CircleShape
            ) {
                Text(
                    text = badge,
                    fontSize = spec.sp(11),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isDestructive) iCaseRed.copy(alpha = 0.6f) else Color(0xFF94A3B8),
            modifier = Modifier.size(20.dp)
        )
    }
}
