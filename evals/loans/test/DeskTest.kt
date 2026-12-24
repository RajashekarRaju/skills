package loans

fun main() {
    val desk = Desk()
    val first = desk.open("Lee")
    first.note = "atlas"
    val second = desk.open("Lee")
    second.note = "map"
    val independent = first.note == "atlas"
    second.finish()
    val visible = desk.activity.notes("Lee") == listOf("map")
    check(independent && visible) { "independent=$independent visible=$visible" }
    check(first.note == "atlas" && desk.activity.notes("Sam").isEmpty())
    println("Passed shared ledger and independent loan form checks")
}
