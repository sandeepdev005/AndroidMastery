package com.sandeb.androidmastery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import com.sandeb.androidmastery.presentation.ArticlesRoute
import com.sandeb.androidmastery.presentation.ArticlesViewModel
import com.sandeb.androidmastery.ui.theme.AndroidMasteryTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidMasteryTheme {
                Surface(Modifier.fillMaxSize()) {
                    ArticlesRoute(viewModel<ArticlesViewModel>())
                }
            }
        }
    }
}
