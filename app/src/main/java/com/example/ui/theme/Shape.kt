package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

// Semantic shape tokens for 2027 M3 Expressive components
val CardShape = RoundedCornerShape(24.dp)
val HeroCardShape = RoundedCornerShape(28.dp)
val PillShape = RoundedCornerShape(percent = 50)
val DialogShape = RoundedCornerShape(32.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
val FloatingNavShape = RoundedCornerShape(32.dp)
