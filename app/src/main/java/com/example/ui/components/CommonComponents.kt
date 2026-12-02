package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ProductEntity
import com.example.data.ProductRatingSummary
import com.example.ui.AppViewModel
import com.example.ui.Screen
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseGold
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseNavyElevated
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import kotlin.math.roundToInt

/**
 * Tactile 150ms press scale (0.95f) + subtle 3D perspective tilt modifier that preserves Material ripple feedback and accessibility.
 */
fun Modifier.smoothPressClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "smoothPressScale"
    )
    val pressTiltX by animateFloatAsState(
        targetValue = if (isPressed && enabled) -3.0f else 0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "smoothPress3dTiltX"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = pressTiltX
            cameraDistance = 14f * density
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

fun Modifier.smoothPressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.95f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "smoothSurfacePressScale"
    )
    val pressTiltX by animateFloatAsState(
        targetValue = if (isPressed && enabled) -3.0f else 0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "smoothSurface3dTiltX"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationX = pressTiltX
        cameraDistance = 14f * density
    }
}

/**
 * Clean, lightweight staggered fade-in + subtle upward slide (300ms) for cards and tiles on load.
 */
fun Modifier.staggeredReveal(
    index: Int = 0,
    stepDelayMs: Int = 45,
    maxDelayMs: Int = 270,
    slideOffsetDp: Float = 16f,
    durationMs: Int = 300
): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val slideDp = remember { Animatable(slideOffsetDp) }

    LaunchedEffect(Unit) {
        val staggerDelay = (index.coerceAtLeast(0) * stepDelayMs).coerceAtMost(maxDelayMs)
        if (staggerDelay > 0) delay(staggerDelay.toLong())
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
        launch {
            slideDp.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
    }

    this.graphicsLayer {
        this.alpha = alpha.value
        translationY = slideDp.value * density
    }
}

/**
 * 3D perspective entrance transition: gently flips forward and settles into place with spring physics.
 */
fun Modifier.tilt3dOnEntrance(
    initialTiltX: Float = 8f,
    initialScale: Float = 0.96f
): Modifier = composed {
    val tiltX = remember { Animatable(initialTiltX) }
    val scale = remember { Animatable(initialScale) }
    val alpha = remember { Animatable(0.72f) }

    LaunchedEffect(Unit) {
        tiltX.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
    }

    this.graphicsLayer {
        rotationX = tiltX.value
        scaleX = scale.value
        scaleY = scale.value
        this.alpha = alpha.value
        cameraDistance = 16f * density
    }
}

/**
 * Soft pulsing live indicator dot for store availability badges.
 */
@Composable
fun PulsingStatusDot(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "liveStatusDot")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Native bottom-sheet modal on mobile (slides up smoothly with soft backdrop fade) and centered sheet on expanded desktop.
 */
