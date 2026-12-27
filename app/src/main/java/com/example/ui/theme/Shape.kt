package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// "Sade" şekil ölçeği: Apple benzeri yumuşak, tutarlı köşeler.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

val CardShape = RoundedCornerShape(18.dp)
val HeroCardShape = RoundedCornerShape(24.dp)
val PillShape = RoundedCornerShape(percent = 50)
val DialogShape = RoundedCornerShape(26.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
val FloatingNavShape = RoundedCornerShape(28.dp)
val ChipShape = RoundedCornerShape(percent = 50)
