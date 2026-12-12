package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class CyberPalette(
    val isDark: Boolean,
    val voidBg: Color,
    val surface: Color,
    val elevated: Color,
    val codeBg: Color,
    val terminalBg: Color,
    val terminalText: Color,
    val terminalGreen: Color,
    val terminalCyan: Color,
    val border: Color,
    val emerald: Color,
    val emeraldDim: Color,
    val cyan: Color,
    val cyanDim: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val onAccent: Color,
    val crit: Color,
    val high: Color,
    val med: Color,
    val low: Color,
    val pass: Color,
    val matrixLine: Color,
    val matrixNode: Color
)

val DarkCyberPalette = CyberPalette(
    isDark = true,
    voidBg = Color(0xFF060A10),
    surface = Color(0xFF0D1420),
    elevated = Color(0xFF141E30),
    codeBg = Color(0xFF05080E),
    terminalBg = Color(0xFF050911),
    terminalText = Color(0xFFF1F5F9),
    terminalGreen = Color(0xFF00E5A3),
    terminalCyan = Color(0xFF38BDF8),
    border = Color(0xFF22314A),
    emerald = Color(0xFF00E5A3),
    emeraldDim = Color(0xFF0A3D31),
    cyan = Color(0xFF38BDF8),
    cyanDim = Color(0xFF0E344A),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    onAccent = Color(0xFF070B12),
    crit = Color(0xFFFF4D6D),
    high = Color(0xFFFF7B54),
    med = Color(0xFFF59E0B),
    low = Color(0xFF38BDF8),
    pass = Color(0xFF00E5A3),
    matrixLine = Color(0xFF38BDF8).copy(alpha = 0.085f),
    matrixNode = Color(0xFF00E5A3).copy(alpha = 0.18f)
)

val LightCyberPalette = CyberPalette(
    isDark = false,
    voidBg = Color(0xFFF4F7FB),
    surface = Color(0xFFFFFFFF),
    elevated = Color(0xFFE9EFF7),
    codeBg = Color(0xFFEDF2F8),
    terminalBg = Color(0xFF0A111D),
    terminalText = Color(0xFFF1F5F9),
    terminalGreen = Color(0xFF00E5A3),
    terminalCyan = Color(0xFF38BDF8),
    border = Color(0xFFCBD5E1),
    emerald = Color(0xFF047857),
    emeraldDim = Color(0xFFD1FAE5),
    cyan = Color(0xFF0369A1),
    cyanDim = Color(0xFFE0F2FE),
    textPrimary = Color(0xFF0B1324),
    textSecondary = Color(0xFF334155),
    textMuted = Color(0xFF64748B),
    onAccent = Color(0xFFFFFFFF),
    crit = Color(0xFFDC2626),
    high = Color(0xFFEA580C),
    med = Color(0xFFB45309),
    low = Color(0xFF0284C7),
    pass = Color(0xFF047857),
    matrixLine = Color(0xFF0369A1).copy(alpha = 0.055f),
    matrixNode = Color(0xFF047857).copy(alpha = 0.13f)
)
