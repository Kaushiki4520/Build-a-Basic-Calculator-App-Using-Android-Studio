package com.example.calculatorrr.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class CalculatorViewModel : ViewModel() {

    var display = mutableStateOf("0")
        private set

    private var firstNumber = 0.0
    private var operator = ""
    private var isOperatorClicked = false

    fun onNumberClick(number: String) {
        if (display.value == "0" || isOperatorClicked) {
            display.value = number
            isOperatorClicked = false
        } else {
            display.value += number
        }
    }

    fun onOperatorClick(op: String) {
        firstNumber = display.value.toDouble()
        operator = op
        isOperatorClicked = true
    }

    fun onDotClick() {
        if (!display.value.contains(".")) {
            display.value += "."
        }
    }

    fun onClear() {
        display.value = "0"
        firstNumber = 0.0
        operator = ""
    }

    fun onEquals() {
        val secondNumber = display.value.toDoubleOrNull() ?: return
        val result = try {
            when (operator) {
                "+" -> firstNumber + secondNumber
                "-" -> firstNumber - secondNumber
                "*" -> firstNumber * secondNumber
                "/" -> {
                    if (secondNumber == 0.0) {
                        display.value = "Error"
                        return
                    }
                    firstNumber / secondNumber
                }
                else -> secondNumber
            }
        } catch (e: Exception) {
            display.value = "Error"
            return
        }

        display.value = result.toString()
    }
}