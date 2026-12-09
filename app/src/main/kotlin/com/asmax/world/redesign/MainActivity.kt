package com.asmax.world.redesign

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.asmax.world.redesign.ui.AsmaxApp
import com.asmax.world.redesign.ui.theme.ASMAXWorldTheme
import com.asmax.world.redesign.ui.theme.CarbonBlack

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            ASMAXWorldTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CarbonBlack,
                ) {
                    AsmaxApp()
                }
            }
        }
    }
}
