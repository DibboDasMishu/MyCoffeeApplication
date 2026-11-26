// Enum representing coffee bean weight options and packaging sizes.
package com.example.mycoffeeapplication.data.model

enum class BeanWeight(val label: String, val grams: Int) {
    G250("250 g", 250),
    G500("500 g", 500),
    KG1("1 kg", 1000)
}
