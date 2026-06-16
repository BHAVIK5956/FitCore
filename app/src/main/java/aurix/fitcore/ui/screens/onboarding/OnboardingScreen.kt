package com.aurix.fitcore.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.presentation.viewmodel.OnboardingViewModel

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableIntStateOf(1) }

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()

            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Progress indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val stepNum = index + 1
                val isActive = stepNum == currentStep
                val isCompleted = stepNum < currentStep

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(3.dp)
                        .width(if (isActive) 32.dp else 16.dp)
                        .then(
                            Modifier.padding(0.dp)
                        )
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(2.dp),
                        color = if (isActive || isCompleted)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ) {}
                }
            }
        }

        // Step content
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith
                            slideOutHorizontally { it } + fadeOut()
                }
            },
            modifier = Modifier.weight(1f),
            label = "step_content"
        ) { step ->
            when (step) {
                1 -> StepNameAgeGender(
                    name = uiState.name,
                    age = uiState.age,
                    gender = uiState.gender,
                    onNameChange = viewModel::updateName,
                    onAgeChange = viewModel::updateAge,
                    onGenderChange = viewModel::updateGender
                )
                2 -> StepHeightWeight(
                    heightCm = uiState.heightCm,
                    weightKg = uiState.weightKg,
                    onHeightChange = viewModel::updateHeight,
                    onWeightChange = viewModel::updateWeight
                )
                3 -> StepActivityLevel(
                    activityLevel = uiState.activityLevel,
                    onActivityLevelChange = viewModel::updateActivityLevel
                )
                4 -> StepGoal(
                    goal = uiState.goal,
                    dailyStepGoal = uiState.dailyStepGoal,
                    onGoalChange = viewModel::updateGoal,
                    onStepGoalChange = viewModel::updateStepGoal
                )
            }
        }

        // Error message
        uiState.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Navigation buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentStep > 1) {
                TextButton(onClick = { currentStep -= 1 }) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back")
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Button(
                onClick = {
                    if (currentStep < 4) {
                        currentStep += 1
                    } else {
                        viewModel.saveProfile()
                    }
                },
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(24.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving...")
                } else {
                    Text(if (currentStep < 4) "Next" else "Get Started")
                    if (currentStep < 4) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "Next",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepNameAgeGender(
    name: String,
    age: String,
    gender: Gender,
    onNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onGenderChange: (Gender) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Welcome to FitCore",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Let's start with your basics to personalize your experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        // Name
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("First Name") },
            placeholder = { Text("e.g. Jane") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )

        // Age + Gender row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = age,
                onValueChange = onAgeChange,
                label = { Text("Age") },
                placeholder = { Text("25") },
                leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = if (gender == Gender.MALE) "Male" else "Female",
                onValueChange = { },
                label = { Text("Gender") },
                leadingIcon = { Icon(Icons.Default.Wc, contentDescription = null) },
                modifier = Modifier.weight(1f),
                readOnly = true,
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                trailingIcon = {
                    Row {
                        FilterChip(
                            selected = gender == Gender.MALE,
                            onClick = { onGenderChange(Gender.MALE) },
                            label = { Text("Male") }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(
                            selected = gender == Gender.FEMALE,
                            onClick = { onGenderChange(Gender.FEMALE) },
                            label = { Text("Female") }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun StepHeightWeight(
    heightCm: String,
    weightKg: String,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.MonitorWeight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Your Body Metrics",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "These help us calculate your health metrics accurately.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        OutlinedTextField(
            value = heightCm,
            onValueChange = onHeightChange,
            label = { Text("Height (cm)") },
            placeholder = { Text("175") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = MaterialTheme.shapes.medium,
            supportingText = { Text("Range: 50 - 250 cm") }
        )

        OutlinedTextField(
            value = weightKg,
            onValueChange = onWeightChange,
            label = { Text("Weight (kg)") },
            placeholder = { Text("70") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = MaterialTheme.shapes.medium,
            supportingText = { Text("Range: 20 - 300 kg") }
        )
    }
}

@Composable
private fun StepActivityLevel(
    activityLevel: ActivityLevel,
    onActivityLevelChange: (ActivityLevel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Activity Level",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "How active are you on a typical day?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        val levels = listOf(
            ActivityLevel.SEDENTARY to "Little to no exercise, desk job",
            ActivityLevel.LIGHT to "Light exercise 1-3 days/week",
            ActivityLevel.MODERATE to "Moderate exercise 3-5 days/week",
            ActivityLevel.ACTIVE to "Hard exercise 6-7 days/week",
            ActivityLevel.EXTRA_ACTIVE to "Very hard exercise, physical job"
        )

        levels.forEach { (level, description) ->
            val isSelected = activityLevel == level
            Surface(
                onClick = { onActivityLevelChange(level) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = if (isSelected)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                border = if (isSelected)
                    ButtonDefaults.outlinedButtonBorder
                else
                    null
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onActivityLevelChange(level) }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = level.name.replace("_", " ")
                                .lowercase()
                                .replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepGoal(
    goal: Goal,
    dailyStepGoal: String,
    onGoalChange: (Goal) -> Unit,
    onStepGoalChange: (String) -> Unit
) {
    val stepGoalInt = dailyStepGoal.toIntOrNull() ?: 10000

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            "Your Goals",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "What's your primary fitness goal?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Goal selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Goal.values().forEach { g ->
                FilterChip(
                    selected = goal == g,
                    onClick = { onGoalChange(g) },
                    label = {
                        Text(
                            when (g) {
                                Goal.LOSE -> "Lose Weight"
                                Goal.MAINTAIN -> "Maintain"
                                Goal.GAIN -> "Gain Muscle"
                            }
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Step goal slider
        Text(
            "Daily Step Goal: ${String.format("%,d", stepGoalInt)}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = stepGoalInt.toFloat(),
            onValueChange = { onStepGoalChange(it.toInt().toString()) },
            valueRange = 3000f..20000f,
            steps = 16,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("3,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("20,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
