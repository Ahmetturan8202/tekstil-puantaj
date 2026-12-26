package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// "Kadife" şekil ölçeği: terzi işi, daha düzgün ve sakin köşeler.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

val CardShape = RoundedCornerShape(20.dp)
val HeroCardShape = RoundedCornerShape(26.dp)
val PillShape = RoundedCornerShape(percent = 50)
val DialogShape = RoundedCornerShape(26.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
val FloatingNavShape = RoundedCornerShape(22.dp)
val ChipShape = RoundedCornerShape(percent = 50)
