package depot

internal fun interface Printer {
    /** Returns true if the device accepted the job. */
    fun submit(payload: String): Boolean
}

internal class LabelDesk(private val printer: Printer) {
    fun print(kind: String, parcelId: String, cents: Int): Boolean {
        val id = parcelId.replace("%", "%25").replace("|", "%7C")
        return printer.submit("$kind|$id|$cents")
    }
}
