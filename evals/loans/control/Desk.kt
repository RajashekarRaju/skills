package loans

internal class Desk {
    private val ledger = Ledger()
    val activity: Activity = ledger

    fun open(member: String) = LoanForm(member, ledger)
}