@Composable
fun NativeBottomSheetModal(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var keepInComposition by remember { mutableStateOf(visible) }
    var animateIn by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            keepInComposition = true
            animateIn = true
        } else {
            animateIn = false
            delay(220)
            keepInComposition = false
        }
    }

    if (!keepInComposition) return

    val spec = LocalResponsiveSpec.current
    val sheetMaxHeight = (spec.availableHeight * if (spec.isExpanded) 0.85f else 0.88f).coerceAtLeast(260.dp)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Soft backdrop fade
            AnimatedVisibility(
                visible = animateIn,
                enter = fadeIn(tween(240, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(180))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.48f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismissRequest
                        )
                )
            }

            // Slide-up sheet on mobile / soft scale card on desktop
            AnimatedVisibility(
                visible = animateIn,
                enter = if (spec.isExpanded) {
                    fadeIn(tween(240)) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )
                } else {
                    slideInVertically(
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(220))
                },
                exit = if (spec.isExpanded) {
                    fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180))
                } else {
                    slideOutVertically(
                        animationSpec = tween(210, easing = FastOutSlowInEasing),
                        targetOffsetY = { it }
                    ) + fadeOut(tween(160))
                },
                modifier = Modifier.align(if (spec.isExpanded) Alignment.Center else Alignment.BottomCenter)
            ) {
                Surface(
                    shape = if (spec.isExpanded) {
                        RoundedCornerShape(24.dp)
                    } else {
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    },
                    color = Color.White,
                    shadowElevation = 16.dp,
                    modifier = modifier
                        .widthIn(max = if (spec.isExpanded) 520.dp else 620.dp)
                        .fillMaxWidth()
                        .heightIn(max = sheetMaxHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!spec.isExpanded) Modifier.navigationBarsPadding() else Modifier)
                            .padding(
                                start = if (spec.isCompactSmall) 16.dp else 20.dp,
                                end = if (spec.isCompactSmall) 16.dp else 20.dp,
                                top = if (spec.isExpanded) 20.dp else 10.dp,
                                bottom = 16.dp
                            )
                    ) {
                        if (!spec.isExpanded) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 12.dp)
                                    .width(42.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCBD5E1))
                            )
                        }
                        if (title != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                title()
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                        ) {
                            content()
                        }
                        if (actions != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                                verticalAlignment = Alignment.CenterVertically,
                                content = actions
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive 3D perspective card tilt with drag-to-inspect + gentle ambient float, springing back on release.
 */
fun Modifier.interactive3dTilt(
    maxTiltX: Float = 9f,
    maxTiltY: Float = 13f,
    ambientMotion: Boolean = true
): Modifier = composed {
    var widthPx by remember { mutableIntStateOf(1) }
    var heightPx by remember { mutableIntStateOf(1) }
    var targetTiltX by remember { mutableStateOf(0f) }
    var targetTiltY by remember { mutableStateOf(0f) }
    var isInteracting by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "ambient3dShowcase")
    val ambientY by infiniteTransition.animateFloat(
        initialValue = if (ambientMotion) -3.5f else 0f,
        targetValue = if (ambientMotion) 3.5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientTiltY"
    )
    val ambientX by infiniteTransition.animateFloat(
        initialValue = if (ambientMotion) 2f else 0f,
        targetValue = if (ambientMotion) -2f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientTiltX"
    )

    val rotX by animateFloatAsState(
        targetValue = if (isInteracting) targetTiltX else ambientX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "interactiveTiltX"
    )
    val rotY by animateFloatAsState(
        targetValue = if (isInteracting) targetTiltY else ambientY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "interactiveTiltY"
    )

    this
        .onSizeChanged {
            widthPx = it.width.coerceAtLeast(1)
            heightPx = it.height.coerceAtLeast(1)
        }
        .pointerInput(widthPx, heightPx) {
            detectDragGestures(
                onDragStart = { offset ->
                    isInteracting = true
                    val nx = ((offset.x / widthPx) - 0.5f) * 2f
                    val ny = ((offset.y / heightPx) - 0.5f) * 2f
                    targetTiltY = (nx * maxTiltY).coerceIn(-maxTiltY, maxTiltY)
                    targetTiltX = (-ny * maxTiltX).coerceIn(-maxTiltX, maxTiltX)
                },
                onDrag = { change, _ ->
                    val offset = change.position
                    val nx = ((offset.x / widthPx) - 0.5f) * 2f
                    val ny = ((offset.y / heightPx) - 0.5f) * 2f
                    targetTiltY = (nx * maxTiltY).coerceIn(-maxTiltY, maxTiltY)
                    targetTiltX = (-ny * maxTiltX).coerceIn(-maxTiltX, maxTiltX)
                },
                onDragEnd = {
                    isInteracting = false
                    targetTiltX = 0f
                    targetTiltY = 0f
                },
                onDragCancel = {
                    isInteracting = false
                    targetTiltX = 0f
                    targetTiltY = 0f
                }
            )
        }
        .graphicsLayer {
            rotationX = rotX
            rotationY = rotY
            cameraDistance = 16f * density
        }
}

/**
 * Animated 3D floating smartphone emblem for hero banners & showcase areas.
 */
