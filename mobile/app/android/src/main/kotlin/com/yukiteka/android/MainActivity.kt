package com.yukiteka.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yukiteka.android.ui.YukiTekaNavHost
import com.yukiteka.android.ui.theme.YukiTekaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as YukiTekaApplication).container
        setContent {
            YukiTekaTheme {
                YukiTekaNavHost(container = container)
            }
        }
    }
}
