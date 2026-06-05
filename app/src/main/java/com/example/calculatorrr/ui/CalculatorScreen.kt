package com.example.calculatorrr.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculatorrr.viewmodel.CalculatorViewModel

// ── New Color Palette - Sunset Theme ──────────────────────────────────────────
private val BgDeep      = Color(0xFF1A1A2E)  // Deep purple night
private val BgMid       = Color(0xFF23233F)  // Midnight purple
private val GlassLight  = Color(0x1AFFFFFF)
private val GlassBorder = Color(0x33FFE5B4)  // Peachy border
private val TextPrimary = Color(0xFFFFF5E6)  // Warm white
private val TextMuted   = Color(0xFFB8B8D0)  // Soft lavender
private val AccentCyan  = Color(0xFF7BC5AE)  // Mint green
private val AccentViolet= Color(0xFFFF9F9F)  // Coral pink
private val AccentGold  = Color(0xFFFFD966)  // Warm yellow
private val DangerRed   = Color(0xFFFF6B8B)  // Soft red
private val SunsetOrange= Color(0xFFFFB347)  // Warm orange
private val SunsetPurple= Color(0xFF9D7BFF)  // Light purple

// ── Button type enum ──────────────────────────────────────────────────────────
private enum class BtnType { NUMBER, OPERATOR, EQUALS, CLEAR, DOT }

private fun labelToType(label: String) = when (label) {
    "=" -> BtnType.EQUALS
    "C", "⌫" -> BtnType.CLEAR
    ".", "," -> BtnType.DOT
    "+", "-", "*", "/", "±", "%" -> BtnType.OPERATOR
    else -> BtnType.NUMBER
}

// ── Screen ────────────────────────────────────────────────────────────────────
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    val displayText = viewModel.display.value

    // Animated gradient orbs for background atmosphere
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val orb1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.08f, targetValue = 0.18f,
        animationSpec = infiniteRepeatable(tween(3200, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "orb1"
    )
    val orb2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.12f, targetValue = 0.05f,
        animationSpec = infiniteRepeatable(tween(4100, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "orb2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        // Ambient orb 1 – top-right coral pink
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = 120.dp, y = (-60).dp)
                .blur(100.dp)
                .background(AccentViolet.copy(alpha = orb1Alpha), CircleShape)
        )
        // Ambient orb 2 – bottom-left mint green
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 80.dp)
                .blur(90.dp)
                .background(AccentCyan.copy(alpha = orb2Alpha), CircleShape)
        )
        // Ambient orb 3 – center soft purple
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.Center)
                .offset(x = 40.dp, y = 20.dp)
                .blur(120.dp)
                .background(SunsetPurple.copy(alpha = 0.1f), CircleShape)
        )

        // Main card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Display ───────────────────────────────────────────────────────
            DisplayPanel(displayText)

            Spacer(modifier = Modifier.height(24.dp))

            // ── Button grid ───────────────────────────────────────────────────
            ButtonGrid(viewModel)
        }
    }
}

@Composable
private fun DisplayPanel(displayText: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        BgMid.copy(alpha = 0.8f),
                        BgDeep.copy(alpha = 0.9f)
                    )
                )
            )
            .border(1.dp, SunsetOrange.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "SUNSET",
                color = SunsetOrange,
                fontSize = 10.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = displayText.ifEmpty { "0" },
                style = TextStyle(
                    fontSize = when {
                        displayText.length > 12 -> 32.sp
                        displayText.length > 8 -> 40.sp
                        else -> 52.sp
                    },
                    fontWeight = FontWeight.W300,
                    color = TextPrimary,
                    textAlign = TextAlign.End,
                    shadow = Shadow(
                        color = SunsetOrange.copy(alpha = 0.4f),
                        blurRadius = 20f
                    )
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ButtonGrid(viewModel: CalculatorViewModel) {
    val buttons = listOf(
        listOf("C",  "±", "%",  "/"),
        listOf("7",  "8", "9",  "*"),
        listOf("4",  "5", "6",  "-"),
        listOf("1",  "2", "3",  "+"),
        listOf("0",  ".", "=",  "⌫")
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { label ->
                    val weight = if (label == "0") 2f else 1f
                    CalcButton(
                        label = label,
                        modifier = Modifier.weight(weight),
                        onClick = {
                            when (label) {
                                in "0".."9" -> viewModel.onNumberClick(label)
                                "+", "-", "*", "/" -> viewModel.onOperatorClick(label)
                                "." -> viewModel.onDotClick()
                                "=" -> viewModel.onEquals()
                                "C" -> viewModel.onClear()
                                "⌫" -> viewModel.onClear()
                                // "±", "%" -> can add later
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val type = labelToType(label)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(80, easing = FastOutSlowInEasing),
        label = "scale"
    )

    // Background colours per type - Sunset theme
    val bgBrush = when (type) {
        BtnType.EQUALS -> Brush.linearGradient(
            listOf(SunsetOrange, SunsetPurple)
        )
        BtnType.OPERATOR -> Brush.linearGradient(
            listOf(Color(0xFF2A2A44), Color(0xFF353558))
        )
        BtnType.CLEAR -> Brush.linearGradient(
            listOf(Color(0xFF3A2A2A), Color(0xFF4A3535))
        )
        else -> Brush.linearGradient(
            listOf(Color(0xFF25253F), Color(0xFF2F2F4A))
        )
    }

    val textColor = when (type) {
        BtnType.EQUALS  -> Color.White
        BtnType.OPERATOR -> SunsetOrange
        BtnType.CLEAR   -> DangerRed
        BtnType.DOT     -> AccentGold
        else            -> TextPrimary
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            isPressed && type == BtnType.EQUALS -> SunsetOrange
            isPressed -> SunsetOrange.copy(alpha = 0.5f)
            type == BtnType.EQUALS -> SunsetPurple.copy(alpha = 0.5f)
            type == BtnType.OPERATOR -> SunsetOrange.copy(alpha = 0.3f)
            else -> SunsetPurple.copy(alpha = 0.2f)
        },
        label = "border"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(70.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, radius = 20.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 22.sp,
                fontWeight = when (type) {
                    BtnType.EQUALS -> FontWeight.W700
                    BtnType.OPERATOR, BtnType.CLEAR -> FontWeight.W600
                    else -> FontWeight.W400
                },
                color = textColor,
                shadow = when (type) {
                    BtnType.EQUALS -> Shadow(SunsetOrange.copy(alpha = 0.8f), blurRadius = 18f)
                    BtnType.OPERATOR -> Shadow(SunsetOrange.copy(alpha = 0.5f), blurRadius = 12f)
                    BtnType.CLEAR -> Shadow(DangerRed.copy(alpha = 0.6f), blurRadius = 12f)
                    else -> null
                }
            )
        )
    }
}