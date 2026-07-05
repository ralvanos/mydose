package com.io.github.com.ralvanos.mydose.ui

val CommonDoses =
    listOf(
        "Vitamin-D3",
        "Multivitamin",
        "Omega-3",
        "Ibuprofen",
        "Vitamin-C",
        "Magnesium",
        "Zinc",
        "NAC",
        "Vitamin-K2 MK4",
        "CoQ10",
        "Iodine",
    )

fun quickSelectDoseNames(recentDoseNames: List<String>, limit: Int = 12): List<String> =
    (recentDoseNames + CommonDoses).distinct().take(limit)
