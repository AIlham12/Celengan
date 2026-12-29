package com.celengan.app.core.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

val AvailableCategoryIcons: List<CategoryIconOption> = listOf(
    CategoryIconOption("restaurant", "Makan", Icons.Rounded.Restaurant),
    CategoryIconOption("two_wheeler", "Transport", Icons.Rounded.TwoWheeler),
    CategoryIconOption("local_cafe", "Kopi", Icons.Rounded.LocalCafe),
    CategoryIconOption("shopping_bag", "Belanja", Icons.Rounded.ShoppingBag),
    CategoryIconOption("receipt", "Tagihan", Icons.AutoMirrored.Rounded.ReceiptLong),
    CategoryIconOption("home", "Rumah", Icons.Rounded.Home),
    CategoryIconOption("favorite", "Sehat", Icons.Rounded.Favorite),
    CategoryIconOption("movie", "Hiburan", Icons.Rounded.Movie),
    CategoryIconOption("school", "Belajar", Icons.Rounded.School),
    CategoryIconOption("car", "Mobil", Icons.Rounded.DirectionsCar),
    CategoryIconOption("payments", "Gaji", Icons.Rounded.Payments),
    CategoryIconOption("gift", "Bonus", Icons.Rounded.CardGiftcard),
    CategoryIconOption("store", "Usaha", Icons.Rounded.Storefront),
    CategoryIconOption("wallet", "Dompet", Icons.Rounded.AccountBalanceWallet),
    CategoryIconOption("category", "Lainnya", Icons.Rounded.Category),
)

private val IconMap: Map<String, ImageVector> =
    AvailableCategoryIcons.associate { it.key to it.icon }

fun resolveCategoryIcon(iconName: String): ImageVector =
    IconMap[iconName] ?: Icons.Rounded.Category
