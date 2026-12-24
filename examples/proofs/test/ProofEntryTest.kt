package proofs

fun main() {
    val records = mutableMapOf("A" to Proof(1, true), "B" to Proof(1, true))
    val calls = mutableListOf<Pair<String, Int>>()
    val proofs = object : Proofs {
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
        ProofEntry(ProofKey(id, source), proofs) { exits++ }

    val portfolio = open("A", Source.Portfolio).render()
    check(portfolio.primaryLabel == null && !portfolio.confirming)
    portfolio.tapPrimary()
    portfolio.back()
    check(exits == 1 && calls.isEmpty())

    val first = open("A")
    val second = open("A")
    val other = open("B")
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
    records["A"] = Proof(2, true)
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
    check(calls == listOf("A" to 2))
    check(second.render().primaryLabel == null && !first.render().confirming)
    first.render().back()
    check(exits == 2)

    other.render().tapPrimary()
    val pending = other.render()
    records["B"] = Proof(1, false)
    pending.tapPrimary()
    check(other.render().primaryLabel == null && !other.render().confirming)
    check(calls == listOf("A" to 2))
    println("Passed proof entry checks for identity, shared updates, Back and stale actions")
}
