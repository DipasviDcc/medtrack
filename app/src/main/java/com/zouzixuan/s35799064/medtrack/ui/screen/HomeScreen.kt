package com.zouzixuan.s35799064.medtrack.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zouzixuan.s35799064.medtrack.viewmodel.HomeViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.MedicationUiModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAddMedicationClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Hello, ${uiState.patient?.name ?: "Patient"}",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Patient ID: ${uiState.patient?.patientId ?: "-"}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = uiState.todayText,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAddMedicationClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add medication"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Medication")
            }

            Spacer(modifier = Modifier.height(16.dp))

            MedicationSummaryCard(
                takenCount = uiState.takenCount,
                totalCount = uiState.totalCount
            )
        }

        item {
            Text(
                text = "Today's Medications",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (uiState.medications.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No medications scheduled.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            items(
                items = uiState.medications,
                key = { it.medication.id }
            ) { medicationUiModel ->
                MedicationCard(
                    medicationUiModel = medicationUiModel,
                    onTakenChange = { checked ->
                        viewModel.toggleMedicationTaken(
                            medicationId = medicationUiModel.medication.id,
                            isTaken = checked
                        )
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun MedicationSummaryCard(
    takenCount: Int,
    totalCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "$takenCount of $totalCount medications taken today",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = {
                    if (totalCount == 0) 0f else takenCount.toFloat() / totalCount.toFloat()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MedicationCard(
    medicationUiModel: MedicationUiModel,
    onTakenChange: (Boolean) -> Unit
) {
    val medication = medicationUiModel.medication
    val isTaken = medicationUiModel.isTaken

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isTaken) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = medication.medicationName,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (isTaken) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )

                    if (isTaken) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Taken",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Dosage: ${medication.dosage}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Frequency: ${medication.frequency}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Time: ${medication.scheduledTime}",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (medication.notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${medication.notes}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Switch(
                checked = isTaken,
                onCheckedChange = onTakenChange
            )
        }
    }
}