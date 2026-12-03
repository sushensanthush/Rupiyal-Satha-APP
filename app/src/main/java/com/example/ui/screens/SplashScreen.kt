package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MidnightNavyBackground
import com.example.ui.theme.MintAccentLight
import com.example.ui.theme.MintBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySlateHeroEnd
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BrandedSplashScreen(onSplashFinished: () -> Unit) {
    val strings = LocalAppStrings.current

    val logoScale = remember { Animatable(0.42f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoTilt = remember { Animatable(-8f) }
    val ringSweep = remember { Animatable(0f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetDp = remember { Animatable(22f) }

    val sinhalaAlpha = remember { Animatable(0f) }
    val sinhalaOffsetDp = remember { Animatable(18f) }

    val dividerWidth = remember { Animatable(0f) }

    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetDp = remember { Animatable(14f) }

    val footerAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val rippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_progress"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float"
    )
    val dotPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_phase"
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            logoTilt.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(80)
            ringSweep.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
        launch {
            delay(200)
            launch { titleAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
            titleOffsetDp.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            delay(340)
            launch { sinhalaAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
            sinhalaOffsetDp.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(460)
            dividerWidth.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(540)
            launch { taglineAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
            taglineOffsetDp.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(640)
            footerAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }

        delay(2200)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        NavySlateHeroEnd,
                        NavyDeep,
                        MidnightNavyBackground
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                // Pulsing radial emerald aura
                Box(
                    modifier = Modifier
                        .size(228.dp)
                        .scale(glowPulse)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MintBright.copy(alpha = 0.28f),
                                    MintAccentLight.copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Expanding mint ripple & rotating orbital rings
                Canvas(modifier = Modifier.size(248.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = size.minDimension * 0.41f

                    // Expanding pulse wave
                    val rippleRadius = baseRadius + (size.minDimension * 0.09f) * rippleProgress
                    drawCircle(
                        color = MintBright.copy(alpha = (1f - rippleProgress) * 0.35f),
                        radius = rippleRadius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Subtle outer dashed orbital ring
                    val dashRadius = size.minDimension * 0.45f
                    drawCircle(
                        color = MintBright.copy(alpha = 0.22f * ringSweep.value),
                        radius = dashRadius,
                        center = center,
                        style = Stroke(
                            width = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), phase = orbitAngle * 0.4f)
                        )
                    )

                    // Sweeping progress arc
                    val arcInset = size.minDimension * 0.06f
                    val arcSize = Size(size.width - arcInset * 2f, size.height - arcInset * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                MintBright.copy(alpha = 0.85f),
                                Color(0xFFA7F3D0)
                            )
                        ),
                        startAngle = orbitAngle - 90f,
                        sweepAngle = 220f * ringSweep.value,
                        useCenter = false,
                        topLeft = Offset(arcInset, arcInset),
                        size = arcSize,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Orbiting glowing dot on the arc tip
                    if (ringSweep.value > 0.1f) {
                        val tipDeg = orbitAngle - 90f + 220f * ringSweep.value
                        val tipRad = tipDeg * (PI / 180.0)
                        val arcR = arcSize.width / 2f
                        val dotPos = Offset(
                            x = center.x + (arcR * cos(tipRad)).toFloat(),
                            y = center.y + (arcR * sin(tipRad)).toFloat()
                        )
                        drawCircle(
                            color = Color(0xFFA7F3D0).copy(alpha = 0.45f),
                            radius = 7.dp.toPx(),
                            center = dotPos
                        )
                        drawCircle(
                            color = MintBright,
                            radius = 3.5.dp.toPx(),
                            center = dotPos
                        )
                    }
                }

                // Soft circular backing pill for the crisp green wallet logo
                Box(
                    modifier = Modifier
                        .size(182.dp)
                        .offset { IntOffset(0, floatOffset.dp.roundToPx()) }
                        .scale(logoScale.value)
                        .rotate(logoTilt.value)
                        .alpha(logoAlpha.value)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.96f),
                                    Color(0xFFE8F7EE).copy(alpha = 0.92f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.splash_logo),
                        contentDescription = strings.appTitle,
                        modifier = Modifier.size(146.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Rupiyal Satha",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, titleOffsetDp.value.dp.roundToPx()) }
                    .alpha(titleAlpha.value)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "රුපියල් සත",
                style = MaterialTheme.typography.headlineSmall,
                color = MintBright,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, sinhalaOffsetDp.value.dp.roundToPx()) }
                    .alpha(sinhalaAlpha.value)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width((56f * dividerWidth.value).dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(MintAccentLight, MintBright)
                        )
                    )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, taglineOffsetDp.value.dp.roundToPx()) }
                    .alpha(taglineAlpha.value)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .alpha(footerAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val wave = (sin(dotPhase - index * 0.9f) + 1f) / 2f
                    Box(
                        modifier = Modifier
                            .size(width = (6f + wave * 8f).dp, height = 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MintBright.copy(alpha = 0.45f + wave * 0.55f))
                    )
                }
            }

            Text(
                text = "Est. 2026  •  Version 1.0",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Medium
            )
        }
    }
}
