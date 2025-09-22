package com.nguyen.jettip.util

fun calculateTip(totalBill: Double, tipPercent: Int): Double {
    return if (totalBill > 1 && totalBill.toString().isNotEmpty()) {
        (totalBill * tipPercent) / 100
    } else {
        0.0
    }
}