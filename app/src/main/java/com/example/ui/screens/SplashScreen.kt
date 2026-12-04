package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CrispWhiteSurface
import com.example.ui.theme.IceInkLight
import com.example.ui.theme.MidnightNavyBackground
import com.example.ui.theme.MintAccentLight
import com.example.ui.theme.MintBright
import com.example.ui.theme.MintDark
import com.example.ui.theme.MutedSlateInkLight
import com.example.ui.theme.NavyPrimaryLight
import com.example.ui.theme.NotoSansSinhalaFamily
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateInkDark
import com.example.ui.theme.SlateInkMuted
import com.example.ui.theme.SlateNavySurface
import com.example.ui.theme.SlateNavySurfaceElevated
import com.example.ui.theme.SlateSurfaceVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BrandedSplashScreen(
    onSplashFinished: () -> Unit,
    isDarkTheme: Boolean = false
) {
    val strings = LocalAppStrings.current

    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.90f) }
    val logoOffsetDp = remember { Animatable(14f) }
    val sheenProgress = remember { Animatable(-0.4f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetDp = remember { Animatable(10f) }

    val sinhalaAlpha = remember { Animatable(0f) }
    val sinhalaOffsetDp = remember { Animatable(8f) }

    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetDp = remember { Animatable(6f) }

    val lineAlpha = remember { Animatable(0f) }
    val lineProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        launch {
            logoOffsetDp.animateTo(0f, tween(durationMillis = 380, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(360)
            sheenProgress.animateTo(1.4f, tween(durationMillis = 620, easing = FastOutSlowInEasing))
        }
        launch {
            delay(160)
            launch { titleAlpha.animateTo(1f, tween(durationMillis = 340, easing = FastOutSlowInEasing)) }
            titleOffsetDp.animateTo(0f, tween(durationMillis = 340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(250)
            launch { sinhalaAlpha.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing)) }
            sinhalaOffsetDp.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(340)
            launch { taglineAlpha.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing)) }
            taglineOffsetDp.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(240)
            launch { lineAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing)) }
            lineProgress.animateTo(1f, tween(durationMillis = 1320, easing = FastOutSlowInEasing))
        }

        delay(1720)
        onSplashFinished()
    }

    val backgroundBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(MidnightNavyBackground, MidnightNavyBackground, SlateNavySurface)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(CrispWhiteSurface, CrispWhiteSurface, SlateBackground)
        )
    }

    val titleColor = if (isDarkTheme) IceInkLight else NavyPrimaryLight
    val sinhalaColor = if (isDarkTheme) MintBright else MintDark
    val taglineColor = if (isDarkTheme) MutedSlateInkLight else SlateInkMuted
    val trackColor = if (isDarkTheme) SlateNavySurfaceElevated else SlateSurfaceVariant
    val fillColor = if (isDarkTheme) MintBright else MintAccentLight
    val shadowColor = if (isDarkTheme) Color.Black.copy(alpha = 0.34f) else SlateInkDark.copy(alpha = 0.10f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp)
            .testTag("splash_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset(y = (-18).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Grounded wallet emblem directly on crisp canvas with soft contact shadow
            Box(
                modifier = Modifier
                    .size(width = 180.dp, height = 166.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .size(width = 128.dp, height = 18.dp)
                        .alpha(logoAlpha.value)
                        .scale(logoScale.value)
                ) {
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                shadowColor,
                                shadowColor.copy(alpha = shadowColor.alpha * 0.35f),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.width / 2f
                        )
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.splash_logo),
                    contentDescription = strings.appTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(152.dp)
                        .offset { IntOffset(0, logoOffsetDp.value.dp.roundToPx()) }
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            drawContent()
                            val p = sheenProgress.value
                            if (p in -0.39f..1.39f) {
                                val bandWidth = size.width * 0.42f
                                val startX = (p * size.width) - bandWidth * 0.5f
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.26f),
                                            Color.Transparent
                                        ),
                                        start = Offset(startX, 0f),
                                        end = Offset(startX + bandWidth, size.height)
                                    ),
                                    blendMode = BlendMode.SrcAtop
                                )
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Rupiyal Satha",
                style = MaterialTheme.typography.displaySmall,
                color = titleColor,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, titleOffsetDp.value.dp.roundToPx()) }
                    .alpha(titleAlpha.value)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "රුපියල් සත",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = NotoSansSinhalaFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp
                ),
                color = sinhalaColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, sinhalaOffsetDp.value.dp.roundToPx()) }
                    .alpha(sinhalaAlpha.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = taglineColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(0, taglineOffsetDp.value.dp.roundToPx()) }
                    .alpha(taglineAlpha.value)
            )
        }

        // Single thin precision progress bar near the bottom edge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
                .width(148.dp)
                .height(3.dp)
                .alpha(lineAlpha.value)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(lineProgress.value.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(fillColor)
            )
        }
    }
}
