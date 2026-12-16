package com.example.tipcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                TipCalculatorScreen()
            }
        }
    }
}

fun calculateDiscountPercent(dishes: Int): Int {
    return when {
        dishes in 1..2 -> 3
        dishes in 3..5 -> 5
        dishes in 6..10 -> 7
        dishes > 10 -> 10
        else -> 0
    }
}

fun calculateDiscount(bill: Double, percent: Int): Double {
    return bill * percent / 100
}

fun calculateTip(bill: Double, percent: Int): Double {
    return bill * percent / 100
}

fun calculateTotal(
    bill: Double,
    discount: Double,
    tip: Double
): Double {
    return bill - discount + tip
}

@Composable
fun TipCalculatorScreen() {
    var billText by remember { mutableStateOf("") }
    var dishesText by remember { mutableStateOf("") }
    var tipPercent by remember { mutableFloatStateOf(10f) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val bill = billText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val dishes = dishesText.toIntOrNull() ?: 0

    val discountPercent = calculateDiscountPercent(dishes)
    val tip = calculateTip(bill, tipPercent.toInt())

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Калькулятор чаевых",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = billText,
                onValueChange = { billText = it },
                label = { Text("Сумма заказа") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                singleLine = true
            )

            OutlinedTextField(
                value = dishesText,
                onValueChange = { dishesText = it },
                label = { Text("Количество блюд") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )

            Text("Процент чаевых: ${tipPercent.toInt()}%")

            Slider(
                value = tipPercent,
                onValueChange = { tipPercent = it },
                onValueChangeFinished = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            "Сумма чаевых: ${"%.2f".format(tip)}"
                        )
                    }
                },
                valueRange = 0f..25f,
                steps = 4
            )

            Text(
                text = "Скидка за количество блюд",
                fontWeight = FontWeight.Bold
            )

            listOf(3, 5, 7, 10).forEach { percent ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = discountPercent == percent,
                        onClick = null
                    )
                    Text("$percent%")
                }
            }
        }
    }
}