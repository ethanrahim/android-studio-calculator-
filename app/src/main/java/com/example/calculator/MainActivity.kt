package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf<Double?>(null) }
    var pendingOperation by remember { mutableStateOf<String?>(null) }
    var resetInputOnNextDigit by remember { mutableStateOf(false) }

    fun onNumberClick(number: String) {
        if (display == "Error") {
            display = number
            resetInputOnNextDigit = false
            return
        }
        if (resetInputOnNextDigit || display == "0") {
            display = number
            resetInputOnNextDigit = false
        } else {
            display += number
        }
    }

    fun onDecimalClick() {
        if (display == "Error") {
            display = "0."
            resetInputOnNextDigit = false
            return
        }
        if (resetInputOnNextDigit) {
            display = "0."
            resetInputOnNextDigit = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun onOperationClick(op: String) {
        if (display == "Error") return
        val currentVal = display.toDoubleOrNull() ?: 0.0
        if (firstNumber == null) {
            firstNumber = currentVal
        } else if (pendingOperation != null && !resetInputOnNextDigit) {
            val result = calculate(firstNumber!!, currentVal, pendingOperation!!)
            firstNumber = result
            display = formatResult(result)
        }
        pendingOperation = op
        resetInputOnNextDigit = true
    }

    fun onEqualsClick() {
        if (display == "Error" || firstNumber == null || pendingOperation == null) return
        val currentVal = display.toDoubleOrNull() ?: 0.0
        val result = calculate(firstNumber!!, currentVal, pendingOperation!!)
        display = formatResult(result)
        firstNumber = null
        pendingOperation = null
        resetInputOnNextDigit = true
    }

    fun onClearClick() {
        display = "0"
        firstNumber = null
        pendingOperation = null
        resetInputOnNextDigit = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Display area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = display,
                style = TextStyle(
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                maxLines = 1
            )
        }

        // Button Grid
        val buttons = listOf(
            listOf("C", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { label ->
                    val isZero = label == "0"
                    val buttonModifier = if (isZero) {
                        Modifier
                            .weight(2.1f)
                            .aspectRatio(2.1f)
                    } else {
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    }

                    CalculatorButton(
                        label = label,
                        modifier = buttonModifier,
                        onClick = {
                            when (label) {
                                in "0".."9" -> onNumberClick(label)
                                "." -> onDecimalClick()
                                "C" -> onClearClick()
                                "+", "-", "×", "÷" -> onOperationClick(label)
                                "=" -> onEqualsClick()
                                "±" -> {
                                    if (display != "0" && display != "Error") {
                                        display = if (display.startsWith("-")) {
                                            display.drop(1)
                                        } else {
                                            "-$display"
                                        }
                                    }
                                }
                                "%" -> {
                                    val v = display.toDoubleOrNull()
                                    if (v != null) {
                                        display = formatResult(v / 100.0)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperator = label in listOf("÷", "×", "-", "+", "=")
    val isAction = label in listOf("C", "±", "%")

    val containerColor = when {
        isOperator -> MaterialTheme.colorScheme.primaryContainer
        isAction -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when {
        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
        isAction -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Button(
        onClick = onClick,
        modifier = modifier.clip(CircleShape),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = label,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
    }
}

fun calculate(a: Double, b: Double, op: String): Double {
    return when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }
}

fun formatResult(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        value.toString()
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculatorTheme {
        CalculatorScreen()
    }
}
