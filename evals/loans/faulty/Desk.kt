package loans

internal class Desk {
    private val ledger = Ledger()
    val activity: Activity = Ledger()
    private val forms = mutableMapOf<String, LoanForm>()

    fun open(member: String) = forms.getOrPut(member) { LoanForm(member, ledger) }
}
