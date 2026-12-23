package com.example.tixzoo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.tixzoo.ui.theme.Krem
import com.example.tixzoo.ui.theme.Putih
import com.example.tixzoo.ui.theme.TixZooTheme
import com.example.tixzoo.uicontroller.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Krem.toArgb(), Krem.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Putih.toArgb(), Putih.toArgb())
        )

        setContent {
            TixZooTheme {
                AppNavigation()
            }
        }
    }
}