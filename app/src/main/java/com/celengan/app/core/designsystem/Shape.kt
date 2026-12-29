package com.celengan.app.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object CelenganSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Section = 24.dp
    val PageMargin = 20.dp
}

object CelenganRadius {
    val Small = 8.dp
    val Input = 14.dp
    val Medium = 16.dp
    val Card = 20.dp
    val ExtraLarge = 24.dp
}

val CelenganShapes = Shapes(
    small = RoundedCornerShape(CelenganRadius.Small),
    medium = RoundedCornerShape(CelenganRadius.Input),
    large = RoundedCornerShape(CelenganRadius.Card),
    extraLarge = RoundedCornerShape(CelenganRadius.ExtraLarge),
)
