package com.example.kumiengine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kumiengine.ui.DashboardScreen
import com.example.kumiengine.ui.DashboardViewModel
import com.example.kumiengine.ui.theme.KumiEngineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KumiEngineTheme {
                val dashboardViewModel: DashboardViewModel = viewModel()
                val uiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    uiState = uiState,
                    onTabSelected = dashboardViewModel::selectTab,
                    onRefreshGithub = dashboardViewModel::refreshGithubStats,
                    onShuffleKeypad = dashboardViewModel::shuffleKeypad,
                    onDigitSelected = dashboardViewModel::onDigitSelected,
                    onActivationSelected = dashboardViewModel::selectActivation,
                    onLearningRateChanged = dashboardViewModel::updateLearningRate,
                    onToggleTraining = dashboardViewModel::toggleTraining,
                    onStepTrainingOnce = dashboardViewModel::stepTrainingOnce,
                    onResetTraining = dashboardViewModel::resetTraining,
                    onClearLogs = dashboardViewModel::clearLogs
                )
            }
        }
    }
}
