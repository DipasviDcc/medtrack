package com.zouzixuan.s35799064.medtrack.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zouzixuan.s35799064.medtrack.data.repository.ClinicianStats
import com.zouzixuan.s35799064.medtrack.viewmodel.ClinicianViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClinicianDashboardScreen(
    viewModel: ClinicianViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadDashboardStats()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clinician Dashboard") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Aggregate Statistics",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "These statistics are calculated from the Room database across all patients.",
                style = MaterialTheme.typography.bodyMedium
            )

            when {
                uiState.isLoadingStats -> {
                    LoadingCard("Loading dashboard statistics...")
                }

                uiState.statsError != null -> {
                    Text(
                        text = uiState.statsError ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                uiState.stats != null -> {
                    StatsGrid(stats = uiState.stats!!)
                }
            }

            GenAiInsightsSection(
                insights = uiState.insights,
                isGenerating = uiState.isGeneratingInsights,
                errorMessage = uiState.insightsError,
                hasStats = uiState.stats != null,
                onFindPatternsClick = viewModel::generateInsights
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun GenAiInsightsSection(
    insights: List<String>,
    isGenerating: Boolean,
    errorMessage: String?,
    hasStats: Boolean,
    onFindPatternsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = null
                )

                Text(
                    text = "GenAI Insights",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "Generate 3 data-driven observations from the aggregate dashboard statistics.",
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                onClick = onFindPatternsClick,
                enabled = hasStats && !isGenerating,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Find Patterns")
                }
            }

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (insights.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    insights.forEachIndexed { index, insight ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = insight,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(
    stats: ClinicianStats
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            title = "Total Patients",
            value = stats.totalPatients.toString()
        )

        StatCard(
            title = "Average Medications per Patient",
            value = String.format("%.2f", stats.averageMedicationsPerPatient)
        )

        StatCard(
            title = "Most Common Symptom",
            value = stats.mostCommonSymptomCategory
        )

        StatCard(
            title = "Average Symptom Severity",
            value = String.format("%.2f / 10", stats.averageSymptomSeverity)
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
private fun LoadingCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp
            )

            Text(message)
        }
    }
}