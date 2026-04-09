package com.example.fitapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.presentation.profile.ThemeViewModel
import com.example.fitapp.ui.components.IronFitSnackbarHost
import com.example.fitapp.ui.components.SnackbarManager
import com.example.fitapp.ui.components.SnackbarMessage
import com.example.fitapp.ui.navigation.IronFitNavGraph
import com.example.fitapp.ui.theme.IronFitTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        splashScreen.setKeepOnScreenCondition { false }

        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val preferences by themeViewModel.preferences.collectAsStateWithLifecycle()

            IronFitTheme(gymModeEnabled = preferences.gymModeEnabled) {
                val snackbarHostState = remember { SnackbarHostState() }
                var currentMessage by remember { mutableStateOf<SnackbarMessage?>(null) }

                LaunchedEffect(Unit) {
                    SnackbarManager.messages.collect { msg ->
                        currentMessage = msg
                        val result = snackbarHostState.showSnackbar(
                            message = msg.message,
                            actionLabel = msg.actionLabel,
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            msg.onAction?.invoke()
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    IronFitNavGraph()
                    IronFitSnackbarHost(
                        hostState = snackbarHostState,
                        snackbarMessage = currentMessage,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
                    )
                }
            }
        }
    }
}
