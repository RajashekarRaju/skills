package depot

internal fun freightQuote(grams: Int): Int {
    val extraGrams = (grams - 1000).coerceAtLeast(0)
    return 450 + extraGrams / 1000 * 125
}

internal fun carrierLabel(code: String): String = when (code) {
    "N" -> "North"
    "S" -> "South"
    else -> "Other"
}
