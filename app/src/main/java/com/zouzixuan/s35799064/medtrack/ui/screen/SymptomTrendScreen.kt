package com.zouzixuan.s35799064.medtrack.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomTrendPoint
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomTrendViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomTrendScreen(
    viewModel: SymptomTrendViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Symptom Trends") },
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Severity Over Time",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Text(
                text = "This chart calculates average symptom severity per day from your Room symptom history.",
                style = MaterialTheme.typography.bodyMedium
            )

            CategoryFilterDropdown(
                categories = uiState.categories,
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = viewModel::onCategorySelected
            )

            TrendSummaryCards(
                averageSeverity = uiState.averageSeverity,
                highestSeveritySymptom = uiState.highestSeveritySymptom,
                totalEntries = if (uiState.selectedCategory == "All") {
                    uiState.allSymptoms.size
                } else {
                    uiState.allSymptoms.count { it.category == uiState.selectedCategory }
                }
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Trend Chart",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (uiState.trendPoints.isEmpty()) {
                        Text("No symptom data available for this category.")
                    } else {
                        SymptomTrendChart(
                            points = uiState.trendPoints,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        )

                        TrendPointList(points = uiState.trendPoints)
                    }
                }
            }

            uiState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TrendSummaryCards(
    averageSeverity: Float,
    highestSeveritySymptom: SymptomEntity?,
    totalEntries: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            label = "Average Severity",
            value = if (totalEntries == 0) "-" else String.format("%.2f / 10", averageSeverity)
        )

        StatCard(
            label = "Highest Severity",
            value = highestSeveritySymptom?.let {
                "${it.category} (${it.severity}/10)"
            } ?: "-"
        )

        StatCard(
            label = "Entries Analysed",
            value = totalEntries.toString()
        )
    }
}

@Composable
private fun StatCard(
    label: String,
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
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
private fun SymptomTrendChart(
    points: List<SymptomTrendPoint>,
    modifier: Modifier = Modifier
) {
    val axisColor = MaterialTheme.colorScheme.outline
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.secondary

    Canvas(
        modifier = modifier
    ) {
        val leftPadding = 44f
        val bottomPadding = 36f
        val topPadding = 24f
        val rightPadding = 16f

        val chartWidth = size.width - leftPadding - rightPadding
        val chartHeight = size.height - topPadding - bottomPadding

        val xAxisStart = Offset(leftPadding, topPadding + chartHeight)
        val xAxisEnd = Offset(leftPadding + chartWidth, topPadding + chartHeight)
        val yAxisStart = Offset(leftPadding, topPadding)
        val yAxisEnd = Offset(leftPadding, topPadding + chartHeight)

        drawLine(
            color = axisColor,
            start = xAxisStart,
            end = xAxisEnd,
            strokeWidth = 3f
        )

        drawLine(
            color = axisColor,
            start = yAxisStart,
            end = yAxisEnd,
            strokeWidth = 3f
        )

        // Draw horizontal guide lines for severity 5 and 10.
        listOf(5f, 10f).forEach { severity ->
            val y = topPadding + chartHeight - (severity / 10f) * chartHeight
            drawLine(
                color = axisColor.copy(alpha = 0.35f),
                start = Offset(leftPadding, y),
                end = Offset(leftPadding + chartWidth, y),
                strokeWidth = 1.5f
            )
        }

        if (points.isEmpty()) return@Canvas

        val plottedPoints = points.mapIndexed { index, point ->
            val x = if (points.size == 1) {
                leftPadding + chartWidth / 2f
            } else {
                leftPadding + (index.toFloat() / (points.size - 1).toFloat()) * chartWidth
            }

            val y = topPadding + chartHeight - (point.averageSeverity / 10f) * chartHeight

            Offset(x, y)
        }

        plottedPoints.zipWithNext().forEach { (start, end) ->
            drawLine(
                color = lineColor,
                start = start,
                end = end,
                strokeWidth = 5f
            )
        }

        plottedPoints.forEach { point ->
            drawCircle(
                color = pointColor,
                radius = 8f,
                center = point
            )

            drawCircle(
                color = lineColor,
                radius = 12f,
                center = point,
                style = Stroke(width = 3f)
            )
        }
    }
}

@Composable
private fun TrendPointList(
    points: List<SymptomTrendPoint>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Daily averages",
            style = MaterialTheme.typography.titleMedium
        )

        points.forEach { point ->
            Text(
                text = "${point.date}: ${String.format("%.2f", point.averageSeverity)}/10",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryFilterDropdown(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Filter by Category") },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(category)
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}