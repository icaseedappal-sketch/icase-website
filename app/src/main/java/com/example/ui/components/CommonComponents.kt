package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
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
import com.example.data.JsonHelper
import com.example.data.ProductEntity
import com.example.data.ProductRatingSummary
import com.example.ui.AppViewModel
import com.example.ui.Screen
import com.example.ui.theme.BorderLight
import com.example.ui.theme.LocalResponsiveSpec
import com.example.ui.theme.ResponsiveCenteredBox
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.iCaseBadgeRed
import com.example.ui.theme.iCaseBlue
import com.example.ui.theme.iCaseCharcoal
import com.example.ui.theme.iCaseGold
import com.example.ui.theme.iCaseGreen
import com.example.ui.theme.iCaseGreenLight
import com.example.ui.theme.iCaseLightBlue
import com.example.ui.theme.iCaseNavy
import com.example.ui.theme.iCaseNavyElevated
import com.example.ui.theme.iCaseOrange
import com.example.ui.theme.iCaseOrangeLight
import com.example.ui.theme.iCaseRed
import com.example.ui.theme.iCaseRedLight
import com.example.ui.theme.iCaseWhatsApp
import kotlin.math.roundToInt

/**
 * Pure helper utilities for reduced-motion detection and lightweight staggered animation timing.
 */
object MotionSpecHelper {
    fun isReducedMotionScale(animatorDurationScale: Float): Boolean =
        animatorDurationScale <= 0.01f

    fun computeStaggerDelayMs(
        index: Int,
        stepDelayMs: Int,
        maxDelayMs: Int,
        reducedMotion: Boolean
    ): Int {
        if (reducedMotion || index <= 0 || stepDelayMs <= 0 || maxDelayMs <= 0) return 0
        return (index * stepDelayMs).coerceAtMost(maxDelayMs)
    }
}

val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun readReducedMotion(): Boolean = try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        MotionSpecHelper.isReducedMotionScale(scale)
    } catch (_: Exception) {
        false
    }

    var reducedMotion by remember(context) { mutableStateOf(readReducedMotion()) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reducedMotion = readReducedMotion()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return reducedMotion
}

/**
 * Lightweight 2D tactile press-shrink modifier (110ms) that preserves Material ripple feedback,
 * respects system reduced-motion settings, and avoids heavy 3D perspective passes on low-end phones.
 */
fun Modifier.smoothPressClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed && enabled) pressedScale else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 110, easing = FastOutSlowInEasing),
        label = "smoothPressScale"
    )
    this
        .then(
            if (reducedMotion) {
                Modifier
            } else {
                Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            }
        )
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
    pressedScale: Float = 0.96f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return@composed this
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
        label = "smoothSurfacePressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Clean, lightweight staggered fade-in + upward slide for cards and tiles on load.
 * Respects reduced-motion and skips animation automatically when disabled by the system.
 */
