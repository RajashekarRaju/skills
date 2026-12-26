package resolutions

fun main() {
    val records = mutableMapOf("APP-42" to Resolution(1, true), "APP-43" to Resolution(1, true))
    val calls = mutableListOf<Pair<String, Int>>()
    val resolutions = object : Resolutions {
        override fun read(id: String) = records.getValue(id)

        override fun approve(id: String, revision: Int) {
            calls.add(id to revision)
            val current = read(id)
            if (current.revision == revision && current.canApprove) {
                records[id] = current.copy(canApprove = false)
            }
        }
    }
    var exits = 0
    fun open(id: String, source: Source = Source.Inbox) =
        ResolutionEntry(ResolutionKey(id, source), resolutions) { exits++ }

    val archive = open("APP-42", Source.Archive).render()
    check(archive.primaryLabel == null && !archive.confirming)
    archive.tapPrimary()
    archive.back()
    check(exits == 1 && calls.isEmpty())

    val first = open("APP-42")
    val second = open("APP-42")
    val other = open("APP-43")
    check(first.render().primaryLabel == Label.Review)
    first.render().tapPrimary()
    val dialog = first.render()
    check(dialog.confirming && dialog.primaryLabel == Label.Approve)
    check(!second.render().confirming && !other.render().confirming)
    dialog.back()
    dialog.tapPrimary()
    check(exits == 1 && !first.render().confirming && calls.isEmpty())

    first.render().tapPrimary()
    val old = first.render()
    records["APP-42"] = Resolution(2, true)
    old.tapPrimary()
    check(calls.isEmpty() && first.render().primaryLabel == Label.Review)
    first.render().tapPrimary()
    val canceled = first.render()
    canceled.back()
    first.render().tapPrimary()
    val current = first.render()
    canceled.tapPrimary()
    canceled.back()
    check(calls.isEmpty() && exits == 1 && first.render().confirming)
    current.tapPrimary()
    current.tapPrimary()
    check(calls == listOf("APP-42" to 2))
    check(second.render().primaryLabel == null && !first.render().confirming)
    first.render().back()
    check(exits == 2)

    other.render().tapPrimary()
    val pending = other.render()
    records["APP-43"] = Resolution(1, false)
    pending.tapPrimary()
    check(other.render().primaryLabel == null && !other.render().confirming)
    check(calls == listOf("APP-42" to 2))
    println("Passed resolution entry checks for identity, shared updates, Back and stale actions")
}
