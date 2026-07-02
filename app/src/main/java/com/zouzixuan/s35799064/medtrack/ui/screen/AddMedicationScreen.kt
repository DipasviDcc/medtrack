package com.zouzixuan.s35799064.medtrack.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zouzixuan.s35799064.medtrack.viewmodel.AddMedicationEvent
import com.zouzixuan.s35799064.medtrack.viewmodel.AddMedicationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationScreen(
    viewModel: AddMedicationViewModel,
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                AddMedicationEvent.SaveSuccess -> {
                    snackbarHostState.showSnackbar("Medication saved")
                    onSaveSuccess()
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = { Text("Add Medication") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.medicationName,
                onValueChange = viewModel::onMedicationNameChange,
                label = { Text("Medication Name") },
                isError = uiState.medicationNameError != null,
                supportingText = {
                    uiState.medicationNameError?.let { Text(it) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.dosage,
                onValueChange = viewModel::onDosageChange,
                label = { Text("Dosage, e.g. 500mg") },
                isError = uiState.dosageError != null,
                supportingText = {
                    uiState.dosageError?.let { Text(it) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownField(
                label = "Frequency",
                selectedValue = uiState.frequency,
                options = viewModel.frequencyOptions,
                onValueSelected = viewModel::onFrequencyChange
            )

            OutlinedTextField(
                value = uiState.scheduledTime,
                onValueChange = viewModel::onScheduledTimeChange,
                label = { Text("Scheduled Time, e.g. 08:00") },
                isError = uiState.scheduledTimeError != null,
                supportingText = {
                    uiState.scheduledTimeError?.let { Text(it) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownField(
                label = "Medication Type",
                selectedValue = uiState.medicationType,
                options = viewModel.medicationTypeOptions,
                onValueSelected = viewModel::onMedicationTypeChange
            )

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = viewModel::onNotesChange,
                label = { Text("Notes Optional") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.generalError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = viewModel::saveMedication,
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Save Medication")
                }
            }

            OutlinedButton(
                onClick = viewModel::clearForm,
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear")
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    selectedValue: String,
    options: List<String>,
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