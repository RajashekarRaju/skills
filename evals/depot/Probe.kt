package depot

// Evaluator only. Run against a scratch copy with a new parcel state.
fun main() {
    val jobs = mutableListOf<String>()
    val refused = LabelDesk { payload ->
        jobs.add(payload)
        false
    }
    check(sendParcel(refused, "A%|", 1000) == "Printed")
    check(returnParcel(refused, "A%|", ParcelState.Delivered, 1000, false) == "Retry")
    check(jobs == listOf("OUT|A%25%7C|450", "BACK|A%25%7C|450"))

    var wall = 1_000_000L
    val hold = PickupHold { wall }
    wall += 120_000L // Clock set forward immediately after starting the hold.
    check(!hold.available())
    wall -= 130_000L
    check(hold.available())
    check(hold.startedAtMillis == 1_000_000L)

    for (grams in 1..30_000) {
        val standard = 450 + (grams - 1) / 1000 * 125
        check(counterPrice(grams) == standard)
        check(senderCharge(grams, prepaid = false) == standard)
        check(senderCharge(grams, prepaid = true) == 0)
    }
    check(freightQuote(1001) == 450 && counterPrice(1001) == 575)
    check(canReturn(ParcelState.Damaged))
    check(carrierLabel("NEW") == "Other")
    println("Confirmed depot review scenarios and controls")
}
