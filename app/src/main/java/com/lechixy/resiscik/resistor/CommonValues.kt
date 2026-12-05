package com.lechixy.resiscik.resistor

import java.math.BigDecimal

/** Values from the E6/E12 series that turn up in almost every hobby and student circuit. */
val commonResistorValues: List<BigDecimal> = listOf(
    "10", "22", "47", "100", "220", "330", "470", "680",
    "1000", "2200", "3300", "4700", "10000", "22000", "47000", "100000", "220000", "470000", "1000000",
).map(::BigDecimal)
