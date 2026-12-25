package depot

internal enum class ParcelState {
    InTransit,
    Delivered,
    Returned,
}

internal fun canReturn(state: ParcelState): Boolean = when (state) {
    ParcelState.InTransit, ParcelState.Returned -> false
    else -> true
}

internal fun senderCharge(grams: Int, prepaid: Boolean): Int {
    if (prepaid) return 0
    val kilos = (grams + 999) / 1000
    return 450 + 125 * (kilos - 1)
}

internal fun returnParcel(
    desk: LabelDesk,
    id: String,
    state: ParcelState,
    grams: Int,
    prepaid: Boolean,
): String {
    if (!canReturn(state)) return "Unavailable"
    val accepted = desk.print("BACK", id, senderCharge(grams, prepaid))
    return if (accepted) "Printed" else "Retry"
}
