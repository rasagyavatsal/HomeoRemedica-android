package io.github.rasagyavatsal.homeoremedica

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object ShutdownNotice {
    const val PRODUCT_NAME = "HomoeoLM"
    const val WEB_DOMAIN = "homoeolm.com"
    const val WEB_APP_URL = "https://homoeolm.com"
    const val SUPPORT_EMAIL = "rasagyavatsal16@gmail.com"
}

private val MossBackground = Color(0xFF0F1511)
private val MossSurface = Color(0xFF1A231C)
private val MossBorder = Color(0xFF2B392E)
private val MossPrimary = Color(0xFFA3E35F)
private val MossAccent = Color(0xFFF2D366)
private val MossText = Color(0xFFEEF4EA)
private val MossMuted = Color(0xFF9BA999)

@OptIn(ExperimentalTextApi::class)
private val ManropeFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            R.font.manrope,
            weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    },
)

private val MossColorScheme = darkColorScheme(
    primary = MossPrimary,
    onPrimary = MossBackground,
    secondary = MossAccent,
    onSecondary = MossBackground,
    background = MossBackground,
    onBackground = MossText,
    surface = MossSurface,
    onSurface = MossText,
    outline = MossBorder,
)

@Composable
fun ShutdownScreen(
    copied: Boolean,
    statusMessage: String?,
    onOpenWeb: () -> Unit,
    onCopyLink: () -> Unit,
    onContactSupport: () -> Unit,
) {
    MaterialTheme(colorScheme = MossColorScheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MossBackground),
        ) {
            MossPixelBackdrop(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MossSurface,
                    border = BorderStroke(1.dp, MossBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_homoeolm_logo),
                            contentDescription = ShutdownNotice.PRODUCT_NAME,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(34.dp)
                                .fillMaxWidth(0.72f),
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MossAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MossAccent.copy(alpha = 0.30f)),
                        ) {
                            Text(
                                text = "ANDROID APP DISCONTINUED",
                                fontFamily = ManropeFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                letterSpacing = 1.1.sp,
                                color = MossAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "HomeoRemedica is now HomoeoLM on the web",
                            fontFamily = ManropeFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 22.sp,
                            lineHeight = 29.sp,
                            color = MossText,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = buildAnnotatedString {
                                append("The Android app has been shut down and development has moved exclusively to ")
                                withStyle(SpanStyle(color = MossAccent, fontWeight = FontWeight.SemiBold)) {
                                    append(ShutdownNotice.WEB_DOMAIN)
                                }
                                append(".")
                            },
                            fontFamily = ManropeFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = MossMuted,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Sign in on the web with your existing account — all your saved chats and plan are already there.",
                            fontFamily = ManropeFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = MossMuted,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(26.dp))

                        Button(
                            onClick = onOpenWeb,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MossPrimary,
                                contentColor = MossBackground,
                            ),
                        ) {
                            Text(
                                text = "Open ${ShutdownNotice.WEB_DOMAIN}",
                                fontFamily = ManropeFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onCopyLink,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 20.dp),
                            border = BorderStroke(1.dp, MossBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MossText),
                        ) {
                            Text(
                                text = if (copied) "Copied ${ShutdownNotice.WEB_DOMAIN}" else "Copy web link",
                                fontFamily = ManropeFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                            )
                        }

                        if (statusMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = statusMessage,
                                fontFamily = ManropeFamily,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MossAccent,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = buildAnnotatedString {
                                append("Need help? ")
                                withStyle(
                                    SpanStyle(
                                        color = MossText,
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                ) {
                                    append(ShutdownNotice.SUPPORT_EMAIL)
                                }
                            },
                            fontFamily = ManropeFamily,
                            fontSize = 13.sp,
                            color = MossMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .clickable(onClick = onContactSupport)
                                .padding(vertical = 4.dp, horizontal = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MossPixelBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun drawSparkle(cx: Float, cy: Float, r: Float, color: Color) {
            drawCircle(color = color, radius = r * 1.15f, center = Offset(cx, cy))
            val arm = r * 2.55f
            val tip = r * 0.52f
            drawCircle(color = color, radius = tip, center = Offset(cx - arm, cy))
            drawCircle(color = color, radius = tip, center = Offset(cx + arm, cy))
            drawCircle(color = color, radius = tip, center = Offset(cx, cy - arm))
            drawCircle(color = color, radius = tip, center = Offset(cx, cy + arm))
        }

        // Subtle gold pixel stars inspired by the Moss palette graphic.
        val stars = listOf(
            Triple(0.14f, 0.13f, 3.6.dp.toPx()),
            Triple(0.84f, 0.16f, 4.0.dp.toPx()),
            Triple(0.54f, 0.09f, 3.0.dp.toPx()),
            Triple(0.12f, 0.87f, 3.8.dp.toPx()),
            Triple(0.82f, 0.85f, 3.6.dp.toPx()),
        )
        for ((fx, fy, r) in stars) {
            drawSparkle(w * fx, h * fy, r, MossAccent.copy(alpha = 0.75f))
        }

        val dots = listOf(
            Triple(0.32f, 0.15f, 2.2.dp.toPx()),
            Triple(0.71f, 0.11f, 2.8.dp.toPx()),
            Triple(0.24f, 0.22f, 1.8.dp.toPx()),
            Triple(0.88f, 0.25f, 2.0.dp.toPx()),
            Triple(0.36f, 0.89f, 2.4.dp.toPx()),
            Triple(0.66f, 0.91f, 2.2.dp.toPx()),
        )
        for ((fx, fy, r) in dots) {
            drawCircle(color = MossAccent.copy(alpha = 0.50f), radius = r, center = Offset(w * fx, h * fy))
        }

        // Subtle Moss halftone pixel arcs at top and bottom edges.
        val step = 14.dp.toPx()
        val cols = (w / step).toInt() + 1
        for (i in 0..cols) {
            val x = i * step
            val nx = x / w.coerceAtLeast(1f)
            val wave = kotlin.math.sin((nx * 3.14159f * 1.4f + 0.4f).toDouble()).toFloat()
            for (row in 0..4) {
                val y = h - (row + 1) * step + wave * 18.dp.toPx()
                val fade = (1f - row / 5f).coerceIn(0f, 1f)
                val radius = (2.4f - row * 0.35f).coerceAtLeast(0.8f).dp.toPx()
                val color = if (row == 2) MossAccent else MossPrimary
                drawCircle(color = color.copy(alpha = 0.16f * fade), radius = radius, center = Offset(x, y))
            }
        }
    }
}
