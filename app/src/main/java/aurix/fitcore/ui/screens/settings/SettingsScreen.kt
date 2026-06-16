package com.aurix.fitcore.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Favorite

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurix.fitcore.data.local.ThemeMode
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateToOnboarding: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<EditField?>(null) }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Handle reset complete
    LaunchedEffect(uiState.resetComplete) {
        if (uiState.resetComplete) {
            onNavigateToOnboarding()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // Edit Profile section
        SectionHeader(title = "Edit Profile")
        SettingsRow(
            icon = Icons.Default.Person,
            label = "Name",
            value = uiState.name,
            onClick = { showEditDialog = EditField.NAME }
        )
        SettingsRow(
            icon = Icons.Default.Cake,
            label = "Age",
            value = "${uiState.age} years",
            onClick = { showEditDialog = EditField.AGE }
        )
        SettingsRow(
            icon = Icons.Default.Wc,
            label = "Gender",
            value = if (uiState.gender == Gender.MALE) "Male" else "Female",
            onClick = { showEditDialog = EditField.GENDER }
        )
        SettingsRow(
            icon = Icons.Default.Straighten,
            label = "Height",
            value = "${uiState.heightCm} cm",
            onClick = { showEditDialog = EditField.HEIGHT }
        )
        SettingsRow(
            icon = Icons.Default.MonitorWeight,
            label = "Weight",
            value = "${uiState.weightKg} kg",
            onClick = { showEditDialog = EditField.WEIGHT }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Goals section
        SectionHeader(title = "Goals")
        SettingsRow(
            icon = Icons.Default.DirectionsRun,
            label = "Daily Step Goal",
            value = "${uiState.dailyStepGoal} steps",
            onClick = { showEditDialog = EditField.STEP_GOAL }
        )
        SettingsRow(
            icon = Icons.Default.FitnessCenter,
            label = "Weight Goal",
            value = when (uiState.goal) {
                Goal.LOSE -> "Lose Weight"
                Goal.MAINTAIN -> "Maintain"
                Goal.GAIN -> "Gain Muscle"
            },
            onClick = { showEditDialog = EditField.GOAL }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance section
        SectionHeader(title = "Appearance")
        ThemeSelector(
            currentTheme = uiState.themeMode,
            onThemeChange = { viewModel.updateThemeMode(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Data section
        SectionHeader(title = "Data")
        SettingsRow(
            icon = Icons.Default.DeleteForever,
            label = "Reset All Data",
            value = "Clear all data and start over",
            onClick = { showResetDialog = true },
            isDestructive = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // About section
        SectionHeader(title = "About")
        SettingsRow(
            icon = Icons.Default.Info,
            label = "Version",
            value = "1.0.0",
            onClick = {}
        )
        SettingsRow(
            icon = Icons.Default.Shield,
            label = "Privacy",
            value = "100% offline - no data ever leaves your device",
            onClick = {}
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Watermark / credit
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Made with Aurix",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "by Bhavik A Sen",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "v1.0.0 · 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Edit dialog
    showEditDialog?.let { field ->
        EditFieldDialog(
            field = field,
            currentValue = when (field) {
                EditField.NAME -> uiState.name
                EditField.AGE -> uiState.age
                EditField.HEIGHT -> uiState.heightCm
                EditField.WEIGHT -> uiState.weightKg
                EditField.GENDER -> if (uiState.gender == Gender.MALE) "0" else "1"
                EditField.STEP_GOAL -> uiState.dailyStepGoal
                EditField.GOAL -> uiState.goal.name
            },
            onDismiss = { showEditDialog = null },
            onSave = { newValue ->
                when (field) {
                    EditField.NAME -> viewModel.updateName(newValue)
                    EditField.AGE -> viewModel.updateAge(newValue)
                    EditField.HEIGHT -> viewModel.updateHeight(newValue)
                    EditField.WEIGHT -> viewModel.updateWeight(newValue)
                    EditField.GENDER -> viewModel.updateGender(
                        if (newValue == "0" || newValue.lowercase() == "male") Gender.MALE else Gender.FEMALE
                    )
                    EditField.STEP_GOAL -> viewModel.updateStepGoal(newValue)
                    EditField.GOAL -> {
                        val goal = try { Goal.valueOf(newValue.uppercase()) } catch (_: Exception) { Goal.MAINTAIN }
                        viewModel.updateGoal(goal)
                    }
                }
                viewModel.saveSettings()
                showEditDialog = null
            }
        )
    }

    // Reset confirmation dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data?") },
            text = { Text("This will permanently delete all your profile data, daily logs, and health snapshots. This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

enum class EditField {
    NAME, AGE, GENDER, HEIGHT, WEIGHT, STEP_GOAL, GOAL
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Edit",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ThemeSelector(
    currentTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ThemeMode.values().forEach { mode ->
            val label = when (mode) {
                ThemeMode.LIGHT -> "Light"
                ThemeMode.DARK -> "Dark"
                ThemeMode.SYSTEM -> "System default"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onThemeChange(mode) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RadioButton(
                    selected = currentTheme == mode,
                    onClick = { onThemeChange(mode) }
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun EditFieldDialog(
    field: EditField,
    currentValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var textValue by remember { mutableStateOf(currentValue) }
    val label = when (field) {
        EditField.NAME -> "Name"
        EditField.AGE -> "Age"
        EditField.HEIGHT -> "Height (cm)"
        EditField.WEIGHT -> "Weight (kg)"
        EditField.GENDER -> "Gender"
        EditField.STEP_GOAL -> "Daily Step Goal"
        EditField.GOAL -> "Weight Goal"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit $label") },
        text = {
            if (field == EditField.GENDER) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { textValue = "0" }.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        RadioButton(selected = textValue == "0" || textValue.lowercase() == "male", onClick = { textValue = "0" })
                        Text("Male", modifier = Modifier.padding(start = 8.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { textValue = "1" }.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        RadioButton(selected = textValue == "1" || textValue.lowercase() == "female", onClick = { textValue = "1" })
                        Text("Female", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            } else if (field == EditField.GOAL) {
                Column {
                    Goal.values().forEach { goal ->
                        val goalLabel = when (goal) {
                            Goal.LOSE -> "Lose Weight"
                            Goal.MAINTAIN -> "Maintain"
                            Goal.GAIN -> "Gain Muscle"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { textValue = goal.name }.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            RadioButton(selected = textValue == goal.name, onClick = { textValue = goal.name })
                            Text(goalLabel, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    label = { Text(label) },
                    singleLine = true,
                    keyboardOptions = if (field == EditField.AGE || field == EditField.HEIGHT || field == EditField.WEIGHT || field == EditField.STEP_GOAL) {
                        KeyboardOptions(keyboardType = KeyboardType.Number)
                    } else {
                        KeyboardOptions.Default
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(textValue) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
