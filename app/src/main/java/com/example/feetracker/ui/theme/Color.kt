package com.example.feetracker.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// EazyPay Emerald Green Palette
val EmeraldGreen = Color(0xFF10B981)
val EmeraldDark = Color(0xFF059669)
val EmeraldLight = Color(0xFF34D399)
val RoyalBlue = Color(0xFF2563EB)

// Gradients
val GreenGradient = Brush.verticalGradient(
    colors = listOf(EmeraldGreen, EmeraldDark)
)
val SoftGreenGradient = Brush.verticalGradient(
    colors = listOf(EmeraldLight, EmeraldGreen)
)
val CardGradient = Brush.horizontalGradient(
    colors = listOf(EmeraldGreen, Color(0xFF0D9488))
)

// Background and Surface
val BackgroundWhite = Color(0xFFF8FAFC)
val CardWhite = Color(0xFFFFFFFF)

// Text Colors
val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)

// Status Colors
val SuccessGreen = Color(0xFF22C55E)
val WarningAmber = Color(0xFFF59E0B)
val ErrorRed = Color(0xFFEF4444)

// Legacy Material 3 placeholders
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
