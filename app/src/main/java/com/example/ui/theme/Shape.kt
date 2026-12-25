package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// "Nova" şekil ölçeği: büyük, dost canlısı yuvarlaklar.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val CardShape = RoundedCornerShape(26.dp)
val HeroCardShape = RoundedCornerShape(32.dp)
val PillShape = RoundedCornerShape(percent = 50)
val DialogShape = RoundedCornerShape(32.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
val FloatingNavShape = RoundedCornerShape(percent = 50)
val ChipShape = RoundedCornerShape(percent = 50)