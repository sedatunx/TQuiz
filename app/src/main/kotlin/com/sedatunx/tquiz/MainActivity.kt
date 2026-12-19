package com.sedatunx.tquiz

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sedatunx.tquiz.ui.QuizScreen
import com.sedatunx.tquiz.ui.TQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Şeffaf sistem çubukları, açık krem tema için koyu ikonlar.
        val barStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        super.onCreate(savedInstanceState)
        setContent {
            TQuizTheme {
                QuizScreen()
            }
        }
    }
}
