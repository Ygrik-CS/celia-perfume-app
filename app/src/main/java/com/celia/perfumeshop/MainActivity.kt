package com.celia.perfumeshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.celia.perfumeshop.ui.theme.ui.screens.CeliaAppRoot
import com.celia.perfumeshop.ui.theme.CeliaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CeliaTheme {
                CeliaAppRoot()
            }
        }
    }
}