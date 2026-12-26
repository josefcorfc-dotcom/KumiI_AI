package com.example.kumiengine.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.kumiengine.R
import com.example.kumiengine.ml.ActivationType
import com.example.kumiengine.ui.components.ActivityLogCard
import com.example.kumiengine.ui.components.GithubTelemetryCard
import com.example.kumiengine.ui.components.NeuralTrainingCard
import com.example.kumiengine.ui.components.SampleSignalCard
import com.example.kumiengine.ui.components.ShuffledKeypadCard

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onTabSelected: (AppTab) -> Unit,
    onRefreshGithub: () -> Unit,
    onShuffleKeypad: () -> Unit,
    onDigitSelected: (Int, Int) -> Unit,
    onActivationSelected: (ActivationType) -> Unit,
    onLearningRateChanged: (Float) -> Unit,
    onToggleTraining: () -> Unit,
    onStepTrainingOnce: () -> Unit,
    onResetTraining: () -> Unit,
    onClearLogs: () -> Unit
) {
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    // Back button returns from Training tab to Dashboard tab.
    if (uiState.selectedTab != AppTab.DASHBOARD) {
        BackHandler {
            onTabSelected(AppTab.DASHBOARD)
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
            MaterialTheme.colorScheme.background
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = uiState.selectedTab == AppTab.DASHBOARD,
                            onClick = { onTabSelected(AppTab.DASHBOARD) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == AppTab.DASHBOARD) {
                                        Icons.Filled.Dashboard
                                    } else {
                                        Icons.Outlined.Dashboard
                                    },
                                    contentDescription = stringResource(R.string.nav_dashboard)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_dashboard)) },
                            modifier = Modifier.testTag("nav_tab_dashboard")
                        )
                        NavigationBarItem(
                            selected = uiState.selectedTab == AppTab.TRAINING,
                            onClick = { onTabSelected(AppTab.TRAINING) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == AppTab.TRAINING) {
                                        Icons.Filled.Functions
                                    } else {
                                        Icons.Outlined.Functions
                                    },
                                    contentDescription = stringResource(R.string.nav_training)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_training)) },
                            modifier = Modifier.testTag("nav_tab_training")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundBrush)
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationRailItem(
                            selected = uiState.selectedTab == AppTab.DASHBOARD,
                            onClick = { onTabSelected(AppTab.DASHBOARD) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == AppTab.DASHBOARD) {
                                        Icons.Filled.Dashboard
                                    } else {
                                        Icons.Outlined.Dashboard
                                    },
                                    contentDescription = stringResource(R.string.nav_dashboard)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_dashboard)) },
                            modifier = Modifier.testTag("nav_rail_dashboard")
                        )
                        NavigationRailItem(
                            selected = uiState.selectedTab == AppTab.TRAINING,
                            onClick = { onTabSelected(AppTab.TRAINING) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == AppTab.TRAINING) {
                                        Icons.Filled.Functions
                                    } else {
                                        Icons.Outlined.Functions
                                    },
                                    contentDescription = stringResource(R.string.nav_training)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_training)) },
                            modifier = Modifier.testTag("nav_rail_training")
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            DashboardHeader(
                                version = uiState.appVersion,
                                packageId = uiState.packageId
                            )
                        }

                        if (uiState.selectedTab == AppTab.DASHBOARD) {
                            item {
                                GithubTelemetryCard(
                                    repoOwner = uiState.repoOwner,
                                    repoName = uiState.repoName,
                                    appVersion = uiState.appVersion,
                                    packageId = uiState.packageId,
                                    orcidUrl = uiState.orcidUrl,
                                    stats = uiState.githubStats,
                                    onRefresh = onRefreshGithub,
                                    onOpenRepo = { openUrl(uiState.repoUrl) },
                                    onOpenOrcid = { openUrl(uiState.orcidUrl) }
                                )
                            }

                            item {
                                if (isWide) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        SampleSignalCard(
                                            points = uiState.signalPoints,
                                            modifier = Modifier.weight(1.3f)
                                        )
                                        ShuffledKeypadCard(
                                            digits = uiState.keypadDigits,
                                            onShuffle = onShuffleKeypad,
                                            onDigitClick = onDigitSelected,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        SampleSignalCard(points = uiState.signalPoints)
                                        ShuffledKeypadCard(
                                            digits = uiState.keypadDigits,
                                            onShuffle = onShuffleKeypad,
                                            onDigitClick = onDigitSelected
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                NeuralTrainingCard(
                                    state = uiState.training,
                                    isWide = isWide,
                                    onActivationSelected = onActivationSelected,
                                    onLearningRateChanged = onLearningRateChanged,
                                    onToggleRunning = onToggleTraining,
                                    onStepOnce = onStepTrainingOnce,
                                    onReset = onResetTraining
                                )
                            }
                        }

                        item {
                            ActivityLogCard(
                                logs = uiState.logs,
                                onClearLogs = onClearLogs
                            )
                        }

                        item {
                            DashboardFooter(
                                version = uiState.appVersion,
                                packageId = uiState.packageId
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    version: String,
    packageId: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier.padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.header_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.version_badge, version),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.header_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = stringResource(R.string.package_label, packageId),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun DashboardFooter(
    version: String,
    packageId: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$packageId • v$version",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.footer_status),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}