fun Modifier.staggeredReveal(
    index: Int = 0,
    stepDelayMs: Int = 150,
    maxDelayMs: Int = 750,
    slideOffsetDp: Float = 18f,
    durationMs: Int = 500
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return@composed this

    val alpha = remember { Animatable(0f) }
    val slideDp = remember { Animatable(slideOffsetDp) }

    LaunchedEffect(Unit) {
        val staggerDelay = MotionSpecHelper.computeStaggerDelayMs(
            index = index,
            stepDelayMs = stepDelayMs,
            maxDelayMs = maxDelayMs,
            reducedMotion = false
        )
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
 * Gentle, battery-friendly wiggle every few seconds (used on repair icons).
 * Sleeps between cycles so CPU/GPU remains idle on low-end phones, and respects reduced motion.
 */
fun Modifier.gentleWiggle(
    enabled: Boolean = true,
    intervalMs: Long = 3400L,
    maxAngleDeg: Float = 8f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (!enabled || reducedMotion) return@composed this

    val rotation = remember { Animatable(0f) }

    LaunchedEffect(enabled, reducedMotion) {
        delay(850L)
        while (true) {
            rotation.animateTo(-maxAngleDeg, tween(85, easing = FastOutSlowInEasing))
            rotation.animateTo(maxAngleDeg, tween(110, easing = FastOutSlowInEasing))
            rotation.animateTo(-maxAngleDeg * 0.5f, tween(90, easing = FastOutSlowInEasing))
            rotation.animateTo(0f, tween(85, easing = FastOutSlowInEasing))
            delay(intervalMs)
        }
    }

    this.graphicsLayer {
        rotationZ = rotation.value
    }
}

/**
 * Soft perspective entrance transition that respects reduced-motion.
 */
fun Modifier.tilt3dOnEntrance(
    initialTiltX: Float = 6f,
    initialScale: Float = 0.97f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return@composed this

    val tiltX = remember { Animatable(initialTiltX) }
    val scale = remember { Animatable(initialScale) }
    val alpha = remember { Animatable(0.78f) }

    LaunchedEffect(Unit) {
        launch {
            tiltX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
            )
        }
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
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
    val reducedMotion = LocalReducedMotion.current
    val pulseScale: Float
    val pulseAlpha: Float
    if (reducedMotion) {
        pulseScale = 1f
        pulseAlpha = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "liveStatusDot")
        val animatedScale by transition.animateFloat(
            initialValue = 1f,
            targetValue = 2.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulseScale"
        )
        val animatedAlpha by transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulseAlpha"
        )
        pulseScale = animatedScale
        pulseAlpha = animatedAlpha
    }

    Box(
        modifier = modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!reducedMotion) {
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
        }
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * WhatsApp Chat icon with a soft expanding circular pulsing ring (respects reduced motion).
 */
@Composable
fun PulsingWhatsAppIcon(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    badgeBg: Color = iCaseWhatsApp,
    ringColor: Color = iCaseWhatsApp,
    iconTint: Color = Color.White,
    icon: ImageVector = Icons.Default.Chat,
    contentDescription: String? = "WhatsApp Chat"
) {
    val reducedMotion = LocalReducedMotion.current
    val ringScale: Float
    val ringAlpha: Float
    if (reducedMotion) {
        ringScale = 1f
        ringAlpha = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "whatsappRingPulse")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "whatsappRingProgress"
        )
        ringScale = 1f + (progress * 0.45f)
        ringAlpha = (1f - progress) * 0.48f
    }

    Box(
        modifier = modifier.size(size + 10.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!reducedMotion) {
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = ringScale
                        scaleY = ringScale
                        alpha = ringAlpha
                    }
                    .border(2.dp, ringColor, CircleShape)
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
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
    val reducedMotion = LocalReducedMotion.current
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
                enter = fadeIn(tween(if (reducedMotion) 0 else 200, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(if (reducedMotion) 0 else 150))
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
                enter = when {
                    reducedMotion -> fadeIn(tween(0))
                    spec.isExpanded -> fadeIn(tween(200)) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    )
                    else -> slideInVertically(
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(180))
                },
                exit = when {
                    reducedMotion -> fadeOut(tween(0))
                    spec.isExpanded -> fadeOut(tween(150)) + scaleOut(targetScale = 0.97f, animationSpec = tween(150))
                    else -> slideOutVertically(
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                        targetOffsetY = { it }
                    ) + fadeOut(tween(140))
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
 * Interactive 3D perspective card tilt with drag-to-inspect, springing back on release.
 * Respects reduced-motion and avoids idle continuous redraws on low-end phones.
 */
fun Modifier.interactive3dTilt(
    maxTiltX: Float = 8f,
    maxTiltY: Float = 11f,
    ambientMotion: Boolean = false
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return@composed this

    var widthPx by remember { mutableIntStateOf(1) }
    var heightPx by remember { mutableIntStateOf(1) }
    var targetTiltX by remember { mutableStateOf(0f) }
    var targetTiltY by remember { mutableStateOf(0f) }
    var isInteracting by remember { mutableStateOf(false) }

    val ambientY: Float
    val ambientX: Float
    if (ambientMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "ambient3dShowcase")
        val yAnim by infiniteTransition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambientTiltY"
        )
        val xAnim by infiniteTransition.animateFloat(
            initialValue = 1.5f,
            targetValue = -1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambientTiltX"
        )
        ambientY = yAnim
        ambientX = xAnim
    } else {
        ambientY = 0f
        ambientX = 0f
    }

    val rotX by animateFloatAsState(
        targetValue = if (isInteracting) targetTiltX else ambientX,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "interactiveTiltX"
    )
    val rotY by animateFloatAsState(
        targetValue = if (isInteracting) targetTiltY else ambientY,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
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
 * Animated 3D floating smartphone emblem for hero banners & showcase areas (respects reduced motion).
 */
@Composable
fun Floating3dPhoneShowcaseBadge(
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val rotY: Float
    val rotX: Float
    val floatY: Float
    if (reducedMotion) {
        rotY = 0f
        rotX = 0f
        floatY = 0f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "phone3dFloat")
        val yRot by infiniteTransition.animateFloat(
            initialValue = -12f,
            targetValue = 12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phoneRotY"
        )
        val xRot by infiniteTransition.animateFloat(
            initialValue = 5f,
            targetValue = -4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phoneRotX"
        )
        val yOffset by infiniteTransition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phoneFloatY"
        )
        rotY = yRot
        rotX = xRot
        floatY = yOffset
    }

    Box(
        modifier = modifier
            .then(
                if (reducedMotion) {
                    Modifier
                } else {
                    Modifier.graphicsLayer {
                        rotationY = rotY
                        rotationX = rotX
                        translationY = floatY * density
                        cameraDistance = 12f * density
                    }
                }
            )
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
    val reducedMotion = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    var previousCount by remember { mutableIntStateOf(totalCartCount) }
    val badgeBounce = remember { Animatable(1f) }

    LaunchedEffect(totalCartCount, reducedMotion) {
        if (!reducedMotion && totalCartCount > previousCount) {
            badgeBounce.snapTo(1f)
            badgeBounce.animateTo(1.34f, tween(durationMillis = 100, easing = FastOutSlowInEasing))
            badgeBounce.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else if (reducedMotion) {
            badgeBounce.snapTo(1f)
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
                    enter = if (reducedMotion) fadeIn(tween(0)) else scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn(tween(140)),
                    exit = if (reducedMotion) fadeOut(tween(0)) else scaleOut(tween(120)) + fadeOut(tween(120))
                ) {
                    Badge(
                        containerColor = iCaseBadgeRed,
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
                animationSpec = tween(if (reducedMotion) 0 else 200),
                label = "headerCartBg"
            )
            val cartTint by animateColorAsState(
                targetValue = if (totalCartCount > 0) iCaseOrange else iCaseNavy,
                animationSpec = tween(if (reducedMotion) 0 else 200),
                label = "headerCartTint"
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        val iconPop = if (reducedMotion) 1f else 1f + ((badgeBounce.value - 1f) * 0.38f)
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
    NavDestination(Screen.Shop, "Shop", Icons.Default.GridView, Icons.Outlined.GridView),
    NavDestination(Screen.RepairPickup, "Repair", Icons.Default.Build, Icons.Outlined.Build),
    NavDestination(Screen.Home, "Home", Icons.Default.Home, Icons.Outlined.Home),
    NavDestination(Screen.Cart, "Cart", Icons.Default.ShoppingCart, Icons.Outlined.ShoppingCart),
    NavDestination(Screen.Profile, "Account", Icons.Default.Person, Icons.Outlined.Person)
)

private val railNavDestinations = listOf(
    NavDestination(Screen.Home, "Home", Icons.Default.Home, Icons.Outlined.Home),
    NavDestination(Screen.Shop, "Shop", Icons.Default.GridView, Icons.Outlined.GridView),
    NavDestination(Screen.RepairPickup, "Repair", Icons.Default.Build, Icons.Outlined.Build),
    NavDestination(Screen.TrackOrder, "Track", Icons.Default.TwoWheeler, Icons.Outlined.TwoWheeler),
    NavDestination(Screen.Cart, "Cart", Icons.Default.ShoppingCart, Icons.Outlined.ShoppingCart),
    NavDestination(Screen.Profile, "Account", Icons.Default.Person, Icons.Outlined.Person)
)

private fun isScreenSelected(navScreen: Screen, currentScreen: Screen): Boolean = when (navScreen) {
    is Screen.Home -> currentScreen is Screen.Home
    is Screen.Shop -> currentScreen is Screen.Shop ||
        currentScreen is Screen.ScreenGuards ||
        currentScreen is Screen.CategoryProducts
    is Screen.Wishlist -> currentScreen is Screen.Wishlist
    is Screen.Cart -> currentScreen is Screen.Cart
    is Screen.RepairPickup -> currentScreen is Screen.RepairPickup
    is Screen.TrackOrder -> currentScreen is Screen.TrackOrder
    is Screen.Profile -> currentScreen is Screen.Profile
    else -> false
}

/**
 * Reference-aligned Bottom Navigation Bar with a large round orange Home button in the center.
 */
@Composable
fun AppBottomNav(
    currentScreen: Screen,
    cartCount: Int,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    hasActiveRepair: Boolean = false
) {
    val spec = LocalResponsiveSpec.current
    val reducedMotion = LocalReducedMotion.current
    val isHomeSelected = currentScreen is Screen.Home
    val homeScale by animateFloatAsState(
        targetValue = if (reducedMotion) 1f else if (isHomeSelected) 1.04f else 0.96f,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "centerHomeScale"
    )
    val homeInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                )
            )
    ) {
        // White bottom bar anchored with 14.dp top clearance so the round center Home button never clips
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .align(Alignment.BottomCenter),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            border = BorderStroke(1.dp, BorderLight),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = if (spec.isCompactSmall) 4.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val leftItems = listOf(appNavDestinations[0], appNavDestinations[1])
                val rightItems = listOf(appNavDestinations[3], appNavDestinations[4])

                leftItems.forEach { item ->
                    BottomBarSideItem(
                        item = item,
                        isSelected = isScreenSelected(item.screen, currentScreen),
                        badgeCount = 0,
                        showDotBadge = item.screen is Screen.RepairPickup && hasActiveRepair,
                        onClick = { onNavigate(item.screen) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Center slot spacing for elevated round orange Home button
                Spacer(modifier = Modifier.weight(1f))

                rightItems.forEach { item ->
                    BottomBarSideItem(
                        item = item,
                        isSelected = isScreenSelected(item.screen, currentScreen),
                        badgeCount = if (item.screen is Screen.Cart) cartCount else 0,
                        showDotBadge = false,
                        onClick = { onNavigate(item.screen) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Large round orange Home button in the center
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(62.dp)
                .graphicsLayer {
                    scaleX = homeScale
                    scaleY = homeScale
                }
                .smoothPressScale(homeInteraction, pressedScale = 0.92f),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = { onNavigate(Screen.Home) },
                interactionSource = homeInteraction,
                shape = CircleShape,
                color = iCaseOrange,
                shadowElevation = 10.dp,
                border = BorderStroke(3.dp, Color.White),
                modifier = Modifier
                    .size(58.dp)
                    .testTag("nav_home")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarSideItem(
    item: NavDestination,
    isSelected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDotBadge: Boolean = false
) {
    val spec = LocalResponsiveSpec.current
    val reducedMotion = LocalReducedMotion.current
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) iCaseOrange else Color(0xFF9CA3AF),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 180),
        label = "sideNavIconColor"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) iCaseOrange else Color(0xFF9CA3AF),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 180),
        label = "sideNavLabelColor"
    )
    val interaction = remember { MutableInteractionSource() }
    var previousBadgeCount by remember { mutableIntStateOf(badgeCount) }
    val badgeBounce = remember { Animatable(1f) }

    LaunchedEffect(badgeCount, reducedMotion) {
        if (!reducedMotion && badgeCount > previousBadgeCount) {
            badgeBounce.snapTo(1f)
            badgeBounce.animateTo(1.34f, tween(durationMillis = 100, easing = FastOutSlowInEasing))
            badgeBounce.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else if (reducedMotion) {
            badgeBounce.snapTo(1f)
        }
        previousBadgeCount = badgeCount
    }

    Column(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .smoothPressScale(interaction, pressedScale = 0.93f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
            .testTag("nav_${item.label.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BadgedBox(
            badge = {
                androidx.compose.animation.AnimatedVisibility(
                    visible = badgeCount > 0 || showDotBadge,
                    enter = if (reducedMotion) fadeIn(tween(0)) else scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn(tween(140)),
                    exit = if (reducedMotion) fadeOut(tween(0)) else scaleOut(tween(120)) + fadeOut(tween(120))
                ) {
                    if (badgeCount > 0) {
                        Badge(
                            containerColor = iCaseBadgeRed,
                            contentColor = Color.White,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = badgeBounce.value
                                    scaleY = badgeBounce.value
                                }
                                .testTag("nav_cart_badge")
                        ) {
                            Text(
                                text = if (badgeCount > 99) "99+" else "$badgeCount",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else if (showDotBadge) {
                        Badge(
                            containerColor = iCaseOrange,
                            modifier = Modifier
                                .size(9.dp)
                                .testTag("nav_repair_active_dot")
                        )
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = iconColor,
                modifier = Modifier
                    .size(if (spec.isCompactSmall) 22.dp else 24.dp)
                    .graphicsLayer {
                        val pop = if (reducedMotion) 1f else 1f + ((badgeBounce.value - 1f) * 0.35f)
                        scaleX = pop
                        scaleY = pop
                    }
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.label,
            fontSize = spec.sp(10),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Canonical Material 3 NavigationRail for Medium/Expanded screens (tablets, foldables, ChromeOS, wide landscape).
 */
@Composable
fun AppNavigationRail(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    cartCount: Int = 0,
    hasActiveRepair: Boolean = false
) {
    val spec = LocalResponsiveSpec.current
    val reducedMotion = LocalReducedMotion.current

    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = Color.White,
        windowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Vertical + WindowInsetsSides.Start
        )
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        railNavDestinations.forEach { item ->
            val isSelected = isScreenSelected(item.screen, currentScreen)
            val iconScale by animateFloatAsState(
                targetValue = if (reducedMotion) 1f else if (isSelected) 1.12f else 1f,
                animationSpec = if (reducedMotion) {
                    tween(0)
                } else {
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                },
                label = "railIconScale"
            )
            val itemBadgeCount = if (item.screen is Screen.Cart) cartCount else 0
            var prevRailCount by remember { mutableIntStateOf(itemBadgeCount) }
            val railBounce = remember { Animatable(1f) }
            LaunchedEffect(itemBadgeCount, reducedMotion) {
                if (!reducedMotion && itemBadgeCount > prevRailCount) {
                    railBounce.snapTo(1f)
                    railBounce.animateTo(1.32f, tween(100, easing = FastOutSlowInEasing))
                    railBounce.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                } else if (reducedMotion) {
                    railBounce.snapTo(1f)
                }
                prevRailCount = itemBadgeCount
            }

            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (itemBadgeCount > 0) {
                                Badge(
                                    containerColor = iCaseBadgeRed,
                                    contentColor = Color.White,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = railBounce.value
                                        scaleY = railBounce.value
                                    }
                                ) {
                                    Text(
                                        text = if (itemBadgeCount > 99) "99+" else "$itemBadgeCount",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (item.screen is Screen.RepairPickup && hasActiveRepair) {
                                Badge(
                                    containerColor = com.example.ui.theme.iCaseOrange,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier
                                .size(24.dp)
                                .then(if (item.screen is Screen.RepairPickup) Modifier.gentleWiggle() else Modifier)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                    }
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
                    selectedIconColor = iCaseOrange,
                    selectedTextColor = iCaseOrange,
                    unselectedIconColor = Color(0xFF64748B),
                    unselectedTextColor = Color(0xFF64748B),
                    indicatorColor = iCaseOrangeLight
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
    ratingSummary: ProductRatingSummary? = null,
    isWishlisted: Boolean = false,
    onToggleWishlist: (() -> Unit)? = null,
    fitsPhone: Boolean = false
) {
    val spec = LocalResponsiveSpec.current
    val reducedMotion = LocalReducedMotion.current
    val colorOptions = remember(product.colorOptionsJson) {
        JsonHelper.parseColorOptions(product.colorOptionsJson)
    }

    var addTapCount by remember(product.id) { mutableIntStateOf(0) }
    var isRecentlyAdded by remember(product.id) { mutableStateOf(false) }

    LaunchedEffect(addTapCount) {
        if (addTapCount > 0) {
            isRecentlyAdded = true
            delay(1600L)
            isRecentlyAdded = false
        }
    }

    val isInStock = product.inStock && product.stockCount > 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .smoothPressClickable(pressedScale = 0.96f) { onClick() }
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Soft gray image area with corner Heart icon & "Fits your phone" pill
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
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left "Fits your phone" badge when compatible
                if (fitsPhone) {
                    Surface(
                        color = iCaseGreenLight.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, iCaseGreen.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .testTag("fits_phone_badge_${product.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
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
                                fontSize = spec.sp(9.5f),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Top-right corner Heart wishlist toggle matching reference layout
                val heartBg by animateColorAsState(
                    targetValue = if (isWishlisted) iCaseOrange else iCaseOrange.copy(alpha = 0.90f),
                    animationSpec = tween(if (reducedMotion) 0 else 180),
                    label = "cardHeartBg"
                )
                val heartInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .smoothPressScale(heartInteraction, pressedScale = 0.90f)
                        .clickable(
                            interactionSource = heartInteraction,
                            indication = null,
                            onClick = { onToggleWishlist?.invoke() }
                        )
                        .testTag("wishlist_heart_${product.id}"),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(bottomStart = 12.dp))
                            .background(heartBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isWishlisted) "Remove from wishlist" else "Save to wishlist",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (!isInStock) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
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
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 10.dp)
            ) {
                Text(
                    text = product.name,
                    fontSize = spec.sp(13.5f),
                    lineHeight = spec.sp(18f),
                    fontWeight = FontWeight.Bold,
                    color = iCaseCharcoal,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Price + Color Swatches Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "₹${"%.0f".format(product.price)}",
                            fontSize = spec.sp(15.5f),
                            fontWeight = FontWeight.ExtraBold,
                            color = iCaseCharcoal,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (product.originalPrice > product.price) {
                            Text(
                                text = "₹${"%.0f".format(product.originalPrice)}",
                                fontSize = spec.sp(10.5f),
                                color = Color(0xFF9CA3AF),
                                textDecoration = TextDecoration.LineThrough,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (colorOptions.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            colorOptions.take(3).forEach { opt ->
                                val swatchColor = remember(opt.hex) {
                                    try {
                                        Color(android.graphics.Color.parseColor(opt.hex))
                                    } catch (_: Exception) {
                                        Color(0xFF1F2937)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(0.8.dp, Color(0xFFD1D5DB), CircleShape)
                                )
                            }
                            if (colorOptions.size > 3) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceSubtle)
                                        .border(0.6.dp, BorderLight, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+${colorOptions.size - 3}",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4B5563),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                if (ratingSummary != null && ratingSummary.reviewCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("product_rating_pill_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = iCaseOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${"%.1f".format(ratingSummary.averageRating)} (${ratingSummary.reviewCount})",
                            fontSize = spec.sp(10.5f),
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6B7280)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Compact tactile "Add" -> green "Added" button
                val addInteraction = remember { MutableInteractionSource() }
                val addBtnBg by animateColorAsState(
                    targetValue = when {
                        !isInStock -> Color(0xFFCBD5E1)
                        isRecentlyAdded -> iCaseGreen
                        else -> iCaseOrange
                    },
                    animationSpec = tween(durationMillis = if (reducedMotion) 0 else 200),
                    label = "productAddBtnBg"
                )
                Button(
                    onClick = {
                        addTapCount++
                        onAddToCart()
                    },
                    enabled = isInStock,
                    interactionSource = addInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = addBtnBg,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFE2E8F0),
                        disabledContentColor = Color(0xFF64748B)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp)
                        .smoothPressScale(addInteraction, enabled = isInStock, pressedScale = 0.94f)
                        .testTag("product_add_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isRecentlyAdded) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            !isInStock -> "Sold Out"
                            isRecentlyAdded -> "Added"
                            else -> "Add"
                        },
                        fontSize = spec.sp(12.5f),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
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
                PulsingWhatsAppIcon(
                    size = 36.dp,
                    iconSize = 18.dp,
                    icon = Icons.Default.Chat,
                    contentDescription = "WhatsApp Chat"
                )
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
    modifier: Modifier = Modifier,
    onLogoClick: (() -> Unit)? = null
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
                ICaseLogo(isDarkBackground = true, scale = 1.05f, onClick = onLogoClick)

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