@Composable
fun Floating3dPhoneShowcaseBadge(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "phone3dFloat")
    val rotY by infiniteTransition.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phoneRotY"
    )
    val rotX by infiniteTransition.animateFloat(
        initialValue = 7f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phoneRotX"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phoneFloatY"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotY
                rotationX = rotX
                translationY = floatY * density
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 74.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E293B), iCaseNavy)
                    )
                )
                .border(1.5.dp, iCaseGold.copy(alpha = 0.85f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(iCaseRed),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "3D",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = iCaseGold
                )
                Text(
                    text = "CARE",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

/**
 * The exact iCASE Brand Logo matching all screens in the reference image:
 * - Curved red phone outline arch above the wordmark
 * - Bright red 'i', bold navy 'CASE'
 * - Tagline: "YOUR PHONE, OUR CARE"
 * - Tapping 5 times consecutively triggers concealed Admin Access
 */
@Composable
fun ICaseLogo(
    modifier: Modifier = Modifier,
    isDarkBackground: Boolean = false,
    showTagline: Boolean = true,
    scale: Float = 1f,
    onClick: (() -> Unit)? = null
) {
    val spec = LocalResponsiveSpec.current
    val effectiveScale = scale * if (spec.isCompactSmall) 0.9f else 1f

    Column(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onClick() }
                } else Modifier
            )
            .padding(vertical = (2 * effectiveScale).dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.padding(horizontal = (4 * effectiveScale).dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .width((78 * effectiveScale).dp)
                    .height((36 * effectiveScale).dp)
            ) {
                val strokeWidth = 2.4f * density
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.90f)
                    cubicTo(
                        size.width * 0.16f, size.height * 0.08f,
                        size.width * 0.84f, size.height * 0.08f,
                        size.width * 0.88f, size.height * 0.90f
                    )
                }
                drawPath(
                    path = path,
                    color = iCaseRed,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = strokeWidth,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = (8 * effectiveScale).dp)
            ) {
                Text(
                    text = "i",
                    fontSize = (26 * effectiveScale).sp,
                    fontWeight = FontWeight.Black,
                    color = iCaseRed,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "CASE",
                    fontSize = (24 * effectiveScale).sp,
                    fontWeight = FontWeight.Black,
                    color = if (isDarkBackground) Color.White else iCaseNavy,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (showTagline) {
            Text(
                text = "YOUR PHONE, OUR CARE",
                fontSize = (8.5 * effectiveScale).sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkBackground) Color(0xFFBAC7D5) else Color(0xFF475569),
                letterSpacing = 1.2.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnimatedHeaderCartButton(
    totalCartCount: Int,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    var previousCount by remember { mutableIntStateOf(totalCartCount) }
    val badgeBounce = remember { Animatable(1f) }

    LaunchedEffect(totalCartCount) {
        if (totalCartCount > previousCount) {
            badgeBounce.snapTo(1f)
            badgeBounce.animateTo(1.34f, tween(durationMillis = 110, easing = FastOutSlowInEasing))
            badgeBounce.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        previousCount = totalCartCount
    }

    IconButton(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier
            .size(48.dp)
            .smoothPressScale(interaction, pressedScale = 0.93f)
            .testTag(testTag)
    ) {
        BadgedBox(
            badge = {
                androidx.compose.animation.AnimatedVisibility(
                    visible = totalCartCount > 0,
                    enter = scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn(tween(150)),
                    exit = scaleOut(tween(130)) + fadeOut(tween(130))
                ) {
                    Badge(
                        containerColor = iCaseRed,
                        contentColor = Color.White,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = badgeBounce.value
                                scaleY = badgeBounce.value
                            }
                            .animateContentSize()
                    ) {
                        Text(
                            text = if (totalCartCount > 99) "99+" else "$totalCartCount",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        ) {
            val cartBg by animateColorAsState(
                targetValue = if (totalCartCount > 0) iCaseRedLight else SurfaceSubtle,
                animationSpec = tween(220),
                label = "headerCartBg"
            )
            val cartTint by animateColorAsState(
                targetValue = if (totalCartCount > 0) iCaseRed else iCaseNavy,
                animationSpec = tween(220),
                label = "headerCartTint"
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        val iconPop = 1f + ((badgeBounce.value - 1f) * 0.42f)
                        scaleX = iconPop
                        scaleY = iconPop
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(cartBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Shopping Cart",
                    tint = cartTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/**
 * Top App Bar matching Screen 4:
 * Pure white surface, menu hamburger icon on left, centered iCASE logo, and bouncing cart badge on right.
 * Respects status bar and display cutout safe drawing insets.
 */
@Composable
fun AppTopBar(
    viewModel: AppViewModel,
    onCartClicked: () -> Unit,
    onMenuClicked: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val totalCartCount = cartItems.sumOf { it.quantity }
    val spec = LocalResponsiveSpec.current
    val menuInteraction = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                    .padding(horizontal = if (spec.isCompactSmall) 8.dp else 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onMenuClicked?.invoke() },
                    interactionSource = menuInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .smoothPressScale(menuInteraction, pressedScale = 0.93f)
                        .testTag("top_menu_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSubtle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = iCaseNavy,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("app_logo_tap"),
                    contentAlignment = Alignment.Center
                ) {
                    ICaseLogo(
                        onClick = { viewModel.onLogoClicked() }
                    )
                }

                AnimatedHeaderCartButton(
                    totalCartCount = totalCartCount,
                    onClick = onCartClicked,
                    testTag = "top_cart_button"
                )
            }
            HorizontalDivider(color = BorderLight, thickness = 1.dp)
        }
    }
}

private data class NavDestination(
    val screen: Screen,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

private val appNavDestinations = listOf(
    NavDestination(Screen.Home, "Home", Icons.Default.Home, Icons.Outlined.Home),
    NavDestination(Screen.Shop, "Shop", Icons.Default.ShoppingBag, Icons.Outlined.ShoppingBag),
    NavDestination(Screen.RepairPickup, "Repair", Icons.Default.Build, Icons.Outlined.Build),
    NavDestination(Screen.TrackOrder, "Pickup", Icons.Default.TwoWheeler, Icons.Outlined.TwoWheeler),
    NavDestination(Screen.Profile, "Account", Icons.Default.Person, Icons.Outlined.Person)
)

private fun isScreenSelected(navScreen: Screen, currentScreen: Screen): Boolean = when (navScreen) {
    is Screen.Home -> currentScreen is Screen.Home
    is Screen.Shop -> currentScreen is Screen.Shop
    is Screen.RepairPickup -> currentScreen is Screen.RepairPickup
    is Screen.TrackOrder -> currentScreen is Screen.TrackOrder
    is Screen.Profile -> currentScreen is Screen.Profile
    else -> false
}

/**
 * 5-tab Bottom Navigation with animated sliding active-tab pill indicator and smooth horizontal scroll fallback on ultra-narrow viewports.
 */
@Composable
fun AppBottomNav(
    currentScreen: Screen,
    @Suppress("UNUSED_PARAMETER") cartCount: Int,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    val selectedIndex = appNavDestinations.indexOfFirst { isScreenSelected(it.screen, currentScreen) }.coerceAtLeast(0)
    val hScrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = BorderLight, thickness = 1.dp)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                        )
                    )
            ) {
                val availableWidth = maxWidth
                val useHorizontalScroll = availableWidth < 310.dp
                val tabWidth = if (useHorizontalScroll) 66.dp else (availableWidth / appNavDestinations.size)
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "bottomNavIndicatorOffset"
                )

                LaunchedEffect(selectedIndex, useHorizontalScroll) {
                    if (useHorizontalScroll) {
                        val approxTargetPx = (selectedIndex * 140).coerceAtLeast(0)
                        hScrollState.animateScrollTo(approxTargetPx)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (useHorizontalScroll) Modifier.horizontalScroll(hScrollState) else Modifier)
                ) {
                    // Sliding crimson/rose active indicator pill behind the active tab icon
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .padding(top = 6.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(2.5.dp)
                                    .clip(CircleShape)
                                    .background(iCaseRed)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width((tabWidth * 0.72f).coerceIn(44.dp, 64.dp))
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(iCaseRedLight)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .width(if (useHorizontalScroll) tabWidth * appNavDestinations.size else availableWidth)
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        appNavDestinations.forEach { item ->
                            val isSelected = isScreenSelected(item.screen, currentScreen)
                            val labelColor by animateColorAsState(
                                targetValue = if (isSelected) iCaseRed else Color(0xFF64748B),
                                animationSpec = tween(durationMillis = 200),
                                label = "navLabelColor"
                            )
                            val iconColor by animateColorAsState(
                                targetValue = if (isSelected) iCaseRed else Color(0xFF64748B),
                                animationSpec = tween(durationMillis = 200),
                                label = "navIconColor"
                            )
                            val iconScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.12f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "navIconScale"
                            )
                            val interaction = remember { MutableInteractionSource() }

                            Column(
                                modifier = Modifier
                                    .width(tabWidth)
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .smoothPressScale(interaction, pressedScale = 0.94f)
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = LocalIndication.current,
                                        onClick = { onNavigate(item.screen) }
                                    )
                                    .padding(top = 6.dp, bottom = 4.dp)
                                    .testTag("nav_${item.label.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier.height(26.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                        tint = iconColor,
                                        modifier = Modifier
                                            .size(if (spec.isCompactSmall) 21.dp else 23.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.label,
                                    fontSize = spec.sp(11),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = labelColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Canonical Material 3 NavigationRail for Medium/Expanded screens (tablets, foldables, ChromeOS, wide landscape).
 */
@Composable
fun AppNavigationRail(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current

    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = Color.White,
        windowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Vertical + WindowInsetsSides.Start
        )
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        appNavDestinations.forEach { item ->
            val isSelected = isScreenSelected(item.screen, currentScreen)
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.12f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "railIconScale"
            )
            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = spec.sp(11),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = iCaseRed,
                    selectedTextColor = iCaseRed,
                    unselectedIconColor = Color(0xFF64748B),
                    unselectedTextColor = Color(0xFF64748B),
                    indicatorColor = iCaseRedLight
                ),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .testTag("nav_${item.label.lowercase()}")
            )
        }
    }
}

@Composable
fun ConcealedAdminPasswordDialog(
    visible: Boolean = true,
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    val passwordInput by viewModel.adminPasswordInput.collectAsState()
    val authError by viewModel.adminAuthError.collectAsState()
    val authSuccess by viewModel.adminAuthSuccess.collectAsState()
    val forgotStep by viewModel.adminForgotStep.collectAsState()
    val recoveryCodeInput by viewModel.recoveryCodeInput.collectAsState()
    val newResetPinInput by viewModel.newResetPinInput.collectAsState()
    val confirmResetPinInput by viewModel.confirmResetPinInput.collectAsState()
    val lockoutSeconds by viewModel.lockoutRemainingSeconds.collectAsState()

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isRecoveryVisible by remember { mutableStateOf(false) }
    var isResetPinVisible by remember { mutableStateOf(false) }

    val formattedLockCountdown = remember(lockoutSeconds) {
        val mins = lockoutSeconds / 60
        val secs = lockoutSeconds % 60
        if (mins > 0) "${mins}m ${secs.toString().padStart(2, '0')}s" else "${secs}s"
    }

    val confirmInteraction = remember { MutableInteractionSource() }

    NativeBottomSheetModal(
        visible = visible,
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iCaseNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Admin Security",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "iCASE Management",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = iCaseNavy
                    )
                    Text(
                        text = when (forgotStep) {
                            "VERIFY_RECOVERY" -> "Master Recovery Verification"
                            "RESET_PIN" -> "Set New Admin Password / PIN"
                            else -> "Authorized Personnel Only"
                        },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        },
        actions = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", color = Color.Gray)
            }
            when (forgotStep) {
                "VERIFY_RECOVERY" -> {
                    val enabled = lockoutSeconds == 0 && recoveryCodeInput.isNotBlank()
                    Button(
                        onClick = { viewModel.submitRecoveryCode() },
                        enabled = enabled,
                        interactionSource = confirmInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .smoothPressScale(confirmInteraction, enabled = enabled, pressedScale = 0.95f)
                            .testTag("admin_verify_recovery_button")
                    ) {
                        Text("Verify Code")
                    }
                }

                "RESET_PIN" -> {
                    val enabled = newResetPinInput.trim().length >= 4 && confirmResetPinInput.isNotBlank()
                    Button(
                        onClick = { viewModel.submitNewPinReset() },
                        enabled = enabled,
                        interactionSource = confirmInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .smoothPressScale(confirmInteraction, enabled = enabled, pressedScale = 0.95f)
                            .testTag("admin_save_reset_pin_button")
                    ) {
                        Text("Save New PIN")
                    }
                }

                else -> {
                    val enabled = lockoutSeconds == 0 && passwordInput.isNotBlank()
                    Button(
                        onClick = { viewModel.submitAdminPassword {} },
                        enabled = enabled,
                        interactionSource = confirmInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = iCaseNavy),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .smoothPressScale(confirmInteraction, enabled = enabled, pressedScale = 0.95f)
                            .testTag("admin_login_button")
                    ) {
                        Text("Authenticate")
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            when (forgotStep) {
                "VERIFY_RECOVERY" -> {
                    Text(
                        text = "Enter your Master Recovery Code to verify ownership and set a new Admin Password / PIN.",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = recoveryCodeInput,
                        onValueChange = {
                            viewModel.recoveryCodeInput.value = it
                            viewModel.adminAuthError.value = null
                        },
                        label = { Text("Master Recovery Code") },
                        placeholder = { Text("Enter Master Recovery Code") },
                        singleLine = true,
                        enabled = lockoutSeconds == 0,
                        visualTransformation = if (isRecoveryVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { isRecoveryVisible = !isRecoveryVisible }) {
                                Icon(
                                    imageVector = if (isRecoveryVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle recovery code visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_recovery_code_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { viewModel.backToAdminLogin() },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_back_to_login_button")
                    ) {
                        Text("← Back to Admin Login", fontWeight = FontWeight.SemiBold, color = iCaseBlue)
                    }
                }

                "RESET_PIN" -> {
                    Text(
                        text = "Recovery verified! Choose a new Admin Password / PIN (minimum 4 characters).",
                        fontSize = 13.sp,
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newResetPinInput,
                        onValueChange = {
                            viewModel.newResetPinInput.value = it
                            viewModel.adminAuthError.value = null
                        },
                        label = { Text("New Admin Password / PIN") },
                        placeholder = { Text("Minimum 4 characters") },
                        singleLine = true,
                        visualTransformation = if (isResetPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { isResetPinVisible = !isResetPinVisible }) {
                                Icon(
                                    imageVector = if (isResetPinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle new password visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reset_new_pin_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmResetPinInput,
                        onValueChange = {
                            viewModel.confirmResetPinInput.value = it
                            viewModel.adminAuthError.value = null
                        },
                        label = { Text("Confirm New Password / PIN") },
                        placeholder = { Text("Re-enter new password") },
                        singleLine = true,
                        visualTransformation = if (isResetPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reset_confirm_pin_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { viewModel.backToAdminLogin() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancel & Back to Login", fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    }
                }

                else -> {
                    Text(
                        text = "Please enter administrator credentials to access dashboard and management settings.",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { viewModel.adminPasswordInput.value = it },
                        label = { Text("Admin Password / PIN") },
                        placeholder = { Text("Enter admin password") },
                        singleLine = true,
                        enabled = lockoutSeconds == 0,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    TextButton(
                        onClick = { viewModel.openForgotPasswordFlow() },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_forgot_password_button")
                    ) {
                        Text(
                            text = "Forgot Password / PIN?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = iCaseBlue
                        )
                    }
                }
            }

            AnimatedVisibility(visible = authSuccess != null) {
                Text(
                    text = authSuccess ?: "",
                    color = Color(0xFF15803D),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            AnimatedVisibility(visible = authError != null) {
                Text(
                    text = authError ?: "",
                    color = iCaseRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (lockoutSeconds > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFEF2F2))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "🔒 Too many failed attempts. Locked for $formattedLockCountdown",
                        color = iCaseRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.testTag("admin_lockout_timer_text")
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    ratingSummary: ProductRatingSummary? = null
) {
    val spec = LocalResponsiveSpec.current

    val discountPct = remember(product.price, product.originalPrice) {
        if (product.originalPrice > product.price && product.originalPrice > 0) {
            (((product.originalPrice - product.price) / product.originalPrice) * 100.0).roundToInt()
        } else 0
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .smoothPressClickable(pressedScale = 0.95f) { onClick() }
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spec.productImageHeight)
                    .background(SurfaceSubtle)
            ) {
                PouchThumbImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spec.productImageHeight)
                )

                // Top Badges Row (prevents overlap on narrow cards)
                if (product.isOneHourEligible || product.isPopular || discountPct >= 5) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(7.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (product.isOneHourEligible) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = iCaseRed,
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ElectricBolt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "1-Hr",
                                        fontSize = spec.sp(9.5f),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        if (discountPct >= 5) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = iCaseNavy.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "-$discountPct%",
                                    fontSize = spec.sp(9.5f),
                                    fontWeight = FontWeight.Bold,
                                    color = iCaseGold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        } else if (product.isPopular) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = iCaseNavy.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "POPULAR",
                                    fontSize = spec.sp(9f),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Out of Stock badge
                if (!product.inStock) {
                    Box(
                        modifier = Modifier
                            .padding(7.dp)
                            .align(Alignment.BottomStart)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF475569).copy(alpha = 0.94f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "OUT OF STOCK",
                            fontSize = spec.sp(9.5f),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (product.videoUrl.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(7.dp)
                            .align(Alignment.BottomEnd)
                            .clip(RoundedCornerShape(8.dp))
                            .background(iCaseNavy.copy(alpha = 0.88f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "▶ Video",
                            fontSize = spec.sp(9.5f),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(if (spec.isCompactSmall) 10.dp else 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = iCaseLightBlue,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = product.category,
                            fontSize = spec.sp(10.5f),
                            color = iCaseBlue,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (ratingSummary != null && ratingSummary.reviewCount > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                .testTag("product_rating_pill_${product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${"%.1f".format(ratingSummary.averageRating)} (${ratingSummary.reviewCount})",
                                fontSize = spec.sp(10),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = product.name,
                    fontSize = spec.sp(14f),
                    lineHeight = spec.sp(18.5f),
                    fontWeight = FontWeight.Bold,
                    color = iCaseNavy,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val stackAction = maxWidth < 148.dp
                    if (stackAction) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "₹${"%.0f".format(product.price)}",
                                    fontSize = spec.sp(16),
                                    fontWeight = FontWeight.Black,
                                    color = iCaseRed,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (product.originalPrice > product.price) {
                                    Text(
                                        text = "₹${"%.0f".format(product.originalPrice)}",
                                        fontSize = spec.sp(11.5f),
                                        color = Color(0xFF94A3B8),
                                        textDecoration = TextDecoration.LineThrough,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            val stackAddInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = onAddToCart,
                                enabled = product.inStock,
                                interactionSource = stackAddInteraction,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = iCaseNavy,
                                    disabledContainerColor = Color(0xFFCBD5E1)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 38.dp)
                                    .smoothPressScale(stackAddInteraction, enabled = product.inStock, pressedScale = 0.95f)
                                    .testTag("add_to_cart_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Add",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (product.inStock) "Add to Cart" else "Sold Out",
                                    fontSize = spec.sp(12),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = "₹${"%.0f".format(product.price)}",
                                    fontSize = spec.sp(16.5f),
                                    fontWeight = FontWeight.Black,
                                    color = iCaseRed,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (product.originalPrice > product.price) {
                                    Text(
                                        text = "₹${"%.0f".format(product.originalPrice)}",
                                        fontSize = spec.sp(11.5f),
                                        color = Color(0xFF94A3B8),
                                        textDecoration = TextDecoration.LineThrough,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            val rowAddInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = onAddToCart,
                                enabled = product.inStock,
                                interactionSource = rowAddInteraction,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = iCaseNavy,
                                    disabledContainerColor = Color(0xFFCBD5E1)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .smoothPressScale(rowAddInteraction, enabled = product.inStock, pressedScale = 0.95f)
                                    .testTag("add_to_cart_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Add",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (product.inStock) "Add" else "Sold Out",
                                    fontSize = spec.sp(12),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Customer Support Section with direct Phone, WhatsApp, and Gmail contact.
 */
@Composable
fun CustomerSupportCard(
    modifier: Modifier = Modifier,
    storePhone: String = "9961454059",
    storeWhatsapp: String = "9961454059",
    storeEmail: String = "icaseedappal@gmail.com",
    storeHours: String = "Open Daily 9 AM - 10 PM",
    storeAddress: String = "Edappal, Kerala"
) {
    val context = LocalContext.current
    val spec = LocalResponsiveSpec.current
    val cleanWhatsapp = storeWhatsapp.replace("+", "").replace(" ", "").replace("-", "").let {
        if (it.length == 10) "91$it" else it
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("customer_support_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iCaseLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = "Customer Support",
                        tint = iCaseBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customer Support & Store",
                        fontSize = spec.sp(16.5f),
                        fontWeight = FontWeight.Bold,
                        color = iCaseNavy
                    )
                    Text(
                        text = "$storeAddress • $storeHours",
                        fontSize = spec.sp(12.5f),
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Have questions about products, 1-Hour delivery, or device repair bookings? Contact our support team directly:",
                fontSize = spec.sp(13.5f),
                lineHeight = spec.sp(19),
                color = Color(0xFF334155)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Phone Contact Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9))
                    .smoothPressClickable(pressedScale = 0.985f) {
                        try {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$storePhone"))
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iCaseBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Call",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Phone Support",
                        fontSize = spec.sp(11.5f),
                        color = Color.Gray
                    )
                    Text(
                        text = storePhone,
                        fontSize = spec.sp(15.5f),
                        fontWeight = FontWeight.Bold,
                        color = iCaseNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CALL NOW",
                    fontSize = spec.sp(11.5f),
                    fontWeight = FontWeight.Bold,
                    color = iCaseBlue,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // WhatsApp Contact Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE8F9EE))
                    .smoothPressClickable(pressedScale = 0.985f) {
                        try {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://api.whatsapp.com/send?phone=$cleanWhatsapp&text=Hello%20iCASE%20Support!%20I%20have%20an%20enquiry.")
                            )
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF25D366)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WhatsApp Support",
                        fontSize = spec.sp(11.5f),
                        color = Color(0xFF1E7E34)
                    )
                    Text(
                        text = storeWhatsapp,
                        fontSize = spec.sp(15.5f),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CHAT",
                    fontSize = spec.sp(11.5f),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF16A34A),
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Gmail Contact Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFEE2E2).copy(alpha = 0.6f))
                    .smoothPressClickable(pressedScale = 0.985f) {
                        try {
                            val intent = Intent(
                                Intent.ACTION_SENDTO,
                                Uri.parse("mailto:$storeEmail?subject=Customer%20Support%20Enquiry%20-%20iCASE")
                            )
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iCaseRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Official Gmail",
                        fontSize = spec.sp(11.5f),
                        color = Color(0xFF991B1B)
                    )
                    Text(
                        text = storeEmail,
                        fontSize = spec.sp(14.5f),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7F1D1D),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "EMAIL",
                    fontSize = spec.sp(11.5f),
                    fontWeight = FontWeight.Bold,
                    color = iCaseRed,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Bottom Brand Footer matching the reference image:
 * Deep navy curved banner with iCASE logo, "Trusted Service", "Fast Delivery", "Best Quality Products",
 * and "Shop Smart... Live Better..." script slogan.
 */
@Composable
fun BrandFooterBanner(
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = iCaseNavy,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ResponsiveCenteredBox(maxWidth = spec.browseMaxWidth) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spec.horizontalPadding, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ICaseLogo(isDarkBackground = true, scale = 1.05f)

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    FooterBadgeItem(
                        icon = Icons.Default.CheckCircle,
                        tint = Color.White,
                        label = "Trusted\nService",
                        modifier = Modifier.weight(1f)
                    )
                    FooterBadgeItem(
                        icon = Icons.Default.TwoWheeler,
                        tint = Color.White,
                        label = "Fast\nDelivery",
                        modifier = Modifier.weight(1f)
                    )
                    FooterBadgeItem(
                        icon = Icons.Default.Star,
                        tint = iCaseGold,
                        label = "Best Quality\nProducts",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.widthIn(max = 500.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = iCaseRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Shop Smart... Live Better...",
                        fontSize = spec.sp(17),
                        fontWeight = FontWeight.Bold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = Color.White,
                        letterSpacing = 0.5.sp,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FooterBadgeItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    val spec = LocalResponsiveSpec.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = spec.sp(11),
            lineHeight = spec.sp(14),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}
