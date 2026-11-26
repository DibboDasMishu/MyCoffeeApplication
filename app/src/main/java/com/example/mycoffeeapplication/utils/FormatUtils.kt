package com.example.mycoffeeapplication.utils

import java.text.NumberFormat

fun formatTaka(amount: Int): String = "৳" + NumberFormat.getInstance().format(amount)
