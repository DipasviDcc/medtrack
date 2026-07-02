package com.zouzixuan.s35799064.medtrack.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zouzixuan.s35799064.medtrack.data.local.entity.SymptomEntity
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomsEvent
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomsViewModel
import kotlin.math.roundToInt

@Composable
fun SymptomsScreen(
    viewModel: SymptomsViewModel,
    onViewTrendsClick: () -> Unit
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                SymptomsEvent.SaveSuccess -> {
                    snackbarHostState.showSnackbar("Symptom saved")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Symptoms",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            item {
                OutlinedButton(
                    onClick = onViewTrendsClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Symptom Trends")
                }
            }
            item {
                LogSymptomSection(
                    selectedCategory = uiState.selectedCategory,
                    categoryOptions = viewModel.categoryOptions,
                    categoryError = uiState.categoryError,
                    severity = uiState.severity,
                    notes = uiState.notes,
                    dateTime = uiState.dateTime,
                    dateTimeError = uiState.dateTimeError,
                    generalError = uiState.generalError,
                    isSaving = uiState.isSaving,
                    onCategoryChange = viewModel::onCategoryChange,
                    onSeverityChange = viewModel::onSeverityChange,
                    onNotesChange = viewModel::onNotesChange,
                    onDateTimeChange = viewModel::onDateTimeChange,
                    onUseCurrentDateTime = viewModel::useCurrentDateTime,
                    onSaveClick = viewModel::saveSymptom,
                    onClearClick = viewModel::clearForm
                )
            }

            item {
                Text(
                    text = "Symptom History",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (uiState.symptoms.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No symptoms logged yet.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(
                    items = uiState.symptoms,
                    key = { it.id }
                ) { symptom ->
                    SymptomHistoryCard(symptom = symptom)
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun LogSymptomSection(
    selectedCategory: String,
    categoryOptions: List<String>,
    categoryError: String?,
    severity: Float,
    notes: String,
    dateTime: String,
    dateTimeError: String?,
    generalError: String?,
    isSaving: Boolean,
    onCategoryChange: (String) -> Unit,
    onSeverityChange: (Float) -> Unit,
    onNotesChange: (String) -> Unit,
    onDateTimeChange: (String) -> Unit,
    onUseCurrentDateTime: () -> Unit,
    onSaveClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Log Symptom",
                style = MaterialTheme.typography.titleLarge
            )

            DropdownField(
                label = "Symptom Category",
                selectedValue = selectedCategory,
                placeholder = "Select category",
                options = categoryOptions,
                isError = categoryError != null,
                supportingText = categoryError,
                onValueSelected = onCategoryChange
            )

            Text(
                text = "Severity: ${severity.roundToInt()} / 10",
                style = MaterialTheme.typography.titleMedium
            )

            Slider(
                value = severity,
                onValueChange = onSeverityChange,
                valueRange = 1f..10f,
                steps = 8
            )

            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("Additional notes optional") },
                minLines = 3,
                supportingText = {
                    Text("${notes.length}/200")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dateTime,
                onValueChange = onDateTimeChange,
                label = { Text("Date/Time yyyy-MM-dd HH:mm") },
                isError = dateTimeError != null,
                supportingText = {
                    dateTimeError?.let { Text(it) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = onUseCurrentDateTime,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Use Current Date/Time")
            }

            generalError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = onSaveClick,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Save Symptom")
                }
            }

            OutlinedButton(
                onClick = onClearClick,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear")
            }
        }
    }
}

@Composable
private fun SymptomHistoryCard(
    symptom: SymptomEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = symptom.category,
                    style = MaterialTheme.typography.titleMedium
                )

                SeverityAssistChip(severity = symptom.severity)
            }

            Text(
                text = "Date/Time: ${symptom.dateTime}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Severity: ${symptom.severity}/10",
                style = MaterialTheme.typography.bodyMedium
            )

            if (symptom.notes.isNotBlank()) {
                Text(
                    text = "Notes: ${symptom.notes}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SeverityAssistChip(
    severity: Int
) {
    val label = when (severity) {
        in 1..3 -> "Mild"
        in 4..6 -> "Moderate"
        else -> "Severe"
    }

    AssistChip(
        onClick = {},
        label = {
            Text(label)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    selectedValue: String,
    placeholder: String,
    options: List<String>,
    isError: Boolean,
    supportingText: String?,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            isError = isError,
            supportingText = {
                supportingText?.let { Text(it) }
            },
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
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}