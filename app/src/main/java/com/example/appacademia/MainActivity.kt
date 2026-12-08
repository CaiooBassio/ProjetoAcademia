package com.example.appacademia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.appacademia.navigation.AppNavigation
import com.example.appacademia.navigation.AppNavigationState
import com.example.appacademia.ui.theme.AppAcademiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = ViewModelProvider(this)[AppNavigationState::class.java]

        setContent {
            AppAcademiaTheme {
                AppNavigation(state)
            }
        }
    }
}
