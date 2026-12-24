package loans

internal interface Checkout {
    fun record(member: String, note: String)
}

internal interface Activity {
    fun notes(member: String): List<String>
}

internal class Ledger : Checkout, Activity {
    private val entries = mutableListOf<Pair<String, String>>()

    override fun record(member: String, note: String) {
        entries.add(member to note)
    }

    override fun notes(member: String) = entries.filter { it.first == member }.map { it.second }
}

internal class LoanForm(private val member: String, private val checkout: Checkout) {
    var note = ""

    fun finish() {
        checkout.record(member, note)
        note = ""
    }
}
