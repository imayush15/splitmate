package com.ayush.splitmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ayush.splitmate.data.InMemorySplitMateRepository
import com.ayush.splitmate.ui.SplitMateApp
import com.ayush.splitmate.ui.theme.SplitMateTheme

class MainActivity : ComponentActivity() {
    private val repository = InMemorySplitMateRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitMateTheme {
                SplitMateApp(repository = repository)
            }
        }
    }
}
