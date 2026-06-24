package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun AlienMascotCharacter(
    modifier: Modifier = Modifier,
    alienType: String = "classic", // "classic", "cosmic", "explorer", "crown"
    mood: String = "happy" // "happy", "accomplished", "focus"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nori_bounce")
    
    // Subtle float translation
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    // Subtle breathing scale
    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val centerX = width / 2
        val centerY = height / 2 + floatAnim
        val rBase = Math.min(width, height) / 4 * scaleAnim

        // 1. Draw glowing background bubble (Pinterest aesthetic)
        val glowColor = when (alienType) {
            "cosmic" -> Color(0xFFE0F2FE)
            "explorer" -> Color(0xFFFEF3C7)
            "crown" -> Color(0xFFFEF08A)
            else -> Color(0xFFDCFCE7)
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, Color.Transparent),
                center = Offset(centerX, centerY),
                radius = rBase * 1.8f
            ),
            center = Offset(centerX, centerY),
            radius = rBase * 1.8f
        )

        // Draw twinkling stars
        drawCircle(
            color = Color(0xFFFBBF24),
            center = Offset(centerX - rBase * 1.3f, centerY - rBase * 0.8f),
            radius = 6f
        )
        drawCircle(
            color = Color(0xFFFBBF24),
            center = Offset(centerX + rBase * 1.2f, centerY + rBase * 0.9f),
            radius = 4f
        )

        // 2. Body Color Selection
        val bodyColor = when (alienType) {
            "cosmic" -> Color(0xFF86EFAC) // Glowing mint
            "explorer" -> Color(0xFF22C55E) // Deep healthy green
            "crown" -> Color(0xFF10B981) // Royal emerald green
            else -> Color(0xFF4ADE80) // Cute vibrant lime green
        }

        // Antennae
        // Left Antenna
        val leftAntennaStart = Offset(centerX - rBase * 0.4f, centerY - rBase * 0.6f)
        val leftAntennaEnd = Offset(centerX - rBase * 0.7f, centerY - rBase * 1.3f)
        drawLine(
            color = bodyColor,
            start = leftAntennaStart,
            end = leftAntennaEnd,
            strokeWidth = 12f
        )
        drawCircle(
            color = Color(0xFFFBBF24), // Yellow tip
            center = leftAntennaEnd,
            radius = 16f
        )

        // Right Antenna
        val rightAntennaStart = Offset(centerX + rBase * 0.4f, centerY - rBase * 0.6f)
        val rightAntennaEnd = Offset(centerX + rBase * 0.7f, centerY - rBase * 1.3f)
        drawLine(
            color = bodyColor,
            start = rightAntennaStart,
            end = rightAntennaEnd,
            strokeWidth = 12f
        )
        drawCircle(
            color = Color(0xFFFBBF24), // Yellow tip
            center = rightAntennaEnd,
            radius = 16f
        )

        // 3. Draw Main Head & Body (Rounded pear-shaped alien)
        val bodyPath = Path().apply {
            moveTo(centerX - rBase * 0.8f, centerY + rBase * 0.8f)
            cubicTo(
                centerX - rBase * 1.1f, centerY - rBase * 0.8f,
                centerX + rBase * 1.1f, centerY - rBase * 0.8f,
                centerX + rBase * 0.8f, centerY + rBase * 0.8f
            )
            cubicTo(
                centerX + rBase * 1.2f, centerY + rBase * 1.5f,
                centerX - rBase * 1.2f, centerY + rBase * 1.5f,
                centerX - rBase * 0.8f, centerY + rBase * 0.8f
            )
            close()
        }
        drawPath(path = bodyPath, color = bodyColor)

        // 4. Eyes (Super cute & glossy)
        val eyeRadius = rBase * 0.22f
        val leftEyeCenter = Offset(centerX - rBase * 0.38f, centerY)
        val rightEyeCenter = Offset(centerX + rBase * 0.38f, centerY)

        // Outer black eye
        drawCircle(color = Color(0xFF1E293B), center = leftEyeCenter, radius = eyeRadius)
        drawCircle(color = Color(0xFF1E293B), center = rightEyeCenter, radius = eyeRadius)

        // Rosy Cheeks
        drawCircle(
            color = Color(0xFFFDA4AF).copy(alpha = 0.7f),
            center = Offset(centerX - rBase * 0.6f, centerY + rBase * 0.2f),
            radius = rBase * 0.12f
        )
        drawCircle(
            color = Color(0xFFFDA4AF).copy(alpha = 0.7f),
            center = Offset(centerX + rBase * 0.6f, centerY + rBase * 0.2f),
            radius = rBase * 0.12f
        )

        // Inner white shine highlights
        drawCircle(
            color = Color.White,
            center = Offset(leftEyeCenter.x - eyeRadius * 0.3f, leftEyeCenter.y - eyeRadius * 0.3f),
            radius = eyeRadius * 0.35f
        )
        drawCircle(
            color = Color.White,
            center = Offset(leftEyeCenter.x + eyeRadius * 0.3f, leftEyeCenter.y + eyeRadius * 0.3f),
            radius = eyeRadius * 0.15f
        )

        drawCircle(
            color = Color.White,
            center = Offset(rightEyeCenter.x - eyeRadius * 0.3f, rightEyeCenter.y - eyeRadius * 0.3f),
            radius = eyeRadius * 0.35f
        )
        drawCircle(
            color = Color.White,
            center = Offset(rightEyeCenter.x + eyeRadius * 0.3f, rightEyeCenter.y + eyeRadius * 0.3f),
            radius = eyeRadius * 0.15f
        )

        // 5. Mouth (Small happy smile)
        val mouthPath = Path().apply {
            moveTo(centerX - rBase * 0.12f, centerY + rBase * 0.15f)
            quadraticTo(
                centerX, centerY + rBase * 0.28f,
                centerX + rBase * 0.12f, centerY + rBase * 0.15f
            )
        }
        drawPath(
            path = mouthPath,
            color = Color(0xFF1E293B),
            style = Stroke(width = 6f)
        )

        // 6. Character Outfit (Overalls, Caps, Space Suit decorations)
        when (alienType) {
            "cosmic" -> {
                // Astronaut collar & shiny details
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    topLeft = Offset(centerX - rBase * 0.6f, centerY + rBase * 0.7f),
                    size = Size(rBase * 1.2f, rBase * 0.25f),
                    cornerRadius = CornerRadius(20f, 20f)
                )
                drawCircle(
                    color = Color(0xFF38BDF8), // Glowing blue space badge
                    center = Offset(centerX, centerY + rBase * 0.82f),
                    radius = 12f
                )
            }
            "explorer" -> {
                // Safari Hat on top
                val hatPath = Path().apply {
                    moveTo(centerX - rBase * 0.8f, centerY - rBase * 0.7f)
                    lineTo(centerX + rBase * 0.8f, centerY - rBase * 0.7f)
                    quadraticTo(
                        centerX + rBase * 0.4f, centerY - rBase * 1.2f,
                        centerX, centerY - rBase * 1.2f
                    )
                    quadraticTo(
                        centerX - rBase * 0.4f, centerY - rBase * 1.2f,
                        centerX - rBase * 0.8f, centerY - rBase * 0.7f
                    )
                }
                drawPath(path = hatPath, color = Color(0xFFD97706)) // Khaki brown hat top
                
                // Hat brim
                drawRoundRect(
                    color = Color(0xFFB45309),
                    topLeft = Offset(centerX - rBase * 0.95f, centerY - rBase * 0.75f),
                    size = Size(rBase * 1.9f, 20f),
                    cornerRadius = CornerRadius(10f, 10f)
                )

                // Brown Explorer Overalls
                val overallPath = Path().apply {
                    moveTo(centerX - rBase * 0.65f, centerY + rBase * 0.8f)
                    lineTo(centerX + rBase * 0.65f, centerY + rBase * 0.8f)
                    lineTo(centerX + rBase * 0.75f, centerY + rBase * 1.4f)
                    lineTo(centerX - rBase * 0.75f, centerY + rBase * 1.4f)
                    close()
                }
                drawPath(path = overallPath, color = Color(0xFF78350F))
            }
            "crown" -> {
                // Shiny Golden Crown
                val crownPath = Path().apply {
                    moveTo(centerX - rBase * 0.4f, centerY - rBase * 0.7f)
                    lineTo(centerX - rBase * 0.5f, centerY - rBase * 1.1f)
                    lineTo(centerX - rBase * 0.15f, centerY - rBase * 0.9f)
                    lineTo(centerX, centerY - rBase * 1.2f) // Center peak
                    lineTo(centerX + rBase * 0.15f, centerY - rBase * 0.9f)
                    lineTo(centerX + rBase * 0.5f, centerY - rBase * 1.1f)
                    lineTo(centerX + rBase * 0.4f, centerY - rBase * 0.7f)
                    close()
                }
                drawPath(path = crownPath, color = Color(0xFFF59E0B))

                // Red gem details on crown
                drawCircle(
                    color = Color(0xFFEF4444),
                    center = Offset(centerX, centerY - rBase * 1.0f),
                    radius = 8f
                )
                drawCircle(
                    color = Color(0xFF3B82F6),
                    center = Offset(centerX - rBase * 0.35f, centerY - rBase * 0.9f),
                    radius = 6f
                )
                drawCircle(
                    color = Color(0xFF10B981),
                    center = Offset(centerX + rBase * 0.35f, centerY - rBase * 0.9f),
                    radius = 6f
                )

                // Royal purple cape/collar
                val capePath = Path().apply {
                    moveTo(centerX - rBase * 0.7f, centerY + rBase * 0.8f)
                    lineTo(centerX + rBase * 0.7f, centerY + rBase * 0.8f)
                    lineTo(centerX + rBase * 0.9f, centerY + rBase * 1.3f)
                    lineTo(centerX - rBase * 0.9f, centerY + rBase * 1.3f)
                    close()
                }
                drawPath(path = capePath, color = Color(0xFF7C3AED))
            }
            else -> {
                // Classic blue denim overalls
                val overallsPath = Path().apply {
                    moveTo(centerX - rBase * 0.65f, centerY + rBase * 0.8f)
                    lineTo(centerX + rBase * 0.65f, centerY + rBase * 0.8f)
                    lineTo(centerX + rBase * 0.75f, centerY + rBase * 1.35f)
                    lineTo(centerX - rBase * 0.75f, centerY + rBase * 1.35f)
                    close()
                }
                drawPath(path = overallsPath, color = Color(0xFF1D4ED8)) // Blue denim

                // Yellow overall straps
                drawLine(
                    color = Color(0xFFFBBF24),
                    start = Offset(centerX - rBase * 0.45f, centerY + rBase * 0.8f),
                    end = Offset(centerX - rBase * 0.35f, centerY + rBase * 1.1f),
                    strokeWidth = 10f
                )
                drawLine(
                    color = Color(0xFFFBBF24),
                    start = Offset(centerX + rBase * 0.45f, centerY + rBase * 0.8f),
                    end = Offset(centerX + rBase * 0.35f, centerY + rBase * 1.1f),
                    strokeWidth = 10f
                )
            }
        }
    }
}
