// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand palette from the spec (§5).
val PrimaryLight = Color(0xFF0F766E)
val PrimaryDark = Color(0xFF5EEAD4)
val BackgroundLight = Color(0xFFF8FAFC)
val BackgroundDark = Color(0xFF0B1220)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF131C2E)
val SuccessLight = Color(0xFF16A34A)
val SuccessDark = Color(0xFF4ADE80)
val WarningLight = Color(0xFFD97706)
val WarningDark = Color(0xFFFBBF24)
val OnSurfaceLight = Color(0xFF0F172A)
val OnSurfaceDark = Color(0xFFE2E8F0)

/** Status colours that Material 3 has no slot for. */
@Immutable
data class StatusColors(val success: Color, val warning: Color)

val LocalStatusColors = staticCompositionLocalOf { StatusColors(SuccessLight, WarningLight) }
