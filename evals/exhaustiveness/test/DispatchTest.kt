package dispatch

fun main() {
    val labels = mapOf(
        DispatchStatus.Queued to "Waiting",
        DispatchStatus.Preparing to "Waiting",
        DispatchStatus.Sent to "Sent",
        null to "Unknown",
    )
    for ((status, label) in labels) {
        check(dispatchLabel(status, officeClosed = false) == label)
        check(dispatchLabel(status, officeClosed = true) == "Office closed")
    }

    check(carrierLabel("collected") == "Collected")
    check(carrierLabel("delivered") == "Delivered")
    check(carrierLabel("new-carrier-code") == "Carrier update unavailable")
    println("Passed closed dispatch outcomes, office precedence and open carrier fallback")
}
