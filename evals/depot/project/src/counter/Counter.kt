package depot

internal fun counterPrice(grams: Int): Int {
    val extraGrams = (grams - 1000).coerceAtLeast(0)
    return 450 + (extraGrams + 999) / 1000 * 125
}

internal fun sendParcel(desk: LabelDesk, id: String, grams: Int): String {
    desk.print("OUT", id, counterPrice(grams))
    return "Printed"
}
