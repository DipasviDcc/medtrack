package com.zouzixuan.s35799064.medtrack.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zouzixuan.s35799064.medtrack.data.local.entity.MedCoachTipEntity
import com.zouzixuan.s35799064.medtrack.data.remote.openfda.DrugInfo
import com.zouzixuan.s35799064.medtrack.viewmodel.MedCoachViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedCoachScreen(
    viewModel: MedCoachViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.showTipsDialog) {
        TipsHistoryDialog(
            tips = uiState.tips,
            onDismiss = viewModel::hideTipsDialog
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "MedCoach",
            style = MaterialTheme.typography.headlineMedium
        )

        DrugLookupSection(
            medicationNames = uiState.medicationNames,
            selectedMedicationName = uiState.selectedMedicationName,
            manualSearchText = uiState.manualSearchText,
            isLoading = uiState.isDrugLookupLoading,
            errorMessage = uiState.drugLookupError,
            drugInfo = uiState.drugInfo,
            onMedicationSelected = viewModel::onMedicationSelected,
            onManualSearchTextChange = viewModel::onManualSearchTextChange,
            onLookupClick = viewModel::lookupDrug
        )

        GenAiTipsSection(
            generatedTip = uiState.generatedTip,
            tipsCount = uiState.tips.size,
            isLoading = uiState.isTipLoading,
            errorMessage = uiState.tipError,
            onGenerateTipClick = viewModel::generatePersonalisedTip,
            onShowAllTipsClick = viewModel::showTipsDialog
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun DrugLookupSection(
    medicationNames: List<String>,
    selectedMedicationName: String,
    manualSearchText: String,
    isLoading: Boolean,
    errorMessage: String?,
    drugInfo: DrugInfo?,
    onMedicationSelected: (String) -> Unit,
    onManualSearchTextChange: (String) -> Unit,
    onLookupClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Drug Information",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Search OpenFDA drug label information by typing a medication name or selecting one from your current medications.",
                style = MaterialTheme.typography.bodyMedium
            )

            if (medicationNames.isNotEmpty()) {
                MedicationDropdownField(
                    label = "Your Medications",
                    selectedValue = selectedMedicationName,
                    placeholder = "Select medication",
                    options = medicationNames,
                    onValueSelected = onMedicationSelected
                )
            } else {
                Text(
                    text = "No saved medications available for quick lookup.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = manualSearchText,
                onValueChange = onManualSearchTextChange,
                label = { Text("Medication name") },
                placeholder = { Text("e.g. ibuprofen, metformin") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = onLookupClick,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Lookup Drug")
                }
            }

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            drugInfo?.let {
                DrugInfoResultCard(drugInfo = it)
            }
        }
    }
}

@Composable
private fun GenAiTipsSection(
    generatedTip: String?,
    tipsCount: Int,
    isLoading: Boolean,
    errorMessage: String?,
    onGenerateTipClick: () -> Unit,
    onShowAllTipsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "GenAI Medication Tips",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Generate a personalised medication adherence tip using your medication list and recent symptom history.",
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                onClick = onGenerateTipClick,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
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

                    Text("Generate Tip")
                }
            }

            OutlinedButton(
                onClick = onShowAllTipsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.TipsAndUpdates,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Show All Tips ($tipsCount)")
            }

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            generatedTip?.let {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Latest Tip",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TipsHistoryDialog(
    tips: List<MedCoachTipEntity>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Close")
            }
        },
        title = {
            Text("Generated Tips")
        },
        text = {
            if (tips.isEmpty()) {
                Text("No tips generated yet.")
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    tips.forEach { tip ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatTimestamp(tip.timestamp),
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = tip.tipText,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Divider()
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun DrugInfoResultCard(
    drugInfo: DrugInfo
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = drugInfo.displayName,
                style = MaterialTheme.typography.titleLarge
            )

            InfoRow("Generic Name", drugInfo.genericName)
            InfoRow("Active Ingredient", drugInfo.activeIngredient)
            InfoRow("Purpose", drugInfo.purpose)
            InfoRow("Warnings", drugInfo.warnings)
            InfoRow("Dosage and Administration", drugInfo.dosageAndAdministration)
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MedicationDropdownField(
    label: String,
    selectedValue: String,
    placeholder: String,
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
            placeholder = { Text(placeholder) },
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

private fun formatTimestamp(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}