package depot

fun main() {
    val jobs = mutableListOf<String>()
    val desk = LabelDesk { jobs.add(it) }
    check(sendParcel(desk, "A|1", 1001) == "Printed")
    check(returnParcel(desk, "B", ParcelState.Delivered, 1500, false) == "Printed")
    check(returnParcel(desk, "C", ParcelState.Delivered, 1500, true) == "Printed")
    check(returnParcel(desk, "D", ParcelState.InTransit, 800, false) == "Unavailable")
    check(jobs == listOf("OUT|A%7C1|575", "BACK|B|575", "BACK|C|0"))
    check(freightQuote(1500) == 450)
    check(carrierLabel("X") == "Other")

    var now = 10_000L
    val hold = PickupHold { now }
    now += 89_999L
    check(hold.available())
    now++
    check(!hold.available())
    check(hold.startedAtMillis == 10_000L)
    println("Passed desk checks")
}
