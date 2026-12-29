package com.celengan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.celengan.app.core.designsystem.CardWhite
import com.celengan.app.core.designsystem.CelenganTheme
import com.celengan.app.core.designsystem.CreamSurface
import com.celengan.app.core.navigation.CelenganNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = CreamSurface.toArgb(),
                darkScrim = CreamSurface.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = CardWhite.toArgb(),
                darkScrim = CardWhite.toArgb(),
            ),
        )
        setContent {
            CelenganTheme {
                CelenganNavHost()
            }
        }
    }
}
