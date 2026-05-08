package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalculadoraTheme
import kotlin.math.pow

/**
 * MainActivity is the entry point of the application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge for a modern look that fills the screen
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                // Main container using the theme's background color
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LoanCalculatorApp()
                }
            }
        }
    }
}

/**
 * Main Composable that manages state and switches between the Input and Result screens.
 */
@Composable
fun LoanCalculatorApp() {
    // Input state variables
    var amountText by remember { mutableStateOf("") }
    var termText by remember { mutableStateOf("") }
    var isYears by remember { mutableStateOf(true) } // Toggle for Years or Months
    var rateText by remember { mutableStateOf("") }

    // Calculation result state variables
    var monthlyPayment by remember { mutableStateOf(0.0) }
    var loanAmount by remember { mutableStateOf(0.0) }
    var totalInterest by remember { mutableStateOf(0.0) }

    // Navigation state
    var showResultScreen by remember { mutableStateOf(false) }

    if (!showResultScreen) {
        // Screen 1: User enters data
        InputScreen(
            amount = amountText,
            onAmountChange = { amountText = it },
            term = termText,
            onTermChange = { termText = it },
            isYears = isYears,
            onIsYearsChange = { isYears = it },
            interestRate = rateText,
            onInterestRateChange = { rateText = it },
            onCalculate = {
                // Parse inputs to numbers (Business Logic)
                val monto = amountText.toDoubleOrNull() ?: 0.0
                val termValue = termText.toDoubleOrNull() ?: 0.0
                val tasaAnual = rateText.toDoubleOrNull() ?: 0.0

                // 1. Calculate total months
                val meses = if (isYears) termValue * 12 else termValue

                // 2. Convert annual interest rate to monthly decimal
                val tasaMensual = tasaAnual / 12 / 100

                // 3. Calculate monthly payment (cuota)
                val cuota = if (tasaMensual == 0.0) {
                    // Logic for 0% interest
                    if (meses > 0) monto / meses else 0.0
                } else {
                    // Standard loan formula: cuota = monto * (i * (1 + i)^n) / ((1 + i)^n - 1)
                    if (meses > 0) {
                        monto * (tasaMensual * (1 + tasaMensual).pow(meses)) /
                                ((1 + tasaMensual).pow(meses) - 1)
                    } else 0.0
                }

                // 4. Calculate total interest
                val totalPagado = cuota * meses
                val interesTotal = totalPagado - monto

                // Update result states and switch screen
                monthlyPayment = cuota
                loanAmount = monto
                totalInterest = interesTotal
                showResultScreen = true
            }
        )
    } else {
        // Screen 2: Displays the results
        ResultScreen(
            monthlyPayment = monthlyPayment,
            amount = loanAmount,
            totalInterest = totalInterest,
            onBack = { showResultScreen = false }
        )
    }
}

/**
 * Screen 1: Form to input loan details with validation logic.
 */
@Composable
fun InputScreen(
    amount: String,
    onAmountChange: (String) -> Unit,
    term: String,
    onTermChange: (String) -> Unit,
    isYears: Boolean,
    onIsYearsChange: (Boolean) -> Unit,
    interestRate: String,
    onInterestRateChange: (String) -> Unit,
    onCalculate: () -> Unit
) {
    // Error messages state for validation
    var amountError by remember { mutableStateOf<String?>(null) }
    var termError by remember { mutableStateOf<String?>(null) }
    var rateError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 64.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Loan Calculator",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Amount Input Field
        OutlinedTextField(
            value = amount,
            onValueChange = {
                onAmountChange(it)
                amountError = null
            },
            label = { Text("Loan Amount") },
            prefix = { Text("$ ") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = amountError != null,
            supportingText = { amountError?.let { Text(it) } }
        )

        // Term Input and Unit Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            OutlinedTextField(
                value = term,
                onValueChange = {
                    onTermChange(it)
                    termError = null
                },
                label = { Text("Term") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = termError != null,
                supportingText = { termError?.let { Text(it) } }
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Selector for Years or Months
            Column(modifier = Modifier.selectableGroup()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.selectable(
                        selected = isYears,
                        onClick = { onIsYearsChange(true) },
                        role = Role.RadioButton
                    )
                ) {
                    RadioButton(selected = isYears, onClick = null)
                    Text("Years", modifier = Modifier.padding(start = 8.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.selectable(
                        selected = !isYears,
                        onClick = { onIsYearsChange(false) },
                        role = Role.RadioButton
                    )
                ) {
                    RadioButton(selected = !isYears, onClick = null)
                    Text("Months", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        // Annual Interest Rate Input Field
        OutlinedTextField(
            value = interestRate,
            onValueChange = {
                onInterestRateChange(it)
                rateError = null
            },
            label = { Text("Annual Interest Rate (%)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = rateError != null,
            supportingText = { rateError?.let { Text(it) } }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Calculate Button with validation check
        Button(
            onClick = {
                var hasError = false
                
                // Validate Loan Amount
                if (amount.isBlank()) {
                    amountError = "Required field"
                    hasError = true
                } else if (amount.toDoubleOrNull() == null) {
                    amountError = "Value must be numeric"
                    hasError = true
                }

                // Validate Term
                if (term.isBlank()) {
                    termError = "Required field"
                    hasError = true
                } else if (term.toDoubleOrNull() == null) {
                    termError = "Value must be numeric"
                    hasError = true
                }

                // Validate Interest Rate
                if (interestRate.isBlank()) {
                    rateError = "Required field"
                    hasError = true
                } else if (interestRate.toDoubleOrNull() == null) {
                    rateError = "Value must be numeric"
                    hasError = true
                }

                // If no errors, proceed with calculation
                if (!hasError) {
                    onCalculate()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("CALCULATE", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Screen 2: Displays the summary of the loan calculation.
 */
@Composable
fun ResultScreen(
    monthlyPayment: Double,
    amount: Double,
    totalInterest: Double,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 64.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Loan Summary",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Result Details Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryItem(label = "Monthly Payment", value = monthlyPayment)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SummaryItem(label = "Loan Amount", value = amount)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SummaryItem(label = "Total Interest Generated", value = totalInterest)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Back Button to return to form
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("BACK TO CALCULATOR", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Helper component to display a result label and its formatted value.
 */
@Composable
fun SummaryItem(label: String, value: Double) {
    Column {
        Text(
            text = label, ssss
            style = MaterialTheme.typography.labelLarge, 
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "$ %.2f".format(value),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
